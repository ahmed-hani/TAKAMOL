package es.ipadCts.recall;

import java.util.List;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.TransferHistory;
import es.ipadCts.result.ResultVO;
//changed by mahmoud abdelsattar for new IPAD
public class RecallTransfer {
	public static Object recallTransfer(String folderId, String transferId, String userCode) throws Exception{
		ResultVO resultVO = new ResultVO(); 
		Transfer transfer = null;
		String parentTransfer = null;
		try{
			transfer = new Transfer(transferId);
			parentTransfer = transfer.getParentID();
			boolean isNotInbox = transfer.checkControleRecall(parentTransfer).booleanValue();

			if (!isNotInbox) {
				List<Transfer> transf = transfer.getTransferChildren(parentTransfer);
				if (transf.size() >= 1) {
					for (int i = 0; i < transf.size(); i++) {
						Transfer tr = (Transfer) transf.get(i);
						if ("CC".equalsIgnoreCase((String) tr.getAttribute(Transfer.Table.TRANSFER_TYPE))) {
							deleteTransfer(folderId,tr);
							continue;
						}
					}
				}
				if(new Transfer(parentTransfer).getParentID().equalsIgnoreCase("-1")) {
					transfer.updateStatus(parentTransfer, "Created");
				}else {
					transfer.updateStatus(parentTransfer, "Inbox");
				}
				transfer.updateStatus(transferId, "Withdrawn");
				//handleNotifications(folderId);
				resultVO.setErrorMessage("");
				resultVO.setStatus(1);
			} else {
				resultVO.setErrorMessage("\u0644\u0627 \u064A\u0645\u0643\u0646 \u0627\u0633\u062A\u062F\u0639\u0627\u0621 \u0647\u0630\u0647 \u0627\u0644\u0645\u0639\u0627\u0645\u0644\u0629");
				resultVO.setStatus(0);
			}
		} catch (Exception e) {
			e.printStackTrace();
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u0644\u0627 \u064A\u0645\u0643\u0646 \u0627\u0633\u062A\u062F\u0639\u0627\u0621 \u0647\u0630\u0647 \u0627\u0644\u0645\u0639\u0627\u0645\u0644\u0629");
			System.out.println("Failed to recall transfer " + transferId + " due to the following error: " + e.getMessage());
		}
		
		return resultVO;
		
	}
	private static void deleteTransfer(String folderId,Transfer t) throws Exception {
		Attachment attachment = new Attachment();
		TransferHistory transferHistory = new TransferHistory();
		List<Attachment> attRec = attachment.getAttachementRecByTransfer(folderId, t.getID());
		for (int j = 0; j < attRec.size(); j++) {
			Attachment a = new Attachment();
			a = (Attachment) attRec.get(j);
			a.deleteAttachedFiles();
			a.delete();
		}
		transferHistory.deleteParentTranferHistory(t.getID());
		t.delete();
	}
}

