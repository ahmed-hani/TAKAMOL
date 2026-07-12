package ects.cls.bo.correspondence;

import java.io.File;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.transfer.impl.TransferBOImpl;
import ects.cls.dao.FolderDAO;
import ects.cls.dao.LinkDAO;
import ects.cls.dao.PhysicalAttachmentsDAO;
import ects.cls.vo.correspondence.FolderVO;
import ects.cls.vo.correspondence.LinkVO;
import ects.cls.vo.correspondence.PhysicalAttachmentVO;
import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.CTSArchiveStructure;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.UserAPI;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDocParams;
import es.cls.fld.Folder;
import es.cls.services.CTSCService;

public class CorrespondenceBO {
	
	public JSONObject registerDocument(String documentId, Map<String, String> metadata,List<Map<String, String>> linkTableData, List<Map<String, String>> links, boolean isDraft)
	{
		return registerDocument(documentId, metadata, linkTableData, links, isDraft, null, null);
	}
	public JSONObject registerDocument(String documentId, Map<String, String> metadata,List<Map<String, String>> linkTableData, List<Map<String, String>> links, boolean isDraft, JSONArray personsJsonArray, JSONArray casesJsonArray)
	{
		JSONObject result = new JSONObject();
		String referenceNumber = null;
		String decisionRefNumber = null;
		try
		{
			Record record = new Record("CTS", "CSFOLDER");
			
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("#ukvalue#", documentId);
			for(Entry<String, String> entry : metadata.entrySet())
			{
				String code = entry.getKey();
				String value = entry.getValue() == null ? "" : entry.getValue();
				
				metadataObj.put(code, value);
			}
			
			referenceNumber = metadata.get("REFERENCE_NUMBER");
			if(StringUtils.isEmpty(referenceNumber) && !isDraft)
			{
				String docType = metadata.get("TYPE");
				if(links != null && links.size() > 0 && !docType.equalsIgnoreCase("INTERNAL_DRAFT"))
				{
					// Add a copy on the link reference number
					Map<String, String> link = links.get(0);
					
					String linkedFolderId = link.get("LINKED_FOLDER_ID");
					
					Map<String,String> originalDocMeta = new HashMap<String, String>();
					SqlTool.selectOneRecordToMap("CTS", "select COPY_COUNT, REFERENCE_NUMBER, ORIGINAL_DOCUMENT from csfolder where dkey = " + linkedFolderId, originalDocMeta);
					
					String originalDocument = originalDocMeta.get("ORIGINAL_DOCUMENT");
					
					String linkedReferenceNum = "";
					int copyCount = 0;
					if(StringUtils.isEmpty(originalDocument))
					{
						originalDocument = linkedFolderId;
						linkedReferenceNum = originalDocMeta.get("REFERENCE_NUMBER");
						copyCount = Integer.parseInt(originalDocMeta.get("COPY_COUNT"));
					}
					else
					{
						originalDocMeta = new HashMap<String, String>();
						SqlTool.selectOneRecordToMap("CTS", "select COPY_COUNT, REFERENCE_NUMBER from csfolder where dkey = " + originalDocument, originalDocMeta);

						linkedReferenceNum = originalDocMeta.get("REFERENCE_NUMBER");
						copyCount = Integer.parseInt(originalDocMeta.get("COPY_COUNT"));
					}
					
					referenceNumber = linkedReferenceNum + "/" + (++copyCount);
					
					// Update the copy count of the original folder
					SqlTool.execute("CTS", "update csfolder set COPY_COUNT = " + copyCount + " where dkey = " + originalDocument);
					
					metadataObj.put("ORIGINAL_DOCUMENT", originalDocument);
					
					try
					{
						String comments = "{isLinked=" + link.get("ISLINKED") + ", linkId=" + link.get("LINKED_FOLDER_ID") + ", documentId=" + documentId + ", linkedFolderType=" + link.get("LINKED_FOLDER_TYPE") + "}";
						CTSConnectorActions.callAuditTrail(documentId, "", CurrentCTSPreferences.getCtsUserId(), comments, "SAVELINK", "SAVELINK");
					}
					catch(Exception ex)
					{
						ex.printStackTrace();
					}
				}
				else
				{
					// Generate a new reference number
					referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(documentId));
				}
				metadataObj.put("REFERENCE_NUMBER", referenceNumber);
				
				DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
				String date = dateFormatNeeded.format(new Date());
				metadataObj.put("REGISTERED_DATE", date);
				metadataObj.put("REGISTERED_BY", CurrentESSession.getUserCode());
			}
			
			String type = metadata.get("TYPE");
			String serviceType = metadata.get("SERVICE_TYPE");
			if(type != null && (type.equals("Outgoing") || type.equals("Internal"))) {
				if(serviceType != null && (serviceType.equals("12") || serviceType.equals("13"))) {
					decisionRefNumber = SqlTool.selectOneString("CTS", "select DECISION_REFERENCE_NUMBER from csfolder where dkey = " + documentId);
					if(decisionRefNumber == null || decisionRefNumber.isEmpty()) {
						decisionRefNumber = new Transfer().getGeneratedDecisionReferenceNumber(new Folder(documentId));
						metadataObj.put("DECISION_REFERENCE_NUMBER", decisionRefNumber);
					}
				}
				else {
					metadataObj.put("DECISION_REFERENCE_NUMBER", "");
				}
			}
			
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
			
			result.put("REFERENCE_NUMBER", referenceNumber == null ? "" : referenceNumber);
			result.put("DECISION_REFERENCE_NUMBER", decisionRefNumber);
			result.put("DOCUMENT_ID", record.getFirstKey());
			
			if(linkTableData != null && linkTableData.size() > 0)
			{
				for(Map<String, String> item : linkTableData)
				{
					SqlTool.execute(item.get("dbName"), "delete from " + item.get("linkTable") + " where " + item.get("linkKey") + " = " + record.getFirstKey());
					
					Record othersRec = new Record(item.get("dbName"), item.get("linkTable"));
					
					Hashtable<String, Object> recordMetadata = new Hashtable<String, Object>();
					recordMetadata.put(item.get("linkKey"), record.getFirstKey());
					recordMetadata.put(item.get("linkColumn"), item.get("value"));
					
					othersRec.addRecord(recordMetadata, new UpdateLinksAndFT());
					othersRec.execute(new UpdateLinksAndFT());
				}
			}
			
			String folderId = record.getFirstKey();
			SqlTool.execute("CTS", "delete from CTS_PERSONS where folder_id = " + folderId);
			if(personsJsonArray != null && personsJsonArray.length() > 0) {
				Record personsRecords = new Record("CTS", "CTS_PERSONS");
				for(int i=0; i<personsJsonArray.length(); i++) {
					JSONObject personObj = personsJsonArray.getJSONObject(i);
					
					Hashtable<String, Object> recordMetadata = new Hashtable<String, Object>();
					recordMetadata.put("FOLDER_ID", folderId);
					recordMetadata.put("CITIZEN_ID", personObj.getString("citizenId"));
					
					personsRecords.addRecord(recordMetadata, new UpdateLinksAndFT());
				}
				personsRecords.execute(new UpdateLinksAndFT());
			}
						
//			SqlTool.execute("CTS", "delete from CTS_CASES where folder_id = " + folderId);
//			if(casesJsonArray != null && casesJsonArray.length() > 0) {
//				Record casesRecords = new Record("CTS", "CTS_CASES");
//				for(int i=0; i<casesJsonArray.length(); i++) {
//					JSONObject personObj = casesJsonArray.getJSONObject(i);
//					
//					Hashtable<String, Object> recordMetadata = new Hashtable<String, Object>();
//					recordMetadata.put("FOLDER_ID", folderId);
//					recordMetadata.put("CASE_NUMBER", personObj.getString("caseNumber"));
//					recordMetadata.put("CASE_DATE", personObj.getString("caseDate"));
//					recordMetadata.put("CASE_SUBJECT", personObj.getString("caseSubject"));
//					
//					casesRecords.addRecord(recordMetadata, new UpdateLinksAndFT());
//				}
//				casesRecords.execute(new UpdateLinksAndFT());
//			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return result;
	}
	
