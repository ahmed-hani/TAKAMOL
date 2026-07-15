package es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.net.clsMail;
import es.cls.core.pivot.fieldConverter.DateField;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.FolderPrivacy;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.FollowUp;
import es.cls.ctsc.objects.FollowUpComments;
import es.cls.ctsc.objects.FollowUpCorrespondenceLink;
import es.cls.ctsc.objects.FollowUpStatus;
import es.cls.ctsc.objects.FollowUpUsers;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferPriority;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.service.CTSCService;
import es.cls.uri.ESURI;

public class CTSFollowUps
{
	private String Comments;
	private String CompletionDate;
	private String CompletionDateHijri;
	private String CreationDate	;
	private String CreationDateHijri;
	private String CreatorGctId;
	private String DocumentReference;
	private String Documents;
	private String EndDate	;
	private String EndDateHijri;
	private String Id;
	private String Instruction;
	private String Owners;
	private String Priority	;
	private String PriorityText;
	private String Privacy;
	private String PrivacyText;
	private String StartDate;
	private String StartDateHijri	;
	private String Status;
	private String Subject;
	private String TransferId;
	private String StatusText;
	
	public CTSFollowUps()
	{
		super();
		this.Comments = "";
		this.CompletionDate = "";
		this.CompletionDateHijri = "";
		this.CreationDate = "";
		this.CreationDateHijri = "";
		this.CreatorGctId = "";
		this.DocumentReference = "";
		this.Documents = "";
		this.EndDate = "";
		this.EndDateHijri = "";
		this.Id = "";
		this.Instruction = "";
		this.Owners = "";
		this.Priority = "";
		this.PriorityText = "";
		this.Privacy = "";
		this.PrivacyText = "";
		this.StartDate = "";
		this.StartDateHijri = "";
		this.Status = "";
		this.Subject = "";
		this.TransferId = "";
		this.StatusText = "";
	}

	public CTSFollowUps(FollowUp followUp ) throws Exception
	{
		super();
		FollowUpCorrespondenceLink FUCL = new FollowUpCorrespondenceLink().getFollowUpLinkByFUId(followUp.getID()).get(0);
		
		
		this.CompletionDate = CTSUtilities.convertDateFormat(followUp.getAttribute(FollowUp.Table.FU_COMPLETIONDATE).toString());
		this.CompletionDateHijri = null;
		this.CreationDate = followUp.getAttribute(FollowUp.Table.FU_CREATIONDATE).toString();
		this.CreationDateHijri = null;
		this.CreatorGctId = followUp.getAttribute(FollowUp.Table.FU_CREATORID).toString();
		String transferId = FollowUpCorrespondenceLink.getDocIdByFUId(followUp.getID());
		FolderTransfer folderTrans = new FolderTransfer().getFolderTransferFromTrans(transferId);
		this.DocumentReference = folderTrans.getAttribute(FolderTransfer.Table.REFERENCE_NUMBER).toString();
//		this.DocumentReference = Correspondence.getReferenceByDocId(docId);
		this.EndDate = CTSUtilities.convertDateFormat(followUp.getAttribute(FollowUp.Table.FU_ENDDATE).toString());
		this.EndDateHijri = null;
		this.Id = followUp.getAttribute(FollowUp.Table.DKEY).toString();
		this.Instruction = followUp.getAttribute(FollowUp.Table.FU_SUMMARY).toString();
		this.PriorityText = TransferPriority.getPriorityNameById(followUp.getStringAttribute(FollowUp.Table.FU_PRIORITYID, ""));
		this.PrivacyText = FolderPrivacy.getPrivacyNameById(followUp.getStringAttribute(FollowUp.Table.FU_PRIVACYID, ""));
		this.StartDate = CTSUtilities.convertDateFormat(followUp.getAttribute(FollowUp.Table.FU_STARTDATE).toString());
		this.StartDateHijri = null;
		Date date = new Date();
		DateFormat endDate = new SimpleDateFormat("dd/MM/yyyy");
		Date enddd = endDate.parse(followUp.getAttribute(FollowUp.Table.FU_ENDDATE).toString());
		
		if(followUp.getAttribute(FollowUp.Table.FU_STATUSID).toString().equalsIgnoreCase("56")){
			if(enddd.getTime() > date.getTime()){
				this.Status = followUp.getAttribute(FollowUp.Table.FU_STATUSID).toString();
				this.StatusText = FollowUpStatus.getFollowUpNameById(followUp.getAttribute(FollowUp.Table.FU_STATUSID).toString());
			}
			else{
				this.Status = "57";
				this.StatusText = "Delayed";				
			}
		}
		else{
			this.Status = followUp.getAttribute(FollowUp.Table.FU_STATUSID).toString();
			this.StatusText = FollowUpStatus.getFollowUpNameById(followUp.getAttribute(FollowUp.Table.FU_STATUSID).toString());
		}
			
		this.Subject = followUp.getAttribute(FollowUp.Table.FU_SUBJECT).toString();
		this.TransferId = FUCL.getAttribute(FollowUpCorrespondenceLink.Table.DOC_ID).toString();
	}

