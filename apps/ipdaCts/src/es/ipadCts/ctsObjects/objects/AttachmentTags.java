package es.ipadCts.ctsObjects.objects;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jdom.Element;

import es.cls.constants.CtsStaticData;
import es.cls.constants.LookupBean;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.MOE.apps.MOMRA.src.es.cls.ctsc.objects.model.CTSDocumentAttachment;
import es.cls.ctsc.MOE.apps.ctsc.src.es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.CTSAttachmentStructure;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsc.utilities.MOMRAUtils;
import es.cls.doc.ESDoc;
import es.cls.doc.ipad.ESDocAPI;

public class AttachmentTags extends ACTSDBObject {

	private List<AttachmentTags> _attachTags;

	public static final class Table {
		public static final String TableName = "CTS_ATTACHMENT_TAG";
		public static final String DKEY = "DKEY";
		public static final String TAG_NAME = "TAG_NAME";
		public static final String PARENT_TAG = "PARENT_TAG";
		public static final String TAG_ICON = "TAG_ICON";
		public static final String PARENT_DKEY = "PARENT_DKEY";
		public static final String FOLDER_ID = "FOLDER_ID";
		public static final String TRANSFER_ID = "TRANSFER_ID";
		public static final String ADDED_BY = "ADDED_BY";
	}

	public AttachmentTags() throws Exception {
		super(AttachmentTags.Table.TableName);
	}

	public AttachmentTags(String id) throws Exception {
		super(AttachmentTags.Table.TableName, id);
	}

	public String getTagName() {
		return AttachmentTags.Table.TAG_NAME;
	}

	public String getDkey() {
		return AttachmentTags.Table.DKEY;
	}

