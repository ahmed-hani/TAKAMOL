 package es.cls.ctsc.objects.model;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.AttachmentTags;
import es.cls.ctsc.objects.CTSAttachmentStructure;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.PSDUtils;
import es.cls.doc.ESDocAPI;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

public class CTSDocumentAttachment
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
  
  public JSONObject getDocumentAttachments(String documentId, String type)
  {
    return CTSUtilities.getJsonObjectData(new CTSDocumentAttachment(documentId, type));
  }
  
  public static JSONArray getOriginalFolders()
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
    for (int i = 0; i < allAttStruct.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((CTSAttachmentStructure)allAttStruct.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONArray getFolders(String documentId)
    throws Exception
  {
	    JSONArray jsonRet = new JSONArray();
	    List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
	    boolean Consultants = PSDUtils.isDepartmentBelongToMinistryOffice(CurrentCTSPreferences.getUserDepartement());
	    boolean Minister =  PSDUtils.isDepartmentBelongToPrivateMinistryOffice(CurrentCTSPreferences.getCtsUserId());
	    boolean secretOffice =  PSDUtils.isDepartmentBelongToSecretOffice(CurrentCTSPreferences.getCtsUserId());
	    for (int i = 0; i < allAttStruct.size(); i++) {
	    	
	    	// Consultants folder is only shown to Miniter Office
	    	CTSAttachmentStructure attachmentStruct = (CTSAttachmentStructure)allAttStruct.get(i);
	    	Object structureCategory = attachmentStruct.getAttributes().get("CATEGORY_ID");
	    	if(structureCategory != null)
	    	{
	    		String structureCategoryStr = structureCategory.toString();
	    		if(structureCategoryStr.equalsIgnoreCase("Consultants"))
	    		{
	    			if(!Consultants)
	    			{
	    				continue;
	    			}
	    		}
	    		if(structureCategoryStr.equalsIgnoreCase("Minister's Office"))
	    		{
	    			if(!Minister)
	    			{
	    				continue;
	    			}
	    		}
	    		if(structureCategoryStr.equalsIgnoreCase("SeretOfficce"))
	    		{
	    			if(!secretOffice)
	    			{
	    				continue;
	    			}
	    		}
	    	}
	    	jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((CTSAttachmentStructure)allAttStruct.get(i))));
	    }
	    List<AttachmentTags> allAttTags = new AttachmentTags().getTagsbyFolderID(documentId);
	    for (int i = 0; i < allAttTags.size(); i++) {    	 	
	    	// Don't load consultant attachments if the selected department doesn't belong to Minister Office.
	    	AttachmentTags attachmentTag = (AttachmentTags)allAttTags.get(i);
	    	Object tag = attachmentTag.getAttribute("DKEY");
	    	if(tag != null)
	    	{
	     		  String  tagStrName= PSDUtils.isAttachmentTagBelongToDepartment(tag.toString()); 
	    		if( tagStrName.equalsIgnoreCase("3S")||   tagStrName.equalsIgnoreCase("4S") )
	    		{
	    			if(   tagStrName.equalsIgnoreCase("3S")    &&  !Consultants)
	    			{
	    				continue;
	    			}else if(    tagStrName.equalsIgnoreCase("4S")     &&  !Minister )
	    			{
	    				continue;
	    			}else if(    tagStrName.equalsIgnoreCase("5S")     &&  !secretOffice )
	    			{
	    				continue;
	    			} 
	    		}
	    	}        	
	      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((AttachmentTags)allAttTags.get(i))));
	    }
	    List<Attachment> allAtt = new Attachment().getAttachementByFolderIdOnly(documentId);
	    for (int i = 0; i < allAtt.size(); i++) {
	    	
	    	// Don't load consultant attachments if the selected department doesn't belong to Minister Office.
	    	Attachment attachment = (Attachment)allAtt.get(i);
	    	Object tag = attachment.getAttribute("TAG");
	    	if(tag != null)
	    	{
	    		String tagStr = tag.toString();
	    		  String  tagStrName= PSDUtils.isAttachmentBelongToDepartment(tagStr); 
	    		if(tagStr.equalsIgnoreCase("3S")|| tagStrName.equalsIgnoreCase("3S")||  tagStr.equalsIgnoreCase("4S")||  tagStrName.equalsIgnoreCase("4S")||tagStr.equalsIgnoreCase("5S")|| tagStrName.equalsIgnoreCase("5S")||   tagStr.equalsIgnoreCase("99S"))
	    		{
	    			if( (tagStr.equalsIgnoreCase("3S") || tagStrName.equalsIgnoreCase("3S") )  &&  !Consultants )
	    			{
	    				continue;
	    			}else if(  (tagStr.equalsIgnoreCase("4S") || tagStrName.equalsIgnoreCase("4S") )   &&  !Minister)
	    			{
	    				continue;
	    			}else if(  (tagStr.equalsIgnoreCase("5S") || tagStrName.equalsIgnoreCase("5S") )   &&  !secretOffice)
	    			{
	    				continue;
	    			}else if(tagStr.equalsIgnoreCase("99S")){
	    				continue;
	    			}
	    		}
	    	}
	    	
	    	jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((Attachment)allAtt.get(i))));
	    }
	    return jsonRet;
	  }
  
  public static JSONArray getFiles(String documentId)
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    
    List<Attachment> allAtt = new Attachment().getAttachementByFolderIdOnly(documentId);
    for (int i = 0; i < allAtt.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((Attachment)allAtt.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONArray getFilesByUser(String documentId)
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    
    List<Attachment> allAtt = new Attachment().getCurrentUserAttachementsByFolderId(documentId);
    for (int i = 0; i < allAtt.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((Attachment)allAtt.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONArray getTransferAttachments(String documentId, String ids)
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    
    List<Attachment> allAtt = new Attachment().getTransferAttachements(documentId, ids);
    for (int i = 0; i < allAtt.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((Attachment)allAtt.get(i))));
    }
    return jsonRet;
  }
  
  public static JSONObject getOriginalMail(String documentId)
    throws Exception
  {
	  Attachment Att =null;
	String order=	 CurrentESSession.getAttributeString("USER_ATTACHMENT_ORDER", "");
	JSONObject jsonRet = new JSONObject();
	if(order.equalsIgnoreCase("DESC")) {
		System.out.println("*************************************DESC");
		 Att = new Attachment().getOriginalMailAttByFolderIdOrdered(documentId);
	}else {
		System.out.println("*************************************DEFNORMAL");
		 Att = new Attachment().getOriginalMailAttByFolderId(documentId);
	}
   
    
    if (Att.exists()) {
      jsonRet = CTSUtilities.getJsonObjectData(new CTSDocumentAttachment(Att));
    }
    return jsonRet;
  }
  
  public CTSDocumentAttachment(AttachmentTags AT)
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
  
  public CTSDocumentAttachment(CTSAttachmentStructure attStructure)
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
  
  public CTSDocumentAttachment(Attachment attachment)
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
  
  private String isOriginal(String type)
  {
    String isOriginal = "false";
    if (type.equalsIgnoreCase("c")) {
      isOriginal = "true";
    }
    return isOriginal;
  }
  
  public String getIdFromName(String name)
    throws SQLException, Exception
  {
    String res = null;
    ResultSet rs = null;
    DBUtil db = null;
    try
    {
      db = new DBUtil();
      String sqlQuery = "SELECT * FROM CSUSER WHERE USERCODE = '" + name + "'";
      rs = db.execQuery(sqlQuery);
      while (rs.next()) {
        res = rs.getString("DKEY");
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
    return res;
  }
  
  public static JSONObject getEmailFromId(String Ids)
    throws SQLException, Exception
  {
    String email = null;
    ResultSet rs = null;
    DBUtil db = null;
    JSONObject ret = new JSONObject();
    int Id=0;
    if(Ids!=null && !Ids.isEmpty()){
    	Id=Integer.parseInt(Ids);
      }
    try
    {
      db = new DBUtil();
      String sqlQuery = "SELECT * FROM CSUSER WHERE DKEY = " + Id + "";
      rs = db.execQuery(sqlQuery);
      while (rs.next()) {
        email = rs.getString("EMAIL");
      }
    }
    catch (Exception e)
    {
      e.printStackTrace();
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(db);
    }
    ret.put("Email", email);
    return ret;
  }
  
  public CTSDocumentAttachment(String documentId, String type) {}
  
  public static JSONArray getFilesForCorrespondences(String ids)
    throws Exception
  {
    JSONArray jsonRet = new JSONArray();
    
    List<Attachment> allAtt = new Attachment().getAttachementForCorrespondences(ids);
    for (int i = 0; i < allAtt.size(); i++) {
      jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((Attachment)allAtt.get(i))));
    }
    return jsonRet;
  }
}
