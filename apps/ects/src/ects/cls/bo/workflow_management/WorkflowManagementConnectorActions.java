package ects.cls.bo.workflow_management;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.workflow_management.v3.workflow.WorkflowService;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;

public class WorkflowManagementConnectorActions extends BaseDispatcher {

	@Override
	protected Element buildDefaultRootElement() {
		return null;
	}

	@Override
	protected String getFMRoot() {
		return null;
	}
	
	public void cmd_addworkflow() throws Exception {
        String name = getParamS("name", "");
        String name_ar = getParamS("name_ar", "");
        String workflowData = getParamS("data", "");

        String result = WorkflowBO.saveWorkflow(name, name_ar, workflowData);
        
		processString(result);
	}
	
	public void cmd_toggleworkflow() throws Exception {
        String workflowId = getParamS("workflowId", "");
        WorkflowBO.toggleWorkflowState(workflowId);
		processString("true");
	}

	public void cmd_editworkflow() throws Exception {
		String workflowId = getParamS("workflowId", "");
        String name = getParamS("name", "");
        String name_ar = getParamS("name_ar", "");
        String workflowData = getParamS("data", "");
        String result = WorkflowBO.editWorkflow(workflowId, name, name_ar, workflowData);
		processString(result);
	}
	
	public void cmd_workflowaccept() throws Exception {
		String folderId = getParamS("folderId", "");
		String transferId = getParamS("transferId", "");
		String transferComment = getParamS("transferComment", "");
		WorkflowService service = new WorkflowService();
		service.workflowAccept(folderId, transferId, transferComment);
		processString("true");
	}
	
	public void cmd_workflowreturn() throws Exception {
		String folderId = getParamS("folderId", "");
		String transferId = getParamS("transferId", "");
		String transferComment = getParamS("transferComment", "");
		WorkflowService service = new WorkflowService();
		String state = service.workflowReturn(folderId, transferId, transferComment);
		processJsonO(new JSONObject().put("status", state));
	}
	
	public void cmd_workflowreject() throws Exception {
		String folderId = getParamS("folderId", "");
		String transferId = getParamS("transferId", "");
		String transferComment = getParamS("transferComment", "");
		WorkflowService service = new WorkflowService();
		service.workflowReject(folderId, transferId, transferComment);
		processString("true");
	}

	public void cmd_workflowend() throws Exception {
		String folderId = getParamS("folderId", "");
		String transferId = getParamS("transferId", "");
		String transferComment = getParamS("transferComment", "");
		WorkflowService service = new WorkflowService();
		service.workflowEnd(folderId, transferId, transferComment);
		processString("true");
	}
	
	public void cmd_deleteworkflow() throws Exception {
		String workflowId = getParamS("id", "");
		String result = WorkflowBO.deleteWorkflow(workflowId);
		processString(result);
	}

	public void cmd_getworkflowbyid() throws Exception {
		String id = getParamS("id", "");
		try {
			JSONObject result = WorkflowBO.getWorkflowById(id);
			processJsonO(new JSONObject().put("workflow", result));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void cmd_getcorrespondenceworkflowbyid() throws Exception {
		String folderId = getParamS("folderId", "");
		
		try {
			WorkflowService service = new WorkflowService();

			JSONObject result = service.getCorrespondenceWorkflowById(folderId);
			processJsonO(result);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_getworkflowsbyuser() throws Exception {
		String search = getParamS("search", "");
		try {
			JSONArray array = WorkflowBO.getAllWorkflowsByUser(search);
			processJsonA(array);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_getworkflowsbyuserenabled() throws Exception {
		String search = getParamS("search", "");
		try {
			JSONArray array = WorkflowBO.getAllWorkflowsByUserEnabled(search);
			processJsonA(array);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	public void cmd_sendworkflow() throws Exception {
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String workflowId = getParamS("workflowId", "");
		try {
			// String result = WorkflowBO.sendWorkflow(documentId, transferId, workflowId);
			WorkflowService service = new WorkflowService();
			service.workflowInitial(workflowId,transferId, documentId);
			processString("true");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void cmd_checkworkflowpreviousnode() throws Exception {
		String folderId = getParamS("folderId", "");
		String transferId = getParamS("transferId", "");
	
		WorkflowService service = new WorkflowService();
		String state = service.workflowPreviousNodeId(folderId, transferId);
		processJsonO(new JSONObject().put("status", state));
	}
}
