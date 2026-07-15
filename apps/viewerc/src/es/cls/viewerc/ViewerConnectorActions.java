package es.cls.viewerc;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Map.Entry;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.swing.ImageIcon;

import org.apache.axiom.util.base64.Base64Utils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang.StringUtils;
//import org.imgscalr.Scalr;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import com.sun.syndication.feed.rss.Guid;

import es.cls.ais.AisService;
import es.cls.ais.universalviewer.annotation.AnnotationDBStore;
import es.cls.ais.universalviewer.annotation.GenericAnnotation;
import es.cls.ais.universalviewer.annotation.GenericAnnotation.AnnotRights;
import es.cls.ais.universalviewer.annotation.IAnnotation;
import es.cls.ais.universalviewer.cache.FileInfo;
import es.cls.ais.universalviewer.cache.Page;
import es.cls.ais.universalviewer.cache.ViewerFile;
import es.cls.ais.universalviewer.conversion.IFileConverter;
import es.cls.ais.universalviewer.conversion.impl.PDFAsposeConverter;
import es.cls.ais.universalviewer.conversion.impl.WordAsposeConverter;
import es.cls.ais.universalviewer.signature.SignatureDBObj;
import es.cls.ais.universalviewer.signature.SignatureDBStore;
import es.cls.bam.bamTools;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.transaction.RecordSet.Record;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.url.Url;
import es.cls.coreext.dispatcher.BaseDispatcher;
import es.cls.coreext.ocr.IOcr.OcrLang;
//import es.cls.coreext.ocr.impl.Tesseract;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.srv.core.ESServlet;
//import net.sourceforge.tess4j.TessAPI;
//import es.cls.ocr.impl.TesseractOCR;
import net.sourceforge.tess4j.Tesseract;

public class ViewerConnectorActions extends BaseDispatcher {

	private final String SIGNCERTIFICATE_TABLE_NAME = "CSSIGN";
	private int count = 0;

	private Tesseract tesseract;
	public static final String CONFIG_DATA_PATH = "tesseract.dataPath";
	
	protected boolean getParamB(String sParamName, boolean bDefaultValue) {
		boolean bReturn = bDefaultValue;
		if (params != null) {
			String val = params.getParam(sParamName);
			if (val != null && !val.isEmpty()) {
				bReturn = val.equalsIgnoreCase(String.valueOf(true));
			}
		}
		return bReturn;
	}
	
	protected String getParamS(String sParamName, String sDefaultValue) {
		String sReturn = null;

		sReturn = params.getParam(sParamName);

		if (sReturn == null || sReturn.isEmpty()) {
			sReturn = sDefaultValue;
		}
		return sReturn;
	}

	public void cmd_getpage() throws Exception {
		String fileuri = getParamS("docId", "");
		ESDocAPI doc = new ESDocAPI(fileuri);
		fileuri = doc.getLatestRevision().getURIGETDOCS().toString();
		int pageCount = Integer.parseInt(getParamS("pagesCount", ""));
		boolean annotation = getParamB("withAnnotations", true);

		String pageInd = getParamS("pageIndex", "-1");
		int pageIndex = Integer.valueOf(pageInd);
		JSONObject jsonRet = new JSONObject();

		try {
			ViewerFile cache = new ViewerFile(fileuri);
			FileInfo info = cache.getFileinfo();
			Page page = info.getPage(pageIndex);

			// reading from cache
			if (page != null) {
				Vector<IAnnotation> annotations = cache.getPageAnnotations(pageIndex);
				JSONArray jsonAnnotations = new JSONArray();
				for (int i = 0; i < annotations.size(); i++) {
					IAnnotation annot = annotations.get(i);
					JSONObject jsonAnnot = getPageAnnots(annot, cache.getID(), fileuri);
					jsonAnnotations.put(jsonAnnot);
				}
				jsonRet = viewerFilePage(page.getThumbnailpath(), page.getPath(), Integer.valueOf(pageIndex),
						page.getWidth(), page.getHeight());
				if (annotation) {

					jsonRet.put("Annotations", jsonAnnotations);

				} else {
					jsonRet.put("Annotations", new JSONArray());
				}
				processJsonO(new JSONObject().put("d", jsonRet));
			} else { // Page not loaded
				jsonRet = splitPageOptimized(pageIndex, fileuri, pageCount, annotation);
				jsonRet.append("count", count);
				processJsonO(new JSONObject().put("d", jsonRet));
			}
		} catch (Exception e) {
			jsonRet.put("d", "error");
			jsonRet.put("pageIndex", pageInd);
			jsonRet.put("docId", fileuri);
			processJsonO(jsonRet);
		} finally {
			CurrentESSession.removeAttribute("refNbr");
		}
	}

