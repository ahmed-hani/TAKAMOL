package es.ipadCts.multipletransfer;

import java.util.List;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;
@XmlRootElement()
public class MultipleTransfers
{
	
	@JsonProperty("language")
    private String language ;
	
	@JsonProperty("userId")
    private String userId ;
	@JsonProperty("delegateGctId")
	private String delegateGctId ;
	@JsonProperty("Token")
    private String Token ;
	@JsonProperty("CorrespondenceId")
    private String CorrespondenceId ;
	@JsonProperty("TransferId")
    private String TransferId ;
	
	@JsonProperty("Transfers")
    private TransferNode[] Transfers ;
    
	
	
	@JsonProperty("isTransferredToContact")
    private Boolean isTransferredToContact ;
	
	
    public String getDelegateGctId() {
		return delegateGctId;
	}
	public void setDelegateGctId(String delegateGctId) {
		this.delegateGctId = delegateGctId;
	}
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public Boolean getIsTransferredToContact() {
		return isTransferredToContact;
	}
	public void setIsTransferredToContact(Boolean isTransferredToContact) {
		this.isTransferredToContact = isTransferredToContact;
	}
	public TransferNode[] getTransfers()
	{
		return Transfers;
	}
	public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
	public String getCorrespondenceId()
	{
		return CorrespondenceId;
	}
	public void setCorrespondenceId(String correspondenceId)
	{
		CorrespondenceId = correspondenceId;
	}
	public String getTransferId()
	{
		return TransferId;
	}
	public void setTransferId(String transferId)
	{
		TransferId = transferId;
	}
	public String getUserId() {
		return userId;
	}
	public void setUserId(String userId) {
		this.userId = userId;
	}

}
