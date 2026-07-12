package es.ipadCts.downloadcoredata.objects;

import java.util.HashMap;
import java.util.List;


public class DownloadCoreDataVO
{
	private String	      ErrorMessage;
	private int 		  Status;
	private List   	  	  Inboxes;
	private List<HashMap> Sections;
	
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
	public List getInboxes()
	{
		return Inboxes;
	}
	public void setInboxes(List inboxes)
	{
		Inboxes = inboxes;
	}
	public List<HashMap> getSections()
	{
		return Sections;
	}
	public void setSections(List<HashMap> sections)
	{
		Sections = sections;
	}
}
