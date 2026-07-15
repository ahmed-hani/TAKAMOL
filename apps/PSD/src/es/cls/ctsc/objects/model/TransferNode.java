package es.cls.ctsc.objects.model;


import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import org.json.JSONArray;
import org.json.JSONObject;

import com.ibm.icu.util.Calendar;

import ects.srv.util.Utility;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.FolderLinkView;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferPurpose;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
 

public class TransferNode {
	private Transfer transfer;
	private ArrayList<TransferNode> nodes;

	protected TransferNode(Transfer transfer, List<Transfer> allTransfers) {
		super();
		this.transfer = transfer;
		this.nodes = new ArrayList<TransferNode>();
		for (Transfer t : allTransfers) {
			if (t.getParentID().equals(transfer.getID())) {
				nodes.add(new TransferNode(t, allTransfers));
			}
		}
	}

	public int getRowCount() {
		int count = 0;
		if (hasChildren()) {
			count = 1;
			int cc = 0;
			for (TransferNode n : nodes) {
				int c = n.getRowCount();
				if (cc < c) {
					cc = c;
				}
			}
			count=count+cc;
		}
		return count;

	}
	public boolean isLeaf() {
		return nodes.size() == 0;
	}

	public boolean hasChildren() {
		return !isLeaf();
	}

	public Transfer getTransfer() {
		return transfer;
	}

	public void setTransfer(Transfer transfer) {
		this.transfer = transfer;
	}

	public ArrayList<TransferNode> getNodes() {
		return nodes;
	}

	public void setNodes(ArrayList<TransferNode> nodes) {
		this.nodes = nodes;
	}

	public String getType() {
	
		return transfer.getStringAttribute(Transfer.Table.TRANSFER_TYPE, "");
	}
	

	SimpleDateFormat CLOSED_DATE_FORMAT =
	        new SimpleDateFormat("MMM dd yyyy hh:mma");
	public String getIcon() {
		/**
		 * icon-Root icon-Overdue icon-NotReceived icon-Closed icon-Received icon-Hold
		 */
		
		
		String iconCls = "";
		if (transfer.getParentID().length() == 0||transfer.getParentID().equals("-1")) {
			String csfolderstatus= SqlTool.selectOneString("CTS", "select status from CSFOLDER where DKEY ='" + transfer.getFolderID() + "' ");
			if(csfolderstatus.equalsIgnoreCase("Created")) {
				iconCls = "icon-startNode";
				}else {
			
			     iconCls = "icon-startClosedNode";
				}
		} else {
			String status = transfer.getStatus().toLowerCase();
			Date dueDate = null;
			try {
				String duedate = transfer.getStringAttribute(Transfer.Table.DUEDATE, "");
				dueDate = clsStaticData.dfVDF.parse(duedate);
			} catch (Exception e) {
			
			}
			Date closedDate = null;
			try {
			    String closedDateStr = transfer.getStringAttribute(
			            "CLOSED_DATE", "");
			    if (!closedDateStr.isEmpty()) {
			        closedDate = CLOSED_DATE_FORMAT.parse(closedDateStr);
			    }
			} catch (Exception e) {
			}
			
			String sentDateStr= SqlTool.selectOneString("CTS", "select TRANSFER_DATE from CTS_TRANSFER where PARENT_TRANSFER='" + transfer.getID() + "' ");
			Date sentDate = null;
			try {
			   
			    if (!sentDateStr.isEmpty()) {
			    	sentDate = clsStaticData.dfVDF.parse(sentDateStr);
			    }
			} catch (Exception e) {
			}
			
			String accepted =transfer.getStringAttribute("ACCEPTED", ""); 
			if(status.equalsIgnoreCase("inbox") && "1".equalsIgnoreCase(accepted))  {
				status="received";
			}
			boolean overdue = dueDate != null && dueDate.getTime() < Calendar.getInstance().getTimeInMillis();
			long dueTime = dueDate != null ? dueDate.getTime() : 0;
			long compareTime = 0;

			if (closedDate != null) {
			    compareTime = closedDate.getTime();
			} else if (sentDate != null) {
			    compareTime = sentDate.getTime();
			}

			boolean completedWithDelay =
			        dueDate != null &&
			        compareTime > 0 &&
			        compareTime > dueTime;     
			switch (status) {
			case "closed":
			case "archived":
			    iconCls = completedWithDelay
			            ? "icon-completedWithDelay"
			            : "icon-completed";
			    break;
//			case "created":
//				iconCls = "icon-startNode";
//				break;
			case "hold":
				iconCls = "icon-hold";
				break;
			case "inbox":
				iconCls = overdue ? "icon-overdue" : "icon-notreceived";
				break;
			case "received":
				iconCls = overdue ? "icon-overdue" : "icon-received";
				break;
			}
		}
		return iconCls;
	}

