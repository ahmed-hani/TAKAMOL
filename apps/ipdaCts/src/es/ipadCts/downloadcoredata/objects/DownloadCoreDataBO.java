package es.ipadCts.downloadcoredata.objects;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.ctsc.objects.FavoriteUser;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.organization.OrganizationSendingRulesLan;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.correspondence.correspondenceBO.GetCorrespondenceBO;
import es.ipadCts.findrecipient.FindRicipientBO;

public class DownloadCoreDataBO extends BaseAction
{
	@SuppressWarnings("rawtypes")
	public String download(String sUserCode, HttpServletRequest request, String language) throws Exception
	{
		List<HashMap> 		correspondences 	= null;
		List 		  		tmpFolderList   	= null;
		List 				dataItemsList		= null;
		List				listDestination		= null;
//		List 		  		folderList 	  		= new ArrayList();
		List 		  		inboxesList 	  	= new ArrayList();
		List				sectionList			= new ArrayList();
		List				folderAttachList	= new ArrayList();
		
		String 		  		tmpCorrespId 	  	= null;
		String 		  		tmpTransferId   	= null;
		String 				id 					= null;
		
		GetCorrespondenceBO getCorrespondenceBO = new GetCorrespondenceBO();
		GetAttachmentBO     getAttachmentBO		= new GetAttachmentBO();
		DownloadCoreDataVO  downloadCoreDataVO  = new DownloadCoreDataVO();	
		
		Map 	   			tmpCorresp		 	= null;
		Map 				allInboxesMap 	 	= null;
		Map					inboxesHash			= null;
		Map					sectionMap			= null;
		Map     			dataItemsHash 	 	= new HashMap();
		Map     			folderAttachMap 	= new HashMap();
		long				userId  ;
		UserAPI userAPI = new UserAPI(sUserCode);
		
		userId = userAPI.getUser().getUserID();
		
		Iterator 			inboxesIt			= null;
		
		Iterator 			correspIt 			= null;
		Map typeMap = null;
		Map.Entry 			entryInboxMap  ;
		Map.Entry 			testMap  ;
		Preference preference ; 
		String currentDep ;
		RoleAPI rapi ; 
		String orgId = null;
		int total ;
		try
		{
			 allInboxesMap 	= getAllInboxesIds(sUserCode);
			 inboxesIt 		= allInboxesMap.entrySet().iterator();
			 
			 preference = CurrentCTSPreferences.getCTSUserPreference(sUserCode);
			 currentDep = preference.getDefaultDepartment();
			 rapi= new RoleAPI(currentDep);
			 orgId = String.valueOf(rapi.getRole().getRoleID());  
			 // filling the inboxes (correspondences and attachments (dataItems))
			     while (inboxesIt.hasNext()) 
			    {
			    	correspondences = new ArrayList();
			    	dataItemsList	= new ArrayList();
			    	inboxesHash		= new HashMap();
			    	entryInboxMap 	=(Map.Entry)inboxesIt.next();
			    	typeMap = new HashMap<>();
			        id 				= String.valueOf(entryInboxMap.getKey());
			        typeMap = getType(id);
			        total = getTotal(sUserCode, typeMap,false);
			        correspondences = getCorrespondenceBO.correspondences(id, sUserCode,language,"0",String.valueOf(total), "");
			        for(int i =0 ; i<correspondences.size();i++)
			        {
			        	tmpCorresp 		= new HashMap();
			        	tmpCorresp 		= correspondences.get(i);
			        	correspIt       = null;
			        	tmpFolderList   = new ArrayList();
			        	tmpCorrespId    = null;
			        	dataItemsHash  = new HashMap();
			        	folderAttachList = new ArrayList();
			        	tmpTransferId	= null;
//			        	folderList		= new ArrayList();
			        	correspIt  		= tmpCorresp.entrySet().iterator();
			        	
			        	/*while (correspIt.hasNext())
			        	{
			        		testMap      = (Entry) correspIt.next();
			        	}*/
			        	tmpCorrespId  	= tmpCorresp.get("CorrespondenceId").toString();
			        	tmpTransferId 	= tmpCorresp.get("TransferId").toString();
			        	
			        	folderAttachList = getAttachmentBO.getFolder(tmpCorrespId, tmpTransferId, sUserCode, request,language,"");
			        	
//			        	System.out.println(folderAttachList.size());
//			        	System.out.println(folderAttachList);
			        	dataItemsHash.put("Correspondence",tmpCorresp);
			        	dataItemsHash.put("Folders",folderAttachList);
			        	dataItemsList.add(dataItemsHash);
			        	//////////////////////////////////////////////////////////////////////////////////
			        	
			        	/*
			        	 * 
			        	 * folderAttachMap.put("Attachments",listAttachment)
			        	 * folderAttachMap.put("Id",folderId)
			        	 * folderAttachMap.put("Name",foldername)
			        	 * */
//			        	///////////////////////////////////////
			        }
			        inboxesHash.put("DataItems", dataItemsList);
			        inboxesHash.put("Id",id);
			        inboxesList.add(inboxesHash);
			    }
			    // filling the sections
			    for(int i = 0 ;i<3;i++)
			    {
			    	sectionMap 	    = new HashMap();
			    	listDestination = new ArrayList();
			    	
			    	fillListDestination(listDestination,i,orgId,currentDep,userId,sUserCode);
			    	sectionMap.put("Destination",listDestination);
			    	sectionMap.put("Id",i);
			    	sectionMap.put("Value",FindRicipientBO.destinationMap.get(i));
			    	sectionList.add(sectionMap);
			    }
			 downloadCoreDataVO.setErrorMessage(null);
			 downloadCoreDataVO.setStatus(1);
			 downloadCoreDataVO.setInboxes(inboxesList);
			 downloadCoreDataVO.setSections(sectionList);
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		return gson.toJson(downloadCoreDataVO);
	}
	public void fillListDestination(List listDestination, int typeId, String orgId,String orgName, long userId2,String userCode) throws Exception
	{
		DBUtil db 			= null;
		String sql 			= "";
		ResultSet rs		= null;
		String userName 	= null;
		String userId 		= null;
		Map destinationMap  = null;
		DBUtil dbUtilCTS = null;
		try
		{
			db  = new DBUtil();
			dbUtilCTS = new DBUtil(clsStaticData.getServiceParamValue("ctsc", "CTSEXTDBNAME", ""));
			if (typeId == 0)
			{
				sql = "SELECT DKEY as id, USERCODE as name  from csuser where dkey <>" +userId2;
				rs = db.execQuery(sql);
				while (rs != null && rs.next())
				{
					destinationMap  = new HashMap();
					userName 		= db.getFieldValue(rs, "name");
					userId 			= db.getFieldValue(rs, "id");
					destinationMap.put("Id", userId);
					destinationMap.put("Value", userName);
					listDestination.add(destinationMap);
				}
			} else 
				if(typeId == 1)
			{
				sql = "select "+OrganizationSendingRulesLan.Table.REC_DEPART_NAME+" as name, "+OrganizationSendingRulesLan.Table.REC_DEPART_ID+" as id from "+OrganizationSendingRulesLan.Table.TableName+" where SEND_DEPART_ID ="+orgId;
//				sql = "SELECT DKEY as id, name  from CSROLE ";
				rs 	= dbUtilCTS.execQuery(sql);
				while (rs != null && rs.next())
				{
					destinationMap  = new HashMap();
					userName 		= db.getFieldValue(rs, "name");
					userId 			= db.getFieldValue(rs, "id");
					destinationMap.put("Id"	  , userId);
					destinationMap.put("Value", userName);
					listDestination.add(destinationMap);
				}
				destinationMap = new HashMap(); // to add the current department ;
				destinationMap.put("Id"   , orgId);
				destinationMap.put("Value", orgName);
				listDestination.add(destinationMap);
				
			}
			else 
				if (typeId == 2)
				{
					sql = "select "+FavoriteUser.Table.NAME +" as name, dkey as id from "+FavoriteUser.Table.TableName +" where "+FavoriteUser.Table.USERCODE+" = '"+userCode+"'";
					rs = dbUtilCTS.execQuery(sql);
					while (rs != null && rs.next())
					{
						destinationMap  = new HashMap();
						userName 		= dbUtilCTS.getFieldValue(rs, "name");
						userId 			= dbUtilCTS.getFieldValue(rs, "id");
						destinationMap.put("Id"	  , userId);
						destinationMap.put("Value", userName);
						listDestination.add(destinationMap);
					}
					
					
				}
		} catch (Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			rs.close();
			db.close();
			dbUtilCTS.close();
		}
	}
}
