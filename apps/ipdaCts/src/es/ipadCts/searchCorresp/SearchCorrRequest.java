package es.ipadCts.searchCorresp;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;


@XmlRootElement()
public class SearchCorrRequest
{
	@XmlElement
	private String Token ;
	@XmlElement
    private String Criteria ;
	@XmlElement
    private Boolean IsAdvanced ;
	@XmlElement
    private String Language ;


    
	public String getCriteria()
	{
		return Criteria;
	}
	public void setCriteria(String criteria)
	{
		Criteria = criteria;
	}
	public String getToken()
	{
		return Token;
	}
	public void setToken(String token)
	{
		Token = token;
	}
	public String getLanguage()
	{
		return Language;
	}
	public void setLanguage(String language)
	{
		Language = language;
	}
	
	public Boolean getIsAdvanced()
	{
		return IsAdvanced;
	}
	public void setIsAdvanced(Boolean isAdvanced)
	{
		IsAdvanced = isAdvanced;
	}
}
