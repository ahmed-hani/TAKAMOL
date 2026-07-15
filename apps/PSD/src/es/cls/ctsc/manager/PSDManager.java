package es.cls.ctsc.manager;


import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HttpsURLConnection;
import javax.servlet.ServletException;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.aspose.words.SaveFormat;
import com.github.msarhan.ummalqura.calendar.UmmalquraCalendar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.HashtableParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.db.transaction.RecordSet;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.bookmark.BookmarkFiller;
import es.cls.ctsc.notificationservice.CTSNotificationService;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSBookmarks;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.CTSExternalUser;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.FolderLink;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.SmsAttribute;
import es.cls.ctsc.objects.transfer.Recepient;
import es.cls.ctsc.objects.transfer.Recepient.ActorType;
import es.cls.ctsc.objects.transfer.Recepient.TransferType;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.objects.transfer.TransferDataSent;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.service.CTSCService;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.fld.FldMigration.CSFOLDER;
import es.cls.fld.Folder;
import es.cls.fld.Item;
import es.cls.fld.Transaction;
import es.cls.pool.TmpFile;

public class PSDManager {

	public static String createMultiTransfersSent(String data)
	  {
	    String retVal = "";
	    JSONObject jsonTrans = null;
	    
	    Recepient.ActorType actorType = null;
	    ArrayList<Recepient> recepient = new ArrayList();
	    String recName = "";
	    
	    String outMessage = "";
	    DBUtil db = null;
	    ResultSet rs = null;
	    try
	    {
	      JSONObject jsonData = new JSONObject(data);
	      JSONArray jsonTransfers = jsonData.getJSONArray("transfers");
	      
	      String token = jsonData.get("token").toString();
	      String delegateUser = jsonData.get("delegateUserGctId").toString();
	      String delegateDept = jsonData.get("delegateStructureGctId").toString();
	      String documentId = jsonData.get("document").toString();
	      String transferId = jsonData.get("parentTransfer").toString();
	      String delegate = jsonData.has("delegateFor") ? jsonData.get("delegateFor").toString() : "";
	      String transferAsCopy = jsonData.getString("transferAsCopy");
	      String[] transferIds = transferId.split(",");
	      String[] documentIds = documentId.split(",");
	      
	      String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
	      String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement();
	      
	      String recID = "0000000 ";
	      String depIds = "000000 ";
	      
	      String privacy = jsonTransfers.getJSONObject(0).getString("correspPrivacyLevel");
	      

	      JSONArray correspondenceDataArray = new JSONArray();
	      JSONArray sessionIdArr = new JSONArray();
	      ConcurrentHashMap<String, Vector<String>> activeUserIds = CTSNotificationService.getActiveUserIds();
	      for (int i = 0; i < jsonTransfers.length(); i++)
	      {		
	        jsonTrans = (JSONObject)jsonTransfers.get(i);
	        String cced = jsonTrans.get("CCed").toString();
	        String physicPaper = jsonTrans.get("PhysicPaper").toString();
	        String originaldocs = jsonTrans.get("OriginalTransfer").toString();
	        Recepient.TransferType transfType = cced.equalsIgnoreCase("false") ? Recepient.TransferType.TO : Recepient.TransferType.CC;
	        String publicNote = jsonTrans.get("PublicComment").toString();
	        String subject = jsonTrans.get("Comments").toString();
	        String duedate = jsonTrans.get("TransferDueDate").toString();
	        String purpose = jsonTrans.get("Purpose").toString();
	        String priority = jsonTrans.get("Priority").toString();
	        String recId = jsonTrans.get("RecipientGctId").toString();
	        String recIsContact = jsonTrans.has("RecipientIsContact") ? jsonTrans.get("RecipientIsContact").toString() : "";
	        String recIsGroup = jsonTrans.has("RecipientIsGroup") ? jsonTrans.get("RecipientIsGroup").toString() : "";
	        String recIsExternal = jsonTrans.has("isExternal") ? jsonTrans.get("isExternal").toString() : "false";
	        
	        String DirectResponsibleId  = "";
	        if(jsonTrans.has("DirectResponsibleId"))
	        {
	        	DirectResponsibleId = jsonTrans.get("DirectResponsibleId").toString();
	        }
	        
	        String PhysicalRecipientId = "";
	        if(jsonTrans.has("PhysicalRecipientId"))
	        {
	        	PhysicalRecipientId = jsonTrans.get("PhysicalRecipientId").toString();
	        }
	        
	        String DeliveryTypeId = "";
	        if(jsonTrans.has("DeliveryTypeId"))
	        {
	        	DeliveryTypeId = jsonTrans.get("DeliveryTypeId").toString();
	        }
	        
	        String AttachmentNb = jsonTrans.get("AttachmentNb").toString();
	        String FileNb = jsonTrans.get("FileNb").toString();
	        String parentTransferDkey = "";
	        if (!recIsExternal.equalsIgnoreCase("true"))
	        {
	          if (recIsGroup.equalsIgnoreCase("true"))
	          {
	            int entityType = 1;
	            while (entityType < 3)
	            {
	              CTSGroupDetails ctsGroupDetails = new CTSGroupDetails();
	              String entityId = ctsGroupDetails.getEntities(recId, String.valueOf(entityType));
	              String[] entityIds = entityId.split(",");
	              actorType = String.valueOf(entityType).equalsIgnoreCase("2") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
	              recepient = new ArrayList();
	              for (int j = 0; j < entityIds.length; j++)
	              {
	                boolean addRec = true;
	                boolean isContact = String.valueOf(entityType).equalsIgnoreCase("2");
	                if (isContact) {
	                  addRec = !new UserAPI(Long.valueOf(entityIds[j]).longValue()).getUser().getUserCode().equalsIgnoreCase(CurrentESSession.getUserCode());
	                }
	                if (addRec)
	                {
	                  recName = String.valueOf(entityType).equalsIgnoreCase("2") ? new UserAPI(Long.valueOf(entityIds[j]).longValue()).getUser().getUserCode() : new RoleAPI(Long.valueOf(entityIds[j]).longValue()).getRole().getRoleName();
	                  Recepient rec = new Recepient(actorType, recName, transfType);
	                  recepient.add(rec);
	                }
	              }
	              for (int j = 0; j < transferIds.length; j++)
	              {
	            	  if (transferAsCopy.equalsIgnoreCase("yes")) {
							parentTransferDkey = transferId;
						} else {
							parentTransferDkey = SqlTool.selectOneString("CTS",
									"SELECT PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY =" + transferIds[j]);
						}	                TransferDataSent transferData = new TransferDataSent(new Transfer(parentTransferDkey), recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j],j, DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,originaldocs);
	                transferData.setDelegateFor(delegate);
	                Transfer t = (Transfer)transferData.createTransfers(user, department,transferAsCopy,physicPaper).get(0);
	                Transfer.prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
	              }
	              entityType++;
	              

	              Transfer.prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
	            }
	          }
	          else
	          {
	            actorType = recIsContact.equalsIgnoreCase("true") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
	            recName = recIsContact.equalsIgnoreCase("true") ? new UserAPI(Long.valueOf(recId).longValue()).getUser().getUserCode() : new RoleAPI(Long.valueOf(recId).longValue()).getRole().getRoleName();
	            Recepient rec = new Recepient(actorType, recName, transfType);
	            recepient = new ArrayList();
	            recepient.add(rec);
	            for (int j = 0; j < transferIds.length; j++)
	            {
	            	if (transferAsCopy.equalsIgnoreCase("yes")) {
						parentTransferDkey = transferId;
					} else {
						parentTransferDkey = SqlTool.selectOneString("CTS",
								"SELECT PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY =" + transferIds[j]);
					}	              TransferDataSent transferData = new TransferDataSent(new Transfer(parentTransferDkey), recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j],j,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,originaldocs);
	              transferData.setDelegateFor(delegate);
	              Transfer t = (Transfer)transferData.createTransfers(user, department,transferAsCopy,physicPaper).get(0);
	              Transfer.prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
	            }
	            Transfer.prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
	            if ((recIsContact != null) && (recIsContact.equalsIgnoreCase("true"))) {
	              recID = recID + "," + recId;
	            } else {
	              depIds = depIds + " , " + recId;
	            }
	          }
	        }
	        else
	        {
	          actorType = recIsContact.equalsIgnoreCase("true") ? Recepient.ActorType.USER : Recepient.ActorType.ROLE;
	          if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("EN")) {
	            recName = recIsContact.equalsIgnoreCase("true") ? new CTSExternalUser(recId).getFullNameEn() : new CTSExternalOrganization(recId).getStringAttribute("ORG_NAME", "");
	          } else {
	            recName = recIsContact.equalsIgnoreCase("true") ? new CTSExternalUser(recId).getFullNameAr() : new CTSExternalOrganization(recId).getStringAttribute("ORG_NAME_AR", "");
	          }
	          Recepient rec = new Recepient(actorType, recId, transfType);          
	          rec.setIsExternal("1");
	          recepient = new ArrayList();
	          recepient.add(rec);
	          for (int j = 0; j < transferIds.length; j++)
	          {
	        	  if (transferAsCopy.equalsIgnoreCase("yes")) {
						parentTransferDkey = transferId;
					} else {
						parentTransferDkey = SqlTool.selectOneString("CTS",
								"SELECT PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY =" + transferIds[j]);
					}	            TransferDataSent transferData = new TransferDataSent(new Transfer(parentTransferDkey), recepient, priority, purpose, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j],j,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,originaldocs);
	            transferData.setDelegateFor(delegate);
	            Transfer t = (Transfer)transferData.createTransfers(user, department,transferAsCopy,physicPaper).get(0);
	            Transfer.prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
	          }
	          Transfer.prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
	        }
	      }
	      db = new DBUtil("dPortal");
	      
	      String strSql = " Select distinct COALESCE(privacy,'1') as privacy,(select FIRSTNAME from csuser r where r.dkey = s.userkey)  as firstname From CSUSERROLES s where s.userkey in(" + 
	        recID + ") or s.rolekey in (" + depIds + ")";
	      rs = db.execQuery(strSql);
	      while (rs.next())
	      {
	        int privacyUserRole = Integer.parseInt(rs.getString("PRIVACY"));
	        if (privacyUserRole < Integer.parseInt(privacy)+privacyUserRole)
	        {
	          String firstName = rs.getString("FIRSTNAME");
	          if (!outMessage.contains(firstName)) {
	            outMessage = outMessage + rs.getString("FIRSTNAME") + ",";
	          }
	        }
	      }
	      retVal = outMessage;
	      


	      CTSNotificationService.pushNotificationData(null, sessionIdArr, correspondenceDataArray);
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	      retVal = e.getMessage();
	    }
	    finally
	    {
	    	DBUtil.close(db);;
	    }
	    return retVal;
	  }
	
	
	
	public String sendToReceivingEntities(String transferId, String note, String documentId, String delegateUser, String delegateDept,String token) throws JSONException 
	{
		
		String retVal = "";
		TransferType transfTypeTO = TransferType.TO;
		TransferType transfTypeCC = TransferType.CC;
		ActorType actorType = ActorType.ROLE;
		ActorType actorTypeUser = ActorType.USER;
		ArrayList<Recepient> recepient = new ArrayList<Recepient>();
		String recName = "";
		FolderTransfer folderTransfer = null;
		Map corresp = null;
		JSONObject data = new JSONObject();
		JSONObject transfers =  new JSONObject();
		data.put("token", token);
		data.put("document", documentId);
		try {
			folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferId);
			corresp = getCorrespondenceVO(documentId);
			String externalTarget = (String) corresp.get("TARGET");
			String type = (String) corresp.get("TYPE");
			boolean isOutgoing = "Outgoing".equalsIgnoreCase(type);
			
			String roleName = null;
			if ("Internal".equalsIgnoreCase(type) || "Incoming".equalsIgnoreCase(type)) {
				RoleAPI targetDep = new RoleAPI(Long.valueOf(externalTarget)); 
				roleName = targetDep.getRole().getRoleName();
			}

			boolean isAmanatChecked= corresp.get("IS_AMANAT_CHECKED") != null ? Boolean.valueOf(corresp.get("IS_AMANAT_CHECKED").toString()) : false;
			String recipientsToBeIgnored="";
			if(isAmanatChecked){
				recipientsToBeIgnored += externalTarget;
			}
			
			String recEntitiesCC = corresp.get("CCINTERNAL") != null ? corresp.get("CCINTERNAL").toString() : "";
			String recExtEntitiesCC = corresp.get("CCEXTERNAL") != null ? corresp.get("CCEXTERNAL").toString() : "";
			// Add external reciever as recipient.
			Recepient extRecipient = new Recepient(ActorType.ROLE, ("Internal".equalsIgnoreCase(type) || "Incoming".equalsIgnoreCase(type) ? roleName : externalTarget), transfTypeTO);
			
			if (isOutgoing)
			{
				extRecipient.setIsExternal("1");
			}
			
			recepient.add(extRecipient);
			String [] recCCIds = recEntitiesCC.split(",");
			String [] recExtId = recExtEntitiesCC.split(",");
			if(!StringUtils.isEmpty(recEntitiesCC) && !recEntitiesCC.equalsIgnoreCase("null")){
				for(String recCCId : recCCIds)
				{
					recName= new RoleAPI(Long.valueOf(recCCId)).getRole().getRoleName();
					Recepient recCC = new Recepient(actorType, recName, transfTypeCC);
					recCC.setIsExternal("0");
					recepient.add(recCC);
					transfers.put("RecipientGctId", recCCId);
		 			transfers.put("RecipientIsContact", "false");
				}
			}
			if(!StringUtils.isEmpty(recExtEntitiesCC) && !recExtEntitiesCC.equalsIgnoreCase("null")){
				for(String rextId : recExtId)
				{
					recName= rextId;
					Recepient recCC = new Recepient(actorType, recName, transfTypeCC);
					recCC.setIsExternal("1");
					recepient.add(recCC);
					transfers.put("RecipientGctId", rextId);
		 			transfers.put("RecipientIsContact", "false");
		 			if(isAmanatChecked)
		 			{
		 				recipientsToBeIgnored += ","+rextId;
		 			}
				}
			}
			
			if (isAmanatChecked) {
				List<String> amanat = getallAmanatDepartmentsExceptInput(recipientsToBeIgnored);
				for (String amana : amanat) {
					recName = amana;
					Recepient recCC = new Recepient(actorType, recName, transfTypeCC);
					recCC.setIsExternal("1");
					recepient.add(recCC);
					transfers.put("RecipientGctId", recName);
					transfers.put("RecipientIsContact", "false");
				}
			}
			
			TransferData transferData = new TransferData( new Transfer(transferId),recepient,"", note,"");
			
			String user = StringUtils.isNotBlank(delegateUser) ? delegateUser : CurrentCTSPreferences.getCtsUser();
			String department = StringUtils.isNotBlank(delegateDept) ? delegateDept : CurrentCTSPreferences.getUserDepartement(); 
 			transferData.createTransfers(user,department);
 			
 			// Send CC for followup department
 			String[] transferIds = new String[1];
 			transferIds[0] = transferId;
 			// In case of outgoing, the recipient always doesn't belong to ministry office so we pass it as N/A
// 			if (isOutgoing)
// 			{
// 				Transfer.sendCCForFollowup(transferIds, department, user, "N/A","1");
// 				if(externalTarget.equalsIgnoreCase("8542")){
// 				Transfer.sendCCForExperts(transferIds, department, user, "N/A",true);
// 				}
// 			}
 			
 			transfers.put("RecipientIsGroup", "");
 			transfers.put("TransferDueDate", "/Date(1487451600000)/");
 			transfers.put("Purpose", 1);
 			data.put("transfers", transfers);
 			
 			// Send outgoing SMS if no SMS is sent before.
 			if (isOutgoing) {
	 			ScheduledThreadPoolExecutor exec = new ScheduledThreadPoolExecutor(1);
	 			exec.schedule(new Runnable(){
	 				public void run() {
	 					try
						{
							HashMap<String, String> outgoingMeta = new HashMap<String, String>();
							SqlTool.selectOneRecordToMap("CTS",
									"select reference_number, CREATION_DATE_HIJRI from csfolder where dkey = "
											+ documentId,
									outgoingMeta);
							List<String> linkedDocuments = PSDUtils.getDirectIndirectLinkedDocumentsForSMS(documentId,
									"Incoming");
							if (!linkedDocuments.isEmpty()) {
								for (String id : linkedDocuments) {
									HashMap<String, String> incomingMeta = new HashMap<String, String>();
									SqlTool.selectOneRecordToMap("CTS",
											"select reference_number, phone_number from csfolder where dkey = " + id,
											incomingMeta);

									String smsText = clsStaticData.transKeyWord("SMSOutgoingText", "AR");
									smsText = smsText.replaceAll("<reference_number>",
											incomingMeta.get("REFERENCE_NUMBER"));
									smsText = smsText.replaceAll("<outgoing_number>",
											outgoingMeta.get("REFERENCE_NUMBER"));

									String externalOrg = SqlTool.selectOneString("CTS",
											"select ORG_NAME_AR from cts_ext_organization where dkey = "
													+ externalTarget);
									smsText = smsText.replaceAll("<transfer_to_dept>", externalOrg);
									smsText = smsText.replaceAll("<transfer_date>",
											outgoingMeta.get("CREATION_DATE_HIJRI"));

									// smsText = URLEncoder.encode(smsText,
									// "UTF-8");
									String guid = "7B918470389EC5FEE053653D500A513D";

									String mobileNum = incomingMeta.get("PHONE_NUMBER");
									// String urlStr =
									// "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy?mobile="
									// + mobileNum
									// + "&msg=" + smsText + "&guid=" + guid +
									// "&userApp=38";
									String urlStr = "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy/Post";

									URL url = new URL(urlStr);
									Gson gson = new GsonBuilder().serializeNulls().create();

									SmsAttribute smsAttribute = new SmsAttribute();
									smsAttribute.setGuid(guid);
									smsAttribute.setMsg(smsText);
									smsAttribute.setMobile(mobileNum);
									smsAttribute.setUserApp("38");
									String json = gson.toJson(smsAttribute);

									HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
									conn.setDoOutput(true);
									conn.setRequestMethod("POST");
									conn.setRequestProperty("Content-Type", "application/json");
									OutputStream os = conn.getOutputStream();
									os.write(json.getBytes());
									os.flush();
									os.close();
									BufferedReader br = new BufferedReader(
											new InputStreamReader((conn.getInputStream())));

									String output;
									System.out.println("Output from Server .... \n");
									while ((output = br.readLine()) != null) {
										System.out.println(output);
									}

									conn.disconnect();

									Hashtable<String, Object> fields = new Hashtable();
									fields.put("LINKEDSMS", "1");

									es.cls.services.CTSCService ctscService = (es.cls.services.CTSCService) clsStaticData
											.getService("ctsc");
									RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER",
											null, null, id, fields);
									record.save();
								}
							}
						}
	 					catch(Exception ex)
	 					{
	 						ex.printStackTrace();
	 					}
	 		        }
	 			}, 1, TimeUnit.SECONDS);
 			}