	public void removeExistingLinksAndAttachments(String documentId, LinkDAO linkDAO, PhysicalAttachmentsDAO physicalAttachmentsDAO) throws Exception
	{
		int documentIdNum = Integer.valueOf(documentId);
		linkDAO.deleteLinkByFolderId(documentIdNum);
		physicalAttachmentsDAO.deletePhysicalAttachmentByFolderId(documentIdNum);
	}
	
	public void removeLink(String documentId, String linkedDocumentId)
	{
		SqlTool.execute("CTS", "delete from CTS_FOLDER_LINK where folder_id = " + documentId + " and linked_folder_id = " + linkedDocumentId);
	}
	
	public void addLinkedDocs(String documentId, List<Map<String, String>> linksMetadata, LinkDAO linkDAO)
	{
		try
		{
			List<LinkVO> links = new ArrayList<LinkVO>();
			for(Map<String, String> link : linksMetadata)
			{
				LinkVO linkVO = new LinkVO();
				linkVO.setFOLDER_ID(documentId);
				linkVO.setISLINKED(link.get("ISLINKED"));
				linkVO.setLINKED_FOLDER_ID(link.get("LINKED_FOLDER_ID"));
				linkVO.setLINKED_FOLDER_TYPE(link.get("LINKED_FOLDER_TYPE"));
				
				DateFormat dateFormatNeeded = new SimpleDateFormat("dd/MM/yyyy");
				String date = dateFormatNeeded.format(new Date());
				linkVO.setDATE_LINKED(date);
				linkVO.setLINKED_BY(CurrentESSession.getUserCode());
				
				links.add(linkVO);
				
				/** TODO This block needs to be added in the transaction **/
				if(link.get("ISLINKED").equals("1"))
				{
					String linkedFolderId = link.get("LINKED_FOLDER_ID");
					SqlTool.execute("CTS", "update CTS_TRANSFER set transfer_status = 'Closed',CLOSEDBY_ID = 'link' "
				              +"where folder_id = "+linkedFolderId+" and transfer_type= 'TO' and PARENT_TRANSFER is not null");
			        Correspondence.completeMainCorrespondence(linkedFolderId);
				}
			}
			if(links.size() > 0)
			{
				linkDAO.createLinks(links);	
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
	public void addPhysicalAttachments(String documentId, List<Map<String, String>> physicalAttMetadata, PhysicalAttachmentsDAO physicalAttachmentsDAO)
	{
		try
		{
			List<PhysicalAttachmentVO> physicalAttachmentVOs = new ArrayList<PhysicalAttachmentVO>();
			for(Map<String, String> attachment : physicalAttMetadata)
			{
				PhysicalAttachmentVO physicalAttachmentVO = new PhysicalAttachmentVO();
				physicalAttachmentVO.setFOLDER_ID(documentId);
				physicalAttachmentVO.setATT_DESCRIPTION(attachment.get("ATT_DESCRIPTION"));
				physicalAttachmentVO.setATT_TYPE(attachment.get("ATT_TYPE"));
				physicalAttachmentVO.setATT_QUANTITY(attachment.get("ATT_QUANTITY"));
				physicalAttachmentVO.setCREATED_BY(CurrentESSession.getUserCode());
				
				physicalAttachmentVOs.add(physicalAttachmentVO);
			}
			
			if(physicalAttachmentVOs.size() > 0)
			{
				physicalAttachmentsDAO.createPhysicalAttachments(physicalAttachmentVOs);
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
	public JSONObject createDraftCorrespondence(Map<String, String> metadata)
	{
		JSONObject result = new JSONObject();
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			FolderDAO folderDao = new FolderDAO(db);
			FolderVO folder = new FolderVO();
	        
			folder.setLABEL(metadata.get("LABEL"));
	        folder.setCREATED_BY(metadata.get("CREATED_BY"));
	        folder.setSTATUS(metadata.get("STATUS"));
	        folder.setRECEIVE_DATE(metadata.get("RECEIVE_DATE"));
	        folder.setFOLDER_DUEDATE(metadata.get("FOLDER_DUEDATE"));
	        folder.setCREATED_BY(CurrentESSession.getUserCode());
	        
	        if(metadata.get("SOURCE") != null)
	        {
	        	folder.setSOURCE(metadata.get("SOURCE"));
	        }
	        
	        if(metadata.get("TARGET") != null)
	        {
	        	folder.setTARGET(metadata.get("TARGET"));
	        }
	        
	        if(metadata.get("TEMPLATE_VIEW") != null)
	        {
	        	folder.setTEMPLATE_VIEW(metadata.get("TEMPLATE_VIEW"));
	        }
	        
	        if(metadata.get("DOCUMENT_CATEGORY_ID") != null)
	        {
	        	folder.setDOCUMENT_CATEGORY_ID(metadata.get("DOCUMENT_CATEGORY_ID"));
	        }
	        
	        if(metadata.get("CCInternal") != null)
	        {
	        	folder.setCCInternal(metadata.get("CCInternal"));
	        }
	        if(metadata.get("CCExternal") != null)
	        {
	        	folder.setCCExternal(metadata.get("CCExternal"));
	        }
	        
	        if(metadata.get("CCINTERNAL") != null)
	        {
	        	folder.setCCInternal(metadata.get("CCINTERNAL"));
	        }
	        
	        folder.setCREATION_DATE(metadata.get("CREATION_DATE"));
	        folder.setCREATION_DATE_HIJRI(metadata.get("CREATION_DATE_HIJRI"));
	        String hijridate=metadata.get("CREATION_DATE_HIJRI");
	      
	        if(hijridate!=null && !hijridate.isEmpty())
	        {
	        String hijridateSplitted[]=hijridate.split("/");
	        if(hijridateSplitted.length>2)
	        {
	        folder.setYEAR(Integer.parseInt(hijridateSplitted[2]));
	            }
	        }
	        
	        folder.setTYPE(metadata.get("TYPE"));
	        
	        int documentId = folderDao.createOneFolder(folder);
			
			result.put("documentId", String.valueOf(documentId));
			
			// Insert draft transfer
			
//			Record transferRec = new Record("CTS", "CTS_TRANSFER");
//			Hashtable<String, Object> transferRecObj = new Hashtable<String, Object>();
			JSONObject mainObj = new JSONObject();
			JSONObject tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", "");
			JSONArray arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "true");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("TRANSFER_STATUS", "Created");
			//tranObj.put("TransferDueDate", "07/04/2020");
			
			String genericId = CurrentESSession.getAttributeString("ctsDepartmentID", "") +"_"+ CurrentCTSPreferences.getCtsUserId();
			tranObj.put("genericId", genericId);
			arr.put(tranObj);
			mainObj.put("transfers", arr);
			TransferBOImpl theBO = new TransferBOImpl();
			int transferId = theBO.CreateOneTransfer(mainObj.toString());
			
//			transferRecObj.put("FOLDER_ID", documentId);
//			transferRecObj.put("TRANSFER_FROM", CurrentCTSPreferences.getCtsUser());
//			transferRecObj.put("TRANSFER_BY", CurrentCTSPreferences.getCtsUser());
//			transferRecObj.put("TRANSFER_TO", CurrentCTSPreferences.getCtsUser());
//			transferRecObj.put("TRANSFER_FROM_DEPT", CurrentCTSPreferences.getUserDepartement());
//			transferRecObj.put("TRANSFER_PRIORITY", 1);
//			transferRecObj.put("TRANSFER_TYPE", "TO");
//			transferRecObj.put("TRANSFER_STATUS", "Created");
//			transferRecObj.put("IS_NEW", "1");
//			transferRecObj.put("ISEXTERNAL", "0");
//			
//			Date sysdate = new Date();
//			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
//			Calendar cal = Calendar.getInstance();
//			transferRecObj.put("TRANSFER_DATE", sysdate);
//			transferRecObj.put("TRANSFER_TIME", dateFormat.format(cal.getTime()));
//			transferRecObj.put("TRANSFER_HIJRI_DATE", MOMRAManager.getHijriDate(sysdate, "dd-mm-yyyy"));
//			transferRecObj.put("FOLDER_ID", documentId);
//			
//			transferRec.addRecord(transferRecObj, new UpdateLinksAndFT());
//			transferRec.execute(new UpdateLinksAndFT());
			
			result.put("transferId", transferId);
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(db);
		}
		
		return result;
	}
	
	
	
	
	
	public JSONObject createInternalCorrespondenceFromWS(Map<String, String> metadata,ESDocParams[] lstuploadedfiles,int FromDepId , int ToDepId,JSONArray personArray)
	{
		JSONObject result = new JSONObject();
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			FolderDAO folderDao = new FolderDAO(db);
			FolderVO folder = new FolderVO();
	        
	        folder.setCREATED_BY(metadata.get("CREATED_BY"));
	        folder.setSTATUS(metadata.get("STATUS"));
	        folder.setRECEIVE_DATE(metadata.get("RECEIVE_DATE"));
	        folder.setFOLDER_DUEDATE(metadata.get("FOLDER_DUEDATE"));
	        folder.setCREATED_BY(CurrentESSession.getUserCode());
	        
	        if(metadata.get("SOURCE") != null)
	        {
	        	folder.setSOURCE(metadata.get("SOURCE"));
	        }
	        
	        if(metadata.get("TARGET") != null)
	        {
	        	folder.setTARGET(metadata.get("TARGET"));
	        }
	        
	        if(metadata.get("TEMPLATE_VIEW") != null)
	        {
	        	folder.setTEMPLATE_VIEW(metadata.get("TEMPLATE_VIEW"));
	        }
	        
	        if(metadata.get("DOCUMENT_CATEGORY_ID") != null)
	        {
	        	folder.setDOCUMENT_CATEGORY_ID(metadata.get("DOCUMENT_CATEGORY_ID"));
	        }
	        if(metadata.get("CCInternal") != null)
	        {
	        	folder.setCCInternal(metadata.get("CCInternal"));
	        }
	        if(metadata.get("CCExternal") != null)
	        {
	        	folder.setCCExternal(metadata.get("CCExternal"));
	        }
	        
	        folder.setCREATION_DATE(metadata.get("CREATION_DATE"));
	        folder.setCREATION_DATE_HIJRI(metadata.get("CREATION_DATE_HIJRI"));
	        folder.setTYPE(metadata.get("TYPE"));
	        folder.setPRIORITY(metadata.get("PRIORITY"));
	        folder.setPRIVACY(metadata.get("PRIVACY"));
	        folder.setLABEL(metadata.get("LABEL"));
	        folder.setBODY(metadata.get("BODY"));
	        
	        
	        int documentId = folderDao.createOneFolder(folder);
	        
	        String referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(documentId+""));
	        Record record = new Record("CTS", "CSFOLDER");
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("#ukvalue#", documentId+"");
			metadataObj.put("REFERENCE_NUMBER", referenceNumber);
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
			
			result.put("documentId", String.valueOf(documentId));
			result.put("REFERENCE_NUMBER", referenceNumber);
			 DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			 Calendar cal = Calendar.getInstance();
			 Date sysdate = new Date(cal.getTimeInMillis());
			 String hijri_date = PSDManager.getHijriDate(sysdate,"dd-mm-yyyy");
			 result.put("HIJRI_DATE", hijri_date);
			 result.put("YEAR", Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
			
			
			if(personArray.length() > 0)
			{
				String citizenDkey = "";
				for(int i = 0 ; i < personArray.length();i++)
				{
					JSONObject obj = personArray.getJSONObject(i);
					if("".equals(obj.getString("ID")))
					{
						break;
					}
					ResultSet res  = db.execQuery("SELECT DKEY FROM CTS_CITIZENS WHERE CITIZEN_NATIONAL_ID = "+obj.getString("ID"));
					while(res.next())
					{
						citizenDkey = res.getString("DKEY");
					}
					res.close();
					if(citizenDkey.isEmpty())
					{
					    record = new Record("CTS", "CTS_CITIZENS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("CITIZEN_NAME", obj.getString("NAME"));
						metadataObj.put("CITIZEN_NATIONAL_ID", obj.getString("ID"));
						metadataObj.put("CITIZEN_MOBILE_NUM", obj.getString("NUMBER"));
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
						citizenDkey = record.getFirstKey();
						record = new Record("CTS", "CTS_PERSONS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("FOLDER_ID", documentId);
						metadataObj.put("CITIZEN_ID", citizenDkey);
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
					else
					{
						record = new Record("CTS", "CTS_PERSONS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("FOLDER_ID", documentId);
						metadataObj.put("CITIZEN_ID", citizenDkey);
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
				}
			}
			
			// Insert draft transfer
			
			
			
			
//			Record transferRec = new Record("CTS", "CTS_TRANSFER");
//			Hashtable<String, Object> transferRecObj = new Hashtable<String, Object>();
			JSONObject mainObj = new JSONObject();
			JSONObject tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", "");
			JSONArray arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "true");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("TRANSFER_STATUS", "Created");
			//tranObj.put("TransferDueDate", "07/04/2020");
			
			
			
			
			String genericId = FromDepId+"_"+ CurrentCTSPreferences.getCtsUserId();
			tranObj.put("genericId", genericId);
			arr.put(tranObj);
			mainObj.put("transfers", arr);
			TransferBOImpl theBO = new TransferBOImpl();
			int transferId = theBO.CreateOneTransfer(mainObj.toString());
			result.put("transferId", transferId);
			//Create TransferTODEPT
			
			 mainObj = new JSONObject();
			 tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", transferId);
			mainObj.put("CConly", "false");
			if("acc".equals(CurrentESSession.getUserCode()))
			{
				mainObj.put("FromDep", metadata.get("SOURCE"));
			}
			 arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", ToDepId);
			tranObj.put("genericId", ToDepId);
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isFollowUp", "false");
			
			arr.put(tranObj);
			if(metadata.get("CCExternal")!=null)
			{
				String [] CCExternal = metadata.get("CCExternal").split(",");
				for(int i = 0 ; i < CCExternal.length;i++)
				{
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority",1);
					tranObj.put("RecipientIsContact", "false");
					tranObj.put("RecipientIsGroup", "");
					tranObj.put("RecipientGctId", CCExternal[i]);
					tranObj.put("genericId", CCExternal[i]);
					tranObj.put("menuMode", "Inbox");
					tranObj.put("isFollowUp", "false");
					tranObj.put("isExternal", "true");
					arr.put(tranObj);
				}
				
			}
			if(metadata.get("CCInternal")!=null)
			{
				String [] CCInternal = metadata.get("CCInternal").split(",");
				for(int i = 0 ; i < CCInternal.length;i++)
				{
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority",1);
					tranObj.put("RecipientIsContact", "false");
					tranObj.put("RecipientIsGroup", "");
					tranObj.put("RecipientGctId", CCInternal[i]);
					tranObj.put("genericId", CCInternal[i]);
					tranObj.put("menuMode", "Inbox");
					tranObj.put("isFollowUp", "false");
					arr.put(tranObj);
				}
			}
			
			mainObj.put("transfers", arr);
			if("acc".equals(CurrentESSession.getUserCode()))
			{
				String res = theBO.CreateMultiTransfer(mainObj.toString(),true);
			}
			else
			{
				String res = theBO.CreateMultiTransfer(mainObj.toString(),false);
			}
			
			 for (ESDocParams esdocparam : lstuploadedfiles) {
			      Attachment obj = new Attachment();
			      obj.setAttribute("FOLDER_ID", String.valueOf(documentId));
			      obj.setAttribute("ATTACH_NAME", esdocparam.getDocName());
			      obj.setAttribute("ATTACH_TYPE", "C");
			      obj.setAttribute("ATTACH_OWNER",CurrentESSession.getUserCode());
			      obj.setAttribute("TRANSFER_ID", transferId);
			      obj.setAttribute("PERSON", CurrentESSession.getUserCode());
			      obj.setAttribute("TAG","1S");
			      obj.save();
			      obj.attach(esdocparam);
			      try
			      {
			        File f = new File(esdocparam.getSourceuri());
			        f.delete();
			      }
			      catch (Exception e)
			      {
			        clsStaticData.tra.warn(e);
			      }
			    }
			
			
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(db);
		}
		
		return result;
	}
	
	
	public JSONObject createDraftFromWS(Map<String, String> metadata,int FromDepId , int ToDepId,JSONArray personArray)
	{
		JSONObject result = new JSONObject();
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			FolderDAO folderDao = new FolderDAO(db);
			FolderVO folder = new FolderVO();
	        
	        folder.setCREATED_BY(metadata.get("CREATED_BY"));
	        folder.setSTATUS(metadata.get("STATUS"));
	        folder.setRECEIVE_DATE(metadata.get("RECEIVE_DATE"));
	        folder.setFOLDER_DUEDATE(metadata.get("FOLDER_DUEDATE"));
	        folder.setCREATED_BY(CurrentESSession.getUserCode());
	        
	        if(metadata.get("SOURCE") != null)
	        {
	        	folder.setSOURCE(metadata.get("SOURCE"));
	        }
	        
	        if(metadata.get("TARGET") != null)
	        {
	        	folder.setTARGET(metadata.get("TARGET"));
	        }
	        
	        if(metadata.get("TEMPLATE_VIEW") != null)
	        {
	        	folder.setTEMPLATE_VIEW(metadata.get("TEMPLATE_VIEW"));
	        }
	        
	        if(metadata.get("DOCUMENT_CATEGORY_ID") != null)
	        {
	        	folder.setDOCUMENT_CATEGORY_ID(metadata.get("DOCUMENT_CATEGORY_ID"));
	        }
	        if(metadata.get("CCInternal") != null)
	        {
	        	folder.setCCInternal(metadata.get("CCInternal"));
	        }
	        if(metadata.get("CCExternal") != null)
	        {
	        	folder.setCCExternal(metadata.get("CCExternal"));
	        }
	        
	        folder.setCREATION_DATE(metadata.get("CREATION_DATE"));
	        folder.setCREATION_DATE_HIJRI(metadata.get("CREATION_DATE_HIJRI"));
	        folder.setTYPE(metadata.get("TYPE"));
	        folder.setPRIORITY(metadata.get("PRIORITY"));
	        folder.setPRIVACY(metadata.get("PRIVACY"));
	        folder.setLABEL(metadata.get("LABEL"));
	        folder.setBODY(metadata.get("BODY"));
	        
	        
	        int documentId = folderDao.createOneFolder(folder);
	        
	        String referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(documentId+""));
	        Record record = new Record("CTS", "CSFOLDER");
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("#ukvalue#", documentId+"");
			metadataObj.put("REFERENCE_NUMBER", referenceNumber);
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
			result.put("documentId", String.valueOf(documentId));
			result.put("REFERENCE_NUMBER", referenceNumber);
			 DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			 Calendar cal = Calendar.getInstance();
			 Date sysdate = new Date(cal.getTimeInMillis());
			 String hijri_date = PSDManager.getHijriDate(sysdate,"dd-mm-yyyy");
			 result.put("HIJRI_DATE", hijri_date);
			 result.put("YEAR", Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
			
			
			if(personArray.length() > 0)
			{
				String citizenDkey = "";
				for(int i = 0 ; i < personArray.length();i++)
				{
					JSONObject obj = personArray.getJSONObject(i);
					if("".equals(obj.getString("ID")))
					{
						break;
					}
					ResultSet res  = db.execQuery("SELECT DKEY FROM CTS_CITIZENS WHERE CITIZEN_NATIONAL_ID = "+obj.getString("ID"));
					while(res.next())
					{
						citizenDkey = res.getString("DKEY");
					}
					res.close();
					if(citizenDkey.isEmpty())
					{
					    record = new Record("CTS", "CTS_CITIZENS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("CITIZEN_NAME", obj.getString("NAME"));
						metadataObj.put("CITIZEN_NATIONAL_ID", obj.getString("ID"));
						metadataObj.put("CITIZEN_MOBILE_NUM", obj.getString("NUMBER"));
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
						citizenDkey = record.getFirstKey();
						record = new Record("CTS", "CTS_PERSONS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("FOLDER_ID", documentId);
						metadataObj.put("CITIZEN_ID", citizenDkey);
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
					else
					{
						record = new Record("CTS", "CTS_PERSONS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("FOLDER_ID", documentId);
						metadataObj.put("CITIZEN_ID", citizenDkey);
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
				}
			}
			
			// Insert draft transfer
			
			
			
			
//			Record transferRec = new Record("CTS", "CTS_TRANSFER");
//			Hashtable<String, Object> transferRecObj = new Hashtable<String, Object>();
			JSONObject mainObj = new JSONObject();
			JSONObject tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", "");
			JSONArray arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "true");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("TRANSFER_STATUS", "Created");
			//tranObj.put("TransferDueDate", "07/04/2020");
			
			
			
			
			String genericId = FromDepId+"_"+ CurrentCTSPreferences.getCtsUserId();
			tranObj.put("genericId", genericId);
			arr.put(tranObj);
			mainObj.put("transfers", arr);
			TransferBOImpl theBO = new TransferBOImpl();
			int transferId = theBO.CreateOneTransfer(mainObj.toString());
			result.put("transferId", transferId);
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(db);
		}
		
		return result;
	}
	
	

	public JSONObject createIncomingCorrespondenceFromWS(Map<String, String> metadata,ESDocParams[] lstuploadedfiles,int toDept)
	{
		JSONObject result = new JSONObject();
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			FolderDAO folderDao = new FolderDAO(db);
			FolderVO folder = new FolderVO();
	        
	        folder.setCREATED_BY(metadata.get("CREATED_BY"));
	        folder.setSTATUS(metadata.get("STATUS"));
	        folder.setRECEIVE_DATE(metadata.get("RECEIVE_DATE"));
	        folder.setFOLDER_DUEDATE(metadata.get("FOLDER_DUEDATE"));
	        folder.setCREATED_BY(CurrentESSession.getUserCode());
	        
	        if(metadata.get("SOURCE") != null)
	        {
	        	folder.setSOURCE(metadata.get("SOURCE"));
	        }
	        
	        if(metadata.get("TARGET") != null)
	        {
	        	folder.setTARGET(metadata.get("TARGET"));
	        }
	        
	        if(metadata.get("TEMPLATE_VIEW") != null)
	        {
	        	folder.setTEMPLATE_VIEW(metadata.get("TEMPLATE_VIEW"));
	        }
	        
	        if(metadata.get("DOCUMENT_CATEGORY_ID") != null)
	        {
	        	folder.setDOCUMENT_CATEGORY_ID(metadata.get("DOCUMENT_CATEGORY_ID"));
	        }
	        
	        if(metadata.get("CCInternal") != null)
	        {
	        	folder.setCCInternal(metadata.get("CCInternal"));
	        }
	        if(metadata.get("CCExternal") != null)
	        {
	        	folder.setCCExternal(metadata.get("CCExternal"));
	        }
	        
	        folder.setCREATION_DATE(metadata.get("CREATION_DATE"));
	        folder.setCREATION_DATE_HIJRI(metadata.get("CREATION_DATE_HIJRI"));
	        folder.setTYPE(metadata.get("TYPE"));
	        folder.setPRIORITY(metadata.get("PRIORITY"));
	        folder.setPRIVACY(metadata.get("PRIVACY"));
	        folder.setLABEL(metadata.get("LABEL"));
	        folder.setBODY(metadata.get("BODY"));
	        
	        
	        int documentId = folderDao.createOneFolder(folder);
	        
	        String referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(documentId+""));
	        Record record = new Record("CTS", "CSFOLDER");
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("#ukvalue#", documentId+"");
			metadataObj.put("REFERENCE_NUMBER", referenceNumber);
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
			
			result.put("documentId", String.valueOf(documentId));
			result.put("REFERENCE_NUMBER", referenceNumber);
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			 Calendar cal = Calendar.getInstance();
			 Date sysdate = new Date(cal.getTimeInMillis());
			 String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
			 result.put("HIJRI_DATE", hijri_date);
			 result.put("YEAR", Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
			
			// Insert draft transfer
			
			
			
			
//			Record transferRec = new Record("CTS", "CTS_TRANSFER");
//			Hashtable<String, Object> transferRecObj = new Hashtable<String, Object>();
			JSONObject mainObj = new JSONObject();
			JSONObject tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", "");
			JSONArray arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "true");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("TRANSFER_STATUS", "Created");
			//tranObj.put("TransferDueDate", "07/04/2020");
			
			
			
			
			String genericId = CurrentESSession.getAttributeString("ctsDepartmentID", "")+"_"+ CurrentCTSPreferences.getCtsUserId();
			tranObj.put("genericId", genericId);
			arr.put(tranObj);
			mainObj.put("transfers", arr);
			TransferBOImpl theBO = new TransferBOImpl();
			int transferId = theBO.CreateOneTransfer(mainObj.toString());
			result.put("transferId", transferId);
			//Create TransferTODEPT
			
			 mainObj = new JSONObject();
			 tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", transferId);
			 arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", toDept);
			tranObj.put("genericId", toDept);
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isFollowUp", "false");
			
			
			arr.put(tranObj);
			mainObj.put("transfers", arr);
			String res = theBO.CreateMultiTransfer(mainObj.toString());
			
			 for (ESDocParams esdocparam : lstuploadedfiles) {
			      Attachment obj = new Attachment();
			      obj.setAttribute("FOLDER_ID", String.valueOf(documentId));
			      obj.setAttribute("ATTACH_NAME", esdocparam.getDocName());
			      obj.setAttribute("ATTACH_TYPE", "C");
			      obj.setAttribute("ATTACH_OWNER",CurrentESSession.getUserCode());
			      obj.setAttribute("TRANSFER_ID", transferId);
			      obj.setAttribute("PERSON", CurrentESSession.getUserCode());
			      obj.setAttribute("TAG","1S");
			      obj.save();
			      obj.attach(esdocparam);
			      try
			      {
			        File f = new File(esdocparam.getSourceuri());
			        f.delete();
			      }
			      catch (Exception e)
			      {
			        clsStaticData.tra.warn(e);
			      }
			    }
			
			
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(db);
		}
		
		return result;
	}
	
	public JSONObject createOutgoingCorrespondenceFromWS(Map<String, String> metadata,ESDocParams[] lstuploadedfiles,int toDept,JSONArray personArray)
	{
		JSONObject result = new JSONObject();
		DBUtil db  = null;
		try
		{
			db = new DBUtil("CTS");
			FolderDAO folderDao = new FolderDAO(db);
			FolderVO folder = new FolderVO();
	        
	        folder.setCREATED_BY(metadata.get("CREATED_BY"));
	        folder.setSTATUS(metadata.get("STATUS"));
	        folder.setRECEIVE_DATE(metadata.get("RECEIVE_DATE"));
	        folder.setFOLDER_DUEDATE(metadata.get("FOLDER_DUEDATE"));
	        folder.setCREATED_BY(CurrentESSession.getUserCode());
	        
	        if(metadata.get("SOURCE") != null)
	        {
	        	folder.setSOURCE(metadata.get("SOURCE"));
	        }
	        
	        if(metadata.get("TARGET") != null)
	        {
	        	folder.setTARGET(metadata.get("TARGET"));
	        }
	        
	        if(metadata.get("TEMPLATE_VIEW") != null)
	        {
	        	folder.setTEMPLATE_VIEW(metadata.get("TEMPLATE_VIEW"));
	        }
	        
	        if(metadata.get("DOCUMENT_CATEGORY_ID") != null)
	        {
	        	folder.setDOCUMENT_CATEGORY_ID(metadata.get("DOCUMENT_CATEGORY_ID"));
	        }
	        
	        if(metadata.get("CCInternal") != null)
	        {
	        	folder.setCCInternal(metadata.get("CCInternal"));
	        }
	        if(metadata.get("CCExternal") != null)
	        {
	        	folder.setCCExternal(metadata.get("CCExternal"));
	        }
	        
	        folder.setCREATION_DATE(metadata.get("CREATION_DATE"));
	        folder.setCREATION_DATE_HIJRI(metadata.get("CREATION_DATE_HIJRI"));
	        folder.setTYPE(metadata.get("TYPE"));
	        folder.setPRIORITY(metadata.get("PRIORITY"));
	        folder.setPRIVACY(metadata.get("PRIVACY"));
	        folder.setLABEL(metadata.get("LABEL"));
	        folder.setBODY(metadata.get("BODY"));
	        
	        
	        int documentId = folderDao.createOneFolder(folder);
	        
	        String referenceNumber = new Transfer().getGeneratedReferenceNumber(new Folder(documentId+""));
	        Record record = new Record("CTS", "CSFOLDER");
			Hashtable<String, Object> metadataObj = new Hashtable<String, Object>();
			metadataObj.put("#ukvalue#", documentId+"");
			metadataObj.put("REFERENCE_NUMBER", referenceNumber);
			record.addRecord(metadataObj, new UpdateLinksAndFT());
			record.execute(new UpdateLinksAndFT());
			
			result.put("documentId", String.valueOf(documentId));
			result.put("REFERENCE_NUMBER", referenceNumber);
			DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
			 Calendar cal = Calendar.getInstance();
			 Date sysdate = new Date(cal.getTimeInMillis());
			 String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
			 result.put("HIJRI_DATE", hijri_date);
			 result.put("YEAR", Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-")+1,hijri_date.length())));
			
			if(personArray.length() > 0)
			{
				String citizenDkey = "";
				for(int i = 0 ; i < personArray.length();i++)
				{
					JSONObject obj = personArray.getJSONObject(i);
					if("".equals(obj.getString("ID")))
					{
						break;
					}
					ResultSet res  = db.execQuery("SELECT DKEY FROM CTS_CITIZENS WHERE CITIZEN_NATIONAL_ID = "+obj.getString("ID"));
					while(res.next())
					{
						citizenDkey = res.getString("DKEY");
					}
					res.close();
					if(citizenDkey.isEmpty())
					{
					    record = new Record("CTS", "CTS_CITIZENS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("CITIZEN_NAME", obj.getString("NAME"));
						metadataObj.put("CITIZEN_NATIONAL_ID", obj.getString("ID"));
						metadataObj.put("CITIZEN_MOBILE_NUM", obj.getString("NUMBER"));
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
						citizenDkey = record.getFirstKey();
						record = new Record("CTS", "CTS_PERSONS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("FOLDER_ID", documentId);
						metadataObj.put("CITIZEN_ID", citizenDkey);
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
					else
					{
						record = new Record("CTS", "CTS_PERSONS");
						metadataObj = new Hashtable<String, Object>();
						metadataObj.put("FOLDER_ID", documentId);
						metadataObj.put("CITIZEN_ID", citizenDkey);
						record.addRecord(metadataObj, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					}
				}
			}
			
			// Insert draft transfer
			
			
			
			
//			Record transferRec = new Record("CTS", "CTS_TRANSFER");
//			Hashtable<String, Object> transferRecObj = new Hashtable<String, Object>();
			JSONObject mainObj = new JSONObject();
			JSONObject tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", "");
			JSONArray arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "true");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("TRANSFER_STATUS", "Created");
			//tranObj.put("TransferDueDate", "07/04/2020");
			
			
			
			
			String genericId = CurrentESSession.getAttributeString("ctsDepartmentID", "")+"_"+ CurrentCTSPreferences.getCtsUserId();
			tranObj.put("genericId", genericId);
			arr.put(tranObj);
			mainObj.put("transfers", arr);
			TransferBOImpl theBO = new TransferBOImpl();
			int transferId = theBO.CreateOneTransfer(mainObj.toString());
			result.put("transferId", transferId);
			//Create TransferTODEPT
			
			 mainObj = new JSONObject();
			 tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", documentId);
			mainObj.put("parentTransfer", transferId);
			mainObj.put("CConly", "false");
			if("acc".equals(CurrentESSession.getUserCode()))
			{
				mainObj.put("FromDep", metadata.get("SOURCE"));
			}
			 arr = new JSONArray();
			tranObj.put("CCed", "false");
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority",1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", metadata.get("TARGET"));
			tranObj.put("genericId", metadata.get("TARGET"));
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isExternal", "true");
			tranObj.put("isFollowUp", "false");
			arr.put(tranObj);
			
			
			if(metadata.get("CCExternal")!=null)
			{
				String [] CCExternal = metadata.get("CCExternal").split(",");
				for(int i = 0 ; i < CCExternal.length;i++)
				{
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority",1);
					tranObj.put("RecipientIsContact", "false");
					tranObj.put("RecipientIsGroup", "");
					tranObj.put("RecipientGctId", CCExternal[i]);
					tranObj.put("genericId", CCExternal[i]);
					tranObj.put("menuMode", "Inbox");
					tranObj.put("isFollowUp", "false");
					tranObj.put("isExternal", "true");
					arr.put(tranObj);
				}
				
			}
			if(metadata.get("CCInternal")!=null)
			{
				String [] CCInternal = metadata.get("CCInternal").split(",");
				for(int i = 0 ; i < CCInternal.length;i++)
				{
					tranObj = new JSONObject();
					tranObj.put("CCed", "true");
					tranObj.put("PublicComment", "");
					tranObj.put("Comments", "");
					tranObj.put("Purpose", 1);
					tranObj.put("Priority",1);
					tranObj.put("RecipientIsContact", "false");
					tranObj.put("RecipientIsGroup", "");
					tranObj.put("RecipientGctId", CCInternal[i]);
					tranObj.put("genericId", CCInternal[i]);
					tranObj.put("menuMode", "Inbox");
					tranObj.put("isFollowUp", "false");
					arr.put(tranObj);
				}
			}
			
			
			
			mainObj.put("transfers", arr);
			if("acc".equals(CurrentESSession.getUserCode()))
			{
				String res = theBO.CreateMultiTransfer(mainObj.toString(),true);
			}
			else
			{
				String res = theBO.CreateMultiTransfer(mainObj.toString(),false);
			}
			
			 for (ESDocParams esdocparam : lstuploadedfiles) {
			      Attachment obj = new Attachment();
			      obj.setAttribute("FOLDER_ID", String.valueOf(documentId));
			      obj.setAttribute("ATTACH_NAME", esdocparam.getDocName());
			      obj.setAttribute("ATTACH_TYPE", "C");
			      obj.setAttribute("ATTACH_OWNER",CurrentESSession.getUserCode());
			      obj.setAttribute("TRANSFER_ID", transferId);
			      obj.setAttribute("PERSON", CurrentESSession.getUserCode());
			      obj.setAttribute("TAG","1S");
			      obj.save();
			      obj.attach(esdocparam);
			      try
			      {
			        File f = new File(esdocparam.getSourceuri());
			        f.delete();
			      }
			      catch (Exception e)
			      {
			        clsStaticData.tra.warn(e);
			      }
			    }
			
			
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.close(db);
		}
		
		return result;
	}
	
	
	
	public JSONObject loadDocument(String documentId, String fields)
	{
		JSONObject result = new JSONObject();
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			// load document metadata
			Map<String, String> metadata = new HashMap<String, String>();
			SqlTool.selectOneRecordToMap("CTS", "select "+fields+" from CSFOLDER where dkey = " + documentId, metadata);
			
			// load current transfer
			/*String transferId = SqlTool.selectOneString("CTS", "select dkey from cts_transfer where folder_id = " + documentId + " and parent_transfer is null");
			metadata.put("transferId", transferId);*/
			
			result.put("metadata", new JSONObject(metadata));
			
			// load document links
			dbUtil = new DBUtil("CTS");
			String sql = "select f.reference_number as LINKED_REFERENCE_NUMBER, f.dkey AS LINKED_DOCUMENT_ID, fl.LINKED_FOLDER_TYPE, fl.ISLINKED from cts_folder_link fl join csfolder f on fl.linked_folder_id = f.dkey where folder_id = " + documentId;
			rs = dbUtil.execQuery(sql);
			
			ResultSetMetaData md = rs.getMetaData();
		    int columns = md.getColumnCount();
		    List<Map<String, Object>> links = new ArrayList<Map<String, Object>>();
		    while (rs.next()){
		        Map<String, Object> link = new HashMap<String, Object>(columns);
		        for(int i = 1; i <= columns; ++i){
		        	link.put(md.getColumnName(i), rs.getObject(i));
		        }
		        links.add(link);
		    }
		    DBUtil.closeRS(rs);
		    result.put("links", new JSONArray(links));
		    
		    // load physical attachments
		    sql = "select * from CTS_NONARCHIVEDATTACHMENTS where folder_id = " + documentId;
			rs = dbUtil.execQuery(sql);
			
			md = rs.getMetaData();
		    columns = md.getColumnCount();
		    List<Map<String, Object>> attachments = new ArrayList<Map<String, Object>>();
		    while (rs.next()){
		        Map<String, Object> attachment = new HashMap<String, Object>(columns);
		        for(int i = 1; i <= columns; ++i){
		        	attachment.put(md.getColumnName(i), rs.getObject(i));
		        }
		        attachments.add(attachment);
		    }
		    result.put("attachments", new JSONArray(attachments));
		    
		    // load persons
		    sql = "select C.DKEY AS CITIZEN_ID, C.CITIZEN_NAME, C.CITIZEN_NATIONAL_ID, C.CITIZEN_NATIONALITY, C.CITIZEN_MOBILE_NUM from CTS_PERSONS P join CTS_CITIZENS C on P.CITIZEN_ID = C.DKEY where P.folder_id = " + documentId;
			rs = dbUtil.execQuery(sql);
			
			md = rs.getMetaData();
		    columns = md.getColumnCount();
		    List<Map<String, Object>> persons = new ArrayList<Map<String, Object>>();
		    while (rs.next()){
		        Map<String, Object> person = new HashMap<String, Object>(columns);
		        for(int i = 1; i <= columns; ++i){
		        	person.put(md.getColumnName(i), rs.getObject(i));
		        }
		        persons.add(person);
		    }
		    result.put("persons", new JSONArray(persons));
		    
		    // load cases
		    sql = "select * from CTS_CASES where folder_id = " + documentId;
		    rs = dbUtil.execQuery(sql);
		    
		    md = rs.getMetaData();
		    columns = md.getColumnCount();
		    List<Map<String, Object>> cases = new ArrayList<Map<String, Object>>();
		    while (rs.next()){
		    	Map<String, Object> ctsCase = new HashMap<String, Object>(columns);
		    	for(int i = 1; i <= columns; ++i) {
		    		ctsCase.put(md.getColumnName(i), rs.getObject(i));
		    	}
		    	cases.add(ctsCase);
		    }
		    result.put("cases", new JSONArray(cases));
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		return result;
	}
	
	public JSONObject loadRecord(String dkey, String tableName, String dbName, String fields)
	{
		JSONObject result = new JSONObject();
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			dbUtil = new DBUtil(dbName);
			String sql = "select " + fields + " from " + tableName + " where dkey = " + dkey;
			rs = dbUtil.execQuery(sql);
			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			if(rs.next()) {
				for (int i = 1; i <= columns; ++i) {
					result.put(md.getColumnName(i), rs.getObject(i));
				}
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		return result;
	}
	
	public JSONArray getAllAttachmentStructures() throws Exception {
		JSONArray jsonRet = new JSONArray();
		
		Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
		if (ctsLookupMap != null && ctsLookupMap.get("ATTACHMENT_STRUCT") != null) {
			List<LookupBean> cachedLst = ctsLookupMap.get("ATTACHMENT_STRUCT");
			for (LookupBean lookupBean : cachedLst) {

				JSONObject obj = new JSONObject();
				obj.put("Value", String.valueOf(lookupBean.getId()));
				if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR")){
					obj.put("TextAr", lookupBean.getDescriptionAr());
				}else{
					obj.put("TextAr", lookupBean.getDescriptionEn());
				}
				jsonRet.put(obj);
			}
		}
		else
		{
			DBUtil dbUtil = null;
			ResultSet rs = null;
			try {
				dbUtil = new DBUtil("CTS");
				String sql = "SELECT DKEY , FOLDER_NAME FROM CTS_ATTACHMENT_STRUCT ";
				rs = dbUtil.execQuery(sql);
				while (rs.next()) {
					JSONObject obj = new JSONObject();
					obj.put("Value", rs.getString("DKEY"));
					obj.put("Text", rs.getString("FOLDER_NAME"));
					obj.put("TextAr", rs.getString("FOLDER_NAME"));
					jsonRet.put(obj);
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		}
		
		return jsonRet;
	}
	
	public JSONArray getAllAttachmentTypes() throws Exception {
		JSONArray jsonRet = new JSONArray();
		String preferedUserLanguage = CurrentESSession.getPreferedUserLanguage();

		Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
		if (ctsLookupMap != null && ctsLookupMap.get("ATTACHMENT_TYPES") != null) {
			List<LookupBean> cachedLst = ctsLookupMap.get("ATTACHMENT_TYPES");
			for (LookupBean lookupBean : cachedLst) {

				JSONObject obj = new JSONObject();
				obj.put("Value", String.valueOf(lookupBean.getId()));
				if ("EN".equalsIgnoreCase(preferedUserLanguage)) {
					obj.put("Text", lookupBean.getDescriptionEn());
				} else {
					obj.put("Text", lookupBean.getDescriptionAr());
				}				jsonRet.put(obj);
			}
		}
		else
		{
			DBUtil dbUtil = null;
			ResultSet rs = null;
			try {
				dbUtil = new DBUtil("CTS");
				String sql = "SELECT DKEY,DESCRIPTION FROM LKP_ATTACHMENT_CATEGORY ";
				rs = dbUtil.execQuery(sql);
				while (rs.next()) {
					JSONObject obj = new JSONObject();
					obj.put("Value", rs.getString("DKEY"));
					obj.put("Text", clsStaticData.transKeyWord(rs.getString("DESCRIPTION"),
							CurrentESSession.getPreferedUserLanguage()));
					jsonRet.put(obj);
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}
		}
		return jsonRet;
	}
	
	public JSONArray getFilingPlan()
	{
		JSONArray jsonRet = null;
		List<CTSArchiveStructure> filingPlan;
		try {
		    jsonRet = new JSONArray();
			filingPlan = CTSArchiveStructure.getFilingPlan();
			for(CTSArchiveStructure file: filingPlan)
			{
				jsonRet.put(getFile(file));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return jsonRet;
	}
	
	private JSONObject getFile(CTSArchiveStructure ctsArchStructure)
	{
		JSONObject jsonRet = null;
		String parentId = null;
		long user = -1;
		try {
		    jsonRet = new JSONObject();
		    user = new UserAPI(ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.CREATED_BY, "")).getUser().getUserID();
		    jsonRet.put("AddedById", user);
		    jsonRet.put("Description", ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_DESCRIPTION, ""));
		    jsonRet.put("Id", Long.valueOf(ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.DKEY, "")));
		    jsonRet.put("Name", ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_NAME, ""));
		    jsonRet.put("Order", ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_ORDER, ""));
		    parentId = ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.PARENT_DKEY, "");
		    jsonRet.put("ParentId", (parentId==null || parentId.isEmpty())?null:Long.valueOf(parentId));
		    jsonRet.put("Type", Long.valueOf(ctsArchStructure.getStringAttribute(CTSArchiveStructure.Table.STRUCTURE_TYPE, "")));
		  			 
		} catch (Exception e) {
			e.printStackTrace();
		} 
		return jsonRet;
	}
	
	public JSONArray getDraftSendingRules(String filter, String creatorDeptType) throws Exception 
	{
		JSONArray result = new JSONArray();
		
		CTSCService ctscService = null;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try
		{
			dbUtil = new DBUtil();
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			String schemaportal = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			
			//Map<String, String> draftRoutingTable = CurrentCTSPreferences.draftRoutingTable;
			String destDeptType = "5";
			
			// Populate Departments
			String sql = "SELECT r.dkey as receiving_dept_id, r.name as receiving_dept, r.description_ar as dept_desc, r.branch_id as branchId, r.role_number  "
						 + "  FROM "+schema+".CTS_ROLE_ORG ro"
						 + " join "+schemaportal+".csrole r on r.name = ro.role_name "
						 //+ " WHERE RO.ROLE_NAME LIKE '%" + filter + "%' OR R.DESCRIPTION_AR LIKE '%" + filter + "%'"
						 + " CONNECT BY PRIOR ro.ROLE_NAME = ro.PARENT_ROLE START WITH ro.ROLE_NAME = "
						 + " (select r.name from "+schema+".cts_role_org ro"
						 + " join "+schemaportal+".csrole r on ro.role_name = r.name"
						 + " where r.TYPE = " + destDeptType
						 + " CONNECT BY PRIOR ro.PARENT_ROLE= ro.ROLE_NAME START WITH ro.ROLE_NAME = '"+CurrentESSession.getAttributeString(CurrentCTSPreferences.P_DEFAULTDEPARTMENT, "")+"')"
						 + " ORDER BY length(RO.ROLE_NAME) ";
			System.out.println("CorrespondenceBO - getDraftSendingRules - sql 1 : "+sql);
			List<String> permittedDepts = new ArrayList<String>();
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				String roleName = rs.getString("receiving_dept");
				String roleDesc = rs.getString("dept_desc");
				if(StringUtils.isEmpty(filter) || roleName.contains(filter) || roleDesc.contains(filter))
				{
					result.put(CTSUtilities.getJsonObjectData(
							new CTSTransferEntity(rs.getString("receiving_dept_id"), roleName, roleDesc, null, "false", rs.getString("role_number"),rs.getString("dept_desc"))));
				}
				permittedDepts.add(rs.getString("receiving_dept_id"));
			}
			
			// Populate Users
			DBUtil.closeRS(rs);
			
			sql = "SELECT u.dkey USERKEY, u.USERCODE USERCODE, u.FIRSTNAME_AR ||' ' || u.LASTNAME_AR FULL_NAME_AR, "
					+ " ur.STRUC_RECEIVER STRUC_RECEIVER, ur.STRUC_SENDER STRUC_SENDER, ur.PRIVACY PRIVACY, ur.ROLEKEY ROLEKEY , r.DESCRIPTION_AR ROLE_NAME"+
				" from "+schemaportal+".csuser u"+
				" JOIN "+schemaportal+".csuserroles ur"+
				" ON u.dkey = ur.userkey"+
				" JOIN "+schemaportal+".csrole r "+
				" ON r.dkey = ur.rolekey"+
				" where r.dkey in ("+ String.join(",", permittedDepts) + ")" +
				" and (u.FIRSTNAME_AR like '%" + filter + "%' OR u.LASTNAME_AR like '%" + filter + "%' OR u.USERCODE like '%" + filter + "%')" + 
				"ORDER BY u.dkey DESC ";
			System.out.println("CorrespondenceBO - getDraftSendingRules - sql 2 : "+sql);
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				if (rs.getString("USERCODE") != "admin" && rs.getString("USERCODE") != "guest") {
					result.put(CTSUtilities.getJsonObjectData(new CTSTransferEntity(rs)));
				}
			}
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		return result;
	}

	public Map<String, JSONArray> getAllLookupsOnCreateCorrespondence(boolean AttachTypes , boolean AttachStruc , boolean Purposes , boolean Priorties) throws Exception {
		
		Map<String, JSONArray> result = new HashMap<>();
		JSONArray jsonAttchStruc = new JSONArray();
		JSONArray jsonAttchTypes = new JSONArray();
		JSONArray jsonPurposes = new JSONArray();
		JSONArray jsonPriorties = new JSONArray();
		
		DBUtil dbUtil = null;
		ResultSet rs = null;
		String sql = "";
		
		
		try {
			
			dbUtil = new DBUtil("CTS");
			//Get Attachment Types
			Map<String, List<LookupBean>> ctsLookupMap = CtsStaticData.getInstance().getCtsLookupMap();
			if(AttachTypes)
			{
				String preferedUserLanguage = CurrentESSession.getPreferedUserLanguage();
				if (ctsLookupMap != null && ctsLookupMap.get("ATTACHMENT_TYPES") != null) {
					List<LookupBean> cachedLst = ctsLookupMap.get("ATTACHMENT_TYPES");
					for (LookupBean lookupBean : cachedLst) {
						JSONObject obj = new JSONObject();
						obj.put("Value", String.valueOf(lookupBean.getId()));
						if ("EN".equalsIgnoreCase(preferedUserLanguage)) {
							obj.put("Text", lookupBean.getDescriptionEn());
						} else {
							obj.put("Text", lookupBean.getDescriptionAr());
						}
						jsonAttchTypes.put(obj);
					}
				}		else
				{
					sql = "SELECT DKEY,DESCRIPTION FROM LKP_ATTACHMENT_CATEGORY ";
					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						obj.put("Value", rs.getString("DKEY"));
						obj.put("Text", clsStaticData.transKeyWord(rs.getString("DESCRIPTION"),
								CurrentESSession.getPreferedUserLanguage()));
						jsonAttchTypes.put(obj);
					}
				}
			
				result.put("AttachTypes", jsonAttchTypes);
			}
			
			
			//Get Attachment Structure
			if(AttachStruc)
			{
				if (ctsLookupMap != null && ctsLookupMap.get("ATTACHMENT_STRUCT") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("ATTACHMENT_STRUCT");
					for (LookupBean lookupBean : cachedLst) {

						JSONObject obj = new JSONObject();
						obj.put("Value", String.valueOf(lookupBean.getId()));
						if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR")){
							obj.put("Text", lookupBean.getDescriptionAr());
						}else{
							obj.put("Text", lookupBean.getDescriptionEn());
						}
						jsonAttchStruc.put(obj);
					}
				}
				else
				{
					sql = "SELECT DKEY , FOLDER_NAME FROM CTS_ATTACHMENT_STRUCT ";
					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						obj.put("Value", rs.getString("DKEY"));
						obj.put("Text", rs.getString("FOLDER_NAME"));
						obj.put("TextAr", clsStaticData.transKeyWord(rs.getString("FOLDER_NAME"),
								CurrentESSession.getPreferedUserLanguage()));
						jsonAttchStruc.put(obj);
					}
				}
				result.put("AttachStruc", jsonAttchStruc);
			}
			
			
			//GET Purposes
			if(Purposes)
			{
				if (ctsLookupMap != null && ctsLookupMap.get("TRANSFER_PURPOSE") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("TRANSFER_PURPOSE");
					for (LookupBean lookupBean : cachedLst) {

						JSONObject obj = new JSONObject();
						if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR")){
							obj.put("Text", lookupBean.getDescriptionAr());	
						}else{
							obj.put("Text", lookupBean.getDescriptionEn());
						}
						obj.put("Value", String.valueOf(lookupBean.getId()));
						jsonPurposes.put(obj);
					}
				}
				else
				{
					sql = "SELECT DKEY , PURPOSE_NAME , PURPOSE_NAME_AR FROM CTS_TRANSFER_PURPOSE ";
					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						obj.put("Value", rs.getString("DKEY"));
						obj.put("Text", rs.getString("PURPOSE_NAME"));
						obj.put("TextAr", rs.getString("PURPOSE_NAME_AR"));
						jsonPurposes.put(obj);
					}
				}
				result.put("Purposes", jsonPurposes);
			}
			
			
			//GET Priorties
			if(Priorties)
			{
				
				if (ctsLookupMap != null && ctsLookupMap.get("PRIORITY") != null) 
				{
					List<LookupBean> cachedLst = ctsLookupMap.get("PRIORITY");
					for (LookupBean lookupBean : cachedLst) 
					{

						JSONObject obj = new JSONObject();
						obj.put("Value", String.valueOf(lookupBean.getId()));
						if(CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR")){
							obj.put("Text", lookupBean.getDescriptionAr());	
						}else{
							obj.put("Text", lookupBean.getDescriptionEn());
						}
						jsonPriorties.put(obj);
					}
				}
				else
				{
					sql = "SELECT DKEY , PRIORITY_NAME , PRIORITY_NAME_AR FROM CTS_TRANSFER_PRIORITY ";
					rs = dbUtil.execQuery(sql);
					while (rs.next()) {
						JSONObject obj = new JSONObject();
						obj.put("Value", rs.getString("DKEY"));
						obj.put("Text", rs.getString("PRIORITY_NAME"));
						obj.put("TextAr", rs.getString("PRIORITY_NAME_AR"));
						jsonPriorties.put(obj);
					}
				}
					
				
				
				
				
				result.put("Priorties", jsonPriorties);
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		return result;
	}
}
