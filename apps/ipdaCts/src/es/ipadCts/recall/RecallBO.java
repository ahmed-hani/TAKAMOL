package es.ipadCts.recall;

import java.util.HashMap;
import java.util.Map;

import es.cls.core.tools.SqlTool;
import es.ipadCts.result.ResultVO;
//changed by mahmoud abdelsattar for new IPAD
public class RecallBO {
	public Object recallTransfer(RecallReq recallReq) throws Exception {
		
		ResultVO resultVO = new ResultVO();
		String folderId = recallReq.getDocId();
		String transferId = recallReq.getTransferId();
//		String userCode = CTSServiceUtil.validate(recallReq.getToken());
		String userCode = recallReq.getToken();
//		String userCode = recallReq.getToken();
		if (transferId == null || transferId.isEmpty()) {
			resultVO.setErrorMessage(
					"\u0644\u0645 \u064A\u062A\u0645 \u0625\u0631\u0633\u0627\u0644 \u0631\u0642\u0645 \u0627\u0644\u0625\u062D\u0627\u0644\u0629");
			resultVO.setStatus(0);
		} else {
			Map<String, String> returnedData = new HashMap<>();
			String strQuery = "select reference_number,lockedby, is_new,transfer_to, type,accepted,transfer_status from cts_folder_transfer where transfer_id = '"
					+ transferId + "'";
			SqlTool.selectOneRecordToMap("CTS", strQuery, returnedData);
			String lockedby = returnedData.get("LOCKEDBY");
			boolean locked = lockedby.equals("") ? false : true;
			String type = returnedData.get("TYPE");
			String accepted = returnedData.get("ACCEPTED");
			String transferStatus = returnedData.get("TRANSFER_STATUS");
			String referenceNumber = returnedData.get("REFERENCE_NUMBER");
			if (type.equals("Outgoing")
					|| (locked == false && ( accepted.equals("0")) && transferStatus.equals("Inbox"))) {
				
				return  RecallTransfer.recallTransfer(folderId,transferId,userCode);
			} else if (locked) {
				resultVO.setErrorMessage(
						"\u0639\u0641\u0648\u0627\u064B\u060C \u0644\u0627 \u064A\u0645\u0643\u0646 \u0625\u0633\u062A\u0639\u0627\u062F\u0629 \u0647\u0630\u0647 \u0627\u0644\u0625\u062D\u0627\u0644\u0629 "
								+ referenceNumber
								+ " \u062D\u064A\u062B \u0627\u0646\u0647\u0627 \u0645\u062D\u062C\u0648\u0632\u0629 \u0645\u0646 \u0642\u0628\u0644 "
								+ lockedby);
				resultVO.setStatus(0);
			} else {
				resultVO.setErrorMessage(
						"\u0639\u0641\u0648\u0627\u064B\u060C \u0644\u0627 \u064A\u0645\u0643\u0646 \u0625\u0633\u062A\u0639\u0627\u062F\u0629 \u0647\u0630\u0647 \u0627\u0644\u0625\u062D\u0627\u0644\u0629 "
								+ referenceNumber);
				resultVO.setStatus(0);
			}

		}
		return resultVO;
	}
}
