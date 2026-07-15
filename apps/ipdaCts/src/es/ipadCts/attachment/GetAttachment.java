package es.ipadCts.attachment;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.attachment.attachmentBO.GetAttachmentVO;

public class GetAttachment extends BaseAction
{
	//changed by mahmoud abdelsattar for new IPAD
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public GetAttachmentVO attachmentResult(String userId, String folderId,String transferId, String sUserCode, String language,HttpServletRequest request,String inboxId) throws Exception
	{
		GetAttachmentVO getAttachmentVO = new GetAttachmentVO();
		GetAttachmentBO getAttachmentBO = new GetAttachmentBO();
		try
		{
			getAttachmentVO.setErrorMessage(null);
			getAttachmentVO.setStatus(1); // static

			List<Map<String, Object>> folderList = getAttachmentBO.getFolderJSON(folderId, transferId, sUserCode, request, language,inboxId);
			
			getAttachmentVO.setFolders(folderList);
//			getAttachmentVO.setIsLocked(checkIfLocked(transferId)); 
//			getAttachmentVO.setLockedBy("najib"); // static
//			getAttachmentVO.setCanBeRestored(false); // static
			
//			List<String> recipients = getAttachmentBO.getRecipients(folderId,transferId, sUserCode, request, language);
			
//			getAttachmentVO.setRecipients(recipients);
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
//		String jsonOr = gson.toJson(getAttachmentVO);
//		String newJson = jsonOr.replace("\u003d", "=");
//		System.out.println(gson.toJson(getAttachmentVO));
//		System.out.println(newJson.replace("\\\\", "\\"));
		
//		Gson gsonn = new GsonBuilder().disableHtmlEscaping().create();
//		String s2 = gsonn.toJson(getAttachmentVO);
//		System.out.println(s2);
		return getAttachmentVO;
	}
	
	//edited by mahmoud abdelsattar
	// get Attachments in Tags
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public GetAttachmentVO attachmentResultInTags(String userId, String folderId,String transferId, String sUserCode, String language,HttpServletRequest request) throws Exception
	{
		GetAttachmentVO getAttachmentVO = new GetAttachmentVO();
		GetAttachmentBO getAttachmentBO = new GetAttachmentBO();
		try
		{
			getAttachmentVO.setErrorMessage(null);
			getAttachmentVO.setStatus(1); // static
			List<Map<String, Object>> folderList = null;
			folderList = getAttachmentBO.getFolders(folderId, transferId, sUserCode, request, language);
			getAttachmentVO.setFolders(folderList);
			getAttachmentVO.setIsLocked(checkIfLocked(transferId)); 
//			getAttachmentVO.setLockedBy("najib"); // static
//			getAttachmentVO.setCanBeRestored(false); // static
			
			List<String> recipients = getAttachmentBO.getRecipients(folderId,transferId, sUserCode, request, language);
			
			getAttachmentVO.setRecipients(recipients);
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}

		return getAttachmentVO;
	}
}
