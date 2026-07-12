package es.ipadCts.updatesign;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
//changed by mahmoud abdelsattar for new IPAD
@XmlRootElement()
public class SignatureInfo
{
	@XmlElement
	 private String Token ;
	@XmlElement
     private String SignatureId ;
	@XmlElement
     private String signature ;
	@XmlElement
    private String pinCode ;
	@XmlElement
	private String signName ;

	@XmlElement
    private String SignType ;
	
	
	
	public String getSignType() {
		return SignType;
	}
	public void setSignType(String signType) {
		SignType = signType;
	}
	public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
	public String getSignatureId()
	{
		return SignatureId;
	}
	public void setSignatureId(String signatureId)
	{
		SignatureId = signatureId;
	}
	public String getSignature()
	{
		return signature;
	}
	public void setSignature(String signature)
	{
		this.signature = signature;
	}
	public String getPinCode() {
		return pinCode;
	}
	public void setPinCode(String pinCode) {
		this.pinCode = pinCode;
	}
	public String getSignName() {
		return signName;
	}
	public void setSignName(String signName) {
		this.signName = signName;
	}
}
