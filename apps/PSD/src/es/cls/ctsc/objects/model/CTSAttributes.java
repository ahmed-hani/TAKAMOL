package es.cls.ctsc.objects.model;

import org.json.JSONArray;
import org.json.JSONObject;
import es.cls.ctsc.objects.CTSTags;
import es.cls.ctsc.objects.FolderTransfer;

public class CTSAttributes {
	
//	BroadCastTypes
//	CCed
//	Classifications
//	CurrentStructureContacts
//	DocumentInfo
//	DocumentTypes
//	Priorties
//	PrivacyLevels
//	ReceivingEntities
//	SendingEntities
//	Tags
	
	
	public JSONObject getAttributes(String transferId, String fromInternal , String toInternal)
	{
		JSONObject jsonObject = null;
		JSONObject jsonDocumentInfo = null;
		FolderTransfer folderTransfer = null;
		try
		{
			jsonObject = new JSONObject();
			folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferId);
			
			jsonObject.put("BroadCastTypes", new JSONArray());
			jsonObject.put("CCed", new JSONArray());
			jsonObject.put("Classifications", CTSValues.getAllClassifications());
			jsonObject.put("CurrentStructureContacts", new JSONArray());
		    jsonDocumentInfo = CTSUtilities.getJsonObjectData(new CTSBaseDocument(folderTransfer));
		    jsonObject.put("DocumentInfo", CTSBaseDocument.getChildBaseDocument(folderTransfer,jsonDocumentInfo));
			jsonObject.put("DocumentTypes", CTSValues.getAllDocumentTypes());
			jsonObject.put("Priorties",  CTSValues.getAllPriorities());
			jsonObject.put("PrivacyLevels",  CTSValues.getAllPrivacies());
			jsonObject.put("ReceivingEntities", CTSTransferEntity.getReceivingSendingEntities("receiver", fromInternal, toInternal));
			jsonObject.put("SendingEntities", CTSTransferEntity.getReceivingSendingEntities("sender", fromInternal, toInternal));
			jsonObject.put("Tags", getTags());
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}
	
	
	public JSONObject getAllAttributesWithoutent(String token)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			
			jsonObject.put("Classifications", CTSValues.getAllClassifications());
			jsonObject.put("DocumentTypes", CTSValues.getAllDocumentTypes());
			jsonObject.put("Priorties",  CTSValues.getAllPriorities());
//			jsonObject.put("Entities", CTSTransferEntity.getAllExternalOrganizations());
//			jsonObject.put("Contacts", CTSTransferEntity.getAllOrganizations());
			jsonObject.put("Categories", CTSDocumentCategory.getAllCategories(token));
			jsonObject.put("Purposes", CTSValues.getAllPurposes());
			jsonObject.put("Statuses", CTSValues.getAllStatus());
			jsonObject.put("PrivacyLevels",  CTSValues.getAllPrivacies());
			
			jsonObject.put("ServiceTypes",  CTSValues.getAllServiceTypes());
			jsonObject.put("ServiceSubTypes",  CTSValues.getAllServiceSubTypes());
			jsonObject.put("MainSubjects", CTSValues.getAllMainSubjects());
			jsonObject.put("SubSubjects",  CTSValues.getAllSubSubjects());
			jsonObject.put("documentIdTypes",  CTSValues.getAllIDTypes());
			jsonObject.put("creatorIds",  CTSValues.getAllCreatorIds());
			
			jsonObject.put("SignedByIds",  CTSValues.getAllSignedByIds());
			jsonObject.put("EditedByIds",  CTSValues.getAllEditedByIds());
			