// 			CTSMail.sendMailForTransfer(data.toString());
		}
		catch(Exception e)
		{
			e.printStackTrace();
			retVal = e.getMessage();
		}
		return retVal;
	}
	
	public static final String convertDateToHijri(String dateS)
	{
		Date date = converStringDate(dateS);
		String dateHijri = "";
		 if(dateS != null && !dateS.isEmpty())
		 {
			 dateHijri = getHijriDate(date,"dd/MM/yyyy");
		 }
		return dateHijri;
	}
	
	
	
	public static String getHijriDate(Date date, String format) {  
	    
	    
	    //UmmalquraCalendar cal = new UmmalquraCalendar();
	    //objTimeOrDate = cal.get(Calendar.DAY_OF_MONTH) + "/"+(cal.get(Calendar.MONTH)+1)+"/"+cal.get(Calendar.YEAR);
	    
	    //Calendar cal = Calendar.getInstance();
	    UmmalquraCalendar cal = new UmmalquraCalendar();
	    cal.setTime(date);
	    String   hijriDate = "";
	    //cal.setTime(date);
	       // This Value is used to give the correct day +- 1 day  
	       //boolean dayTest=true;  
	       //double[] iDate = kuwaiticalendar(dayTest,cal); 
	       if(format.equals(""))
	       {
	        hijriDate = cal.get(Calendar.DAY_OF_MONTH) + "/"+(cal.get(Calendar.MONTH)+1)+"/"+cal.get(Calendar.YEAR);
	       }
	       else
	       {
	        //String month = ((int)iDate[6]+1<=9)?"0"+String.valueOf((int)iDate[6]+1):String.valueOf((int)iDate[6]+1);
	        format    = format.toLowerCase().replace("dd", String.valueOf(new Integer(cal.get(Calendar.DAY_OF_MONTH))));
	        format    = format.toLowerCase().replace("mm", String.valueOf(new Integer(cal.get(Calendar.MONTH)+1)));
	        format    = format.toLowerCase().replace("yyyy", String.valueOf(new Integer(cal.get(Calendar.YEAR))));
	        hijriDate    = format;
	       }
	       return hijriDate;  
	   }
	
	public static final Date converStringDate(String dateS)
	{
		 DateFormat dateFormat = null;
		 Date date = null;
		 try
		 {
			 dateFormat 		=  new SimpleDateFormat("dd/MM/yyyy");
			 if(dateS != null && !dateS.isEmpty())
			 {
				 date 				= dateFormat.parse(dateS);
			 }
		 }
		 catch (ParseException e)
		 {
			 e.printStackTrace();
		 }
		 return date;
	}
	
	public Map getCorrespondenceVO(String documentId)
	{
		Map map = new HashMap<>();
		DBUtil db = null ;
		ResultSet res = null;
		try
		{
			db = new DBUtil("CTS");
			String sql  = "SELECT * FROM CSFOLDER WHERE DKEY = "+documentId;
			res = db.execQuery(sql);
			while(res.next())
			{
				for (int i = 1; i <= res.getMetaData().getColumnCount(); i++)
                {
                   String   key = res.getMetaData().getColumnName(i);
                     key = key.toUpperCase();
                     if (key.isEmpty())
                          continue;
                    String  value = res.getString(key);
                    map.put(key, value);
                }
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		
		return map;
		
	}
	
	
	 public static String NewCorrespondenceByTemplate(String token, String documentCategory, String transferID, String delegatedUserGctId)
			    throws Exception
			  {
			    Transaction trans = new Transaction();
			    String folderId = "";
			    String source = "";
			    String target = "";
			    String sender = "";
			    String receiver = "";
			    String carbonCopy = "";
			    String subject = "";
			    String serviceType = "";
			    String dueDate = "";
			    int serviceId = 0;
			    int senderId = 0;
			    int receiverId = 0;
			    try
			    {
			      Transfer t = new Transfer(transferID);
			      
			      folderId = t.getFolderID();
			      
			      Folder f = t.getFolder();
			      if (f.getAttribute("SOURCE") != null) {
			        source = f.getAttribute("SOURCE").toString();
			      }
			      if (f.getAttribute("TARGET") != null) {
			        target = f.getAttribute("TARGET").toString();
			      }
			      if (f.getAttribute("SENDER") != null)
			      {
			        sender = f.getAttribute("SENDER").toString();
			        senderId = Integer.parseInt(sender);
			      }
			      if (f.getAttribute("RECEIVER") != null)
			      {
			        receiver = f.getAttribute("RECEIVER").toString();
			        receiverId = Integer.parseInt(receiver);
			      }
			      if (t.getAttribute("TRANSFER_SUBJECT") != null) {
			        subject = t.getAttribute("TRANSFER_SUBJECT").toString();
			      }
			      if (f.getAttribute("CARBON_COPY") != null) {
			        carbonCopy = f.getAttribute("CARBON_COPY").toString();
			      }
			      if (f.getAttribute("FOLDER_DUEDATE") != null) {
			        dueDate = f.getAttribute("FOLDER_DUEDATE").toString();
			      }
			      if (f.getAttribute("SERVICE_TYPE") != null)
			      {
			        serviceType = f.getAttribute("SERVICE_TYPE").toString();
			        serviceId = Integer.parseInt(serviceType);
			      }
			      Folder newfold = null;
			      try
			      {
			        HashMap<String, Object> attributes = f.getAttributes();
			        attributes.remove("DKEY");
			        attributes.remove("CREATION_DATE");
			        attributes.remove("CREATION_DATE_HIJRI");
			        
			        newfold = new Folder(attributes);
			        
			        String todayAsString = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
			        String hijriDate = convertDateToHijri(todayAsString);
			        newfold.setAttribute("CREATION_DATE", todayAsString);
			        newfold.setAttribute("CREATION_DATE_HIJRI", hijriDate);
			        newfold.setAttribute("TYPE", documentCategory);
			        
			        RoleAPI targetDep = new RoleAPI(CurrentCTSPreferences.getUserDepartement());
			        if (documentCategory.equalsIgnoreCase("Outgoing"))
			        {
			          newfold.setAttribute("SOURCE", targetDep.getRole().getRoleID());
			          newfold.setAttribute("TARGET", source);
			          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
			          newfold.setAttribute("RECEIVER", senderId == 0 ? "" : Integer.valueOf(senderId));
			        }
			        else
			        {
			          newfold.setAttribute("SOURCE", targetDep.getRole().getRoleID());
			          newfold.setAttribute("TARGET", "");
			          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
			        }
			        newfold.setAttribute("CARBON_COPY", carbonCopy);
			        newfold.setAttribute("SUBJECT", subject);
			        newfold.setAttribute("FOLDER_DUEDATE", dueDate);
			        newfold.setAttribute("REFERENCE_NUMBER", "");
			        
			        newfold.setAttribute("SERVICE_TYPE", serviceId == 0 ? "" : Integer.valueOf(serviceId));
			        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
			          newfold.setAttribute("DELEGATE_FOR", delegatedUserGctId);
			        }
			        newfold.insert(trans);
			        

			        Item[] itemArr = t.getFolder().getItems();
			        for (int i = 0; i < itemArr.length; i++)
			        {
			          Item item = itemArr[i];
			          newfold.addItem(trans, item);
			        }
			        trans.commit();
			      }
			      catch (Exception e)
			      {
			        Transaction.rollback(trans);
			        throw e;
			      }
			      finally
			      {
			        Transaction.close(trans);
			      }
			      FolderLink link = new FolderLink();
			      link.saveLinkedFolder(f.getId(), newfold.getId());
			      FolderLink fl = new FolderLink();
			      List<FolderLink> flList = fl.getLinkedFolder(f.getId());
			      for (int j = 0; j < flList.size(); j++)
			      {
			        FolderLink newLf = new FolderLink();
			        newLf.setAttribute("FOLDER_ID", newfold.getId());
			        newLf.setAttribute("LINKED_FOLDER_ID", ((FolderLink)flList.get(j))
			          .getAttribute("LINKED_FOLDER_ID"));
			        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
			          newLf.setAttribute("DELEGATE_FOR", delegatedUserGctId);
			        }
			        newLf.save();
			      }
			      TransferData tdata = new TransferData(newfold, "", 
			        newfold.getStringAttribute("LABEL"), "");
			      


			      String newTransferId = "";
			      if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("")))
			      {
			        ObjectList<Transfer> transfers = tdata.createTransfers(delegatedUserGctId, CurrentCTSPreferences.getUserDepartement());
			        newTransferId = ((Transfer)transfers.get(0)).getID();
			      }
			      else
			      {
			        ObjectList<Transfer> transfers = tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
			        newTransferId = ((Transfer)transfers.get(0)).getID();
			      }
			      return newfold.getId();
			    }
			    catch (Exception e)
			    {
			      e.printStackTrace();
			    }
			    return "Error";
			  }
			  
			  public static String NewCorrespondenceByTemplate(String token, String documentCategory, String transferID, String delegatedUserGctId, String fromWhere)
			    throws Exception
			  {
			    Transaction trans = new Transaction();
			    String folderId = "";
			    String source = "";
			    String target = "";
			    String sender = "";
			    String receiver = "";
			    String carbonCopy = "";
			    String subject = "";
			    String serviceType = "";
			    String dueDate = "";
			    int serviceId = 0;
			    int senderId = 0;
			    int receiverId = 0;
			    try
			    {
			      Transfer t = new Transfer(transferID);
			      
			      folderId = t.getFolderID();
			      
			      Folder f = t.getFolder();
			      if (f.getAttribute("SOURCE") != null) {
			        source = f.getAttribute("SOURCE").toString();
			      }
			      if (f.getAttribute("TARGET") != null) {
			        target = f.getAttribute("TARGET").toString();
			      }
			      if (f.getAttribute("SENDER") != null)
			      {
			        sender = f.getAttribute("SENDER").toString();
			        senderId = Integer.parseInt(sender);
			      }
			      if (f.getAttribute("RECEIVER") != null)
			      {
			        receiver = f.getAttribute("RECEIVER").toString();
			        receiverId = Integer.parseInt(receiver);
			      }
			      if (t.getAttribute("TRANSFER_SUBJECT") != null) {
			        subject = t.getAttribute("TRANSFER_SUBJECT").toString();
			      }
			      if (f.getAttribute("CARBON_COPY") != null) {
			        carbonCopy = f.getAttribute("CARBON_COPY").toString();
			      }
			      if (f.getAttribute("FOLDER_DUEDATE") != null) {
			        dueDate = f.getAttribute("FOLDER_DUEDATE").toString();
			      }
			      if (f.getAttribute("SERVICE_TYPE") != null)
			      {
			        serviceType = f.getAttribute("SERVICE_TYPE").toString();
			        serviceId = Integer.parseInt(serviceType);
			      }
			      Folder newfold = null;
			      try
			      {
			        HashMap<String, Object> attributes = f.getAttributes();
			        attributes.remove("DKEY");
			        
			        attributes.remove("CREATION_DATE");
			        attributes.remove("CREATION_DATE_HIJRI");
			        
			        newfold = new Folder(attributes);
			        
			        String todayAsString = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
			        String hijriDate = convertDateToHijri(todayAsString);
			        newfold.setAttribute("CREATION_DATE", todayAsString);
			        newfold.setAttribute("CREATION_DATE_HIJRI", hijriDate);
			        
			        newfold.setAttribute("TYPE", documentCategory);
			        RoleAPI targetDep = new RoleAPI(CurrentCTSPreferences.getUserDepartement());
			        if (documentCategory.equalsIgnoreCase("Outgoing"))
			        {
			          newfold.setAttribute("SOURCE", targetDep.getRole().getRoleID());
			          newfold.setAttribute("TARGET", "");
			          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
			          newfold.setAttribute("RECEIVER", senderId == 0 ? "" : Integer.valueOf(senderId));
			        }
			        else
			        {
			          newfold.setAttribute("SOURCE", targetDep.getRole().getRoleID());
			          newfold.setAttribute("TARGET", "");
			          newfold.setAttribute("SENDER", receiverId == 0 ? "" : Integer.valueOf(receiverId));
			        }
			        newfold.setAttribute("CARBON_COPY", carbonCopy);
			        newfold.setAttribute("SUBJECT", subject);
			        newfold.setAttribute("FOLDER_DUEDATE", dueDate);
			        newfold.setAttribute("REFERENCE_NUMBER", "");
			        
			        newfold.setAttribute("SERVICE_TYPE", serviceId == 0 ? "" : Integer.valueOf(serviceId));
			        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
			          newfold.setAttribute("DELEGATE_FOR", delegatedUserGctId);
			        }
			        newfold.insert(trans);
			        

			        Item[] itemArr = t.getFolder().getItems();
			        for (int i = 0; i < itemArr.length; i++)
			        {
			          Item item = itemArr[i];
			          newfold.addItem(trans, item);
			        }
			        trans.commit();
			      }
			      catch (Exception e)
			      {
			        Transaction.rollback(trans);
			        throw e;
			      }
			      finally
			      {
			        Transaction.close(trans);
			      }
			      FolderLink link = new FolderLink();
			      link.saveLinkedFolder(f.getId(), newfold.getId());
			      FolderLink fl = new FolderLink();
			      List<FolderLink> flList = fl.getLinkedFolder(f.getId());
			      for (int j = 0; j < flList.size(); j++)
			      {
			        FolderLink newLf = new FolderLink();
			        newLf.setAttribute("FOLDER_ID", newfold.getId());
			        newLf.setAttribute("LINKED_FOLDER_ID", ((FolderLink)flList.get(j))
			          .getAttribute("LINKED_FOLDER_ID"));
			        if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("0"))) {
			          newLf.setAttribute("DELEGATE_FOR", delegatedUserGctId);
			        }
			        newLf.save();
			      }
			      TransferData tdata = new TransferData(newfold, "", 
			        newfold.getStringAttribute("LABEL"), "");
			      


			      String newTransferId = "";
			      if ((!delegatedUserGctId.equals("0")) && (!delegatedUserGctId.equals("")))
			      {
			        ObjectList<Transfer> transfers = tdata.createTransfers(delegatedUserGctId, CurrentCTSPreferences.getUserDepartement());
			        newTransferId = ((Transfer)transfers.get(0)).getID();
			      }
			      else
			      {
			        ObjectList<Transfer> transfers = tdata.createTransfers(CurrentCTSPreferences.getCtsUser(), CurrentCTSPreferences.getUserDepartement());
			        newTransferId = ((Transfer)transfers.get(0)).getID();
			      }
			      return newfold.getId();
			    }
			    catch (Exception e)
			    {
			      e.printStackTrace();
			    }
			    return "Error";
			  }
	
			  
	private List<String> getallAmanatDepartmentsExceptInput(String recipientsToBeIgnored) throws Exception {

		DBUtil db = null;
		ResultSet rs = null;
		List<String> result = new ArrayList<String>();
		try {
			db = new DBUtil("CTS");
			String sql = "select DKEY from CTS_EXT_ORGANIZATION WHERE IS_AMANA = '1' AND DKEY NOT IN ("+ recipientsToBeIgnored + ")";
			rs = db.execQuery(sql);
			while (rs.next()) {
				result.add(rs.getString("DKEY"));
			}
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}

		return result;
	}
	
	public static void generateTemplatesManually(String documentId, List<String> keysID, List<String> valuesNames,
			File tempFile, String fileName, String token) throws Exception {
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		try {
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			dbUtil = new DBUtil("CTS");
			String query = "select f.*, case when f.type = 'Outgoing' then (select org_name_ar from cts_ext_organization where dkey = f.target) else (select description_ar from "+schema+".csrole where dkey = f.target) end as TARGET_DESC from csfolder f where f.dkey = " + documentId;
			rs = dbUtil.execQuery(query);
			if(rs.next())
			{
				HashtableParams allparams = new HashtableParams();

				for (int i = 0; i < keysID.size(); i++) {
					String fieldName = CTSBookmarks.returnBookmarkValue(keysID.get(i), rs.getString("TYPE"));

					String val = rs.getString(keysID.get(i));
					if (val != null && !val.equalsIgnoreCase("")) {
						allparams.add(fieldName, val);
					} else {
						allparams.add(fieldName,  "");
					}
				}
				
				// Add template files for the original document.
				BookmarkFiller bf = new BookmarkFiller(tempFile);
				File generatedTemplate = bf.fillBookmarks(allparams);
				addTemplateFiles(token,documentId,"Template.pdf",generatedTemplate, "1S");
				
				String IDNames = rs.getString("CARBON_COPY");
				if (IDNames != null &&  IDNames.indexOf(",") > -1) {
					String[] ccDest = IDNames.split(",");
					bf = new BookmarkFiller(tempFile);
	 				for (String cc : ccDest) {
	 					CTSExternalOrganization ctsExternalOrganization = new CTSExternalOrganization(cc);
	 					String ccDesc = String.valueOf(ctsExternalOrganization.getAttribute("ORG_NAME_AR"));
	 					allparams.put("TARGET_DESC", ccDesc);
	 					File generatedCCTemplate = bf.fillBookmarks(allparams);
	 					addTemplateFiles(token,documentId,cc + ".pdf",generatedCCTemplate, "2S");
					}
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
			throw new ServletException("Updating document failed", e);
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	private static void addTemplateFiles(String token, String documentId,String fileName, File wordFile, String attachmentType) throws Exception
	{
		// Save initial version as word document.
		ESDocParams docparams = new ESDocParams(wordFile);
		Attachment attachment = new Attachment();
		docparams.setDocName(wordFile.getName());
		attachment.addGeneratedFile(token, attachmentType, fileName, documentId, docparams, attachmentType.equalsIgnoreCase("1S") ? "C" : "A", false);
		
		// Convert the word to pdf
		FileOutputStream fout = null;
		TmpFile tpFile = TmpFile.createNew(fileName, ".pdf", true);
		fout = new FileOutputStream(tpFile.getFileObject());
		com.aspose.words.Document wordDocument = new com.aspose.words.Document(wordFile.getPath());
		wordDocument.save(fout, SaveFormat.PDF);
		fout.close();
		
		// Save pdf version as latest version.
		ESDocAPI[] esDocAPIs = attachment.getAttachedFiles();
		String csdocId = esDocAPIs[0].getLatestRevision().getId();
		ESDocAPI esDocAPI = new ESDocAPI("dPortal", csdocId);
		ESDocParams esDocParams = new ESDocParams(tpFile.getFileObject());
		esDocParams.setDocName(fileName);
		esDocParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
		
		esDocAPI.lock();
		esDocAPI.addRevision(esDocParams);
		esDocAPI.unlock();
		
		tpFile.delete();
	}
	
	public JSONArray getCorrespByStruct(String token, String category, String fromDate, String toDate, String user, String dept) throws Exception {
		String Query = null ;
		JSONArray jArr = null;
		JSONObject jOb = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			jArr = new JSONArray();
			dbUtil = new DBUtil("CTS");
			
			Query = getFilterForReportByStructure(token,category,fromDate,toDate,user,dept);
			rs= dbUtil.execQuery(Query);
			
			while(rs.next())
			{	
				jOb = new JSONObject();
				String count = rs.getString("CNT");
				String type = rs.getString("TYPE");
				type = clsStaticData.transKeyWord(type, CurrentESSession.getPreferedUserLanguage());
				jOb.put("value",count);
				jOb.put("label", type);
				jArr.put(jOb);
			}
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			dbUtil.close();
			rs.close();
		}
		return jArr;
	}
	
	private static String getFilterForReportByStructure(String token, String category, String fromDate, String toDate, String user, String dept) {
		String filter = " ";
		String Categ = "";
		String fromDateString 	= "";
		String toDateString 	= "";
		String selectedUser = "";
		String selectedDept = "";
		if(!category.equalsIgnoreCase("0"))
		{
			Categ=category;
		}
		if(!fromDate.equalsIgnoreCase(""))
		{
			if (fromDate.charAt(1) == '/') 
				fromDate = "0" + fromDate;
			if (fromDate.charAt(4) == '/') 
				fromDate = fromDate.substring(0,3) + "0" + fromDate.substring(3);
			fromDateString=fromDate;
		}
		if(!toDate.equalsIgnoreCase(""))
		{
			if (toDate.charAt(1) == '/') 
				toDate = "0" + toDate;
			if (toDate.charAt(4) == '/') 
				toDate = toDate.substring(0,3) + "0" + toDate.substring(3);
			toDateString=toDate;
		}
		try
		{
			if(!user.equalsIgnoreCase("0") && !user.equalsIgnoreCase(""))
			{
				selectedUser= user;
			}
			else
			{
				selectedUser = "%%";
			}
						
			if(!dept.equalsIgnoreCase("0") && !dept.equalsIgnoreCase(""))
			{
				selectedDept= dept;
			}
			else
			{
				selectedDept = "%%";
			}
			
			String userOrgAsRecipientFilter = "";
			if(selectedUser.equals("%%") && selectedDept.equals("%%"))
			{
				// there are no selected users or departments
				userOrgAsRecipientFilter = "1=1"; 
			}
			else
			{
				if(selectedUser.equals("%%"))
				{
					userOrgAsRecipientFilter = " t.transfer_from_dept like '" + selectedDept + "'";
				}
				else
				{
					if(selectedDept.equals("%%"))
					{
						userOrgAsRecipientFilter = " t.transfer_from like '" + selectedUser + "'";
					}
					else
					{
						userOrgAsRecipientFilter = " t.transfer_from_dept like '" + selectedDept + "'" + " and t.transfer_from like '" + selectedUser + "'";
					}
				}
			}
			
			filter += 
					"select count(f.dkey) cnt, type"
				   +" from " + CSFOLDER.TableName + " f join cts_transfer t on t.folder_id = f.dkey "
				   +" where  t.parent_transfer is null and " +  userOrgAsRecipientFilter;
				    		
				        	
					if(!Categ.equalsIgnoreCase(""))
					{
						filter+=" and  type = '"+Categ+"' ";
					}
					if(!fromDateString.equalsIgnoreCase(""))
					{
						filter+=" and  TO_DATE(f.CREATION_DATE, 'dd/mm/yyyy')  BETWEEN TO_DATE('"+fromDateString+"', 'dd/mm/yyyy')  AND TO_DATE('"+toDateString+"', 'dd/mm/yyyy')  ";
					}
					filter+=" group by type ";
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return filter;
		
	} 
	
	public JSONArray getCorrespPercentageBAM(String token,String category,String fromDate,String toDate, String department, String user) throws Exception {
		String Query = null ;
		JSONArray jArr = null;
		JSONObject jOb = null;
		DBUtil dbUtil = null;
		CTSCService ctscService = null;
		ResultSet rs = null;
		RoleAPI currentUserRole = null;
		try
		{
			jArr = new JSONArray();
			dbUtil = new DBUtil("CTS");
			Query = getFilterForReportByCorrStatusBAM(token,category,fromDate,toDate,dbUtil.getJDBCDriverInfo().getDBType().getType(),department,user);
			rs= dbUtil.execQuery(Query);
			while(rs.next())
			{	
				jOb = new JSONObject();
				String count = rs.getString("CNT");
				if(count != null){
					String status = rs.getString("TYPE");
					status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
					jOb.put("value",count);
					jOb.put("label", status);
					jArr.put(jOb);
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
			DBUtil.closeRS(rs);
		}
		return jArr;
	}
	
	public static String getFilterForReportByCorrStatusBAM(String token,String Category,String fromDate,String toDate, String dbType, String department, String user) {
		String filter 			= " ";
		String currentUser 		= "";
		String Categ 			= "";
		String currentDep 		= "";
		String fromDateString 	= "";
		String toDateString 	= "";
		RoleAPI currentUserRole = null;
		if(!Category.equalsIgnoreCase("0"))
		{
			Categ=Category;
		}
		if(!fromDate.equalsIgnoreCase(""))
		{
			if (fromDate.charAt(1) == '/') 
				fromDate = "0" + fromDate;
			if (fromDate.charAt(4) == '/') 
				fromDate = fromDate.substring(0,3) + "0" + fromDate.substring(3);
			fromDateString=fromDate;
		}
		if(!toDate.equalsIgnoreCase(""))
		{
			if (toDate.charAt(1) == '/') 
				toDate = "0" + toDate;
			if (toDate.charAt(4) == '/') 
				toDate = toDate.substring(0,3) + "0" + toDate.substring(3);
			toDateString=toDate;
		}
		try
		{
			if(!user.equalsIgnoreCase("0") && !user.equalsIgnoreCase(""))
			{
				currentUser =user;
			}
			else
			{
				currentUser = "%%";
			}
			if(!department.equalsIgnoreCase("0") && !department.equalsIgnoreCase(""))
			{
				currentDep=department;
			}
			else
			{
				currentDep      = "%%";
			}
			filter = generateFilterForReportByCorrBAMOracle( filter, Categ,
					fromDateString, toDateString,currentDep,currentUser);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return filter;
	}
	
	private static String generateFilterForReportByCorrBAMOracle(String filter,
			 String Categ, String fromDateString, String toDateString, String currentDep, String currentUser) {
		CTSCService ctscService = null;
		ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		filter += "select (select count(distinct(t.folder_id)) cnt"
				   +" from " + CSFOLDER.TableName + " f left join cts_transfer t on t.folder_id = f.dkey "
				   +" where ";
			
			filter+="  UPPER(t.transfer_status) = UPPER('Created') ";
					
			if(!Categ.equalsIgnoreCase(""))
			{
				filter+=" and  f.type = '"+Categ+"' ";
			}
			if(!fromDateString.equalsIgnoreCase(""))
			{
				filter+=" and  TO_DATE(f.CREATION_DATE, 'dd/mm/yyyy') BETWEEN TO_DATE('" + fromDateString + "', 'dd/mm/yyyy')  AND TO_DATE('" + toDateString + "', 'dd/mm/yyyy')";
			}
			
			if(!currentUser.equals("%%"))
			{
				filter += " and t.transfer_From = '" + currentUser + "'";
			}
			
			if(!currentDep.equals("%%"))
			{
				filter += " and t.transfer_from_dept = '" + currentDep + "'";
			}
			
			filter+= " ) cnt,'Created' TYPE  from dual union  ";
			
			filter += "select (select count(distinct(t.folder_id)) cnt"
					   +" from " + CSFOLDER.TableName + " f left join cts_transfer t on t.folder_id = f.dkey "
					   +" where ";
				
			filter+="  UPPER(f.status) = UPPER('Created') and UPPER(f.type) <> UPPER('Outgoing') "; 
			filter+="  AND UPPER(t.transfer_status) = UPPER('Inbox') ";
						
			filter+=" AND t.TRANSFER_TYPE LIKE 'TO' ";
			
			if(!Categ.equalsIgnoreCase(""))
			{
				filter+=" and  f.type = '"+Categ+"' ";
			}
			if(!fromDateString.equalsIgnoreCase(""))
			{
				filter+=" and  TO_DATE(f.CREATION_DATE, 'dd/mm/yyyy')  BETWEEN TO_DATE('"+fromDateString+"', 'dd/mm/yyyy') AND TO_DATE('"+toDateString+"', 'dd/mm/yyyy') ";
			}
			
			if(!currentUser.equals("%%"))
			{
				filter += " and transfer_to = '" + currentUser + "'";
			}
			
			if(!currentDep.equals("%%"))
			{
				filter += " and t.transfer_to_dept = '" + currentDep + "'";
			}
			
			filter+= " ) cnt,'Inbox' TYPE  from dual union  ";
				
				
			filter += "select (select count(distinct(t.folder_id))"
						   +" from " + CSFOLDER.TableName  + " f left join cts_transfer t on t.folder_id = f.dkey "
						   +" where ";
			
			if(Categ.equalsIgnoreCase(""))
			{
				filter+=" ((UPPER(f.status) = UPPER('Created') and f.type = 'Outgoing' and t.transfer_status = 'Inbox') OR (UPPER(f.status) = UPPER('Closed')))";
				
				if(!currentUser.equals("%%"))
				{
					filter += " and ((t.transfer_by = '" + currentUser + "' and t.transfer_status = 'Inbox' and f.type = 'Outgoing') OR (t.closedby_id = (select dkey from "+schema+".csuser where usercode = '" + currentUser + "' and f.type <> 'Outgoing')))";
				}
				if(!currentDep.equals("%%"))
				{
					filter += " and ((t.transfer_from_dept = '" + currentDep + "' and t.transfer_status = 'Inbox' and f.type = 'Outgoing') OR (t.closedby_id in (select to_char(ur.userkey) from "+schema+".csuserroles ur left join "+schema+".csuser u on ur.userkey = u.dkey left join "+schema+".csrole r on r.dkey = ur.rolekey where r.name = '" + currentDep + "') and f.type <> 'Outgoing'))";
				}
			}
			else
			{
				if(Categ.equalsIgnoreCase("Outgoing"))
				{
					filter+=" UPPER(f.status) = UPPER('Created') and f.type = 'Outgoing' and t.transfer_status = 'Inbox'";
					
					if(!currentUser.equals("%%"))
					{
						filter += " and t.transfer_by = '" + currentUser + "' ";
					}
					if(!currentDep.equals("%%"))
					{
						filter += " and t.transfer_from_dept = '" + currentDep + "' ";
					}
				}
				else
				{
					filter+=" UPPER(f.status) = UPPER('Closed')";
					if(!Categ.equalsIgnoreCase(""))
					{
						filter+=" and  f.type = '"+Categ+"' ";
					}
					
					if(!currentUser.equals("%%"))
					{
						filter += " and t.closedby_id = (select dkey from "+schema+".csuser where usercode = '" + currentUser + "')";
					}
					
					if(!currentDep.equals("%%"))
					{
						filter += " and t.closedby_id in (select to_char(ur.userkey) from "+schema+".csuserroles ur left join "+schema+".csuser u on ur.userkey = u.dkey left join "+schema+".csrole r on r.dkey = ur.rolekey where r.name = '" + currentDep + "')";
					}
				}
			}
			
			if(!fromDateString.equalsIgnoreCase(""))
			{
				filter+=" and  TO_DATE(f.CREATION_DATE, 'dd/mm/yyyy') BETWEEN TO_DATE('"+fromDateString+"', 'dd/mm/yyyy') AND TO_DATE('"+toDateString+"', 'dd/mm/yyyy')  ";
			}
			
			filter+= " ) cnt,'Closed' TYPE from dual ";
			return filter;
	} 
	
	public JSONArray getCorrespByOverdueDocuments(String token,String Department,String User, String category, String fromDate, String toDate) throws Exception {
		String Query = null ;
		JSONArray jArr = null;
		JSONObject jOb = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			jArr = new JSONArray();
 			dbUtil = new DBUtil("CTS");
			
			Query = getFilterForReportByOverdueDocuments(token,Department,User,category,fromDate,toDate);
			rs= dbUtil.execQuery(Query);
			
			while(rs.next())
			{	
				jOb = new JSONObject();
				String count = rs.getString("CNT");
				String status = rs.getString("STATE");
				status = clsStaticData.transKeyWord(status, CurrentESSession.getPreferedUserLanguage());
				jOb.put("value",count);
				jOb.put("label", status);
				jArr.put(jOb);
			}
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			dbUtil.close();
			rs.close();
		}
		return jArr;
	}
	
	public static String getFilterForReportByOverdueDocuments(String token,String Department,String User, String category, String fromDate, String toDate) throws Exception {
		String filter = " ";
		String currentUser = null;
		String Depart = "";
		String dbType = CurrentESSession.getAttributeString("cts_db_type", "Oracle");
		RoleAPI currentUserRole = null;
		String Categ = "";
		String fromDateString = "";
		String toDateString = "";
		
		if(!category.equalsIgnoreCase("0"))
		{
			Categ=category;
		}
		if(!fromDate.equalsIgnoreCase(""))
		{
			if (fromDate.charAt(1) == '/') 
				fromDate = "0" + fromDate;
			if (fromDate.charAt(4) == '/') 
				fromDate = fromDate.substring(0,3) + "0" + fromDate.substring(3);
			fromDateString=fromDate;
		}
		if(!toDate.equalsIgnoreCase(""))
		{
			if (toDate.charAt(1) == '/') 
				toDate = "0" + toDate;
			if (toDate.charAt(4) == '/') 
				toDate = toDate.substring(0,3) + "0" + toDate.substring(3);
			toDateString=toDate;
		}
		try
		{
			if(!User.equalsIgnoreCase("0") && !User.equalsIgnoreCase(""))
			{
				currentUser =User;
			}
			else
			{
			currentUser = "%%";
			}
			
			if(!Department.equalsIgnoreCase("0") && !Department.equalsIgnoreCase(""))
			{
				Depart = Department;
			}
			else
			{
				Depart = "%%";
			}
			filter = generateOverdueDocOracleQuery(filter, currentUser,Depart,Categ,fromDateString,toDateString);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return filter;
		
	} 
	
	
	private static String generateOverdueDocOracleQuery(String filter, String currentUser, String currentDep, String categ, String fromDateString, String toDateString) throws Exception {
		
		String userOrgAsRecipientFilter = "";
		if(currentUser.equals("%%") && currentDep.equals("%%"))
		{
			// there are no selected users or departments
			userOrgAsRecipientFilter = "1=1"; 
		}
		else
		{
			if(currentUser.equals("%%"))
			{
				userOrgAsRecipientFilter = FolderTransfer.Table.TRANSFER_TO_DEPT + " like '" + currentDep + "'";
			}
			else
			{
				userOrgAsRecipientFilter = FolderTransfer.Table.TRANSFER_TO + " like '" + currentUser + "'";
			}
		}
		
		filter += "select NVL(sum(cnt),0) cnt, 'DueTomorrow' as state from "
				+ " ( "          
				+" select count(distinct folder_id) cnt, transfer_status "
				+ " from " + FolderTransfer.Table.TableName
				+ " where " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and type <> 'Outgoing' " 
				+ " and " + userOrgAsRecipientFilter
				+ " and to_Date("+ FolderTransfer.Table.FOLDER_DUEDATE +", 'dd/mm/yyyy')= trunc(sysdate + 1) ";
		if(!categ.equalsIgnoreCase(""))
		{
			filter+=" and  type = '"+categ+"' ";
		}
		if(!fromDateString.equalsIgnoreCase(""))
		{
			filter+=" and  to_Date(CREATION_DATE, 'dd/mm/yyyy') BETWEEN to_Date('"+fromDateString+"', 'dd/mm/yyyy')  AND to_Date('"+toDateString+"', 'dd/mm/yyyy')";
		}
		filter += " AND TRANSFER_TYPE LIKE 'TO' "
				+ " group by transfer_status "
				+ " ) dueTomorrow"
				+ " union "
				+" select NVL(sum(cnt),0) cnt, 'overdue' as state from " 
				+ " ( "           
				+ " select count(distinct folder_id) cnt, transfer_status "
				+ " from " + FolderTransfer.Table.TableName
				+ " where " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and type <> 'Outgoing' " 
				+ " and " + userOrgAsRecipientFilter
				+ " and (folder_duedate is null or to_date("+ FolderTransfer.Table.FOLDER_DUEDATE +" ,'dd/mm/yyyy') < trunc(sysdate))";
		if(!categ.equalsIgnoreCase(""))
		{
			filter+=" and  type = '"+categ+"' ";
		}
		if(!fromDateString.equalsIgnoreCase(""))
		{
			filter+=" and  to_date(CREATION_DATE ,'dd/mm/yyyy') BETWEEN to_date('"+fromDateString+"' ,'dd/mm/yyyy')  AND to_date('"+toDateString+"' ,'dd/mm/yyyy')";
		}
		filter += " AND TRANSFER_TYPE LIKE 'TO' "
				+ " group by transfer_status "
				+ " ) overdue"
				+ " union "
				+" select NVL(sum(cnt),0) cnt, 'dueToday' as state from " 
				+ " ( "           
				+ " select count(distinct folder_id) cnt, transfer_status "
				+ " from " + FolderTransfer.Table.TableName
				+ " where " + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and type <> 'Outgoing' " 
				+ " and " + userOrgAsRecipientFilter
				+ " and to_date("+ FolderTransfer.Table.FOLDER_DUEDATE +" ,'dd/mm/yyyy') = trunc(sysdate)";
		if(!categ.equalsIgnoreCase(""))
		{
			filter+=" and  type = '"+categ+"' ";
		}
		if(!fromDateString.equalsIgnoreCase(""))
		{
			filter+=" and  to_date(CREATION_DATE ,'dd/mm/yyyy') BETWEEN to_date('"+fromDateString+"' ,'dd/mm/yyyy') AND to_date('"+toDateString+"' ,'dd/mm/yyyy')";
		}
		filter += " AND TRANSFER_TYPE LIKE 'TO' "
				+ " group by transfer_status "
				+ " ) dueToday";
		return filter;
	}

	public boolean holdDocument(String folderId, String holdedByDept, String holdedBy, String comment, String startDate) {
		
		boolean result = true;
		try
		{
			SimpleDateFormat format = new SimpleDateFormat(
				    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US);
				format.setTimeZone(TimeZone.getTimeZone("UTC"));
			Date holdDate = format.parse(startDate);
			
			Hashtable<String, Object> htRecord = new Hashtable<String, Object>();
			htRecord.put("FOLDER_ID", folderId);
			htRecord.put("HOLD_START_DATE", holdDate);
			htRecord.put("HOLDED_BY_DEPT", holdedByDept);
			htRecord.put("HOLDED_BY", holdedBy);
			htRecord.put("HOLD_DESCRIPTION", comment);
			
			Record record = new Record("CTS", "CSFOLDER_HOLD_EVENTS");
			record.addRecord(htRecord, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
			
			DBUtil dbUtil = null;
			try
			{
				dbUtil = new DBUtil("CTS");
				String sql = "update csfolder set is_holded = 1 where dkey = " + folderId;
				dbUtil.executeUpdate(sql);
			}
			finally
			{
				DBUtil.close(dbUtil);
			}
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}
		return result;
	}  
	
	public boolean unholdDocument(String folderId, String comment) {
		
		boolean result = true;
		DBUtil dbUtil = null;
		try
		{
			dbUtil = new DBUtil("CTS");
			DateFormat format = new SimpleDateFormat("MM/dd/yyyy");
			Date today = Calendar.getInstance().getTime();
			String holdEndDate = format.format(today);
			String sqlUpdateHold = "update CSFOLDER_HOLD_EVENTS set hold_end_date = to_date('" + holdEndDate +"','MM/dd/yyyy') , UNHOLD_DESCRIPTION ='"+comment+"'  where dkey = (SELECT MAX (dkey) " + 
					" FROM CSFOLDER_HOLD_EVENTS t_in  WHERE t_in.FOLDER_ID  ="+folderId+") and  folder_id = " + folderId;
			dbUtil.executeUpdate(sqlUpdateHold);
			DBUtil.close(dbUtil);
			
			dbUtil = new DBUtil("CTS");
			String sql = "update csfolder set is_holded = 0 where dkey = " + folderId;
			dbUtil.executeUpdate(sql);
		}
		catch(Exception ex)
		{
			result = false;
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(dbUtil);
		}
		return result;
	}  
	
	public JSONArray getCorrespByOverdueEmDeparments(String token,String Department, String fromDate, String toDate) throws Exception {

		String Query = null ;
		JSONArray jArr = null;
		JSONObject jOb = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;
		try
		{
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
			jArr = new JSONArray();
 			dbUtil = new DBUtil("CTS");
 			StringBuilder  ss=  new StringBuilder("select  distinct( s.PHYSICAL_RECIPIENT),p.REC_NAME_AR , COUNT(CASE s.transfer_status WHEN 'Closed' THEN 1 END) as  Closed,COUNT(CASE s.transfer_status WHEN 'Inbox' THEN 1 END) as inbox From" + 
 					" ( select t1.dkey ,t1.TRANSFER_TO_DEPT ,t1.TRANSFER_STATUS ,t1.PHYSICAL_RECIPIENT From  " + 
 					" cts_transfer t1 join cts_transfer t2 on t2.folder_id = t1.folder_id and t2.parent_transfer = t1.dkey  " + 
 					" where   t1.transfer_type = 'TO'  and t1.transfer_to_dept  IN (select r.NAME from "+ctsSchema+".CTS_ROLE_ORG o " + 
 					" join "+schema+".csrole r on r.name = o.role_name start with o.role_name = '"+Department+"' " + 
 					" connect by prior o.role_name = o.parent_role)   and t2.transfer_type = 'TO'  and  t1.transfer_status = 'Closed'  " + 
 					" and t1.transfer_date between to_date('"+fromDate+"', 'dd/MM/yyyy') and to_date('"+toDate+"', 'dd/MM/yyyy') " + 
 					" and t2.transfer_date between to_date('"+fromDate+"', 'dd/MM/yyyy') and to_date('"+toDate+"', 'dd/MM/yyyy') union " + 
 					" select t4.dkey ,t4.TRANSFER_TO_DEPT ,t4.TRANSFER_STATUS ,t4.PHYSICAL_RECIPIENT From  " + 
 					" cts_transfer t4 where   t4.transfer_type = 'TO'  and t4.transfer_to_dept  IN (select r.NAME from "+ctsSchema+".CTS_ROLE_ORG o" + 
 					" join "+schema+".csrole r on r.name = o.role_name " + 
 					" start with o.role_name = '"+Department+"' connect by prior o.role_name = o.parent_role)   and " + 
 					" t4.transfer_status=  'Inbox'  and t4.transfer_date between to_date('"+fromDate+"', 'dd/MM/yyyy') and to_date('"+toDate+"', 'dd/MM/yyyy')" + 
 					" union select    t3.dkey,t3.TRANSFER_TO_DEPT ,t3.TRANSFER_STATUS ,t3.PHYSICAL_RECIPIENT  From cts_transfer   t3 " + 
 					" where   t3.transfer_type = 'TO'  and   t3.transfer_to_dept  IN (select r.NAME from "+ctsSchema+".CTS_ROLE_ORG o  " + 
 					" join "+schema+".csrole r on r.name = o.role_name start with o.role_name = '"+Department+"' connect by prior o.role_name = o.parent_role)    and  " + 
 					" t3.transfer_status = 'Closed'   and  t3.CLOSEDBY_ID is not  null and t3.transfer_date between to_date('"+fromDate+"', 'dd/MM/yyyy') and to_date('"+toDate+"', 'dd/MM/yyyy')  " + 
 					" ) s  JOIN CTS_PHYSICAL_RECIPIENT p ON s.PHYSICAL_RECIPIENT = p.DKEY GROUP BY s.PHYSICAL_RECIPIENT ,p.REC_NAME_AR  ORDER by  p.REC_NAME_AR");
 			 
 			
		//	Query = getFilterForReportByOverdueDeparments(token,Department,User,category,fromDate,toDate);
			rs= dbUtil.execQuery(ss.toString());
			
			while(rs.next())
			{	
				  
				jOb = new JSONObject();
 				String REC_NAME_AR = rs.getString("REC_NAME_AR");
				String Closed = rs.getString("Closed");
				String inbox = rs.getString("inbox");
  				jOb.put("name", REC_NAME_AR);
				jOb.put("Closed", Closed);
				jOb.put("inbox", inbox);
				jArr.put(jOb);
			}
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			dbUtil.close();
			rs.close();
		}
		return jArr;
	}
	
		public JSONArray getCorrespByOverdueDeparments(String token,String Department, String fromDate, String toDate) throws Exception {
		String Query = null ;
		JSONArray jArr = null;
		JSONObject jOb = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			jArr = new JSONArray();
 			dbUtil = new DBUtil("CTS");
 			StringBuilder  ss=  new StringBuilder("SELECT s.TRANSFER_TO_DEPT,COUNT(CASE s.transfer_status  WHEN 'Closed' THEN 1 END) AS Closed, COUNT( CASE s.transfer_status  WHEN 'Inbox' THEN 1 END) AS inbox,ceil((sum(s.processing_time)/COUNT(case s.counted_in_average when 1 then 1 END)) * 2)/2 as average_processing_time FROM(SELECT t1.dkey ,t1.TRANSFER_TO_DEPT,t1.TRANSFER_STATUS,t1.PHYSICAL_RECIPIENT,nvl(t2.transfer_date - to_date(substr(t1.ACCEPTED_DATE,0,9), 'DD-MON-YY'),1) as processing_time,1 as counted_in_average " + 
 					"From cts_transfer t1 join cts_transfer t2 ON t2.folder_id = t1.folder_id AND t2.parent_transfer  = t1.dkey where t1.transfer_type = 'TO' " + 
 					"AND t1.transfer_to_dept = '"+Department+"' AND t2.transfer_type  = 'TO' AND t1.transfer_status = 'Closed' AND t2.transfer_to_dept <> t2.transfer_from_dept and t1.transfer_date BETWEEN to_date('"+fromDate+"','dd/MM/yyyy')AND to_date('"+toDate+"','dd/MM/yyyy') " + 
 					"AND t2.transfer_date BETWEEN to_date('"+fromDate+"','dd/MM/yyyy')AND to_date('"+toDate+"','dd/MM/yyyy') " + 
 					"UNION SELECT t4.dkey , t4.TRANSFER_TO_DEPT ,t4.TRANSFER_STATUS , " + 
 					"t4.PHYSICAL_RECIPIENT,0 as processing_time,0 as counted_in_average From cts_transfer t4 where t4.transfer_type = 'TO' " + 
 					"AND t4.transfer_to_dept  = '"+Department+"' AND t4.transfer_status   = 'Inbox' " + 
 					"AND t4.transfer_date BETWEEN to_date('"+fromDate+"','dd/MM/yyyy')AND to_date('"+toDate+"','dd/MM/yyyy') UNION SELECT t3.dkey,t3.TRANSFER_TO_DEPT ,t3.TRANSFER_STATUS , t3.PHYSICAL_RECIPIENT,0 as processing_time,0 as counted_in_average From cts_transfer t3 where t3.transfer_type = 'TO' AND t3.transfer_to_dept = '"+Department+"' and t3.transfer_status = 'Closed' AND t3.CLOSEDBY_ID IS NOT null and t3.closedby_id <> 'link' and t3.transfer_date BETWEEN to_date('"+fromDate+"','dd/MM/yyyy')AND to_date('"+toDate+"','dd/MM/yyyy') UNION SELECT t5.dkey,t5.TRANSFER_TO_DEPT ,t5.TRANSFER_STATUS ,t5.PHYSICAL_RECIPIENT, " + 
 					"case when nvl(to_date(fl.date_linked,'dd/MM/yyyy') - to_date(substr(t5.ACCEPTED_DATE,0,9), 'DD-MON-YY'),1) = 0 " + 
 					"then 1 else nvl(to_date(fl.date_linked,'dd/MM/yyyy') - to_date(substr(t5.ACCEPTED_DATE,0,9), 'DD-MON-YY'),1) end as processing_time,1 as counted_in_average From cts_transfer t5 join cts_folder_link fl on t5.foldeR_id = fl.linked_folder_id and fl.ISLINKED = 1 where t5.transfer_type = 'TO' AND t5.transfer_to_dept = '"+Department+"' and t5.transfer_status = 'Closed'AND t5.CLOSEDBY_ID = 'link' and t5.transfer_date BETWEEN to_date('"+fromDate+"','dd/MM/yyyy') AND to_date('"+toDate+"','dd/MM/yyyy') " + 
 					"and to_date(fl.date_linked,'dd/MM/yyyy') between to_date('"+fromDate+"','dd/MM/yyyy')AND to_date('"+toDate+"','dd/MM/yyyy') and fl.islinked = 1) s GROUP BY s.TRANSFER_TO_DEPT");
 			 
 			
		//	Query = getFilterForReportByOverdueDeparments(token,Department,User,category,fromDate,toDate);
			rs= dbUtil.execQuery(ss.toString());
			
			while(rs.next())
			{	

				jOb = new JSONObject();
				String dept = rs.getString("TRANSFER_TO_DEPT");
				String average = rs.getString("average_processing_time");
				String Closed = rs.getString("Closed");
				String inbox = rs.getString("inbox");
 				//jOb.put("dept",dept);
				//jOb.put("average", average);
				jOb.put("label", clsStaticData.transKeyWord("Closed", CurrentESSession.getPreferedUserLanguage()));
				jOb.put("value", Closed);
				jArr.put(jOb);
				jOb = new JSONObject();
				jOb.put("label", clsStaticData.transKeyWord("Inbox", CurrentESSession.getPreferedUserLanguage()));
				jOb.put("value", inbox);
				jArr.put(jOb);

				
			}
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			dbUtil.close();
			rs.close();
		}
		return jArr;
	}
		
		public String updateTemplateDocument(JSONObject formObj, Hashtable ht) throws Exception {
			Iterator<String> keys = formObj.keys();
			Record rec = new Record("CTS", "CSFOLDER_TEMPLATE");
			StringBuffer sb = new StringBuffer();
			while (keys.hasNext()) {
				String key = keys.next();

				if (!key.equalsIgnoreCase("linkReferenceNumber")) {

					if ("folderId".equalsIgnoreCase(key)) 
					{
						if(!"0".equals(formObj.get(key)))
						{
							ht.put("#ukvalue#", formObj.get(key));
						}
					} 
					else if ("folderTemplateId".equalsIgnoreCase(key)) 
					{
						ht.put("#ukvalue#", formObj.get(key));
					}
					else 
					{
						if (!formObj.isNull(key)) 
						{
							if (!key.equals("ISCEDA"))
								ht.put(key, formObj.get(key));
						}

					}
				}
			}
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
			return rec.getFirstKey();
		}
	
		public String updateEscalationDocument(JSONObject formObj, Hashtable ht) throws Exception {
			Iterator<String> keys = formObj.keys();
			Record rec = new Record("CTS", "BRANCH_PROCSDURE");
			StringBuffer sb = new StringBuffer();
			while (keys.hasNext()) {
				String key = keys.next();

				if (!key.equalsIgnoreCase("linkReferenceNumber")) {

					if ("folderId".equalsIgnoreCase(key)) 
					{
						if(!"0".equals(formObj.get(key)))
						{
							ht.put("#ukvalue#", formObj.get(key));
						}
					} 
					else {
						if (!formObj.isNull(key)) {
							if (!key.equals("ISCEDA"))
								ht.put(key, formObj.get(key));
						}

					}
				}
			}
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
			return rec.getFirstKey();
		}
		
		
		public String updateBranchEscalationDocument(JSONObject formObj, Hashtable ht) throws Exception {
			Iterator<String> keys = formObj.keys();
			Record rec = new Record("CTS", "CTS_BRANCH_ESCLATION");
			StringBuffer sb = new StringBuffer();
			while (keys.hasNext()) {
				String key = keys.next();

				if (!key.equalsIgnoreCase("linkReferenceNumber")) {

					if ("folderId".equalsIgnoreCase(key)) 
					{
						if(!"0".equals(formObj.get(key)))
						{
							ht.put("#ukvalue#", formObj.get(key));
						}
					} 
					else {
						if (!formObj.isNull(key)) {
							if (!key.equals("ISCEDA"))
								ht.put(key, formObj.get(key));
						}

					}
				}
			}
			rec.addRecord(ht, new UpdateLinksAndFT());
			rec.execute(new UpdateLinksAndFT());
			return rec.getFirstKey();
		}
}
