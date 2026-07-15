package es.ipadCts.login;

import javax.xml.bind.annotation.XmlElement;

public class LoginRes {
	@XmlElement
	private String ErrorMessage ;
	@XmlElement
	private int    Status;
	@XmlElement 
	private String token;
	
	public String getErrorMessage()
	{
		return ErrorMessage;
	}
	public void setErrorMessage(String errorMessage)
	{
		ErrorMessage = errorMessage;
	}
	public int getStatus()
	{
		return Status;
	}
	public void setStatus(int status)
	{
		Status = status;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	} 

}
