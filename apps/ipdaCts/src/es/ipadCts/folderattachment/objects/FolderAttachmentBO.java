package es.ipadCts.folderattachment.objects;

import java.awt.image.BufferedImage;
import es.ipadCts.cls.ctsc.objects.Attachment;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.codehaus.jettison.json.JSONObject;
import org.jdom.Element;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.doc.ipad.ESDocAPI;
//import es.cls.ctsc.objects.AttachmentTags;
import es.ipadCts.ctsObjects.objects.AttachmentTags;
import es.cls.pool.TmpFile;
import es.ipadCts.annotations.objects.Highlight;
import es.ipadCts.attachment.attachmentBO.ApproveDocument;
import es.ipadCts.attachment.attachmentBO.AttachmentVO;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.cls.ctsc.objects.Attachment;
import es.ipadCts.result.ResultVO;
import es.ipadCts.testClass.TestClass;
import sun.misc.BASE64Decoder;

public class FolderAttachmentBO extends BaseAction {
	public List getFolderAttachment(String sUserCode, String correspondenceId, String folderName, String folderId,
			HttpServletRequest request, String language) throws Exception {
		List<Map<String, Object>> childrenAttachmentsList = new ArrayList<Map<String, Object>>();
		AttachmentTags attTag = new AttachmentTags();
		try {
			CurrentESSession.setAttribute("language1", language.toUpperCase());
			Element eltRoot = attTag.getJDOMTagStructure(correspondenceId, null);
			Element eltOther = attTag.getOtherTagAttachements(correspondenceId, null);
			Element eltCorres = attTag.getCorrespondenceTag(correspondenceId, null, sUserCode);

			eltRoot.addContent(eltOther);
			eltRoot.addContent(0, eltCorres);
			String xml = ESATools.jdomToXmlString(eltRoot, true);
			List<Element> childrenElement = new ArrayList<Element>();

			Map<String, Object> childrenAttachmentsMap = null;
			String parentNodeName = null;
			String parentId = null;
			Element tmpElement = null;
			Map annotHash = null;
			ESDocAPI doc = null;
			List tmpList = new ArrayList();
			AttachmentStatus attachmentStatus = null;
			boolean isReadOnly = Boolean.FALSE;

			List<Element> eltTree = getXMLElements(xml, "TAG");

			for (int i = 0; i < eltTree.size(); i++) {
				childrenAttachmentsMap = new HashMap<String, Object>();
				parentNodeName = eltTree.get(i).getAttribute("LABEL").getValue();
				parentId = eltTree.get(i).getAttribute("id").getValue();
				annotHash = new HashMap();
				if (!clsStaticData.transKeyWord(parentNodeName, language.toUpperCase()).equalsIgnoreCase(folderName)
						|| !parentId.equalsIgnoreCase(folderId)) {
					continue;
				}
				tmpList = eltTree.get(i).getChildren("NODE");
				if (tmpList.size() > 0) {
					childrenElement = eltTree.get(i).getChildren("NODE");
					for (int j = 0; j < childrenElement.size(); j++) {
						annotHash = new HashMap();
						// childrenAttachmentsMap = new HashMap<String,
						// Object>();
						tmpElement = childrenElement.get(j);
						doc = new ESDocAPI(tmpElement.getAttribute("getDoc").getValue());
						childrenAttachmentsMap.put("AttachmentId",
								Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));
						childrenAttachmentsMap.put("ThumbnailURL", null);

						getAttachments(doc, childrenAttachmentsMap, request, correspondenceId,
								Integer.parseInt(tmpElement.getAttribute("idkey").getValue()), annotHash, sUserCode);

						// getAttachments(doc, childrenAttachmentsMap, request);
						// getAnnotations(annotHash, correspondenceId, request,
						// Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));

						childrenAttachmentsMap.put("Annotations", annotHash);
						childrenAttachmentsList.add(childrenAttachmentsMap);
					}
				}
				tmpList = new ArrayList<>();
				childrenElement = new ArrayList<Element>();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return childrenAttachmentsList;
	}

	// added by mahmoud abdelsattar  new modify
	public List<Map<String, Object>> getFolderAttachments(String sUserCode, String correspondenceId, String transferId,
			String folderName, String folderId, HttpServletRequest request, String language,String inboxId) throws Exception {
		List<Map<String, Object>> folderList = new ArrayList<Map<String, Object>>();
		Map<String, Object> folderHash = new HashMap<String, Object>();
		AttachmentTags attTag = new AttachmentTags();
		DBUtil dbUtil = null;
		String sql = null;
		ResultSet resSet = null;
		AttachmentVO attachmentVO = new AttachmentVO();
		int att = 0;

		Gson gson = new GsonBuilder().disableHtmlEscaping().create();
		try {
			CurrentESSession.setAttribute("language1", language.toUpperCase());
			Element eltRoot = attTag.getJDOMTagStructure(correspondenceId, transferId);
			// Element eltOther =
			// attTag.getOtherTagAttachements(correspondenceId, null);
			// Element eltCorres = attTag.getCorrespondenceTag(correspondenceId,
			// null,sUserCode);

			// eltRoot.addContent(eltOther);
			// eltRoot.addContent(0, eltCorres);
			String xml = ESATools.jdomToXmlString(eltRoot, true);
			List<Element> childrenElement = new ArrayList<Element>();
			List childrenAttachmentsList = new ArrayList();
			List InnerFolders = new ArrayList();
			// Map childrenAttachmentsMap = new HashMap<String, Object>();
			String parentNodeName = null;
			String parentId = null;
			Element tmpElement = null;
			ESDocAPI doc = null;
			List tmpList = new ArrayList();
			List<Element> eltTree = getXMLElements(xml, "TAG");
			String tmpUrl = null;
			String fileName = null;
			// annotations objects
			Map annotHash = new HashMap();

			for (int i = 0; i < eltTree.size(); i++) {
				parentId = eltTree.get(i).getAttribute("id").getValue();
				parentNodeName = eltTree.get(i).getAttribute("LABEL").getValue();
				childrenAttachmentsList = new ArrayList<>();
				GetAttachmentBO attBO = new GetAttachmentBO();
				List<Element> childTree = eltTree.get(i).getChildren("TAG");
				if ( !parentId.equalsIgnoreCase(folderId)) {
						for (int k = 0; k < childTree.size(); k++){
							Element res=recursiveSearch(folderId,folderName,language,childTree.get(k));
							if (res != null){
								eltTree = childTree;
								i = -1;
								break;
							}
						}
					continue;
				}
				tmpList = eltTree.get(i).getChildren("NODE");
				if (tmpList.size() > 0) {
					childrenElement = eltTree.get(i).getChildren("NODE");
					for (int j = 0; j < childrenElement.size(); j++) {
						annotHash = new HashMap();
						attachmentVO = new AttachmentVO();
						// childrenAttachmentsList = new ArrayList<>();
						tmpElement = childrenElement.get(j);
						String ssss = ESATools.jdomToXmlString(tmpElement, true);
						doc = new ESDocAPI(tmpElement.getAttribute("getDoc").getValue());
						// getAnnotations(annotHash,folderId,transferId);
						attachmentVO.setAttachmentId(Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));
						attachmentVO.setDocId(Integer.parseInt(correspondenceId));

						Boolean showApproveButton=false;
						String SERIAL=tmpElement.getAttribute("SERIAL").getValue();
						String APPROVAL_STATUS=tmpElement.getAttribute("APPROVAL_STATUS").getValue();
						if(inboxId!=null && !inboxId.isEmpty() && !inboxId.equals("10") && !inboxId.equals("11") && SERIAL!=null && !SERIAL.isEmpty() && (APPROVAL_STATUS==null || APPROVAL_STATUS.isEmpty() || (APPROVAL_STATUS !=null && APPROVAL_STATUS.equals("false")))){
							//Approval Required
						DBUtil db = null;
						try {
							db = new DBUtil("CTS");
							
							JSONObject objj=  ApproveDocument.checkApprovePermission(correspondenceId ,tmpElement.getAttribute("idkey").getValue(),db );
							 String hasPermissionS=(String) objj.get("hasPermission");
                      if(hasPermissionS.equals("true")){
                    	  showApproveButton=true;
                         }
						} catch (Exception e) {
							e.printStackTrace();
						} finally {
							DBUtil.close(db);
						}
						}
						attachmentVO.setShowApproveButton(showApproveButton);
						attachmentVO.setCsDocId(Integer.parseInt(doc.getId()));
						
						fileName = tmpElement.getAttribute("LABEL").getValue();

						attBO.getAttachments(doc, attachmentVO, request, annotHash, correspondenceId,
								Integer.parseInt(tmpElement.getAttribute("idkey").getValue()), sUserCode);
						// getAnnotations(annotHash, folderId, request,
						// fileName,
						// Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));

						// attachmentVO.setAnnotations(annotHash);
						attachmentVO.setAnnotations(gson.toJson(annotHash)); // static
						attachmentVO.setFileName(tmpElement.getAttribute("LABEL").getValue());
						attachmentVO.setIsOriginalMail(
								parentNodeName.equals("البريد الأصلي") || parentNodeName.equals("Original Mail")
										? Boolean.TRUE : Boolean.FALSE);
						attachmentVO.setServerFileInfo(null); // static
						attachmentVO.setFolderId(correspondenceId);
						attachmentVO.setTransferId(transferId);
						// attachmentVO.setFileSize("82KB");
						childrenAttachmentsList.add(attachmentVO);

						attachmentVO = new AttachmentVO();
						tmpElement = null;
					}

					folderHash.put("Attachments", childrenAttachmentsList);

				} 
				List<Element> childrenElements = eltTree.get(i).getChildren("TAG");
				List<Map<String, Object>> innerFolders = new ArrayList<Map<String, Object>>();
				if (childrenElements.size() > 0) {
					innerFolders = attBO.addChilds(folderHash, eltTree.get(i), childrenElements, sUserCode, request,
							correspondenceId, transferId, language);
				} else {
					folderHash.put("InnerFolders", innerFolders);
				}
				folderHash.put("Id", eltTree.get(i).getAttribute("id").getValue() + "");
				folderHash.put("Name", clsStaticData.transKeyWord(parentNodeName, language.toUpperCase()));
				folderHash.put("TransferId", transferId);
				folderHash.put("Attachments", childrenAttachmentsList);
				folderList.add(folderHash);
				folderHash = new HashMap<String, Object>();

				tmpList = new ArrayList<>();
				childrenElement = new ArrayList<Element>();
			}
			sql = "select count(*) as numb from " + Attachment.Table.TableName + " where " + Attachment.Table.FOLDERID
					+ " = " + correspondenceId;
			dbUtil = new DBUtil("CTS");
			resSet = dbUtil.execQuery(sql);

			while (resSet.next()) {
				att = resSet.getInt("numb");
			}

			if (att == 0) {
				AttachmentVO emptyAttachmentVO = new AttachmentVO();
				List emptyList = new ArrayList();

				emptyAttachmentVO.setStatus(AttachmentStatus.NOTSUPPORTED.ordinal());
				emptyAttachmentVO.setAttachmentId(70105);
				emptyAttachmentVO.setServerFileInfo(null);
				emptyAttachmentVO.setIsOriginalMail(false);
				emptyAttachmentVO.setDocId(4117);
				emptyAttachmentVO.setFileName("empty.pdf");
				emptyAttachmentVO.setAnnotations("{}");
				emptyAttachmentVO.setFolderId(null);
				emptyAttachmentVO.setTransferId(null);
				emptyAttachmentVO.setFileSize("82KB");
				emptyAttachmentVO.setCsDocId(23);
				emptyAttachmentVO.setShowApproveButton(false);
				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(clsStaticData.getContextPath()
						+ "/apps/ipdaCts/images/ipad/" + language.toLowerCase() + ".pdf");
				TmpFile tmpfile = TmpFile.createNew("noAttach", ".pdf", true);

				pdfDocument.save(tmpfile.getFileObject().getPath());
				GetAttachmentBO attBO = new GetAttachmentBO();
				attBO.createUrl(tmpfile, request, emptyAttachmentVO, sUserCode);

				emptyList.add(emptyAttachmentVO);

				folderHash.put("Attachments", emptyList);
				folderHash.put("Id", "10284");
				folderHash.put("Name", "Empty");
				folderHash.put("TransferId", null);

				folderList.add(folderHash);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(resSet);
			DBUtil.close(dbUtil);
		}
		return folderList;
	}
	
	//changed by mahmoud abdelsattar for new IPAD
	private Element recursiveSearch(String folderId, String folderName, String language,Element tag){
		String childName = tag.getAttribute("LABEL").getValue();
		String childId =  tag.getAttribute("id").getValue();
	    if (clsStaticData.transKeyWord(childName, language.toUpperCase()).equalsIgnoreCase(folderName)
				&& childId.equalsIgnoreCase(folderId))
	        return tag;
	    List<Element> children = tag.getChildren("TAG"); 
	    Element res = null;
	    for (int i = 0; res == null && i < children.size(); i++) {         
	        res = recursiveSearch(folderId,folderName,language, children.get(i));
	    }
	    return res;
	 }

	//changed by mahmoud abdelsattar for new IPAD
	public List<Map<String, Object>> getVailableFolders(String sUserCode, String correspondenceId, String transferId,
			HttpServletRequest request, String language) throws Exception {
		List<Map<String, Object>> folderList = new ArrayList<Map<String, Object>>();
		Map<String, Object> folderHash = new HashMap<String, Object>();
		AttachmentTags attTag = new AttachmentTags();
		CurrentESSession.setAttribute("language1", language.toUpperCase());
		Element eltRoot = attTag.getJDOMTagStructure(correspondenceId, null);
		String xml = ESATools.jdomToXmlString(eltRoot, true);
		List<Element> childFolders = new ArrayList<Element>();
		List childrenAttachmentsList = new ArrayList();
		// Map childrenAttachmentsMap = new HashMap<String, Object>();
		String parentNodeName = null;
		String parentId = null;
		ESDocAPI doc = null;
		List<Element> eltTree = getXMLElements(xml, "TAG");
		for (int i = 0; i < eltTree.size(); i++) {
			parentId = eltTree.get(i).getAttribute("id").getValue();
			childrenAttachmentsList = new ArrayList<>();
			parentNodeName = eltTree.get(i).getAttribute("LABEL").getValue();
			folderHash.put("folderId", parentId);
			folderHash.put("folderName", parentNodeName);
			folderList.add(folderHash);
			folderHash = new HashMap<String, Object>();
			childFolders = eltTree.get(i).getChildren("TAG");
			addChildFolders(folderList, childFolders);
		}

		return folderList;
	}

	//changed by mahmoud abdelsattar for new IPAD
	private void addChildFolders(List<Map<String, Object>> folderList, List<Element> childElements) {
		for (int i = 0; i < childElements.size(); i++) {
			String childId = childElements.get(i).getAttribute("id").getValue();
			String childName = childElements.get(i).getAttribute("LABEL").getValue();
			Map<String, Object> childFolder = new HashMap<String, Object>();
			childFolder.put("folderId", childId);
			childFolder.put("folderName", childName);
			folderList.add(childFolder);
			childElements = childElements.get(i).getChildren("TAG");
			if (childElements != null && childElements.size() > 0)
				addChildFolders(folderList, childElements);
		}
	}

	// public void getAttachments(ESDocAPI docApi, Map <String,Object>
	// folderAttachmentHash, HttpServletRequest request)
	public void getAttachments(ESDocAPI docApi, Map<String, Object> folderAttachmentHash, HttpServletRequest request,
			String correspondenceId, int attachmentId, Map annotHash, String sUserCode) {
		String fileName;
		TmpFile tmpfile = null;
		String noExtfileName = null;
		String url = "";
		try {
			// getdocs = docApi.getFileName(ESDocAPI.FILENAMETYPE_GETDOCS);
			fileName = docApi.getFile().getName();
			folderAttachmentHash.put("FileName", fileName);
			if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")
					|| fileName.toLowerCase().endsWith(".gif") || fileName.toLowerCase().endsWith(".bmp")
					|| fileName.toLowerCase().endsWith(".png") || fileName.toLowerCase().endsWith(
							".tiff") /* || fileName.endsWith(".xls") */) {
				// Instantiate Document Object
				com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
				// Add a page to pages collection of document
				com.aspose.pdf.Page docPage = doc.getPages().add();
				BufferedImage originalImage = ImageIO.read(docApi.getFile());
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ImageIO.write(originalImage, docApi.getLatestRevision().getDocExtension(false), baos);
				baos.flush();
				InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
				baos.close();
				// Set margins so image will fit, etc.
				docPage.getPageInfo().getMargin().setBottom(10);
				docPage.getPageInfo().getMargin().setTop(10);
				docPage.getPageInfo().getMargin().setLeft(10);
				docPage.getPageInfo().getMargin().setRight(10);
				docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 2560, 1600));
				// Create an image object
				com.aspose.pdf.Image pdfImg = new com.aspose.pdf.Image();
				// Add the image into paragraphs collection of the section
				docPage.getParagraphs().add(pdfImg);
				// Set the image file stream
				pdfImg.setImageStream(inputStream);
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				folderAttachmentHash.put("Status", AttachmentStatus.NOTPDF.ordinal());
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				// Save the Pdf
				doc.save(tmpfile.getFileObject().getAbsolutePath());
				doc.dispose();
			} else if (fileName.toLowerCase().endsWith(".docs") || fileName.toLowerCase().endsWith(".docx")
					|| fileName.toLowerCase().endsWith(".doc")) {
				com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				folderAttachmentHash.put("Status", AttachmentStatus.NOTPDF.ordinal());
				wordDocument.save(tmpfile.getFileObject().getPath());
				// // Save the Pdf
				// createUrl(tmpfile,request,folderAttachmentHash);
			} else if (fileName.toLowerCase().endsWith(".xlsx")) {
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				folderAttachmentHash.put("Status", AttachmentStatus.NOTPDF.ordinal());
				excelDocument.save(tmpfile.getFileObject().getPath());
				// // Save the Pdf
				// createUrl(tmpfile,request,folderAttachmentHash);
			} else if (fileName.toLowerCase().endsWith(".pdf")) {
				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,
						docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				folderAttachmentHash.put("Status", AttachmentStatus.ALL.ordinal());
				pdfDocument.save(tmpfile.getFileObject().getPath());
				// createUrl(tmpfile,request,folderAttachmentHash);
			} else {
				folderAttachmentHash.put("Status", AttachmentStatus.NOTSUPPORTED.ordinal());
			}
			createUrl(tmpfile, request, folderAttachmentHash);
			TestClass.filePath.put(sUserCode, tmpfile.getFileObject().getAbsolutePath());
			GetAttachmentBO getAttachmentBO = new GetAttachmentBO();
			annotHash.putAll(getAttachmentBO.getAnnotations(correspondenceId, request, noExtfileName, attachmentId,
					tmpfile.getFileObject().getAbsolutePath(), sUserCode));
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void createUrl(TmpFile tmpfile, HttpServletRequest request, Map<String, Object> folderAttachmentHash)
			throws UnknownHostException {
		String ip = "";
		String tmpUrl = "";
		int port;
		String ctxtPath;
		ip = InetAddress.getLocalHost().getHostAddress();
		port = request.getServerPort();
		ctxtPath = request.getContextPath();
		tmpUrl = "http://" + ip + ":" + port + "" + ctxtPath + "/tmp/" + tmpfile.getFileObject().getName();
		folderAttachmentHash.put("URL", tmpUrl);
	}

