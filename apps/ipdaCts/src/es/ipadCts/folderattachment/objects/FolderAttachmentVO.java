package es.ipadCts.folderattachment.objects;

import java.util.List;
import java.util.Map;

public class FolderAttachmentVO
{
	private String ErrorMessage ;
	private String Status ;
	private List<Map<String,Object>> Attachments;
	public String getErrorMessage()
	{
		return ErrorMessage;
	}
	public void setErrorMessage(String errorMessage)
	{
		ErrorMessage = errorMessage;
	}
	public String getStatus()
	{
		return Status;
	}
	public void setStatus(String status)
	{
		Status = status;
	}
	public List<Map<String, Object>> getAttachments()
	{
		return Attachments;
	}
	public void setAttachments(List<Map<String, Object>> attachments)
	{
		Attachments = attachments;
	}
	
}