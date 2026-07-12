package ects.cls.dao;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import es.cls.ctsc.objects.model.CTSMail;
import ects.cls.vo.transfer.TransferInsertVO;
import es.cls.constants.CtsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;

public class TransferDAO 
{
	DBUtil dbInitial = null;
	
	public TransferDAO(DBUtil dbutil)
	{
		dbInitial = dbutil;
	}
	
	public boolean createTransfers(List<TransferInsertVO> transfers,String CConly, String menuMode) throws Exception
	{
		boolean result = false;
		PreparedStatement  pre  = null;
		PreparedStatement  pupd = null;
		PreparedStatement  modePre = null;
		String  ParentTransfer  = StringUtils.EMPTY;
		try
		{
				HashMap<String, Object> hash = transfers.get(0).getValues();
				ParentTransfer = transfers.get(0).getPARENT_TRANSFER();
				String query  = prepareQuery(transfers,hash);
				pre = dbInitial.getConnection().prepareStatement(query); 
				for(int i = 0 ; i < transfers.size();i++)
				{
					TransferInsertVO theVO   = transfers.get(i);
					HashMap<String, Object> hashValues = theVO.getValues();
					int a = 1;
					for (Entry<String, Object> entry : hashValues.entrySet()) 
					{
						JSONObject obj = (JSONObject) entry.getValue();
						if(String.class.equals(obj.get("TYPE")))
						{
							if(obj.get("VALUE").toString().length() > 0)
							{
								pre.setString(a,(String)obj.get("VALUE"));
							}
							else
							{
								pre.setNull(a, java.sql.Types.VARCHAR);
							}
						}
						else if(int.class.equals(obj.get("TYPE")))
						{
								pre.setInt(a,(int)obj.get("VALUE"));
						}
						else if(Date.class.equals(obj.get("TYPE")))
						{
								pre.setDate(a,(Date)obj.get("VALUE"));
						}
						a++;
					}
					if(CurrentESSession.getAttributeString("delegate_for", null) != null)
					{
						pre.setString(a,CurrentESSession.getAttributeString("delegate_for", null));
					}
					pre.addBatch();
				}
				
				
				
				if(menuMode != null && "created".equalsIgnoreCase(menuMode)) 
				{
					int folderId = transfers.get(0).getFOLDER_ID();
					DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
					java.util.Date date = new java.util.Date();
					String creationDate = dateFormat.format(date);
					String creationDateHijri = transfers.get(0).getTRANSFER_HIJRI_DATE().replace('-', '/');
					String creationDateQuery = "UPDATE CSFOLDER set CREATION_DATE = '" + creationDate + "', creation_date_hijri = '" + creationDateHijri + "' where dkey = ?";
					modePre = dbInitial.getConnection().prepareStatement(creationDateQuery); 
					modePre.setInt(1, folderId);
					modePre.execute();
				}
				
				if(!ParentTransfer.isEmpty() && CConly.equals("false"))
				{
					String SqlUpdate = "UPDATE CTS_TRANSFER set TRANSFER_STATUS = 'Closed' WHERE DKEY = ? ";
					pupd = dbInitial.getConnection().prepareStatement(SqlUpdate); 
					pupd.setString(1, ParentTransfer);
					pupd.execute();
				}
				else
				{
					if(CConly.equals("true"))
					{
						// Update the status of the inbox CC transfers to Closed
						String SqlUpdate = "UPDATE CTS_TRANSFER set TRANSFER_STATUS = 'Closed' WHERE DKEY = ? and transfer_status = 'Inbox' and transfer_type = 'CC'";
						pupd = dbInitial.getConnection().prepareStatement(SqlUpdate); 
						pupd.setString(1, ParentTransfer);
						pupd.execute();
					}
				}
			pre.executeBatch();
			
			result = true;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			throw new Exception();
		}
		finally
		{
			DBUtil.closePrepareStatement(modePre);
			DBUtil.closePrepareStatement(pre);
			DBUtil.closePrepareStatement(pupd);
		}
		return result;
	}
	
