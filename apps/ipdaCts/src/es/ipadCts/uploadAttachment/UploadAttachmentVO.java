package es.ipadCts.uploadAttachment;

import java.util.HashMap;

public class UploadAttachmentVO
{
	private String ErrorMessage;
	private int Status;
	private HashMap Folder;
	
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
	public HashMap getFolder()
	{
		return Folder;
	}
	public void setFolder(HashMap folder)
	{
		Folder = folder;
	}
}
