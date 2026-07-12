package es.ipadCts.folderattachment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;


import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.attachment.attachmentBO.GetAttachmentVO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.cls.ctsc.objects.Attachment;
import es.ipadCts.folderattachment.objects.FolderAttachmentBO;
import es.ipadCts.folderattachment.objects.FolderAttachmentVO;
import es.ipadCts.folderattachment.objects.FolderAttachmentsVO;
import es.ipadCts.result.ResultVO;

public class FolderAttachment extends BaseAction
{

	public Object attachmentResult(String sUserCode, String correspondenceId,String transferId, String folderName, String folderId, HttpServletRequest request, String language,String inboxId) throws Exception
	{
		FolderAttachmentBO folderAttachmentBO = new FolderAttachmentBO();
		FolderAttachmentsVO folderAttachmentVO = new FolderAttachmentsVO();
		List               attachmentsList = new ArrayList();
		
		attachmentsList = folderAttachmentBO.getFolderAttachments(sUserCode,correspondenceId,transferId,folderName,folderId,request,language,inboxId);
		folderAttachmentVO.setErrorMessage(null);
		folderAttachmentVO.setStatus("1");
		folderAttachmentVO.setFolders(attachmentsList);
		
		return  gson.toJson(folderAttachmentVO);
	}
	
	//changed by mahmoud abdelsattar for new IPAD
	public Object availableFolders(String sUserCode, String correspondenceId,String transferId, HttpServletRequest request, String language) throws Exception
	{
		FolderAttachmentBO folderAttachmentBO = new FolderAttachmentBO();
		FolderAttachmentsVO folderAttachmentVO = new FolderAttachmentsVO();
		List               attachmentsList = new ArrayList();
		
		attachmentsList = folderAttachmentBO.getVailableFolders(sUserCode,correspondenceId,transferId,request,language);
		folderAttachmentVO.setErrorMessage(null);
		folderAttachmentVO.setStatus("1");
		folderAttachmentVO.setFolders(attachmentsList);
		
		return  gson.toJson(folderAttachmentVO);
	}
	

	
	// get non deleted Attachments by folder id
	// edited by mahmoud abdelsattar
		public Object attachmentResult(String transferId, HttpServletRequest request, String language) throws Exception
		{
			FolderAttachmentBO folderAttachmentBO = new FolderAttachmentBO();
			FolderAttachmentVO folderAttachmentVO = new FolderAttachmentVO();
			List<Map<String,Object>>               attachmentsList = new ArrayList<Map<String,Object>>();
			
			attachmentsList = folderAttachmentBO.getFolderAttachmentNotDeleted(transferId,request,language);
			folderAttachmentVO.setErrorMessage(null);
			folderAttachmentVO.setStatus("1");
			folderAttachmentVO.setAttachments(attachmentsList);
			return  gson.toJson(folderAttachmentVO);
		}
		//changed by mahmoud abdelsattar for new IPAD
		//change/move the attachment from folder to another
		public Object changeAttachmentFolder(String attachmentId, String tagId){
			ResultVO resultVO = new ResultVO();
			FolderAttachmentBO attachment = new FolderAttachmentBO();
			try {
				resultVO = attachment.changeAttachmentFolder(Integer.parseInt(attachmentId), tagId);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				resultVO.setErrorMessage("\u062D\u062F\u062B \u062E\u0637\u0623 \u0628\u0627\u0644\u0646\u0638\u0627\u0645");
				resultVO.setStatus(2);
				e.printStackTrace();
			}
			return gson.toJson(resultVO);
		}
		
}
