package es.rest;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.definitions.ObjectList;
import es.cls.coreext.definitions.ObjectsFactory;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.notificationservice.CTSNotificationService;
import es.cls.ctsc.objects.CSUserRoleView;
import es.cls.ctsc.objects.CTSExternalOrganization;
import es.cls.ctsc.objects.CTSExternalUser;
import es.cls.ctsc.objects.CTSGroupDetails;
import es.cls.ctsc.objects.CTSPendingNotifications;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.transfer.Recepient;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.MOMRAUtils;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;

public class TransferDocument {
	public static String createMultiTransfers(String data) throws Exception
	  {
	    String retVal = "";
	    JSONObject jsonTrans = null;
	    Recepient.ActorType actorType = null;
	    ArrayList<Recepient> recepient = new ArrayList<Recepient>();
	    String recName = "";
	    String outMessage = "";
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
	        String originaldocs = jsonTrans.get("Originaldocs").toString();
	        Recepient.TransferType transfType = cced.equalsIgnoreCase("false") ? Recepient.TransferType.TO : Recepient.TransferType.CC;
	       // String publicNote = jsonTrans.get("PublicComment").toString();
	        String subject = jsonTrans.get("Comments").toString();
	        String duedate = jsonTrans.get("TransferDueDate").toString();
	        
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
	        
	        String purpose = jsonTrans.get("Purpose").toString();
	        String priority = jsonTrans.get("Priority").toString();
	        String recId = jsonTrans.get("RecipientGctId").toString();
	        String recIsContact = jsonTrans.has("RecipientIsContact") ? jsonTrans.get("RecipientIsContact").toString() : "";
	        String recIsGroup = jsonTrans.has("RecipientIsGroup") ? jsonTrans.get("RecipientIsGroup").toString() : "";
	        String recIsExternal = jsonTrans.has("isExternal") ? jsonTrans.get("isExternal").toString() : "false";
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
	                TransferData transferData = new TransferData(new Transfer(transferIds[j]), recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
	                		,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,originaldocs);
	                transferData.setDelegateFor(delegate);
	                Transfer t = (Transfer)transferData.createTransfersWebService(user, department).get(0);
	                prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
	                
	                updateFollowup(documentIds[j],transferIds[j],recName);
	              }
	              entityType++;
	              prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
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
	            	Transfer transfer = new Transfer(transferIds[j]);
	              TransferData transferData = new TransferData(transfer, recepient, purpose, priority, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
	            		  ,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,originaldocs);
	              transferData.setDelegateFor(delegate);
	              Transfer t = (Transfer)transferData.createTransfersWebService(user, department).get(0);
	              prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
	              
