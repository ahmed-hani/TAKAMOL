package es.ipadCts.executeCutsomActions;


import ects.cls.bo.workflow_management.v3.workflow.WorkflowService;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderLock;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.objects.Transfer;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.result.ResultVO;

public class ExecuteCustomActionsBO extends BaseAction
{

	public Object execute(String userId,String sUserCode, String correspondenceId, String transferId, String actionType, String note, String language) throws Exception
	{
		
		ResultVO resultVO = new ResultVO();
	/*	if(checkIfLocked(transferId))
		{
			resultVO.setErrorMessage("Correspondence Is Locked");
			resultVO.setStatus(0);
			return gson.toJson(resultVO);
		}*/
		
		WorkflowService workflowService = new WorkflowService();
		switch (actionType)
		{
			case "Complete":
				closeFunction(transferId,note,"Closed", sUserCode,userId,correspondenceId);
				break;
			case "Followup" : 
				followUp(correspondenceId,transferId);
				break;
			case "Approve_Workflow"	:
				System.err.println("correspondenceId: " + correspondenceId + " transferId: " + transferId + " note: " + note);
				workflowService.workflowAccept(correspondenceId, transferId, note);
				break;
			case "Return_Workflow"	:
				System.err.println("correspondenceId: " + correspondenceId + " transferId: " + transferId + " note: " + note);
				workflowService.workflowReturn(correspondenceId, transferId, note);
				break;
			case "Reject_Workflow"	:
				System.err.println("correspondenceId: " + correspondenceId + " transferId: " + transferId + " note: " + note);
				workflowService.workflowReject(correspondenceId, transferId, note);
				break;
			case "End_Workflow"	:
				System.err.println("correspondenceId: " + correspondenceId + " transferId: " + transferId + " note: " + note);
				workflowService.workflowEnd(correspondenceId, transferId, note);
				break;				
			case "onHold" : 
				closeFunction(transferId,note,"Hold", sUserCode,userId,correspondenceId);
			default:
				break;
		}
		resultVO.setErrorMessage(null);
		resultVO.setStatus(1);
		return gson.toJson(resultVO);
	}
	private void followUp(String correspondenceId, String transferId) throws Exception
	{
		FolderTransfer folderTransfer = new FolderTransfer();
		folderTransfer.changeFollowUp(correspondenceId, transferId, "1");
	}
	private void closeFunction(String transferId, String note,String status, String usercode,String UserId, String correspondenceId) throws Exception
	{
		Transfer transfer = new Transfer(transferId);	
		transfer.changeStatusTablet(status, note,usercode,UserId);
		
		boolean result = Correspondence.completeMainCorrespondence(correspondenceId);
		FolderLock lock = new FolderLock();
		lock.setAttribute("TRANSFER_ID", transferId);
		lock.setAttribute("FOLDER_ID", correspondenceId);
		lock.deleteLock();
		
//		if (result) {
//			CTSMail.sendMailForComplete(transferId);
//		}

	}
	
//	//edited by mahmoud abdelsattar to add rejectTransfer
//	private void rejectTransfer(String userCode, String folderId, String transferId, String notes) throws Exception{
//				Transfer transfer = new Transfer(transferId);
//				int newTransferId = transfer.replyToUsersRejection(transferId,notes);
//				transfer.updateCurrentTransfer(Integer.valueOf(transferId),newTransferId);
//				CTSConnectorActions.callAuditTrail(folderId, transferId, userCode, notes, "", "IPAD_rejecttransfers");
//	}
	
}