	private void sendNotifications(List<TransferInsertVO> transfers,  String ParentTransfer) {
		new Thread(new Runnable() {
			@Override
			public void run() {
				DBUtil dbUtil = null;
				List<Integer> transferIds = null;
				try {
					dbUtil = new DBUtil("CTS");
					if(dbUtil.getJDBCDriverInfo().isOracle()){
						transferIds = SqlTool.selectInFirstColumnToListInteger(dbUtil, "select dkey from (SELECT dkey FROM cts_transfer " 
								+ " WHERE parent_transfer = '" + ParentTransfer + "' " + " ORDER BY dkey DESC ) where ROWNUM <= "+transfers.size());						
					}
					else{
						transferIds = SqlTool.selectInFirstColumnToListInteger(dbUtil, "select top " + transfers.size() + " dkey from (SELECT dkey FROM cts_transfer " 
								+ " WHERE parent_transfer = '" + ParentTransfer + "' ) tbl");
					}

				}catch (Exception e) {
					e.printStackTrace();
				}
				finally
				{
					DBUtil.close(dbUtil);
				}
				
				String documentId = String.valueOf(transfers.get(0).getFOLDER_ID());
				Map<String, String> folderHashMap = new HashMap();
				SqlTool.selectOneRecordToMap("CTS", "SELECT REFERENCE_NUMBER, PRIORITY FROM CSFOLDER WHERE DKEY = '"+documentId+"'", folderHashMap);
//				for (TransferInsertVO tr : transfers) {
//					try {
//						// Send SMS notifications
//						if(CtsStaticData.getSmsPriorityList().contains(folderHashMap.get("PRIORITY"))) {
//							SMSNotifier.getInstance().taskReceived(tr,folderHashMap);
//						}
//					}catch (Exception e) {
//						e.printStackTrace();
//					}
//				}
			//	if(CtsStaticData.getEmailPriorityList().contains(folderHashMap.get("PRIORITY"))) {
					for (int i = 0; i < transferIds.size(); i++) {
						try {
							new CTSMail().sendMail(transferIds.get(i).toString(), false);
						}catch (Exception e) {
							e.printStackTrace();
						}
				    }
				//}
			}
		}).start();
	}
	
	public void sendNotifications(Map<String, List<TransferInsertVO>> transfersMap) {
		new Thread(new Runnable() {
			@Override
			public void run() {
				String ParentTransfer = "";
				List<TransferInsertVO> transfers = null;
				for (Entry<String, List<TransferInsertVO>> entry : transfersMap.entrySet()) {
					ParentTransfer =  entry.getKey();
					transfers = entry.getValue();
			        DBUtil dbUtil = null;
			        List<Integer> transferIds = null;
			        try {
			        	dbUtil = new DBUtil("CTS");
			        	
			        	if(dbUtil.getJDBCDriverInfo().isOracle()){
			        		transferIds = SqlTool.selectInFirstColumnToListInteger(dbUtil, "select dkey from (SELECT dkey FROM cts_transfer " 
			        				+ " WHERE parent_transfer = '"+ParentTransfer+"' " + " ORDER BY dkey DESC ) where ROWNUM <= "+transfers.size());
			        	}
			        	else{
			        		transferIds = SqlTool.selectInFirstColumnToListInteger(dbUtil, "select top " + transfers.size() + " dkey from (SELECT dkey FROM cts_transfer " 
			        				+ " WHERE parent_transfer = '"+ParentTransfer+"' ) tbl" );
			        	}
			        }catch (Exception e) {
			        	e.printStackTrace();
			        }
					finally
					{
						DBUtil.close(dbUtil);
					}
			        
			        String documentId = String.valueOf(transfers.get(0).getFOLDER_ID());
			        Map<String, String> folderHashMap = new HashMap();
			        SqlTool.selectOneRecordToMap("CTS", "SELECT REFERENCE_NUMBER, PRIORITY FROM CSFOLDER WHERE DKEY = '"+documentId+"'", folderHashMap);
//			        for (TransferInsertVO tr : transfers) {
//			        	try {
//			        		// Send SMS notifications
//			        		if(CtsStaticData.getSmsPriorityList().contains(folderHashMap.get("PRIORITY"))) {
//			        			SMSNotifier.getInstance().taskReceived(tr,folderHashMap);
//			        		}
//			        	}catch (Exception e) {
//			        		e.printStackTrace();
//			        	}
//			        }
			      //  if(CtsStaticData.getEmailPriorityList().contains(folderHashMap.get("PRIORITY"))) {
			        	for (int i = 0; i < transferIds.size(); i++) {
			        		try {
			        			new CTSMail().sendMail(transferIds.get(i).toString(), false);
			        		}catch (Exception e) {
			        			e.printStackTrace();
			        		}
			        	}
			      //  }
				}
			}
		}).start();
	}
	
