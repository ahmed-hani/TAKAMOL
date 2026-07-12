package ects.cls.bo.workflow_management.v3.workflow.action;

public enum WorkflowAction {

	SEND_WORKFLOW(1), APPROVE_WORKFLOW(2), END_WORKFLOW(3), RETURN_WORKFLOW(4), REJECT_WORKFLOW(5);

	private final int actionCode;

	WorkflowAction(int actionCode) {
		this.actionCode = actionCode;
	}

	public int getActionCode() {
		return actionCode;
	}

	public static WorkflowAction fromCode(int code) {
		for (WorkflowAction action : WorkflowAction.values()) {
			if (action.getActionCode() == code) {
				return action;
			}
		}
		throw new IllegalArgumentException("Invalid action code: " + code);
	}

}
