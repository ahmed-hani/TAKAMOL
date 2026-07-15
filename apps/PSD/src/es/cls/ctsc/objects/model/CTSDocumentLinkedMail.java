package es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.db.DBUtil;

public class CTSDocumentLinkedMail {

	private String Date; 
	private String Id;         
	private String LinkedBy;   
	private String LinkedByAr;  
	private String LinkedDocumentId;  
	private String ReferenceNumber;
	private String UserId;
	private String DelegateFor;
	private String TransferId;
	private String DocId;
	private String Direct;
	private String Type;
	
	public String getType() {
		return Type;
	}
	public void setType(String type) {
		Type = type;
	}
	public String getDate() {
		return Date;
	}
	public void setDate(String date) {
		Date = date;
	}
	public String getId() {
		return Id;
	}
	public void setId(String id) {
		Id = id;
	}
	public String getLinkedBy() {
		return LinkedBy;
	}
	public void setLinkedBy(String linkedBy) {
		LinkedBy = linkedBy;
	}
	public String getLinkedByAr() {
		return LinkedByAr;
	}
	public void setLinkedByAr(String linkedByAr) {
		LinkedByAr = linkedByAr;
	}
	public String getLinkedDocumentId() {
		return LinkedDocumentId;
	}
	public void setLinkedDocumentId(String linkedDocumentId) {
		LinkedDocumentId = linkedDocumentId;
	}
	public String getReferenceNumber() {
		return ReferenceNumber;
	}
	public void setReferenceNumber(String referenceNumber) {
		ReferenceNumber = referenceNumber;
	}
	public String getUserId() {
		return UserId;
	}
	public void setUserId(String userId) {
		UserId = userId;
	}
	public String getTransferId() {
		return TransferId;
	}
	public void setTransferId(String TransferIdd) {
		TransferId = TransferIdd;
	}
	public String getDocId() {
		return DocId;
	}
	public void setDocId(String DocIdd) {
		DocId = DocIdd;
	}
	public String getDirect() {
		return Direct;
	}
	public void setDirect(String Directt) {
		Direct = Directt;
	}
	
	
	
	public JSONArray getLinkMailListReverse(String folderId)
	{
		
		String fldId           = null;
		String referenceNumber = null;
		String type 		   = null;
		String label 		   = null;
		String childLink       = null;
		JSONArray array = new JSONArray();
		try
		{
			 LinkedList list  = getLinkedFolderReverse(folderId);
			 for(int i = 0; i < list.size(); i ++)
			 {
				 FOLDERlINKVO fv = (FOLDERlINKVO) list.get(i);
				 
				 childLink        = fv.getLinkFolderId();
					 if(!"".equals(childLink) && childLink != null)
					 {
						 List a = getLinkedFolderReverse(childLink);
						 for (int j = 0 ; j<a.size();j++)
						 {
							 list.add(a.get(j));
						 }
					 }	
			 }
			JSONArray arr =  buildJsonArray(list);
			for(int i = 0 ; i< arr.length();i++)
			{
				JSONObject chilobj  = (JSONObject) arr.get(i);
				Iterator  it =  chilobj.keys();
				while (it.hasNext())
				{
					 String key = (String)it.next();
					 JSONObject json = chilobj.getJSONObject(key);
					 array.put(json);
				}
				
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return array;
	}
	
	
	public JSONArray buildJsonArray(List list) throws JSONException
	{
		JSONArray array = new JSONArray();
		
		for (int i = 0 ; i < list.size();i++)
		{
			FOLDERlINKVO fv = (FOLDERlINKVO) list.get(i);
			JSONObject obj = new JSONObject();
			JSONObject main = new JSONObject();
			JSONObject name = new JSONObject();
			obj.put("id", fv.getFolderId());
			name.put("referenceNumber", fv.getReferenceNumber());
			name.put("type", fv.getType());
			name.put("name", fv.getLabel());
			obj.put("name", name);
			obj.put("parent", 0);
			if(fv.getLinkFolderId() != "" && fv.getLinkFolderId()!=null)
			{
				obj.put("child", fv.getLinkFolderId());
				main.put(fv.getLinkFolderId() , obj);
			}
			else
			{
				obj.put("child","");
				main.put(0+"", obj);
			}
			array.put(main);
			for(int j = 0 ; j< array.length();j++)
			{
				if(array.get(j) != null)
				{
					JSONObject chilobj  = (JSONObject) array.get(j);
					Iterator  it =  chilobj.keys();
					while (it.hasNext())
					{
						 String key = (String)it.next();
						 if(fv.getLinkFolderId() !=null)
						 {
							 if(Integer.parseInt(key) == Integer.parseInt(fv.getFolderId()))
							 {
								 JSONObject json = chilobj.getJSONObject(key);
								 obj.put("parent", json.get("id"));
							 }
						 }
						 else
						 {
							 if(Integer.parseInt(key) == Integer.parseInt(fv.getFolderId()))
							 {
								 JSONObject json = chilobj.getJSONObject(key);
								 obj.put("parent", json.get("id"));
							 }
							 
						 }
						 
					}
				}
			}
		}
		return array;
	}
	
	
	
	public LinkedList getLinkedFolderReverse(String foldId) throws Exception {
		DBUtil db = null;
		ResultSet rs = null;
		LinkedList list  = new LinkedList();
		try
		{
			db = new DBUtil("CTS");
			String sql  = "select REFERENCE_NUMBER , CS.DKEY AS FOLDER_ID ,TYPE, LABEL , LINKED_FOLDER_ID from CSFOLDER cs left join  CTS_FOLDER_LINK cfl on cs.dkey = cfl.FOLDER_ID where cs.dkey ='"+foldId+"'";
			rs = db.execQuery(sql);
			while(rs.next())
			{
				FOLDERlINKVO fv = new FOLDERlINKVO();
				fv.setReferenceNumber(rs.getString("REFERENCE_NUMBER"));
				fv.setFolderId(rs.getString("FOLDER_ID"));
				fv.setType(rs.getString("TYPE"));
				fv.setLabel(rs.getString("LABEL"));
				fv.setLinkFolderId(rs.getString("LINKED_FOLDER_ID"));
				list.add(fv);
			}
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		
		return list;
	}
	
	
	class FOLDERlINKVO
	{
		
		private String ReferenceNumber;
		private String folderId;
		private String type;
		private String label;
		private String linkFolderId;
		public String getReferenceNumber() {
			return ReferenceNumber;
		}
		public void setReferenceNumber(String referenceNumber) {
			ReferenceNumber = referenceNumber;
		}
		public String getFolderId() {
			return folderId;
		}
		public void setFolderId(String folderId) {
			this.folderId = folderId;
		}
		public String getType() {
			return type;
		}
		public void setType(String type) {
			this.type = type;
		}
		public String getLabel() {
			return label;
		}
		public void setLabel(String label) {
			this.label = label;
		}
		public String getLinkFolderId() {
			return linkFolderId;
		}
		public void setLinkFolderId(String linkFolderId) {
			this.linkFolderId = linkFolderId;
		}
	}
	
	
	
	public CTSDocumentLinkedMail(){}
	
}
