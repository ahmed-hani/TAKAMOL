package es.ipadCts.correspondence;

public class GetCorrespondenceVO
{
	private String		          ErrorMessage;
	private int 		  		  Status;
	private CorrespondenceInboxVO Inbox;
	private CorrespondenceInboxVO InboxItems;
	
	
	public CorrespondenceInboxVO getInboxItems() {
		return InboxItems;
	}
	public void setInboxItems(CorrespondenceInboxVO inboxItems) {
		InboxItems = inboxItems;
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
	public CorrespondenceInboxVO getInbox()
	{
		return Inbox;
	}
	public void setInbox(CorrespondenceInboxVO inbox)
	{
		Inbox = inbox;
	}
}