	              updateFollowup(documentIds[j],transferIds[j],recName);
	            }
	            prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
	            if ((recIsContact != null) && (recIsContact.equalsIgnoreCase("true"))) {
	              recID = recID + "," + recId;
	            } else {
	              depIds = depIds + " , " + recId;
	            }
	            
	            // Send CC for followup department
	            if(transfType == Recepient.TransferType.TO)
	            {
	            	sendCCForFollowup(transferIds, department, user, recName);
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
	            TransferData transferData = new TransferData(new Transfer(transferIds[j]), recepient, priority, purpose, subject, "", CTSUtilities.convertDateFormatTime(duedate), documentIds[j]
	            		,DirectResponsibleId,DeliveryTypeId,PhysicalRecipientId,AttachmentNb,FileNb,physicPaper,originaldocs);
	            transferData.setDelegateFor(delegate);
	            Transfer t = (Transfer)transferData.createTransfersWebService(user, department).get(0);
	            prepareCorrespondenceDataArray(t.getID(), documentIds[j], CurrentCTSPreferences.getCtsUserId(), correspondenceDataArray);
	            
	            updateFollowup(documentIds[j],transferIds[j],recName);
	          }
	          prepareSessionIdList(actorType, recId, activeUserIds, sessionIdArr, correspondenceDataArray);
	        }
	      }
	      
	      /*db = new DBUtil("dPortal");
	      String strSql = " Select distinct COALESCE(privacy,'1') as privacy,(select FIRSTNAME from csuser r where r.dkey = s.userkey)  as firstname From CSUSERROLES s where s.userkey in(" + 
	        recID + ") or s.rolekey in (" + depIds + ")";
	      rs = db.execQuery(strSql);
	      while (rs.next())
	      {
	        int privacyUserRole = Integer.parseInt(rs.getString("PRIVACY"));
	        if (privacyUserRole < Integer.parseInt(privacy))
	        {
	          String firstName = rs.getString("FIRSTNAME");
	          if (!outMessage.contains(firstName)) {
	            outMessage = outMessage + rs.getString("FIRSTNAME") + ",";
	          }
	        }
	      }*/
	      retVal = outMessage;
	      CTSNotificationService.pushNotificationData(null, sessionIdArr, correspondenceDataArray);
	    }
	    catch (Exception e)
	    {
	      e.printStackTrace();
	      retVal = e.getMessage();
	      throw e;
	     
	    }
	    finally
	    {
	      //db.close();
	    }
	    return retVal;
	  }

	
	
	
	public static void prepareCorrespondenceDataArray(String transferId, String documentId, String tranferFrom,
			JSONArray correspondenceDataArray) throws Exception {
		Folder csFolder = new Folder(documentId);
		String referenceNumber = csFolder.getStringAttribute("REFERENCE_NUMBER");
		String label = csFolder.getStringAttribute("LABEL");
		String category = csFolder.getStringAttribute("TYPE");

		Date date = new Date();
		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm a");
		String notificationDate = dateFormat.format(date);
		UserAPI user = new UserAPI(Long.valueOf(tranferFrom).longValue());

		String roleKey = CurrentCTSPreferences.getUserDepartement();

		JSONObject correspondenceDataObject = new JSONObject();

		correspondenceDataObject.put("FolderId", documentId);
		correspondenceDataObject.put("TransferId", transferId);
		correspondenceDataObject.put("ReferenceNumber", referenceNumber);
		correspondenceDataObject.put("Subject", label);
		correspondenceDataObject.put("Category", category);
		correspondenceDataObject.put("TranferFrom", tranferFrom);
		correspondenceDataObject.put("Date", notificationDate);
		correspondenceDataObject.put("RoleKey", roleKey);
		String DepName = "";
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("dPortal");
			String strSQL = "SELECT * FROM CSROLE WHERE Name = '" + roleKey + "'";
			rs = db.execQuery(strSQL);
			while (rs.next()) {
				String aa = CurrentESSession.getPreferedUserLanguage();
				if (CurrentESSession.getPreferedUserLanguage().equals("EN")) {
					DepName = rs.getString("DESCRIPTION");
				} else {
					DepName = rs.getString("DESCRIPTION_" + CurrentESSession.getPreferedUserLanguage());
				}
			}
		} finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
		correspondenceDataObject.put("FullNameEn",
				user.getUser().getUserFirstName() + " " + user.getUser().getUserLastName() + " (" + DepName + ")");

		correspondenceDataArray.put(correspondenceDataObject);
	}

	private static void updateFollowup(String folderId, String transferId, String recName) {
		if (MOMRAUtils.isDepartmentBelongToMinistryOffice(recName)) {
			SqlTool.execute("CTS", "update CTS_TRANSFER css set IS_FOLLOWUP_CLOSED = '1',followup_end_date = sysdate "
					+ "where folder_id = " + folderId + " and TRANSFER_FOLLOWUP = '1' "
					+ "and exists (select 1 from cts_transfer cs where TRANSFER_FOLLOWUP = '1' and cs.folder_id = css.folder_id )");

		}
	}

	public static void prepareSessionIdList(Recepient.ActorType actorType, String recipientId,
			ConcurrentHashMap<String, Vector<String>> activeUserIds, JSONArray sessionIdArr,
			JSONArray correspondenceDataArray) throws Exception {
		ObjectList<CSUserRoleView> userList = null;
		ObjectsFactory<CSUserRoleView> userRoleViewList = null;
		String transferFromUserCode = "";
		if (actorType.equals(Recepient.ActorType.ROLE)) {
			userRoleViewList = new ObjectsFactory(CSUserRoleView.class, "dPortal", "CSUSERROLEVIEW");

			userList = userRoleViewList.listWhere("ROLEKEY ='" + recipientId + "'");
			for (int l = 0; l < userList.size(); l++) {
				String userId = ((CSUserRoleView) userList.get(l)).getStringAttribute("USERDKEY", "");
				if (activeUserIds.get(userId) == null) {
					for (int k = 0; k < correspondenceDataArray.length(); k++) {
						JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);

						CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
								correspondenceObj.getString("FolderId"), correspondenceObj.getString("TransferId"),
								correspondenceObj.getString("Category"), correspondenceObj.getString("ReferenceNumber"),
								correspondenceObj.getString("Subject"), correspondenceObj.getString("TranferFrom"),
								userId, "Correspondence", "", "", correspondenceObj.getString("Date"),
								correspondenceObj.getString("RoleKey"));

						ctsPendingNotifications.update();
					}
				} else {
					Vector<String> sessionIdsVector = (Vector) activeUserIds.get(userId);
					Iterator it = sessionIdsVector.iterator();
					while (it.hasNext()) {
						String sessionId = (String) it.next();
						sessionIdArr.put(sessionId);
					}
					for (int k = 0; k < correspondenceDataArray.length(); k++) {
						JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);

						CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
								correspondenceObj.getString("FolderId"), correspondenceObj.getString("TransferId"),
								correspondenceObj.getString("Category"), correspondenceObj.getString("ReferenceNumber"),
								correspondenceObj.getString("Subject"), correspondenceObj.getString("TranferFrom"),
								userId, "Correspondence", "", "", correspondenceObj.getString("Date"),
								correspondenceObj.getString("RoleKey"));

						ctsPendingNotifications.update();
					}
				}
			}
		} else if (activeUserIds.get(recipientId) == null) {
			for (int k = 0; k < correspondenceDataArray.length(); k++) {
				JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);

				CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
						correspondenceObj.getString("FolderId"), correspondenceObj.getString("TransferId"),
						correspondenceObj.getString("Category"), correspondenceObj.getString("ReferenceNumber"),
						correspondenceObj.getString("Subject"), correspondenceObj.getString("TranferFrom"), recipientId,
						"Correspondence", "", "", correspondenceObj.getString("Date"),
						correspondenceObj.getString("RoleKey"));

				ctsPendingNotifications.update();
			}
		} else {
			Vector<String> sessionIdsVector = (Vector) activeUserIds.get(recipientId);
			Iterator it = sessionIdsVector.iterator();
			while (it.hasNext()) {
				String sessionId = (String) it.next();
				sessionIdArr.put(sessionId);
			}
			for (int k = 0; k < correspondenceDataArray.length(); k++) {
				JSONObject correspondenceObj = correspondenceDataArray.getJSONObject(k);

				CTSPendingNotifications ctsPendingNotifications = new CTSPendingNotifications(
						correspondenceObj.getString("FolderId"), correspondenceObj.getString("TransferId"),
						correspondenceObj.getString("Category"), correspondenceObj.getString("ReferenceNumber"),
						correspondenceObj.getString("Subject"), correspondenceObj.getString("TranferFrom"), recipientId,
						"Correspondence", "", "", correspondenceObj.getString("Date"),
						correspondenceObj.getString("RoleKey"));

				ctsPendingNotifications.update();
			}
		}
	}

	/**
	 * This method sends a CC transfer for followup department in the following
	 * cases: 1- The document priority is high. 2- The transfer is issued from
	 * Ministry office or any department belonging to ministry office. 3- There
	 * is no CC transfer which is already sent to Followup Department.
	 * 
	 * @param transfer
	 * @param department
	 */
	public static void sendCCForFollowup(String[] transferIds, String department, String user, String recipient) {

		try {
			for (String transferId : transferIds) {
				Transfer transfer = new Transfer(transferId);
				Folder folder = transfer.getFolder();
				String folderId = (String) folder.getAttribute("DKEY");
				boolean isDocumentImportant = MOMRAUtils.isDocumentImportant(folderId);

				if (isDocumentImportant) {

					// JSONObject document =
					// CTSBaseDocument.getDocumentById(folderId);
					// String type = (String) document.get("Category");
					// JSONArray recipientArr = (JSONArray)
					// document.get("Recipient");
					// JSONObject recipientObj = (JSONObject)
					// recipientArr.get(0);
					// JSONObject senderObj = (JSONObject)
					// document.get("Sender");
					// String source = (String) senderObj.get("GctId");
					// String target = (String) recipientObj.get("GctId");

					// In case of outgoing, check if document is originally
					// exported from any of department belonging to ministry
					// office, otherwise do the check on the transfer_from
					// department
					/*
					 * if (type.equalsIgnoreCase("Outgoing")) { department =
					 * source; }
					 */
					boolean senderBelongToMinistryOffice = MOMRAUtils.isDepartmentBelongToMinistryOffice(department);
					boolean recipientBelongToMinistryOffice = MOMRAUtils.isDepartmentBelongToMinistryOffice(recipient);
					// If document is from any department belonging to ministry
					// office or belong to maktab serre and transfer is to any
					// department outside ministry office and secret office.
					if ((senderBelongToMinistryOffice || department.equals("8")) && !recipientBelongToMinistryOffice
							&& !recipient.equals("8")) {
						boolean isFollowupCCExist = isFollowupCCExist(folderId);
						if (!isFollowupCCExist) {
							String transferFromDept = department;
							/*
							 * if (type.equalsIgnoreCase("Internal") ||
							 * type.equalsIgnoreCase("Outgoing")) { RoleAPI
							 * roleAPI = new RoleAPI(Long.valueOf(source));
							 * transferFromDept =
							 * roleAPI.getRole().getRoleName(); } else { RoleAPI
							 * roleAPI = new RoleAPI(Long.valueOf(target));
							 * transferFromDept =
							 * roleAPI.getRole().getRoleName(); }
							 */

							String followupDep = MOMRAUtils.getFollowupDepName();
							// Purpose here should be "للمتابعة"
							String priority = (String) folder.getAttribute("PRIORITY");
							ArrayList<Recepient> recipientLst = new ArrayList<Recepient>();
							recipientLst.add(
									new Recepient(Recepient.ActorType.ROLE, followupDep, Recepient.TransferType.CC));
							TransferData transferData = new TransferData(transfer, recipientLst, "3", priority, "", "",
									"", folderId);
							Transfer t = (Transfer) transferData.createTransfers(user, transferFromDept).get(0);

							t.setAttribute("TRANSFER_FOLLOWUP", "1");
							t.save();
						}
					}
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}

	/**
	 * This method checks if there already exists a CC transfer sent to
	 * Follow-up department.
	 * 
	 * @param folderId
	 * @return
	 */
	private static boolean isFollowupCCExist(String folderId) {

		DBUtil dbUtil = null;
		ResultSet rs = null;
		boolean result = false;
		try {
			CTSCService service = (CTSCService) clsStaticData.getService("ctsc");
			String dbname = service.getDBName();
			dbUtil = new DBUtil(dbname);
			String followupDepName = MOMRAUtils.getFollowupDepName();
			String sql = "select * from cts_transfer where transfer_to_dept = '" + followupDepName
					+ "' and transfer_type = 'CC' and folder_id = " + folderId;
			rs = dbUtil.execQuery(sql);
			result = rs.next();
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return result;
	}
	
	
	public static Timestamp getTodayTimestamp() {
		java.util.Date date = null;
		java.sql.Timestamp timeStamp = null;
		try {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(new Date());
			java.sql.Date dt = new java.sql.Date(calendar.getTimeInMillis());
			java.sql.Time sqlTime = new java.sql.Time(calendar.getTime().getTime());
			SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
			date = simpleDateFormat.parse(dt.toString() + " " + sqlTime.toString());
			timeStamp = new java.sql.Timestamp(date.getTime());
		} catch (Exception e) {
		}
		return timeStamp;
	}
	
	
	public static boolean accepttransfers(String transferId, String actionByUser) throws Exception
	{
		boolean succses = false;
		//String transferIds = transferId;
	//	JSONArray transferIdsArray = new JSONArray(transferIds);
		DBUtil db = null;
		StringBuffer sb = new StringBuffer();
		List<Integer> smsList = new ArrayList<Integer>();
		//for (int i = 0 ; i< transferIdsArray.length(); i++)
		//{
			int dkey = Integer.parseInt(transferId);//Integer.parseInt(transferIdsArray.getString(i));
			Transfer transfer = new Transfer(dkey+"");
			LockManager.get().lockCorrespondence(transfer, "", "");
		 
				sb.append(dkey);
	 
			smsList.add(dkey);
		//	callAuditTrail(transfer.getFolderID(), transfer.getID(), "", "", "", "cmd_accepttransfers");
	//	}
		PreparedStatement preparedStatement = null;
		try  {   
			db = new DBUtil("CTS"); 
			
			String sqlTimestampInsertStatement = "UPDATE CTS_TRANSFER set accepted = ? ,accepted_date = ?,accepted_date_hijri = ?,accepted_by=?,accepted_by_id=? where dkey in ("+sb.toString()+")";    
			preparedStatement  = db.getConnection().prepareStatement(sqlTimestampInsertStatement);       
			preparedStatement.setString(1, "1");       
			preparedStatement.setTimestamp(2, getTodayTimestamp()); 
			
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy hh:MM:ss");
			String gregorianOperationTime = dateFormat.format(cal.getTime());
			String acceptDateHijri = PSDManager.convertDateToHijri(gregorianOperationTime);
			
			preparedStatement.setString(3, acceptDateHijri); 
			preparedStatement.setString(4, actionByUser);       //CurrentESSession.getAttributeString("userkey", "")
			preparedStatement.setString(5, 	new UserAPI(actionByUser).getUser().getUserID()+"");
			// (4) execute the sql timestamp insert statement, then shut everything down      
			preparedStatement.executeUpdate();
			succses = true;
			// Send SMS in case the document is incoming and phone number is registered, and the transfer is TO 
			MOMRAUtils.sendSMS(smsList);
		}  
		finally  
		{  
			DBUtil.closePrepareStatement(preparedStatement);  
			DBUtil.close(db);   
		}
	return succses;
	}

}
