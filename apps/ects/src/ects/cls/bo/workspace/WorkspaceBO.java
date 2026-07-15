package ects.cls.bo.workspace;

public interface WorkspaceBO 
{
	
	void cmd_createletterreply() throws Exception;
	
	void cmd_templatesnew() throws Exception;
	
	void cmd_gettransferbyid() throws Exception;
	
	void cmd_documenttracking() throws Exception;
	
	void cmd_gettypes() throws Exception;
	
	void cmd_getotherattachments() throws Exception;
	
	void cmd_addotherattachment() throws Exception;
	
	void cmd_editotherattachment() throws Exception;
	
	void cmd_deleteotherattachment() throws Exception;
	
	void cmd_getattachmentnuminmainmailbydocumentid() throws Exception ;
	
	public void cmd_getreportprinthistory() throws Exception;
}
