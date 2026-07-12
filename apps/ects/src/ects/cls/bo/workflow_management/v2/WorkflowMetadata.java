package ects.cls.bo.workflow_management.v2;

import java.util.Map;
import java.util.Set;

public class WorkflowMetadata {
	private Workflow workflow;
	private Map<Integer, Node> currentNodes;

	public WorkflowMetadata(Workflow workflow, Map<Integer, Node> currentNodes) {
		this.workflow = workflow;
		this.currentNodes = currentNodes;
	}

	public Workflow getWorkflow() {
		return workflow;
	}

	public Map<Integer, Node> getNodes() {
		return currentNodes;
	}

}