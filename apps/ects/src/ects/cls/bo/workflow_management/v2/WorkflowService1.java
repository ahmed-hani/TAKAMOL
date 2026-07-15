package ects.cls.bo.workflow_management.v2;

import java.sql.Date;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ects.cls.bo.transfer.impl.TransferBOImpl;
import ects.cls.dao.TransferDAO;
import ects.cls.vo.transfer.TransferInsertVO;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class WorkflowService1 {
	public void initiateWorkflow(String workflowId, String transferId, String folderId) throws Exception {
		SqlTool.execute("CTS", "UPDATE CSFOLDER SET WORKFLOW_ID = '" + workflowId + "', WORKFLOW_CURRENT_OPERATORS = '"
				+ 1 + "'" + ", WORKFLOW_CURRENT_DEPARTMENTS = '"
				+ CurrentESSession.getAttributeString("ctsDepartmentID", "") + "'" + " WHERE DKEY = " + folderId);
		workflowAccept(transferId, true);
	}

	public Workflow getWorkflow(String workflowId) throws Exception {
		Map<String, String> data = new HashMap<>();

		SqlTool.selectOneRecordToMap("CTS", "SELECT DKEY, DATA FROM CTS_WORKFLOW WHERE DKEY = " + workflowId, data);
		JSONObject jsonWorkflow = new JSONObject(data.get("DATA"));
		String id = data.get("DKEY");
		return new Workflow(id, jsonWorkflow);

	}

	public WorkflowMetadata getWorkflowOfDocument(String folderId) throws Exception {
		Map<String, String> data = getWorkflowData(folderId);

		JSONObject jsonWorkflow = new JSONObject(data.get("WORKFLOW_DATA"));
		Workflow workflow = new Workflow(data.get("WORKFLOW_ID"), jsonWorkflow);
		int[] ids = stringToInt(data.get("WORKFLOW_CURRENT_OPERATORS"));

		Map<Integer, Node> currentNodes = workflow.getNodes(ids);
		return new WorkflowMetadata(workflow, currentNodes);
	}

	// button accept
	private Map<Integer, Node> forward(WorkflowTransfer transfer, Node node, ConnectionType connectionType)
			throws Exception {
		Set<Connection> connections = node.getSourceConnections();
		Map<Integer, Node> targets = new HashMap<>();
		for (Connection connection : connections) {
			Node target = connection.getTarget();
			// if end node => Archive (end of workflow).
			if (target.isEndNode()) {
				archieve(transfer.getFolderId());
			}
			// filter send connections - JSON tag "sourceType"
			if (!connection.getConnectionType().equals(connectionType)) {
				continue;
			}
			// evaluate condition boolean -- if exist
			if (target.isConditional()) {
				boolean evaluate = handleCondition(target.getValue(), transfer);
				if (evaluate)
					return forward(transfer, target, ConnectionType.SEND);  // accept
				else
					return forward(transfer, target, ConnectionType.DENY);// deny -- reject

			}
			targets.put(target.getId(), target);
		}

		return targets;
	}

	// button reject
	private Map<Integer, Node> backward(WorkflowTransfer transfer) throws Exception {
		Map<Integer, Node> nodes = new HashMap<Integer, Node>();

		String deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		String firstTransferFromId = SqlTool.selectOneString("CTS",
				"SELECT DKEY FROM CTS_TRANSFER" + " WHERE FOLDER_ID = '" + transfer.getFolderId()
						+ "' AND TRANSFER_TO_DEPT_ID = '" + deptId + "'" + " ORDER BY DKEY DESC");
		if (StringUtils.isEmpty(firstTransferFromId))
			return nodes;
		WorkflowMetadata metadata = transfer.getWorkflow();
		WorkflowTransfer firstTransferFrom = callTransfer(firstTransferFromId);
		String toDept = firstTransferFrom.getTransferData().get("TRANSFER_FROM_DEPT_ID").toString();
		Workflow workflow = metadata.getWorkflow();
		Node toNode = workflow.getNodeByValue(toDept);
		if (toNode == null) {
			toNode = workflow.getNode(1);
			toNode.setValue(toDept);
		}
		nodes.put(toNode.getId(), toNode);
		return nodes;
	}

	public void sendTo(WorkflowTransfer transfer, int accept, Collection<Node> nodes) throws Exception {
		String folderId = transfer.getFolderId();
		String transferId = transfer.getTransferId();
		createTransfersAfterAction(folderId, transferId, accept, nodes);
	}

	public void workflowAccept(String transferId, String transComment) throws Exception {
		workflowAccept(transferId, false);
		updateTransferComment(transferId, transComment);
	}

	private Map<String, Object> generateSymbolTable(WorkflowTransfer wt) {
		Map<String, String> folderData = new HashMap<>();
		SqlTool.selectOneRecordToMap("CTS", "SELECT * FROM CSFOLDER WHERE DKEY = " + wt.getFolderId(), folderData);
		Map<String, Object> allData = new HashMap<>();
		allData.putAll(wt.getTransferData());
		allData.putAll(folderData);
		return allData;
	}

	private void workflowAccept(String transferId, boolean initial) throws Exception {
		WorkflowTransfer transfer = callTransfer(transferId);
		WorkflowMetadata metadata = getWorkflowOfDocument(transfer.getFolderId());
		Workflow workflow = metadata.getWorkflow();
		Map<Integer, Node> currentNodes = metadata.getNodes();
		String deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		Node currentNode = null;
		if (initial) {
			currentNode = workflow.getNode(1);
		} else {
			for (Node tmp : currentNodes.values()) {
				if (!deptId.equals(tmp.getValue())) {
					continue;
				}
				currentNode = tmp;
				break;
			}
		}
		if (currentNode == null) {
			return;
		}
		// Get Nodes to fowrard to
		Map<Integer, Node> forwarded = forward(transfer, currentNode, ConnectionType.SEND);
		// Make Transfers to Nodes;
		sendTo(transfer, 1, forwarded.values());
		// Remove Current node -- because it has been transfered
		currentNodes.remove(currentNode.getId());
		// Add the forwaded nodes; has new transfer
		currentNodes.putAll(forwarded);
		//set
		setCurrentNodes(transfer.getFolderId(), currentNodes);
	}

	public void workflowReject(String transferId, String transComment) throws Exception {
		String deptId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		WorkflowTransfer wt = callTransfer(transferId);
		String folderId = wt.getFolderId();
		WorkflowMetadata metadata = wt.getWorkflow();
		Map<Integer, Node> currentNodes = metadata.getNodes();
		Node currentNode = currentNodes.values().stream().filter(node -> node.getValue().equals(deptId)).findAny()
				.orElse(null);
		
		// get previous department from transfer (TRANFER_FROM_DEPT_ID)
		Map<Integer, Node> sources = backward(wt);
		sendTo(wt, 0, sources.values());
		// Remove Current Node
		currentNodes.remove(currentNode.getId());
		
		// Add nodes (orgignal senders)
		currentNodes.putAll(sources);
		setCurrentNodes(folderId, currentNodes);
		updateTransferComment(transferId, transComment);
	}

	private void updateTransferComment(String transferId, String transComment) {
		transComment = StringUtils.trimToNull(transComment) != null ? "'" + StringUtils.trim(transComment) + "'" : null;
		String sql = "update CTS_TRANSFER set TRANSFER_SUBJECT = " + transComment + " WHERE DKEY = " + transferId;
		SqlTool.execute("CTS", sql);
	}
	
	private void archieve(String folderId) {
		SqlTool.execute("CTS",
				"update CSFOLDER set ARCHIVED_WORKFLOW_ID = WORKFLOW_ID, WORKFLOW_ID = null WHERE DKEY = " + folderId);
	}

	private void setCurrentNodes(String folderId, Map<Integer, Node> nodeIds) {
		List<String> deps = nodeIds.values().stream().map((node) -> node.getValue()).collect(Collectors.toList());
		SqlTool.execute("CTS",
				"UPDATE CSFOLDER SET " + "WORKFLOW_CURRENT_OPERATORS = '" + StringUtils.join(nodeIds.keySet(), ",")
						+ "', WORKFLOW_CURRENT_DEPARTMENTS = '" + StringUtils.join(deps, ",")

						+ "' WHERE DKEY = " + folderId);
	}

	private boolean handleCondition(String condition, WorkflowTransfer workflowTransfer) throws Exception {
		Map<String, Object> symbolTable = generateSymbolTable(workflowTransfer);
		return Expression.eval(condition, symbolTable).asBoolean();
	}

	private static void createTransfersAfterAction(String folderId, String transferId, int accept,
			Collection<Node> toDepartmentNodes) throws Exception {
		List<TransferInsertVO> transfers = new ArrayList<TransferInsertVO>();
		DBUtil db = null;
		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			TransferDAO dao = new TransferDAO(db);

			Transfer transfer = new Transfer(transferId);
			if (!toDepartmentNodes.isEmpty()) {
				for (Node toDepartmentNode : toDepartmentNodes) {
					String toDepartmentId = toDepartmentNode.getValue();

					TransferInsertVO theVO = new TransferInsertVO();

					RoleAPI userDept = new RoleAPI(
							Long.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
					RoleAPI toDept = new RoleAPI(Long.valueOf(toDepartmentId));

					theVO.setFOLDER_ID(Integer.valueOf(folderId));
					theVO.setPARENT_TRANSFER(transferId);

					theVO.setIS_ELECTRONIC("0");
					theVO.setACCEPT_ORIGINAL(0);
					theVO.setTRANSFER_FOLLOWUP(transfer.getStringAttribute("TRANSFER_FOLLOWUP", ""));

					DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
					Calendar cal = Calendar.getInstance();
					Date sysdate = new Date(cal.getTimeInMillis());
					String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
					theVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
					theVO.setTRANSFER_HIJRI_DATE(hijri_date);
					theVO.setHIJRI_YEAR(Integer
							.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-") + 1, hijri_date.length())));
					theVO.setIS_NEW("1");
					theVO.setACCEPTED(1);
					theVO.setTRANSFER_STATUS("Inbox");
					theVO.setTRANSFER_TYPE("TO");
					theVO.setTRANSFER_SUBJECT(transfer.getStringAttribute("TRANSFER_SUBJECT", ""));
					theVO.setTRANSFER_PURPOSE(transfer.getStringAttribute("TRANSFER_PURPOSE", ""));
					theVO.setTRANSFER_PRIORITY(transfer.getStringAttribute("TRANSFER_PRIORITY", ""));
					theVO.setISCONTACT(0);

					theVO.setTRANSFER_FROM(transfer.getStringAttribute("TRANSFER_FROM", ""));
					theVO.setTRANSFER_FROM_ID(transfer.getIntAttribute("TRANSFER_FROM_ID", 0));

					theVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
					theVO.setTRANSFER_FROM_DEPT_ID(
							Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
					theVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(userDept.getRole().getsRoleBranchID() + ""));

					theVO.setTRANSFER_TO_DEPT(toDept.getRole().getRoleName());
					theVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf(toDepartmentId));
					theVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(toDept.getRole().getsRoleBranchID() + ""));
					theVO.setTRANSFER_BY(transfer.getStringAttribute("TRANSFER_BY", ""));
					theVO.setISEXTERNAL(0);

					if (accept == 1) {
						theVO.setWORKFLOW_ACCEPTED(1);
					} else {
						theVO.setWORKFLOW_REJECTED(1);

					}
					theVO.setWORKFLOW_ACTION_BY(Integer.valueOf(CurrentCTSPreferences.getCtsUserId()));
					transfers.add(theVO);
				}
			} else {
				TransferInsertVO theVO = new TransferInsertVO();

				RoleAPI userDept = new RoleAPI(
						Long.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));

				theVO.setFOLDER_ID(Integer.valueOf(folderId));
				theVO.setPARENT_TRANSFER(transferId);

				theVO.setIS_ELECTRONIC("0");
				theVO.setACCEPT_ORIGINAL(0);
				theVO.setHIJRI_YEAR(transfer.getIntAttribute("HIJRI_YEAR", 0));
				theVO.setTRANSFER_FOLLOWUP(transfer.getStringAttribute("TRANSFER_FOLLOWUP", ""));

				DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
				Calendar cal = Calendar.getInstance();
				Date sysdate = new Date(cal.getTimeInMillis());
				String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
				theVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
				theVO.setTRANSFER_HIJRI_DATE(hijri_date);
				theVO.setIS_NEW("1");
				theVO.setACCEPTED(1);
				theVO.setTRANSFER_STATUS("Inbox");
				theVO.setTRANSFER_TYPE("TO");
				theVO.setTRANSFER_SUBJECT(transfer.getStringAttribute("TRANSFER_SUBJECT", ""));
				theVO.setTRANSFER_PURPOSE(transfer.getStringAttribute("TRANSFER_PURPOSE", ""));
				theVO.setTRANSFER_PRIORITY(transfer.getStringAttribute("TRANSFER_PRIORITY", ""));
				theVO.setISCONTACT(1);

				theVO.setTRANSFER_FROM(CurrentCTSPreferences.getCtsUser());
				theVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentCTSPreferences.getCtsUserId()));
				HashMap<String, String> transferFromData = new HashMap<>();
				SqlTool.selectOneRecordToMap("CTS",
						"select TRANSFER_FROM, TRANSFER_FROM_ID from cts_transfer where folder_id = " + folderId
								+ " and parent_transfer is null",
						transferFromData);
				theVO.setTRANSFER_TO(transferFromData.get("TRANSFER_FROM"));
				theVO.setTRANSFER_TO_ID(transferFromData.get("TRANSFER_FROM_ID"));

				theVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
				theVO.setTRANSFER_FROM_DEPT_ID(
						Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
				theVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(userDept.getRole().getsRoleBranchID() + ""));

				theVO.setTRANSFER_TO_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
				theVO.setTRANSFER_TO_DEPT_ID(
						Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
				theVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf(userDept.getRole().getsRoleBranchID() + ""));

				theVO.setTRANSFER_BY(CurrentCTSPreferences.getCtsUser());

				theVO.setISEXTERNAL(0);

				if (accept == 1) {
					theVO.setWORKFLOW_ACCEPTED(1);
				} else {
					theVO.setWORKFLOW_REJECTED(1);

				}
				theVO.setWORKFLOW_ACTION_BY(Integer.valueOf(CurrentCTSPreferences.getCtsUserId()));
				transfers.add(theVO);
			}

			dao.createTransfers(transfers, "false", null);
		} catch (Exception e) {
			db.getConnection().rollback();
			e.printStackTrace();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	private void initiateTransfer(String workflowId, String folderId, String transferId, int accept,
			Collection<Node> toDepartments) throws Exception {
		TransferBOImpl theBO = new TransferBOImpl();
		String isCCOnly = "false";
		String type = "Internal";
		JSONObject mainObj = new JSONObject();
		JSONArray arr = new JSONArray();

		mainObj.put("token", CurrentESSession.getUserCode());
		mainObj.put("document", folderId);
		mainObj.put("parentTransfer", transferId);
		mainObj.put("CConly", "false");
		mainObj.put("FromDep", CurrentESSession.getAttributeString("ctsDepartmentID", ""));
		mainObj.put("menuMode", "Inbox");
		for (Node toDept : toDepartments) {
			String toDeptId = toDept.getValue();
			JSONObject tranObj = new JSONObject();
			tranObj.put("CCed", isCCOnly); // CC connections
			tranObj.put("PublicComment", "");
			tranObj.put("Comments", "");
			tranObj.put("Purpose", 1);
			tranObj.put("Priority", 1);
			tranObj.put("RecipientIsContact", "false");
			tranObj.put("RecipientIsGroup", "");
			tranObj.put("RecipientGctId", CurrentCTSPreferences.getCtsUserId());
			tranObj.put("isExternal", 0);
			tranObj.put("menuMode", "Inbox");
			tranObj.put("isFollowUp", "false");
			tranObj.put("Accepted", accept);
			tranObj.put("genericId", toDeptId);
			arr.put(tranObj);
		}

		mainObj.put("transfers", arr);
		if ("acc".equals(CurrentESSession.getUserCode())) {
			theBO.CreateMultiTransfer(mainObj.toString(), true);
		} else {
			theBO.CreateMultiTransfer(mainObj.toString(), false);
		}

	}

	private int[] stringToInt(String operators) {
		String[] nodeIds = operators.split(",");
		int[] cast = new int[nodeIds.length];
		for (int i = 0; i < cast.length; i++) {
			cast[i] = Integer.parseInt(nodeIds[i]);
		}
		return cast;

	}

	private WorkflowTransfer callTransfer(String transferId) throws Exception {
		Transfer transfer = new Transfer(transferId);
		WorkflowMetadata metadata = getWorkflowOfDocument(transfer.getFolderID());
		return new WorkflowTransfer(metadata, transfer);
	}

	private Map<String, String> getWorkflowData(String folderId) throws Exception {
		Map<String, String> data = new HashMap<>();

		SqlTool.selectOneRecordToMap("CTS",
				"select W.DKEY AS WORKFLOW_ID, W.DATA WORKFLOW_DATA, F.WORKFLOW_CURRENT_OPERATORS, F.WORKFLOW_CURRENT_DEPARTMENTS, F.WORKFLOW_ID WORKFLOW_ID from csfolder F left join CTS_WORKFLOW W on F.WORKFLOW_ID = W.DKEY where F.dkey = "
						+ folderId,
				data);

		return data;
	}

	public JSONObject getCorrespondenceWorkflowById(String folderId) throws Exception {
		JSONObject result = null;
		String id = "";
		HashMap<String, String> map = new HashMap<>();
		try {
			Map<String, String> data = getWorkflowData(folderId);
			result = new JSONObject();
			result.put("workflow", new JSONObject(data.get("WORKFLOW_DATA")));

			result.put("currentOperators", Arrays.asList(data.get("WORKFLOW_CURRENT_OPERATORS").split(",")));

		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}
}