package es.ipadCts.attachment;

import javax.servlet.http.HttpServletRequest;
import javax.ws.rs.GET;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

import es.ipadCts.attachment.attachmentBO.AttachmentVO;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.attachment.attachmentBO.GetFileAttachmentVO;
import es.ipadCts.baseAction.BaseAction;

public class GetFileAttachment extends BaseAction
{
	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Object attachmentResult(String sUserCode, String correspondenceId, String fileName, String fileId,
			HttpServletRequest request, String language, String inboxId) throws Exception
	{
		GetFileAttachmentVO getFileAttachmentVO 	= new GetFileAttachmentVO();
		GetAttachmentBO getAttachmentBO 			= new GetAttachmentBO();
		AttachmentVO   attachmentVO             	= new AttachmentVO();
		try
		{
			getFileAttachmentVO.setErrorMessage(null);
			getFileAttachmentVO.setStatus(1); // static
			
			attachmentVO 	= getAttachmentBO.getSingleFileAttachment(sUserCode,correspondenceId,fileName,fileId,request,language, inboxId);
			getFileAttachmentVO.setAttachment(attachmentVO);
			
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
		System.out.println(gson.toJson(getFileAttachmentVO));
		return gson.toJson(getFileAttachmentVO);
	}
}
