package es.ipadCts.attachment.attachmentBO;
import java.util.List;
import java.util.Map;

public class GetAttachmentVO
{
	private String 		  ErrorMessage = "";
	private int   		  Status;
    private boolean       IsLocked;
    private String        LockedBy = "";
    private boolean       CanBeRestored;
    private String        VoiceNoteBytes = "";
    private String        Instructions = "";
	private List<Map<String,Object>> 	Folders;
	private List<String> 				Recipients;
	
	
	public List<String> getRecipients() {
		return Recipients;
	}
	public void setRecipients(List<String> recipients) {
		Recipients = recipients;
	}
	public boolean isCanBeRestored() {
		return CanBeRestored;
	}
	public void setCanBeRestored(boolean canBeRestored) {
		CanBeRestored = canBeRestored;
	}
	public boolean isIsLocked() {
		return IsLocked;
	}
	public void setIsLocked(boolean isLocked) {
		IsLocked = isLocked;
	}
	public String getLockedBy() {
		return LockedBy;
	}
	public void setLockedBy(String lockedBy) {
		LockedBy = lockedBy;
	}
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
	
	public List<Map<String,Object>> getFolders()
	{
		return Folders;
	}

	public void setFolders(List<Map<String,Object>> folders)
	{
		Folders = folders;
	}
	public String getVoiceNoteBytes() {
		return VoiceNoteBytes;
	}
	public void setVoiceNoteBytes(String voiceNoteBytes) {
		VoiceNoteBytes = voiceNoteBytes;
	}
	public String getInstructions() {
		return Instructions;
	}
	public void setInstructions(String instructions) {
		Instructions = instructions;
	}
	
	
}
