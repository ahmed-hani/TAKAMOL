 package ects.cls.vo.correspondence;

import java.util.HashMap;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.AttachmentTags;
import es.cls.ctsc.objects.CTSAttachmentStructure;
import es.cls.ctsc.objects.FolderTransfer;

public class AttachmentVO
{
  private String Content;
  private String CreatedBy;
  private String FileGuid;
  private String FolderId;
  private String FullPath;
  private String Id;
  private String IsFile;
  private String IsOriginalMail;
  private String ItemId;
  private String ListId;
  private String Name;
  private String ParentAttachmentId;
  private String SiteId;
  private String SiteUrl;
  private String WebId;
  private String Email;
  private String documentId;
  private String referenceNumber;
  private String attachmentType;
  private String DOCUMENT_CATEGORY_ID;
  private String SERIAL;
  private String VIEW_NAME;
  private String creationDate;
  private String branch;
  private String createdByUser;
  private String createdByDept;
  private String APPROVAL_STATUS;
  
  public AttachmentVO(AttachmentTags AT)
  {
    this.Content = null;
    this.CreatedBy = AT.getStringAttribute("ADDED_BY", "admin");
//    this.FileGuid = "00000000-0000-0000-0000-000000000000";
    this.FolderId = AT.getStringAttribute("DKEY", "");
    this.FullPath = null;
    this.Id = "-1";
    this.IsFile = "false";
    this.IsOriginalMail = "false";
    this.ItemId = null;
//    this.ListId = "00000000-0000-0000-0000-000000000000";
    this.Name = AT.getStringAttribute("TAG_NAME", "");
    
    this.ParentAttachmentId = AT.getStringAttribute("PARENT_DKEY", "");
    if (this.ParentAttachmentId == null) {
      this.ParentAttachmentId = "2s";
    }
//    this.SiteId = "00000000-0000-0000-0000-000000000000";
    this.SiteUrl = null;
//    this.WebId = "00000000-0000-0000-0000-000000000000";
  }
  
  public AttachmentVO(CTSAttachmentStructure attStructure)
  {
//    this.Content = null;
    this.CreatedBy = "admin";
//    this.FileGuid = "00000000-0000-0000-0000-000000000000";
    this.FolderId = (attStructure.getStringAttribute("DKEY", "") + "S");
//    this.FullPath = null;
    this.Id = "-1";
    this.IsFile = "false";
    this.IsOriginalMail = attStructure.getStringAttribute("IS_ORIGINAL", "");
    this.ItemId = null;
//    this.ListId = "00000000-0000-0000-0000-000000000000";
    this.Name = attStructure.getStringAttribute("FOLDER_NAME", "");
    this.ParentAttachmentId = null;
//    this.SiteId = "00000000-0000-0000-0000-000000000000";
    this.SiteUrl = null;
    this.SiteUrl = null;
//    this.WebId = "00000000-0000-0000-0000-000000000000";
  }
  
