package es.ipadCts.folderattachment.objects;

import java.util.List;
import java.util.Map;

public class FolderAttachmentsVO
{
	private String ErrorMessage ;
	private String Status ;
	private List<Map<String,Object>> Folders;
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
	public List<Map<String, Object>> getFolders() {
		return Folders;
	}
	public void setFolders(List<Map<String, Object>> folders) {
		Folders = folders;
	}
	
	
}
