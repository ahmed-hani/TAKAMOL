package es.cls.ctsc.objects;

import java.sql.ResultSet;
import java.util.List;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.service.CTSCService;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;

public class AttachmentTags extends ACTSDBObject 
{
	
	private List<AttachmentTags> _attachTags;
	
	public static final class Table 
	{
		public static final String TableName 		= "CTS_ATTACHMENT_TAG";
		public static final String DKEY 			= "DKEY";
		public static final String TAG_NAME 		= "TAG_NAME";
		public static final String PARENT_TAG 		= "PARENT_TAG";
		public static final String TAG_ICON 		= "TAG_ICON";
		public static final String PARENT_DKEY 		= "PARENT_DKEY";
		public static final String FOLDER_ID 		= "FOLDER_ID";
		public static final String TRANSFER_ID 		= "TRANSFER_ID";
		public static final String ADDED_BY 		= "ADDED_BY";
	}

	public AttachmentTags() throws Exception 
	{
		super(AttachmentTags.Table.TableName);
	}
	
	public AttachmentTags(String id) throws Exception 
	{
		super(AttachmentTags.Table.TableName, id);
	}
	
	public String getTagName()
	{
		return AttachmentTags.Table.TAG_NAME;
	}
	public String getDkey()
	{
		return AttachmentTags.Table.DKEY;
	}
	
	public void addFolder(String token, String parentFolder, String name, String documentId)
	{
		String nameLessThan100 = "";
		try 
		{
			if(name.length()>100)
				nameLessThan100 = name.substring(0, 100);
			else
				nameLessThan100 = name;
//			setAttribute(AttachmentTags.Table.ADDED_BY, token);
		setAttribute(AttachmentTags.Table.PARENT_DKEY,  parentFolder);
			setAttribute(AttachmentTags.Table.TAG_NAME, nameLessThan100);
			setAttribute(AttachmentTags.Table.FOLDER_ID,  Integer.parseInt(documentId));
			save();
		} catch (Exception e) 
		{
			e.printStackTrace();
		}
	} 
	
	public List<AttachmentTags> getTags() throws Exception {

		CTSObjectsFactory<AttachmentTags> fct = new CTSObjectsFactory<>(AttachmentTags.class, AttachmentTags.Table.TableName);
		String sql = "select * from " + AttachmentTags.Table.TableName +" order by "+AttachmentTags.Table.DKEY;
		List<AttachmentTags> tags = fct.list(sql);
		_attachTags = tags;
		return tags;
	}
	
	public List<AttachmentTags> getTagsbyFolderID(String FID) throws Exception {

		CTSObjectsFactory<AttachmentTags> fct = new CTSObjectsFactory<>(AttachmentTags.class, AttachmentTags.Table.TableName);
		String sql = "select * from " + AttachmentTags.Table.TableName +" where FOLDER_ID="+FID+" order by "+AttachmentTags.Table.DKEY;
		List<AttachmentTags> tags = fct.list(sql);
		return tags;
	}
	
	public List<AttachmentTags> getSubTagsbyFolderID(String FID) throws Exception {

		CTSObjectsFactory<AttachmentTags> fct = new CTSObjectsFactory<>(AttachmentTags.class, AttachmentTags.Table.TableName);
		String sql = "select * from " + AttachmentTags.Table.TableName +" where PARENT_DKEY='"+getID()+/*" and PARENT_DKEY="+getID()+*/"' order by "+AttachmentTags.Table.DKEY;
		List<AttachmentTags> tags = fct.list(sql);
		return tags;
	}
	public void deleteFolder(String FID) throws Exception {

		AttachmentTags obj=new AttachmentTags(FID);
		List<AttachmentTags> subAttachmentTags=obj.getSubTagsbyFolderID(FID);
		for(AttachmentTags AT : subAttachmentTags)
		{
			AT.deleteFolder(AT.getID()/*getStringAttribute("DKEY","")*/);
		}
		
		List<Attachment> folderAtt=new Attachment().getAttachementByTAGOnly(FID);
		
		for(int i=0;i<folderAtt.size();i++)
		{
			folderAtt.get(i).deleteAttachedFiles();
			folderAtt.get(i).delete();
		}
		obj.delete();
	}
		
	public Element getJDOMTagStructure(String folderId, String transferId) throws Exception {
		getTags();
		Element eltReturn = getChildTagFromParent(null, null,folderId,transferId);
		return eltReturn;

	}

