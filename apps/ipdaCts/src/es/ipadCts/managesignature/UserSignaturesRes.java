package es.ipadCts.managesignature;
import es.ipadCts.updatesign.SignatureInfo;
import javax.xml.bind.annotation.XmlElement;
import java.util.ArrayList;
import java.util.List;

import es.ipadCts.result.ResultVO;
//changed by mahmoud abdelsattar for new IPAD
public class UserSignaturesRes extends ResultVO{
	@XmlElement
	List<SignatureInfo> signatures = new ArrayList<SignatureInfo>();

	public List<SignatureInfo> getSignatures() {
		return signatures;
	}

	public void setSignatures(List<SignatureInfo> signatures) {
		this.signatures = signatures;
	}

}
