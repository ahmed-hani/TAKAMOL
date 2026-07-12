package es.ipadCts.transfer;

import java.util.HashMap;
import java.util.List;

public class TransferVO
{
	private List<HashMap<String, String>> Purposes;
	private List<HashMap<String, String>> Sections;
	private List<HashMap<String, Object>> Recipients;
	private List<HashMap<String, String>> DocumentSecurityLevel;
	private List<HashMap<String, String>> DocumentImportance;
	private List<HashMap<String, String>> ClosureReason;

	private List<HashMap<String, String>> Priorities;
	
	private List<HashMap<String, Object>> customizedTransferDepartment;

	private List<HashMap<String, Object>> Groups;
	private List<HashMap<String, Object>> GroupRoles;
	
	
	
	
	public List<HashMap<String, Object>> getGroups() {
		return Groups;
	}


	public void setGroups(List<HashMap<String, Object>> groups) {
		Groups = groups;
	}


	public List<HashMap<String, Object>> getGroupRoles() {
		return GroupRoles;
	}


	public void setGroupRoles(List<HashMap<String, Object>> groupRoles) {
		GroupRoles = groupRoles;
	}


	public List<HashMap<String, String>> getSections()
	{
		return Sections;
	}
	

	public void setSections(List<HashMap<String, String>> sections)
	{
		Sections = sections;
	}
	

	public List<HashMap<String, Object>> getRecipients() {
		return Recipients;
	}


	public void setRecipients(List<HashMap<String, Object>> recipients) {
		Recipients = recipients;
	}


	public List<HashMap<String, String>> getPurposes()
	{
		return Purposes;
	}

	public void setPurposes(List<HashMap<String, String>> purposes)
	{
		Purposes = purposes;
	}


	public List<HashMap<String, String>> getDocumentSecurityLevel() {
		return DocumentSecurityLevel;
	}


	public void setDocumentSecurityLevel(List<HashMap<String, String>> documentSecurityLevel) {
		DocumentSecurityLevel = documentSecurityLevel;
	}


	public List<HashMap<String, String>> getDocumentImportance() {
		return DocumentImportance;
	}


	public void setDocumentImportance(List<HashMap<String, String>> documentImportance) {
		DocumentImportance = documentImportance;
	}


	public List<HashMap<String, String>> getClosureReason() {
		return ClosureReason;
	}


	public void setClosureReason(List<HashMap<String, String>> closureReason) {
		ClosureReason = closureReason;
	}


	public List<HashMap<String, String>> getPriorities() {
		return Priorities;
	}


	public void setPriorities(List<HashMap<String, String>> priorities) {
		Priorities = priorities;
	}


	public List<HashMap<String, Object>> getCustomizedTransferDepartment() {
		return customizedTransferDepartment;
	}


	public void setCustomizedTransferDepartment(List<HashMap<String, Object>> customizedTransferDepartment) {
		this.customizedTransferDepartment = customizedTransferDepartment;
	}
	
	
}