	private void getAnnotations(Map annotHash, String folderId, HttpServletRequest request, int attachmentId)
			throws SQLException, Exception
	// private void getAnnotations(Map annotHash,String folderId,String
	// transferId) throws SQLException, Exception
	{
		Highlight tmpHigh = new Highlight();
		List listHigh = new ArrayList();
		DBUtil db = null;
		String sql = "";
		ResultSet rs = null;
		String userName = null;
		String userId = null;
		Map destinationMap = null;
		List ctsAttachDkey = new ArrayList();
		List csdocsDkey = new ArrayList();
		String type = null;

		List Notes = new ArrayList();
		List Highlights = new ArrayList();
		List Signatures = new ArrayList();

		Map notesMap = new HashMap();
		Map imagesMap = new HashMap();
		Map highlightsMap = new HashMap();
		Map signatureMap = new HashMap();
		try {
			db = new DBUtil();
			// sql = "select dkey from CTS."+Attachment.Table.TableName +" where
			// "+Attachment.Table.FOLDERID+" = "+folderId;

			// rs = db.execQuery(sql);
			// while (rs != null && rs.next())
			// {
			// annotHash.put("", value);
			// ctsAttachDkey.add(rs.getString("dkey"));
			// }
			// for(int i =0;i<ctsAttachDkey.size();i++)
			// {
			// db = new DBUtil();
			sql = "select dkey from csdocs where recordkey = " + attachmentId + " and current_version = 'true'";
			rs = db.execQuery(sql);

			// db.close();
			while (rs != null && rs.next()) {
				csdocsDkey.add(rs.getString("dkey"));
			}
			// db = new DBUtil();
			for (int j = 0; j < csdocsDkey.size(); j++) {

				highlightsMap = new HashMap();
				Highlights = new ArrayList();
				Notes = new ArrayList();
				notesMap = new HashMap();
				imagesMap = new HashMap();
				sql = "select * from CSVIEWER_ANNOTS where DOCURI like '%" + csdocsDkey.get(j) + "'";

				rs = db.execQuery(sql);
				while (rs != null && rs.next()) {
					highlightsMap = new HashMap<>();
					notesMap = new HashMap<>();
					type = rs.getString("type");
					if (type.equals("highlight")) {
						highlightsMap.put("AnnotationId", Integer.parseInt(rs.getString("dkey")));
						highlightsMap.put("AttachmentId", attachmentId);
						highlightsMap.put("Height", rs.getString("Height"));
						highlightsMap.put("Page", Integer.parseInt(rs.getString("Page")));
						highlightsMap.put("X", rs.getString("POSX"));
						highlightsMap.put("Y", rs.getString("POSY"));
						highlightsMap.put("Width", rs.getString("Width"));
						highlightsMap.put("Z", rs.getString("zindex"));
						highlightsMap.put("W", 0);
						highlightsMap.put("Status", 0);

						Highlights.add(highlightsMap);
					} else if (type.equals("text")) {
						notesMap.put("AnnotationId", Integer.parseInt(rs.getString("dkey")));
						notesMap.put("AttachmentId", attachmentId);
						notesMap.put("Height", rs.getString("Height"));
						notesMap.put("Page", Integer.parseInt(rs.getString("Page")));
						notesMap.put("X", rs.getString("POSX"));
						notesMap.put("Y", rs.getString("POSY"));
						notesMap.put("Width", rs.getString("Width"));
						notesMap.put("Z", rs.getString("zindex"));
						notesMap.put("W", 0);
						notesMap.put("Status", 0);
						getNotesText(notesMap, rs.getString("annotation_data"));
						Notes.add(notesMap);

					} else if (type.equals("handDraw")) {
						imagesMap.put("AnnotationId", rs.getString("dkey"));
						imagesMap.put("AttachmentId", attachmentId);
						imagesMap.put("Height", rs.getString("Height"));
						imagesMap.put("Page", rs.getString("Page"));
						imagesMap.put("X", rs.getString("POSX"));
						imagesMap.put("Y", rs.getString("POSY"));
						imagesMap.put("Width", rs.getString("Width"));
						imagesMap.put("Z", rs.getString("zindex"));
						getImageInfo(imagesMap, rs.getString("annotation_data"), request);
					}
				}
			}
			// db.close();
			// }
			annotHash.put("Highlights", Highlights);
			annotHash.put("Notes", Notes);
			annotHash.put("Signatures", null);
			annotHash.put("PageInfo", null);
		} catch (SQLException e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}

	private void getImageInfo(Map imagesMap, String string, HttpServletRequest request) {
		String encodedImage = null;
		try {
			List<Element> eltTree = getXMLElements(string, "image");
			for (int z = 0; z < eltTree.size(); z++) {
				encodedImage = eltTree.get(z).getValue();
				decodeToImage(encodedImage, imagesMap, request);

			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private String decodeToImage(String fileContent, Map imagesMap, HttpServletRequest request) {

		BufferedImage image = null;
		TmpFile tmpfile = null;
		String relativePath = null;
		String fileNameNoExt = null;
		String extFile = null;
		String signatures = null;
		BASE64Decoder dec = new BASE64Decoder();
		try {
			tmpfile = TmpFile.createNew("test", "png", true);
			relativePath = "tmp" + File.separator + tmpfile.getBaseName();
			FileOutputStream fo = new FileOutputStream(tmpfile.getPathName());
			fo.write(dec.decodeBuffer(fileContent));
			signatures = relativePath;
			fo.close();
			createUrl(tmpfile, request, imagesMap);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return signatures;

	}

	private void getNotesText(Map notesMap, String string) {
		try {
			List<Element> eltTree = getXMLElements(string, "text");
			for (int z = 0; z < eltTree.size(); z++) {
				notesMap.put("Text", eltTree.get(z).getValue());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	//changed by mahmoud abdelsattar for new IPAD
	public List<Map<String, Object>> getFolderAttachmentNotDeleted(String transferId, HttpServletRequest request,
			String language) throws Exception {

		List<Map<String, Object>> childrenAttachmentsList = new ArrayList<Map<String, Object>>();
		Map<String, Object> childrenAttachmentsMap = null;
		List<Attachment> folderNotDeletedAttachments = null;
		Attachment attachments = new Attachment();

		try {
			// CurrentESSession.setAttribute("language1",
			// language.toUpperCase());
			folderNotDeletedAttachments = attachments.getAttachementByFolderIdOnlyNotDeleted(transferId);
			for (int i = 0; i < folderNotDeletedAttachments.size(); i++) {
				childrenAttachmentsMap = new HashMap<String, Object>();
				childrenAttachmentsMap.put("attachmentId", folderNotDeletedAttachments.get(i).getAttribute("DKEY"));
				childrenAttachmentsMap.put("attachmentName",
						folderNotDeletedAttachments.get(i).getAttribute("ATTACH_NAME"));
				childrenAttachmentsList.add(childrenAttachmentsMap);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return childrenAttachmentsList;
	}
	//changed by mahmoud abdelsattar for new IPAD
	//new modify
	public ResultVO changeAttachmentFolder(int attachmentId, String tagId) throws SQLException {
		ResultVO resVO = new ResultVO();
		DBUtil dbUtil = new DBUtil("CTS");
		PreparedStatement prests = null;
		try {
			String str = "UPDATE CTS_ATTACHMENT SET TAG = ? where dkey = ?";
			prests = dbUtil.getConnection().prepareStatement(str);
			prests.setString(1, tagId);
			prests.setString(2, String.valueOf(attachmentId));
			prests.executeUpdate();
		} catch (Exception e) {
			resVO.setErrorMessage(
					"\u062D\u062F\u062B \u062E\u0637\u0623 \u0623\u062B\u0646\u0627\u0621 \u062A\u0646\u0641\u064A\u0630 \u062C\u0645\u0644\u0629 \u0627\u0644\u062A\u062D\u062F\u064A\u062B");
			resVO.setStatus(2);
		}
		finally{
			prests.close();
			dbUtil.close();
		}
		resVO.setStatus(1);
		resVO.setErrorMessage("");
		return resVO;
	}
}
