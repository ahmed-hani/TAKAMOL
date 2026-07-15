package es.ipadCts.login;

import java.util.HashMap;
import java.util.List;

public class CorrespondenceVO
{
	@SuppressWarnings("rawtypes")
	private List<HashMap>         InboxItems;
	
	@SuppressWarnings("rawtypes")
	public List<HashMap> getInboxItems()
	{
		return InboxItems;
	}

	@SuppressWarnings("rawtypes")
	public void setInboxItems(List<HashMap> inboxItems)
	{
		InboxItems = inboxItems;
	}
}