	public int createOneTransfers(List<TransferInsertVO> transfers) throws Exception 
	{
		int result = 0;
		PreparedStatement  pre  = null;
		PreparedStatement  pupd = null;
		ResultSet res           = null;
		String  ParentTransfer  = StringUtils.EMPTY;
		try
		{
			HashMap<String, Object> hash = transfers.get(0).getValues();
			String query  = prepareQuery(transfers,hash);
			String generatedColumns[] = { "DKEY" };
			pre = dbInitial.getConnection().prepareStatement(query,generatedColumns); 
			for(int i = 0 ; i < transfers.size();i++)
			{
				TransferInsertVO theVO             = transfers.get(i);
			if(theVO.getPARENT_TRANSFER()!=null && !theVO.getPARENT_TRANSFER().isEmpty())
			{
				ParentTransfer=theVO.getPARENT_TRANSFER();
			}
				HashMap<String, Object> hashValues = theVO.getValues();
				int a = 1;
				for (Entry<String, Object> entry : hashValues.entrySet()) 
				{
					JSONObject obj = (JSONObject) entry.getValue();
					if(String.class.equals(obj.get("TYPE")))
					{
						if(obj.has("VALUE") && obj.get("VALUE").toString().length() > 0)
						{
							pre.setString(a,(String)obj.get("VALUE"));
						}
						else
						{
							pre.setNull(a, java.sql.Types.VARCHAR);
						}
					}
					else if(int.class.equals(obj.get("TYPE")))
					{
							pre.setInt(a,(int)obj.get("VALUE"));
					}
					else if(Date.class.equals(obj.get("TYPE")))
					{
							pre.setDate(a,(Date)obj.get("VALUE"));
					}
					a++;
				}
				if(CurrentESSession.getAttributeString("delegate_for", null) != null)
				{
					pre.setString(a,CurrentESSession.getAttributeString("delegate_for", null));
				}
				pre.addBatch();
			}
			if(!ParentTransfer.isEmpty() )
			{
				String SqlUpdate = "UPDATE CTS_TRANSFER set TRANSFER_STATUS = 'Closed' WHERE DKEY = ? ";
				pupd = dbInitial.getConnection().prepareStatement(SqlUpdate); 
				pupd.setString(1, ParentTransfer);
				pupd.addBatch();
				pupd.executeBatch();
			}
			pre.execute();
			res = pre.getGeneratedKeys();
			if(res.next())
			{
				result = res.getInt(1);
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			throw new Exception();
		}
		finally
		{
			DBUtil.closePrepareStatement(pre);
			DBUtil.closePrepareStatement(pupd);
		}
		return result;
	}
	
	private String prepareQuery(List<TransferInsertVO> transfers ,HashMap<String, Object> hash) throws Exception
	{
		StringBuffer  sb = new StringBuffer();
		StringBuffer  vl = new StringBuffer();
		sb.append("INSERT INTO CTS_TRANSFER ( ");
		vl.append("VALUES ( ");
		int j = 0;
		for (Entry<String, Object> entry : hash.entrySet()) 
		{
			if(j == 0)
			{
				sb.append(entry.getKey());
				vl.append("?");
			}
			else
			{
				sb.append(", "+entry.getKey());
				vl.append(", "+"?");
			}
			j++;
		}
		
		if(CurrentESSession.getAttributeString("delegate_for", null) != null)
		{
			sb.append(", DELEGATE_FOR");
			vl.append(", "+"?");
		}
		
		sb.append(" ) ");
		vl.append(" )");
		
		return sb.toString() + vl.toString();
	}
	
	private String prepareUpdateQuery(HashMap<String, Object> hash) throws Exception
	{
		StringBuffer  sb = new StringBuffer();
		sb.append("update  CTS_TRANSFER SET ");
		int a = 0;
		for (Entry<String, Object> entry : hash.entrySet()) 
		{
			if(a==0)
			{
				sb.append(entry.getKey()).append(" =  ?");
			}
			else
			{
				sb.append(", ").append(entry.getKey()).append(" =  ?");
			}
			a++;
		}
		sb.append(" where DKEY = ? ");
		
		return sb.toString();
	}
	
	public boolean getTransferDetails(HashMap<String, Object> cls,int transferId) throws Exception
	{
		DBUtil db    = null;
		ResultSet rs = null;
		try
		{
			StringBuffer sb = new StringBuffer();
			sb.append("SELECT * ");
//			HashMap<String, Object> hash = cls.getValues();
//			int j = 0;
//			for (Entry<String, Object> entry : hash.entrySet()) 
//			{
//				if(j == 0)
//				{
//					sb.append(entry.getKey());
//				}
//				else
//				{
//					sb.append(", "+entry.getKey());
//				}
//				j++;
//			}
			sb.append(" FROM CTS_TRANSFER WHERE DKEY = "+transferId);
			rs = dbInitial.execQuery(sb.toString());
		    ResultSetMetaData rsMetaData = rs.getMetaData();
	        int numberOfColumns = rsMetaData.getColumnCount();
			if(rs.next())
			{
				 for (int k = 1; k <= numberOfColumns ; k++)
			        {
			          String fieldName = rsMetaData.getColumnName(k);
			          cls.put(fieldName, rs.getString(fieldName));
			        }
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
			throw new Exception();
		}
		finally
		{
			DBUtil.closeRS(rs);
		}
		return true;
	}

	 public boolean updateOneTransfers(TransferInsertVO cls, int transferId) throws Exception 
	{
		boolean result = false;
		PreparedStatement  pre  = null;
		PreparedStatement  pupd = null;
		ResultSet res           = null;
		String  ParentTransfer  = StringUtils.EMPTY;
		try
		{
			HashMap<String, Object> hash = cls.getValues();
			String query  = prepareUpdateQuery(hash);
			pre = dbInitial.getConnection().prepareStatement(query); 
			
				HashMap<String, Object> hashValues = cls.getValues();
				int a = 1;
				for (Entry<String, Object> entry : hashValues.entrySet()) 
				{
					JSONObject obj = (JSONObject) entry.getValue();
					if(String.class.equals(obj.get("TYPE")))
					{
						if(obj.get("VALUE").toString().length() > 0)
						{
							pre.setString(a,(String)obj.get("VALUE"));
						}
						else
						{
							pre.setNull(a, java.sql.Types.VARCHAR);
						}
					}
					else if(int.class.equals(obj.get("TYPE")))
					{
							pre.setInt(a,(int)obj.get("VALUE"));
					}
					else if(Date.class.equals(obj.get("TYPE")))
					{
							pre.setDate(a,(Date)obj.get("VALUE"));
					}
					a++;
				}
			pre.setInt(a, transferId);	
			result = pre.execute();;
		}
		catch(Exception e)
		{
			e.printStackTrace();
			throw new Exception();
		}
		finally
		{
			DBUtil.closePrepareStatement(pre);
		}
		return result;
	}
	 
	 
	 public boolean reactivateCorrespondence(String token, String reactivateGridList)  throws Exception
	  {
		 boolean result = false;
		 Statement st = null;
	     String documentId = "";
	     String transferId = "";
		    
	     JSONObject jsnobject = new JSONObject(reactivateGridList);
	     JSONArray jsonArray = jsnobject.getJSONArray("reactivateGridList");
	     JSONObject explrObject = null;
	     try
		 {
	    	 for (int i = 0; i < jsonArray.length(); i++)
		     {
			      explrObject = jsonArray.getJSONObject(i);
			      documentId = (String)explrObject.get("documentId");
			      transferId = (String)explrObject.get("transferId");
			      st = dbInitial.getConnection().createStatement();
			      st.addBatch("UPDATE CTS_TRANSFER set CLOSEDBY_ID = '', TRANSFER_STATUS= 'Inbox'   WHERE DKEY  = "+transferId);
			      st.addBatch("UPDATE CSFOLDER set STATUS = 'Created',IS_ARCHIVED = null  WHERE DKEY  = "+documentId);

			      int[] results = st.executeBatch(); 
				  result = true;
		     }
		  }
	     	catch(Exception e)
			{
				e.printStackTrace();
			    throw new Exception();
			}
			finally
			{
				DBUtil.closeStatement(st);
			}
			return result;
	  }
	
}
