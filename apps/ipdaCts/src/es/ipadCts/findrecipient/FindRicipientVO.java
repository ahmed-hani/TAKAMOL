package es.ipadCts.findrecipient;

import java.util.List;

public class FindRicipientVO
{
	private String ErrorMessage ; 
	private int Status ; 
	private List Sections ;
	
	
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
	public List getSections()
	{
		return Sections;
	}
	public void setSections(List sections)
	{
		Sections = sections;
	} 
	
	
}