	public String getComments()
	{
		return Comments;
	}

	public void setComments(String Comments)
	{
		this.Comments = Comments;
	}

	public String getCompletionDate()
	{
		return CompletionDate;
	}

	public void setCompletionDate(String CompletionDate)
	{
		this.CompletionDate = CompletionDate;
	}

	public String getCompletionDateHijri()
	{
		return CompletionDateHijri;
	}

	public void setCompletionDateHijri(String CompletionDateHijri)
	{
		this.CompletionDateHijri = CompletionDateHijri;
	}

	public String getCreationDate()
	{
		return CreationDate;
	}

	public void setCreationDate(String CreationDate)
	{
		this.CreationDate = CreationDate;
	}

	public String getCreationDateHijri()
	{
		return CreationDateHijri;
	}

	public void setCreationDateHijri(String CreationDateHijri)
	{
		this.CreationDateHijri = CreationDateHijri;
	}

	public String CreatorGctId()
	{
		return CreatorGctId;
	}
	
	public void setCreatorGctId(String CreatorGctId)
	{
		this.CreatorGctId = CreatorGctId;
	}
	
	public String getDocumentReference()
	{
		return DocumentReference;
	}
	
	public void setDocumentReference(String DocumentReference)
	{
		this.DocumentReference = DocumentReference;
	}
	
	public String getDocuments()
	{
		return Documents;
	}
	
	public void setDocuments(String Documents)
	{
		this.Documents = Documents;
	}
	
	public String getEndDate()
	{
		return EndDate;
	}
	
	public void setEndDate(String EndDate)
	{
		this.EndDate = EndDate;
	}
	
	public String getEndDateHijri()
	{
		return EndDateHijri;
	}
	
	public void setEndDateHijri(String EndDateHijri)
	{
		this.EndDateHijri = EndDateHijri;
	}
	
	public String getId()
	{
		return Id;
	}
	
	public void setId(String Id)
	{
		this.Id = Id;
	}
	
	public String getInstruction()
	{
		return Instruction;
	}
	
	public void setInstruction(String Instruction)
	{
		this.Instruction = Instruction;
	}
	
	public String getOwners()
	{
		return Owners;
	}
	
	public void setOwners(String Owners)
	{
		this.Owners = Owners;
	}
	
	public String getPriority()
	{
		return Priority;
	}
	
	public void setPriority(String Priority)
	{
		this.Priority = Priority;
	}
	
	public String getPriorityText()
	{
		return PriorityText;
	}
	
	public void setPriorityText(String PriorityText)
	{
		this.PriorityText = PriorityText;
	}
	
	public String getPrivacy()
	{
		return Privacy;
	}
	
	public void setPrivacy(String Privacy)
	{
		this.Privacy = Privacy;
	}
	
	public String getPrivacyText()
	{
		return PrivacyText;
	}
	
	public void setPrivacyText(String PrivacyText)
	{
		this.PrivacyText = PrivacyText;
	}
	
	public String getStartDate()
	{
		return StartDate;
	}
	
	public void setStartDate(String StartDate)
	{
		this.StartDate = StartDate;
	}
	
	public String getStartDateHijri()
	{
		return StartDateHijri;
	}
	
	public void setStartDateHijri(String StartDateHijri)
	{
		this.StartDateHijri = StartDateHijri;
	}
	
	public String getStatus()
	{
		return Status;
	}
	
	public void setStatus(String Status)
	{
		this.Status = Status;
	}
	
	public String getSubject()
	{
		return Subject;
	}
	