	private JSONObject splitPageOptimized(int pageIndex, String fileuri, int pageCount, boolean annotation) {
		JSONObject jsonRet = new JSONObject();
		try {
			ViewerFile cache = new ViewerFile(fileuri);
			FileInfo info = cache.getFileinfo();
			IFileConverter converter = cache.getConverter();
			File localFile = cache.getLocalFile();
			ESURI esuri = URISolver.resolve(fileuri);
			AnnotationDBStore annotStore = new AnnotationDBStore(esuri);
			converter.loadFile(localFile);
			Page page;
			page = converter.createPageCache(pageIndex, annotStore.getForcedAnnotationsByPage(pageIndex));
			info.addXmlPage(page, cache, fileuri, true);
			jsonRet = viewerFilePage(page.getThumbnailpath(), page.getPath(), Integer.valueOf(pageIndex),
					page.getWidth(), page.getHeight());
			cache = new ViewerFile(fileuri);
			Vector<IAnnotation> annotations = cache.getPageAnnotations(pageIndex);
			JSONArray jsonAnnotations = new JSONArray();
			for (int i = 0; i < annotations.size(); i++) {
				IAnnotation annot = annotations.get(i);
				JSONObject jsonAnnot = getPageAnnots(annot, cache.getID(), fileuri);
				jsonAnnotations.put(jsonAnnot);
			}
			if (annotation) {

				jsonRet.put("Annotations", jsonAnnotations);

			} else {
				jsonRet.put("Annotations", new JSONArray());
			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return jsonRet;
	}

	private JSONObject splitPage(int pageIndex, ViewerFile cache, String fileuri, FileInfo fileInfo) {
		JSONObject jsonRet = new JSONObject();
		File localFile = cache.getLocalFile();
		try {
			IFileConverter converter = cache.getConverter();
			converter.loadFile(localFile);

		} catch (Exception ex) {
			ex.printStackTrace();

		}
		return jsonRet;
	}

	public JSONObject getPageAnnots(IAnnotation anno, String id, String docUri) throws Exception {

		JSONObject jsonObj = new JSONObject();
		String AnnotationType = anno.getAnnotationType();
		Page viewerPage = new ViewerFile(docUri).getFileinfo().getPage(anno.getPageIndex());
		try {

			if (AnnotationType.equalsIgnoreCase("signature")) {
				jsonObj.put("AnnotationClientId", anno.getAnnotClientId());
				jsonObj.put("AnnotationId", anno.getAnnotId());
				jsonObj.put("FileId", id);
				jsonObj.put("Permission", anno.getCreatedBy());
				jsonObj.put("Visible", true);
				jsonObj.put("IsResizable", false);
				jsonObj.put("IsSelectable", false);
				jsonObj.put("IsEditable", false);
				jsonObj.put("IsDeletable", false);
				jsonObj.put("IsMovable", false);
				JSONObject Size = new JSONObject();
				Size.put("height", anno.getHeight());
				Size.put("width", anno.getWidth());
				jsonObj.put("Size", Size);
				JSONObject Position = new JSONObject();
				Position.put("x", anno.getPosX());
				Position.put("y", anno.getPosY());
				jsonObj.put("Position", Position);
				JSONObject cSize = new JSONObject();
				cSize.put("height", viewerPage.getHeight());
				cSize.put("width", viewerPage.getWidth());
				jsonObj.put("ContainerSize", cSize);
				jsonObj.put("PageId", anno.getPageIndex());
				jsonObj.put("Locked", "TRUE");

			} else {
				jsonObj.put("AnnotationClientId", anno.getAnnotId()); // AEM
				jsonObj.put("AnnotationId", anno.getAnnotId());
				jsonObj.put("FileId", id);
				jsonObj.put("Permission", anno.getCreatedBy());

				jsonObj.put("LayerIndex", anno.getzIndex());
				jsonObj.put("Visible", true);
				jsonObj.put("IsResizable", true);
				jsonObj.put("IsSelectable", true);
				jsonObj.put("IsEditable", true);
				jsonObj.put("IsDeletable", true);
				jsonObj.put("IsMovable", true);
				jsonObj.put("ZIndex", anno.getzIndex());
				JSONObject Size = new JSONObject();
				Size.put("height", anno.getHeight());
				Size.put("width", anno.getWidth());
				jsonObj.put("Size", Size);
				JSONObject Postion = new JSONObject();
				Postion.put("x", anno.getPosX());
				Postion.put("y", anno.getPosY());
				jsonObj.put("Position", Postion);
				JSONObject cSize = new JSONObject();
				if(null != viewerPage)
				{
					cSize.put("height", viewerPage.getHeight());
					cSize.put("width", viewerPage.getWidth());					
				}
				jsonObj.put("ContainerSize", cSize);
				jsonObj.put("PageId", anno.getPageIndex());
				jsonObj.put("Locked", "FALSE");
				jsonObj.put("Opacity", anno.getOpacity());
			}

			switch (AnnotationType) {

			case "rectangle":

				jsonObj.put("AnnotationName", "RectangleAnnotation");
				jsonObj.put("AnnotationBaseName", "RectangleAnnotation");
				jsonObj.put("Type", "RectangleAnnotation");
				jsonObj.put("BackgroundColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderColor", anno.getBgColor());
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", anno.getzIndex());
				break;
			case "highlight":

				jsonObj.put("AnnotationName", "HighlightAnnotation");
				jsonObj.put("AnnotationBaseName", "HighlightAnnotation");
				jsonObj.put("Type", "HighlightAnnotation");
				jsonObj.put("BackgroundColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", anno.getzIndex());
				break;
			case "ellipse":

				jsonObj.put("AnnotationName", "EllipseAnnotation");
				jsonObj.put("AnnotationBaseName", "EllipseAnnotation");
				jsonObj.put("Type", "EllipseAnnotation");
				jsonObj.put("BackgroundColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", anno.getzIndex());
				break;
			case "text":

				jsonObj.put("AnnotationName", "TextAnnotation");
				jsonObj.put("AnnotationBaseName", "TextAnnotation");
				jsonObj.put("Type", "2");
				jsonObj.put("BackgroundColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", anno.getzIndex());
				JSONObject textDataObj = anno.getJsonObj().getJSONObject("ANNOTATION_DATA");
				jsonObj.put("TextData", textDataObj);
				break;
			case "black":

				jsonObj.put("AnnotationName", "BlackOutAnnotation");
				jsonObj.put("AnnotationBaseName", "BlackOutAnnotation");
				jsonObj.put("Type", "BlackOutAnnotation");
				jsonObj.put("BackgroundColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderColor", getColor(Integer.valueOf(anno.getBgColor()), "", 1, 0));
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", anno.getzIndex());
				// jsonObj.put("TextData", new
				// JSONObject(anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString("TextData")));
				break;
			case "image":
				if (anno.getJsonObj().has("ANNOTATION_DATA")
						&& anno.getJsonObj().getJSONObject("ANNOTATION_DATA").has("ISSIGN")) {
					if (anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString("ISSIGN").equals("true")) {
						jsonObj.put("AnnotationName", "ImageAnnotaion");
						jsonObj.put("AnnotationBaseName", "ImageAnnotation");
						jsonObj.put("Type", "ImageAnnotation");
						jsonObj.put("URL", anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString(("URL")));
						jsonObj.put("BorderWidth", 10);
						jsonObj.put("ZIndex", anno.getzIndex());
						jsonObj.put("TextData", new JSONObject(
								anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString("TextData")));
					}
				} else {
					jsonObj.put("AnnotationBaseName", "StampAnnotation");
					jsonObj.put("Type", "StampAnnotation");
					jsonObj.put("BorderWidth", 10);
					String imgName = anno.getAnnotData().get("image").toString();
					// String imgName =
					// anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString("ANNOTATION_DATA");
					String imgPath = "apps/ais/img/StampImages/" + imgName + ".png";
					jsonObj.put("AnnotationName", imgName);
					if (CurrentESSession.getPreferedUserLanguage().equalsIgnoreCase("AR")) {
						imgPath = "apps/ais/img/StampImages/" + new JSONObject(imgName).get("image") + "_AR.png";
					}
					jsonObj.put("ImagePath", imgPath);
					jsonObj.put("ZIndex", anno.getzIndex());
				}
				break;
			case "signature":
				jsonObj.put("AnnotationName", "SignatureAnnotation");
				jsonObj.put("AnnotationBaseName", "SignatureAnnotation");
				jsonObj.put("Type", "SignatureAnnotation");
				jsonObj.put("URL", anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString(("image")));
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", 1);
				break;
			case "barcode":
				jsonObj.put("AnnotationName", "BarcodeAnnotation");
				jsonObj.put("AnnotationBaseName", "BarcodeAnnotation");
				jsonObj.put("Type", "BarcodeAnnotation");
				jsonObj.put("URL", "");
				jsonObj.put("barCodeText", anno.getAnnotData().get("barCodeText"));
				jsonObj.put("captionAboveText", anno.getAnnotData().get("captionAboveText"));
				jsonObj.put("captionBelowText", anno.getAnnotData().get("captionBelowText"));
				jsonObj.put("BorderWidth", 10);
				jsonObj.put("ZIndex", anno.getzIndex());
				break;
			case "handdraw":
				jsonObj.put("AnnotationName", "handdraw");
				jsonObj.put("AnnotationBaseName", "handdraw");
				jsonObj.put("Type", "handdraw");
				jsonObj.put("URL", anno.getJsonObj().getJSONObject("ANNOTATION_DATA").getString(("image")));
				jsonObj.put("ZIndex", anno.getzIndex());
				break;
			}
			// Get Annotation Rights;
			Vector<AnnotRights> annoRights = anno.getvAnnotRights();
			JSONArray jsonRights = new JSONArray();
			for (int i = 0; i < annoRights.size(); i++) {
				JSONObject jsonRight = new JSONObject();

				AnnotRights right = annoRights.get(i);
				jsonRight.put("TYPE", right.getActorType());
				jsonRight.put("NAME", right.getActorName());
				jsonRight.put("VIEW", right.isViewable());
				jsonRight.put("FORCED", right.isForced());
				jsonRight.put("EXCLUSIVE", right.isExclusive());
				jsonRights.put(jsonRight);
			}
			jsonObj.put("Permission", jsonRights);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jsonObj;
	}

	private JSONObject getColor(int knownColor, String name, int state, int value) {
		JSONObject jsonColor = new JSONObject();
		try {
			jsonColor.put("knownColor", knownColor);
			jsonColor.put("name", name);
			jsonColor.put("state", state);
			jsonColor.put("value", value);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jsonColor;
	}

	private JSONArray savePagesAndGetIndexes(JSONArray AnnotationsArrayJSON, JSONArray SignaturesStringJSON,
			String DOCURI) throws Exception {
		JSONArray AnnotationsArrayJSONtemp = new JSONArray();

		ViewerFile cache = new ViewerFile(DOCURI);
		String getdocpath = cache.getLocalFile().getParentFile().getAbsolutePath();

		FileInfo finfo = new FileInfo(new File(getdocpath, ViewerFile.infoFileName));
		Hashtable<Integer, Page> pages = finfo.getPages();
		AnnotationDBStore annotationStore = new AnnotationDBStore(URISolver.resolve(DOCURI));

		JSONArray pagesToUpdate = new JSONArray();
		for (Entry<Integer, Page> entry : pages.entrySet()) {
			Integer key = entry.getKey();

			if (annotationStore != null) {

				String cropedPage = CurrentESSession.getAttributeString(String.valueOf(key) + "_croped", "");
				if (!cropedPage.equalsIgnoreCase("")) {
					pagesToUpdate.put(key);
					Page pageToReplace = finfo.getPage(key);
					JSONArray opperationsJson = new JSONArray();
					JSONObject opperationsJob = new JSONObject();
					opperationsJob.put("operation", "REPLACE");
					opperationsJob.put("index", String.valueOf(key));
					opperationsJob.put("thumbPath", pageToReplace.getThumbnailpath());
					opperationsJob.put("path", pageToReplace.getPath());
					opperationsJson.put(opperationsJob);

					JSONObject annotation = new JSONObject();
					annotation.put("INDEX", String.valueOf(key));
					JSONArray annotationsJson = new JSONArray();
					annotationsJson.put(annotation);
					cache.saveOperations(opperationsJson, annotationsJson);

					PDFAsposeConverter PAC = new PDFAsposeConverter();
					PAC.loadFile(new File(getdocpath + "/" + "data.pdf"));
					Page imgAtIndex = PAC.buildimages(new File(getdocpath + "/" + "data.pdf"), PAC.getImageInBytes(key),
							key, annotationStore.getForcedAnnotationsByPage(key));
					Page initialPage = finfo.getPage(key);

					imgAtIndex.setvAnnotations(initialPage.getvAnnotations());
					finfo.addPage(imgAtIndex);
					finfo.save();

					AnnotationsArrayJSONtemp.put(opperationsJob);
				}

				String Spage = CurrentESSession.getAttributeString(String.valueOf(key), "");
				if (!Spage.equalsIgnoreCase("") && !Spage.equalsIgnoreCase("0")) {
					pagesToUpdate.put(key);
					JSONArray opperationsJson = new JSONArray();
					JSONObject opperationsJob = new JSONObject();
					opperationsJob.put("operation", "ROTATE");
					opperationsJob.put("index", String.valueOf(key));
					opperationsJob.put("degree", Spage);

					opperationsJson.put(opperationsJob);

					JSONObject annotation = new JSONObject();
					annotation.put("INDEX", String.valueOf(key));
					JSONArray annotationsJson = new JSONArray();
					annotationsJson.put(annotation);

					cache.saveOperations(opperationsJson, annotationsJson);
					PDFAsposeConverter PAC = new PDFAsposeConverter();
					PAC.loadFile(new File(getdocpath + "/" + "data.pdf"));
					Page imgAtIndex = PAC.buildimages(new File(getdocpath + "/" + "data.pdf"), PAC.getImageInBytes(key),
							key, annotationStore.getForcedAnnotationsByPage(key));
					Page initialPage = finfo.getPage(key);

					imgAtIndex.setvAnnotations(initialPage.getvAnnotations());
					finfo.addPage(imgAtIndex);
					finfo.save();

					AnnotationsArrayJSONtemp.put(opperationsJob);
				}
			}
		}

		JSONArray jsonAnn = jsonNetToES(AnnotationsArrayJSON, SignaturesStringJSON, cache, DOCURI)
				.getJSONArray("annotations");
		for (int j = 0; j < AnnotationsArrayJSONtemp.length(); j++) {

			JSONObject JObj = jsonAnn
					.getJSONObject(Integer.parseInt(AnnotationsArrayJSONtemp.getJSONObject(j).getString("index")) - 1);
			Page pg = finfo.getPage(Integer.parseInt(JObj.getString("INDEX")));
			JObj.put("PATH", pg.getPath());
			JObj.put("THUMBNAILPATH", pg.getThumbnailpath());

		}
		cache.saveAnnotations(jsonAnn);
		return pagesToUpdate;
	}

	public void cmd_editinoffice() throws Exception {
		String DOCURI = CurrentESSession.getAttributeString("docURI", getParamS("id", ""));
		ViewerFile cache = new ViewerFile(DOCURI);
		String getdocpath = cache.getLocalFile().getParentFile().getAbsolutePath();
		FileInfo fileinfo = new FileInfo(new File(getdocpath, ViewerFile.infoFileName));

		WordAsposeConverter WAC = new WordAsposeConverter();
		WAC.loadFile(new File(cache.getLocalFile().getAbsolutePath()));
		int nbPages = WAC.getNumberofPages();

		JSONArray jsonRet = new JSONArray();
		for (int i = 0; i < nbPages; i++)
			jsonRet.put(splitPage(i + 1, cache, DOCURI, fileinfo));

		JSONObject Jresponse = new JSONObject();
		Jresponse.put("d", jsonRet);
		Jresponse.put("responseFromCMD", "EditInOffice");

		processJsonO(Jresponse);
	}

	public void cmd_saveannotations() throws Exception {
		String annotations = getParamS("annotationsDescriptionsJSON", "[]");
		String signatures = getParamS("signatures", "[]");
		String actionsDescription = getParamS("actionsDescription", "[]");

		JSONArray AnnotationsArrayJSON = new JSONArray(annotations);

		JSONArray SignaturesStringJSON = new JSONArray(signatures);
		JSONArray ActionsStringJSON = new JSONArray(actionsDescription);
		String DOCURI = CurrentESSession.getAttributeString("docURI", getParamS("id", ""));

		ViewerFile cache = new ViewerFile(DOCURI);
		ArrayList<Page> oldPages = cache.getFileinfo().getXMLPages();

		JSONArray jsonAnn = jsonNetToES(AnnotationsArrayJSON, SignaturesStringJSON, cache, DOCURI)
				.getJSONArray("annotations");
		JSONArray jsonSignatureIndexes = jsonNetToES(AnnotationsArrayJSON, SignaturesStringJSON, cache, DOCURI)
				.getJSONArray("signatureIndexes");
		// jean
		cache.saveAnnotations(jsonAnn);
		cache.saveSignatures(jsonAnn);
		DrawFileRunnable dfr = new DrawFileRunnable(jsonAnn, cache, oldPages);
		Thread drawThread = new Thread(dfr);
		drawThread.start();
		if (ActionsStringJSON.length() > 0) {
			JSONObject jsonActionsString = new JSONObject(ActionsStringJSON.getString(0));
			boolean classNameObj = new JSONObject(ActionsStringJSON.getString(0)).isNull("ClassName");
			String className = "";
			if (!classNameObj)
				className = jsonActionsString.getString("ClassName");
			switch (className) {
			case "DeletePageAction":
				deletePageAction(DOCURI, cache, ActionsStringJSON);
				break;
			case "SwapPagesAction":
				reorder(DOCURI, cache, ActionsStringJSON);
				break;
			}

		}
		JSONObject d = new JSONObject();
		JSONArray jsonArray = new JSONArray();
		jsonArray.put(true);
		jsonArray.put("[]");
		jsonArray.put("");
		jsonArray.put(savePagesAndGetIndexes(AnnotationsArrayJSON, SignaturesStringJSON, DOCURI));
		new ViewerUtilities().clearPagesInfo(true);
		jsonArray.put(jsonSignatureIndexes);
		d.put("d", jsonArray);
		processJsonO(d);

	}

	public void cmd_croppage() throws Exception {
		JSONObject JSONAction = new JSONObject(getParamS("JSONAction", ""));
		String PageIndex = JSONAction.getString("PageIndex");
		String TopLeftX = JSONAction.getString("TopLeftX");
		String TopLeftY = JSONAction.getString("TopLeftY");
		String Width = JSONAction.getString("Width");
		String Height = JSONAction.getString("Height");
		String DOCURI = CurrentESSession.getAttributeString("docURI", "");

		ViewerFile cache = new ViewerFile(DOCURI);
		String getdocpath = cache.getLocalFile().getParentFile().getAbsolutePath();
		FileInfo fileinfo = new FileInfo(new File(getdocpath, ViewerFile.infoFileName));
		String filePath = fileinfo.getPage(Integer.parseInt(PageIndex)).getPath();
		String filePaththumb = fileinfo.getPage(Integer.parseInt(PageIndex)).getThumbnailpath();

		Image img = new ImageIcon(filePath).getImage();

		BufferedImage bufferedImage = new BufferedImage(img.getWidth(null), img.getHeight(null),
				BufferedImage.TYPE_INT_RGB);
		BufferedImage cropedImg = bufferedImage.getSubimage(Integer.parseInt(TopLeftX), Integer.parseInt(TopLeftY),
				Integer.parseInt(Width), Integer.parseInt(Height));

		Graphics2D bGr = bufferedImage.createGraphics();
		bGr.drawImage(img, 0, 0, null);
		bGr.dispose();
		ImageIO.write(cropedImg, "png", new File(filePath));

		int thumbimageWidth = cropedImg.getWidth();
		int thumbimageHeight = cropedImg.getHeight();

		int thumbheight = 0;
		int thumbwidth = 100;
		thumbheight = thumbimageHeight * thumbwidth / thumbimageWidth;

		img = new ImageIcon(filePaththumb).getImage();

		bufferedImage = new BufferedImage(thumbwidth, thumbheight, BufferedImage.TYPE_INT_RGB);

		bGr = bufferedImage.createGraphics();
		bGr.drawImage(img, 0, 0, null);
		bGr.dispose();
		ImageIO.write(cropedImg, "png", new File(filePaththumb));

		FileInfo info = new FileInfo(new File(getdocpath, ViewerFile.infoFileName));
		Page p = info.getPage(Integer.parseInt(PageIndex));
		String pname = String.valueOf(p.getIndex());

		if (CurrentESSession.getAttributeString(pname + "_croped", "").isEmpty())
			CurrentESSession.setAttribute(pname + "_croped", "1");

		processJsonO(new JSONObject());

	}

	public void cmd_doocr() throws Exception {
		String str = "";
		String JSONActionS = getParamS("JSONAction", "");
		JSONObject jsonObj, JSONAction = new JSONObject(JSONActionS);

		jsonObj = JSONAction;

		String zindex = jsonObj.getString("pageIndex");
		String rtl = jsonObj.getString("rtl");
		OcrLang lang = OcrLang.EN;
		if ("AR".equals(rtl)) {
			lang = OcrLang.AR;
		}
		int posx = 0, posy = 0, width = 0, height = 0;

		if (jsonObj.has("y")) {
			posy = new Double(jsonObj.getDouble("y")).intValue();
		}
		if (jsonObj.has("x")) {
			posx = new Double(jsonObj.getDouble("x")).intValue();
		}
		if (jsonObj.has("w")) {
			width = new Double(jsonObj.getDouble("w")).intValue();
		}
		if (jsonObj.has("h")) {
			height = new Double(jsonObj.getDouble("h")).intValue();
		}

		String DOCURI = CurrentESSession.getAttributeString("docURI", "");
		ViewerFile cache = new ViewerFile(DOCURI);
		String getdocpath = cache.getLocalFile().getParentFile().getAbsolutePath();
		FileInfo fileinfo = new FileInfo(new File(getdocpath, ViewerFile.infoFileName));
		String filePath = fileinfo.getPage(Integer.parseInt(zindex)).getPath();

		Image img = new ImageIcon(clsStaticData.getContextPath() + File.separator + filePath).getImage();

		BufferedImage newBuffImage = null,
				bufferedImage = new BufferedImage(img.getWidth(null), img.getHeight(null), BufferedImage.TYPE_INT_RGB);
		// Draw the image on to the buffered image
		Graphics2D bGr = bufferedImage.createGraphics();
		bGr.drawImage(img, 0, 0, null);
		bGr.dispose();
		newBuffImage = bufferedImage.getSubimage(posx, posy, width, height);

		TmpFile tmp = TmpFile.createNew("out", "", false);
		File outputfile = new File(tmp.getFileObject().getPath() + ".png");

		ImageIO.write(newBuffImage, "png", outputfile);
		String absPath = outputfile.getAbsolutePath();

		String strlang = "";
		if (lang != null) {
			switch (lang) {
			case AR:
				strlang = "ara";
				break;
			case EN:
				strlang = "eng";
				break;
			case FR:
				// strlang = "fra";
				strlang = "eng";
				break;
			case AUTO:
				strlang = "test_osd  -psm 0";
			}
		}
		tesseract = Tesseract.getInstance();
		tesseract.setLanguage(strlang);
		// tesseract.setDatapath("D:\\@Workspace\\ES520_SQL\\apps\\ais\\conf\\tesseract-ocr-3.02.ara\\tesseract-ocr");
		ImageIO.scanForPlugins();

		str = tesseract.doOCR(new File(absPath));

		JSONObject jsonRet = new JSONObject();
		jsonRet.put("ocrResult", str);
		processJsonO(new JSONObject().put("d", jsonRet));
	}

	public void cmd_deskewpages() throws Exception {
	}

	private void DrawAnnotationToFile(JSONArray annotations, ViewerFile cache, ArrayList<Page> oldPages) {
		File fileAnnotation = cache.getLocalFileAnnotation();
		FileInfo fileInfo = cache.getFileinfo();
		try {
			IFileConverter converter = cache.getConverter();

			converter.loadFile(fileAnnotation);
			for (int i = 0; i < annotations.length(); i++) {
				try {
					JSONObject jsonAnnot = annotations.getJSONObject(i);
					int pageIndex = jsonAnnot.getInt("INDEX");
					es.cls.ais.universalviewer.cache.Page page = fileInfo.getPage(pageIndex);
					String imagePath = clsStaticData.getContextPath() + "/" + page.getPath();
					BufferedImage originalImage = ImageIO.read(new File(imagePath));
					Graphics2D graphics = (Graphics2D) originalImage.getGraphics();
					Vector<IAnnotation> vAnnots = page.getvAnnotations();
					Collections.sort(vAnnots, new GenericAnnotation.AnnotComparator());
					BufferedImage annotImage;
					for (IAnnotation annot : vAnnots) {
						annotImage = ImageIO.read(new ByteArrayInputStream(annot.render()));
						graphics.drawImage(annotImage, annot.getPosX(), annot.getPosY(), annot.getWidth(),
								annot.getHeight(), null);
					}
					graphics.dispose();
					Page selectedPage = null;
					for (int j = 0; j < oldPages.size(); j++) {
						Page itPage = oldPages.get(j);
						if (itPage.getIndex() == pageIndex) {
							selectedPage = itPage;
						}
					}
					if (vAnnots.size() > 0 || selectedPage.getvAnnotations().size() > 0) {
						ByteArrayOutputStream boas = new ByteArrayOutputStream();
						ImageIO.write(originalImage, "png", boas);
						converter.delete(pageIndex);
						converter.insertPhisicalPageAtIndex(pageIndex, boas.toByteArray());
						converter.save();
					}
				} catch (Exception e) {
					System.out.println("Page don't have annotations");
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public class DrawFileRunnable implements Runnable {

		private JSONArray annotations;
		private ViewerFile cache;
		private ArrayList<Page> oldPages;

		public DrawFileRunnable(JSONArray annotations, ViewerFile cache, ArrayList<Page> oldPages) {
			this.annotations = annotations;
			this.cache = cache;
			this.oldPages = oldPages;
		}

		@Override
		public void run() {
			DrawAnnotationToFile(annotations, cache, oldPages);
		}

	}

	public void cmd_rotatepage() throws Exception {

		JSONObject JSONAction = new JSONObject(getParamS("JSONAction", ""));
		String PageIndex = JSONAction.getString("PageIndex");
		String Angle = JSONAction.getString("Angle");
		String DOCURI = CurrentESSession.getAttributeString("docURI", "");
		ViewerFile cache = new ViewerFile(DOCURI);
		int angleToRotate = Integer.parseInt(Angle);

		cache.rotate(Integer.parseInt(PageIndex), angleToRotate);

		cache.getLocalFile();

		processJsonO(new JSONObject());

	}

	public void cmd_getuserrole() throws Exception {
		// Static on core app
		JSONObject jsonRet = new JSONObject();
		JSONArray jsonRoles = new JSONArray();
		JSONArray jsonUsers = new JSONArray();
		try {

			UserAPI curUser = new UserAPI(CurrentESSession.getUserCode());

			Vector<RoleAPI> roles = curUser.getRoles();
			String userCode = StringUtils.EMPTY;

			for (RoleAPI role : roles) {
				Vector<UserAPI> users = role.getUsers();

				for (UserAPI user : users) {
					userCode = user.getUser().getUserCode();
					if (!userCode.equals(CurrentESSession.getUserCode()))
						jsonUsers.put(userCode);
				}
			}

			jsonRet.put("status", "ok");
			jsonRet.put("Roles", jsonRoles);
			jsonRet.put("Users", jsonUsers);
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("status", "error");
		} finally {
			processJsonO(jsonRet);
		}
	}

	private void deletePageAction(String fileuri, ViewerFile cache, JSONArray actionsStringJSON) throws Exception {

		auditTrail(fileuri, BamActionsViewer.Actions.DELETEPAGE);
		JSONObject jsonActionsString = new JSONObject(actionsStringJSON.getString(0));
		JSONObject jsonAction = new JSONObject(jsonActionsString.getString("JSONAction"));
		String indexStr = jsonAction.getString("PageIndex");
		int index = Integer.parseInt(indexStr);
		cache.deletePageAtIndex(index);

	}

	private JSONObject jsonNetToES(JSONArray annotationArray, JSONArray signaturesStringJSON, ViewerFile cache,
			String docUri) throws Exception {
		JSONObject jsonReturn = new JSONObject();
		String annotationProperties = null;
		JSONObject jsonAnnotationProperties = null;
		JSONArray jsonAnnotations = null;
		JSONObject jsonAnnot = null;
		JSONArray jsonRet = new JSONArray();
		Hashtable<Integer, Page> pages = cache.getFileinfo().getPages();
		JSONArray jsonSignatureIndexes = new JSONArray();

		for (Page pageViewer : pages.values()) {
			if (null != pageViewer) {
				jsonAnnot = new JSONObject();
				jsonAnnot.put("INDEX", pageViewer.getIndex());
				jsonAnnot.put("WIDTH", pageViewer.getWidth());
				jsonAnnot.put("HEIGHT", pageViewer.getHeight());
				jsonAnnot.put("PATH", pageViewer.getPath());
				jsonAnnot.put("THUMBNAILPATH", pageViewer.getThumbnailpath());
				jsonAnnotations = new JSONArray();
				for (int i = 0; i < annotationArray.length(); i++) {
					JSONObject obj = annotationArray.getJSONObject(i);
					if (!obj.has("Url")) {
						if (obj.has("AnnotationPropertiesJSON")) {
							annotationProperties = obj.getString("AnnotationPropertiesJSON");
						} else {
							annotationProperties = obj.getString("AnnotationProperties");
						}
						jsonAnnotationProperties = new JSONObject(annotationProperties);
					}
					Integer pageIndex = jsonAnnotationProperties.getInt("PageId");
					if (pageIndex == pageViewer.getIndex()) {
						jsonAnnotations.put(annoNetJSONtoESJSONDB(jsonAnnotationProperties, docUri,
								pageViewer.getWidth(), pageViewer.getHeight()));
						jsonAnnot.put("ANNOTATIONS", jsonAnnotations);
					}
				}
				for (int i = 0; i < signaturesStringJSON.length(); i++) {
					JSONObject objsignature = signaturesStringJSON.getJSONObject(i);

					Integer pageIndex = objsignature.getInt("PageNumber");
					if (pageIndex == pageViewer.getIndex()) {
						jsonAnnotations.put(jsonNetToESSig(objsignature, docUri));
						jsonAnnot.put("ANNOTATIONS", jsonAnnotations);
						jsonSignatureIndexes.put(pageIndex);
					}
				}

				jsonRet.put(jsonAnnot);
			}

		}
		jsonReturn.put("signatureIndexes", jsonSignatureIndexes);
		jsonReturn.put("annotations", jsonRet);
		return jsonReturn;
	}

	private JSONObject jsonNetToESSig(JSONObject signatureObj, String docUri) throws Exception {
		JSONObject jsonRet = new JSONObject();

		String positionY = signatureObj.getString("PositionY");
		String positionX = signatureObj.getString("PositionX");
		String pageNumber = signatureObj.getString("PageNumber");
		String sigDivId = signatureObj.getString("SigDivId");
		String id = signatureObj.getString("Id");
		String annotationHeight = signatureObj.getString("AnnotationHeight");
		String annotationWidth = signatureObj.getString("AnnotationWidth");

		SignatureDBStore dbStore = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, SIGNCERTIFICATE_TABLE_NAME, id);
		SignatureDBObj signature = dbStore.getSignatureById(signatureRecord);

		jsonRet.put("annotId", id);
		jsonRet.put("annotClientId", sigDivId);
		jsonRet.put("docUri", docUri);
		jsonRet.put("posX", positionX);
		jsonRet.put("posY", positionY);
		jsonRet.put("width", annotationWidth);
		jsonRet.put("height", annotationHeight);
		jsonRet.put("zIndex", 2); // TODO
		jsonRet.put("pageIndex", pageNumber);
		jsonRet.put("name", signature.getName());
		jsonRet.put("createdBy", CurrentESSession.getUserCode());
		jsonRet.put("creationTime", new Date().getTime());
		jsonRet.put("modifTime", new Date().getTime());
		jsonRet.put("annotationType", "signature");

		jsonRet.put("ANNOTATION_DATA", new JSONObject().put("image", signature.getImageURI()));

		return jsonRet;
	}

	private JSONObject annoNetJSONtoESJSONDB(JSONObject AnnotationsRet, String docUri, int pageWidth, int pageHeight) {
		Date d = new Date();
		JSONObject jsonAnnotation = null;
		JSONObject annotData = new JSONObject();
		String type = "";
		try {

			JSONObject Size = AnnotationsRet.getJSONObject("Size");
			JSONObject Position = AnnotationsRet.getJSONObject("Position");

			jsonAnnotation = new JSONObject();

			if (AnnotationsRet.has("AnnotationId")) {
				jsonAnnotation.put("annotId", AnnotationsRet.getString("AnnotationId"));
			} else {
				jsonAnnotation.put("annotId", AnnotationsRet.getString("AnnotationClientId").split("_")[1]);
			}

			if (AnnotationsRet.has("AnnotationClientId")) {
				jsonAnnotation.put("annotClientId", AnnotationsRet.getString("AnnotationClientId"));
			}

			if (AnnotationsRet.has("AnnotationClientId")) {
				JSONObject cid = new JSONObject().put("ClientId", AnnotationsRet.getString("AnnotationClientId"));
				jsonAnnotation.put("jsonObj", cid);
			}

			jsonAnnotation.put("docUri", docUri);
			jsonAnnotation.put("posX", Position.getInt("x"));
			jsonAnnotation.put("posY", Position.getInt("y"));
			jsonAnnotation.put("width", Size.getInt("width"));
			jsonAnnotation.put("height", Size.getInt("height"));
			jsonAnnotation.put("zIndex", AnnotationsRet.getInt("ZIndex"));
			jsonAnnotation.put("pageIndex", AnnotationsRet.getInt("PageId"));
			jsonAnnotation.put("createdBy", CurrentESSession.getUserCode());
			if (AnnotationsRet.has("BackgroundColor")) {
				try {
					JSONObject jsonBackground = AnnotationsRet.getJSONObject("BackgroundColor");
					jsonAnnotation.put("bgColor", jsonBackground.get("knownColor"));
				} catch (Exception e) {
					jsonAnnotation.put("bgColor", AnnotationsRet.get("BackgroundColor"));
				}
			}
			jsonAnnotation.put("creationTime", d.getTime());
			jsonAnnotation.put("modifTime", AnnotationsRet.has("modifTime")?AnnotationsRet.get("modifTime"):"");
			if (AnnotationsRet.has("Opacity")) {
				jsonAnnotation.put("opacity", AnnotationsRet.get("Opacity"));
			} else {
				jsonAnnotation.put("opacity", 1);
			}
			if (AnnotationsRet.has("type")) {
				type = AnnotationsRet.getString("type");
				type = type.equalsIgnoreCase("stamp") ? "image" : type;
				jsonAnnotation.put("annotationType", AnnotationsRet.getString("type"));
			} else {
				type = AnnotationsRet.getString("Type").replace("Annotation", "").toLowerCase();
				type = type.equalsIgnoreCase("stamp") ? "image" : type;
				type = type.equalsIgnoreCase("blackout") ? "black" : type;
				if (type.equals("2")) {
					jsonAnnotation.put("annotationType", "text");
				} else {
					jsonAnnotation.put("annotationType", type);
				}
			}
			if (type.equals("handdraw")) {
				jsonAnnotation.put("AnnotationBaseName", type);
				jsonAnnotation.put("Type", type);
				jsonAnnotation.put("type", type);
			}

			if (AnnotationsRet.has("Text")) {
				JSONObject data = AnnotationsRet.getJSONObject("TextData");
				data.remove("text");
				data.put("text", AnnotationsRet.getString("Text"));
				try {
					data.put("fontColor", data.getJSONObject("fontColor").get("knownColor"));
				} catch (Exception e) {
					data.put("fontColor", data.getString("fontColor"));

				}

				annotData = data;

			} else {
				if (AnnotationsRet.has("TextData")) {
					JSONObject data = AnnotationsRet.getJSONObject("TextData");
					annotData = data;
				}
			}
			if (type.equalsIgnoreCase("image")) {
				JSONObject jsonImage = new JSONObject().put("image", AnnotationsRet.getString("AnnotationName"));
				annotData = jsonImage;
				if (!jsonAnnotation.has("ANNOTATION_DATA"))
					jsonAnnotation.put("ANNOTATION_DATA", annotData);
			}

			if (type.equalsIgnoreCase("handdraw")) {
				if (!jsonAnnotation.has("ANNOTATION_DATA") && AnnotationsRet.has("ANNOTATION_DATA")) {
					annotData = new JSONObject(AnnotationsRet.getString("ANNOTATION_DATA"));
					jsonAnnotation.put("ANNOTATION_DATA", annotData);
				}
				if (!jsonAnnotation.has("ANNOTATION_DATA") && AnnotationsRet.has("URL")) {
					JSONObject data = new JSONObject().put("image", AnnotationsRet.getString("URL"));
					// annotData = new
					// JSONObject(AnnotationsRet.getString("URL"));
					jsonAnnotation.put("ANNOTATION_DATA", data);
				}
			}

			if (AnnotationsRet.has("URL")) {
				JSONObject data = new JSONObject().put("image", AnnotationsRet.getString("URL"));
				annotData = data;
			}
			annotData.put("ContainerSizeH", pageHeight);
			annotData.put("ContainerSizeW", pageWidth);

			if (AnnotationsRet.has("Type"))
				if (AnnotationsRet.getString("Type").equalsIgnoreCase("BarcodeAnnotation")) {
					annotData.put("barCodeText", AnnotationsRet.getString("barCodeText"));
					annotData.put("captionBelowText", AnnotationsRet.getString("captionBelowText"));
					annotData.put("captionAboveText", AnnotationsRet.getString("captionAboveText"));

				}

			if (AnnotationsRet.has("AnnotationBaseName"))
				if (AnnotationsRet.getString("AnnotationBaseName").equalsIgnoreCase("BarcodeAnnotation")) {
					annotData.put("barCodeText", AnnotationsRet.getString("barCodeText"));
					annotData.put("captionBelowText", AnnotationsRet.getString("captionBelowText"));
					annotData.put("captionAboveText", AnnotationsRet.getString("captionAboveText"));

				}

			if (!type.equalsIgnoreCase("handdraw")) {
				jsonAnnotation.put("ANNOTATION_DATA", annotData);
			}

			jsonAnnotation.put("LayerIndex", 1);

			// Register annotation rights
			if (AnnotationsRet.has("Permission")) {
				JSONArray jsonRights = new JSONArray();
				try {
					System.out.println("Permissions are in array form");
					JSONArray jsonAPermission = AnnotationsRet.getJSONArray("Permission");
					for (int i = 0; i < jsonAPermission.length(); i++) {
						JSONObject jsonRight = new JSONObject();
						jsonRight.put("RIGHT", jsonAPermission.get(i));
						jsonRights.put(jsonRight);
					}
					jsonAnnotation.put("RIGHTS", jsonRights);
				} catch (Exception e) {
					e.printStackTrace();
				} finally {

				}

			} else {
				JSONObject jsonRightProp = new JSONObject();
				JSONArray jsonRights = new JSONArray();
				JSONObject jsonRight = new JSONObject();
				jsonRightProp.put("TYPE", "Public");
				jsonRightProp.put("NAME", "Public");
				jsonRightProp.put("VIEW", false);
				jsonRightProp.put("FORCED", true);
				jsonRightProp.put("EXCLUSIVE", false);
				jsonRight.put("RIGHT", jsonRightProp);
				jsonRights.put(jsonRight);
				jsonAnnotation.put("RIGHTS", jsonRights);

			}
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return jsonAnnotation;
	}

	public void cmd_checkoutdocument() throws Exception {
		String docId = getParamS("docId", "");
		String dmshdsdkey = getParamS("dmshdsdkey", "");
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonVal = new JSONObject();
		dmshdsdkey = "";
		ESDocAPI esdoc = new ESDocAPI(docId);
		ESDocRevision docRev = esdoc.getLatestRevision();
		BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.CHECKOUT);
		action.setUriObject(esdoc.getLatestRevision().getURIGETDOCS());
		action.setTime("");

		if (docRev.isLocked()) {
			jsonVal.put("LockedBy", docRev.getLockUser());
			jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("load", esdoc));
		} else {

			if (!StringUtils.isEmpty(dmshdsdkey)) {
				Url url = new Url("DMSC");
				url.addParameter("s_cmd", "new_checkout_click");
				url.addParameter("fromViewer", "true");
				url.addParameter("hdsDataKey", dmshdsdkey);
				url.addParameter("docId", docId);

				processRedirect(url.toString());
				return;

			} else {
				esdoc.lock();

			}
			esdoc.getURI();
			jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("checkout", esdoc));
		}

		jsonVal.put("IsSuccess", true);
		jsonRet.put("fromAction", new String("checKOutAction"));
		jsonRet.put("loggeduserCode", CurrentESSession.getUserCode());

		jsonRet.put("d", jsonVal);
		processJsonO(jsonRet);
	}

	public void cmd_discardcheckout() throws Exception {
		String docId = getParamS("docId", "");
		String dmshdsdkey = getParamS("dmshdsdkey", "");
		dmshdsdkey = "";
		JSONObject jsonRet = new JSONObject();
		JSONObject jsonVal = new JSONObject();
		ESDocAPI esdoc = new ESDocAPI(docId);
		Vector<ESDocRevision> revisions = (Vector<ESDocRevision>) esdoc.getRevisions();
		BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.DISCARDCHECKOUT);
		action.setUriObject(esdoc.getLatestRevision().getURIGETDOCS());
		action.setTime("");

		bamTools.logAction(action);
		if (!StringUtils.isEmpty(dmshdsdkey)) {
			Url url = new Url("DMSC");
			url.addParameter("s_cmd", "new_discardcheckout");
			url.addParameter("fromViewer", "true");
			url.addParameter("hdsDataKey", dmshdsdkey);

			processRedirect(url.toString());
			return;
			// DmsDocumentManagerExt docMgr = new DmsDocumentManagerExt();
			// docMgr.discardcheckout(dmshdsdkey , DMSService.DBName , null ,
			// null);
			// jsonVal.put("MenuStatus" , ViewerMenuStatus.getMenuStatus("load"
			// , esdoc));
		} /*else if (revisions.size() > 1) {
			ESDocRevision prerev = revisions.get(revisions.size() - 1);
			ESDocParams docParams = new ESDocParams(prerev.getDocPath());
			docParams.setUser(CurrentESSession.getUserCode());
			docParams.setDocName(prerev.getFile().getName());
			docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
			esdoc.lock();
			esdoc.addRevision(docParams);
			esdoc.unlock();
			jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("discardcheckout", esdoc));
		} *//*else if (StringUtils.isEmpty(dmshdsdkey) && revisions.size() <= 1) {
			esdoc.unlock();
			jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("load", esdoc));

		}*/
		else if (StringUtils.isEmpty(dmshdsdkey) ) {
			esdoc.unlock();
			jsonVal.put("MenuStatus", ViewerMenuStatus.getMenuStatus("load", esdoc));
			ViewerFile viewer = new ViewerFile(docId);
			//viewer.deleteInfoFile();
			viewer.buildCache();
		}

		jsonVal.put("IsSuccess", true);
		jsonVal.put("AnnotationsJSON", new JSONArray());
		jsonVal.put("RestoredPagesIds", new JSONArray());
		jsonVal.put("PagesCount", "");
		jsonVal.put("RequiresRefresh", "true");

		jsonRet.put("d", jsonVal);
		processJsonO(jsonRet);
	}

	public void cmd_printdownload() throws Exception {
		try {

			String refNbr = getParamS("refNbr", "");
			if (refNbr.equals("123456789") || refNbr.equals("undefined")) {
				refNbr = StringUtils.EMPTY;
			} else {
				CurrentESSession.setAttribute("refNbr", refNbr);
			}
			String docId = getParamS("docId", "");
			String withAnnots = getParamS("WithAnnotation", "false");
			auditTrail(docId, BamActionsViewer.Actions.DOWNLOAD);

			ViewerFile cache = new ViewerFile(docId);
			File file = null;
			TmpFile tmpFile = null;

			file = cache.download(Boolean.valueOf(withAnnots));
			CurrentESSession.setAttribute("refNbr", StringUtils.EMPTY);
			tmpFile = TmpFile.createNew("ViewerPrint", FilenameUtils.getExtension(file.getName()), true);

			FileUtils.copyFile(file, tmpFile.getFileObject());
			processJsonO(new JSONObject("{fileUrl:'" + tmpFile.getURL() + "'}"));
		} catch (Exception e) {
			// For Later Expand to ErrorProcess Like in dms
			e.printStackTrace();
			processError(clsStaticData.transKeyWord("ERROR", CurrentESSession.getPreferedUserLanguage()));
		}
	}

	public void cmd_download() throws Exception {

		String docId = getParamS("docId", "");
		String withAnnots = getParamS("WithAnnotation", "false");
		auditTrail(docId, BamActionsViewer.Actions.DOWNLOAD);
		String refNbr = getParamS("refNbr", "");
		if (refNbr.equals("123456789") || refNbr.equals("undefined")) {
			refNbr = StringUtils.EMPTY;
		} else {
			CurrentESSession.setAttribute("refNbr", refNbr);
		}

		ESDocAPI esdoc = new ESDocAPI(docId);
		ViewerFile cache = new ViewerFile(docId);
		File file = null;
		String fileNameExt = esdoc.getDocName();
		String fileName = fileNameExt.substring(0, fileNameExt.lastIndexOf(".")).trim();

		file = cache.download(Boolean.valueOf(withAnnots));

		downloadFile(file, fileName + ".pdf");
		CurrentESSession.removeAttribute("refNbr");
	}

	public void cmd_checkin() throws Exception {
		JSONObject jsonRet = new JSONObject();
		try {
			String filePath = null;
			String fileuri = getParamS("DocUri", "");
			String dmshdsdkey = getParamS("dmshdsdkey", "");
			boolean checkin = getParamB("checkin", true); 
			ESDocAPI doc = new ESDocAPI(fileuri);
			dmshdsdkey = "";
			if(!checkin)
			{
				ESDocAPI esdoc = new ESDocAPI(fileuri);
				esdoc.unlock();
				jsonRet.put("status", "ok");
				jsonRet.put("NewUri", fileuri);
				return;
			}
			if (!StringUtils.isEmpty(dmshdsdkey)) {
				Url url = new Url("DMSC");
				url.addParameter("s_cmd", "new_checkin_click");
				url.addParameter("fromViewer", "true");
				url.addParameter("hdsDataKey", dmshdsdkey);
				String annotations = getParamS("annotations", "");
				String checkInComments = getParamS("Comments", "");

				ViewerFile cache = new ViewerFile(fileuri);
				String newUri;

				if (annotations != null) {
					JSONArray arrJson = new JSONArray(annotations);
					JSONArray jsonAnn = jsonNetToES(arrJson, new JSONArray(), cache, fileuri)
							.getJSONArray("annotations");
					cache.saveAnnotations(jsonAnn);
					filePath = cache.saveSignatures(arrJson);
				}

				processRedirect(url.toString());
				return;
			}

			BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.CHECKIN);
			action.setUriObject(doc.getLatestRevision().getURIGETDOCS());
			action.setTime("");

			bamTools.logAction(action);

			String annotations = getParamS("annotations", "");
			String checkInComments = getParamS("Comments", "");

			ViewerFile cache = new ViewerFile(fileuri);
			String newUri;

			if (annotations != null) {
				JSONArray arrJson = new JSONArray(annotations);
				for (int i = 0; i < arrJson.length(); i++)
				{
					
				}
				JSONArray jsonAnn = jsonNetToES(arrJson, new JSONArray(), cache, fileuri).getJSONArray("annotations");
				
				cache.saveAnnotations(jsonAnn);
				filePath = cache.saveSignatures(arrJson);
			}

			newUri = cache.checkInDocument(checkInComments, filePath, dmshdsdkey);

			jsonRet.put("status", "ok");
			jsonRet.put("NewUri", newUri);
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("status", "error");
			jsonRet.put("message", e.getMessage());
		} finally {
			processJsonO(jsonRet);
		}
	}

	private void downloadFile(File file, String fileName) throws Exception {
		FileInputStream fileDownloaded = new FileInputStream(file);
		HttpServletResponse response = params.getRespObj();
		ServletOutputStream outStream = response.getOutputStream();
		response.setHeader("Set-Cookie", "fileDownload=true; path=/");
		response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
		byte[] buffer = new byte[1024];
		int n = 0;
		while ((n = fileDownloaded.read(buffer)) != -1) {
			outStream.write(buffer, 0, n);
		}
		outStream.flush();
		fileDownloaded.close();
		outStream.close();
	}

	private void reorder(String fileuri, ViewerFile cache, JSONArray swapPagesAction) {
		try {
			auditTrail(fileuri, BamActionsViewer.Actions.REORDERPAGES);
			for (int i = 0; i < swapPagesAction.length(); i++) {
				JSONObject reorderPages = new JSONObject(
						new JSONObject(swapPagesAction.getString(i)).getString("JSONAction"));
				int oldIndex = Integer.valueOf(reorderPages.getString("PageIndex"));
				int newIndex = Integer.valueOf(reorderPages.getInt("DestinationPageIndex"));
				cache.reorder(oldIndex, newIndex);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void cmd_getallfonts() throws Exception {
		JSONArray jsonFonts = new JSONArray();
		GraphicsEnvironment e = GraphicsEnvironment.getLocalGraphicsEnvironment();
		Font[] fonts = e.getAllFonts(); // Get the fonts
		for (Font f : fonts) {
			jsonFonts.put(f.getFontName());
		}
		processJsonA(jsonFonts);
	}

	private JSONObject viewerFilePage(String thumbnail, String imagePage, int pageCount, int w, int h) {

		JSONObject page = new JSONObject();
		try {
			page.put("Mode", "1");
			page.put("OriginFile", "");
			page.put("TemporaryPageId", new Guid());
			page.put("PageIndex", pageCount);
			page.put("PageImage", imagePage);
			page.put("PageImageUrl", imagePage);
			page.put("PageImagePath", imagePage);
			page.put("ThumbnailUrl", thumbnail);
			page.put("ThumbnailFilePath", thumbnail);
			page.put("PageImageWidth", w);
			page.put("PageImageHeight", h);
		} catch (JSONException e) {
			e.printStackTrace();
		}

		return page;
	}

	/* MANAGE SIGNATURES */

	public void cmd_getallsignatures() throws Exception {
		JSONArray jsonRet = new JSONArray();
		JSONObject jsonSignature = null;

		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(CurrentESSession.getUserCode());
		for (SignatureDBObj item : signatures) {
			ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
			jsonSignature = new JSONObject();
			jsonSignature.put("Id", item.getdKey());
			jsonSignature.put("Name", item.getName());
			jsonSignature.put("Description", item.getTitle());
			jsonSignature.put("Type", 1);
			jsonSignature.put("Pin", item.getPin());
			jsonSignature.put("ImageUrl", docApi.getFile().getCanonicalPath());
			jsonSignature.put("ImageFilePath", "");
			jsonRet.put(jsonSignature);
		}
		processJsonA(jsonRet);
	}

	public void cmd_refreshsignature() throws Exception {

		JSONArray jsonAllSignatures = new JSONArray();
		JSONObject jsonSignature = null;
		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(CurrentESSession.getUserCode());
		for (SignatureDBObj item : signatures) {
			ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
			jsonSignature = new JSONObject();

			jsonSignature.put("image", docApi.getFileName());
			jsonSignature.put("Id", item.getdKey());
			jsonSignature.put("Name", item.getName());
			jsonSignature.put("AnnotationWidth", "400");
			jsonSignature.put("AnnotationHeight", "200");
			jsonSignature.put("floatPositionX", "0");
			jsonSignature.put("floatPositionY", "0");
			jsonSignature.put("OriginalImageHeight", "400");
			jsonSignature.put("OriginalImageWidth", "400");
			jsonSignature.put("Url", item.getPermanentPath());
	        jsonSignature.put("imageBase64", cmd_getsignaturedata(item.getdKey())); 
			jsonAllSignatures.put(jsonSignature);
		}
		processJsonO(new JSONObject().put("d", jsonAllSignatures));
	}
	
	public String cmd_getsignaturedata(String signatureId) throws Exception {

		SignatureDBStore dbStore = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, "CSSIGN", signatureId);
		SignatureDBObj signature = dbStore.getSignatureById(signatureRecord);

		BufferedImage image = ImageIO.read(signature.getImageURI().getFileObject());
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();

		return Base64Utils.encode(imageInByte);
	}

	public void cmd_insertblankpagebackup() throws Exception {
		JSONObject jsonRet = new JSONObject();
		String uri = getParamS("DocUri", "-1");
		String pageIndex = getParamS("PageIndex", "-1");
		String path = "";
		String thumbnailPath = "";
		int width = 0;
		int height = 0;
		int pageInd = Integer.parseInt(pageIndex);
		try {

			if (uri.equals("-1") || pageIndex.equals("-1")) {
				throw new Exception();
			} else {
				ViewerFile viewer = new ViewerFile(uri);
				FileInfo info = viewer.getFileinfo();

				// Create blank page
				Page page = info.getPage(pageInd);
				path = page.getPath();
				thumbnailPath = "test";
				width = page.getWidth();
				height = page.getHeight();
				Page blankPage = new Page(pageInd, width, height, true, path, thumbnailPath);

				// Edit info.xml
				Hashtable<Integer, Page> pages = info.getPages();
				Integer oldInfoSize = pages.size();
				for (Integer i = pageInd; i <= oldInfoSize; i++) {
					Page currentPage = pages.get(i);
					System.out.println(currentPage.getIndex());
					currentPage.setIndex(i + 1);
					System.out.println(currentPage.getIndex());
					System.out.println(currentPage.getPath());
					System.out.println(currentPage.getThumbnailpath());
					info.addPage(currentPage);
				}

				// Save info.xml
				info.addPage(blankPage);
				info.save();
			}
			jsonRet.put("message", "success");
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("message", "error");
		} finally {
			jsonRet.put("pageIndex", pageIndex);
			jsonRet.put("DocUri", uri);
			processJsonO(jsonRet);
		}
	}

	public void cmd_insertblankpage() throws Exception {
		JSONObject jsonRet = new JSONObject();
		String uri = getParamS("DocUri", "-1");
		String pageIndex = getParamS("PageIndex", "-1");
		auditTrail(uri, BamActionsViewer.Actions.ADDPAGE);
		int pageInd = Integer.parseInt(pageIndex);
		try {
			if (uri.equals("-1") || pageIndex.equals("-1")) {
				throw new Exception();
			} else {
				ViewerFile viewerFile = new ViewerFile(uri);
				Page page = viewerFile.getFileinfo().getPage(pageInd);

				// Insert to localFile

				jsonRet = viewerFilePage(page.getThumbnailpath(), page.getPath(), Integer.valueOf(pageIndex),
						page.getWidth(), page.getHeight());
				processJsonO(new JSONObject().put("d", jsonRet));
			}
		} catch (Exception e) {
			JSONObject jsonError = new JSONObject();
			jsonError.put("d", "error");
			jsonError.put("pageIndex", pageInd);
			jsonError.put("docId", uri);
			processJsonO(jsonError);
		}
	}

	@SuppressWarnings("deprecation")
	public void cmd_getactionlog() throws Exception {
		JSONObject jsonRet = new JSONObject();
		String uri = getParamS("DocUri", "");
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("dPortal");
			rs = db.execQuery("SELECT * FROM CSBAMLOG WHERE BLOOBJURI = '" + uri + "' ORDER BY BLOTIME ASC");

			JSONArray actions = new JSONArray();
			while (rs.next()) {
				JSONObject action = new JSONObject();
				String actionName = rs.getString("BLOACTION");
				String userName = rs.getString("BLOUSERCODE");
				String time = rs.getString("BLOTIME");
				action.put("ActionDescription", actionName);
				action.put("UserName", userName);
				action.put("Created", time);
				actions.put(action);
			}

			jsonRet.put("status", "ok");
			jsonRet.put("Actions", actions);
		} catch (Exception e) {
			e.printStackTrace();
			jsonRet.put("status", "error");
			jsonRet.put("message", e.getMessage());
		} finally {
			processJsonO(jsonRet);
			if (null != db) {
				rs.close();
				db.close();
			}
		}
	}

	public void cmd_insertreplacepage() throws Exception {
		JSONObject jsonRet = new JSONObject();
		String filePath = ESServlet.getUploadedFilePath(params, "");
		File file = new File(filePath);
		String uri = getParamS("DocId", "");
		String insertType = getParamS("inserttype", "");
		String sIndex = getParamS("index", "");
		int index = Integer.parseInt(sIndex);
		try {
			ViewerFile viewer = new ViewerFile(uri);
			IFileConverter converter = viewer.getConverter();
			if (insertType.equals("replace")) {
				viewer.deletePageAtIndex(index);
			}
			File tempFile = File.createTempFile(index + "_1" + new Date().getTime(), ".png");

			BufferedImage bi = ImageIO.read(file);
			byte[] arrBytes = Files.readAllBytes(file.toPath());
			ImageIO.write(bi, "PNG", tempFile);
			File localFile = viewer.getLocalFile();

			long name = new Date().getTime();
			Page page = converter.buildimages(localFile, String.valueOf(name), arrBytes, index,
					new Vector<IAnnotation>());

			// Local file
			converter.loadFile(localFile);
			converter.insertPhisicalPageAtIndex(index, arrBytes);
			converter.save();

			// Need to change pages indexes in info.xml
			FileInfo info = viewer.getFileinfo();
			int oldInfoSize = info.getPages().size();
			Hashtable<Integer, Page> pages = info.getPages();
			for (int j = oldInfoSize; j >= index; j--) {
				Page currentPage = pages.get(j);
				currentPage.setIndex(j + 1);
				pages.put(j + 1, pages.get(j));
			}
			info.addPage(page);
			info.save();

			page = viewer.getFileinfo().getPage(index);
			jsonRet = viewerFilePage(page.getThumbnailpath(), page.getPath(), Integer.valueOf(index), page.getWidth(),
					page.getHeight());
			processJsonO(new JSONObject().put("d", jsonRet));
		} catch (Exception e) {
			e.printStackTrace();
			JSONObject jsonError = new JSONObject();
			jsonError.put("d", "error");
			jsonError.put("pageIndex", index);
			jsonError.put("docId", uri);
			processJsonO(jsonError);
		}
	}

	public void cmd_refreshdata() throws Exception {
		JSONArray jsonRet = new JSONArray();
		JSONObject jsonSignature = null;

		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(CurrentESSession.getUserCode());
		for (SignatureDBObj item : signatures) {
			jsonSignature = new JSONObject();
			jsonSignature.put("Id", item.getdKey());
			jsonSignature.put("Name", item.getName());
			jsonSignature.put("Description", item.getTitle());
			jsonSignature.put("Type", 1);
			jsonSignature.put("Pin", item.getPin());
			jsonSignature.put("ImageUrl", item.getPermanentPath());
			jsonSignature.put("ImageFilePath", "");
			jsonRet.put(jsonSignature);
		}
		processJsonO(new JSONObject().put("d", jsonRet));
	}

	public void cmd_getsignature() throws Exception {
		JSONObject retVal = new JSONObject();
		String imageFullPath = ESServlet.getUploadedFilePath(params, "");
		CurrentESSession.setAttribute("UploadedImage", imageFullPath);
		File file = new File(imageFullPath);
		boolean sameFile = false;
		String extens = "png";
		int dotIndex = imageFullPath.lastIndexOf(".");
		SignatureDBStore store = new SignatureDBStore();

		List<SignatureDBObj> signatures = store.getUserSignatures(CurrentESSession.getUserCode());

		for (SignatureDBObj item : signatures) {
			if (item.getImageURI().getFileObject().getName().equalsIgnoreCase(file.getName())) {
				sameFile = true;
				break;
			}
		}

		if (sameFile) {
			retVal.put("d", "fileexists");
		} else {
			extens = (imageFullPath.substring(dotIndex + 1)).toLowerCase();
			if (extens.equalsIgnoreCase("png") || extens.equalsIgnoreCase("jpeg") || extens.equalsIgnoreCase("jpg")) {
				BufferedImage image = ImageIO.read(file);
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				ImageIO.write(image, extens, baos);
				baos.flush();
				byte[] imageInByte = baos.toByteArray();
				baos.close();
				retVal.put("d", Base64Utils.encode(imageInByte));
			}
		}
		processJsonO(retVal);
	}

	public void cmd_editsignatureentry() throws Exception {
		JSONObject jsonRet = new JSONObject();
		String data = getParamS("data", "");

		String imageFullPath = "";
		String signatureId = "";
		File signatureImage = null;

		JSONObject signatureData = new JSONObject(data);

		JSONObject signatureEntry = signatureData.getJSONObject("signatureEntry");
		String editMode = signatureData.getString("editMode");
		String name = signatureEntry.getString("Name");
		String pin = signatureEntry.getString("Pin");
		String description = signatureEntry.getString("Description");

		SignatureDBObj signatureDBObj = new SignatureDBObj();
		SignatureDBStore store = new SignatureDBStore();
		/*String fileuri = CurrentESSession.getAttributeString("docURI", getParamS("docURI", ""));
		ESDocAPI doc = new ESDocAPI(fileuri);
		BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.ADDSIGNATURE);
		action.setUriObject(doc.getLatestRevision().getURIGETDOCS());
		action.setTime("");*/

		/*bamTools.logAction(action);*/

		String certificateText = "";
		String certificatePwd = getParamS("certificatePwd", "");
		String userCode = CurrentESSession.getUserCode();
		File keyStoreFile = null;
		boolean showTitle = getParamB("showLabel", false);
		signatureDBObj = store.getCertificate(userCode);

		if (signatureDBObj == null) {
			jsonRet.put("d", "exception");
		} else {
			if (!editMode.equalsIgnoreCase("true")) {
				imageFullPath = CurrentESSession.getAttributeString("UploadedImage", StringUtils.EMPTY);
				CurrentESSession.removeAttribute("UploadedImage");
				if (imageFullPath.isEmpty()) {
					throw new ESException("No image is uploaded", null);
				}
				imageFullPath = imageFullPath.replace('\\', '/');
				signatureImage = new File(imageFullPath);
				/*ViewerFile cache = new ViewerFile(fileuri);
				clsStaticData.tra.error("===================");
				clsStaticData.tra.error("sig folder");
				clsStaticData.tra.error(cache.getSigFolder());
				clsStaticData.tra.error("===================");*/
//				File sigImageFolder = new File(clsStaticData.getContextPath() + "/" + cache.getSigFolder().getName() + "/" + signatureImage.getParentFile().getName());
//				clsStaticData.tra.error("===================");
//				clsStaticData.tra.error("sig image folder");
//				clsStaticData.tra.error(sigImageFolder.getAbsolutePath());
//				clsStaticData.tra.error("===================");
//				if(!sigImageFolder.exists()){
//					sigImageFolder.mkdirs();
//				}
//				FileUtils.copyFileToDirectory(signatureImage, sigImageFolder);
//				File newSigImage = new File(sigImageFolder, signatureImage.getName());
//				clsStaticData.tra.error("===================");
//				clsStaticData.tra.error("new sig image");
//				clsStaticData.tra.error(newSigImage.getAbsolutePath());
//				clsStaticData.tra.error("===================");
				certificatePwd = signatureDBObj.getKeyStorePassword();
				certificateText = signatureDBObj.getKeyStoreURI().getFileObject().getPath();
				keyStoreFile = new File(certificateText);
				store.addSignature(CurrentESSession.getUserCode(), certificatePwd, description, showTitle, pin,
						signatureImage, keyStoreFile, name, imageFullPath);
				jsonRet.put("d", "");
			} else {
				signatureId = signatureEntry.getString("SignatureEntryId");
				Hashtable<String, Object> fields = new Hashtable<String, Object>();
				fields.put("TITLE", description);
				fields.put("NAME", name);
				if (pin.length() > 0) {
					fields.put("PIN", pin);
				}
				Record record = new Record(clsStaticData.dPortalDBName, this.SIGNCERTIFICATE_TABLE_NAME, null, null,
						signatureId, fields);
				record.save();

			}
		}
		processJsonO(jsonRet);
	}

	public void cmd_deletesignatures() throws Exception {
		JSONArray jsonRet = new JSONArray();
		JSONObject jsonSignatureStore = null;
		String signatureEntries = getParamS("data", "");

		try {
			JSONObject jsonSignatures = new JSONObject(signatureEntries);
			JSONArray jsonSignatureEntries = jsonSignatures.getJSONArray("signatureEntries");

			SignatureDBStore dbStore = new SignatureDBStore();
			List<SignatureDBObj> signatures = dbStore.getUserSignatures(CurrentESSession.getUserCode());

			for (int i = 0; i < jsonSignatureEntries.length(); i++) {
				JSONObject jsonSignature = jsonSignatureEntries.getJSONObject(i);
				String signatureId = jsonSignature.getString("Id");
				for (SignatureDBObj item : signatures) {
					if (item.getdKey().equalsIgnoreCase(signatureId)) {
						dbStore.deleteSignature(item.getImageURI().toString());
					} else {
						ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
						jsonSignatureStore = new JSONObject();
						jsonSignatureStore.put("Id", item.getdKey());
						jsonSignatureStore.put("Name", item.getName());
						jsonSignatureStore.put("Description", item.getTitle());
						jsonSignatureStore.put("Type", 1);
						jsonSignatureStore.put("Pin", item.getPin());
						jsonSignatureStore.put("ImageUrl", docApi.getFile().getCanonicalPath());
						jsonSignatureStore.put("ImageFilePath", "");
						jsonRet.put(jsonSignatureStore);
					}
				}
			}
		} catch (Exception e) {
			processJsonO(new JSONObject().put("d", "failure"));
			e.printStackTrace();
		}
		processJsonO(new JSONObject().put("d", jsonRet));
	}

	public void cmd_getsignaturedata() throws Exception {
		JSONObject retVal = new JSONObject();
		JSONObject jsonSignature = new JSONObject();

		String signatureId = getParamS("signatureEntryId", "");
		SignatureDBStore dbStore = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, SIGNCERTIFICATE_TABLE_NAME,
				signatureId);
		SignatureDBObj signature = dbStore.getSignatureById(signatureRecord);

		BufferedImage image = ImageIO.read(signature.getImageURI().getFileObject());
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();

		jsonSignature.put("Name", signature.getName());
		jsonSignature.put("Description", signature.getTitle());
		jsonSignature.put("SignatureImage", Base64Utils.encode(imageInByte));
		retVal.put("d", jsonSignature);
		processJsonO(retVal);
	}

	public void cmd_checksignaturepin() throws Exception {
		JSONObject jsonRet = new JSONObject();
		String retVal = "";
		String pin = getParamS("pin", "");
		String signatureEntryId = getParamS("signatureEntryId", "");

		SignatureDBStore store = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, SIGNCERTIFICATE_TABLE_NAME,
				signatureEntryId);
		SignatureDBObj signature = store.getSignatureById(signatureRecord);
		if (signature.getPin().equalsIgnoreCase(pin)) {
			retVal = pin;
		}
		jsonRet.put("d", retVal);
		processJsonO(jsonRet);
	}

	private void auditTrail(String fileuri, String actionName) throws Exception {
		ESDocAPI doc = new ESDocAPI(fileuri);
		BamActionsViewer action = new BamActionsViewer(actionName);
		action.setUriObject(doc.getLatestRevision().getURIGETDOCS());
		action.setTime("");

		bamTools.logAction(action);

	}

	public void cmd_generatecertificate() throws Exception {

		JSONObject objectToSend = new JSONObject();
		File certificateFile = null;

		String filename = StringUtils.EMPTY;
		String userCode = getParamS("userCode", StringUtils.EMPTY);
		String firstName = getParamS("firstName", StringUtils.EMPTY);
		String lastName = getParamS("lastName", StringUtils.EMPTY);
		String orgUnit = getParamS("organizationUnit", StringUtils.EMPTY);
		String org = getParamS("organization", StringUtils.EMPTY);
		String city = getParamS("city", StringUtils.EMPTY);
		String state = getParamS("state", StringUtils.EMPTY);
		String twoLetter = getParamS("twoLetterCC", StringUtils.EMPTY);
		String password = getParamS("pswd", StringUtils.EMPTY);
		String validity = getParamS("validity", StringUtils.EMPTY);

		SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date endValidity = dateFormat.parse(validity);

		Calendar c1 = Calendar.getInstance();
		Calendar c2 = Calendar.getInstance();

		c1.setTime(endValidity);
		c2.setTime(new Date());

		int newYear = c1.get(Calendar.YEAR) - c2.get(Calendar.YEAR);
		c1.add(Calendar.DAY_OF_YEAR, -1 * c2.get(Calendar.DAY_OF_YEAR));

		int validityInt = newYear * 365 + c1.get(Calendar.DAY_OF_YEAR);

		String pfxPath = clsStaticData.getServiceParamValue("viewerc", "pfxDirectoryPath", "/");

		filename = userCode + ".pfx";

		File workingDirectory = new File("");

		try {
			pfxPath = workingDirectory.getAbsolutePath() + pfxPath;
			// Check exsisting key store file
			certificateFile = new File(pfxPath + filename);

			SignatureDBStore store = new SignatureDBStore();

			if ((certificateFile.exists() && certificateFile.isFile()) || store.getCertificate(userCode) != null) {
				throw new ESException("Certificate already exists", null);
			} else {
				ProcessBuilder builder = new ProcessBuilder("keytool", "-genkeypair", "-alias",
						"my_certificate" + (new Date()).getTime(), "-keystore", certificateFile.getAbsolutePath(),
						"-storepass", password, "-validity", validityInt + "", "-keyalg", "RSA", "-keysize", "2048",
						"-storetype", "pkcs12");
				builder.redirectErrorStream(true);
				Process p = builder.start();

				// Open a stream to write the answers to the questions asked
				// from the tool
				BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(p.getOutputStream()));
				writer.write(firstName + lastName + "\n");
				writer.write(orgUnit + "\n");
				writer.write(org + "\n");
				writer.write(city + "\n");
				writer.write(state + "\n");
				writer.write(twoLetter + "\n");
				writer.write("yes \n");
				writer.close();
				Thread.sleep(1500);
				if (p.waitFor() != 0) {
					throw new ESException("Error in the process", null);
				}

				objectToSend.put("success", true);
				objectToSend.put("path", pfxPath + filename);
				store = new SignatureDBStore();
				store.addCertificate(password, userCode, certificateFile);
			}
		} catch (Exception ex) {

			throw new ESException(ex.getMessage(), ex.getStackTrace());
		}

		// Sending the success in order to handle after form submission

		HttpServletResponse response = params.getRespObj();
		response.setContentType("application/json");
		response.setCharacterEncoding(clsStaticData.getDefaultEncoding());
		PrintWriter out = response.getWriter();
		out.write(objectToSend.toString());
		out.close();
	}

	public void cmd_downloadpfx() throws Exception {
		String path = getParamS("path", "");
		File file = new File(path);

		while (!file.exists()) {
		}
		Thread.sleep(1500); // Even if the file exists, it's still in its
							// incomplete form of data (private keys not written
							// yet)

		BufferedInputStream fileDownloaded = new BufferedInputStream(new FileInputStream(file));
		HttpServletResponse response = params.getRespObj();
		ServletOutputStream outStream = response.getOutputStream();

		response.setHeader("Set-Cookie", "fileDownload=true; path=/");
		response.setHeader("Content-Disposition", "attachment;filename=" + file.getName());

		byte[] buffer = new byte[1024];
		int n = 0;
		while ((n = fileDownloaded.read(buffer)) != -1) {
			outStream.write(buffer, 0, n);
		}
		outStream.flush();
		fileDownloaded.close();
		outStream.close();
		file.delete();
	}

	public void cmd_checkmode() throws ESException {

		try {
			String docUri = getParamS("docUri", "");
//			String mode = AisService.getInstance().getParamValue("MODE");
			String mode = "default";

			String returUrl = "";
			JSONObject retObj = new JSONObject();
			switch (mode) {
			case "browser":

				ViewerFile vfile = new ViewerFile(docUri);

				File f = vfile.download(true);
				returUrl = f.getCanonicalPath();
				returUrl = returUrl.replace(clsStaticData.getContextPath().replace("/", "\\"), "");
				break;

			case "universal":

				returUrl = "---" + docUri;
				break;

			case "eversuite":

				returUrl = "AisManager?Action=ViewDoc&Location=" + docUri;
				break;

			case "no":
				returUrl = "ShowPage?Template=Templates/blank.htm";
				break;

			default:

				break;
			}
			retObj.put("openUrl", returUrl);
			retObj.put("mode", mode.trim());
			processJsonO(retObj);

		} catch (Exception e) {
			throw new ESException(e.getMessage(), e.getStackTrace());
		}

	}

	@Override
	protected Element buildDefaultRootElement() {
		return new Element("VIEWER");
	}

	@Override
	protected String getFMRoot() {
		return "VIEWERDOM";
	}

}