	public String getNodeColor() {
		String color = "";
		if (transfer.getParentID().length() == 0 || transfer.getParentID().equals("-1")) {
			color = "colorRoot";
		} else {
//			String type = getType();
//			if (type.equalsIgnoreCase("to")) {
				if (transfer.getToDepartement().length() > 0) {
					color = "colorToStructure";
				} else {
					color = "colorToUser";
				}
//			} else {
//				if (transfer.getToDepartement().length() > 0) {
//					color = "colorOrange";
//				} else {
//					color = "colorGrey";
//				}
//			}
		}
		return color;
	}
	
	
	public List<FolderLinkView> getLinkedFolderReverse(String originalFoldId) throws Exception {
		CTSObjectsFactory<FolderLinkView> fct = new CTSObjectsFactory<>(FolderLinkView.class, FolderLinkView.Table.TableName);
		String sql = "select * from cts_foldlink_v where link_folder_id = "+originalFoldId;
		List<FolderLinkView> link = fct.list(sql);
		return link;
	}
	
	
	
	
	public JSONObject toJson() throws Exception {
		JSONObject ret = new JSONObject();
		
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		//JSONObject data=transfer.getJson();
		String icon = getIcon();
		String color = getNodeColor();
		//data.put("color", color);
		//data.put("icon", getIcon());
		//ret.put("data",data );
		ret.put("id", transfer.getID());
//		String transferPurposeId   = transfer.getStringAttribute(Transfer.Table.TRANSFER_PURPOSE,"");
//		String transferPurposeLang = TransferPurpose.Table.PURPOSE_NAME +"_"+ CurrentESSession.getPreferedUserLanguage();
//		String transferPurpose = (transferPurposeId.equalsIgnoreCase("") || transferPurposeId == null)?"":new TransferPurpose(transferPurposeId).getStringAttribute(transferPurposeLang, "");
		String transferToUser = transfer.getToUser();
		String transferToDep  = transfer.getToDepartement();
		String transferTratus = transfer.getStatus();
		
		String transferDate   =  transfer.getTransferTime() +"-"+transfer.getTransferDate()+ "("+ transfer.getStringAttribute("TRANSFER_HIJRI_DATE","")+")" ;
		String transferDueDate = CTSUtilities.convertDateFormat(transfer.getStringAttribute(Transfer.Table.DUEDATE, ""));
		String transferCompletedDate = "";
		String transferActionDate = "";
		String transferIsCC = transfer.getType().equalsIgnoreCase("CC")?"true":"false";
		String name = "";
		String dept = "";
		String branch = "";
		String transferAccpeted = transfer.getStringAttribute("ACCEPTED", ""); 
		String transferRejected = transfer.getStringAttribute("REJECTED", "");
		String acceptedBy       = transfer.getStringAttribute("ACCEPTED_BY", "");
		String acceptedByName = null;
		if(acceptedBy != "")
		{
			if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				acceptedByName = SqlTool.selectOneString("dPortal", "SELECT CONCAT(FIRSTNAME_AR, ' ', LASTNAME_AR) FROM CSUSER WHERE usercode = '"+acceptedBy+"'");
			}
			else {
				acceptedByName = SqlTool.selectOneString("dPortal", "SELECT FIRSTNAME_AR ||' ' || LASTNAME_AR FROM CSUSER WHERE usercode = '"+acceptedBy+"'");
			}
		}
		String originaldocuments= SqlTool.selectOneString("CTS", "select ACCEPT_ORIGINAL from CTS_TRANSFER where DKEY =" + transfer.getID() + " ");
		String linkedByFolder = SqlTool.selectOneString("CTS", "select folder_id from CTS_FOLDER_LINK where LINKED_FOLDER_ID =" + transfer.getFolderID() + " ");
		String linkedFolders = SqlTool.selectOneString("CTS", "select folder_id from CTS_FOLDER_LINK where FOLDER_ID =" + transfer.getFolderID() + " ");
		
		boolean isLinkedBy = (linkedByFolder != null && !linkedByFolder.isEmpty());
	//	boolean isLinkingTo = (linkedFolders != null && !linkedFolders.isEmpty());
		
