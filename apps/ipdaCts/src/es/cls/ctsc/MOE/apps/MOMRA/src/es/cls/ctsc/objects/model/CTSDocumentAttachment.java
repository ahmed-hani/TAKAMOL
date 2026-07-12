 package es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;

import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.MOE.apps.ctsc.src.es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.AttachmentTags;
import es.cls.ctsc.objects.CTSAttachmentStructure;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.MOMRAUtils;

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
  private String SERVICE_TYPE;
  private String ROLEKEY;
  private String DocName; 

  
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
  
  public static JSONArray getFoldersOld(String documentId)
    throws Exception
  {
	  	Gson gson= new Gson();
	    JSONArray jsonRet = new JSONArray();
	    List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
	    boolean Consultants = MOMRAUtils.isDepartmentBelongToMinistryOffice(CurrentCTSPreferences.getUserDepartement());
	    boolean Minister =  MOMRAUtils.isDepartmentBelongToPrivateMinistryOffice(CurrentCTSPreferences.getCtsUserId());
	    boolean secretOffice =  MOMRAUtils.isDepartmentBelongToSecretOffice(CurrentCTSPreferences.getCtsUserId());
	    boolean generalConsultant =  MOMRAUtils.isDepartmentBelongToGenerealConsultant(CurrentCTSPreferences.getCtsUserId());
	    boolean agancy97 =  MOMRAUtils.isDepartmentBelongToGAgency97(CurrentCTSPreferences.getCtsUserId());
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
	    		if(structureCategoryStr.equalsIgnoreCase("GeneralConsultant"))
	    		{
	    			if(!generalConsultant)
	    			{
	    				continue;
	    			}
	    		}
	    		if(structureCategoryStr.equalsIgnoreCase("Agency97"))
	    		{
	    			if(!agancy97)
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
	     		  String  tagStrName= MOMRAUtils.isAttachmentTagBelongToDepartment(tag.toString()); 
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
	    			} else if(    tagStrName.equalsIgnoreCase("7S")     &&  !generalConsultant )
	    			{
	    				continue;
	    			} 
	    			 else if(    tagStrName.equalsIgnoreCase("8S")     &&  !agancy97 )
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
	    		  String  tagStrName= MOMRAUtils.isAttachmentBelongToDepartment(tagStr); 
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
	    			}else if(  (tagStr.equalsIgnoreCase("7S") || tagStrName.equalsIgnoreCase("7S") )   &&  !generalConsultant)
	    			{
	    				continue;
	    			}
	    			else if(  (tagStr.equalsIgnoreCase("8S") || tagStrName.equalsIgnoreCase("8S") )   &&  !agancy97)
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
  
  //mahmoud
  //attachment folders management
  public static JSONArray getFolders(String documentId)
		    throws Exception
		  {
				Gson gson= new Gson();
				String userBranch = CurrentESSession.getAttributeString("branch_id", "");
				String userRole = CurrentESSession.getAttributeString("ctsDepartmentID", "");
	  			JSONArray jsonRet = new JSONArray();
	  			List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
	  			
	  			List<CTSAttachmentStructure> allAttStructAllBranches = new ArrayList<CTSAttachmentStructure>();// all branches
	  			List<CTSAttachmentStructure> attStructBranch = new ArrayList<CTSAttachmentStructure>(); //specific all branch also for specific roles
	  			List<CTSAttachmentStructure> attStructBranchNoRoles = new ArrayList<CTSAttachmentStructure>(); //specific all branch no specific roles
	  			List<CTSAttachmentStructure> AttStructBranchSpecificRoles = new ArrayList<CTSAttachmentStructure>(); //specific role in branch
	  			for (CTSAttachmentStructure folder : allAttStruct){
	  				Object folderBranch =  folder.getAttributes().get("BRANCH_ID");
	  				Object folderRole =  folder.getAttributes().get("SPECIFIC_ROLE");
	  				Object folderId = folder.getAttributes().get("DKEY");
	  				if (folderBranch.equals(""))
	  					allAttStructAllBranches.add(folder);
	  				else if (folderRole.equals("") && folderBranch.toString().equalsIgnoreCase(userBranch)){
	  					attStructBranch.add(folder);
	  					attStructBranchNoRoles.add(folder);
	  				}
	  				else if (folderRole.toString().equalsIgnoreCase("1") && folderBranch.toString().equalsIgnoreCase(userBranch))
	  				{
	  					DBUtil dbUtil = null;
  			  			ResultSet rs = null;
	  					try{
	  						dbUtil = new DBUtil("CTS");
	  			  			String query = "";
		  			  		query = "SELECT ROLEKEY, FOLDERKEY, BRANCH_ID FROM CTS_ATTACHMENTS_FOLDERS_ROLES WHERE BRANCH_ID = "+userBranch+" AND ROLEKEY = "+userRole+" and FOLDERKEY = "+folderId;
		  					rs = dbUtil.execQuery(query);
		  					if (rs.next()){
		  						AttStructBranchSpecificRoles.add(folder);
		  						attStructBranch.add(folder);
		  					}else
		  						attStructBranch.add(folder);
	  					}catch(Exception e){
	  						e.printStackTrace();
	  					}finally{
	  						DBUtil.closeRS(rs);
	  						DBUtil.close(dbUtil);
	  					}
	  					
	  				}
	  			}
	  			// fill attachment folders for specific user
	  			boolean userForSpecificFoldersOnly = false; 
	  			for (CTSAttachmentStructure folder : attStructBranch){
	  				Object usersForSpecificFoldersCol = folder.getAttribute("USERS_SPECIFIC_FOLDERS");
	  				if (usersForSpecificFoldersCol != null && !usersForSpecificFoldersCol.toString().equalsIgnoreCase("")){
	  					String[] usersForSpecificFolders = usersForSpecificFoldersCol.toString().split(",");
	  					List<String> usersForSpecificFoldersList = Arrays.asList(usersForSpecificFolders);
	  					if (usersForSpecificFoldersList.contains(CurrentCTSPreferences.getCtsUser())){
	  						userForSpecificFoldersOnly = true;
	  						addFolderToView(jsonRet,folder,documentId);
	  					}
	  				}
	  			}
	  			if (userForSpecificFoldersOnly == false){
	  				for (CTSAttachmentStructure folder : allAttStructAllBranches){
	  					addFolderToView(jsonRet,folder,documentId);
	  				}
		  			for (CTSAttachmentStructure folder : attStructBranchNoRoles){
		  				addFolderToView(jsonRet,folder,documentId);
		  			}
		  			for (CTSAttachmentStructure folder : AttStructBranchSpecificRoles){
		  				addFolderToView(jsonRet,folder,documentId);
		  			}
	  			}
			    return jsonRet;
			  }
  private static void addFolderToView(JSONArray jsonRet,CTSAttachmentStructure folder,String documentId) throws Exception{
	  jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment(folder)));
		addChildTags(jsonRet,folder,documentId);
		addChildAttachments(jsonRet,folder,documentId);
  }
	private static void addChildTags(JSONArray jsonRet,CTSAttachmentStructure folder,String documentId) throws Exception{
		String folderTagName = folder.getAttribute("DKEY").toString().concat("S");
		List<AttachmentTags> allAttTags = new AttachmentTags().getTagsbyFolderID(documentId);
	    for (int i = 0; i < allAttTags.size(); i++) {    	 	
	    	// Don't load consultant attachments if the selected department doesn't belong to Minister Office.
	    	AttachmentTags attachmentTag = (AttachmentTags)allAttTags.get(i);
	    	Object tag = attachmentTag.getAttribute("DKEY");
	    	Object  tagStrName= MOMRAUtils.isAttachmentTagBelongToDepartment(tag.toString());
	    	if(tag != null && tagStrName != null && !tagStrName.toString().isEmpty() && (tagStrName.toString().equalsIgnoreCase(folderTagName) || tag.toString().equalsIgnoreCase(folderTagName)))
	    	{
	    		jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((AttachmentTags)allAttTags.get(i))));
	    	}
	    }
	}
	private static void addChildAttachments(JSONArray jsonRet,CTSAttachmentStructure folder,String documentId) throws Exception{
		String folderTagName = folder.getAttribute("DKEY").toString().concat("S"); 
		List<Attachment> allAtt = new Attachment().getAttachementByFolderIdOnly(documentId);
		    for (int i = 0; i < allAtt.size(); i++) {
		    	Attachment attachment = (Attachment)allAtt.get(i);
		    	Object tag = attachment.getAttribute("TAG");
		    	Object  tagStrName= MOMRAUtils.isAttachmentTagBelongToDepartment(tag.toString());
		    	if(tag != null && tagStrName != null && !tagStrName.toString().isEmpty() && (tagStrName.toString().equalsIgnoreCase(folderTagName) || tag.toString().equalsIgnoreCase(folderTagName)))
		    	{
		    		jsonRet.put(CTSUtilities.getJsonObjectData(new CTSDocumentAttachment((Attachment)allAtt.get(i))));
		    	}
		    }
		    		  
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
  
  
	/**
	 * Created by Osaid AT 2020/07/13 getFilesWithoutMergerd
 	 */
  public static JSONArray getFilesWithoutMergerd(String documentId)
		    throws Exception
		  {
		    JSONArray jsonRet = new JSONArray();
		    
		    List<Attachment> allAtt = new Attachment().getAttachementByFolderIdWithoutMerged(documentId);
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
		 Att = new Attachment().getOriginalMailAttByFolderIdOrdered(documentId);
	}else {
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
    
    //mahmoud 
    //return folder name in arabic
    if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar"))
    	this.Name = attStructure.getStringAttribute("FOLDER_NAME_AR", "");
    else
    	this.Name = attStructure.getStringAttribute("FOLDER_NAME", "");
    this.ParentAttachmentId = null;
//    this.SiteId = "00000000-0000-0000-0000-000000000000";
    this.SiteUrl = null;
    this.SiteUrl = null;
//    this.WebId = "00000000-0000-0000-0000-000000000000";
  }
  
  
  public CTSDocumentAttachment(LookupBean lkp)
  {
//    this.Content = null;
    this.CreatedBy = "admin";
//    this.FileGuid = "00000000-0000-0000-0000-000000000000";
    this.FolderId = (lkp.getId() + "S");
//    this.FullPath = null;
    this.Id = "-1";
    this.IsFile = "false";
    this.IsOriginalMail ="";
    this.ItemId = null;
//    this.ListId = "00000000-0000-0000-0000-000000000000";
    
    //mahmoud 
    //return folder name in arabic
    if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("ar"))
    	this.Name = lkp.getDescriptionAr();
    else
    	this.Name = lkp.getDescriptionEn();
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
      this.DocName = attachment.getAttachedFiles()[0].getDocName();
    }
    this.SERVICE_TYPE= attachment.getStringAttribute("SERVICE_TYPE", "");
    this.ROLEKEY= attachment.getStringAttribute("ROLEKEY", "");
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
//    FolderTransfer foldTransfer = new FolderTransfer();
//    List<FolderTransfer> foldList = foldTransfer.getFolderTransfersFromDoc(attachment.getStringAttribute("FOLDER_ID", ""));
//    for (FolderTransfer f : foldList)
//    {
//      String type = f.getStringAttribute("TYPE", "");
//      String types = type + "/" + type + " Correspondences";
//      String date = f.getStringAttribute("CREATION_DATE", "");
//      String label = f.getStringAttribute("LABEL", "");
//      String name = attachment.getStringAttribute("ATTACH_NAME", "");
//      this.FullPath = ("/" + types + "/" + date + " , " + label + "/" + "Attachments/" + name);
//    }
    String name = attachment.getStringAttribute("ATTACH_NAME", "");
    this.FullPath = ( "/" + "Attachments/" + name);
    
    this.documentId = attachment.getStringAttribute("FOLDER_ID", "");
  //  FolderTransfer folderTransfer = new FolderTransfer().getFolderTransferFromDoc(this.documentId);
    
   // this.referenceNumber = folderTransfer.getStringAttribute("REFERENCE_NUMBER", "");
    this.referenceNumber = attachment.getStringAttribute("DKEY", "");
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
  
  public static JSONObject getEmailFromId(String Id)
    throws SQLException, Exception
  {
    String email = null;
    ResultSet rs = null;
    DBUtil db = null;
    JSONObject ret = new JSONObject();
    try
    {
      db = new DBUtil();
      String sqlQuery = "SELECT * FROM CSUSER WHERE DKEY = '" + Id + "'";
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

public String getFolderId() {
	return FolderId;
}

public String getId() {
	return Id;
}



public String getName() {
	return Name;
}


  
   
}
