package es.ipadCts.cls.ctsc.objects;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import javax.imageio.ImageIO;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.aspose.cells.WorksheetCollection;
import com.aspose.pdf.Document;
import com.aspose.pdf.PageCollection;
import com.aspose.pdf.PageSize;
import com.aspose.pdf.facades.PdfPageEditor;
import com.aspose.words.ImportFormatMode;
import com.google.gson.JsonObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESSimpleDateFormat;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;
import es.cls.ctsc.objects.AttachementHide;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.FolderTransfer;
import es.cls.data.ctsc.CTSCDao;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.ipadCts.result.ResultVO;

public class Attachment extends ACTSDBObject {
	public static final class Table {
		public static final String TableName = "CTS_ATTACHMENT";
		public static final String DKEY = "DKEY";
		public static final String FOLDERID = "FOLDER_ID";
		public static final String TRANSFERID = "TRANSFER_ID";
		public static final String SERIAL = "SERIAL";
		public static final String CREATION_DATE = "CREATION_DATE";
		public static final String DATEHIJRI = "DATEHIJRI";
		public static final String Source = "Source";
		public static final String PERSON = "PERSON";
		public static final String NOTES = "NOTES";
		public static final String TAG = "TAG";
		public static final String TAG_TYPE = "TAG_TYPE";
		public static final String TEMPLATE_URI = "TEMPLATE_URI";
		public static final String ATTACH_TYPE = "ATTACH_TYPE";
		public static final String ATTACH_OWNER = "ATTACH_OWNER";
		public static final String ATTACH_NAME = "ATTACH_NAME";
		public static final String UPDATABLE = "UPDATABLE";
		// related template
		public static final String DOCUMENT_CATEGORY_ID = "DOCUMENT_CATEGORY_ID";
	}

	public Attachment() throws Exception {
		super(Table.TableName);
	}

	public Attachment(String id) throws Exception {
		super(Table.TableName, id);
	}

