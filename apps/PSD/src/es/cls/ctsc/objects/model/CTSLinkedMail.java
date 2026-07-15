package es.cls.ctsc.objects.model;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.sysobjects.UserAPI;
import es.cls.core.sysobjects.UserAPI.candidateUser;
import es.cls.core.tools.ESException;
import es.cls.ctsc.objects.FolderLink;
import es.cls.ctsc.objects.FolderLinkView;
import es.cls.ctsc.objects.FolderTransfer;

public class CTSLinkedMail {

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
	private String Subject;
	private String relation;
	
	public String getRelation() {
		return relation;
	}
	public void setRelation(String relation) {
		this.relation = relation;
	}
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
	public String getSubject() {
		return Subject;
	}
	public void setSubject(String subject) {
		Subject = subject;
	}
	
	public JSONArray getLinkedDocuments(String folderId)
	{
		JSONArray jsonRet = null;
		try {
			jsonRet = new JSONArray();
			List<String> linkedMails = new ArrayList<String>();
			List<FolderLinkView> allLinkedFolders = new FolderLinkView().getLinkedDocument(folderId);
			
			linkedMails.add(String.valueOf(allLinkedFolders.size()));
			jsonRet.put(allLinkedFolders.size());
		}catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	public JSONArray getLinkedMailList(String folderId)
	{
		JSONArray jsonRet = null;
		try {
			jsonRet = new JSONArray();
			List<String> linkedMails = new ArrayList<String>();
			List<FolderLinkView> allLinkedFolders = new FolderLinkView().getLinkedFolder(folderId,folderId);
			for(int i=0;i<allLinkedFolders.size();i++)
			{
				if(!linkedMails.contains(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFolders.get(i))));
				}
				linkedMails.add(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}
			List<FolderLinkView> allLinkedFoldersReverse = new FolderLinkView().getLinkedFolderReverse(folderId,folderId);
			for(int i=0;i<allLinkedFoldersReverse.size();i++)
			{
				if(!linkedMails.contains(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersReverse.get(i),"")));
				}
				linkedMails.add(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}
			List<FolderLinkView> allLinkedFoldersChildren = new FolderLinkView().getLinkedFolderChildren(folderId,folderId);
			for(int i=0;i<allLinkedFoldersChildren.size();i++)
			{				
				if(!linkedMails.contains(allLinkedFoldersChildren.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersChildren.get(i),true)));
				}
				linkedMails.add(allLinkedFoldersChildren.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}
			/*List<FolderLinkView> allLinkedFoldersChildrenReverse = new FolderLinkView().getLinkedFolderChildrenReverse(folderId,folderId);
			for(int i=0;i<allLinkedFoldersChildrenReverse.size();i++)
			{
				if(!linkedMails.contains(allLinkedFoldersChildrenReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersChildrenReverse.get(i),"")));
				}
				linkedMails.add(allLinkedFoldersChildrenReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}*/
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	
	public JSONArray getLinkedMailList(String folderId, String isLink)
	{
		JSONArray jsonRet = null;
		try {
			jsonRet = new JSONArray();
			List<String> linkedMails = new ArrayList<String>();
			List<FolderLinkView> allLinkedFolders = new FolderLinkView().getLinkedFolder(folderId,folderId,isLink);
			for(int i=0;i<allLinkedFolders.size();i++)
			{
				if(!linkedMails.contains(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFolders.get(i))));
				}
				linkedMails.add(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}
			List<FolderLinkView> allLinkedFoldersReverse = new FolderLinkView().getLinkedFolderReverse(folderId,folderId,isLink);
			for(int i=0;i<allLinkedFoldersReverse.size();i++)
			{
				if(!linkedMails.contains(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersReverse.get(i),"")));
				}
				linkedMails.add(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}
			List<FolderLinkView> allLinkedFoldersChildren = new FolderLinkView().getLinkedFolderChildren(folderId,folderId,isLink);
			for(int i=0;i<allLinkedFoldersChildren.size();i++)
			{				
				if(!linkedMails.contains(allLinkedFoldersChildren.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersChildren.get(i),true)));
				}
				linkedMails.add(allLinkedFoldersChildren.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}
			/*List<FolderLinkView> allLinkedFoldersChildrenReverse = new FolderLinkView().getLinkedFolderChildrenReverse(folderId,folderId);
			for(int i=0;i<allLinkedFoldersChildrenReverse.size();i++)
			{
				if(!linkedMails.contains(allLinkedFoldersChildrenReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersChildrenReverse.get(i),"")));
				}
				linkedMails.add(allLinkedFoldersChildrenReverse.get(i).getStringAttribute(FolderLinkView.Table.DKEY, ""));
			}*/
			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	
	
	public JSONArray getLinkedMailList_new(String folderId, String isLink)
	{
		JSONArray jsonRet = null;
		try {
			jsonRet = new JSONArray();
			
			List<String> DirectlinkedMails = new ArrayList<String>();
			List<FolderLinkView> DirectLinkedFolders = new FolderLinkView().getLinkedFolder(folderId,folderId,isLink);
			for(int i=0;i<DirectLinkedFolders.size();i++)
			{
				if(!DirectlinkedMails.contains(DirectLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.DKEY, "")))
				{
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(DirectLinkedFolders.get(i))));
				}
				DirectlinkedMails.add(DirectLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, ""));
			}
			
			List<String> downlinkedMails = new ArrayList<String>();
			List<String> uplinkedMails = new ArrayList<String>();
			List<FolderLinkView> allLinkedFolders = new FolderLinkView().getLinkedFolderChilds(folderId,folderId,isLink);
			for(int i=0;i<allLinkedFolders.size();i++)
			{
				 
				if(! folderId .trim().equalsIgnoreCase(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "")) && !DirectlinkedMails.contains(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "") )  && !downlinkedMails.contains(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "")))
				{
 				
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFolders.get(i),"","child")));
				}
				downlinkedMails.add(allLinkedFolders.get(i).getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, ""));
			}
			List<FolderLinkView> allLinkedFoldersReverse = new FolderLinkView().getLinkedFolderparents(folderId,folderId,isLink);
			for(int i=0;i<allLinkedFoldersReverse.size();i++)
			{
 			
				if(! folderId .trim().equalsIgnoreCase(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.FOLDERID, ""))  && !uplinkedMails.contains(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.FOLDERID, ""))){
					jsonRet.put(CTSUtilities.getJsonObjectData(new CTSLinkedMail(allLinkedFoldersReverse.get(i),"","parent")));
				}
				uplinkedMails.add(allLinkedFoldersReverse.get(i).getStringAttribute(FolderLinkView.Table.FOLDERID, ""));
			}
		 
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	 
	
	public CTSLinkedMail(){}
	
	public CTSLinkedMail(FolderLinkView folderLink) throws Exception
	{
		String usercode = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, ""); 
		String delegateId = "";
		UserAPI uAPI = null;
		String delegateName = "";
		
		try {
			FolderLink fl =new FolderLink(folderLink.getID());
			delegateId = fl.getStringAttribute(FolderLink.Table.DELEGATE_FOR, "");
			if(!delegateId.equalsIgnoreCase("") && !delegateId.equalsIgnoreCase("undefined") ){
				uAPI = new UserAPI(Long.parseLong(delegateId));
				delegateName = uAPI.getUser().getUserAppName();
				DelegateFor = delegateName;
			}
			candidateUser user = null;
			try
			{
				user = new UserAPI(Long.valueOf(usercode)).getUser();
			}catch(Exception e)
			{
				user = new UserAPI(usercode).getUser();
			}
			Date = CTSUtilities.convertDateFormat(folderLink.getStringAttribute(FolderLinkView.Table.DATE_LINKED, "")); 
			Id = folderLink.getStringAttribute(FolderLinkView.Table.DKEY, "");         
			LinkedBy= CTSUtilities.getUserFullName("EN", user);         
			LinkedByAr= CTSUtilities.getUserFullName("AR", user);     
			LinkedDocumentId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");         
			ReferenceNumber= folderLink.getStringAttribute(FolderLinkView.Table.REFERENCE_NUMBER, "");   
			UserId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, "");
			List<FolderTransfer> list = new FolderTransfer().getFolderTransfersFromDoc(folderLink.getStringAttribute(FolderLink.Table.LINKEDFOLDER, ""));
			TransferId = list.get(0).getAttribute(FolderTransfer.Table.TRASNFERCODE).toString();
			DocId = folderLink.getStringAttribute(FolderLinkView.Table.FOLDERID, "");
			Direct = "true";
			Type = folderLink.getStringAttribute(FolderLinkView.Table.TYPE, "");
			Subject = folderLink.getStringAttribute(FolderLinkView.Table.LABEL, "");
		} 
		catch (ESException e) {
			e.printStackTrace();
		}
	}
	
	public CTSLinkedMail(FolderLinkView folderLink,boolean d) throws Exception
	{
		String usercode = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, ""); 
		String delegateId = "";
		UserAPI uAPI = null;
		String delegateName = "";
		
		try {
			FolderLink fl =new FolderLink(folderLink.getID());
			delegateId = fl.getStringAttribute(FolderLink.Table.DELEGATE_FOR, "");
			if(!delegateId.equalsIgnoreCase("") && !delegateId.equalsIgnoreCase("undefined")){
				uAPI = new UserAPI(Long.parseLong(delegateId));
				delegateName = uAPI.getUser().getUserAppName();
				DelegateFor = delegateName;
			}
			candidateUser user = new UserAPI(usercode).getUser();
			Date = CTSUtilities.convertDateFormat(folderLink.getStringAttribute(FolderLinkView.Table.DATE_LINKED, "")); 
			Id = folderLink.getStringAttribute(FolderLinkView.Table.DKEY, "");         
			LinkedBy= CTSUtilities.getUserFullName("EN", user);         
			LinkedByAr= CTSUtilities.getUserFullName("AR", user);     
			LinkedDocumentId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");         
			ReferenceNumber= folderLink.getStringAttribute(FolderLinkView.Table.REFERENCE_NUMBER, "");   
			UserId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, "");
			List<FolderTransfer> list = new FolderTransfer().getFolderTransfersFromDoc(folderLink.getStringAttribute(FolderLink.Table.LINKEDFOLDER, ""));
			TransferId = list.get(0).getAttribute(FolderTransfer.Table.TRASNFERCODE).toString();
			DocId = folderLink.getStringAttribute(FolderLinkView.Table.FOLDERID, "");
			Type = folderLink.getStringAttribute(FolderLinkView.Table.TYPE, "");
			Subject = folderLink.getStringAttribute(FolderLinkView.Table.LABEL, "");
		} 
		catch (ESException e) {
			e.printStackTrace();
		}
	}
	
	public CTSLinkedMail(FolderLinkView folderLink,String empty) throws Exception
	{
		String usercode = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, ""); 
		String delegateId = "";
		UserAPI uAPI = null;
		String delegateName = "";
		
		try {
			FolderLink fl =new FolderLink(folderLink.getID());
			delegateId = fl.getStringAttribute(FolderLink.Table.DELEGATE_FOR, "");
			if(!delegateId.equalsIgnoreCase("")){
				uAPI = new UserAPI(Long.parseLong(delegateId));
				delegateName = uAPI.getUser().getUserAppName();
				DelegateFor = delegateName;
			}
			candidateUser user = new UserAPI(usercode).getUser();
			Date = CTSUtilities.convertDateFormat(folderLink.getStringAttribute(FolderLinkView.Table.DATE_LINKED, "")); 
			Id = folderLink.getStringAttribute(FolderLinkView.Table.DKEY, "");         
			LinkedBy= CTSUtilities.getUserFullName("EN", user);         
			LinkedByAr= CTSUtilities.getUserFullName("AR", user);     
			LinkedDocumentId= folderLink.getStringAttribute(FolderLinkView.Table.FOLDERID, "");         
			UserId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, "");
			List<FolderTransfer> list = new FolderTransfer().getFolderTransfersFromDoc(folderLink.getStringAttribute(FolderLink.Table.FOLDERID, ""));
			TransferId = list.get(list.size()-1).getAttribute(FolderTransfer.Table.TRASNFERCODE).toString();
			ReferenceNumber= list.get(0).getAttribute(FolderTransfer.Table.REFERENCE_NUMBER).toString();
			DocId = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");
			Type = folderLink.getStringAttribute(FolderLinkView.Table.TYPE, "");
			Subject = folderLink.getStringAttribute(FolderLinkView.Table.LABEL, "");
		} 
		catch (ESException e) {
			e.printStackTrace();
		}
	}
	
	public CTSLinkedMail(FolderLinkView folderLink,String empty,String relation) throws Exception
	{
		String usercode = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, ""); 
		String delegateId = "";
		UserAPI uAPI = null;
		String delegateName = "";
		
		try {
			FolderLink fl =new FolderLink(folderLink.getID());
			delegateId = fl.getStringAttribute(FolderLink.Table.DELEGATE_FOR, "");
			if(!delegateId.equalsIgnoreCase("")){
				uAPI = new UserAPI(Long.parseLong(delegateId));
				delegateName = uAPI.getUser().getUserAppName();
				DelegateFor = delegateName;
			}
			candidateUser user = new UserAPI(usercode).getUser();
			Date = CTSUtilities.convertDateFormat(folderLink.getStringAttribute(FolderLinkView.Table.DATE_LINKED, "")); 
			Id = folderLink.getStringAttribute(FolderLinkView.Table.DKEY, "");         
			LinkedBy= CTSUtilities.getUserFullName("EN", user);         
			LinkedByAr= CTSUtilities.getUserFullName("AR", user);    
			if(relation.trim().equalsIgnoreCase("parent")){
				LinkedDocumentId= folderLink.getStringAttribute(FolderLinkView.Table.FOLDERID, "");         
			}else{
				LinkedDocumentId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");         
			}
			UserId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, "");
			String  relationType="LINKED_FOLDER_ID" ;
					if(relation.trim().equalsIgnoreCase("parent")){
						relationType="FOLDER_ID" ;
					}
			List<FolderTransfer> list = new FolderTransfer().getFolderTransfersFromDoc(folderLink.getStringAttribute(relationType, ""));
			TransferId = list.get(list.size()-1).getAttribute(FolderTransfer.Table.TRASNFERCODE).toString();
			ReferenceNumber= list.get(0).getAttribute(FolderTransfer.Table.REFERENCE_NUMBER).toString();
			DocId = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");
			Type = folderLink.getStringAttribute(FolderLinkView.Table.TYPE, "");
			Subject = folderLink.getStringAttribute(FolderLinkView.Table.LABEL, "");
			this.relation=relation ;
		} 
		catch (ESException e) {
			e.printStackTrace();
		}
	}
	
	public CTSLinkedMail(String folderLink_id,String empty,String relation) throws Exception
	{
		FolderLinkView folderLink = new FolderLinkView(folderLink_id);

		String usercode = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, ""); 
		String delegateId = "";
		UserAPI uAPI = null;
		String delegateName = "";
		
		try {
			FolderLink fl =new FolderLink(folderLink.getID());
			delegateId = fl.getStringAttribute(FolderLink.Table.DELEGATE_FOR, "");
			if(!delegateId.equalsIgnoreCase("")){
				uAPI = new UserAPI(Long.parseLong(delegateId));
				delegateName = uAPI.getUser().getUserAppName();
				DelegateFor = delegateName;
			}
			candidateUser user = new UserAPI(usercode).getUser();
			Date = CTSUtilities.convertDateFormat(folderLink.getStringAttribute(FolderLinkView.Table.DATE_LINKED, "")); 
			Id = folderLink.getStringAttribute(FolderLinkView.Table.DKEY, "");         
			LinkedBy= CTSUtilities.getUserFullName("EN", user);         
			LinkedByAr= CTSUtilities.getUserFullName("AR", user);     
			LinkedDocumentId= folderLink.getStringAttribute(FolderLinkView.Table.FOLDERID, "");         
			UserId= folderLink.getStringAttribute(FolderLinkView.Table.LINKED_BY, "");
			String  relationType="LINKED_FOLDER_ID" ;
					if(relation.trim().equalsIgnoreCase("parent")){
						relationType="FOLDER_ID" ;
					}
			List<FolderTransfer> list = new FolderTransfer().getFolderTransfersFromDoc(folderLink.getStringAttribute(relationType, ""));
			TransferId = list.get(list.size()-1).getAttribute(FolderTransfer.Table.TRASNFERCODE).toString();
			ReferenceNumber= list.get(0).getAttribute(FolderTransfer.Table.REFERENCE_NUMBER).toString();
			DocId = folderLink.getStringAttribute(FolderLinkView.Table.LINKED_FOLDER_ID, "");
			Type = folderLink.getStringAttribute(FolderLinkView.Table.TYPE, "");
			Subject = folderLink.getStringAttribute(FolderLinkView.Table.LABEL, "");
			this.relation=relation ;
		} 
		catch (ESException e) {
			e.printStackTrace();
		}
	}
}
