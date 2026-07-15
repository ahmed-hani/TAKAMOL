package ects.cls.bo.home.impl;

import java.util.Hashtable;

import org.json.JSONObject;

import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class CustomUserDelegation extends UserDelegations{

	public CustomUserDelegation() throws Exception {
		super();
		// TODO Auto-generated constructor stub
	}

	public CustomUserDelegation(String dKey) throws Exception{
		super(dKey);
	}
	
	public JSONObject saveDelegation(String fromContactGctId, String toContactGctId, String fromDate, String toDate, String canSign, String allEnabled, String draftEnabled, String inboxEnabled, String sentEnabled, String followUpEnabled,String personalEnabled,String copyEnabled,String closedEnabled, String requiredPrivacy, String toDepartmentIds, boolean isEdit , String delegationReason)
   {
     JSONObject jsonRet = new JSONObject();
     String retVal = "0";
     boolean retValEdit = false;
     String StartA = fromDate;
     String EndA = toDate;
     String delegationResult = "0";
     String fromUserCode = null;
        try
        {
       if(fromContactGctId == null || "".equals(fromContactGctId)) { // user delegation
    	   fromUserCode = CurrentCTSPreferences.getCtsUser().toString();
       }
       else { // admin delegation
    	   fromUserCode = new UserAPI(Long.parseLong(fromContactGctId)).getUser().getUserCode().toString();
       }
       
       setAttribute("USER_ID", fromUserCode);
       setAttribute("DELEGATE_ID", new UserAPI(Long.parseLong(toContactGctId)).getUser().getUserCode().toString());
       setAttribute("CANSIGN", canSign);
       setAttribute("ALL_ENABLED", allEnabled);
       setAttribute("DRAFT_ENABLED", draftEnabled);
       setAttribute("INBOX_ENABLED", inboxEnabled);
       setAttribute("SENT_ENABLED", sentEnabled);
       setAttribute("FOLLOWUP_ENABLED", followUpEnabled);
       setAttribute("REQUIRED_PRIVACY", requiredPrivacy);
       setAttribute("DELEGATED_DEPARTMENTS", toDepartmentIds);
       setAttribute("START_DATE", StartA);
       setAttribute("START_HIGRI_DATE", PSDManager.convertDateToHijri(StartA));
       setAttribute("END_DATE", EndA);
       setAttribute("END_HIGRI_DATE", PSDManager.convertDateToHijri(EndA));
       setAttribute("PERSONAL_ENABLED", personalEnabled);
       setAttribute("COPY_ENABLED", copyEnabled);
       setAttribute("CLOSED_ENABLED", closedEnabled);
       setAttribute("DELEGATION_REASON", delegationReason);
       		if (!isEdit)
          {
    	   		delegationResult = checkOverlappingDelegation(CurrentCTSPreferences.getCtsUser(), StartA, EndA);
          }
          else
          {
        	  delegationResult = checkOverlappingDelegationEdit(CurrentCTSPreferences.getCtsUser(), getID(), StartA, EndA);
          }
          
       	  if (delegationResult.equalsIgnoreCase("0"))
          {
	         retVal = "1";
	         retValEdit = true;
	         save();
          }
       	  if (isEdit)
          {
       		 jsonRet.put("EditDelegationResult", retValEdit);
          }
          else {
        	  jsonRet.put("CallDelegationResult", retVal);
          }
       	  
       	  JSONObject data = new JSONObject();
       	  data.put("FROM_USER_CODE", fromUserCode);
       	  data.put("TO_USER_CODE", new UserAPI(Long.parseLong(toContactGctId)).getUser().getUserCode().toString());
       	  data.put("TO_USER_ID", toContactGctId);
       	  data.put("START_HIGRI_DATE", PSDManager.convertDateToHijri(StartA));
       	  data.put("END_HIGRI_DATE", PSDManager.convertDateToHijri(EndA));
       	  if(isEdit)
       		data.put("TYPE", "Edit");
       	  else
       		data.put("TYPE", "New");
       	  
       	 // CTSMail.sendMailForDelegation(data.toString());
        }
        catch (Exception e) {
        		e.printStackTrace();
        }
        	return jsonRet;
      }
	
	
}
