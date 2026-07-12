package es.ipadCts.searchCorresp;

import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

//import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang.StringUtils;
import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.coreext.definitions.ObjectList;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.RoleOrg;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.correspondence.ControlListVO;
import es.ipadCts.correspondence.correspondenceBO.GetCorrespondenceBO;

public class SearchCorrespondencesBO extends BaseAction
{
	private static enum correspondenceTypes{
		 INCOMING,
		 OUTGOING,
		 INTERNAL
	}
	
	private enum correspondenceStatus{
		 CREATED,
		 INBOX,
		 SENT
	}

	@SuppressWarnings("rawtypes")
//	public String searchCorrspondences(String  sUserCode,String criteria) throws Exception
	public String searchCorrspondences(SearchCorrRequest searchcor,String userCode) throws Exception
	{
		List<HashMap>  correspondences   = new ArrayList<HashMap>();
		ControlListVO  controlListVO 	 = new ControlListVO();
		FolderTransfer folderTransfer	 = new FolderTransfer();
		String         lockedBy          = "";
		Boolean        isNew             = false;
		Boolean  	   isLocked			 = null;
		List<HashMap>  gridInfoList 	 = null;
		String    fromUser               = "";
		String    priorityID             = "";
		HashMap        gridInfoHashMap   = null;
		String 		   folderId	   		 = null;
		String 		   transferType    	 = null;
		String 		   transferId		 = null;
		String 		   sUserCode		 = null; 
		List 		   fields 			 = null;
		String  	   field			 = null;
		FolderTransfer f				 = null;
		Boolean        IsCC				 = false;
		String		   language			 = "AR";
		if(searchcor.getLanguage() != null)
			language = searchcor.getLanguage().toUpperCase();
		Map 		   inboxes			 = new HashMap();
		ObjectList<FolderTransfer> list  = null;
		String[]	   searchCriteria    = null;
		String[]	   tmpSearchCriteria = null;
		GetCorrespondenceBO getCorrespondenceBO  =  new GetCorrespondenceBO();
		Map    		   searchMap 		 = new HashMap();
		SearchCorrespondencesVO searchCorrespondencesVO = new SearchCorrespondencesVO();
		Map<String,String> typeMap 		 = null;
		String inboxId                   = "7";
		String tableName 				 = StringUtils.EMPTY;
		try
		{
			sUserCode = userCode;//searchcor.getToken();
//			sUserCode = CurrentESSession.getUserCode();
//			sUserCode = CTSServiceUtil.validate(token);
			typeMap 	= getType(inboxId);
			tableName 	= typeMap.get("tableName").toString();
			if(typeMap.get("Type").equals("Internal_draft"))
			{
				typeMap.put("Type", correspondenceTypes.INCOMING.toString());
			}
			//ToolbarItems
			List<HashMap> customToolbarItemsList  = getCorrespondenceBO.getCustomToolbarItems(language);
			List<HashMap> ToolbarItemsList        = getoolbarItems();
			//InboxItemNames
//			String inboxItemsName           	  = getInboxItemsName();
//			sUserCode = searchCorresp.getToken().toString();
//			inboxes   = getAllInboxesIds(sUserCode);
			
			//Correspondence Creation
			if(searchcor.getIsAdvanced().equals("1")||searchcor.getIsAdvanced().equals("true") || searchcor.getIsAdvanced() == true)
			{
				String pattern1 = "{";
				String pattern2 = "}";
				String filter = searchcor.getCriteria().replace("$", " ");
				Pattern p = Pattern.compile(Pattern.quote(pattern1) + "(.*?)" + Pattern.quote(pattern2));
				Matcher m = p.matcher(filter);
				String filterKey = "";
				String column = "";
				while (m.find()) {
				  filterKey = m.group(1);
				  
				  switch (filterKey) {
				case "hijriId": column = "HIJRI_YEAR";break;
				case "ReferenceNumber_C": column = "REFERENCE_NUMBER";break;
				case "Category": column = "TYPE";break;
				case "SentByContactGctId": column = "TRANSFER_FROM_DEPT_ID";break;
				case "SentByStructureGctId": column = "TRANSFER_FROM_DEPT_ID";break;
				case "ReceivedByContactGctId": column = "TRANSFER_TO_DEPT_ID";break;
				case "ReceivedByStructureGctId": column = "TRANSFER_TO_DEPT_ID";break;
				case "Subject_C": column = "LABEL";break;
				case "RegisterDate": column = "CREATION_DATE";break;
				case "Status": column = "STATUS";break;
				case "Purpose": column = "TRANSFER_PURPOSE";break;
				default:
					break;
				}
				 filter = filter.replace(filterKey, column);
				}
				filter = filter.replace("{", " ");
				filter = filter.replace("}", " ");
				filter = filter.replace("and    STATUS  != 67", " ");
				filter = filter.replace("STATUS  != 67", " ");
				filter = filter.replace("COLLATE Latin1_General_CI_AI", "");
				filter = filter.replace("TYPE  = 1", "( TYPE  = 'Incoming') ");
				filter = filter.replace("TYPE  = 5", "( TYPE  = 'Outgoing') ");
				filter = filter.replace("TYPE  = 7", "( TYPE  = 'Internal') ");
				filter = filter.replace("convert(date, CREATION_DATE )", "TO_DATE(CREATION_DATE, 'dd/MM/YYYY' )");
				filter = filter.replaceAll("(date,)([^CREATION_DATE]*)(\\)\\))", "$1$2" + ",101" + "$3");
                filter=filter.replace("LIKE N'","LIKE '");

//				searchCriteria = json.getString("Criteria").split(";#");
//				for(int i =0;i<searchCriteria.length;i++)
//				{
//					if(searchCriteria[i].indexOf(":")+1==searchCriteria[i].length())
//					{
//						continue;
//					}
//					System.out.println(java.net.URLDecoder.decode(searchCriteria[i], "UTF-8"));
//					tmpSearchCriteria = java.net.URLDecoder.decode(searchCriteria[i], "UTF-8").split(":");
//					searchMap.put(tmpSearchCriteria[0], tmpSearchCriteria[1]);
//				}
				list = getSearchCorrespondencesAdvIpad(filter,sUserCode);
			}
			else 
			{
			     String filter = java.net.URLDecoder.decode(searchcor.getCriteria()).replace("$", " ");
				 list 	  = getSearchTransferListString(sUserCode,filter);
				 
			}
			for (int i = 0; i < list.size(); i++) 
			{
//				customToolbarItemsList = new ArrayList();
				ToolbarItemsList    = new ArrayList();
				controlListVO 		= new ControlListVO();
				
			    gridInfoList 	 = new ArrayList<HashMap>();
				f 				 = list.get(i);
				
				transferType	 = f.getStringAttribute(FolderTransfer.Table.TRANSFER_TYPE, "");
				folderId	     = f.getStringAttribute(FolderTransfer.Table.FOLDERCODE   , "");
				transferId	     = f.getStringAttribute(FolderTransfer.Table.TRASNFERCODE , "");
				fromUser         = f.getStringAttribute(FolderTransfer.Table.TRANSFER_FROM , "");
				priorityID       = f.getStringAttribute(FolderTransfer.Table.TRANSFER_PRIORITY , "");
				
				if(f.getStringAttribute(FolderTransfer.Table.IS_NEW , "").equals("1"))
				{
					isNew		= true;
				}
				
				//if(language.equalsIgnoreCase("ar"))
				//	lockedBy		 = f.getStringAttribute( "LOCKEDNAME_AR", "");
				//else
				//	lockedBy		 = f.getStringAttribute( "LOCKEDNAME_EN", "");
				lockedBy="search";
				TableDesc tDesc = new TableDesc("CTS", tableName);
				
				fields = tDesc.getAllFieldsCollection();

				for(int j=0 ; j< fields.size();j++)
				{
				     field = fields.get(j).toString();
				    //GridInfo
				    
				    if(typeMap.get("Type").toString().compareToIgnoreCase(correspondenceTypes.INCOMING.toString()) == 0){
				    	
				    	if(typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.CREATED.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("LABEL") || field.equalsIgnoreCase("TRANSFER_FROM"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	
						    	String fieldValue =  f.getStringAttribute(field, "");
						    	
								
								
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								
								
								if(field.equalsIgnoreCase("reference_number"))
								{
									gridInfoHashMap.put("Label","Ref#");
								}
								else 	if(field.equalsIgnoreCase("LABEL"))
								{
									gridInfoHashMap.put("Label","Subject");
								}
								else 	if(field.equalsIgnoreCase("TRANSFER_FROM"))
								{
									gridInfoHashMap.put("Label","From User");
								}
//								else 	if(field.equalsIgnoreCase("target_name"))
//								{
//									gridInfoHashMap.put("Label","Sender");
//								}
								
								gridInfoHashMap.put("Value", fieldValue+" ");
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    	else if (typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("LABEL") 
						    		||field.equalsIgnoreCase("TRANSFER_FROM") 
						    		 || field.equalsIgnoreCase("transfer_from_dept")
						    		|| field.equalsIgnoreCase("RECEIVE_DATE"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	if(field.equalsIgnoreCase("TRANSFER_FROM")){
					    			field+= "_" + language.toUpperCase();
						    	}
						    	if(field.equalsIgnoreCase("transfer_from_dept")){
						    		if(language.equalsIgnoreCase("ar"))
						    			field+= "_AR";
						    	}
						    	//language
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								
								if(field.equalsIgnoreCase("transfer_from_dept") || field.equalsIgnoreCase("transfer_from_dept_ar"))
								{
									gridInfoHashMap.put("Label","Sender");
								} else if(field.equalsIgnoreCase("TRANSFER_FROM") || field.equalsIgnoreCase("TRANSFER_FROM_ar") || field.equalsIgnoreCase("TRANSFER_FROM_EN"))
								{
									gridInfoHashMap.put("Label","From User");
								}
								if(field.equalsIgnoreCase("reference_number"))
								{
									gridInfoHashMap.put("Label","Ref#");
								}
								else 	if(field.equalsIgnoreCase("LABEL"))
								{
									gridInfoHashMap.put("Label","Subject");
								}
								else 	if(field.equalsIgnoreCase("RECEIVE_DATE"))
								{
									gridInfoHashMap.put("Label","Date");
								}
								
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    	else if (typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("label")||field.equalsIgnoreCase("transfer_from")||field.equalsIgnoreCase("transfer_subject"))
							{
						    	
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}

				    }
				    else if(typeMap.get("Type").toString().compareToIgnoreCase(correspondenceTypes.INTERNAL.toString()) == 0){
				    	if(typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.CREATED.toString()) == 0){
				    		if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("LABEL")||field.equalsIgnoreCase("TRANSFER_FROM"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								
								if(field.equalsIgnoreCase("reference_number"))
								{
									gridInfoHashMap.put("Label","Ref#");
								}
								else 	if(field.equalsIgnoreCase("LABEL"))
								{
									gridInfoHashMap.put("Label","Subject");
								}
								else 	if(field.equalsIgnoreCase("TRANSFER_FROM"))
								{
									gridInfoHashMap.put("Label","From User");
								}
//								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
//								gridInfoHashMap.put("Label",field);
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    	else if (typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("LABEL") 
						    		||field.equalsIgnoreCase("TRANSFER_FROM")  
						    		|| field.equalsIgnoreCase("transfer_from_dept")
						    		|| field.equalsIgnoreCase("RECEIVE_DATE"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	if(field.equalsIgnoreCase("TRANSFER_FROM")){
					    			field+= "_" + language.toUpperCase();
						    	}
						    	if(field.equalsIgnoreCase("transfer_from_dept")){
						    		if(language.equalsIgnoreCase("ar"))
						    			field+= "_AR";
						    	}
						    	//language
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								
								if(field.equalsIgnoreCase("transfer_from_dept") || field.equalsIgnoreCase("transfer_from_dept_ar"))
								{
									gridInfoHashMap.put("Label","Sender");
								} else if(field.equalsIgnoreCase("TRANSFER_FROM") || field.equalsIgnoreCase("TRANSFER_FROM_ar") || field.equalsIgnoreCase("TRANSFER_FROM_EN"))
								{
									gridInfoHashMap.put("Label","From User");
								}
								if(field.equalsIgnoreCase("reference_number"))
								{
									gridInfoHashMap.put("Label","Ref#");
								}
								else 	if(field.equalsIgnoreCase("LABEL"))
								{
									gridInfoHashMap.put("Label","Subject");
								}
								else 	if(field.equalsIgnoreCase("RECEIVE_DATE"))
								{
									gridInfoHashMap.put("Label","Date");
								}
								
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    	else if (typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("label")||field.equalsIgnoreCase("transfer_from")||field.equalsIgnoreCase("transfer_subject"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    }
				    else if(typeMap.get("Type").toString().compareToIgnoreCase(correspondenceTypes.OUTGOING.toString()) == 0){
				    	if(typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.CREATED.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("LABEL")||field.equalsIgnoreCase("TRANSFER_FROM"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	
						    	String fieldValue =  f.getStringAttribute(field, "");
						    	gridInfoHashMap  = new HashMap();
						    	
						    	if(field.equalsIgnoreCase("reference_number"))
								{
									gridInfoHashMap.put("Label","Ref#");
								}
								else 	if(field.equalsIgnoreCase("LABEL"))
								{
									gridInfoHashMap.put("Label","Subject");
								}
								else 	if(field.equalsIgnoreCase("TRANSFER_FROM"))
								{
									gridInfoHashMap.put("Label","From User");
								}
						    	
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								
//								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    	else if (typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.INBOX.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("LABEL") 
						    		||field.equalsIgnoreCase("TRANSFER_FROM")
						    		 || field.equalsIgnoreCase("transfer_from_dept")
							    		|| field.equalsIgnoreCase("RECEIVE_DATE"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	if(field.equalsIgnoreCase("TRANSFER_FROM")){
					    			field+= "_" + language.toUpperCase();
						    	}
						    	if(field.equalsIgnoreCase("transfer_from_dept")){
						    		if(language.equalsIgnoreCase("ar"))
						    			field+= "_AR";
						    	}
						    	//language
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								
								if(field.equalsIgnoreCase("transfer_from_dept") || field.equalsIgnoreCase("transfer_from_dept_ar"))
								{
									gridInfoHashMap.put("Label","Sender");
								} else if(field.equalsIgnoreCase("TRANSFER_FROM") || field.equalsIgnoreCase("TRANSFER_FROM_ar") || field.equalsIgnoreCase("TRANSFER_FROM_EN"))
								{
									gridInfoHashMap.put("Label","From User");
								}
								if(field.equalsIgnoreCase("reference_number"))
								{
									gridInfoHashMap.put("Label","Ref#");
								}
								else 	if(field.equalsIgnoreCase("LABEL"))
								{
									gridInfoHashMap.put("Label","Subject");
								}
								else 	if(field.equalsIgnoreCase("RECEIVE_DATE"))
								{
									gridInfoHashMap.put("Label","Date");
								}
								
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							}
				    	}
				    	else if (typeMap.get("Status").toString().compareToIgnoreCase(correspondenceStatus.SENT.toString()) == 0){
						    if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("label")||field.equalsIgnoreCase("transfer_from")||field.equalsIgnoreCase("transfer_subject"))
							{
						    	if(field.equalsIgnoreCase("source") || field.equalsIgnoreCase("target")){
						    		field+= "_NAME";
						    	}
						    	
						    	String fieldValue =  f.getStringAttribute(field, "");
//						    	if(fieldValue != null && !fieldValue.isEmpty()){
								gridInfoHashMap  = new HashMap();
								gridInfoHashMap.put("Label",clsStaticData.transKeyWord(getFieldToTranslate(field),language.toUpperCase()));
								gridInfoHashMap.put("Value", fieldValue);
								gridInfoList.add(gridInfoHashMap);
//						    	}
							 }
				    	}
				    }
				    
				}
				//ToolbarItems
				isLocked = checkIfLocked(transferId);
				//IsCC
			    IsCC		     = getIsCC(transferType);
			    if(IsCC)
			    {
//			    	customToolbarItemsList = getCustomToolbarItemsCC(language);
			   	 	ToolbarItemsList        = getoolbarItemsCC();
			   	 	controlListVO.setCustomToolbarItems(null);
					controlListVO.setToolbarItems(ToolbarItemsList);
			    }
			    else 
			    {
			    	//ToolbarItems
					 ToolbarItemsList        = getoolbarItems();
//					List<HashMap> customToolbarItemsList  = getCustomToolbarItems(language);
//					customToolbarItemsList = getCustomToolbarItems(language);
			    }
				//Correspondence
//			    controlListVO.setCustomToolbarItems(customToolbarItemsList);
			    controlListVO.setCustomToolbarItems(null);
				controlListVO.setToolbarItems(ToolbarItemsList);
				HashMap correspHashMap  		      = new HashMap();
				correspHashMap.put("ClickableLock"    , true);
				correspHashMap.put("ControlList"      , controlListVO);
				correspHashMap.put("CorrespondenceId" , folderId);
				correspHashMap.put("GridInfo"         , gridInfoList);
				correspHashMap.put("IsCC"        	  , IsCC);
				correspHashMap.put("IsHighPriority"   , true);
				correspHashMap.put("IsLocked"  		  , isLocked);
				correspHashMap.put("IsNew"  		  , isNew);
				correspHashMap.put("Metadata"  		  , gridInfoList);
				correspHashMap.put("ShowLock"  		  , true);
				correspHashMap.put("Status"  		  , 0);
				correspHashMap.put("ThumbnailUrl"  	  , null);
				correspHashMap.put("TransferId"  	  , transferId);
				correspHashMap.put("Type"  	  		  , "1");
				correspHashMap.put("PriorityId"  	  , priorityID);
				correspHashMap.put("PrivacyId"  	  , "1");
				correspHashMap.put("CategoryId"  	  , inboxId);
				correspHashMap.put("FromUser"  	  	  , fromUser);
				correspHashMap.put("IsTransferredToContact" , false);
				correspHashMap.put("LockedBy" , lockedBy);
				
				
				correspondences.add(correspHashMap);
			}
//			for (int i = 0; i < list.size(); i++) 
//			{
//			    gridInfoList 	 = new ArrayList<HashMap>();
//				f 				 = list.get(i);
//				transferType	 = f.getStringAttribute(FolderTransfer.Table.TRANSFER_TYPE, "");
//				folderId	     = f.getStringAttribute(FolderTransfer.Table.FOLDERCODE   , "");
//				transferId	     = f.getStringAttribute(FolderTransfer.Table.TRASNFERCODE , "");
//			    fields			 = f.getTDesc().getAllFieldsCollection();
//			    
//				for(int j = 0; j < fields.size(); j++)
//				{
//					 field = fields.get(j).toString();
//					 if(field.equalsIgnoreCase("reference_number")||field.equalsIgnoreCase("label")||field.equalsIgnoreCase("transfer_from")||field.equalsIgnoreCase("transfer_subject"))
//					{
//						gridInfoHashMap  = new HashMap();
//						gridInfoHashMap.put("Label", clsStaticData.transKeyWord(field,language.toUpperCase()));
//						gridInfoHashMap.put("Value", f.getStringAttribute(field, ""));
//						gridInfoList.add(gridInfoHashMap);
//					}
//				}
//				//ToolbarItems
//				controlListVO.setCustomToolbarItems(customToolbarItemsList);
//				controlListVO.setToolbarItems(ToolbarItemsList);
//				//IsCC
//			    IsCC		     = getIsCC(transferType);
//			    if(IsCC)
//			    {
////			    	customToolbarItemsList = getCustomToolbarItemsCC(language);
//			   	 	ToolbarItemsList        = getCorrespondenceBO.getoolbarItemsCC();
//			   	 	controlListVO.setCustomToolbarItems(null);
//					controlListVO.setToolbarItems(ToolbarItemsList);
//			    }
//			    else 
//			    {
//			    	//ToolbarItems
//					 ToolbarItemsList        = getCorrespondenceBO.getoolbarItems();
////					List<HashMap> customToolbarItemsList  = getCustomToolbarItems(language);
//					customToolbarItemsList = getCorrespondenceBO.getCustomToolbarItems(language);
//			    }
//				//Correspondence
//				HashMap correspHashMap  		      = new HashMap();
//				correspHashMap.put("ClickableLock"    , false);
//				correspHashMap.put("ControlList"      , controlListVO);
//				correspHashMap.put("CorrespondenceId" , folderId);
//				correspHashMap.put("GridInfo"         , gridInfoList);
//				correspHashMap.put("IsCC"        	  , IsCC);
//				correspHashMap.put("IsHighPriority"   , false);
//				correspHashMap.put("IsLocked"  		  , true);
//				correspHashMap.put("IsNew"  		  , false);
//				correspHashMap.put("Metadata"  		  , gridInfoList);
//				correspHashMap.put("ShowLock"  		  , true);
//				correspHashMap.put("Status"  		  , 0);
//				correspHashMap.put("ThumbnailUrl"  	  , null);
//				correspHashMap.put("TransferId"  	  , transferId);
//				correspHashMap.put("Type"  	  		  , "1");
//				correspondences.add(correspHashMap);
//			}

			searchCorrespondencesVO.setTotal(correspondences.size());
			searchCorrespondencesVO.setCorrespondences(correspondences);
//			searchCorrespondencesVO.setCorrespondences(correspondences);
			searchCorrespondencesVO.setStatus(1);
			searchCorrespondencesVO.setErrorMessage(null);
		} 
			catch (Exception e)
		{
		    e.printStackTrace();
		}
		System.out.println("gson.toJson(searchCorrespondencesVO)["+gson.toJson(searchCorrespondencesVO)+"]");
		return gson.toJson(searchCorrespondencesVO);
//		return null;
	}

	@SuppressWarnings("rawtypes")
	public List<HashMap> getoolbarItems() throws Exception
	{
		List<HashMap>  toolbarItemsList    = new ArrayList<HashMap>();
		HashMap        toolbarHashMap      = null;
		List<HashMap>  toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap        toolbarHashMapChi   = null;
		HashMap		   controlHashMap	   = null;
		
		//XML CTSMobileConfig Param
		String param 				       = clsStaticData.getServiceParamValue("ctsc", "CTSMobileConfig", "");
		Template template			       = new Template();
//		param 							   = template.fillESVariables(param);
		List<Element> eltRoot 			   = new clsJDOM(param).getRootElement().getChildren(); 
		List<Element> eltChildName		   = null;
		String name					       = null;
		String children					   = null;
	    String label					   = null;
		HashMap childrenInput	           = null;
		String nameChildren				   = null;
		Boolean	display;
		Boolean	quickAction;
		Boolean showInOfflineMode;
		try
		{
			for (Element eltAction : eltRoot)
			{
				childrenInput  = null;
				toolbarHashMap = new HashMap();
				name	  	   = eltAction.getAttributeValue("Name");
				children  	   = eltAction.getAttributeValue("Children");
				if(children.equals("true"))
				{
					controlHashMap	  = new HashMap();
					controlHashMap.put("CustomToolbarItems", null);
				    eltChildName 	  = eltAction.getChildren("NODE");
					for(Element eltNames : eltChildName)
					{
						toolbarHashMapChi = new HashMap();
						nameChildren      = eltNames.getAttributeValue("Name");
						children  	   	  = eltAction.getAttributeValue("Children");
						display   	      = Boolean.valueOf(eltAction.getAttributeValue("Display"));
						label	          = eltAction.getAttributeValue("Label");
						quickAction       = Boolean.valueOf(eltNames.getAttributeValue("QuickAction"));
						showInOfflineMode = Boolean.valueOf(eltNames.getAttributeValue("ShowInOfflineMode"));
						toolbarHashMapChi.put("Children"	, null);
						toolbarHashMapChi.put("Display" 	, display);
						toolbarHashMapChi.put("Label"	    , label);
						toolbarHashMapChi.put("Name"		, nameChildren);
						toolbarHashMapChi.put("QuickAction" , quickAction);
//						toolbarHashMapChi.put("ShowInOfflineMode" , showInOfflineMode);
						toolbarItemsListChi.add(toolbarHashMapChi);
						controlHashMap.put("ToolbarItems"   , toolbarItemsListChi);
						childrenInput 	  = controlHashMap;
					}
				}
				display   	   = Boolean.valueOf(eltAction.getAttributeValue("Display"));
				label	       = eltAction.getAttributeValue("Label");
				quickAction    = Boolean.valueOf(eltAction.getAttributeValue("QuickAction"));
				showInOfflineMode = Boolean.valueOf(eltAction.getAttributeValue("ShowInOfflineMode"));
				toolbarHashMap.put("Children"	 , childrenInput);
				toolbarHashMap.put("Display" 	 , display);
				toolbarHashMap.put("Label"	     , label);
				toolbarHashMap.put("Name"		 , name);
				toolbarHashMap.put("QuickAction" , quickAction);
//				toolbarHashMap.put("ShowInOfflineMode" , showInOfflineMode);
				toolbarItemsList.add(toolbarHashMap);
			}
		} 
			catch (Exception e)
		{
			e.printStackTrace();
		}
		return toolbarItemsList;
	}
	
	public static String getFieldToTranslate(String field){
		String retVal = field;
		
		switch (StringUtils.upperCase(field)) {
		case "TRANSFER_SUBJECT":
			retVal = "Direction";
			break;

		default:
			break;
		}
		
		return retVal;
	}
	
	
	@SuppressWarnings("rawtypes")
	public List<HashMap> getoolbarItemsCC() throws Exception
	{
		List<HashMap>  toolbarItemsList    = new ArrayList<HashMap>();
		HashMap        toolbarHashMap      = null;
		List<HashMap>  toolbarItemsListChi = new ArrayList<HashMap>();
		HashMap        toolbarHashMapChi   = null;
		HashMap		   controlHashMap	   = null;
		HashMap 		childrenInput	   = null;
		
		//XML CTSMobileConfig Param
		
		try
		{
				toolbarHashMap = new HashMap();
				toolbarHashMap.put("Children",null);
				toolbarHashMap.put("Display",true);
				toolbarHashMap.put("Label","");
				toolbarHashMap.put("Name","MetaData");
				toolbarHashMap.put("QuickAction",false);
				toolbarHashMap.put("ShowInOfflineMode",true);
				///////////////////////////////////////////////
				toolbarItemsList.add(toolbarHashMap);
				
				
				toolbarHashMap = new HashMap();
				controlHashMap	  = new HashMap();
				controlHashMap.put("CustomToolbarItems", null);
				// begin of the loop
				toolbarHashMapChi = new HashMap();
				toolbarHashMapChi.put("Children"	, null);
				toolbarHashMapChi.put("Display" 	, true);
				toolbarHashMapChi.put("Label"	    , "");
				toolbarHashMapChi.put("Name"		, "ShowAttachments"	);
				toolbarHashMapChi.put("QuickAction" , false);
				toolbarHashMapChi.put("ShowInOfflineMode",true);
				toolbarItemsListChi.add(toolbarHashMapChi);
				controlHashMap.put("ToolbarItems"   , toolbarItemsListChi);
				childrenInput 	  = controlHashMap;
				
				
				
				
				toolbarHashMap = new HashMap();
				toolbarHashMap.put("RChildren",childrenInput);
				toolbarHashMap.put("Display",true);
				toolbarHashMap.put("Label","");
				toolbarHashMap.put("Name","Attachments");
				toolbarHashMap.put("QuickAction",false);
				toolbarHashMap.put("ShowInOfflineMode",true);
				toolbarItemsList.add(toolbarHashMap);
				///////////////////////////////////////////////
				
				
				
				toolbarHashMap = new HashMap();
				toolbarHashMap.put("Children",null);
				toolbarHashMap.put("Display",true);
				toolbarHashMap.put("Label","");
				toolbarHashMap.put("Name","Dismiss");
				toolbarHashMap.put("QuickAction",true);
				toolbarHashMap.put("ShowInOfflineMode",false);
				///////////////////////////////////////////////
				toolbarItemsList.add(toolbarHashMap);
			
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
		return toolbarItemsList;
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
			String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String userId = CurrentESSession.getAttributeString("ctsUserId", "");
//			ObjectList<RoleOrg> departments = CurrentCTSPreferences.getUserReceiverDepartements(token);
//			for (int i = 0; i < departments.size(); i++)
//			{
//				strBufRoles.append("'");
//				strBufRoles.append(departments.get(i).getRoleName().toString());
//				strBufRoles.append("'");
//				if (i != departments.size() - 1)
//				{
//					strBufRoles.append(",");
//				}
//			}
		//	getCurrentDepartment(token); ribal i can remove strBufRoles.toString() and put getCurrentDepartment(token) 
//filter = "TYPE  = '"+type+"' and TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') and ((TRANSFER_TO = '"+sUserCode+"' and TRANSFER_TO_DEPT in ("+getDepartments(sUserCode)+")  and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')  "
//+ "or (TRANSFER_TO is null and TRANSFER_TO_DEPT in ("+getDepartments(sUserCode)+") and COALESCE(privacy,'0') <= '"+CurrentCTSPreferences.getMaxUserPrivacy(sUserCode)+"')) and (DELETE_FLAG != '1' OR DELETE_FLAG IS NULL)";

			sqlQuery  = "select *";
			sqlQuery += " from   CTS_FOLDER_TRANSFER_INBOX " ;
			sqlQuery += " WHERE TRANSFER_STATUS IN ( 'Inbox', 'Deactivated') and ((TRANSFER_TO_id = "+userId+" and TRANSFER_TO_DEPT_id = "+departmentId+"  and COALESCE(privacy,'0') <= "+CurrentCTSPreferences.getMaxUserPrivacy(token)+")  "
					// + FolderTransfer.Table.TRANSFER_STATUS + " = 'Inbox' and (" + FolderTransfer.Table.TRANSFER_TO + " = '" + token + "' or "+ FolderTransfer.Table.TRANSFER_TO_DEPT + " in(" + strBufRoles.toString() + "))";
					+ "or (TRANSFER_TO_id is null and TRANSFER_TO_DEPT_id =  "+departmentId+" ) and COALESCE(privacy,'0') <= "+CurrentCTSPreferences.getMaxUserPrivacy(token)+" ) ";

			sqlQuery += " and "+filter;
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		System.out.println("********sqlQuery***************"+sqlQuery);
		return fct.list(sqlQuery);  
	} 
	
	  public ObjectList<FolderTransfer> getSearchTransferListString(final String sUserCode, final String criteria) throws Exception {
	        String sqlQuery = null;
	        final StringBuffer strBufRoles = new StringBuffer();
	        final CTSObjectsFactory<FolderTransfer> fct = (CTSObjectsFactory<FolderTransfer>)new CTSObjectsFactory((Class)FolderTransfer.class, "CTS_FOLDER_TRANSFER");
//	        final ObjectList<RoleOrg> departments = (ObjectList<RoleOrg>)CurrentCTSPreferences.getUserReceiverDepartements(sUserCode);
//	        for (int i = 0; i < departments.size(); ++i) {
//	            strBufRoles.append("'");
//	            strBufRoles.append(((RoleOrg)departments.get(i)).getRoleName().toString());
//	            strBufRoles.append("'");
//	            if (i != departments.size() - 1) {
//	                strBufRoles.append(",");
//	            }
//	        }
	        
	        String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			String userId = CurrentESSession.getAttributeString("ctsUserId", "");
	        sqlQuery = "select *";
	        sqlQuery = String.valueOf(sqlQuery) + " from CTS_FOLDER_TRANSFER_INBOX";
	        sqlQuery = String.valueOf(sqlQuery) + " WHERE TRANSFER_STATUS in('Inbox','Closed') and (TRANSFER_TO_id = " + userId + " or " + "TRANSFER_TO_DEPT_id = "+departmentId+")";
	        sqlQuery = String.valueOf(sqlQuery) + "and (LOWER(REFERENCE_NUMBER) like'%" + criteria + "%' or LOWER(" + "LABEL" + ") like '%" + criteria + "%' or LOWER(" + "TRANSFER_FROM" + ") like '%" + criteria + "%'or LOWER(" + "TRANSFER_SUBJECT" + ") like '%" + criteria + "%')";
	        return (ObjectList<FolderTransfer>)fct.list(sqlQuery);
	    }

	
}
