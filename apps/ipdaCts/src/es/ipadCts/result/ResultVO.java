package es.ipadCts.result;

import javax.xml.bind.annotation.XmlElement;

public class ResultVO
{
	@XmlElement
	private String ErrorMessage ;
	@XmlElement
	private int    Status;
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
	
}
