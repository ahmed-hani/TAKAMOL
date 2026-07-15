package es.ipadCts.customtransfer;


import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Vector;

import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.transfer.impl.TransferBOImpl;
import es.cls.core.control.impl.ControlDateHijri;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.Preference;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.transfer.TransferData;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.fld.Folder;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.multipletransfer.CustomTransfersReqVO;
import es.ipadCts.multipletransfer.TransferNode;
import es.ipadCts.result.ResultVO;

public class CustomTransferBO extends BaseAction
{
	String userCode = null;
//	public Object sendTransfers(MultipleTransfers transfers) throws Exception
	// new modify
	public Object sendTransfers(CustomTransfersReqVO multiTransfersReqVO) throws Exception
	{
		
		TransferData transferData 	= null;
		DBUtil 		 db 		  	= null;
		String 		 transferId   	= null; 
		String 		 sql 		  	= "";
		ResultSet 	 rs			  	= null;
		ResultSet 	 res			  	= null;
		String 	 	 folderId     	= null;
		StringBuffer buffer 	  	= new StringBuffer();
		TransferNode tmpNode 	  	= new TransferNode();
		Folder 		 folder 	  	= null; 
		TransferNode[] transfers;   
		Transfer 	 parentTransfer = null;
//		String       userId         = null;
//		String       userName       = null;
		String 		 tmpId 			= null;
		String 		 tmpName 		= null;
		boolean      isUser 		= Boolean.TRUE;
		Preference 	 preference     =  null;
		String 		 defaultDepart  = null;
		ResultVO     resultVO       = new ResultVO ();
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		SimpleDateFormat dueDateFormat = new SimpleDateFormat("MM-dd-yyyy");
		userCode = multiTransfersReqVO.getToken();
//		userCode = CTSServiceUtil.validate(multiTransfersReqVO.getToken());
		try
		{
			db 		= new DBUtil();
//			ObjectMapper objectMapper = new ObjectMapper();
//			MultipleTransfers multipleTransfers = objectMapper.readValue(json.toString(), MultipleTransfers.class);
			
			folderId = multiTransfersReqVO.getCorrespondenceId();
			transferId = multiTransfersReqVO.getTransferId();
			
			JSONObject mainObj = new JSONObject();
			JSONObject tranObj = new JSONObject();
			mainObj.put("token", CurrentESSession.getUserCode());
			mainObj.put("document", folderId);
			mainObj.put("parentTransfer", transferId);
			mainObj.put("CConly", "false");
			mainObj.put("menuMode", "Inbox");
			
			Date today = new Date();
			Calendar c = Calendar.getInstance();
	        c.setTime(today);
	        c.add(Calendar.DAY_OF_MONTH, 10);
	        
	        Date currentDatePlusTen = c.getTime();
	        String dueDate = format.format(currentDatePlusTen);
	        
	        String testt = arabicToDecimal(dueDateFormat.format(currentDatePlusTen));
//			if(tmpNode.)
			String test  = formatedDate(testt);
			Date date= dueDateFormat.parse(test);
			
			String hijriDueDate = ControlDateHijri.getHijriDate(date, "mm-dd-yyyy");
			
			boolean isTaamim = multiTransfersReqVO.getToAll();
			if(isTaamim)
			{
				Preference userPreference= CurrentCTSPreferences.getCTSUserPreference(multiTransfersReqVO.getToken());
				String currentDep =   userPreference.getDefaultDepartment();
				Map<String, Vector<String>> childRecords = new HashMap<String, Vector<String>>();
				SqlTool.selectToMapOfVectors("CTS", "select r.dkey from cts_role_org rg join "+db.getDBShema()+".csrole r on rg.role_name = r.name where rg.role_name != '"+currentDep+"' start with rg.role_name = '"+currentDep+"' connect by prior rg.role_name = rg.parent_role", childRecords);
				Set<String> childDeps = childRecords.keySet();
				transfers = new TransferNode[childDeps.size()];
				
				int k = 0;
				for(String childDep : childDeps)
				{
						TransferNode toNode = new TransferNode();
						toNode.setDestinationId(childDep);
						toNode.setNote(multiTransfersReqVO.getNote());
						toNode.setPurposeId(multiTransfersReqVO.getPurposeId());
						toNode.setTransferDestType("CC");
						transfers[k++] = toNode;
					
				}
			}
			else
			{
				String toId = multiTransfersReqVO.getDestinationToIds();
				String ccIds = multiTransfersReqVO.getDestinationCCIds();
				
				JSONArray arr = new JSONArray();
//				for (int i = 0; i < transfers.length; i++)
//				{
					tmpId =toId;
					if(tmpId.indexOf("_") > 0)
					{
						tranObj.put("RecipientIsContact", "true");
						String [] tm = tmpId.split("_");
						tmpId = tm[1]+"_"+tm[0];
					}
					else
					{
						tranObj.put("RecipientIsContact", "false");
					}
					
					if (multiTransfersReqVO.getNote() != null && multiTransfersReqVO.getNote().length() > 1) 
					{
						tranObj.put("Comments", multiTransfersReqVO.getNote());
					}
					else
					{
						tranObj.put("Comments", "");
					}
					tranObj.put("CCed", "false");
					tranObj.put("PublicComment", "");
					String priority="1";
					if(multiTransfersReqVO.getPriorityId()!=null && !multiTransfersReqVO.getPriorityId().isEmpty())
						priority=multiTransfersReqVO.getPriorityId();
					
					tranObj.put("Purpose", multiTransfersReqVO.getPurposeId());
					tranObj.put("Priority",priority);
					tranObj.put("RecipientIsGroup", "");
					tranObj.put("RecipientGctId", tmpId);
					tranObj.put("genericId", tmpId);
					tranObj.put("isExternal", "false");
					tranObj.put("menuMode", "Inbox");
					tranObj.put("isFollowUp", "false");
					arr.put(tranObj);
					
					if(ccIds != "")
					{
						String[] CCInternal = ccIds.split(",");
						for(int j=0;j<CCInternal.length;j++)
						{
							tmpId = CCInternal[j];
							tranObj = new JSONObject();
							if(CCInternal[j].indexOf("_") > 0)
							{
								tranObj.put("RecipientIsContact", "true");
								String [] tm = CCInternal[j].split("_");
								tmpId = tm[1]+"_"+tm[0];
							}
							else
							{
								tranObj.put("RecipientIsContact", "false");
							}
							
							if (multiTransfersReqVO.getNote() != null && multiTransfersReqVO.getNote().length() > 1) 
							{
								tranObj.put("Comments", multiTransfersReqVO.getNote());
							}
							else
							{
								tranObj.put("Comments", "");
							}
							tranObj.put("CCed", "true");
							tranObj.put("PublicComment", "");
							
							if(multiTransfersReqVO.getPriorityId()!=null && !multiTransfersReqVO.getPriorityId().isEmpty())
								priority=multiTransfersReqVO.getPriorityId();
							
							
							tranObj.put("Purpose", multiTransfersReqVO.getPurposeId());
							tranObj.put("Priority",priority);
							tranObj.put("RecipientIsGroup", "");
							tranObj.put("RecipientGctId", tmpId);
							tranObj.put("genericId", tmpId);
							tranObj.put("isExternal", "false");
							tranObj.put("menuMode", "Inbox");
							tranObj.put("isFollowUp", "false");
							arr.put(tranObj);
						}
					}
					
					TransferBOImpl theBO = new TransferBOImpl();
					mainObj.put("transfers", arr);
					String result = theBO.CreateMultiTransfer(mainObj.toString(),false);
				
//				List<String> splittedCCIds = new ArrayList<String>();
//				if(!ccIds.isEmpty())
//				{
//					splittedCCIds = Arrays.asList(ccIds.split(";"));
//				}
//				
//				transfers = new TransferNode[splittedCCIds.size() + 1];
//				
//				TransferNode toNode = new TransferNode();
//				toNode.setDestinationId(toId);
//				toNode.setNote(multiTransfersReqVO.getNote());
//				toNode.setPurposeId(multiTransfersReqVO.getPurposeId());
//				toNode.setTransferDestType("TO");
//				
//				transfers[0] = toNode;
//				
//				int k = 1;
//				for(String ccId : splittedCCIds)
//				{
//					TransferNode ccNode = new TransferNode();
//					ccNode.setDestinationId(ccId);
//					ccNode.setNote(multiTransfersReqVO.getNote());
//					ccNode.setPurposeId(multiTransfersReqVO.getPurposeId());
//					ccNode.setTransferDestType("CC");
//					
//					transfers[k++] = ccNode;
//				}
			}
			
//			folder 		   = new Folder(folderId);
//			folder.setId(folderId);
//			parentTransfer = new Transfer(transferId);
//			
//			preference    = CurrentCTSPreferences.getCTSUserPreference(userCode);
//			defaultDepart = preference.getDefaultDepartment();
//			
//			String userDept = "";
//			for (int i = 0; i < transfers.length; i++)
//			{
//				userDept = "";
//				transferData = null;
//				buffer  = new StringBuffer();
//				tmpNode = new TransferNode();
//				tmpNode = transfers[i];
//				tmpId   = "";
//				tmpId 	= tmpNode.getDestinationId();
//				if(tmpId.indexOf("_") > 0)
//				{
//					userDept = tmpId.substring(tmpId.indexOf("_")+1);
//					tmpId = tmpId.substring(0,tmpId.indexOf("_"));
//					isUser = true;
//				}
//				else
//				{
//					isUser = false;
//				}
//				if(isUser == true)
//				{
//					sql = "SELECT * from  "+db.getDBShema()+".CSUSER where DKEY = " + tmpId;
//					res 	= db.execQuery(sql);
//					while (res != null && res.next())
//					{
//						tmpName = res.getString("usercode");
//					}
//				}
//				else
//				{
//					sql 	= "SELECT * from  "+db.getDBShema()+".CSROLE where dkey = " + tmpId;
//					rs 		= db.execQuery(sql);
//					while (rs != null && rs.next())
//					{
//						tmpName = rs.getString("name");
//					}
//				}
//				
//				buffer.append("<TRANSFER>\n");
//				
//				if(tmpNode.getTransferDestType().equals("TO"))
//				{
//					if (isUser)
//					{
//						buffer.append("  <TO> \n <USER><![CDATA[" + tmpName + "]]></USER>\n");
//						buffer.append("  </TO> \n");
//					} else
//					{
//						buffer.append("  <TO> \n <ROLE><![CDATA[" + tmpName + "]]></ROLE>\n");
//						buffer.append("  </TO> \n");
//					}
//					buffer.append("  <CC> \n");
//					buffer.append("  </CC> \n");
//				}
//				else
//				{
//					buffer.append("  <TO> \n");
//					buffer.append("  </TO> \n");
//					if (isUser)
//					{
//						buffer.append("  <CC> \n <USER><![CDATA[" + tmpName + "]]></USER>\n");
//						buffer.append("  </CC> \n");
//					} else
//					{
//						buffer.append("  <CC> \n <ROLE><![CDATA[" + tmpName + "]]></ROLE>\n");
//						buffer.append("  </CC> \n");
//					}
//				}
//				
//				buffer.append("  <HIDEATTS> \n");
//				buffer.append("  </HIDEATTS> \n");
//				buffer.append("  <ATTS> \n");
//				buffer.append("  </ATTS> \n");
//				buffer.append("  <PURPOSE><![CDATA[" + tmpNode.getPurposeId() + "]]></PURPOSE>\n");
//				
//				buffer.append("  <DUEDATE><![CDATA[" + dueDate + "]]></DUEDATE>");
//				buffer.append("  <CREATED_BY_ORGANIZATION><![CDATA[" + defaultDepart + "]]></CREATED_BY_ORGANIZATION>");
////				if(tmpNode.)
//				
//				buffer.append("  <HIJRIDUEDATE><![CDATA[" + hijriDueDate + "]]></HIJRIDUEDATE>");
//				buffer.append("	 <PRIORITY><![CDATA[1]]></PRIORITY>"); //Default value
//				if(tmpNode.getNote()!=null && tmpNode.getNote().length()>1)
//				{
//					buffer.append("        <SUBJECT><![CDATA[ "+tmpNode.getNote()+" ]]></SUBJECT>\n"); // Should be tmpNode.getTransferSubject()
//				}
//				buffer.append("        <TRANSFERDESTTYPE><![CDATA[ "+tmpNode.getTransferDestType()+" ]]></TRANSFERDESTTYPE>\n"); 
//				buffer.append("        <NOTES><![CDATA[ "+ tmpNode.getNote() +" ]]></NOTES>\n");
//				buffer.append("     </TRANSFER>\n");
//				//MBA
////				if (isUser)
////					transferData  = new TransferData(parentTransfer, buffer.toString(),userDept);
////				else
//					transferData  = new TransferData(parentTransfer, buffer.toString());
//				transferData.createTransfersTablet(userCode,defaultDepart,userDept,isTaamim);
//			}



			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		} 
		catch (Exception e )
		{
			resultVO.setErrorMessage("Error while sending the transfer");
			resultVO.setStatus(0);
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.closeRS(res);
//			rs.close();
//			res.close();
			DBUtil.close(db);
		}
		return gson.toJson(resultVO);
	}
	
	public String formatedDate(String str)
	{
//		String str = "08/23/2015";
		String time="";
		String[] ar;
		int i=0;
		
		for (String retval: str.indexOf("/")>0?str.split("/"):str.indexOf("\\")>0?str.split("\\"):str.indexOf("-")>0?str.split("-"):null)
		{
			if(i==0)
			{
				time = retval;
			}
			else
			{
				time=time+"-"+retval;
			}
			i++;
		}
		return time;
	}
	
}