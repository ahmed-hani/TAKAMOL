package ects.cls.bo.workflow_management.v3.workflow;

import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import ects.cls.bo.workflow_management.v3.workflow.action.WorkflowAction;
import ects.cls.bo.workflow_management.v3.workflow.dto.Node;
import ects.cls.bo.workflow_management.v3.workflow.dto.Workflow;
import ects.cls.dao.TransferDAO;
import ects.cls.vo.transfer.TransferInsertVO;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class WorkflowService {

	// * get workflow data, current node id
	// * send startWorkflow initWorkflow
	// * approve
	// * return
	// * reject
	// * end
	// * create transfer for requester
	// * create transfer, sendTo by action id, setCurrentNodes and
	// * setCurrentDepartment look at setCurrentNodes
	// * getFirstTransferFromData for requester
	// * updateTransferCommentAndWorkflowStatus
	// * achieve finishWorkflow
	// * permissions
	// * translate
	// * send email

	public void workflowInitial(String workflowId, String transferId, String folderId) throws Exception {
		String workflowJsonData = getWorkflowDataByWorkflowId(workflowId);
		int currentNodeInt = 1;
		JSONObject jsonObject = new JSONObject(workflowJsonData);
		Workflow workflow = new Workflow(workflowId, jsonObject, folderId, transferId);
		Node currentNode = workflow.getCurrentNode(currentNodeInt);
		Node nextNode = workflow.getNextNode(currentNodeInt);
		
		// to set workflowId and current department
		initWorkflow(workflowId, folderId, nextNode.getValue());

		System.out.println("Current Node: " + currentNode.getLabel());
		System.out.println("Next Node: " + (nextNode != null ? nextNode.getLabel() : "None"));

		if (nextNode != null) {
			createNextTransfers(folderId, transferId, WorkflowAction.SEND_WORKFLOW, nextNode.getValue(), null);
			updateFolderWithCurrentNode(folderId, nextNode.getId(), nextNode.getValue());
		}
		CTSMail.sendMailForTransferWorkflow(transferId,"1");
	}

	public void workflowAccept(String folderId, String transferId, String transferComment) throws Exception {
		Map<String, String> workflowData = getWorkflowDataByFolderId(folderId);
		String workflowId = workflowData.get("WORKFLOW_ID");
		String workflowJsonData = workflowData.get("WORKFLOW_DATA");
		String currentNodeId = workflowData.get("CURRENT_NODE");
		System.out.println("currentNodeId = " + currentNodeId);
		int currentNodeInt = convertStringToInt(currentNodeId);
		JSONObject jsonObject = new JSONObject(workflowJsonData);
		Workflow workflow = new Workflow(workflowId, jsonObject, folderId, transferId);
		Node nextNode = workflow.getNextNode(currentNodeInt);

		Node currentNode = workflow.getCurrentNode(currentNodeInt);
		System.out.println("Current Node: " + currentNode.getLabel());
		System.out.println("Next Node: " + (nextNode != null ? nextNode.getLabel() : "None"));

		if (nextNode != null) {
			boolean isEndNextNode = workflow.isEndNode(nextNode.getId());
			System.out.println("Is End Next Node: " + isEndNextNode);
			if (isEndNextNode) {
				createRequesterTransfer(folderId, transferId, WorkflowAction.APPROVE_WORKFLOW, transferComment);
				updateFolderWithCurrentNode(folderId, 0, "0");
				finishWorkflow(folderId, WorkflowAction.APPROVE_WORKFLOW);
			//	CTSMail.sendMail(transferId, false);
				CTSMail.sendMailForTransferWorkflow(transferId,"1");
				return;
			}
			createNextTransfers(folderId, transferId, WorkflowAction.APPROVE_WORKFLOW, nextNode.getValue(),
					transferComment);
			updateFolderWithCurrentNode(folderId, nextNode.getId(), nextNode.getValue());
			//CTSMail.sendMail(transferId, false);
			CTSMail.sendMailForTransferWorkflow(transferId,"1");
		}
	}

	public String workflowReturn(String folderId, String transferId, String transferComment) throws Exception {
		Map<String, String> workflowData = getWorkflowDataByFolderId(folderId);
		String workflowId = workflowData.get("WORKFLOW_ID");
		String workflowJsonData = workflowData.get("WORKFLOW_DATA");
		String currentNodeId = workflowData.get("CURRENT_NODE");
		int currentNodeInt = convertStringToInt(currentNodeId);
		JSONObject jsonObject = new JSONObject(workflowJsonData);
		Workflow workflow = new Workflow(workflowId, jsonObject, folderId, transferId);
		Node previousNode = workflow.getPreviousNode(currentNodeInt);

		Node currentNode = workflow.getCurrentNode(currentNodeInt);
		System.out.println("Current Node: " + currentNode.getLabel());
		System.out.println("Previous Node: " + (previousNode != null ? previousNode.getLabel() : "None"));

		if (previousNode != null) {
			boolean isStartPreviousNode = workflow.isStartNode(previousNode.getId());
			System.out.println("Is Start Previous Node: " + isStartPreviousNode);
			if (isStartPreviousNode) {
				return "First_node";
			}
			createNextTransfers(folderId, transferId, WorkflowAction.RETURN_WORKFLOW, previousNode.getValue(),
					transferComment);
			updateFolderWithCurrentNode(folderId, previousNode.getId(), previousNode.getValue());
		//	CTSMail.sendMail(transferId, false);
			CTSMail.sendMailForTransferWorkflow(transferId,"2");
			return "Done";
		} else {
			return "First_node";
		}
	}

	public void workflowReject(String folderId, String transferId, String transferComment) throws Exception {
		createRequesterTransfer(folderId, transferId, WorkflowAction.REJECT_WORKFLOW, transferComment);
		updateFolderWithCurrentNode(folderId, 0, "0");
		finishWorkflow(folderId, WorkflowAction.REJECT_WORKFLOW);
	//	CTSMail.sendMail(transferId, false);
		CTSMail.sendMailForTransferWorkflow(transferId,"3");
	}

	public void workflowEnd(String folderId, String transferId, String transferComment) throws Exception {
		System.err.println(
				"folderId: " + folderId + " transferId: " + transferId + " transferComment: " + transferComment);
		createRequesterTransfer(folderId, transferId, WorkflowAction.END_WORKFLOW, transferComment);
		updateFolderWithCurrentNode(folderId, 0, "0");
		finishWorkflow(folderId, WorkflowAction.END_WORKFLOW);
	//	CTSMail.sendMail(transferId, false);
		CTSMail.sendMailForTransferWorkflow(transferId,"4");
	}

	private void createNextTransfers(String folderId, String transferId, WorkflowAction action, String departmentNode,
			String transferComment) throws Exception {
		List<TransferInsertVO> transfers = new ArrayList<>();
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			TransferDAO dao = new TransferDAO(db);
			Transfer transfer = new Transfer(transferId);
			String ctsUser = CurrentCTSPreferences.getCtsUser();
			Integer ctsUserId = Integer.valueOf(CurrentCTSPreferences.getCtsUserId());
			String currentCtsDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
			Integer currentCtsDepartmentID = Integer
					.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", ""));

			// action: 1 - send workflow
			// action: 2 - approve workflow
			// action: 3 - return workflow
			TransferInsertVO theVO = new TransferInsertVO();
			setCommonTransferAttributes(theVO, folderId, transferId, transfer);

			theVO.setTRANSFER_TO_DEPT(departmentNode);
			theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(departmentNode));

			theVO.setTRANSFER_FROM(ctsUser);
			theVO.setTRANSFER_FROM_ID(ctsUserId);
			theVO.setTRANSFER_FROM_DEPT(currentCtsDepartment);
			theVO.setTRANSFER_FROM_DEPT_ID(currentCtsDepartmentID);

			theVO.setTRANSFER_BY(ctsUser);
			theVO.setTRANSFER_SUBJECT(StringUtils.defaultString(transferComment));
			theVO.setWORKFLOW_ACCEPTED(action.getActionCode());
			theVO.setWORKFLOW_ACTION_BY(ctsUserId);
			transfers.add(theVO);

			dao.createTransfers(transfers, "false", null);
		} catch (Exception e) {
			if (db != null) {
				db.getConnection().rollback();
			}
			e.printStackTrace();
		} finally {
			if (db != null) {
				db.commit();
				db.setAutoCommit(true);
				DBUtil.close(db);
			}
		}
	}

	private void createRequesterTransfer(String folderId, String transferId, WorkflowAction action,
			String transferComment) throws Exception {
		List<TransferInsertVO> transfers = new ArrayList<>();
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			TransferDAO dao = new TransferDAO(db);
			Transfer transfer = new Transfer(transferId);
			String ctsUser = CurrentCTSPreferences.getCtsUser();
			Integer ctsUserId = Integer.valueOf(CurrentCTSPreferences.getCtsUserId());
			String currentCtsDepartment = CurrentESSession.getAttributeString("ctsDepartment", "");
			Integer currentCtsDepartmentID = Integer
					.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", ""));

			// action: 4 - reject workflow
			// action: 5 - end workflow
			TransferInsertVO theVO = new TransferInsertVO();
			setCommonTransferAttributes(theVO, folderId, transferId, transfer);

			HashMap<String, String> transferFromData = getFirstTransferFromData(folderId);
			theVO.setTRANSFER_TO(transferFromData.get("TRANSFER_FROM"));
			theVO.setTRANSFER_TO_ID(transferFromData.get("TRANSFER_FROM_ID"));
			theVO.setTRANSFER_TO_DEPT(transferFromData.get("TRANSFER_FROM_DEPT_ID"));
			theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(transferFromData.get("TRANSFER_FROM_DEPT_ID")));

			theVO.setTRANSFER_FROM(ctsUser);
			theVO.setTRANSFER_FROM_ID(ctsUserId);
			theVO.setTRANSFER_FROM_DEPT(currentCtsDepartment);
			theVO.setTRANSFER_FROM_DEPT_ID(currentCtsDepartmentID);

			theVO.setTRANSFER_BY(ctsUser);
		//	theVO.setTRANSFER_SUBJECT(StringUtils.defaultString(transferComment));
			theVO.setREJECTION_REASON(transferComment);
			theVO.setREJECTED(1);
			theVO.setWORKFLOW_ACCEPTED(action.getActionCode());
			theVO.setWORKFLOW_ACTION_BY(ctsUserId);
			transfers.add(theVO);

			// -- requester معاملات
			// TRANSFER_TO = requester id TRANSFER_FROM
			// TRANSFER_TO_ID = requester id TRANSFER_FROM
			// TRANSFER_TO_DEPT_ID = requester TRANSFER_FROM_DEPT_ID
			//
			// -- rejector مرسلة
			// TRANSFER_FROM_ID = user reject, current user
			// TRANSFER_FROM_DEPT_ID = dept user reject, current dept for current user

			dao.createTransfers(transfers, "false", null);
		} catch (Exception e) {
			if (db != null) {
				db.getConnection().rollback();
			}
			e.printStackTrace();
		} finally {
			if (db != null) {
				db.commit();
				db.setAutoCommit(true);
				DBUtil.close(db);
			}
		}
	}

	private void setCommonTransferAttributes(TransferInsertVO theVO, String folderId, String transferId,
			Transfer transfer) throws Exception {
		theVO.setFOLDER_ID(Integer.valueOf(folderId));
		theVO.setPARENT_TRANSFER(transferId);

		theVO.setIS_ELECTRONIC("0");
		theVO.setACCEPT_ORIGINAL(0);
		theVO.setTRANSFER_TO_BRANCH_ID(1);
		theVO.setTRANSFER_FOLLOWUP(transfer.getStringAttribute("TRANSFER_FOLLOWUP", ""));

		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		Date sysdate = new Date(cal.getTimeInMillis());
		String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		theVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
		theVO.setTRANSFER_HIJRI_DATE(hijri_date);
		theVO.setHIJRI_YEAR(Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-") + 1)));
		theVO.setIS_NEW("1");
		theVO.setACCEPTED(1);
		theVO.setISEXTERNAL(0);
		theVO.setTRANSFER_STATUS("Inbox");
		theVO.setTRANSFER_TYPE("TO");
		theVO.setTRANSFER_PURPOSE(transfer.getStringAttribute("TRANSFER_PURPOSE", ""));
		theVO.setTRANSFER_PRIORITY(transfer.getStringAttribute("TRANSFER_PRIORITY", ""));
	}

	public void initWorkflow(String workflowId, String folderId, String departmentNode) throws Exception {
		String sql = "UPDATE CSFOLDER SET WORKFLOW_ID = '" + workflowId + "', WORKFLOW_CURRENT_OPERATORS = '1'"
				+ ", WORKFLOW_CURRENT_DEPARTMENTS = '" + departmentNode + "', WORKFLOW_ACCEPT = '1' WHERE DKEY = "
				+ folderId;
		SqlTool.execute("CTS", sql);
	}

	private void finishWorkflow(String folderId, WorkflowAction action) {
		String sql = "UPDATE CSFOLDER SET ARCHIVED_WORKFLOW_ID = WORKFLOW_ID, WORKFLOW_ID = NULL, WORKFLOW_ACCEPT = '"
				+ action.getActionCode() + "' WHERE DKEY = " + folderId;
		SqlTool.execute("CTS", sql);
	}

	private void updateFolderWithCurrentNode(String folderId, int i, String currentDepartment) {
		SqlTool.execute("CTS", "UPDATE CSFOLDER SET WORKFLOW_CURRENT_OPERATORS = '" + i
				+ "', WORKFLOW_CURRENT_DEPARTMENTS = '" + currentDepartment + "' WHERE DKEY = " + folderId);
	}

	private Map<String, String> getWorkflowDataByFolderId(String folderId) {
		Map<String, String> data = new HashMap<>();
		String sql = "SELECT WF.DKEY AS WORKFLOW_ID, WF.DATA WORKFLOW_DATA, "
				+ "F.WORKFLOW_CURRENT_OPERATORS AS CURRENT_NODE, F.WORKFLOW_CURRENT_DEPARTMENTS AS CURRENT_DEPARTMENT "
				+ "FROM CSFOLDER F INNER JOIN CTS_WORKFLOW WF ON F.WORKFLOW_ID = WF.DKEY WHERE F.DKEY = " + folderId;
		SqlTool.selectOneRecordToMap("CTS", sql, data);
		return data;
	}

	private String getWorkflowDataByWorkflowId(String workflowId) {
		String sql = "SELECT DATA FROM CTS_WORKFLOW WHERE DKEY = " + workflowId;
		String workflowData = SqlTool.selectOneString("CTS", sql);
		return workflowData;
	}

	private HashMap<String, String> getFirstTransferFromData(String folderId) {
		HashMap<String, String> transferFromData = new HashMap<>();
		String sql = "SELECT TRANSFER_FROM, TRANSFER_FROM_ID, TRANSFER_FROM_DEPT_ID FROM CTS_TRANSFER WHERE FOLDER_ID = "
				+ folderId + " AND PARENT_TRANSFER IS NULL";
		SqlTool.selectOneRecordToMap("CTS", sql, transferFromData);
		return transferFromData;
	}

	public JSONObject getCorrespondenceWorkflowById(String folderId) throws Exception {
		JSONObject result = null;
		try {
			Map<String, String> data = getWorkflowDataByFolderId(folderId);
			result = new JSONObject();
			result.put("workflow", new JSONObject(data.get("WORKFLOW_DATA")));
			result.put("currentOperators", Arrays.asList(data.get("CURRENT_NODE").split(",")));
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	private int convertStringToInt(String numberString) {
		int number = 0;
		try {
			number = Integer.parseInt(numberString);
			System.out.println("Converted integer: " + number);
		} catch (NumberFormatException e) {
			System.out.println("Invalid string for conversion to int: " + numberString);
		}
		return number;
	}
	
	public String workflowPreviousNodeId(String folderId, String transferId) throws Exception {
		Map<String, String> workflowData = getWorkflowDataByFolderId(folderId);
		String prevoiusnodeExist="true";
		String workflowId = workflowData.get("WORKFLOW_ID");
		String workflowJsonData = workflowData.get("WORKFLOW_DATA");
		String currentNodeId = workflowData.get("CURRENT_NODE");
		int currentNodeInt = convertStringToInt(currentNodeId);
		JSONObject jsonObject = new JSONObject(workflowJsonData);
		Workflow workflow = new Workflow(workflowId, jsonObject, folderId, transferId);
		Node previousNode = workflow.getPreviousNode(currentNodeInt);

		
		if (previousNode != null) {
			boolean isStartPreviousNode = workflow.isStartNode(previousNode.getId());
			if (isStartPreviousNode) {
				prevoiusnodeExist="false";
			}
			
		} else{
			prevoiusnodeExist="false";
		}
		
		return prevoiusnodeExist;
	}

}