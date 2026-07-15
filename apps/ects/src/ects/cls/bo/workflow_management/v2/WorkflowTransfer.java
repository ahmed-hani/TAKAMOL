package ects.cls.bo.workflow_management.v2;

import java.util.Map;

import es.cls.ctsc.objects.Transfer;


public class WorkflowTransfer {
	
	private Transfer transfer;
	private WorkflowMetadata workflow;

	public WorkflowTransfer(WorkflowMetadata workflow, Transfer transfer) {
		this.workflow = workflow;
		this.transfer = transfer;
	}

	public Map<String, Object> getTransferData() {
		return transfer.getAttributes();
	}
	public String getFolderId() {
		return transfer.getFolderID();
	}
	
	public String getTransferId() {
		return transfer.getID();
	}
	
	public WorkflowMetadata getWorkflow() {
		return workflow;
	}
	public Transfer getTransfer() {
		return transfer;
	}

}