	/*
	 * to get the attachement for the classification by fold id and transferId
	 * with no tags
	 */
	public List<Attachment> getClassificationAttachements(String foldId, String transferId) throws Exception {

		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		/*
		 * String sql = "select * from " + Attachment.Table.TableName +
		 * " where " + Attachment.Table.FOLDERID + " = '" + foldId + "' and " +
		 * Attachment.Table.TRANSFERID + " = " + transferId + " and " +
		 * Attachment.Table.TAG + " is null and "+ Attachment.Table.ATTACH_TYPE
		 * + " = 'A' " + " union " + " select * from " +
		 * Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID +
		 * " = '" + foldId + "' and " + Attachment.Table.TAG + " is null and " +
		 * Attachment.Table.TRANSFERID + " is null and "+
		 * Attachment.Table.ATTACH_TYPE + " = 'A' ";
		 */

		String sql = " select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and " + Attachment.Table.TAG + " is null " + " and " + Attachment.Table.ATTACH_TYPE
				+ " = 'A' " + " and ( " + Attachment.Table.TRANSFERID + " is null or " + Attachment.Table.TRANSFERID
				+ " = " + transferId + " ) " + " and " + Attachment.Table.DKEY + " not in (select "
				+ AttachementHide.Table.ATTACHEMENT_ID + " from " + AttachementHide.Table.TableName + " where "
				+ AttachementHide.Table.TRANSFER_ID + " <= " + transferId + " and " + AttachementHide.Table.FOLDER_ID
				+ " = " + foldId + ")";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	public List<Attachment> getAttachementRecByTag(String foldId, String transferId, String tag) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		transferId = transferId.isEmpty() ? "' '" : transferId;
		foldId = foldId.isEmpty() ? "' '" : foldId;

		String sql = " select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and " + Attachment.Table.TAG + " = '" + tag + "' and " + Attachment.Table.ATTACH_TYPE
				+ " = 'A' " + " and ( " + Attachment.Table.TRANSFERID + " is null or " + Attachment.Table.TRANSFERID
				+ " = " + transferId + " ) " + " and " + Attachment.Table.DKEY + " not in (" + "select "
				+ AttachementHide.Table.ATTACHEMENT_ID + " from " + AttachementHide.Table.TableName + " where "
				+ AttachementHide.Table.TRANSFER_ID + " <= " + transferId + " and " + AttachementHide.Table.FOLDER_ID
				+ " = " + foldId + ")";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	// get All not deleted Attachments by folderId only
	// edited by mahmoud abdelsattar
	public List<Attachment> getAttachementByFolderIdOnlyNotDeleted(String transferId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		// String sql = "select * from " + Attachment.Table.TableName + " where
		// " + Attachment.Table.FOLDERID + " = '" + folderId + "'"+ " and
		// "+Attachment.Table.TAG+" <>'99S'" ;
		String sql = "select c.* " + " from " + Attachment.Table.TableName + " c where " + Attachment.Table.FOLDERID
				+ " in (select " + FolderTransfer.Table.FOLDERCODE + " from " + FolderTransfer.Table.TableName
				+ " where " + FolderTransfer.Table.TRASNFERCODE + " = " + transferId + ") and " + Attachment.Table.TAG
				+ " <>'99S' order by dkey desc";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	/* Called Used for the 2 sections Attachement Correspondence and Transfer */
	public List<Attachment> getAttachementRecByTransfer(String foldId, String transfId) throws Exception {

		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and " + Attachment.Table.ATTACH_TYPE + " = 'A' ";
		if (transfId != "") {
			sql = sql + " and " + Attachment.Table.TRANSFERID + " = '" + transfId + "'";
		} else {
			sql = sql + " and " + Attachment.Table.TRANSFERID + " is null ";
		}
		List<Attachment> att = fct.list(sql);
		return att;
	}

	/* Called to get all attachement for specific folderId and transfer id */
	public List<Attachment> getAttachementByFoldId(String foldId, String transfId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and (" + Attachment.Table.TRANSFERID + " is null or " + Attachment.Table.TRANSFERID
				+ " = " + transfId + " ) and " + Attachment.Table.ATTACH_TYPE + " = 'A' ";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	/* Called to get all attachment with template uri */
	public List<Attachment> getTemplateURI(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and " + Attachment.Table.TEMPLATE_URI + " is not null ";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	/*
	 * Called to get all attachement for specific transfer Id and its folder Id
	 * for new transfer Grid
	 */
	public Element getSecurityAttachementByTransferId(String transfId) throws Exception {
		ESSimpleDateFormat sdftime = new ESSimpleDateFormat("HH:mm:ss");
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		AttachementHide AH = new AttachementHide();
		String sql = "select c.* " + " from " + Attachment.Table.TableName + " c where " + Attachment.Table.FOLDERID
				+ " in (select " + FolderTransfer.Table.FOLDERCODE + " from " + FolderTransfer.Table.TableName
				+ " where " + FolderTransfer.Table.TRASNFERCODE + " = " + transfId + ") and ("
				+ Attachment.Table.TRANSFERID + " is null or " + Attachment.Table.TRANSFERID + " = " + transfId
				+ " ) and " + Attachment.Table.ATTACH_TYPE + " = 'A' " + " and " + Attachment.Table.DKEY
				+ " not in (select " + AttachementHide.Table.ATTACHEMENT_ID + " from " + AttachementHide.Table.TableName
				+ " where " + AttachementHide.Table.TRANSFER_ID + " <= " + transfId + " and "
				+ AttachementHide.Table.FOLDER_ID + " = c." + Attachment.Table.FOLDERID + ")";

		List<Attachment> att = fct.list(sql);
		Element eltRoot = new Element("Attachements");
		for (int z = 0; z < att.size(); z++) {
			Element eltAtt = new Element("Attachement");
			Attachment a = att.get(z);
			ESDocAPI api[] = a.getAttachedFiles(); /* one attached file */
			ESDocRevision rev = api[0].getLatestRevision();

			Element elAttId = new Element("attachId");
			elAttId.setText(a.getID());
			eltAtt.addContent(elAttId);

			Element elId = new Element("fileRevId");
			elId.setText(rev.getId());
			eltAtt.addContent(elId);

			Element elName = new Element("fileName");
			elName.setText(rev.getDocName());
			eltAtt.addContent(elName);

			Element elUser = new Element("fileUser");
			elUser.setText(rev.getUser());
			eltAtt.addContent(elUser);

			Element elCreationDate = new Element("fileCreationDate");
			elCreationDate.setText(sdftime.format(rev.getCreationDate()));
			eltAtt.addContent(elCreationDate);

			Element elUri = new Element("fileGetDoc");
			elUri.setText(rev.getURIGETDOCS().toString());
			eltAtt.addContent(elUri);

			Element elPath = new Element("filePath");
			elPath.setText(rev.getDocPath());
			eltAtt.addContent(elPath);

			Element elOwner = new Element("fileOwner");
			elOwner.setText(a.getAttribute(Attachment.Table.ATTACH_OWNER).toString());
			eltAtt.addContent(elOwner);

			Element hidden = new Element("hidden");
			if (AH.checkIfHidden(a.getID())) {
				hidden.setText(rev.getDocPath());
			} else {
				hidden.setText("");
			}
			eltAtt.addContent(hidden);

			eltRoot.addContent(eltAtt);
		}
		return eltRoot;
	}

	/*
	 * to get the attachement for the classification by fold id and transferId
	 * with no tags
	 */
	public List<Attachment> getCorrespondenceAttachements(String foldId) throws Exception {

		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "'";
		List<Attachment> att = fct.list(sql);
		return att;

	}

	public void addFile(String token, String folderId, String name, String documentId, ESDocParams ESdocparams,
			String attachtype, Boolean isTemplate) {
		try {
			// setAttribute(AttachmentTags.Table.ADDED_BY, token);
			// setAttribute(AttachmentTags.Table.PARENT_DKEY,
			// Integer.parseInt(parentFolder));
			setAttribute(Attachment.Table.ATTACH_NAME, name);
			// setAttribute(Attachment.Table.TAG_TYPE, TagType);
			setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));

			setAttribute(Attachment.Table.TAG, folderId);
			setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);

			ESdocparams.getDestURI().toString();
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ documentId + "' and " + Attachment.Table.TAG + " = '" + folderId + "' and "
					+ Attachment.Table.ATTACH_NAME + "='" + name + "'";
			List<Attachment> att = fct.list(sql);
			// mfd - m545
			// List<Attachment> att = CTSCDao.getAttachement(documentId,
			// folderId, name);

			if (att.size() == 0) {
				save();
				attach(ESdocparams);

				if (isTemplate) {
					att = fct.list(sql);
					setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
					save();

				}

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void addFileWithTransferId(String token, String folderId, String name, String documentId,
			ESDocParams ESdocparams, String attachtype, Boolean isTemplate, String transferId) {
		try {
			setAttribute(Attachment.Table.ATTACH_NAME, name);
			setAttribute(Attachment.Table.TRANSFERID, transferId);
			setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
			setAttribute(Attachment.Table.TAG, folderId);
			setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
			ESdocparams.getDestURI().toString();
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ documentId + "' and " + Attachment.Table.TAG + " = '" + folderId + "' and "
					+ Attachment.Table.ATTACH_NAME + "='" + name + "'";
			List<Attachment> att = fct.list(sql);
			if (att.size() == 0) {
				save();
				attach(ESdocparams);
				if (isTemplate) {
					att = fct.list(sql);
					setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
					save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// related template >
	public void addFile(String token, String folderId, String name, String documentId, ESDocParams ESdocparams,
			String attachtype, Boolean isTemplate, String templateId) {
		try {
			String ext = name.substring(name.lastIndexOf("."));
			if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
				name = name.replace(ext, ".pdf");
			}
			setAttribute(Attachment.Table.ATTACH_NAME, name);
			setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
			setAttribute(Attachment.Table.TAG, folderId);
			setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
			setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
			ESdocparams.getDestURI().toString();
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ documentId + "' and " + Attachment.Table.TAG + " = '" + folderId + "' and "
					+ Attachment.Table.ATTACH_NAME + "='" + name + "'";
			List<Attachment> att = fct.list(sql);
			if (att.size() == 0) {
				save();
				attach(ESdocparams);
				if (isTemplate) {
					att = fct.list(sql);
					setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
					save();
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// related template >
	public void addFileforOriginalTransfer(String token, String folderId, String name, String documentId,
			String transferId, ESDocParams ESdocparams, String attachtype, Boolean isTemplate, String templateId) {

		try {
			String ext = name.substring(name.lastIndexOf("."));
			if (ext.equalsIgnoreCase(".doc") || ext.equalsIgnoreCase(".docx")) {
				name = name.replace(ext, ".pdf");
			}

			setAttribute(Attachment.Table.ATTACH_NAME, name);
			setAttribute(Attachment.Table.FOLDERID, Integer.parseInt(documentId));
			setAttribute(Attachment.Table.TRANSFERID, Integer.parseInt(transferId));
			setAttribute(Attachment.Table.TAG, folderId);
			setAttribute(Attachment.Table.ATTACH_TYPE, attachtype);
			setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID, templateId);
			ESdocparams.getDestURI().toString();
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ documentId + "' and " + Attachment.Table.TRANSFERID + " = '" + transferId + "' and "
					+ Attachment.Table.TAG + " = '" + folderId + "' and " + Attachment.Table.ATTACH_NAME + "='" + name
					+ "'";
			List<Attachment> att = fct.list(sql);
			if (att.size() == 0) {
				save();
				attach(ESdocparams);
				if (isTemplate) {
					att = fct.list(sql);
					setAttribute(Attachment.Table.TEMPLATE_URI, att.get(0).getAttachedFiles()[0].getURI());
					save();
				}
			} else {

				Attachment dasd = att.get(0);

				String attachmentId = (String) dasd.getAttribute("DKEY");
				setAttribute(Attachment.Table.DKEY, attachmentId);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	// related template <
	public void reuploadFile(String name, ESDocParams docParams) {

		try {
			ESDocAPI[] docApi = getAttachedFiles();
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			setAttribute(Attachment.Table.ATTACH_NAME, name);
			save();

			docApi[0].lock();
			docApi[0].addRevision(docParams);
			docApi[0].unlock();

		} catch (Exception e) {
			e.printStackTrace();
		}

	}

	public Element saveNewRevisionAndgetNewNode(String fileRelativePath, String getDoc) throws Exception {
		CTSCService service = (CTSCService) clsStaticData.getService(CTSCService.SERVICE_NAME_CTSC);
		String dbname = service.getDBName();

		ESDocAPI api = new ESDocAPI(getDoc);
		ESDocParams edp = new ESDocParams(fileRelativePath);
		api.lock();
		api.addRevision(edp);
		api.unlock();

		Element eltNodeAttach = null;
		ESDocAPI[] srcdocs = ESDocAPI.fromRecord(dbname, Attachment.Table.TableName, api.getRecord().getRecordKey(),
				ESDocAPI.RIGHT_VIEW);

		Element eltRoot = new Element("result");
		for (ESDocAPI docSrc : srcdocs) {
			eltNodeAttach = new Element("NODE");

			Element elId = new Element("ID");
			elId.setText(docSrc.getLatestRevision().getDocPath());
			eltNodeAttach.addContent(elId);

			Element elName = new Element("NAME");
			elName.setText(docSrc.getLatestRevision().getDocName());
			eltNodeAttach.addContent(elName);

			Element elLabel = new Element("LABEL");
			elLabel.setText(docSrc.getLatestRevision().getDocName());
			eltNodeAttach.addContent(elLabel);

			Element elPath = new Element("Path");
			elPath.setText(docSrc.getLatestRevision().getDocPath());
			eltNodeAttach.addContent(elPath);

			Element elGetDoc = new Element("getDoc");
			elGetDoc.setText(docSrc.getLatestRevision().getFileName(ESDoc.FILENAMETYPE_GETDOCS));
			eltNodeAttach.addContent(elGetDoc);

			Element elDkey = new Element("idkey");
			elDkey.setText(api.getRecord().getRecordKey().toString());
			eltNodeAttach.addContent(elDkey);

			Attachment att = new Attachment(api.getRecord().getRecordKey());

			Element elTag = new Element("Tag");
			elTag.setText(att.getStringAttribute(Attachment.Table.TAG, ""));
			eltNodeAttach.addContent(elTag);

			Element elType = new Element("type");
			elType.setText("ATTACHEMENT");
			eltNodeAttach.addContent(elType);

			Element elAttType = new Element("ATTACH_TYPE");
			elAttType.setText(att.getStringAttribute(Attachment.Table.ATTACH_TYPE, ""));
			eltNodeAttach.addContent(elAttType);
		}
		eltRoot.addContent(eltNodeAttach);
		return eltRoot;
	}

	/* Called to get all attachement for only folderId */
	public List<Attachment> getAttachementByFolderIdOnly(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "'";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	// daf
	public List<Attachment> getAttachementForCorrespondences(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " in ("
				+ foldId + ")";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	public Attachment getOriginalMailAttByFolderId(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and " + Attachment.Table.TAG + "='1S'";
		Attachment att = fct.GetObject(sql);

		return att;
	}

	// mfd - get all attachment
	public Attachment getAttByFolderId(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' order by " + Attachment.Table.TAG + " asc";
		Attachment att = (Attachment) fct.GetObject(sql);
		return att;
	}

	public List<Attachment> getAttachementByTAGOnly(String TAG) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.TAG + " = '" + TAG
				+ "'";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	public void prepareToSignature(String folderId, String generateMultiple) throws Exception {
		try {
			new Attachment().restoreAttach(folderId);
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ folderId + "' and " + Attachment.Table.ATTACH_TYPE + " = 'C'";
			List<Attachment> att = fct.list(sql);
			Attachment a = att.get(0);
			ESDocAPI[] docApi = a.getAttachedFiles();
			String getdocs = docApi[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS);
			// mhd - issue m140 ->
			// String fileName = docApi[0].getFile().getName();
			String fileName = docApi[0].getFile().getName().toLowerCase();
			// mhd - issue m140 <-
			String noExtfileName = null;
			TmpFile tmpfile = null;
			JSONObject Jobj = null;
			int Recipients = 1;
			String isMultiple = "";
			// mfd - issue m250 ->
			/*
			 * if(!generateMultiple.equalsIgnoreCase("true") &&
			 * !generateMultiple.equalsIgnoreCase("false")){ Jobj=new
			 * JSONObject(generateMultiple);
			 * Recipients=Jobj.getJSONObject("document").getJSONArray(
			 * "Recipient").length();
			 * isMultiple=Jobj.getString("generateMultiple"); } else{ isMultiple
			 * = generateMultiple; }
			 */
			if (generateMultiple.equalsIgnoreCase("true")) {
				String recipientList = "";
				Correspondence c = new Correspondence(folderId);
				recipientList = c.getAttribute("TARGET").toString();
				String[] recipientArr = recipientList.split(",");
				Recipients = recipientArr.length;
			}
			isMultiple = generateMultiple;
			// mfd - issue m250
			if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".gif")
					|| fileName.endsWith(".bmp") || fileName.endsWith(".png") || fileName
							.endsWith(".tif") /* || fileName.endsWith(".xls") */) {
				/*
				 * mhd - issue m140 -> // Instantiate Document Object
				 * com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
				 * 
				 * // Add a page to pages collection of document
				 * com.aspose.pdf.Page docPage = doc.getPages().add();
				 * BufferedImage originalImage =
				 * ImageIO.read(docApi[0].getFile()); ByteArrayOutputStream baos
				 * = new ByteArrayOutputStream(); ImageIO.write(originalImage,
				 * docApi[0].getLatestRevision().getDocExtension(false), baos);
				 * baos.flush(); InputStream inputStream = new
				 * ByteArrayInputStream(baos.toByteArray()); baos.close();
				 * 
				 * // Set margins so image will fit, etc.
				 * docPage.getPageInfo().getMargin().setBottom(10);
				 * docPage.getPageInfo().getMargin().setTop(10);
				 * docPage.getPageInfo().getMargin().setLeft(10);
				 * docPage.getPageInfo().getMargin().setRight(10);
				 * 
				 * docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 400,
				 * 400)); // Create an image object com.aspose.pdf.Image pdfImg
				 * = new com.aspose.pdf.Image(); // Add the image into
				 * paragraphs collection of the section
				 * docPage.getParagraphs().add(pdfImg); // Set the image file
				 * stream pdfImg.setImageStream(inputStream);
				 * 
				 * noExtfileName =
				 * docApi[0].getLatestRevision().getDocName().substring(0,docApi
				 * [0].getLatestRevision().getDocName().indexOf(".")); tmpfile =
				 * TmpFile.createNew(noExtfileName, ".pdf", true);
				 * 
				 * // Save the Pdf
				 * doc.save(tmpfile.getFileObject().getAbsolutePath());
				 * doc.dispose();
				 */
				com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
				com.aspose.pdf.Image imageDocument = new com.aspose.pdf.Image();
				BufferedImage image = ImageIO.read(new FileInputStream(docApi[0].getFile()));

				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ImageIO.write(image, docApi[0].getLatestRevision().getDocExtension(false), baos);
				baos.flush();
				InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
				baos.close();

				noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				imageDocument.setBufferedImage(image);
				doc = new com.aspose.pdf.Document();
				com.aspose.pdf.Page page = doc.getPages().add();
				PdfPageEditor pEdit = new PdfPageEditor();
				pEdit.bindPdf(doc);
				pEdit.setPageSize(new PageSize(imageDocument.getBufferedImage().getWidth(),
						imageDocument.getBufferedImage().getHeight()));
				page.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 400, 400));
				pEdit.save(tmpfile.getFileObject().getAbsolutePath());
				page.addImage(new FileInputStream(docApi[0].getFile()),
						new com.aspose.pdf.Rectangle(0, 0, imageDocument.getBufferedImage().getWidth() * 1,
								imageDocument.getBufferedImage().getHeight() * 1));

				doc.save(tmpfile.getFileObject().getAbsolutePath());
				doc.dispose();
				// mhd - issue m140 <-
			} else if (fileName.endsWith(".docs") || fileName.endsWith(".docx") || fileName.endsWith(".doc")) {
				com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi[0].getFile().getPath());
				noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				if (isMultiple.equalsIgnoreCase("true")) {
					for (int i = 0; i < Recipients - 1; i++) {
						wordDocument.appendDocument(new com.aspose.words.Document(docApi[0].getFile().getPath()), 0);
					}
				}
				// wordDocument.appendDocument(wordDocument.deepClone(),0);
				wordDocument.save(tmpfile.getFileObject().getPath());
			} else if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) {
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi[0].getFile().getPath());
				noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				excelDocument.save(tmpfile.getFileObject().getPath());
			}

			ESDocParams docParams = new ESDocParams(tmpfile.getFileObject().getPath());
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDocName(noExtfileName + ".pdf");

			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			setAttribute(Attachment.Table.ATTACH_NAME, noExtfileName + ".pdf");
			save();

			docApi[0].lock();
			docApi[0].addRevision(docParams);
			docApi[0].unlock();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// daf
	public void prepareToSignatureForDocs(String folderId, String generateMultiple) throws Exception {
		try {
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ folderId + "' and " + Attachment.Table.ATTACH_TYPE + " = 'C'";
			List<Attachment> att = fct.list(sql);
			Attachment a = att.get(0);
			ESDocAPI[] docApi = a.getAttachedFiles();
			String getdocs = docApi[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS);

			String fileName = docApi[0].getFile().getName();
			String noExtfileName = null;
			TmpFile tmpfile = null;
			JSONObject Jobj = new JSONObject(generateMultiple);
			int Recipients = Jobj.getJSONObject("document").getJSONArray("Recipient").length();
			String isMultiple = Jobj.getString("generateMultiple");

			com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi[0].getFile().getPath());
			noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
					docApi[0].getLatestRevision().getDocName().indexOf("."));
			tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
			if (isMultiple.equalsIgnoreCase("true")) {
				for (int i = 0; i < Recipients - 1; i++) {
					wordDocument.appendDocument(new com.aspose.words.Document(docApi[0].getFile().getPath()), 0);
				}
			}
			// wordDocument.appendDocument(wordDocument.deepClone(),0);
			wordDocument.save(tmpfile.getFileObject().getPath());

			ESDocParams docParams = new ESDocParams(tmpfile.getFileObject().getPath());
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDocName(noExtfileName + ".pdf");

			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			setAttribute(Attachment.Table.ATTACH_NAME, noExtfileName + ".pdf");
			save();

			docApi[0].lock();
			docApi[0].addRevision(docParams);
			docApi[0].unlock();

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public JSONArray getRevisions(String folderId) throws Exception {

		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.DKEY + " = '"
				+ folderId + "'";// and "+Attachment.Table.ATTACH_TYPE+" = 'C'";
		List<Attachment> att = fct.list(sql);
		Attachment a = att.get(0);
		ESDocAPI[] docApi = a.getAttachedFiles();

		String getdocs = docApi[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS);
		String fileName = docApi[0].getFile().getName();

		JSONArray JARR = new JSONArray();
		// ESSimpleDateFormat sdftime = new ESSimpleDateFormat("HH:mm:ss");
		ESDocAPI api = docApi[0];
		List<ESDocRevision> rev = api.getRevisions();
		for (int i = rev.size() - 1; i >= 0; i--) {

			JSONObject eltVersionJSON = new JSONObject();
			ESDocRevision temprev = rev.get(i);

			eltVersionJSON.put("CheckInComment", "Checked In By CTS System Account");
			eltVersionJSON.put("CreatedBy", temprev.getUser());
			eltVersionJSON.put("CreatedDate", temprev.getCreationDate().getTime());
			eltVersionJSON.put("FileName", temprev.getDocName());
			eltVersionJSON.put("FileSize", temprev.getFileSize());
			eltVersionJSON.put("FileUrl", temprev.getDocPath());
			eltVersionJSON.put("ModifiedDate", temprev.getCreationDate().getTime());
			eltVersionJSON.put("VersionLabel", (temprev.getVersion().toString()));
			JARR.put(eltVersionJSON);
		}

		return JARR;
	}

	public Element restoreFileVersion(String folderId, String version) throws Exception {
		Element result = new Element("result");
		// mfd - issue m248
		try {
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.DKEY + " = '"
					+ folderId + "'";// and "+Attachment.Table.ATTACH_TYPE+" =
										// 'C'";
			List<Attachment> att = fct.list(sql);
			Attachment a = att.get(0);
			ESDocAPI[] docApi = a.getAttachedFiles();

			String getdocs = docApi[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS);
			String fileName = docApi[0].getFile().getName();

			// version="1."+String.valueOf((Double.parseDouble(version)-1.0));
			for (ESDocRevision rev : docApi[0].getRevisions()) {
				if (version.equalsIgnoreCase(rev.getVersion().toString())) {
					// mfd - issue m248
					// ESDocParams docParams = new
					// ESDocParams(rev.getDocPath());
					ESDocParams docParams = new ESDocParams(rev.getDocURI().toString());
					docParams.setUser(CurrentESSession.getUserCode());
					// mfd - issue m248
					// docParams.setDocName(rev.getFile().getName());
					docParams.setDocName(rev.getDocName());
					docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
					// mfd - issue m248
					// a.setAttribute(Attachment.Table.ATTACH_NAME,
					// rev.getFile().getName());
					a.setAttribute(Attachment.Table.ATTACH_NAME, rev.getDocName());
					docApi[0].lock();
					docApi[0].addRevision(docParams);
					docApi[0].unlock();
					// mfd - issue m248
					a.save();

				}

			}

			// mfd - issue m248 ->
			// a.save();
		} catch (Exception e) {
			e.printStackTrace();
			result.setText(e.getMessage());
		}
		// mfd - issue m248 <-
		return result;
	}

	public String deleteFileVersion(String folderId, String version) throws Exception {
		String revName = "";

		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.DKEY + " = '"
				+ folderId + "'";// and "+Attachment.Table.ATTACH_TYPE+" = 'C'";
		List<Attachment> att = fct.list(sql);
		Attachment a = att.get(0);
		ESDocAPI[] docApi = a.getAttachedFiles();
		// version="1."+String.valueOf((Double.parseDouble(version)-1.0));
		for (ESDocRevision rev : docApi[0].getRevisions()) {
			if (version.equalsIgnoreCase(rev.getVersion().toString())) {
				revName = rev.getDocName();
				rev.delete(true);
			}

		}

		return revName;
	}

	public Element restoreAttach(String folderId) throws Exception {

		Element result = new Element("result");
		try {
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ folderId + "' and " + Attachment.Table.ATTACH_TYPE + " = 'C'";
			List<Attachment> att = fct.list(sql);
			Attachment a = att.get(0);
			ESDocAPI[] docApi = a.getAttachedFiles();
			String getdocs = docApi[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS);
			String fileName = docApi[0].getFile().getName();

			String resultMessage = clsStaticData.transKeyWord("ThisDocumentIsNotPreparedForSignature",
					CurrentESSession.getPreferedUserLanguage());
			result.setText(resultMessage);

			if (fileName.endsWith(".pdf")) {
				List<ESDocRevision> revArr = docApi[0].getRevisions();
				if (revArr.size() > 1) {
					// mfd - issue m251 ->
					/*
					 * Vector<ESDocRevision> revDoc = new
					 * Vector<ESDocRevision>(); for(int i=0 ; i<revArr.size() ;
					 * i++){
					 * if(revArr.get(i).getFile().getName().contains(".doc")){
					 * revDoc.add(revArr.get(i)); } } result.setText("true");
					 * ESDocRevision prerev = revDoc.get(0);
					 * 
					 * ESDocParams docParams = new
					 * ESDocParams(prerev.getDocPath());
					 * docParams.setUser(CurrentESSession.getUserCode());
					 * docParams.setDocName(prerev.getFile().getName());
					 * docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
					 * a.setAttribute(Attachment.Table.ATTACH_NAME,
					 * prerev.getFile().getName()); docApi[0].lock();
					 * docApi[0].addRevision(docParams); docApi[0].unlock();
					 */
					result.setText("true");
					for (ESDocRevision rev : docApi[0].getRevisions()) {
						if (!rev.getDocName().endsWith(".pdf")) {
							ESDocParams docParams = new ESDocParams(rev.getDocURI().toString());
							docParams.setUser(CurrentESSession.getUserCode());
							docParams.setDocName(rev.getDocName());
							docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
							a.setAttribute(Attachment.Table.ATTACH_NAME, rev.getDocName());
							docApi[0].lock();
							docApi[0].addRevision(docParams);
							docApi[0].unlock();
							a.save();
							break;
						}
					}
					// mfd - issue m251 <-

				} else {
					resultMessage = clsStaticData.transKeyWord("ThisDocumentHasNoEarlierRevisions",
							CurrentESSession.getPreferedUserLanguage());
					result.setText(resultMessage);
				}
			}
			// mfd - issue m251
			// a.save();
		} catch (Exception e) {
			e.printStackTrace();
			result.setText(e.getMessage());
		}
		return result;
	}

	/* Called to get the count of attachments to a specific folderId */
	public String getAttachmentsCount(String transferId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.ATTACH_TYPE
				+ "= 'A' and " + Attachment.Table.FOLDERID + " in (SELECT " + FolderTransfer.Table.FOLDERCODE + " FROM "
				+ FolderTransfer.Table.TableName + " where " + FolderTransfer.Table.TRASNFERCODE + " = " + transferId
				+ ") and ( " + Attachment.Table.TRANSFERID + " is null or " + Attachment.Table.TRANSFERID + " = "
				+ transferId + " ) " + " and " + Attachment.Table.DKEY + " not in (select "
				+ AttachementHide.Table.ATTACHEMENT_ID + " from " + AttachementHide.Table.TableName + " where "
				+ AttachementHide.Table.TRANSFER_ID + " <= " + transferId + ") and " + AttachementHide.Table.FOLDER_ID
				+ " in (SELECT " + FolderTransfer.Table.FOLDERCODE + " FROM " + FolderTransfer.Table.TableName
				+ " where " + FolderTransfer.Table.TRASNFERCODE + " = " + transferId + ")";
		List<Attachment> att = fct.list(sql);
		return String.valueOf(att.size());
	}

	public void generateMulti(String folderId, String target) throws Exception {
		try {
			String arr[] = target.split(",");
			CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
			String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
					+ folderId + "' and " + Attachment.Table.ATTACH_TYPE + " = 'C'";
			List<Attachment> att = fct.list(sql);
			Attachment a = att.get(0);
			ESDocAPI[] docApi = a.getAttachedFiles();
			String getdocs = docApi[0].getFileName(ESDoc.FILENAMETYPE_GETDOCS);

			String fileName = docApi[0].getFile().getName();
			TmpFile tmpfile = null;

			if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".gif")
					|| fileName.endsWith(".bmp") || fileName.endsWith(".png") || fileName.endsWith(".tif")) {
				// Instantiate Document Object
				com.aspose.pdf.Document doc = new com.aspose.pdf.Document();

				// Add a page to pages collection of document
				com.aspose.pdf.Page docPage = doc.getPages().add();
				BufferedImage originalImage = ImageIO.read(docApi[0].getFile());
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ImageIO.write(originalImage, docApi[0].getLatestRevision().getDocExtension(false), baos);
				baos.flush();
				InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
				baos.close();
				// Set margins so image will fit, etc.
				docPage.getPageInfo().getMargin().setBottom(10);
				docPage.getPageInfo().getMargin().setTop(10);
				docPage.getPageInfo().getMargin().setLeft(10);
				docPage.getPageInfo().getMargin().setRight(10);

				docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 400, 400));
				// Create an image object
				com.aspose.pdf.Image pdfImg = new com.aspose.pdf.Image();
				// Add the image into paragraphs collection of the section
				docPage.getParagraphs().add(pdfImg);
				// Set the image file stream
				pdfImg.setImageStream(inputStream);

				String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				if (arr.length > 1) {
					for (int i = 0; i < arr.length - 1; i++) {
						docPage.getParagraphs().add(pdfImg);
					}
				}

				// Save the Pdf
				doc.save(tmpfile.getFileObject().getAbsolutePath());
				doc.dispose();

			} else if (fileName.endsWith(".docs") || fileName.endsWith(".docx") || fileName.endsWith(".doc")) {
				com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi[0].getFile().getPath());
				String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				com.aspose.words.Document doc = wordDocument.deepClone();
				for (int i = 1; i < arr.length; i++) {
					wordDocument.appendDocument(doc, ImportFormatMode.USE_DESTINATION_STYLES);
				}
				wordDocument.save(tmpfile.getFileObject().getPath());
			} else if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls")) {
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi[0].getFile().getPath());
				String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);

				WorksheetCollection ws = excelDocument.getWorksheets();
				int count = ws.getCount();
				for (int i = 1; i < arr.length; i++) {
					for (int j = 0; j < count; j++) {
						ws.add(ws.get(j));
					}
				}
				excelDocument.save(tmpfile.getFileObject().getPath());

			} else if (fileName.endsWith(".pdf")) {
				Document doc = new Document(docApi[0].getFile().getPath());
				Document pdfDoc = new Document(docApi[0].getFile().getPath());
				String noExtfileName = docApi[0].getLatestRevision().getDocName().substring(0,
						docApi[0].getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				PageCollection pdfPages = pdfDoc.getPages();
				for (int i = 1; i < arr.length; i++) {
					doc.getPages().add(pdfPages);
				}
				doc.save(tmpfile.getFileObject().getPath());
			}

			ESDocParams docParams = new ESDocParams(tmpfile.getFileObject().getPath());
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDocName(tmpfile.getFileObject().getName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);

			// ESDocRevision rev = docApi[0].getLatestRevision();
			// rev.moveDown();
			// rev.get

			docApi[0].lock();
			docApi[0].addRevision(docParams);
			docApi[0].unlock();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// daf
	public List<Attachment> getCurrentUserAttachementsByFolderId(String foldId) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and " + Attachment.Table.PERSON + " = '" + CurrentESSession.getUserCode() + "'";
		List<Attachment> att = fct.list(sql);
		return att;
	}

	// daf
	public List<Attachment> getTransferAttachements(String documentId, String ids) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " in ("
				+ documentId + ") ";
		if (!ids.equalsIgnoreCase("")) {
			sql += " and " + Attachment.Table.DKEY + " not in (" + ids + ")";
		}

		List<Attachment> att = fct.list(sql);
		return att;
	}

	// daf
	public static boolean checkUpdatable(Attachment attachment) throws Exception {
		boolean updatable = true;
		String result = attachment.getStringAttribute(Attachment.Table.UPDATABLE, "");
		if (result.equalsIgnoreCase("false")) {
			updatable = false;
		}

		return updatable;
	}

	public List<Attachment> getattachmentByFileID(String fileId, String foldId, String fileName) throws Exception {
		CTSObjectsFactory<Attachment> fct = new CTSObjectsFactory<>(Attachment.class, Attachment.Table.TableName);
		String sql = "select * from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID + " = '"
				+ foldId + "' and DKEY = " + fileId + " and attach_name = '" + fileName + "'";
		List<Attachment> att = fct.list(sql);
		return att;
	}
	
}