			String agencyId = "5";
			jsonObject.put("ClassificationFolders", CTSValues.getAllClassificationFolders(agencyId));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}

	public JSONObject getAllServiceTypes(String token)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			
			jsonObject.put("ServiceTypes",  CTSValues.getAllServiceTypes());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}
	
	public JSONObject getAllAttachmentServiceTypes(String token)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			
			jsonObject.put("AttachmentServiceTypes",  CTSValues.getAllAttachmentServiceTypes());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}
	
	public JSONObject getAllAttributes(String token)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			
			jsonObject.put("Classifications", CTSValues.getAllClassifications());
			jsonObject.put("DocumentTypes", CTSValues.getAllDocumentTypes());
			jsonObject.put("Priorties",  CTSValues.getAllPriorities());
			jsonObject.put("Entities", CTSTransferEntity.getAllExternalOrganizations());
			jsonObject.put("Contacts", CTSTransferEntity.getAllOrganizations());
			jsonObject.put("Categories", CTSDocumentCategory.getAllCategories(token));
			jsonObject.put("Purposes", CTSValues.getAllPurposes());
			jsonObject.put("Statuses", CTSValues.getAllStatus());
			jsonObject.put("PrivacyLevels",  CTSValues.getAllPrivacies());
			
			jsonObject.put("ServiceTypes",  CTSValues.getAllServiceTypes());
			jsonObject.put("MainSubjects", CTSValues.getAllMainSubjects());
			jsonObject.put("SubSubjects",  CTSValues.getAllSubSubjects());
			jsonObject.put("documentIdTypes",  CTSValues.getAllIDTypes());
			jsonObject.put("creatorIds",  CTSValues.getAllCreatorIds());
			
			jsonObject.put("SignedByIds",  CTSValues.getAllSignedByIds());
			jsonObject.put("EditedByIds",  CTSValues.getAllEditedByIds());
			
			String agencyId = "5";
			jsonObject.put("ClassificationFolders", CTSValues.getAllClassificationFolders(agencyId));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}
	
	
	public JSONObject getAllRemainingCombos()
    {
	  JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			/*jsonObject.put("DirectResponsibles", CTSValues.getAllDirectResponsibles());*/
			jsonObject.put("DeliveryTypes", CTSValues.getAllDeliveryTypes());
			jsonObject.put("PhysicalRecipients", CTSValues.getAllPhysicalRecipients());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonObject;
    }
	
	public JSONObject getPostReportCombos(String token)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			jsonObject.put("ExternalEntities", CTSTransferEntity.getAllExternalOrganizations());
			jsonObject.put("InternalDepartments", CTSTransferEntity.getAllInternalOrganizations());
			jsonObject.put("SignedBy",  CTSValues.getAllSignedByIds());
			jsonObject.put("DeliveryTypes", CTSValues.getAllDeliveryTypes());
			jsonObject.put("SideFlags", CTSValues.getAllSideFlag());
			jsonObject.put("Categories", CTSDocumentCategory.getAllCategories(token));
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonObject;
	}
	public JSONObject getRecieptNoteCombos(String token, String category)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			
			jsonObject.put("From", CTSTransferEntity.getAllInternalOrganizations());
			jsonObject.put("To", CTSTransferEntity.getAllInternalOrganizations());
			
			if(category.equalsIgnoreCase("Outgoing"))
			{
				jsonObject.put("SignedBy",  CTSValues.getAllSignedByIds());
				jsonObject.put("DeliveryTypes", CTSValues.getAllDeliveryTypes());
				jsonObject.put("SideFlags", CTSValues.getAllSideFlag());
			}
			else
			{
				if(category.equalsIgnoreCase("Incoming"))
				{
					jsonObject.put("DocumentType",  CTSValues.getAllServiceTypes());
				}
				else
				{
					jsonObject.put("DocumentType",  CTSValues.getAllServiceTypes());
					jsonObject.put("SignedBy",  CTSValues.getAllSignedByIds());
				}
			}
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return jsonObject;
	}
	
	public JSONObject getVIPAttributes(String token)
	{
		JSONObject jsonObject = null;
		try
		{
			jsonObject = new JSONObject();
			
			jsonObject.put("Classifications", CTSValues.getAllClassifications());
			jsonObject.put("DocumentTypes", CTSValues.getAllDocumentTypes());
			jsonObject.put("Priorties",  CTSValues.getAllPriorities());
			jsonObject.put("Entities", CTSTransferEntity.getAllOrganizations());
			jsonObject.put("Contacts", CTSTransferEntity.getAllOrganizationsAndContacts());
			jsonObject.put("Categories", CTSDocumentCategory.getVIPCategories(token));
			jsonObject.put("Purposes", CTSValues.getAllPurposes());
			jsonObject.put("Statuses", CTSValues.getAllStatus());
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}

	
	
	public static JSONArray getTags()
	{
		JSONArray jsonRet = null;
		try 
		{
			jsonRet = new JSONArray();
			for(CTSTags tag : CTSTags.getAllTags())
			{
				jsonRet.put(tag.getStringAttribute(CTSTags.Table.KEYWORD, ""));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return jsonRet;
	}
	
	public JSONObject getOwnersData(String token)
	{
		JSONObject jsonObject = null;
		JSONObject jsonDocumentInfo = null;
		FolderTransfer folderTransfer = null;
		try
		{
			jsonObject = new JSONObject();
//			folderTransfer = new FolderTransfer().getFolderTransferFromTrans(transferId);
			
			jsonObject.put("BroadCastTypes", new JSONArray());
			jsonObject.put("CCed", new JSONArray());
			jsonObject.put("Classifications", CTSValues.getAllClassifications());
			jsonObject.put("CurrentStructureContacts", CTSTransferEntity.getAllContacts());
//		    jsonDocumentInfo = CTSUtilities.getJsonObjectData(new CTSBaseDocument(folderTransfer));
//		    jsonObject.put("DocumentInfo", new CTSBaseDocument().getChildBaseDocument(folderTransfer,jsonDocumentInfo));
			jsonObject.put("DocumentTypes", CTSValues.getAllDocumentTypes());
			jsonObject.put("Priorties",  CTSValues.getAllPriorities());
			jsonObject.put("PrivacyLevels",  CTSValues.getAllPrivacies());
//			jsonObject.put("ReceivingEntities", CTSTransferEntity.getReceivingSendingEntities("receiver", fromInternal, toInternal));
//			jsonObject.put("SendingEntities", CTSTransferEntity.getReceivingSendingEntities("sender", fromInternal, toInternal));
			jsonObject.put("Tags", getTags());
			
		}
		catch (Exception e)
		{
			e.printStackTrace();
		}
		
		
		return jsonObject;
	}
}