  public AttachmentVO(Attachment attachment)
    throws Exception
  {
    this.Content = null;
    String nameUser = attachment.getStringAttribute("PERSON", "");
    
    this.ItemId = "";
    if (attachment.getAttachedFiles().length > 0) {
      this.ItemId = attachment.getAttachedFiles()[0].getId().toString();
    }
    this.CreatedBy = nameUser;
    this.FileGuid = "00000000-0000-0000-0000-000000000000";
    this.FolderId = null;
    this.FullPath = null;
    this.Id = attachment.getStringAttribute("DKEY", "");
    this.SERIAL = attachment.getStringAttribute("SERIAL", "");
    this.DOCUMENT_CATEGORY_ID = attachment.getStringAttribute("DOCUMENT_CATEGORY_ID", "");
    this.VIEW_NAME = attachment.getStringAttribute("VIEW_NAME", "");
    this.IsFile = "true";
    this.IsOriginalMail = isOriginal(attachment.getStringAttribute("ATTACH_TYPE", ""));
    this.Name = attachment.getStringAttribute("ATTACH_NAME", "");
    this.creationDate = attachment.getStringAttribute("CREATION_DATE", "");
    this.ParentAttachmentId = attachment.getStringAttribute("TAG", "");
    if (this.ParentAttachmentId == null) {
      this.ParentAttachmentId = "2S";
    }
    FolderTransfer foldTransfer = new FolderTransfer();
    List<FolderTransfer> foldList = foldTransfer.getFolderTransfersFromDoc(attachment.getStringAttribute("FOLDER_ID", ""));
    for (FolderTransfer f : foldList)
    {
      String type = f.getStringAttribute("TYPE", "");
      String types = type + "/" + type + " Correspondences";
      String date = f.getStringAttribute("CREATION_DATE", "");
      String label = f.getStringAttribute("LABEL", "");
      String name = attachment.getStringAttribute("ATTACH_NAME", "");
      this.FullPath = ("/" + types + "/" + date + " , " + label + "/" + "Attachments/" + name);
    }
    this.documentId = attachment.getStringAttribute("FOLDER_ID", "");
    FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromDoc(this.documentId);
    this.referenceNumber = folderTransfer.getStringAttribute("REFERENCE_NUMBER", "");
    if (!attachment.getStringAttribute("TEMPLATE_URI", "").equalsIgnoreCase("")) {
      this.attachmentType = clsStaticData.transKeyWord("Template", CurrentESSession.getPreferedUserLanguage());
    } else {
      this.attachmentType = clsStaticData.transKeyWord("File", CurrentESSession.getPreferedUserLanguage());
    }
  }
  public AttachmentVO(Attachment attachment, HashMap branches) throws Exception
		  {
		    this.Content = null;
		    String nameUser = attachment.getStringAttribute("PERSON", "");
		    
		    this.ItemId = "";
		    if (attachment.getAttachedFiles().length > 0) {
		      this.ItemId = attachment.getAttachedFiles()[0].getId().toString();
		    }
		    this.CreatedBy = nameUser;
		    this.FileGuid = "00000000-0000-0000-0000-000000000000";
		    this.FolderId = null;
		    this.FullPath = null;
		    this.Id = attachment.getStringAttribute("DKEY", "");
		    this.SERIAL = attachment.getStringAttribute("SERIAL", "");
		    this.DOCUMENT_CATEGORY_ID = attachment.getStringAttribute("DOCUMENT_CATEGORY_ID", "");
		    this.VIEW_NAME = attachment.getStringAttribute("VIEW_NAME", "");
		    this.IsFile = "true";
		    this.IsOriginalMail = isOriginal(attachment.getStringAttribute("ATTACH_TYPE", ""));
		    this.Name = attachment.getStringAttribute("ATTACH_NAME", "");
		    this.creationDate = attachment.getStringAttribute("CREATION_DATE", "");
		    this.ParentAttachmentId = attachment.getStringAttribute("TAG", "");
		    this.APPROVAL_STATUS = attachment.getStringAttribute("APPROVAL_STATUS", "");
		    if (this.ParentAttachmentId == null) {
		      this.ParentAttachmentId = "2S";
		    }
		    FolderTransfer foldTransfer = new FolderTransfer();
		    List<FolderTransfer> foldList = foldTransfer.getFolderTransfersFromDoc(attachment.getStringAttribute("FOLDER_ID", ""));
		    for (FolderTransfer f : foldList)
		    {
		      String type = f.getStringAttribute("TYPE", "");
		      String types = type + "/" + type + " Correspondences";
		      String date = f.getStringAttribute("CREATION_DATE", "");
		      String label = f.getStringAttribute("LABEL", "");
		      String name = attachment.getStringAttribute("ATTACH_NAME", "");
		      this.FullPath = ("/" + types + "/" + date + " , " + label + "/" + "Attachments/" + name);
		    }
		    this.documentId = attachment.getStringAttribute("FOLDER_ID", "");
		    FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromDoc(this.documentId);
		    this.referenceNumber = folderTransfer.getStringAttribute("REFERENCE_NUMBER", "");
		    if (!attachment.getStringAttribute("TEMPLATE_URI", "").equalsIgnoreCase("")) {
		      this.attachmentType = clsStaticData.transKeyWord("Template", CurrentESSession.getPreferedUserLanguage());
		    } else {
		      this.attachmentType = clsStaticData.transKeyWord("File", CurrentESSession.getPreferedUserLanguage());
		    }
		    String attachmentBranchId = attachment.getStringAttribute("BRANCH_ID", "0");
		    String attachmentCreatedBy = attachment.getStringAttribute("CREATED_BY", "");
		    String attachmentCreatedByDept = attachment.getStringAttribute("ROLEKEY", "");
		    this.branch = branches.get(attachmentBranchId).toString();
		    if(!attachmentCreatedBy.equalsIgnoreCase("")) {
		    	this.createdByUser = new UserAPI(Long.parseLong(attachmentCreatedBy)).getUser().getUserCode();
		    }else {
		    	this.createdByUser = "";
		    }
		    if(!attachmentCreatedByDept.equalsIgnoreCase("")) {
		    	this.createdByDept = new RoleAPI(Long.parseLong(attachmentCreatedByDept)).getRole().getRoleDescr();
		    }else {
		    	this.createdByDept = "";
		    }
		}
  
  private String isOriginal(String type)
  {
    String isOriginal = "false";
    if (type.equalsIgnoreCase("c")) {
      isOriginal = "true";
    }
    return isOriginal;
  }
}