	private Element getChildTagFromParent(Element eltReturn, AttachmentTags parentTag,String folderId, String transferId) throws Exception {
		String parent = "";
		String parentId = "";
		Element eltParent = null;
	//	CTSCService service = (CTSCService) clsStaticData.getService(serviceList.STR_CTSC);
		String dbname ="CTS";
		
		if (eltReturn != null) 
		{
			parent = parentTag.getStringAttribute("TAG_NAME", "");
			parentId = parentTag.getStringAttribute("DKEY", "");
		} 
		else 
		{
			eltReturn = new Element("TAGS");
			eltReturn.setAttribute("id","");
			eltReturn.setAttribute("LABEL", "");
			eltReturn.setAttribute("PARENT", "");
			eltReturn.setAttribute("ICON", "");
			eltReturn.setAttribute("type","ROOT");
			//eltReturn.setAttribute("icon", "apps/ctsext/images/company.bmp");
		}

		for (AttachmentTags attTag : _attachTags) {

			//if (parent.equalsIgnoreCase(attTag.getStringAttribute(AttachmentTags.Table.PARENT_TAG, ""))) 
			if (parentId.equalsIgnoreCase(attTag.getStringAttribute(AttachmentTags.Table.PARENT_DKEY, ""))) 
			{
				//eltParent = attTag.toJdom();
                eltParent = new Element("TAG");
                eltParent.setAttribute("id",attTag.getStringAttribute(AttachmentTags.Table.DKEY, ""));
                eltParent.setAttribute("LABEL", clsStaticData.transKeyWord(attTag.getStringAttribute(AttachmentTags.Table.TAG_NAME, ""), CurrentESSession.getPreferedUserLanguage()));
                eltParent.setAttribute("PARENT", attTag.getStringAttribute(AttachmentTags.Table.PARENT_TAG, ""));
                eltParent.setAttribute("ICON", attTag.getStringAttribute(AttachmentTags.Table.TAG_ICON, ""));
                eltParent.setAttribute("type","TAG");
				
				Attachment att = new Attachment();
				List<Attachment> listAtt = att.getAttachementRecByTag(folderId,transferId, attTag.getStringAttribute(AttachmentTags.Table.DKEY, ""));
				for (int j = 0; j < listAtt.size(); j++)
				{
					Attachment attachRec = new Attachment();
					attachRec = listAtt.get(j);
					ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
					for (ESDocAPI docSrc : srcdocs) 
					{
					Element eltNodeAttach = new Element("NODE");
					eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
					eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage())); 
					eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("getDoc", docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
					eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					eltNodeAttach.setAttribute("ATTACH_TYPE", "A");
					eltNodeAttach.setAttribute("ATTACH_OWNER",attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					eltParent.addContent(eltNodeAttach);
					}
				}
				eltReturn.addContent(eltParent);
				eltParent = getChildTagFromParent(eltParent, attTag, folderId, transferId);
			}
		}
		return eltReturn;
	}
	
	public Element getOtherTagAttachements(String folderId, String transferId) throws Exception {
		
		//CTSCService service = (CTSCService) clsStaticData.getService(serviceList.STR_CTSC);
		String dbname = "CTS";
		Element eltOther 		= null;
		Element eltNodeAttach 	= null;
		try
		{
			eltOther = new Element("TAG");
			eltOther.setAttribute("id","-123");
			eltOther.setAttribute("LABEL",clsStaticData.transKeyWord("OtherAttachments", CurrentESSession.getPreferedUserLanguage()));
			eltOther.setAttribute("Parent","");
			eltOther.setAttribute("type","OTHER");
			
			Attachment tag = new Attachment();
			List<Attachment> recByTag = tag.getClassificationAttachements(folderId,transferId);
			for (int j = 0; j < recByTag.size(); j++)
			{
				Attachment attachRec = new Attachment();
				attachRec = recByTag.get(j);
				
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) 
				{
				eltNodeAttach = new Element("NODE");
				eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
				eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
				eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage())); 
				eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
				eltNodeAttach.setAttribute("getDoc", docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
				eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
				eltNodeAttach.setAttribute("type", "ATTACHEMENT");
				eltNodeAttach.setAttribute("ATTACH_TYPE", "A");
				eltNodeAttach.setAttribute("ATTACH_OWNER",attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
				eltOther.addContent(eltNodeAttach);
				}
			}
			
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		return eltOther;
	}
	
public Element getCorrespondenceTag(String folderId,String transferId,String usercode) throws Exception {
		
	    Element eltCorres = null;
	  //  CTSCService service = (CTSCService) clsStaticData.getService(serviceList.STR_CTSC);
		String dbname = "CTS";
		try
		{
			Element eltNodeAttach 	= null;
			eltCorres = new Element("TAG");
			eltCorres.setAttribute("id","-1"); 
			eltCorres.setAttribute("LABEL",clsStaticData.transKeyWord("CorrespondenceAttachments", CurrentESSession.getPreferedUserLanguage()));
			eltCorres.setAttribute("Parent","");
			eltCorres.setAttribute("type","CORRESPONDENCE");
			
			
			Attachment tag = new Attachment();
			List<Attachment> recByCorres  = null;
			recByCorres = tag.getCorrespondenceAttachements(folderId);
			for (int j = 0; j < recByCorres.size(); j++)
			{
				Attachment attachRec = new Attachment();
				attachRec = recByCorres.get(j);
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname,Attachment.Table.TableName, attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) 
				{
				eltNodeAttach = new Element("NODE");
				eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
				eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
				eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage())); 
				eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
				eltNodeAttach.setAttribute("getDoc", docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
				eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
				eltNodeAttach.setAttribute("type", "ATTACHEMENT");
				eltNodeAttach.setAttribute("ATTACH_TYPE", "C");
				eltNodeAttach.setAttribute("ATTACH_OWNER",attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
				eltCorres.addContent(eltNodeAttach);
				}
			}
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		return eltCorres;
	}
}
	

 
