package es.ipadCts.sendingMail;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;

import es.ipadCts.result.ResultVO;
//edited by mahmoud abdelsattar
public class SendMailRequestValidation {

	public static ResultVO validateRequestBody(Object obj) {
		ResultVO resultVO = new ResultVO();
		if (obj instanceof SendingMailRequestVO) {
			resultVO = validateSendingMailRequestVO((SendingMailRequestVO) obj);
			if (resultVO == null)
				return null;
			else
				return resultVO;
		}
		return null;
	}

	private static ResultVO validateSendingMailRequestVO(SendingMailRequestVO obj) {
		ResultVO resultVO = new ResultVO();
		if (obj.getToEmail() == null || obj.getToEmail().isEmpty()) {
			resultVO.setErrorMessage("\u062E\u0627\u0646\u0629 \u0625\u0644\u0649 \u0641\u0627\u0631\u063A\u0629 : \u062A\u0623\u0643\u062F \u0645\u0646 \u0643\u062A\u0627\u0628\u0629 \u0628\u0631\u064A\u062F \u0627\u0644\u0645\u0631\u0633\u0644 \u0625\u0644\u064A\u0647 ");
			resultVO.setStatus(0);
			return resultVO;
		}
		if (isValidEmailAddress(obj.getToEmail()) == false) {
			resultVO.setErrorMessage("\u062A\u0623\u0643\u062F \u0645\u0646 \u0625\u062F\u062E\u0627\u0644 \u0627\u0644\u0628\u0631\u064A\u062F \u0627\u0644\u0625\u0644\u0643\u062A\u0631\u0648\u0646\u064A \u0644\u0644\u0645\u0631\u0633\u0644 \u0625\u0644\u064A\u0647 \u0628\u0634\u0643\u0644 \u0635\u062D\u064A\u062D");
			resultVO.setStatus(0);
			return resultVO;
		}
		if (obj.getCcEmail() != null && !obj.getCcEmail().isEmpty()) {
			if (isValidEmailAddress(obj.getCcEmail()) == false) {
				resultVO.setErrorMessage("\u062A\u0643\u062F \u0645\u0646 \u0625\u062F\u062E\u0627\u0644 \u0627\u0644\u0628\u0631\u064A\u062F \u0627\u0644\u0625\u0644\u0643\u062A\u0631\u0648\u0646\u064A \u0644\u0644\u0645\u0631\u0633\u0644 \u0625\u0644\u064A\u0647 \u0646\u0633\u062E\u0629 \u0628\u0634\u0643\u0644 \u0635\u062D\u064A\u062D");
				resultVO.setStatus(0);
				return resultVO;
			}
		}
		return null;
	}

	public static boolean isValidEmailAddress(String email) {
		boolean result = true;
		try {
			InternetAddress emailAddr = new InternetAddress(email);
			emailAddr.validate();
		} catch (AddressException ex) {
			result = false;
		}
		return result;
	}

}