	public void setSubject(String Subject)
	{
		this.Subject = Subject;
	}

	public JSONArray getFollowUpInbox(String token, String nodeId,	String recordNumber, String pageSize) {
		JSONArray jsonRet = null;
		String statusId = "";
		try{
			statusId = nodeId;
			jsonRet = getInboxNodeRecords(new FollowUp().getFollowUpRecords(statusId,token));
			
		}
		catch (Exception e){
			e.printStackTrace();
		}
		return jsonRet;
	}
	
	private JSONArray getInboxNodeRecords(List<FollowUp> objFollowUp) 
	{
		JSONObject objGridRecord = null;
		JSONArray objRet         = null;
		try
		{
			objRet = new JSONArray();
			for (int i=0;i<objFollowUp.size();i++)
			{ 
				FollowUp followUp = objFollowUp.get(i);
				objGridRecord = CTSUtilities.getJsonObjectData(new CTSFollowUps(followUp));
				FollowUpCorrespondenceLink FUCL = new FollowUpCorrespondenceLink().getFollowUpLinkByFUId(followUp.getID().toString()).get(0);
//				objRet.put(getChildGridRecord(followUp,objGridRecord));
				objGridRecord.put("TransferId", FUCL.getAttribute("DOC_ID"));
		     	objRet.put(objGridRecord);
			}
		}catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return objRet;
	}
	
	
	private JSONObject getFollowUpRecords(FollowUp followUp) 
	{
		JSONObject objGridRecord = null;
		JSONArray objRet         = null;
		try
		{
			objRet = new JSONArray();
			objGridRecord = CTSUtilities.getJsonObjectData(new CTSFollowUps(followUp));
			objRet.put(getChildGridRecord(followUp,objGridRecord));
		}catch (Exception e)
		{
			e.printStackTrace();
		}
		
		return objGridRecord;
	}
	
	
	public JSONObject getChildGridRecord(FollowUp followUp,JSONObject jsonObject) throws Exception
	{
		String privacyId     = "";
		String priorityId     = "";
		JSONObject objPrivacy = null;
		JSONObject objPriority = null;
		JSONArray arrOwners = null;
		JSONArray arrDocuments = null;
		JSONArray jsonArr = null;
		JSONObject jsonObOwners = null;
		JSONObject jsonObOwnerValue = null;
		JSONObject jsonObCorresp = null;
		JSONObject jsonObCorrespValue = null;
		JSONObject jsonOb = null;
		JSONObject jsonObCreator = null;
		String followUpId = followUp.getID();
		List<FollowUpUsers> follUpUsers = null;
		List<FollowUpCorrespondenceLink> follUpCorrLink = null;
		List<FollowUpComments> list = null;
		FollowUpComments FUCmt = null;
		String usercode = "";
		String follUpUserKey = "";
		String follUpUserId = "";
		String follUpDocId = "";
		String follUpCorrespKey = "";
		UserAPI user = null;
		try 
		{
			 jsonArr = new JSONArray();
			 arrOwners = new JSONArray();
			 arrDocuments = new JSONArray();
		     privacyId 	 = followUp.getStringAttribute(FollowUp.Table.FU_PRIVACYID, "");
		     objPrivacy = ( privacyId != null  && !privacyId.isEmpty())?CTSUtilities.getJsonObjectData(new CTSValues(new FolderPrivacy(privacyId)))
		    		 :CTSUtilities.getJsonObjectData(new CTSValues());
		     jsonObject.put("Privacy",objPrivacy);
		     
		     priorityId 	 = followUp.getStringAttribute(FollowUp.Table.FU_PRIORITYID, "");
		     objPriority = ( priorityId != null  && !priorityId.isEmpty())?CTSUtilities.getJsonObjectData(new CTSValues(new TransferPriority(priorityId)))
		    		 :CTSUtilities.getJsonObjectData(new CTSValues());
		     jsonObject.put("Priority",objPriority);
		     
		     follUpUsers = FollowUpUsers.getFollowUpUsersByFUId(followUpId);
		     for(int i = 0 ; i<follUpUsers.size(); i++){
		    	 jsonObOwners = new JSONObject();
		    	 jsonObOwnerValue = new JSONObject();
		    	 follUpUserKey = follUpUsers.get(i).getAttribute(FollowUpUsers.Table.DKEY).toString();
		    	 follUpUserId = follUpUsers.get(i).getAttribute(FollowUpUsers.Table.USERID).toString();
		    	 user = new UserAPI(Long.parseLong(follUpUserId));
		    	 usercode = user.getUser().getUserCode();
		    	 jsonObOwners.put("Key", follUpUserKey);
		    	 jsonObOwnerValue = ( usercode != null  && !usercode.isEmpty())?CTSUtilities.getJsonObjectData(new CTSTransferEntity(usercode,"user"))
			    		 :CTSUtilities.getJsonObjectData(new CTSTransferEntity());
		    	 
		    	 jsonObOwners.put("Value", jsonObOwnerValue);
		    	 
		    	 arrOwners.put(jsonObOwners);
		     }
		     jsonObject.put("Owners", arrOwners);
		     
		     follUpCorrLink = new FollowUpCorrespondenceLink().getFollowUpLinkByFUId(followUpId);
		     for(int i = 0 ; i<follUpCorrLink.size(); i++){
		    	 jsonObCorresp = new JSONObject();
		    	 jsonObCorrespValue = new JSONObject();
		    	 follUpCorrespKey = follUpCorrLink.get(i).getAttribute(FollowUpCorrespondenceLink.Table.DKEY).toString();
		    	 follUpDocId = follUpCorrLink.get(i).getAttribute(FollowUpCorrespondenceLink.Table.DOC_ID).toString();
		    	 
		    	 FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromTrans(follUpDocId);
		    	 jsonObCorresp.put("Key", follUpCorrespKey);
		    	 jsonObCorrespValue = ( follUpDocId != null  && !follUpDocId.isEmpty())?CTSUtilities.getJsonObjectData(new CTSBaseDocument(folderTransfer))
			    		 :CTSUtilities.getJsonObjectData(new CTSBaseDocument());
		    	 
		    	 jsonObCorresp.put("Value", jsonObCorrespValue);
		    	 
		    	 arrDocuments.put(jsonObCorresp);
		     }
		     jsonObject.put("Documents", arrDocuments);
		     
		     list = FollowUpComments.getFollowUpCommentsByFUId(followUpId);
			for(int i=0;i<list.size();i++){
				FUCmt = list.get(i);
				jsonOb = new JSONObject();
				jsonObCreator = new JSONObject();
				
				jsonObCreator = ( CurrentESSession.getUserCode() != null  && !CurrentESSession.getUserCode().isEmpty())?CTSUtilities.getJsonObjectData(new CTSTransferEntity(CurrentESSession.getUserCode(),"user"))
			    		 :CTSUtilities.getJsonObjectData(new CTSTransferEntity());
				
				jsonOb.put("Comment", FUCmt.getAttribute(FollowUpComments.Table.COMMENT));
				jsonOb.put("Id", FUCmt.getAttribute(FollowUpComments.Table.DKEY));
				jsonOb.put("Date", CTSUtilities.convertDateFormat(FUCmt.getAttribute(FollowUpComments.Table.DATEADDED).toString()));
				jsonOb.put("Creator", jsonObCreator);

				jsonArr.put(jsonOb);
			}
			jsonObject.put("Comments", jsonArr);
		     
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jsonObject;
	}

	public String addFollowUp(String delegationGctId, String endDate2, String instruction2, String priority2, String privacy2, String startDate2, String subject2, String token, String documents2,String transferId,String correspondenceType) {
		FollowUp followUp = null;
		FollowUpCorrespondenceLink follUpCorrLink = null;
		FollowUpUsers followUpUsers = null;
		String followUpId = "";
		try{
			followUp = new FollowUp();
			followUp.setAttribute(FollowUp.Table.FU_ENDDATE, CTSUtilities.convertDateFormatTime(endDate2));
			followUp.setAttribute(FollowUp.Table.FU_SUMMARY, instruction2);
			followUp.setAttribute(FollowUp.Table.FU_PRIORITYID, priority2);
			followUp.setAttribute(FollowUp.Table.FU_PRIVACYID, privacy2);
			followUp.setAttribute(FollowUp.Table.FU_STARTDATE, CTSUtilities.convertDateFormatTime(startDate2));
			followUp.setAttribute(FollowUp.Table.FU_SUBJECT, subject2);
			followUp.setAttribute(FollowUp.Table.FU_CREATORID, token);
			followUp.setAttribute(FollowUp.Table.User, token);
			followUp.setAttribute(FollowUp.Table.FU_STATUSID, "56");
			if(delegationGctId!="0" && delegationGctId!="")
				followUp.setAttribute(FollowUp.Table.DELEGATE_FOR, delegationGctId);
			
			followUp.save();
			
			followUpId = followUp.getID();
			
			Date date = new Date();
			follUpCorrLink = new FollowUpCorrespondenceLink();
			
			follUpCorrLink.setAttribute(FollowUpCorrespondenceLink.Table.DOC_ID, transferId);
			follUpCorrLink.setAttribute(FollowUpCorrespondenceLink.Table.FU_ID, followUpId);
			follUpCorrLink.setAttribute(FollowUpCorrespondenceLink.Table.LINKDATE, date);
			follUpCorrLink.setAttribute(FollowUpCorrespondenceLink.Table.USERID, token);
			follUpCorrLink.setAttribute(FollowUpCorrespondenceLink.Table.User, token);
			if(delegationGctId!="0" && delegationGctId!="")
				follUpCorrLink.setAttribute(FollowUpCorrespondenceLink.Table.DELEGATE_FOR, delegationGctId);
			follUpCorrLink.save();
			
			followUpUsers = new FollowUpUsers();
			
			followUpUsers.setAttribute(FollowUpUsers.Table.FU_ID, followUpId);
			followUpUsers.setAttribute(FollowUpUsers.Table.USERID, token);
			if(delegationGctId!="0" && delegationGctId!="")
				followUpUsers.setAttribute(FollowUpUsers.Table.DELEGATE_FOR, delegationGctId);
			followUpUsers.save();
			
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		
		return followUpId;
	}

	public JSONObject getFollowUp(String token, String followupId) {

		JSONObject jsonRet = null;
		
		try{
			jsonRet = getFollowUpRecords(new FollowUp(followupId));
			
		}
		catch (Exception e){
			e.printStackTrace();
		}
		return jsonRet;
	}

	public boolean updateFollowUp(String followUpID, String instruction2, String priority2,	String privacy2, String subject2, String token) throws Exception {
		
		boolean success = false;
		
		FollowUp followUp = new FollowUp(followUpID);
		followUp.setAttribute(FollowUp.Table.FU_SUMMARY, instruction2);
		followUp.setAttribute(FollowUp.Table.FU_PRIORITYID, priority2);
		followUp.setAttribute(FollowUp.Table.FU_PRIVACYID, privacy2);
		followUp.setAttribute(FollowUp.Table.FU_SUBJECT, subject2);
		
		followUp.save();
		success = true;
		
		return success;
	}

	public boolean postponeFollowUp(String followupId, String startDate2, String endDate2, String token) throws Exception {

		boolean success = false;
		FollowUp followUp = null;
		try{
		followUp = new FollowUp(followupId);
		followUp.setAttribute(FollowUp.Table.FU_STARTDATE, CTSUtilities.convertDateFormatTime(startDate2));
		followUp.setAttribute(FollowUp.Table.FU_ENDDATE, CTSUtilities.convertDateFormatTime(endDate2));
		followUp.setAttribute(FollowUp.Table.FU_STATUSID, "59");
		
		followUp.save();
		success = true;
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return success;
	}

	public boolean completeFollowUp(String followupId, String token) throws Exception {
		
		boolean success = false;
		
		FollowUp followUp = new FollowUp(followupId);
		followUp.setAttribute(FollowUp.Table.FU_STATUSID, "58");
		followUp.setAttribute(FollowUp.Table.FU_COMPLETIONDATE, new Date());
		
		followUp.save();
		success = true;
		
		return success;
	}

	public boolean cancelFollowUp(String followupId, String token) throws Exception {

		boolean success = false;
		
		FollowUp followUp = new FollowUp(followupId);
		followUp.setAttribute(FollowUp.Table.FU_STATUSID, "3");
		
		followUp.save();
		success = true;
		
		return success;
	}

	public JSONArray availableOwners(String followupId, String token) throws Exception {

		JSONArray jsonArr = null;
		FollowUp followUp = null;
		try{
			followUp = new FollowUp(followupId);
			String creatorId = followUp.getAttribute(FollowUp.Table.FU_CREATORID).toString();
			
			jsonArr= CTSTransferEntity.getAllContactsWithoutCreator(creatorId);
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		return jsonArr;
	}

	public JSONArray addOwner(String followupId, String ownerGctId,	String token) {

		JSONArray jsonArr = null;
		FollowUp followUp = null;
		FollowUpUsers FUUsers = null;
		FollowUpUsers FUUser = null;
		List<FollowUpUsers> list = null;
		JSONObject jsonOb = null;
		JSONObject jsonObValue = null;
		String follUpUserKey = null;
		String follUpUserId = null;
		UserAPI user = null;
		String usercode = null;
		try{
			jsonArr = new JSONArray();
			followUp = new FollowUp(followupId);
			FUUsers = new FollowUpUsers();
			
			FUUsers.setAttribute(FollowUpUsers.Table.FU_ID, followupId);
			FUUsers.setAttribute(FollowUpUsers.Table.USERID, ownerGctId);
			
			FUUsers.save();
			
			list = FollowUpUsers.getFollowUpUsersByFUId(followupId);
			for(int i = 0 ; i<list.size(); i++){
				jsonOb = new JSONObject();
				jsonObValue = new JSONObject();
				FUUser = list.get(i);
				follUpUserKey = FUUser.getAttribute(FollowUpUsers.Table.DKEY).toString();
				follUpUserId = FUUser.getAttribute(FollowUpUsers.Table.USERID).toString();
				user = new UserAPI(Long.parseLong(follUpUserId));
				usercode = user.getUser().getUserCode();
				jsonObValue = ( usercode != null  && !usercode.isEmpty())?CTSUtilities.getJsonObjectData(new CTSTransferEntity(usercode,"user"))
			    		 :CTSUtilities.getJsonObjectData(new CTSTransferEntity());
				
				jsonOb.put("Key", follUpUserKey);
				jsonOb.put("Value", jsonObValue);
				
				jsonArr.put(jsonOb);
			}
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		return jsonArr;
	}

	public JSONArray removeOwner(String followupId, String ownerId,	String token) {

		JSONArray jsonArr = null;
		FollowUpUsers FUUser = null;
		List<FollowUpUsers> list = null;
		JSONObject jsonOb = null;
		JSONObject jsonObValue = null;
		String follUpUserKey = null;
		String follUpUserId = null;
		UserAPI user = null;
		String usercode = null;
		try{
			jsonArr = new JSONArray();
			
			FUUser = FollowUpUsers.getFollowUpUserByFUId(followupId, ownerId);
			FUUser.delete();
			
			list = FollowUpUsers.getFollowUpUsersByFUId(followupId);
			for(int i = 0 ; i<list.size(); i++){
				jsonOb = new JSONObject();
				jsonObValue = new JSONObject();
				FUUser = list.get(i);
				follUpUserKey = FUUser.getAttribute(FollowUpUsers.Table.DKEY).toString();
				follUpUserId = FUUser.getAttribute(FollowUpUsers.Table.USERID).toString();
				user = new UserAPI(Long.parseLong(follUpUserId));
				usercode = user.getUser().getUserCode();
				jsonObValue = ( usercode != null  && !usercode.isEmpty())?CTSUtilities.getJsonObjectData(new CTSTransferEntity(usercode,"user"))
			    		 :CTSUtilities.getJsonObjectData(new CTSTransferEntity());
				
				jsonOb.put("Key", follUpUserKey);
				jsonOb.put("Value", jsonObValue);
				
				jsonArr.put(jsonOb);
			}
			
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		return jsonArr;
	}

	public JSONArray saveComment(String token, String followupId, String comment, String commentId, String delegatedUserGctId) {
		JSONArray jsonArr = null;
		FollowUp followUp = null;
		FollowUpComments FUComments = null;
		List<FollowUpComments> list = null;
		JSONObject jsonOb = null;
		JSONObject jsonObCreator = null;
		FollowUpComments FUCmt = null;
		Date date = null;
		try{
			jsonArr = new JSONArray();
			date = new Date();
			
			if(commentId.equalsIgnoreCase("0")){
				FUComments = new FollowUpComments();
			}
			else{
				FUComments = new FollowUpComments(commentId);
			}
			
			FUComments.setAttribute(FollowUpComments.Table.FU_ID, followupId);
			FUComments.setAttribute(FollowUpComments.Table.USERID, token);
			FUComments.setAttribute("FU_COMMENT", comment);
			FUComments.setAttribute(FollowUpComments.Table.DATEADDED, date);
			
			FUComments.save();
			
			list = FollowUpComments.getFollowUpCommentsByFUId(followupId);
			for(int i=0;i<list.size();i++){
				FUCmt = list.get(i);
				jsonOb = new JSONObject();
				jsonObCreator = new JSONObject();
				
				jsonObCreator = ( CurrentESSession.getUserCode() != null  && !CurrentESSession.getUserCode().isEmpty())?CTSUtilities.getJsonObjectData(new CTSTransferEntity(CurrentESSession.getUserCode(),"user"))
			    		 :CTSUtilities.getJsonObjectData(new CTSTransferEntity());
				
				jsonOb.put("Comment", FUCmt.getAttribute(FollowUpComments.Table.COMMENT));
				jsonOb.put("Id", FUCmt.getAttribute(FollowUpComments.Table.DKEY));
				jsonOb.put("Date", CTSUtilities.convertDateFormat(FUCmt.getAttribute(FollowUpComments.Table.DATEADDED).toString()));
				jsonOb.put("Creator", jsonObCreator);

				jsonArr.put(jsonOb);
			}
		}
		catch (Exception e){
			e.printStackTrace();
		}
		
		
		return jsonArr;
	}

	public JSONArray deleteComment(String token, String followupId,	String commentId, String delegatedUserGctId) {

		FollowUpComments FUcmt = null;
		JSONArray jsonArr = null;
		List<FollowUpComments> list = null;
		JSONObject jsonOb = null;
		JSONObject jsonObCreator = null;
		FollowUpComments FUCmt = null;
		try{
			jsonArr = new JSONArray();
			FUcmt = new FollowUpComments(commentId);
			FUcmt.delete();
			
			list = FollowUpComments.getFollowUpCommentsByFUId(followupId);
			for(int i=0;i<list.size();i++){
				FUCmt = list.get(i);
				jsonOb = new JSONObject();
				jsonObCreator = new JSONObject();
				
				jsonObCreator = ( CurrentESSession.getUserCode() != null  && !CurrentESSession.getUserCode().isEmpty())?CTSUtilities.getJsonObjectData(new CTSTransferEntity(CurrentESSession.getUserCode(),"user"))
			    		 :CTSUtilities.getJsonObjectData(new CTSTransferEntity());
				
				jsonOb.put("Comment", FUCmt.getAttribute(FollowUpComments.Table.COMMENT));
				jsonOb.put("Id", FUCmt.getAttribute(FollowUpComments.Table.DKEY));
				jsonOb.put("Date", CTSUtilities.convertDateFormat(FUCmt.getAttribute(FollowUpComments.Table.DATEADDED).toString()));
				jsonOb.put("Creator", jsonObCreator);

				jsonArr.put(jsonOb);
			}
		}
		catch(Exception e){
			e.printStackTrace();
		}
		
		return jsonArr;
	}

	public JSONArray getFollowUps(String token, String where, String pageSize, String recordNumber) {
		JSONArray jsonAr = null;
		String whereQuery = "";
		String Query = "";
		JSONObject jsonOb = null;
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String FU_ID = "";
		FollowUp followUp = null;
		try{
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			dbUtil = new DBUtil(ctscService.getDBName());
			jsonAr = new JSONArray();
			whereQuery = where;
			Query = "SELECT * FROM FOLLOWUPVIEW WHERE " + whereQuery ; 
			Query += " AND FU_CREATORID = '" + token + "'";
			rs = dbUtil.execQuery(Query);
			
			while(rs.next()){
				FU_ID = rs.getString("DKEY");
				if(!FU_ID.equalsIgnoreCase("")){
					followUp = new FollowUp(FU_ID);
					jsonOb = new JSONObject();
					jsonOb = CTSUtilities.getJsonObjectData(new CTSFollowUps(followUp));
					jsonAr.put(getChildGridRecord(followUp,jsonOb));
//					jsonAr.put(jsonOb);
				}
			}
			
		}
		catch(Exception e){
			e.printStackTrace();
		}
		finally{
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		
		return jsonAr;
	}
	

}