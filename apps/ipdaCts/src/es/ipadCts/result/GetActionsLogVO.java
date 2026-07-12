package es.ipadCts.result;

import java.util.List;

public class GetActionsLogVO {
	private String ErrorMessage;
	private int Status;
	private List<ActionLogData> ActionsDataList;

	public String getErrorMessage() {
		return ErrorMessage;
	}

	public void setErrorMessage(String errorMessage) {
		ErrorMessage = errorMessage;
	}

	public int getStatus() {
		return Status;
	}

	public void setStatus(int status) {
		Status = status;
	}

	public List<ActionLogData> getActionsDataList() {
		return ActionsDataList;
	}

	public void setActionsDataList(List<ActionLogData> actionsDataList) {
		ActionsDataList = actionsDataList;
	}

}