	public void addFolder(String token, String parentFolder, String name, String documentId) {
		String nameLessThan100 = "";
		try {
			if (name.length() > 100)
				nameLessThan100 = name.substring(0, 100);
			else
				nameLessThan100 = name;
			// setAttribute(AttachmentTags.Table.ADDED_BY, token);
			setAttribute(AttachmentTags.Table.PARENT_DKEY, parentFolder);
			setAttribute(AttachmentTags.Table.TAG_NAME, nameLessThan100);
			setAttribute(AttachmentTags.Table.FOLDER_ID, Integer.parseInt(documentId));
			save();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public List<AttachmentTags> getTags() throws Exception {
		CTSObjectsFactory<AttachmentTags> fct = new CTSObjectsFactory<>(AttachmentTags.class,
				AttachmentTags.Table.TableName);
		String sql = "select * from " + AttachmentTags.Table.TableName + " order by " + AttachmentTags.Table.DKEY;
		List<AttachmentTags> tags = fct.list(sql);
		_attachTags = tags;
		return tags;
	}

	public List<AttachmentTags> getTagsbyFolderID(String FID) throws Exception {
		CTSObjectsFactory<AttachmentTags> fct = new CTSObjectsFactory<>(AttachmentTags.class,
				AttachmentTags.Table.TableName);
		String sql = "select * from " + AttachmentTags.Table.TableName + " where FOLDER_ID=" + FID + " order by "
				+ AttachmentTags.Table.DKEY;
		List<AttachmentTags> tags = fct.list(sql);
		_attachTags = tags;
		return tags;
	}

	public List<AttachmentTags> getSubTagsbyFolderID(String FID) throws Exception {

		CTSObjectsFactory<AttachmentTags> fct = new CTSObjectsFactory<>(AttachmentTags.class,
				AttachmentTags.Table.TableName);
		String sql = "select * from " + AttachmentTags.Table.TableName + " where PARENT_DKEY='" + getID()
				+ /* " and PARENT_DKEY="+getID()+ */"' order by " + AttachmentTags.Table.DKEY;
		List<AttachmentTags> tags = fct.list(sql);
		return tags;
	}

	public void deleteFolder(String FID) throws Exception {

		AttachmentTags obj = new AttachmentTags(FID);
		List<AttachmentTags> subAttachmentTags = obj.getSubTagsbyFolderID(FID);
		for (AttachmentTags AT : subAttachmentTags) {
			AT.deleteFolder(AT.getID()/* getStringAttribute("DKEY","") */);
		}

		List<Attachment> folderAtt = new Attachment().getAttachementByTAGOnly(FID);

		for (int i = 0; i < folderAtt.size(); i++) {
			folderAtt.get(i).deleteAttachedFiles();
			folderAtt.get(i).delete();
		}
		obj.delete();
	}
	//changed by mahmoud abdelsattar for new IPAD
	public Element getJDOMTagStructure(String folderId, String transferId) throws Exception {
		getTagsbyFolderID(folderId);
		// by mahmoud
		// Element eltReturn = getChildTagFromParent(null,
		// null,folderId,transferId);
		Element eltReturn = buildRoot(null, folderId, transferId);
		String xml = ESATools.jdomToXmlString(eltReturn, true);
		return eltReturn;

	}
	//changed by mahmoud abdelsattar for new IPAD
	private Element buildRoot(Element eltReturn, String folderId, String transferId) throws Exception {
		String parent = "";
		String parentId = "";
		Element eltParent = null;
		Element elRootParent = null;
		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();
		eltReturn = new Element("TAGS");
		eltReturn.setAttribute("id", "");
		eltReturn.setAttribute("LABEL", "");
		eltReturn.setAttribute("PARENT", "");
		eltReturn.setAttribute("ICON", "");
		eltReturn.setAttribute("type", "ROOT");

		
		List<LookupBean> allAttStruct = CtsStaticData.getInstance().getCtsLookupMap().get("ATTACHMENT_STRUCT");
		for (int i = 0; i < allAttStruct.size(); i++) {
			
			elRootParent = new Element("TAG");
			elRootParent.setAttribute("id", allAttStruct.get(i).getId() + "S");
			elRootParent.setAttribute("LABEL", allAttStruct.get(i).getDescriptionAr());
			elRootParent.setAttribute("PARENT", "");
			elRootParent.setAttribute("ICON", "");
			elRootParent.setAttribute("type", "TAG");
			getAttachmentTag(folderId, transferId, elRootParent);
			

			String eltRootxml = ESATools.jdomToXmlString(elRootParent, true);
			elRootParent = buildChildsOfRoot(elRootParent, allAttStruct.get(i).getId() + "S",allAttStruct.get(i).getDescriptionAr(), folderId, transferId);
			eltReturn.addContent(elRootParent);
			String root = ESATools.jdomToXmlString(eltReturn, true);
			
		}
		DBUtil.close(dbUtil);
		return eltReturn;
	}
	//changed by mahmoud abdelsattar for new IPAD
	private Element buildChildsOfRoot(Element eltReturn, String parentId,String parent, String folderId,
			String transferId) throws Exception {

		Element eltParent = null;
		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();
	//	String parent = clsStaticData.transKeyWord(parentTag.getName(), "AR",CurrentESSession.getPreferedUserLanguage());
		//String parentId = parentTag.getFolderId();

		for (AttachmentTags attTag : _attachTags) {

			// if
			// (parent.equalsIgnoreCase(attTag.getStringAttribute(AttachmentTags.Table.PARENT_TAG,
			// "")))
			if (parentId.equalsIgnoreCase(attTag.getStringAttribute(AttachmentTags.Table.PARENT_DKEY, ""))) {
				// eltParent = attTag.toJdom();
				eltParent = new Element("TAG");
				eltParent.setAttribute("id", attTag.getStringAttribute(AttachmentTags.Table.DKEY, ""));
				eltParent.setAttribute("LABEL",
						clsStaticData.transKeyWord(attTag.getStringAttribute(AttachmentTags.Table.TAG_NAME, ""),
								"AR",CurrentESSession.getPreferedUserLanguage()));
				eltParent.setAttribute("PARENT", attTag.getStringAttribute(AttachmentTags.Table.PARENT_TAG, ""));
				eltParent.setAttribute("ICON", attTag.getStringAttribute(AttachmentTags.Table.TAG_ICON, ""));
				eltParent.setAttribute("type", "TAG");
				String childTag = ESATools.jdomToXmlString(eltParent, true);
				Attachment att = new Attachment();
				List<Attachment> listAtt = att.getAttachementRecByTagForTree(folderId, transferId,
						attTag.getStringAttribute(AttachmentTags.Table.DKEY, ""));
				for (int j = 0; j < listAtt.size(); j++) {
					Attachment attachRec = new Attachment();
					attachRec = listAtt.get(j);
					ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
							attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
					for (ESDocAPI docSrc : srcdocs) {
						Element eltNodeAttach = new Element("NODE");
						eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
						eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
//						eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(
//								docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage()));
						eltNodeAttach.setAttribute("LABEL",attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
						eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
						eltNodeAttach.setAttribute("getDoc",
								docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
						eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
						eltNodeAttach.setAttribute("type", "ATTACHEMENT");
						eltNodeAttach.setAttribute("ATTACH_TYPE", attachRec.getAttribute(Attachment.Table.ATTACH_TYPE).toString());
						eltNodeAttach.setAttribute("ATTACH_OWNER",
								attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
						eltParent.addContent(eltNodeAttach);
					}
				}
				childTag = ESATools.jdomToXmlString(eltParent, true);
				eltParent = getChildTagFromParent(eltParent, attTag, folderId, transferId);
				String eltParentS = ESATools.jdomToXmlString(eltParent, true);
				eltReturn.addContent(eltParent);
				String eltRootxml = ESATools.jdomToXmlString(eltReturn, true);
			}

		}
		DBUtil.close(dbUtil);
		return eltReturn;
	}
	//changed by mahmoud abdelsattar for new IPAD
	private Element getChildTagFromParent(Element eltReturn, AttachmentTags parentTag, String folderId,
			String transferId) throws Exception {
		String parent = "";
		String parentId = "";
		Element eltParent = null;
		Element elRootParent = null;
		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();

		if (eltReturn != null) {
			parent = parentTag.getStringAttribute("TAG_NAME", "");
			parentId = parentTag.getStringAttribute("DKEY", "");
		} else {
			eltReturn = new Element("TAGS");
			eltReturn.setAttribute("id", "");
			eltReturn.setAttribute("LABEL", "");
			eltReturn.setAttribute("PARENT", "");
			eltReturn.setAttribute("ICON", "");
			eltReturn.setAttribute("type", "ROOT");
			// eltReturn.setAttribute("icon", "apps/ctsext/images/company.bmp");
			// edited by mahmoud build root menus
			List<CTSAttachmentStructure> allAttStruct = CTSAttachmentStructure.getAttachmentsStructure();
			boolean Consultants = MOMRAUtils
					.isDepartmentBelongToMinistryOffice(CurrentCTSPreferences.getUserDepartement());
			boolean Minister = MOMRAUtils
					.isDepartmentBelongToPrivateMinistryOffice(CurrentCTSPreferences.getCtsUserId());
			boolean secretOffice = MOMRAUtils.isDepartmentBelongToSecretOffice(CurrentCTSPreferences.getCtsUserId());
			boolean generalConsultant = MOMRAUtils
					.isDepartmentBelongToGenerealConsultant(CurrentCTSPreferences.getCtsUserId());
			boolean agancy97 = MOMRAUtils.isDepartmentBelongToGAgency97(CurrentCTSPreferences.getCtsUserId());

			List<Map<String, Object>> folders = new ArrayList<Map<String, Object>>();

			for (int i = 0; i < allAttStruct.size(); i++) {
				Map<String, Object> foldersMaps = new HashMap<String, Object>();

				// Consultants folder is only shown to Miniter Office
				CTSAttachmentStructure attachmentStruct = (CTSAttachmentStructure) allAttStruct.get(i);
				Object structureCategory = attachmentStruct.getAttributes().get("CATEGORY_ID");
				CTSDocumentAttachment folderListItemObject = new CTSDocumentAttachment(
						(CTSAttachmentStructure) allAttStruct.get(i));
				if (structureCategory != null) {
					String structureCategoryStr = structureCategory.toString();
					if (structureCategoryStr.equalsIgnoreCase("Consultants")) {
						if (!Consultants) {
							continue;
						}
					}
					if (structureCategoryStr.equalsIgnoreCase("Minister's Office")) {
						if (!Minister) {
							continue;
						}
					}
					if (structureCategoryStr.equalsIgnoreCase("SeretOfficce")) {
						if (!secretOffice) {
							continue;
						}

					}
					if (structureCategoryStr.equalsIgnoreCase("GeneralConsultant")) {
						if (!generalConsultant) {
							continue;
						}
					}
					if (structureCategoryStr.equalsIgnoreCase("Agency97")) {
						if (!agancy97) {
							continue;
						}
					}
				}
				elRootParent = new Element("TAG");
				elRootParent.setAttribute("id", folderListItemObject.getFolderId());
				elRootParent.setAttribute("LABEL", clsStaticData.transKeyWord(folderListItemObject.getName(), "AR",CurrentESSession.getPreferedUserLanguage()));
				elRootParent.setAttribute("PARENT", "");
				elRootParent.setAttribute("ICON", "");
				elRootParent.setAttribute("type", "TAG");
				getAttachmentTag(folderId, transferId, elRootParent);
				eltReturn.addContent(elRootParent);
				String eltRootxml = ESATools.jdomToXmlString(eltReturn, true);
			}
		}

		for (AttachmentTags attTag : _attachTags) {

			// if
			// (parent.equalsIgnoreCase(attTag.getStringAttribute(AttachmentTags.Table.PARENT_TAG,
			// "")))
			if (parentId.equalsIgnoreCase(attTag.getStringAttribute(AttachmentTags.Table.PARENT_DKEY, ""))) {
				// eltParent = attTag.toJdom();
				eltParent = new Element("TAG");
				eltParent.setAttribute("id", attTag.getStringAttribute(AttachmentTags.Table.DKEY, ""));
				eltParent.setAttribute("LABEL",
						clsStaticData.transKeyWord(attTag.getStringAttribute(AttachmentTags.Table.TAG_NAME, ""),
								"AR",CurrentESSession.getPreferedUserLanguage()));
				eltParent.setAttribute("PARENT", attTag.getStringAttribute(AttachmentTags.Table.PARENT_TAG, ""));
				eltParent.setAttribute("ICON", attTag.getStringAttribute(AttachmentTags.Table.TAG_ICON, ""));
				eltParent.setAttribute("type", "TAG");

				Attachment att = new Attachment();
				List<Attachment> listAtt = att.getAttachementRecByTag(folderId, transferId,
						attTag.getStringAttribute(AttachmentTags.Table.DKEY, ""));
				for (int j = 0; j < listAtt.size(); j++) {
					Attachment attachRec = new Attachment();
					attachRec = listAtt.get(j);
					ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
							attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
					for (ESDocAPI docSrc : srcdocs) {
						Element eltNodeAttach = new Element("NODE");
						eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
						eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
//						eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(
//								docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage()));
						eltNodeAttach.setAttribute("LABEL",attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
						eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
						eltNodeAttach.setAttribute("getDoc",
								docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
						eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
						eltNodeAttach.setAttribute("type", "ATTACHEMENT");
						eltNodeAttach.setAttribute("ATTACH_TYPE", "A");
						eltNodeAttach.setAttribute("ATTACH_OWNER",
								attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
						eltParent.addContent(eltNodeAttach);
						
					}
				}
				eltReturn.addContent(eltParent);
				String eltReturnxml = ESATools.jdomToXmlString(eltReturn, true);
				eltParent = getChildTagFromParent(eltParent, attTag, folderId, transferId);
				String eltParentxml = ESATools.jdomToXmlString(eltReturn, true);
			}
		}
		DBUtil.close(dbUtil);
		return eltReturn;
	}

	public Element getAttachmentTag(String folderId, String transferId, Element parentTag) throws Exception {

		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();
		try {
			Element eltNodeAttach = null;
			Attachment tag = new Attachment();
			List<Attachment> recByCorres = tag.getCorrespondenceAttachements(folderId, "", parentTag);
			for (int j = 0; j < recByCorres.size(); j++) {
				Attachment attachRec = new Attachment();
				attachRec = recByCorres.get(j);
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
						attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) {
					
					eltNodeAttach = new Element("NODE");
					eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
//					eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(
//							docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage()));
					eltNodeAttach.setAttribute("LABEL",attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("getDoc",
							docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
					eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					eltNodeAttach.setAttribute("ATTACH_TYPE", attachRec.getAttribute(Attachment.Table.ATTACH_TYPE).toString());
					eltNodeAttach.setAttribute("ATTACH_OWNER",
							attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					eltNodeAttach.setAttribute("SERIAL",
							attachRec.getAttribute(Attachment.Table.SERIAL).toString());
					eltNodeAttach.setAttribute("APPROVAL_STATUS",
							attachRec.getAttribute(Attachment.Table.APPROVAL_STATUS).toString());
					parentTag.addContent(eltNodeAttach);
				}
			}
			DBUtil.close(dbUtil);
		} catch (Exception e) {
			DBUtil.close(dbUtil);
			e.printStackTrace();
		}
		return parentTag;
	}

	public Element getOtherTagAttachements(String folderId, String transferId, String sUserCode) throws Exception {
		String usercode = CurrentESSession.getUserCode();
		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();
		Element eltOther = null;
		Element eltNodeAttach = null;
		try {
			eltOther = new Element("TAG");
			eltOther.setAttribute("id", "-123");
			eltOther.setAttribute("LABEL",
					clsStaticData.transKeyWord("OtherAttachments", "AR",CurrentESSession.getPreferedUserLanguage()));
			eltOther.setAttribute("Parent", "");
			eltOther.setAttribute("type", "OTHER");

			Attachment tag = new Attachment();
			List<Attachment> recByTag = tag.getClassificationAttachements(folderId, transferId, sUserCode);
			for (int j = 0; j < recByTag.size(); j++) {
				Attachment attachRec = new Attachment();
				attachRec = recByTag.get(j);
				if ("4S".equals(attachRec.getStringAttribute("TAG", ""))) {
					continue;
				}
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
						attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) {
					eltNodeAttach = new Element("NODE");
					eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
//					eltNodeAttach.setAttribute("LABEL",
//							attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					eltNodeAttach.setAttribute("LABEL",attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					// eltNodeAttach.setAttribute("LABEL",
					// clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(),
					// CurrentESSession.getPreferedUserLanguage()));
					eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("getDoc",
							docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
					eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					eltNodeAttach.setAttribute("ATTACH_TYPE", "A");
					eltNodeAttach.setAttribute("ATTACH_OWNER",
							attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					eltOther.addContent(eltNodeAttach);
				}
			}
			DBUtil.close(dbUtil);
		} catch (Exception e) {
			e.printStackTrace();
			DBUtil.close(dbUtil);
		}
		return eltOther;
	}

	public Element getOtherTagAttachements(String folderId, String transferId) throws Exception {

		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();
		Element eltOther = null;
		Element eltNodeAttach = null;
		try {
			eltOther = new Element("TAG");
			eltOther.setAttribute("id", "-123");
			eltOther.setAttribute("LABEL",
					clsStaticData.transKeyWord("OtherAttachments", "AR",CurrentESSession.getPreferedUserLanguage()));
			eltOther.setAttribute("Parent", "");
			eltOther.setAttribute("type", "OTHER");

			Attachment tag = new Attachment();
			List<Attachment> recByTag = tag.getClassificationAttachements(folderId, transferId);
			for (int j = 0; j < recByTag.size(); j++) {
				Attachment attachRec = new Attachment();
				attachRec = recByTag.get(j);
				if ("4S".equals(attachRec.getStringAttribute("TAG", ""))) {
					continue;
				}
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
						attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) {
					eltNodeAttach = new Element("NODE");
					eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
					eltNodeAttach.setAttribute("LABEL",
							attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					// eltNodeAttach.setAttribute("LABEL",
					// clsStaticData.transKeyWord(docSrc.getLatestRevision().getDocName(),
					// CurrentESSession.getPreferedUserLanguage()));
					eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("getDoc",
							docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
					eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					eltNodeAttach.setAttribute("ATTACH_TYPE", "A");
					eltNodeAttach.setAttribute("ATTACH_OWNER",
							attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					eltOther.addContent(eltNodeAttach);
				}
			}
			DBUtil.close(dbUtil);
		} catch (Exception e) {
			e.printStackTrace();
			DBUtil.close(dbUtil);
		}
		return eltOther;
	}

	public Element getCorrespondenceTag(String folderId, String transferId) throws Exception {

		Element eltCorres = null;
		DBUtil dbUtil = new DBUtil("CTS");
		String dbname = dbUtil.getDBName();
		try {
			Element eltNodeAttach = null;
			eltCorres = new Element("TAG");
			eltCorres.setAttribute("id", "-1");
			eltCorres.setAttribute("LABEL", clsStaticData.transKeyWord("CorrespondenceAttachments",
					"AR",CurrentESSession.getPreferedUserLanguage()));
			eltCorres.setAttribute("Parent", "");
			eltCorres.setAttribute("type", "CORRESPONDENCE");

			Attachment tag = new Attachment();
			List<Attachment> recByCorres = tag.getCorrespondenceAttachements(folderId);
			for (int j = 0; j < recByCorres.size(); j++) {
				Attachment attachRec = new Attachment();
				attachRec = recByCorres.get(j);
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
						attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) {
					eltNodeAttach = new Element("NODE");
					eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
//					eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(
//							docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage()));
					eltNodeAttach.setAttribute("LABEL",attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("getDoc",
							docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
					eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					eltNodeAttach.setAttribute("ATTACH_TYPE", "C");
					eltNodeAttach.setAttribute("ATTACH_OWNER",
							attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					eltCorres.addContent(eltNodeAttach);
				}
			}
			DBUtil.close(dbUtil);
		} catch (Exception e) {
			DBUtil.close(dbUtil);
			e.printStackTrace();
		}
		return eltCorres;
	}

	public Element getCorrespondenceTag(String folderId, String transferId, String usercode) throws Exception {

		Element eltCorres = null;
		// CTSCService service = (CTSCService)
		// clsStaticData.getService(serviceList.STR_CTSC);
		String dbname = "CTS";
		try {
			Element eltNodeAttach = null;
			eltCorres = new Element("TAG");
			eltCorres.setAttribute("id", "-1");
			eltCorres.setAttribute("LABEL", clsStaticData.transKeyWord("CorrespondenceAttachments",
					"AR",CurrentESSession.getPreferedUserLanguage()));
			eltCorres.setAttribute("Parent", "");
			eltCorres.setAttribute("type", "CORRESPONDENCE");

			Attachment tag = new Attachment();
			List<Attachment> recByCorres = null;
			if (!isDepartmentBelongToPrivateMinistryOffice(usercode)) {
				recByCorres = tag.getCorrespondenceAttachements(folderId, usercode);
			} else {
				recByCorres = getCorrespondenceAttachements(folderId);
			}
			for (int j = 0; j < recByCorres.size(); j++) {
				Attachment attachRec = new Attachment();
				attachRec = recByCorres.get(j);
				ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName,
						attachRec.getAttribute(Attachment.Table.DKEY).toString(), ESDocAPI.RIGHT_VIEW);
				for (ESDocAPI docSrc : srcdocs) {
					eltNodeAttach = new Element("NODE");
					eltNodeAttach.setAttribute("ID", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("NAME", docSrc.getLatestRevision().getDocName());
//					eltNodeAttach.setAttribute("LABEL", clsStaticData.transKeyWord(
//							docSrc.getLatestRevision().getDocName(), CurrentESSession.getPreferedUserLanguage()));
					eltNodeAttach.setAttribute("LABEL",attachRec.getAttribute(Attachment.Table.ATTACH_NAME).toString());
					eltNodeAttach.setAttribute("Path", docSrc.getLatestRevision().getDocPath());
					eltNodeAttach.setAttribute("getDoc",
							docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
					eltNodeAttach.setAttribute("idkey", attachRec.getAttribute(Attachment.Table.DKEY).toString());
					eltNodeAttach.setAttribute("type", "ATTACHEMENT");
					eltNodeAttach.setAttribute("ATTACH_TYPE", "C");
					eltNodeAttach.setAttribute("ATTACH_OWNER",
							attachRec.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
					eltCorres.addContent(eltNodeAttach);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return eltCorres;
	}

	public List<Attachment> getCorrespondenceAttachements(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory(Attachment.class, "CTS_ATTACHMENT");
		String sql = "select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and (" + "TAG"
				+ " = '4S' ) union all select * from CTS_ATTACHMENT where FOLDER_ID = '" + foldId + "' and ("
				+ "ATTACH_TYPE" + " = 'C' ) ";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	public boolean isDepartmentBelongToPrivateMinistryOffice(String usercode) {
		boolean isBelong = false;

		DBUtil db = null;
		ResultSet rs = null;
		String rec_exists = null;
		try {
			db = new DBUtil("dPortal");
			// rs = db.execQuery("select name from csrole where name =
			// '"+usercode+"'");
			String name = "select case when exists (select us.* from  CSUSERROLES us   join  CSUSER  "
					+ "  u  on  u.dkey = us.USERKEY   join  CSROLE  r  on  r.dkey = us.rolekey   where   r.name ='MinistryArchive'   and u.usercode"
					+ "  = '" + usercode + "' ) then 'Y' else 'N' end as rec_exists from dual";
			rs = db.execQuery(name);
			while (rs.next()) {
				rec_exists = rs.getString("rec_exists");
			}

			if (rec_exists.equalsIgnoreCase("Y")) {
				isBelong = true;
			} else {
				isBelong = false;
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return isBelong;
	}
}