		boolean isLinked = linkedByFolder != null && !linkedByFolder.isEmpty();
		
	/*	String linkingDirection = "";
		if (isLinkedBy) {
			linkingDirection = "linkedBy";
		} else if (isLinkingTo) {
			linkingDirection = "linkingTo";
		}*/
	
		if (transfer.getToDepartement().length() > 0) {
			try{
				RoleAPI rapi= new RoleAPI(transfer.getToDepartement());
				if(CurrentESSession.getAttributeString("language1", "en").equalsIgnoreCase("ar"))
				{
					String roleKey=String.valueOf(rapi.getRole().getRoleID());
					transferToDep=SqlTool.selectOneString("dPortal", "SELECT DESCRIPTION_AR FROM CSROLE WHERE DKEY='" + roleKey + "'");
				}
				else{
					transferToDep = rapi.getRole().getRoleDescr();
				}
					dept = rapi.getRole().getRoleDescr();
					StringBuilder sql = new StringBuilder(50);
					sql.append("SELECT BRANCH.BRANCH_NAME BRANCH_NAME ");
					sql.append("FROM "+portalSchema+".CSROLE CSROLE ");
					sql.append("JOIN "+ctsSchema+".CTS_LOOKUP_BRANCH BRANCH ON (CSROLE.BRANCH_ID = BRANCH.BRANCH_ID) ");
					sql.append("WHERE CSROLE.DKEY = " + rapi.getRole().getRoleID());
					branch = SqlTool.selectOneString("dPortal", sql.toString());
			}
			catch(Exception e){
				dept = transfer.getToDepartement();
			}
			
		}
		
		String isExternal = transfer.getStringAttribute("ISEXTERNAL", "");
		if("1".equals(isExternal))
		{
			transferToDep= SqlTool.selectOneString("CTS", "select org_name_Ar from CTS_EXT_ORGANIZATION where dkey = '"+transfer.getToDepartement()+"'");
		}
		
		String user = "";
		if (transfer.getToUser().length() > 0) {
			try{
				UserAPI uapi = new UserAPI(transfer.getToUser());
				if(CurrentESSession.getAttributeString("language1", "en").equalsIgnoreCase("ar"))
					{JSONObject userJson=CurrentCTSPreferences.getUserBasicInfo(transfer.getToUser());
					user =userJson.getString("firstNameAr")+ " " +  userJson.getString("lastNameAr");
					}
				else
					user = uapi.getUser().getUserFirstName() ;
			}
			catch(Exception e){
				user = transfer.getToUser();
			}

		}
		
//		if (transfer.getToUser().isEmpty() && transfer.getToDepartement().isEmpty()) {
//			if (CurrentESSession.getAttributeString("language1", "en").equalsIgnoreCase("ar")) {
//				transferToDep = SqlTool.selectOneString("CTS",
//						"select ex.ORG_NAME_AR from csfolder cs , cts_ext_organization ex where  cs.TARGET = ex.DKEY and cs.dkey = '"
//								+ transfer.getFolderID() + "'");
//			} else {
//				transferToDep = SqlTool.selectOneString("CTS",
//						"select ex.ORG_NAME from csfolder cs , cts_ext_organization ex where  cs.TARGET = ex.DKEY and cs.dkey = '"
//								+ transfer.getFolderID() + "'");
//			}
//		}
		name = dept;
		if(name.length()>0)
		{
			if(user.length()>0)
			{
				name=name+"/"+user;
			}
		}
		else
		{
			name = user;
		}
		
		name = transfer.getID()
				+ "~" + branch 
				+ "~" + transferToDep
				+ "~" + user
				+ "~" + transferDate
				+ "~" + transferDueDate
				+ "~" + transferCompletedDate
				+ "~" + transferActionDate
				+ "~" + transferIsCC 
				+ "~" + icon 
				+ "~" + color
				+ "~" + transferAccpeted
				+ "~" + transferRejected
				+ "~" + isLinked
				+ "~" + transfer.getFolderID()
				+ "~" + acceptedByName 
				+ "~" + branch
				+ "~" + isLinked
				+ "~" + transferTratus
				+ "~" + originaldocuments
				+ "~" + Utility.getCorrespondencePlace(transfer);
		ret.put("name", name);
	
	
		JSONArray arr = new JSONArray();
		for (TransferNode node : nodes) {
			arr.put(node.toJson());
		}
		ret.put("count",String.valueOf(nodes.size()));
		ret.put("children", arr);
		return ret;
	}
	 

}
