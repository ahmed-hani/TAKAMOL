package es.ipadCts.login;

import java.util.HashMap;
import java.util.List;

public class AdvancedSearchInboxType {

	private List<HashMap> InboxItems;
	private List<HashMap<String, String>> Purposes;

	public List<HashMap<String, String>> getPurposes() {
		return Purposes;
	}

	public void setPurposes(List<HashMap<String, String>> purposes) {
		Purposes = purposes;
	}

	public List<HashMap> getInboxItems() {
		return InboxItems;
	}

	public void setInboxItems(List<HashMap> inboxItems) {
		InboxItems = inboxItems;
	}

}
