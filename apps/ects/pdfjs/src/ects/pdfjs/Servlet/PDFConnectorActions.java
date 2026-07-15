package ects.pdfjs.Servlet;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.net.URLDecoder;
import java.net.UnknownHostException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.codehaus.jettison.json.JSONException;
import org.codehaus.jettison.json.JSONObject;
import org.json.JSONArray;

import com.aspose.imaging.Shape;
import com.aspose.pdf.Document;
import com.aspose.words.BreakType;
import com.aspose.words.DocumentBuilder;
import com.aspose.words.RelativeHorizontalPosition;
import com.aspose.words.RelativeVerticalPosition;
import com.aspose.words.WrapType;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import ects.cls.bo.correspondence.CorrespondenceBO;
import ects.cls.bo.template_management.Template;
import ects.cls.dao.LinkDAO;
import ects.cls.dao.TransferDAO;
import ects.cls.vo.transfer.TransferInsertVO;
import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.annotations.AnnotationsPOJO;
import ects.pdfjs.annotations.GenerateDocumentBarcode;
import ects.pdfjs.annotations.SignatureDBStore;
import ects.pdfjs.doc.ESDocAPI;
import ects.srv.util.Utility;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.fs.VFile;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.model.CTSCESDocAPI;
import es.cls.ctsc.objects.model.CTSMail;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.dms.dbo.utilities.DMSAuditTrailEnum;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.ipadCts.attachment.attachmentBO.AttachmentVO;
import es.srv.core.ESServlet;
import services.CTSTemplate;
import services.ReplyTemplate;

public class PDFConnectorActions extends CTSConnectorActions {

	public PDFConnectorActions() {
		super();
	}

	public boolean executeTask(clsParams params) {
		boolean bret = false;
		this.params = params;
		String sCmd = getParamS("C", null);
		try {
			if (sCmd == null || sCmd.length() == 0) {
				processError("no command was passed to dispatcher. add a C parameter");
			} else {
				if (CurrentESSession.isGuestUser()) {
					throw new ESException("AuthenticationFailed", null);
				}
			}
			clsStaticData.tra.debug(">> Executing " + "cmd_" + sCmd.toLowerCase());
			// Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase());
			Method mMeth = getClass().getMethod("cmd_" + sCmd.toLowerCase(), (Class[]) null);
			mMeth.invoke(this, (Object[]) null);
			bret = true;

		} catch (NoSuchMethodException nsme) {
			// unknown command
			processError("The '" + sCmd + "' action is not defined yet");

		} catch (SecurityException se) {
			// command unaccessible (should not happen since we have all rights
			// on this class)
			processError("The '" + sCmd + "' action is not available");

		} catch (IllegalAccessException iae) {
			// illegal access to command (should not happen)
			processError("The '" + sCmd + "' action is unaccessible");

		} catch (IllegalArgumentException iae) {
			// my mistake in that case
			processError("The developper made a mistake in his coding");

		} catch (InvocationTargetException ite) {
			// command generated an exception
			Throwable e = ite.getTargetException();
			String sEMessage = "";

			e.printStackTrace();

			sEMessage = e.getMessage();
			if (sEMessage == null || sEMessage.length() == 0) {
				sEMessage = clsStaticData.transKeyWord("UnkownError", CurrentESSession.getPreferedUserLanguage());
			}

			processError(sEMessage);
		} catch (Exception e) {
			processError(e.getMessage());
		}
		if (getResponseType() == ResponseType.none) {
			clsStaticData.tra.warn(
					"Command " + sCmd + " in Service " + getClass().getName() + " did not return anything to client");
		}
		return bret;
	}

	public void cmd_uploadscanfile() throws Exception {
		String userCode = getParamS("userCode", "");
		String attachmentId = getParamS("attachmentId", "");
		String dkey = getParamS("dkey", "");
		String pageId = getParamS("pageId", "");
		String key = getParamS("key", "");

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();

		File f = new File(ESServlet.getUploadedFilePath(this.params, ""));
		String filename = f.getName();
		String path = f.getPath();
		String newdkey = "";

		String originalFileExtension = filename.substring(filename.lastIndexOf("."));

		String uploadedFileLocation = path;

		if (!originalFileExtension.equalsIgnoreCase(".pdf")) {

			TmpFile tempp = annotationsBO.converttoPdffile(filename, path);

			uploadedFileLocation = tempp.getPathName();

		}

		try {
			newdkey = annotationsBO.insertFilePageById(attachmentId, dkey, Integer.parseInt(pageId), key,
					uploadedFileLocation, userCode, "Scanner");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		jsonRet.put("newdkey", newdkey);

		processJsonO(jsonRet);

	}

	public void cmd_saveannotations() {
		String res = "";
		String jsonString = getParamS("jsonString", "");
		try {
			JSONObject json = new JSONObject(jsonString);
			AnnotationsBO annotationsBO = new AnnotationsBO();
			String sUserCode = CurrentESSession.getUserCode();
			res = annotationsBO.saveAnnotation(json, sUserCode).toString();
		} catch (JSONException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		try {
			processString(res);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	public void cmd_getannotations() throws Exception {
		Gson gson = new GsonBuilder().serializeNulls().create();
		String sUserCode = getParamS("Token", "");
		String attachmentIdS = getParamS("ctsAttachmentId", "");
		String csDocIdS = getParamS("csDocId", "");
		String folderIdS = getParamS("documentId", "");
		String documentMode = getParamS("documentMode", "");
		String ctsDepartmentID = getParamS("ctsDepartmentID", "");
		String ctsUserId = getParamS("ctsUserId", "");
		String comingFrom = getParamS("comingFrom", "");
		String nodeId = getParamS("nodeId", "");
		int privacy=SqlTool.selectOneInteger("CTS", "select privacy from csfolder where dkey = " + folderIdS);

		HttpServletRequest request = params.getReqObj();
		String ctxtPath = request.getContextPath();
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();
		int attachmentId = 0;
		int csDocId = 0;
		int folderId = 0;

		if (attachmentIdS != null && !attachmentIdS.isEmpty()) {

			attachmentId = Integer.parseInt(attachmentIdS);
		}
		if (csDocIdS != null && !csDocIdS.isEmpty()) {
			if (csDocIdS.indexOf("DocMapCSDOCS.dPortal/") > 0) {
				csDocId = Integer.parseInt(csDocIdS.split("/")[csDocIdS.split("/").length - 1]);
			} else {
				csDocId = Integer.parseInt(csDocIdS);
			}
		}

		if (folderIdS != null && !folderIdS.isEmpty()) {

			folderId = Integer.parseInt(folderIdS);
		}

		sUserCode = CurrentESSession.getUserCode();

		Map annotHash = new HashMap();

		JSONObject obj = new JSONObject();
		String newwfilename = "";
		String newId = csDocId + "";
		String tmpUrl = "";
		String url = "";
		try {

			JSONObject result = annotationsBO.getTempFileIfeExist(attachmentId + "", csDocId + "", sUserCode);

			String DKEY = (String) result.get("DKEY");
			String TEMP_PATH = (String) result.get("TEMP_PATH");
			newwfilename = (String) result.get("FILE_NAME");
			String CREATION_DATE = (String) result.get("CREATION_DATE");
			String TAG = "1S";
			if (result.has("TAG") && !result.getString("TAG").equals(""))
				TAG = (String) result.get("TAG");

			String CREATOR_NAME = "admin";
			if (result.has("CREATOR_NAME") && !result.getString("CREATOR_NAME").equals(""))
				CREATOR_NAME = (String) result.get("CREATOR_NAME");

			String MAX_WIDTH = (String) result.get("MAX_WIDTH");

			String MAX_HEIGHT = (String) result.get("MAX_HEIGHT");

			newId = (String) result.get("CSDOC_ID");

			String UsingNameWaterMarkonTemplate = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC,
					"UsingNameWaterMarkonTemplate", "");
			if (UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes") && privacy > 2) {

				String responsee = addWatermark(newwfilename, sUserCode, TEMP_PATH, MAX_WIDTH, MAX_HEIGHT, "");

				if (responsee.equals("done")) {
					url = ctxtPath + "/temp/" + newwfilename;
					tmpUrl = "temp/" + newwfilename;
				}

			} else {

				String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
				sharedUrlurl = sharedUrlurl + "docs/CTS/CTSATTACHMENTS_TEMP/";

				File fffile = new File(sharedUrlurl + newwfilename);
				newwfilename = "tmpFile" + UUID.randomUUID().toString() + ".pdf";

				String tmpfilePath = request.getServletContext().getRealPath("tmp");

				String finalFilePathname = tmpfilePath + "/" + newwfilename;

				url = ctxtPath + "/tmp/" + newwfilename;
				tmpUrl = "tmp/" + newwfilename;

				File dest = new File(finalFilePathname);
				try {
					FileUtils.copyFile(fffile, dest);
				} catch (IOException e) {
					e.printStackTrace();
				}

			}

			Map annotHashss = annotationsBO.getAnnotationsWithNoPermissionToEdit(request, csDocId, url, sUserCode,
					documentMode, ctsDepartmentID, ctsUserId);

			int sizeit = annotHashss.size();
			if (sizeit > 0) {
				String folderr = "tmp/";

				if (UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes") && privacy > 2) {
					folderr = "temp/";
				}
				String fileNamee = BurnAnnotationsWithnoPermission(annotHashss, newwfilename, folderr);
				url = ctxtPath + "/temp/" + fileNamee;
				tmpUrl = "temp/" + fileNamee;
			} 

			annotHash = annotationsBO.getAnnotations(request, csDocId, url, sUserCode, folderId, ctsDepartmentID,
					ctsUserId);

			String Annotations = gson.toJson(annotHash);

			obj.put("Annotations", gson.toJson(Annotations));
			obj.put("url", url);
			obj.put("tmpUrl", tmpUrl);

			obj.put("DKEY", newId);
			String isManager = CurrentESSession.getAttributeString("cts_user_is_manager", "false");
			if (isManager.equalsIgnoreCase("true") || isManager.equalsIgnoreCase("1"))
				obj.put("isManager", "true");
			else
				obj.put("isManager", "false");

			JSONArray allSignaturess = new JSONArray();

			String allUsersList = "";
			boolean CanUserEditPDF=true;
			boolean showprintstcsign=false;
			String isSTCSigned = SqlTool.selectOneString("CTS",
					"select IS_STC_SIGNED from CTS_ATTACHMENT where " + " dkey = " + attachmentId );
			if(isSTCSigned!=null && isSTCSigned.equalsIgnoreCase("true")){
				CanUserEditPDF=false;
				showprintstcsign=true;
				
			}
			obj.put("allSignatures", allSignaturess);
			obj.put("folderTag", TAG);
			obj.put("CanUserEditPDF", CanUserEditPDF);
			obj.put("allUsersList", allUsersList);
			obj.put("showprintstcsign", showprintstcsign);
			obj.put("documentPrivacy",privacy);

			obj.put("creator", CREATOR_NAME);

			if (csDocIdS.indexOf("DocMapCSDOCS.dPortal/") < 0)
				csDocIdS = "getdocs:///DocMapCSDOCS.dPortal/" + csDocIdS;
			ESDocAPI docApi = new ESDocAPI(csDocIdS);

			if (Strings.isNullOrEmpty(attachmentIdS))
				AnnotationsBO.callAuditTrail(newId, DMSAuditTrailEnum.openviewer.toString(), nodeId, docApi);

		} catch (Exception e) {
			e.printStackTrace();
		}

		jsonRet.put("dataa", obj.toString());

		processJsonO(jsonRet);
	}

	public String addWatermark(String filename, String sUserCode, String folderPath, String Pagewidth,
			String Pageheight, String commingFrom) throws Exception {
		// System.out.println("add watermark1============ " + new Date());
		String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		String sharedUrl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
		// String watermartkUrl=sharedUrl+"docs/DMS/watermarkimages/";
		if (commingFrom.equals("print")) {
			sharedUrl = url;
		}
		String responsee = "";
		TmpFile tmpfile = null;
		PdfReader reader = null;
		PdfStamper stamper = null;
		try {
			tmpfile = TmpFile.createNew("", ".pdf", true);
			reader = new PdfReader(sharedUrl + folderPath + filename);
			stamper = new PdfStamper(reader, new FileOutputStream(tmpfile.getFileObject()));
			int n = reader.getNumberOfPages();
			PdfContentByte over = null;

			PdfGState gs1 = new PdfGState();
			gs1.setFillOpacity(0.2f);

			Font font = new Font(Font.BOLDITALIC, 13);

			com.lowagie.text.Paragraph pp = new com.lowagie.text.Paragraph(sUserCode);
			pp.setFont(font);
			Rectangle pageSize;
			float h;
			float w;
			float xnb = 10;
			float ynb = 8;
			for (int p = 1; p <= n; p++) {
				pageSize = reader.getPageSizeWithRotation(p);
				// getting height
				h = pageSize.getHeight();
				w = pageSize.getWidth();
				// getting the canvas covering the existing content
				over = stamper.getOverContent(p);
				over.saveState();
				over.setGState(gs1);

				for (int i = 1; i <= xnb; i++) {
					for (int j = 1; j <= ynb; j++) {
						ColumnText.showTextAligned(over, Element.ALIGN_RIGHT, pp, (float) (w / ynb) * j,
								(float) (h / xnb) * i, -45, PdfWriter.RUN_DIRECTION_RTL, PdfWriter.RUN_DIRECTION_RTL);
					}
				}
				over.restoreState();
			}

			stamper.close();
			reader.close();
			responsee = "done";
			FileUtils.copyFile(new File(tmpfile.getPathName()), new File(url + "temp/" + filename));
			tmpfile.delete();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (stamper != null)
				stamper.close();
			if (reader != null)
				reader.close();
		}
		//
		/// System.out.println("add watermark2============ " + new Date());
		return responsee;
	}
	/* public String addWatermark(String filename, String sUserCode, String folderPath, String Pagewidth,
	        String Pageheight, String commingFrom) throws Exception {

	    String url = clsStaticData.getServiceParamValue(
	            CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");

	    String sharedUrl = clsStaticData.getCoreParamString("DocJAIPrefix", "");

	    if (commingFrom.equals("print")) {
	        sharedUrl = url;
	    }

	    String responsee = "";
	    TmpFile tmpfile = null;
	    PdfReader reader = null;
	    PdfStamper stamper = null;

	    try {
	        tmpfile = TmpFile.createNew("", ".pdf", true);
	        reader = new PdfReader(sharedUrl + folderPath + filename);
	        stamper = new PdfStamper(reader, new FileOutputStream(tmpfile.getFileObject()));

	        int n = reader.getNumberOfPages();

	        PdfGState gs1 = new PdfGState();
	        gs1.setFillOpacity(0.3f); // شفافية مناسبة

	        for (int p = 1; p <= n; p++) {

	            Rectangle pageSize = reader.getPageSizeWithRotation(p);
	            float h = pageSize.getHeight();
	            float w = pageSize.getWidth();

	            PdfContentByte over = stamper.getOverContent(p);
	            over.saveState();
	            over.setGState(gs1);

	            // خط كبير Bold
	            Font font = new Font(Font.HELVETICA, 70, Font.BOLD);

	            Phrase phrase = new Phrase(sUserCode, font);

	            // Watermark واحد في منتصف الصفحة
	            ColumnText.showTextAligned(
	                    over,
	                    Element.ALIGN_CENTER,
	                    phrase,
	                    w / 2,
	                    h / 2,
	                    45 // زاوية الميلان (غيرها لـ 0 لو عايزها مستقيمة)
	            );

	            over.restoreState();
	        }

	        stamper.close();
	        reader.close();

	        FileUtils.copyFile(
	                new File(tmpfile.getPathName()),
	                new File(url + "temp/" + filename)
	        );

	        tmpfile.delete();
	        responsee = "done";

	    } catch (Exception e) {
	        e.printStackTrace();
	    } finally {
	        if (stamper != null) stamper.close();
	        if (reader != null) reader.close();
	    }

	    return responsee;
	}*/

	public String BurnAnnotationsWithnoPermission(Map annotHash, String filename, String folderPath) throws Exception {

		System.out.println("annotHash.size():  " + annotHash.size());

		String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");// clsStaticData.getCoreParamString("DocJAIPrefix",
																												// "");

		File pdfFile = new File(url + folderPath + filename);

		String newFilenameBase = "FilewithBurnedAnnottaion" + UUID.randomUUID().toString();
		String originalFileExtension = filename.substring(filename.lastIndexOf("."));

		String newFilename = newFilenameBase + originalFileExtension;

		File annotationFile = new File(url + "temp/" + newFilename);

		int b = 0;
		try {
			FileInputStream fs = new FileInputStream(pdfFile.getAbsolutePath());

			FileOutputStream os = new FileOutputStream(annotationFile.getAbsolutePath());
			while ((b = (byte) fs.read()) != -1) {
				os.write(b);
			}
			os.close();
			fs.close();
		} catch (Exception E) {
			E.printStackTrace();
		}

		VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
		PdfReader reader = null;
		PdfStamper stamp = null;
		VFile newPdfFile = null;
		InputStream in = null;
		OutputStream out = null;

		try {
			newPdfFile = new VFile(annotationFile.getAbsolutePath());
			try {
				in = pdfFile1.getInputStream();
				out = newPdfFile.getOutputStream();
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			// reader = new PdfReader(pdfFile.getAbsolutePath());
			reader = new PdfReader(in);
			int n = reader.getNumberOfPages();
			System.out.println("Total Pagessssssssssssssssssssss: " + n);
			// out = new FileOutputStream(newPdfFile);
			stamp = new PdfStamper(reader, out);

			Iterator it = annotHash.entrySet().iterator();
			while (it.hasNext()) {
				List<Map> annotsPerPage = new ArrayList<Map>();

				Map.Entry pair = (Map.Entry) it.next();
				System.out.println(pair.getKey() + " = " + pair.getValue());

				String pageNumber = (String) pair.getKey();
				pageNumber = pageNumber.replaceAll("\'", "");
				System.out.println("pageNumber:  " + pageNumber);
				annotsPerPage = (List<Map>) pair.getValue();
				for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
					Map map = (Map) iterator.next();
					AnnotationsPOJO annotation = new AnnotationsPOJO();

					if (map.get("Height") != null)
						annotation.setHeight(map.get("Height") + "");

					if (map.get("Hidden") != null)
						annotation.setHidden(map.get("Hidden") + "");

					if (map.get("Id") != null)
						annotation.setId(map.get("Id") + "");

					if (map.get("ImageByte") != null)
						annotation.setImageByte(map.get("ImageByte") + "");

					if (map.get("ImageName") != null)
						annotation.setImageName(map.get("ImageName") + "");

					if (map.get("Page") != null)
						annotation.setPage(map.get("Page") + "");

					if (map.get("ParentHeight") != null)
						annotation.setParentHeight(map.get("ParentHeight") + "");

					if (map.get("ParentWidth") != null)
						annotation.setParentWidth(map.get("ParentWidth") + "");

					if (map.get("Readonly") != null)
						annotation.setReadOnly(map.get("Readonly") + "");

					if (map.get("Text") != null)
						annotation.setText(map.get("Text") + "");

					if (map.get("Type") != null)
						annotation.setType(map.get("Type") + "");

					if (map.get("Width") != null)
						annotation.setWidth(map.get("Width") + "");

					if (map.get("X") != null)
						annotation.setX(map.get("X") + "");

					if (map.get("Y") != null)
						annotation.setY(map.get("Y") + "");

					if (map.get("handWritingImageByte") != null)
						annotation.setImageByte(map.get("handWritingImageByte") + "");

					String readOnly = annotation.getReadOnly();
					String ImageNameee = annotation.getImageName();

					if (annotation.getImageByte() != null && !annotation.getImageByte().isEmpty()
							&& readOnly.equals("true") && ImageNameee.contains("Hide")) {

						String ImageByteSt = annotation.getImageByte();
						System.out.println("Image bytes is not empty:  " + ImageByteSt);
						BufferedImage image = null;
						byte[] imageByte;

						BASE64Decoder decoder = new BASE64Decoder();

						imageByte = decoder.decodeBuffer(ImageByteSt.split(",")[1]);
						ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
						image = ImageIO.read(bis);
						bis.close();

						// write the image to a file
						TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
						ImageIO.write(image, "png", tmpfile.getFileObject());

						// File tmpImage=new File("D:/tmp/out.jpg");
						// ImageIO.write(image, "jpg",tmpImage);

						File barcodeImgFile = tmpfile.getFileObject();

						/*
						 * daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
						 */

						PdfContentByte over;

						Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());

						int i = Integer.parseInt(annotation.getPage());
						System.out.println("signature.getPage(): " + i);

						float x = 0f, y = 0f;
						over = stamp.getOverContent(i);

						com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
						// Converting: Width, height , X,Y based on the PDF page size, while they're
						// received based on the viewer page size.
						float pdfHeight = pageSize.getHeight();
						float pdfWidth = pageSize.getWidth();
						float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
						float viewerPageWidth = Float.valueOf(annotation.getParentWidth());

						float annotationHeight = Float.valueOf(annotation.getHeight());
						float annotationWidth = Float.valueOf(annotation.getWidth());

						annotationHeight = annotationHeight * viewerPageHeight;
						annotationWidth = annotationWidth * viewerPageWidth;

						float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
						float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;

						img.scaleAbsoluteWidth(pdfSignatureWidth);
						img.scaleAbsoluteHeight(pdfSignatureHeight);

						if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
							img.scaleToFit(reader.getPageSize(i).getWidth(), img.getScaledHeight());
							// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
						}

						float viewerSignatureY = Float.valueOf(annotation.getY());
						viewerSignatureY = viewerSignatureY * viewerPageHeight;

						float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;

						float viewerSignatureX = Float.valueOf(annotation.getX());
						viewerSignatureX = viewerSignatureX * viewerPageWidth;

						float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
						x = pdfSignatureX;
						// Since the Y ordinate coming from IPAD starts at the upper left position,
						// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
						// Since coordinate system of the viewer starts from the top left, while
						// iTextPDF coordinate system starts from the lower left.
						y = pdfHeight - pdfSignatureY;
						img.setAbsolutePosition(x, y);
						System.out.println("Addign imageeeee: " + i);
						over.addImage(img);
						// }

					}

				} // for loop All annotations of one page
				it.remove(); // avoids a ConcurrentModificationException
			} // whilee

			stamp.close();
			reader.close();

			reader = null;
			stamp = null;

		} catch (DocumentException de) {
			newPdfFile.delete();
			pdfFile.renameTo(new File(filename));

		} finally {
			IOUtils.closeQuietly(out);
			if (reader != null) {
				reader.close();
			}

		}

		return newFilename;

	}

	public void cmd_printattachmentfuntion() throws Exception {

		String sUserCode = "";
		String csDocIdS = getParamS("csDocId", "");
		String ctsAttachmentIdS = getParamS("ctsAttachmentId", "");
		String folderIdS = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		int privacy=SqlTool.selectOneInteger("CTS", "select privacy from csfolder where dkey = " + folderIdS);

		String withBarcode = getParamS("withBarcode", "");
		String withWatermark = getParamS("withWatermark", "");

		String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		String ctsDepartmentID = CurrentESSession.getAttributeString("ctsDepartmentID", "");

		HttpServletRequest request = params.getReqObj();

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();

		int csDocId = 0;
		int ctsAttachmentId = 0;
		int folderId = 0;

		if (csDocIdS != null && !csDocIdS.isEmpty()) {

			csDocId = Integer.parseInt(csDocIdS);
		}
		if (ctsAttachmentIdS != null && !ctsAttachmentIdS.isEmpty()) {

			ctsAttachmentId = Integer.parseInt(ctsAttachmentIdS);
		}

		if (folderIdS != null && !folderIdS.isEmpty()) {

			folderId = Integer.parseInt(folderIdS);
		}

		sUserCode = CurrentESSession.getUserCode();

		JSONObject jobj = new JSONObject();
		String printPdf = "";

		Map annotHash = new HashMap();
		annotHash = annotationsBO.getAnnotations(request, csDocId, "", sUserCode, folderId, ctsDepartmentID, ctsUserId);

		annotHash.size();
		System.out.println("annotHash.size():  " + annotHash.size());

		// ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, attachmentId+"");
		ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
		// String getDoc = esDoc.getLatestRevision().getFileName(3);
		// System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);

		File pdfFile222 = docApi.getFile();// esDoc.getFile();
		File pdfFile = pdfFile222;
		String originalPdfFileName = pdfFile.getAbsolutePath();
		System.out.println("originalPdfFileName: " + originalPdfFileName);

		// String
		// attachmentOriginalName=annotationsBO.getAttachmentOriginalName(ctsAttachmentId);

		String newFilenameBase = sUserCode + "_" + UUID.randomUUID().toString();
		String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));

		// System.out.println("originalFileExtension: " + originalFileExtension);

		String newFilename = newFilenameBase + originalFileExtension;

		String filePath = request.getServletContext().getRealPath("temp");
		System.out.println("filePathfilePath:  " + filePath);
		File annotationFile = new File(filePath, newFilename);

		int b = 0;
		try {
			FileInputStream fs = new FileInputStream(pdfFile.getAbsolutePath());

			FileOutputStream os = new FileOutputStream(annotationFile.getAbsolutePath());
			while ((b = (byte) fs.read()) != -1) {
				os.write(b);
			}
			os.close();
			fs.close();
		} catch (Exception E) {
			E.printStackTrace();
		}

		printPdf = newFilename;

		System.out.println("pdfFile.getAbsoluteFile()................ " + pdfFile.getAbsoluteFile());
		VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
		PdfReader reader = null;
		PdfStamper stamp = null;
		VFile newPdfFile = null;
		InputStream in = null;
		OutputStream out = null;

		try {
			newPdfFile = new VFile(annotationFile.getAbsolutePath());
			try {
				in = pdfFile1.getInputStream();
				out = newPdfFile.getOutputStream();
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			// reader = new PdfReader(pdfFile.getAbsolutePath());
			reader = new PdfReader(in);
			int n = reader.getNumberOfPages();
			System.out.println("Total Pagessssssssssssssssssssss: " + n);
			// out = new FileOutputStream(newPdfFile);
			stamp = new PdfStamper(reader, out);

			Iterator it = annotHash.entrySet().iterator();
			while (it.hasNext()) {
				List<Map> annotsPerPage = new ArrayList<Map>();

				Map.Entry pair = (Map.Entry) it.next();
				System.out.println(pair.getKey() + " = " + pair.getValue());

				String pageNumber = (String) pair.getKey();
				pageNumber = pageNumber.replaceAll("\'", "");
				System.out.println("pageNumber:  " + pageNumber);
				annotsPerPage = (List<Map>) pair.getValue();
				for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
					Map map = (Map) iterator.next();
					AnnotationsPOJO annotation = new AnnotationsPOJO();

					if (map.get("Height") != null)
						annotation.setHeight(map.get("Height") + "");

					if (map.get("Hidden") != null)
						annotation.setHidden(map.get("Hidden") + "");

					if (map.get("Id") != null)
						annotation.setId(map.get("Id") + "");

					if (map.get("ImageByte") != null)
						annotation.setImageByte(map.get("ImageByte") + "");

					if (map.get("ImageName") != null)
						annotation.setImageName(map.get("ImageName") + "");

					if (map.get("Page") != null)
						annotation.setPage(map.get("Page") + "");

					if (map.get("ParentHeight") != null)
						annotation.setParentHeight(map.get("ParentHeight") + "");

					if (map.get("ParentWidth") != null)
						annotation.setParentWidth(map.get("ParentWidth") + "");

					if (map.get("ReadOnly") != null)
						annotation.setReadOnly(map.get("ReadOnly") + "");

					if (map.get("Text") != null)
						annotation.setText(map.get("Text") + "");

					if (map.get("Type") != null)
						annotation.setType(map.get("Type") + "");

					if (map.get("Width") != null)
						annotation.setWidth(map.get("Width") + "");

					if (map.get("X") != null)
						annotation.setX(map.get("X") + "");

					if (map.get("Y") != null)
						annotation.setY(map.get("Y") + "");

					if (map.get("handWritingImageByte") != null)
						annotation.setImageByte(map.get("handWritingImageByte") + "");

					if (map.get("UserId") != null)
						annotation.setCreatedBy(map.get("UserId") + "");

					boolean printTextAnnotation = true;
					if (annotation.getText() != null && !annotation.getText().isEmpty()
							&& (!annotation.getCreatedBy().equals(sUserCode)
									&& annotation.getHidden().equals("true"))) {
						printTextAnnotation = false;
					}

					boolean printImageAnnotation = true;
					if (annotation.getImageName().contains("Hide") && (!annotation.getCreatedBy().equals(sUserCode)
							&& annotation.getHidden().equals("true"))) {
						printImageAnnotation = false;
					}

					if (annotation.getImageByte() != null && !annotation.getImageByte().isEmpty()
							&& printImageAnnotation) {
						System.out.println("annotation.getImageName():  " + annotation.getImageName());
						System.out.println("annotation.getCreatedBy():  " + annotation.getCreatedBy());
						System.out.println("annotation.getHidden():  " + annotation.getHidden());
						System.out.println("sUserCode:  " + sUserCode);
						String ImageByteSt = annotation.getImageByte();
						System.out.println("Image bytes is not empty:  " + ImageByteSt);
						BufferedImage image = null;
						byte[] imageByte;

						BASE64Decoder decoder = new BASE64Decoder();

						imageByte = decoder.decodeBuffer(ImageByteSt.split(",")[1]);
						ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
						image = ImageIO.read(bis);
						bis.close();

						// write the image to a file
						TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
						ImageIO.write(image, "png", tmpfile.getFileObject());

						// File tmpImage=new File("D:/tmp/out.jpg");
						// ImageIO.write(image, "jpg",tmpImage);

						File barcodeImgFile = tmpfile.getFileObject();

						/*
						 * daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
						 */

						PdfContentByte over;

						Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());

						int i = Integer.parseInt(annotation.getPage());
						System.out.println("signature.getPage(): " + i);

						float x = 0f, y = 0f;
						over = stamp.getOverContent(i);

						com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
						// Converting: Width, height , X,Y based on the PDF page size, while they're
						// received based on the viewer page size.
						float pdfHeight = pageSize.getHeight();
						float pdfWidth = pageSize.getWidth();
						float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
						float viewerPageWidth = Float.valueOf(annotation.getParentWidth());

						float annotationHeight = Float.valueOf(annotation.getHeight());
						float annotationWidth = Float.valueOf(annotation.getWidth());

						annotationHeight = annotationHeight * viewerPageHeight;
						annotationWidth = annotationWidth * viewerPageWidth;

						float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
						float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;

						img.scaleAbsoluteWidth(pdfSignatureWidth);
						img.scaleAbsoluteHeight(pdfSignatureHeight);

						if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
							img.scaleToFit(reader.getPageSize(i).getWidth(), img.getScaledHeight());
							// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
						}

						float viewerSignatureY = Float.valueOf(annotation.getY());
						viewerSignatureY = viewerSignatureY * viewerPageHeight;

						float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;

						float viewerSignatureX = Float.valueOf(annotation.getX());
						viewerSignatureX = viewerSignatureX * viewerPageWidth;

						float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
						x = pdfSignatureX;
						// Since the Y ordinate coming from IPAD starts at the upper left position,
						// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
						// Since coordinate system of the viewer starts from the top left, while
						// iTextPDF coordinate system starts from the lower left.
						y = pdfHeight - pdfSignatureY;
						img.setAbsolutePosition(x, y);
						System.out.println("Addign imageeeee: " + i);
						over.addImage(img);
						// }

					} // if condition, if image is there
					else if (annotation.getText() != null && !annotation.getText().isEmpty() && printTextAnnotation) {

						String texttt = URLDecoder.decode(annotation.getText(), "UTF-8");
						System.out.println("Textttttttttttttttttttttttttttttttt:    " + texttt);
						int i = Integer.parseInt(annotation.getPage());
						System.out.println("signature.getPage(): " + i);
						com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
						float pdfHeight = pageSize.getHeight();
						float pdfWidth = pageSize.getWidth();
						float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
						float viewerPageWidth = Float.valueOf(annotation.getParentWidth());

						float annotationHeight = Float.valueOf(annotation.getHeight());
						float annotationWidth = Float.valueOf(annotation.getWidth());

						annotationHeight = annotationHeight * viewerPageHeight;
						annotationWidth = annotationWidth * viewerPageWidth;

						float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
						float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;

						float ratiooo = pdfHeight / viewerPageHeight;
						byte[] imageByte = annotationsBO.convertTextToImage(texttt, pdfSignatureHeight,
								pdfSignatureWidth, filePath, ratiooo);

						BufferedImage image = null;

						ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
						image = ImageIO.read(bis);
						bis.close();

						// write the image to a file
						TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
						ImageIO.write(image, "png", tmpfile.getFileObject());

						// File tmpImage=new File("D:/tmp/out.jpg");
						// ImageIO.write(image, "jpg",tmpImage);

						File barcodeImgFile = tmpfile.getFileObject();

						/*
						 * daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
						 */

						PdfContentByte over;

						Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());

						float x = 0f, y = 0f;
						over = stamp.getOverContent(i);

						// Converting: Width, height , X,Y based on the PDF page size, while they're
						// received based on the viewer page size.

						// img.scaleAbsoluteWidth(pdfSignatureWidth);
						// img.scaleAbsoluteHeight(pdfSignatureHeight);

						// if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
						// img.scaleToFit(reader.getPageSize(i).getWidth(),
						// img.getScaledHeight());
						// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
						// }

						float viewerSignatureY = Float.valueOf(annotation.getY());
						viewerSignatureY = viewerSignatureY * viewerPageHeight;

						float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;

						float viewerSignatureX = Float.valueOf(annotation.getX());
						viewerSignatureX = viewerSignatureX * viewerPageWidth;

						float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
						x = pdfSignatureX;
						// Since the Y ordinate coming from IPAD starts at the upper left position,
						// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
						// Since coordinate system of the viewer starts from the top left, while
						// iTextPDF coordinate system starts from the lower left.
						y = pdfHeight - pdfSignatureY;
						img.setAbsolutePosition(x, y);
						System.out.println("Addign imageeeee: " + i);
						over.addImage(img);
						// }

					}

				} // for loop All annotations of one page
				it.remove(); // avoids a ConcurrentModificationException
			} // whilee

			stamp.close();
			reader.close();

			reader = null;
			stamp = null;

		} catch (DocumentException de) {
			newPdfFile.delete();
			pdfFile.renameTo(new File(originalPdfFileName));
			throw new IOException(de.getMessage());
		} finally {
			IOUtils.closeQuietly(out);
			if (reader != null) {
				reader.close();
			}

		}

		if (transferId != null && !transferId.isEmpty() && transferId != "" && withBarcode.equals("1")) {
			printPdf = filePath + "/" + printPdf;
			GenerateDocumentBarcode sdds = new GenerateDocumentBarcode();
			HashMap map = annotationsBO.getTransferDetails(transferId);
			printPdf = sdds.process(map, printPdf, filePath, "bar_" + newFilename);
			printPdf = "/" + printPdf;
		}

		String cts_without_print_watermark = CurrentESSession.getAttributeString("cts_without_print_watermark", "");
		/*if ((cts_without_print_watermark.equalsIgnoreCase("true") || cts_without_print_watermark.equalsIgnoreCase("1"))
				&& withWatermark.equals("0")) {
			// No Water Mark

		} else if(withWatermark.equals("1")) {
			addWatermark(printPdf, sUserCode, "temp/", "", "", "print");
		}
		else {
			if(privacy > 2)
				addWatermark(printPdf, sUserCode, "temp/", "", "", "print");
		} */
		if(withWatermark.equals("1")) {
			if(privacy > 2)
				addWatermark(printPdf, sUserCode, "temp/", "", "", "print");
		}

		jobj.put("pdfUrl", printPdf);

		annotationsBO.saveAttachmentsPrintLogs(csDocId + "", sUserCode, "sungleFilePrint", withBarcode, withBarcode);

		jsonRet.put("dataa", jobj.toString());

		processJsonO(jsonRet);
	}

	public void cmd_downloadsigneddoc() throws Exception {

		String sUserCode = "";
		String csDocIdS = getParamS("csDocId", "");
		String ctsAttachmentIdS = getParamS("ctsAttachmentId", "");
		String folderIdS = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		JSONObject jobj = new JSONObject();

		AttachmentVO attachmentVO = new AttachmentVO();
		attachmentVO.setAttachmentId(Integer.parseInt(ctsAttachmentIdS));

		attachmentVO.setDocId(Integer.parseInt(transferId));
		attachmentVO.setCsDocId(Integer.parseInt(csDocIdS));

		String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		String ctsDepartmentID = CurrentESSession.getAttributeString("ctsDepartmentID", "");

		HttpServletRequest request = params.getReqObj();

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();

		int csDocId = 0;
		int ctsAttachmentId = 0;
		int folderId = 0;

		if (csDocIdS != null && !csDocIdS.isEmpty()) {

			csDocId = Integer.parseInt(csDocIdS);
		}
		if (ctsAttachmentIdS != null && !ctsAttachmentIdS.isEmpty()) {

			ctsAttachmentId = Integer.parseInt(ctsAttachmentIdS);
		}

		if (folderIdS != null && !folderIdS.isEmpty()) {

			folderId = Integer.parseInt(folderIdS);
		}

		sUserCode = CurrentESSession.getUserCode();
		String fileName = SqlTool.selectOneString("CTS",
				"select ATTACH_NAME from CTS_ATTACHMENT where " + " dkey = " + ctsAttachmentId + " ");
		int isTemplate = SqlTool.selectOneInteger("CTS",
				"select 1 from CTS_ATTACHMENT where " + " dkey = " + ctsAttachmentId + " and view_name is not null");

		int dd = fileName.lastIndexOf(".");
		String originalAttachmentExtension = ".pdf";
		if (dd > 0) {
			originalAttachmentExtension = fileName.substring(dd);
		}
//		if (originalAttachmentExtension.equalsIgnoreCase(".pdf") || isTemplate > 0) {
//			String urll = printwithAnnotaionss(csDocId, ctsAttachmentId, folderId, transferId);
//			jobj.put("pdfUrl", urll);
//		} else {
//
//			String printPdf = "";
//			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
//			List<ESDocRevision> allRevisions = docApi.getRevisions();
//			int fileversion = allRevisions.size() - 1;
//			if (isTemplate > 0) {
//				fileversion = 0;
//			}
//
//			ESDocRevision firstdd = allRevisions.get(fileversion);
//
//			File originalFile = firstdd.getFile();// esDoc.getFile();
//
//			String originalPdfFileName = originalFile.getAbsolutePath();
//
//			String newFilenameBase = sUserCode + "_" + UUID.randomUUID().toString();
//			String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));
//
//			String newFilename = newFilenameBase + originalFileExtension;
//
//			String filePath = request.getServletContext().getRealPath("temp");
//			File annotationFile = new File(filePath, newFilename);
//
//			try {
//				FileUtils.copyFile(originalFile, annotationFile);
//
//			} catch (IOException e) {
//				e.printStackTrace();
//			}
//
//			printPdf = newFilename;
//
//			jobj.put("pdfUrl", printPdf);
//
//			annotationsBO.saveAttachmentsPrintLogs(csDocId + "", sUserCode, "OrignalFilePrint", "0", "0");
//
//		}
//		TmpFile tmpfile = TmpFile.createNew(sUserCode+"_"+ctsDepartmentID+"_"+fileName.substring(dd), ".pdf", true);
		String filePath = request.getServletContext().getRealPath("temp");
		String newFileName =sUserCode+"_"+ctsDepartmentID+ "_"+UUID.randomUUID().toString();
		TmpFile f = TmpFile.createNew(filePath+newFileName, ".pdf", true);
		ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
		File pdfFile = docApi.getFile();
		
//		String newFilename = sUserCode+"_"+ctsDepartmentID+ "_"+ newFileName;


		System.out.println("filePathfilePath:  " + filePath);
		File annotationFile = new File(filePath, newFileName+".pdf");
		
		
		int b = 0;
		
		  try { 
           FileInputStream fs = new FileInputStream(pdfFile.getAbsolutePath());
		  FileOutputStream os = new FileOutputStream(annotationFile.getAbsolutePath());
		  while ((b = (byte) fs.read()) != -1) { 
			  os.write(b); 
			  } 
		  os.close(); 
		  fs.close();
		  } catch (Exception E) { E.printStackTrace(); }

		jobj.put("pdfUrl", pdfFile.getName()/*f.getBaseName()*/);
		jsonRet.put("dataa", jobj.toString());

		processJsonO(jsonRet);
	}

	public void cmd_downloadoriginalattachment() throws Exception {

		String sUserCode = "";
		String csDocIdS = getParamS("csDocId", "");
		String ctsAttachmentIdS = getParamS("ctsAttachmentId", "");
		String folderIdS = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		JSONObject jobj = new JSONObject();

		String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		String ctsDepartmentID = CurrentESSession.getAttributeString("ctsDepartmentID", "");

		HttpServletRequest request = params.getReqObj();

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();

		int csDocId = 0;
		int ctsAttachmentId = 0;
		int folderId = 0;

		if (csDocIdS != null && !csDocIdS.isEmpty()) {

			csDocId = Integer.parseInt(csDocIdS);
		}
		if (ctsAttachmentIdS != null && !ctsAttachmentIdS.isEmpty()) {

			ctsAttachmentId = Integer.parseInt(ctsAttachmentIdS);
		}

		if (folderIdS != null && !folderIdS.isEmpty()) {

			folderId = Integer.parseInt(folderIdS);
		}

		sUserCode = CurrentESSession.getUserCode();
		String fileName = SqlTool.selectOneString("CTS",
				"select ATTACH_NAME from CTS_ATTACHMENT where " + " dkey = " + ctsAttachmentId + " ");
		int isTemplate = SqlTool.selectOneInteger("CTS",
				"select 1 from CTS_ATTACHMENT where " + " dkey = " + ctsAttachmentId + " and view_name is not null");

		int dd = fileName.lastIndexOf(".");
		String originalAttachmentExtension = ".pdf";
		if (dd > 0) {
			originalAttachmentExtension = fileName.substring(dd);
		}
		if (originalAttachmentExtension.equalsIgnoreCase(".pdf") || isTemplate > 0) {
			String urll = printwithAnnotaionss(csDocId, ctsAttachmentId, folderId, transferId, "0");
			jobj.put("pdfUrl", urll);
		} else {

			String printPdf = "";
			ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
			List<ESDocRevision> allRevisions = docApi.getRevisions();
			int fileversion = allRevisions.size() - 1;
			if (isTemplate > 0) {
				fileversion = 0;
			}

			ESDocRevision firstdd = allRevisions.get(fileversion);

			File originalFile = firstdd.getFile();// esDoc.getFile();

			String originalPdfFileName = originalFile.getAbsolutePath();

			String newFilenameBase = sUserCode + "_" + UUID.randomUUID().toString();
			String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));

			String newFilename = newFilenameBase + originalFileExtension;

			String filePath = request.getServletContext().getRealPath("temp");
			File annotationFile = new File(filePath, newFilename);

			try {
				FileUtils.copyFile(originalFile, annotationFile);

			} catch (IOException e) {
				e.printStackTrace();
			}

			printPdf = newFilename;

			jobj.put("pdfUrl", printPdf);

			annotationsBO.saveAttachmentsPrintLogs(csDocId + "", sUserCode, "OrignalFilePrint", "0", "0");

		}

		jsonRet.put("dataa", jobj.toString());

		processJsonO(jsonRet);
	}

	public String printwithAnnotaionss(int csDocId, int ctsAttachmentId, int folderId, String transferId, String withWatermark)
			throws Exception {

		String sUserCode = "";

		String withBarcode = "0";
		//String withWatermark = "1";

		String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		String ctsDepartmentID = CurrentESSession.getAttributeString("ctsDepartmentID", "");

		HttpServletRequest request = params.getReqObj();

		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();

		sUserCode = CurrentESSession.getUserCode();

		JSONObject jobj = new JSONObject();
		String printPdf = "";

		Map annotHash = new HashMap();
		annotHash = annotationsBO.getAnnotations(request, csDocId, "", sUserCode, folderId, ctsDepartmentID, ctsUserId);
		int privacy=SqlTool.selectOneInteger("CTS", "select privacy from csfolder where dkey = " + folderId);

		annotHash.size();
		System.out.println("annotHash.size():  " + annotHash.size());

		// ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, attachmentId+"");
		ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
		// String getDoc = esDoc.getLatestRevision().getFileName(3);
		// System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);

		File pdfFile222 = docApi.getFile();// esDoc.getFile();
		File pdfFile = pdfFile222;
		String originalPdfFileName = pdfFile.getAbsolutePath();
		System.out.println("originalPdfFileName: " + originalPdfFileName);

		// String
		// attachmentOriginalName=annotationsBO.getAttachmentOriginalName(ctsAttachmentId);

		String newFilenameBase = sUserCode + "_" + UUID.randomUUID().toString();
		String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));

		// System.out.println("originalFileExtension: " + originalFileExtension);

		String newFilename = newFilenameBase + originalFileExtension;

		String filePath = request.getServletContext().getRealPath("temp");
		System.out.println("filePathfilePath:  " + filePath);
		File annotationFile = new File(filePath, newFilename);

		int b = 0;
		/*
		 * try { FileInputStream fs = new FileInputStream(pdfFile.getAbsolutePath());
		 * 
		 * FileOutputStream os = new FileOutputStream(annotationFile.getAbsolutePath());
		 * while ((b = (byte) fs.read()) != -1) { os.write(b); } os.close(); fs.close();
		 * } catch (Exception E) { E.printStackTrace(); }
		 * 
		 */

		printPdf = newFilename;

		System.out.println("pdfFile.getAbsoluteFile()................ " + pdfFile.getAbsoluteFile());
		VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
		PdfReader reader = null;
		PdfStamper stamp = null;
		VFile newPdfFile = null;
		InputStream in = null;
		OutputStream out = null;

		try {
			newPdfFile = new VFile(annotationFile.getAbsolutePath());
			try {
				in = pdfFile1.getInputStream();
				out = newPdfFile.getOutputStream();
			} catch (NumberFormatException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			// reader = new PdfReader(pdfFile.getAbsolutePath());
			reader = new PdfReader(in);
			int n = reader.getNumberOfPages();
			System.out.println("Total Pagessssssssssssssssssssss: " + n);
			// out = new FileOutputStream(newPdfFile);
			stamp = new PdfStamper(reader, out);

			Iterator it = annotHash.entrySet().iterator();
			while (it.hasNext()) {
				List<Map> annotsPerPage = new ArrayList<Map>();

				Map.Entry pair = (Map.Entry) it.next();
				System.out.println(pair.getKey() + " = " + pair.getValue());

				String pageNumber = (String) pair.getKey();
				pageNumber = pageNumber.replaceAll("\'", "");
				System.out.println("pageNumber:  " + pageNumber);
				annotsPerPage = (List<Map>) pair.getValue();
				for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
					Map map = (Map) iterator.next();
					AnnotationsPOJO annotation = new AnnotationsPOJO();

					if (map.get("Height") != null)
						annotation.setHeight(map.get("Height") + "");

					if (map.get("Hidden") != null)
						annotation.setHidden(map.get("Hidden") + "");

					if (map.get("Id") != null)
						annotation.setId(map.get("Id") + "");

					if (map.get("ImageByte") != null)
						annotation.setImageByte(map.get("ImageByte") + "");

					if (map.get("ImageName") != null)
						annotation.setImageName(map.get("ImageName") + "");

					if (map.get("Page") != null)
						annotation.setPage(map.get("Page") + "");

					if (map.get("ParentHeight") != null)
						annotation.setParentHeight(map.get("ParentHeight") + "");

					if (map.get("ParentWidth") != null)
						annotation.setParentWidth(map.get("ParentWidth") + "");

					if (map.get("ReadOnly") != null)
						annotation.setReadOnly(map.get("ReadOnly") + "");

					if (map.get("Text") != null)
						annotation.setText(map.get("Text") + "");

					if (map.get("Type") != null)
						annotation.setType(map.get("Type") + "");

					if (map.get("Width") != null)
						annotation.setWidth(map.get("Width") + "");

					if (map.get("X") != null)
						annotation.setX(map.get("X") + "");

					if (map.get("Y") != null)
						annotation.setY(map.get("Y") + "");

					if (map.get("handWritingImageByte") != null)
						annotation.setImageByte(map.get("handWritingImageByte") + "");

					if (map.get("UserId") != null)
						annotation.setCreatedBy(map.get("UserId") + "");

					boolean printTextAnnotation = true;
					if (annotation.getText() != null && !annotation.getText().isEmpty()
							&& (!annotation.getCreatedBy().equals(sUserCode)
									&& annotation.getHidden().equals("true"))) {
						printTextAnnotation = false;
					}

					boolean printImageAnnotation = true;
					if (annotation.getImageName().contains("Hide") && (!annotation.getCreatedBy().equals(sUserCode)
							&& annotation.getHidden().equals("true"))) {
						printImageAnnotation = false;
					}

					if (annotation.getImageByte() != null && !annotation.getImageByte().isEmpty()
							&& printImageAnnotation) {
						System.out.println("annotation.getImageName():  " + annotation.getImageName());
						System.out.println("annotation.getCreatedBy():  " + annotation.getCreatedBy());
						System.out.println("annotation.getHidden():  " + annotation.getHidden());
						System.out.println("sUserCode:  " + sUserCode);
						String ImageByteSt = annotation.getImageByte();
						System.out.println("Image bytes is not empty:  " + ImageByteSt);
						BufferedImage image = null;
						byte[] imageByte;

						BASE64Decoder decoder = new BASE64Decoder();

						imageByte = decoder.decodeBuffer(ImageByteSt.split(",")[1]);
						ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
						image = ImageIO.read(bis);
						bis.close();

						// write the image to a file
						TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
						ImageIO.write(image, "png", tmpfile.getFileObject());

						// File tmpImage=new File("D:/tmp/out.jpg");
						// ImageIO.write(image, "jpg",tmpImage);

						File barcodeImgFile = tmpfile.getFileObject();

						/*
						 * daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
						 */

						PdfContentByte over;

						Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());

						int i = Integer.parseInt(annotation.getPage());
						System.out.println("signature.getPage(): " + i);

						float x = 0f, y = 0f;
						over = stamp.getOverContent(i);

						com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
						// Converting: Width, height , X,Y based on the PDF page size, while they're
						// received based on the viewer page size.
						float pdfHeight = pageSize.getHeight();
						float pdfWidth = pageSize.getWidth();
						float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
						float viewerPageWidth = Float.valueOf(annotation.getParentWidth());

						float annotationHeight = Float.valueOf(annotation.getHeight());
						float annotationWidth = Float.valueOf(annotation.getWidth());

						annotationHeight = annotationHeight * viewerPageHeight;
						annotationWidth = annotationWidth * viewerPageWidth;

						float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
						float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;

						img.scaleAbsoluteWidth(pdfSignatureWidth);
						img.scaleAbsoluteHeight(pdfSignatureHeight);

						if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
							img.scaleToFit(reader.getPageSize(i).getWidth(), img.getScaledHeight());
							// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
						}

						float viewerSignatureY = Float.valueOf(annotation.getY());
						viewerSignatureY = viewerSignatureY * viewerPageHeight;

						float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;

						float viewerSignatureX = Float.valueOf(annotation.getX());
						viewerSignatureX = viewerSignatureX * viewerPageWidth;

						float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
						x = pdfSignatureX;
						// Since the Y ordinate coming from IPAD starts at the upper left position,
						// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
						// Since coordinate system of the viewer starts from the top left, while
						// iTextPDF coordinate system starts from the lower left.
						y = pdfHeight - pdfSignatureY;
						img.setAbsolutePosition(x, y);
						System.out.println("Addign imageeeee: " + i);
						over.addImage(img);
						// }

					} // if condition, if image is there
					else if (annotation.getText() != null && !annotation.getText().isEmpty() && printTextAnnotation) {

						String texttt = URLDecoder.decode(annotation.getText(), "UTF-8");
						System.out.println("Textttttttttttttttttttttttttttttttt:    " + texttt);
						int i = Integer.parseInt(annotation.getPage());
						System.out.println("signature.getPage(): " + i);
						com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
						float pdfHeight = pageSize.getHeight();
						float pdfWidth = pageSize.getWidth();
						float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
						float viewerPageWidth = Float.valueOf(annotation.getParentWidth());

						float annotationHeight = Float.valueOf(annotation.getHeight());
						float annotationWidth = Float.valueOf(annotation.getWidth());

						annotationHeight = annotationHeight * viewerPageHeight;
						annotationWidth = annotationWidth * viewerPageWidth;

						float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
						float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;

						float ratiooo = pdfHeight / viewerPageHeight;
						byte[] imageByte = annotationsBO.convertTextToImage(texttt, pdfSignatureHeight,
								pdfSignatureWidth, filePath, ratiooo);

						BufferedImage image = null;

						ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
						image = ImageIO.read(bis);
						bis.close();

						// write the image to a file
						TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
						ImageIO.write(image, "png", tmpfile.getFileObject());

						// File tmpImage=new File("D:/tmp/out.jpg");
						// ImageIO.write(image, "jpg",tmpImage);

						File barcodeImgFile = tmpfile.getFileObject();

						/*
						 * daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
						 */

						PdfContentByte over;

						Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());

						float x = 0f, y = 0f;
						over = stamp.getOverContent(i);

						// Converting: Width, height , X,Y based on the PDF page size, while they're
						// received based on the viewer page size.

						// img.scaleAbsoluteWidth(pdfSignatureWidth);
						// img.scaleAbsoluteHeight(pdfSignatureHeight);

						// if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
						// img.scaleToFit(reader.getPageSize(i).getWidth(),
						// img.getScaledHeight());
						// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
						// }

						float viewerSignatureY = Float.valueOf(annotation.getY());
						viewerSignatureY = viewerSignatureY * viewerPageHeight;

						float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;

						float viewerSignatureX = Float.valueOf(annotation.getX());
						viewerSignatureX = viewerSignatureX * viewerPageWidth;

						float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
						x = pdfSignatureX;
						// Since the Y ordinate coming from IPAD starts at the upper left position,
						// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
						// Since coordinate system of the viewer starts from the top left, while
						// iTextPDF coordinate system starts from the lower left.
						y = pdfHeight - pdfSignatureY;
						img.setAbsolutePosition(x, y);
						System.out.println("Addign imageeeee: " + i);
						over.addImage(img);
						// }

					}

				} // for loop All annotations of one page
				it.remove(); // avoids a ConcurrentModificationException
			} // whilee

			stamp.close();
			reader.close();

			reader = null;
			stamp = null;

		} catch (DocumentException de) {
			newPdfFile.delete();
			pdfFile.renameTo(new File(originalPdfFileName));
			throw new IOException(de.getMessage());
		} finally {
			IOUtils.closeQuietly(out);
			if (reader != null) {
				reader.close();
			}

		}

		if (transferId != null && !transferId.isEmpty() && transferId != "" && withBarcode.equals("1")) {
			printPdf = filePath + "/" + printPdf;
			GenerateDocumentBarcode sdds = new GenerateDocumentBarcode();
			HashMap map = annotationsBO.getTransferDetails(transferId);
			printPdf = sdds.process(map, printPdf, filePath, "bar_" + newFilename);
			printPdf = "/" + printPdf;
		}

		String cts_without_print_watermark = CurrentESSession.getAttributeString("cts_without_print_watermark", "");
		if ((cts_without_print_watermark.equalsIgnoreCase("true") || cts_without_print_watermark.equalsIgnoreCase("1"))
				&& withWatermark.equals("0")) {
			// No Water Mark

		} else {
			if(privacy > 2)
			addWatermark(printPdf, sUserCode, "temp/", "", "", "print");

		}

		jobj.put("pdfUrl", printPdf);

		annotationsBO.saveAttachmentsPrintLogs(csDocId + "", sUserCode, "sungleFilePrint", withBarcode, withBarcode);

		jsonRet.put("dataa", jobj.toString());

		return printPdf;

	}

	public void cmd_printallattachmentsfuntion() throws Exception {

		String sUserCode = "";
		String csDocIdS = getParamS("attachmentItems", "");
		// String ctsAttachmentIdS = getParamS("ctsAttachmentId", "");
		String folderIdS = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String withBarcode = getParamS("withBarcode", "");
		String withWatermark = getParamS("withWatermark", "");
		String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		String ctsDepartmentID = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		int privacy=SqlTool.selectOneInteger("CTS", "select privacy from csfolder where dkey = " + folderIdS);
		HttpServletRequest request = params.getReqObj();
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		AnnotationsBO annotationsBO = new AnnotationsBO();
		int folderId = 0;
		if (folderIdS != null && !folderIdS.isEmpty()) {
			folderId = Integer.parseInt(folderIdS);
		}
		sUserCode = CurrentESSession.getUserCode();
		JSONObject jobj = new JSONObject();
		String printPdf = "";
		Map annotHash = new HashMap();
		// String[] csDocIdsArray=csDocIdS.split(",");
		org.json.JSONArray csDocIdsArray = new org.json.JSONArray(csDocIdS);
		String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		com.aspose.pdf.Document outputPdf = new com.aspose.pdf.Document();
		for (int ii = 0; ii < csDocIdsArray.length(); ii++) {
			int csDocId = csDocIdsArray.getInt(ii);

			// ESDocAPI docApi = new
			// ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
			ESDocRevision docApi = new ESDocRevision("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
			File pdfFile222 = docApi.getFile();// esDoc.getFile();
			File pdfFile = pdfFile222;
			String originalPdfFileName = pdfFile.getAbsolutePath();
			String newFilenameBase = sUserCode + "_" + UUID.randomUUID().toString();
			String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));
			String fileName = SqlTool.selectOneString("CTS", "select ATTACH_NAME from CTS_ATTACHMENT where "
					+ " dkey in(select recordkey from TAKAMOL_PORTAL..csdocs where dkey= " + csDocId + " )");

			int dd = fileName.lastIndexOf(".");
			String originalAttachmentExtension = ".pdf";
			if (dd > 0) {
				originalAttachmentExtension = fileName.substring(dd);
			}

			if (!originalAttachmentExtension.equalsIgnoreCase(".pdf")) {
				continue;
			}

			if (!".pdf".equals(originalFileExtension.toLowerCase())) {

				TmpFile tmp = AnnotationsBO.getAttachment(docApi);

				originalFileExtension = ".pdf";
				pdfFile = tmp.getFileObject();
			}
			String newFilename = newFilenameBase + originalFileExtension;
			String filePath = request.getServletContext().getRealPath("temp");
			File annotationFile = new File(filePath, newFilename);
			int b = 0;
			/*
			 * try { FileInputStream fs = new FileInputStream(pdfFile.getAbsolutePath());
			 * FileOutputStream os = new FileOutputStream(annotationFile.getAbsolutePath());
			 * while ((b = (byte) fs.read()) != -1) { os.write(b); } os.close(); fs.close();
			 * } catch (Exception E) { E.printStackTrace(); }
			 */
			printPdf = newFilename;
			VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
			PdfReader reader = null;
			PdfStamper stamp = null;
			VFile newPdfFile = null;
			InputStream in = null;
			OutputStream out = null;

			try {
				newPdfFile = new VFile(annotationFile.getAbsolutePath());
				try {
					in = pdfFile1.getInputStream();
					out = newPdfFile.getOutputStream();
				} catch (NumberFormatException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				reader = new PdfReader(in);
				// int n = reader.getNumberOfPages();
				stamp = new PdfStamper(reader, out);
				if (csDocIdsArray.length() < 20) {
					annotHash = annotationsBO.getAnnotations(request, csDocId, "", sUserCode, folderId, ctsDepartmentID,
							ctsUserId);
					Iterator it = annotHash.entrySet().iterator();
					while (it.hasNext()) {
						List<Map> annotsPerPage = new ArrayList<Map>();

						Map.Entry pair = (Map.Entry) it.next();
						System.out.println(pair.getKey() + " = " + pair.getValue());

						String pageNumber = (String) pair.getKey();
						pageNumber = pageNumber.replaceAll("\'", "");
						System.out.println("pageNumber:  " + pageNumber);
						annotsPerPage = (List<Map>) pair.getValue();
						for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
							Map map = (Map) iterator.next();
							AnnotationsPOJO annotation = new AnnotationsPOJO();

							if (map.get("Height") != null)
								annotation.setHeight(map.get("Height") + "");

							if (map.get("Hidden") != null)
								annotation.setHidden(map.get("Hidden") + "");

							if (map.get("Id") != null)
								annotation.setId(map.get("Id") + "");

							if (map.get("ImageByte") != null)
								annotation.setImageByte(map.get("ImageByte") + "");

							if (map.get("ImageName") != null)
								annotation.setImageName(map.get("ImageName") + "");

							if (map.get("Page") != null)
								annotation.setPage(map.get("Page") + "");

							if (map.get("ParentHeight") != null)
								annotation.setParentHeight(map.get("ParentHeight") + "");

							if (map.get("ParentWidth") != null)
								annotation.setParentWidth(map.get("ParentWidth") + "");

							if (map.get("ReadOnly") != null)
								annotation.setReadOnly(map.get("ReadOnly") + "");

							if (map.get("Text") != null)
								annotation.setText(map.get("Text") + "");

							if (map.get("Type") != null)
								annotation.setType(map.get("Type") + "");

							if (map.get("Width") != null)
								annotation.setWidth(map.get("Width") + "");

							if (map.get("X") != null)
								annotation.setX(map.get("X") + "");

							if (map.get("Y") != null)
								annotation.setY(map.get("Y") + "");

							if (map.get("handWritingImageByte") != null)
								annotation.setImageByte(map.get("handWritingImageByte") + "");

							if (map.get("UserId") != null)
								annotation.setCreatedBy(map.get("UserId") + "");
							boolean printTextAnnotation = true;
							if (annotation.getText() != null && !annotation.getText().isEmpty()
									&& (!annotation.getCreatedBy().equals(sUserCode)
											&& annotation.getHidden().equals("true"))) {
								printTextAnnotation = false;
							}
							boolean printImageAnnotation = true;
							if (annotation.getImageName().contains("Hide")
									&& (!annotation.getCreatedBy().equals(sUserCode)
											&& annotation.getHidden().equals("true"))) {
								printImageAnnotation = false;
							}
							if (annotation.getImageByte() != null && !annotation.getImageByte().isEmpty()
									&& printImageAnnotation) {
								System.out.println("annotation.getImageName():  " + annotation.getImageName());
								System.out.println("annotation.getCreatedBy():  " + annotation.getCreatedBy());
								System.out.println("annotation.getHidden():  " + annotation.getHidden());
								System.out.println("sUserCode:  " + sUserCode);
								String ImageByteSt = annotation.getImageByte();
								System.out.println("Image bytes is not empty:  " + ImageByteSt);
								BufferedImage image = null;
								byte[] imageByte;
								BASE64Decoder decoder = new BASE64Decoder();
								imageByte = decoder.decodeBuffer(ImageByteSt.split(",")[1]);
								ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
								image = ImageIO.read(bis);
								bis.close();
								// write the image to a file
								TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
								ImageIO.write(image, "png", tmpfile.getFileObject());
								File barcodeImgFile = tmpfile.getFileObject();
								PdfContentByte over;
								Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
								int i = Integer.parseInt(annotation.getPage());
								float x = 0f, y = 0f;
								over = stamp.getOverContent(i);
								com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
								float pdfHeight = pageSize.getHeight();
								float pdfWidth = pageSize.getWidth();
								float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
								float viewerPageWidth = Float.valueOf(annotation.getParentWidth());
								float annotationHeight = Float.valueOf(annotation.getHeight());
								float annotationWidth = Float.valueOf(annotation.getWidth());
								annotationHeight = annotationHeight * viewerPageHeight;
								annotationWidth = annotationWidth * viewerPageWidth;
								float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
								float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;
								img.scaleAbsoluteWidth(pdfSignatureWidth);
								img.scaleAbsoluteHeight(pdfSignatureHeight);
								if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
									img.scaleToFit(reader.getPageSize(i).getWidth(), img.getScaledHeight());
								}
								float viewerSignatureY = Float.valueOf(annotation.getY());
								viewerSignatureY = viewerSignatureY * viewerPageHeight;
								float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight
										/ viewerPageHeight;
								float viewerSignatureX = Float.valueOf(annotation.getX());
								viewerSignatureX = viewerSignatureX * viewerPageWidth;
								float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
								x = pdfSignatureX;
								// Since the Y ordinate coming from IPAD starts at the upper left position,
								// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
								// Since coordinate system of the viewer starts from the top left, while
								// iTextPDF coordinate system starts from the lower left.
								y = pdfHeight - pdfSignatureY;
								img.setAbsolutePosition(x, y);
								over.addImage(img);
								// }
							} // if condition, if image is there
							else if (annotation.getText() != null && !annotation.getText().isEmpty()
									&& printTextAnnotation) {

								String texttt = URLDecoder.decode(annotation.getText(), "UTF-8");
								System.out.println("Textttttttttttttttttttttttttttttttt:    " + texttt);
								int i = Integer.parseInt(annotation.getPage());
								System.out.println("signature.getPage(): " + i);
								com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
								float pdfHeight = pageSize.getHeight();
								float pdfWidth = pageSize.getWidth();
								float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
								float viewerPageWidth = Float.valueOf(annotation.getParentWidth());
								float annotationHeight = Float.valueOf(annotation.getHeight());
								float annotationWidth = Float.valueOf(annotation.getWidth());
								annotationHeight = annotationHeight * viewerPageHeight;
								annotationWidth = annotationWidth * viewerPageWidth;
								float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
								float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;
								float ratiooo = pdfHeight / viewerPageHeight;
								byte[] imageByte = annotationsBO.convertTextToImage(texttt, pdfSignatureHeight,
										pdfSignatureWidth, filePath, ratiooo);
								BufferedImage image = null;
								ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
								image = ImageIO.read(bis);
								bis.close();
								// write the image to a file
								TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
								ImageIO.write(image, "png", tmpfile.getFileObject());

								// File tmpImage=new File("D:/tmp/out.jpg");
								// ImageIO.write(image, "jpg",tmpImage);
								File barcodeImgFile = tmpfile.getFileObject();
								PdfContentByte over;
								Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
								float x = 0f, y = 0f;
								over = stamp.getOverContent(i);
								float viewerSignatureY = Float.valueOf(annotation.getY());
								viewerSignatureY = viewerSignatureY * viewerPageHeight;
								float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight
										/ viewerPageHeight;
								float viewerSignatureX = Float.valueOf(annotation.getX());
								viewerSignatureX = viewerSignatureX * viewerPageWidth;
								float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
								x = pdfSignatureX;
								// Since the Y ordinate coming from IPAD starts at the upper left position,
								// while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
								// Since coordinate system of the viewer starts from the top left, while
								// iTextPDF coordinate system starts from the lower left.
								y = pdfHeight - pdfSignatureY;
								img.setAbsolutePosition(x, y);
								System.out.println("Addign imageeeee: " + i);
								over.addImage(img);
								// }
							}
						} // for loop All annotations of one page
						it.remove(); // avoids a ConcurrentModificationException
					} // whilee
				}
				stamp.close();
				reader.close();
				reader = null;
				stamp = null;
			} catch (DocumentException de) {
				newPdfFile.delete();
				pdfFile.renameTo(new File(originalPdfFileName));
				throw new IOException(de.getMessage());
			} finally {
				IOUtils.closeQuietly(out);
				if (reader != null) {
					reader.close();
				}

			}
			if (csDocIdsArray.length() < 20) {
				if (transferId != null && !transferId.isEmpty() && transferId != "" && withBarcode.equals("1")
						&& ii == 0) {
					printPdf = filePath + "/" + printPdf;
					GenerateDocumentBarcode sdds = new GenerateDocumentBarcode();
					HashMap map = annotationsBO.getTransferDetails(transferId);
					printPdf = sdds.process(map, printPdf, filePath, "bar_" + newFilename);
					printPdf = "/" + printPdf;
				}
				String cts_without_print_watermark = CurrentESSession.getAttributeString("cts_without_print_watermark",
						"");
				if ((cts_without_print_watermark.equalsIgnoreCase("true")
						|| cts_without_print_watermark.equalsIgnoreCase("1")) && withWatermark.equals("0")) {
					// No Water Mark

				} else {
					if(privacy > 2)
					addWatermark(printPdf, sUserCode, "temp/", "", "", "print");
				}
			}
			File file = new File(url + "temp/" + printPdf);
			InputStream file1 = new FileInputStream(file);
			com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(file1);
			outputPdf.getPages().add(pdfDocument2.getPages());

			annotationsBO.saveAttachmentsPrintLogs(csDocId + "", sUserCode, "PrintAll", withBarcode, withBarcode);
		} // for Loop on csdocs array

		File newfile = new File(url + "temp/" + "outPut" + UUID.randomUUID().toString() + ".pdf");
		OutputStream foos = new FileOutputStream(newfile);
		outputPdf.save(foos);
		foos.flush();
		foos.close();
		String filename = newfile.getName();

		jobj.put("pdfUrl", filename);

		jsonRet.put("dataa", jobj.toString());

		processJsonO(jsonRet);
	}

	public void cmd_approvedocument() throws Exception {
		org.json.JSONObject result = new org.json.JSONObject();
		result.put("Status", "Success");
		DBUtil db = null;
		String data = getParamS("data", "");
		JSONObject mainObj = new JSONObject(data);
		boolean canGenerateInternal = true;
		boolean isReplyLetter = false;
		String folderIds = mainObj.getString("folderId");
		int userId = mainObj.getInt("userId");
		String attachmentIds = mainObj.getString("attachmentId");
		String transferIds = mainObj.getString("transferId");
		String csDocOldIds = mainObj.getString("itemId");
		int attachmentId = 0;
		int transferId = 0;
		int csDocOldId = 0;
		int folderId = 0;
		if (attachmentIds != null && !attachmentIds.isEmpty()) {
			attachmentId = Integer.parseInt(attachmentIds);
		}
		if (transferIds != null && !transferIds.isEmpty()) {
			transferId = Integer.parseInt(transferIds);
		}
		if (csDocOldIds != null && !csDocOldIds.isEmpty()) {
			csDocOldId = Integer.parseInt(csDocOldIds);
		}
		if (folderIds != null && !folderIds.isEmpty()) {
			folderId = Integer.parseInt(folderIds);
		}
		String language = mainObj.getString("language");
		String usercode = CurrentESSession.getUserCode();
		String recipients = "";
		String multipleLetter = "";
		Document pdfDocument1 = new Document();
		Document pdfDocument2 = new Document();
		try {
			db = new DBUtil("CTS");
			JSONObject objres = checkApprovePermission(folderId, userId, attachmentId, db);
			String hasPermission = (String) objres.get("hasPermission");
			String serial = (String) objres.get("serial");
			String documentCategoryId = (String) objres.get("document_category_id");
			String viewName = (String) objres.get("viewName");
			String referenceNumber = (String) objres.get("referenceNumber");
			if (hasPermission.equals("true"))// If No permission return Error
			{
				boolean documentRegistered = true;
				if (serial.equals("1S"))// Checking Letter Type-- Radd or InternalDraft
				{
					if (StringUtils.isEmpty(referenceNumber)) {
						documentRegistered = false;
					}
				} else {
					isReplyLetter = true;
				}

				if (documentRegistered)// If Document is not Registered ,return Error
				{
					boolean isAttachmentTemplate = StringUtils.isNotEmpty(documentCategoryId);
					ESDocRecordAPI record = new ESDocRecordAPI(Template.DB_NAME, Template.TABLE_NAME,
							documentCategoryId);
					String templatePath = "";
					String ext = "";
					File templateFile = null;
					AnnotationsBO annotationsBO = new AnnotationsBO();
					UserAPI userAPI = new UserAPI(userId);
					JSONArray allSignatures = annotationsBO
							.getAllSignaturesWithoutStamps(userAPI.getUser().getUserCode());
					JSONArray bookmarkKeys = new JSONArray();
					JSONArray bookmarkValues = new JSONArray();
					List<Integer> pagesSignatureAdded = new ArrayList<>();

					if (allSignatures.length() > 0)// If User Does Not have Signature,return Error
					{
						if (record != null) {
							ESDoc[] docs = ESDoc.fromRecord(record, null);
							CTSCESDocAPI esdoc1 = null;
							esdoc1 = new CTSCESDocAPI(docs[0]);
							File f = esdoc1.getFile();
							JSONObject Jobj = null;
							if (f.exists()) {
								ext = f.getName().substring(f.getName().lastIndexOf("."));
								if (ext.toLowerCase().equals(".doc") || ext.toLowerCase().equals(".docx")) {
									templatePath = esdoc1.getFile().getAbsolutePath();
								}
							}
						}

						if (isAttachmentTemplate && !templatePath.isEmpty()) {
							org.json.JSONObject keyValuesObj = new org.json.JSONObject();

							if (isReplyLetter) {
								Template template = new Template();
								keyValuesObj = template.populateBookmarksAskeyValues(templatePath, serial,
										documentCategoryId, viewName, null);
							} else {
								ReplyTemplate replyTemplate = new ReplyTemplate();
								keyValuesObj = replyTemplate.populateBookmarksAskeyValues(templatePath,
										String.valueOf(folderId), documentCategoryId, viewName, null);
							}
							bookmarkKeys = keyValuesObj.getJSONArray("keys");
							bookmarkValues = keyValuesObj.getJSONArray("values");
							templateFile = new File(templatePath);
							for (int i = 0; i < bookmarkKeys.length(); i++) {
								String key = bookmarkKeys.getString(i);
								String value = bookmarkValues.getString(i);
								if (key.equalsIgnoreCase("RECIPIENT_ENTITIES")) {
									recipients = value;
								} else if (key.equalsIgnoreCase("MULTIPLE_LETTER")) {

									multipleLetter = value;

								}
							}
						} else {
							canGenerateInternal = false;
						}

						if (canGenerateInternal && !isReplyLetter) // For Internal Draft
						{
							org.json.JSONObject generatedDoc = generateInternalCorrespondenceFromDraft(folderId,
									transferId);
							result.put("newDocId", generatedDoc.get("documentId"));
							result.put("newTransferId", generatedDoc.get("transferId"));

							if (isAttachmentTemplate && !templatePath.isEmpty()) {
								TmpFile tmpFile = TmpFile.createNew("generated", "pdf", true);
								if (multipleLetter != null && multipleLetter.equals("1")) { // For Multiple Letters

									String recipientsArr[] = recipients.split("<tr>");
									int page = 1;
									for (int r = 1; r < recipientsArr.length; r++) {
										String recipt = recipientsArr[0];
										if (r == recipientsArr.length - 1) {
											recipt = recipt + "<tr>" + recipientsArr[r];
										} else {
											recipt = recipt + "<tr>" + recipientsArr[r] + "</tbody></table>";

										}
										DocumentBuilder buildert = null;
										com.aspose.words.Document doct = null;
										// File templateFile = new File(templatePath);
										// TmpFile tmpfiletr = TmpFile.createNew(UUID.randomUUID().toString(), "."+ext,
										// true);
										// Files.copy(templateFile, tmpfiletr.getFileObject());
										doct = new com.aspose.words.Document(templateFile.getCanonicalPath());
										buildert = new DocumentBuilder(doct);
										Utility.addBookmarkValueToBuilder(buildert, "RECIPIENT_ENTITIES", recipt);
							//			Utility.addBookmarkValueToBuilder(buildert, "REFERENCE_NUMBER",
							//					generatedDoc.getString("REFERENCE_NUMBER"));
										for (int i = 0; i < bookmarkKeys.length(); i++) {
											String key = bookmarkKeys.getString(i);
											if (!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER")) {

											} else if ("CREATION_DATE_HIJRI".equals(key)) {
												Calendar cal = Calendar.getInstance();
												SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
												String gregorianDate = dateFormat.format(cal.getTime());
												String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
												Utility.addBookmarkValueToBuilder(buildert, key, hijriDate);
											} else {
												String value = bookmarkValues.getString(i);
												if (key.equalsIgnoreCase("RECIPIENT_ENTITIES")) {

												} else if (key.equalsIgnoreCase("MULTIPLE_LETTER")) {

												} else {
													Utility.addBookmarkValueToBuilder(buildert, key, value);
												}
											}
										}
										int isSignatureAdded = SqlTool.selectOneInteger("CTS",
												"select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "
														+ attachmentId + " "
														+ "and sign_type = 'signature' and USERCODE='" + usercode
														+ "' and PAGE='" + page + "'");
										if (isSignatureAdded == 0) {
											String base64Signature = "";
											for (int i = 0; i < allSignatures.length(); i++) {
												String signatureStr = allSignatures.getString(i);
												org.json.JSONObject signatureObj = new org.json.JSONObject(
														signatureStr);
												base64Signature = signatureObj.getString("imageBase64");
											}
											// Add signature
											buildert.moveToBookmark("SIGNATURE");
											byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
											com.aspose.words.Shape shape = buildert.insertImage(decodedImage);
											// builder.insertBreak(BreakType.LINE_BREAK);

											shape.setWrapType(WrapType.NONE);
											shape.setBehindText(true);
											shape.setHorizontalAlignment(2);
											shape.setVerticalAlignment(2);
											pagesSignatureAdded.add(page);
										}

										TmpFile tmpfilet = TmpFile.createNew(UUID.randomUUID().toString(), ".pdf",
												true);
										com.aspose.words.PdfSaveOptions optionst = new com.aspose.words.PdfSaveOptions();
										optionst.setNumeralFormat(1);

										doct.save(tmpfilet.getFileObject().getCanonicalPath(), optionst);

										if (r == 1) {
											pdfDocument1 = new Document(tmpfilet.getFileObject().getPath());
										} else {
											pdfDocument2 = new Document(tmpfilet.getFileObject().getPath());
											pdfDocument1.getPages().insert(r, pdfDocument2.getPages());

										}
										page++;
									}

									pdfDocument1.save(tmpFile.getFileObject().getAbsolutePath());

								} else { // For Single Letter

									DocumentBuilder builder = null;
									com.aspose.words.Document doc = null;
									doc = new com.aspose.words.Document(templateFile.getCanonicalPath());
									builder = new DocumentBuilder(doc);

									for (int i = 0; i < bookmarkKeys.length(); i++) {
										String key = bookmarkKeys.getString(i);
										if (!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER")) {

										} else if ("CREATION_DATE_HIJRI".equals(key)) {
											Calendar cal = Calendar.getInstance();
											SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
											String gregorianDate = dateFormat.format(cal.getTime());
											String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
											Utility.addBookmarkValueToBuilder(builder, key, hijriDate);
										} else {
											String value = bookmarkValues.getString(i);
											if (key.equalsIgnoreCase("RECIPIENT_ENTITIES")) {

											} else if (key.equalsIgnoreCase("MULTIPLE_LETTER")) {

											} else {
												Utility.addBookmarkValueToBuilder(builder, key, value);
											}
										}
									}
									int isSignatureAdded = SqlTool.selectOneInteger("CTS",
											"select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "
													+ attachmentId + " " + "and sign_type = 'signature' and USERCODE='"
													+ usercode + "'");
									if (isSignatureAdded == 0) {
										String base64Signature = "";
										for (int i = 0; i < allSignatures.length(); i++) {
											String signatureStr = allSignatures.getString(i);
											org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
											base64Signature = signatureObj.getString("imageBase64");
										}
										// Add signature
										builder.moveToBookmark("SIGNATURE");
										byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
										com.aspose.words.Shape shape = builder.insertImage(decodedImage);
										// builder.insertBreak(BreakType.LINE_BREAK);

										shape.setWrapType(WrapType.NONE);
										shape.setBehindText(true);
										shape.setHorizontalAlignment(2);
										shape.setVerticalAlignment(2);
										pagesSignatureAdded.add(1);
									}
							//		Utility.addBookmarkValueToBuilder(builder, "REFERENCE_NUMBER",
							//				generatedDoc.getString("REFERENCE_NUMBER"));
									Utility.addBookmarkValueToBuilder(builder, "RECIPIENT_ENTITIES", recipients);
									com.aspose.words.PdfSaveOptions options = new com.aspose.words.PdfSaveOptions();
									options.setNumeralFormat(1);
									doc.save(tmpFile.getFileObject().getCanonicalPath(), options);
								}

								ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", attachmentId + "");
								ESDoc[] docs = ESDoc.fromRecord(docRec);

								ESDoc lastDoc = null;
								for (ESDoc esdoc : docs) {
									lastDoc = esdoc;
								}

								ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
								ESDocParams docParams = new ESDocParams(tmpFile.getFileObject());
								docParams.setDocName(lastDoc.getDocName());
								docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
								docParams.setUser(usercode);

								try {
									docAPI.lock();
									docAPI.addRevision(docParams);
								} catch (Exception e) {
									e.printStackTrace();
								} finally {
									docAPI.unlock();
								}

								// Add signatures and ta2shira annotations on the resulted PDF.
								annotationsBO.burnPreviousSignatures(usercode, Integer.valueOf(attachmentId),
										Integer.valueOf(docAPI.getLatestRevision().getId()), db);

								// Linking Attachment to new Correspondence
								JSONObject objj = copyDraftAttachmentsToOriginal(folderId + "",
										generatedDoc.getString("documentId"), generatedDoc.getString("transferId"));
								String latestAttachmentId = (String) objj.get("attachmentId");
								String latestcsdocId = (String) objj.get("csdocId");

								// Saving signature logs for new Added Signature
								for (Iterator<Integer> iterator = pagesSignatureAdded.iterator(); iterator.hasNext();) {
									int page = (Integer) iterator.next();
									annotationsBO.saveAttachmentsSignatureLogs(latestAttachmentId, latestcsdocId,
											usercode, "signature", page);
								}

								// Add Old signature logs for new Added Attachment
								annotationsBO.addPeriviousSignatureLogs(latestcsdocId, latestAttachmentId,
										attachmentId + "", db);

								// Adding Old Annotations
								annotationsBO.updateAllAnnotationsAfterReply(csDocOldId + "", latestcsdocId,
										latestAttachmentId, db);

								// Update Approval Status of Attachment
								annotationsBO.updateAttachmentApprovalStatus(attachmentId + "", db);
							}
						} else if (canGenerateInternal && isReplyLetter) // For Radd
						{

							if (isAttachmentTemplate && !templatePath.isEmpty()) {
								generateReplytoLastTransfer(folderId + "", transferId + "");
								TmpFile tmpFile = TmpFile.createNew("generated", "pdf", true);

								if (multipleLetter != null && multipleLetter.equals("1")) { // For Multiple Letters

									String recipientsArr[] = recipients.split("<tr>");
									int page = 1;
									for (int r = 1; r < recipientsArr.length; r++) {
										String recipt = recipientsArr[0];
										if (r == recipientsArr.length - 1) {
											recipt = recipt + "<tr>" + recipientsArr[r];
										} else {
											recipt = recipt + "<tr>" + recipientsArr[r] + "</tbody></table>";

										}
										DocumentBuilder buildert = null;
										com.aspose.words.Document doct = null;
										doct = new com.aspose.words.Document(templateFile.getCanonicalPath());
										buildert = new DocumentBuilder(doct);
										Utility.addBookmarkValueToBuilder(buildert, "RECIPIENT_ENTITIES", recipt);
										for (int i = 0; i < bookmarkKeys.length(); i++) {
											String key = bookmarkKeys.getString(i);
											if (!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER")) {

											} else if ("CREATION_DATE_HIJRI".equals(key)) {
												Calendar cal = Calendar.getInstance();
												SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
												String gregorianDate = dateFormat.format(cal.getTime());
												String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
												Utility.addBookmarkValueToBuilder(buildert, key, hijriDate);
											} else {
												String value = bookmarkValues.getString(i);
												if (key.equalsIgnoreCase("RECIPIENT_ENTITIES")) {

												} else if (key.equalsIgnoreCase("MULTIPLE_LETTER")) {

												} else {
													Utility.addBookmarkValueToBuilder(buildert, key, value);
												}
											}
										}
										int isSignatureAdded = SqlTool.selectOneInteger("CTS",
												"select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "
														+ attachmentId + " "
														+ "and sign_type = 'signature' and USERCODE='" + usercode
														+ "' and PAGE='" + page + "'");
										if (isSignatureAdded == 0) {
											String base64Signature = "";
											for (int i = 0; i < allSignatures.length(); i++) {
												String signatureStr = allSignatures.getString(i);
												org.json.JSONObject signatureObj = new org.json.JSONObject(
														signatureStr);
												base64Signature = signatureObj.getString("imageBase64");
											}
											// Add signature
											buildert.moveToBookmark("SIGNATURE");
											byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
											com.aspose.words.Shape shape = buildert.insertImage(decodedImage);
											// builder.insertBreak(BreakType.LINE_BREAK);

											shape.setWrapType(WrapType.NONE);
											shape.setBehindText(true);
											shape.setHorizontalAlignment(2);
											shape.setVerticalAlignment(2);
											pagesSignatureAdded.add(page);
										}

										TmpFile tmpfilet = TmpFile.createNew(UUID.randomUUID().toString(), ".pdf",
												true);
										com.aspose.words.PdfSaveOptions optionst = new com.aspose.words.PdfSaveOptions();
										optionst.setNumeralFormat(1);

										doct.save(tmpfilet.getFileObject().getCanonicalPath(), optionst);

										if (r == 1) {
											pdfDocument1 = new Document(tmpfilet.getFileObject().getPath());
										} else {
											pdfDocument2 = new Document(tmpfilet.getFileObject().getPath());
											pdfDocument1.getPages().insert(r, pdfDocument2.getPages());

										}
										page++;
									}

									pdfDocument1.save(tmpFile.getFileObject().getAbsolutePath());

								} else { /// For Single LEtter

									DocumentBuilder builder = null;
									com.aspose.words.Document doc = null;
									doc = new com.aspose.words.Document(templateFile.getCanonicalPath());
									builder = new DocumentBuilder(doc);

									for (int i = 0; i < bookmarkKeys.length(); i++) {
										String key = bookmarkKeys.getString(i);
										if (!isReplyLetter && key.equalsIgnoreCase("REFERENCE_NUMBER")) {

										} else if ("CREATION_DATE_HIJRI".equals(key)) {
											Calendar cal = Calendar.getInstance();
											SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
											String gregorianDate = dateFormat.format(cal.getTime());
											String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
											Utility.addBookmarkValueToBuilder(builder, key, hijriDate);
										} else {
											String value = bookmarkValues.getString(i);
											if (key.equalsIgnoreCase("RECIPIENT_ENTITIES")) {

											} else if (key.equalsIgnoreCase("MULTIPLE_LETTER")) {

											} else {
												Utility.addBookmarkValueToBuilder(builder, key, value);
											}

										}
									}
									int isSignatureAdded = SqlTool.selectOneInteger("CTS",
											"select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "
													+ attachmentId + " " + "and sign_type = 'signature' and USERCODE='"
													+ usercode + "'");
									if (isSignatureAdded == 0) {

										String base64Signature = "";
										for (int i = 0; i < allSignatures.length(); i++) {
											String signatureStr = allSignatures.getString(i);
											org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
											base64Signature = signatureObj.getString("imageBase64");
										}
										// Add signature
										builder.moveToBookmark("SIGNATURE");
										byte[] decodedImage = Base64.getDecoder().decode(base64Signature);
										com.aspose.words.Shape shape = builder.insertImage(decodedImage);
										// builder.insertBreak(BreakType.LINE_BREAK);

										shape.setWrapType(WrapType.NONE);
										shape.setBehindText(true);
										shape.setHorizontalAlignment(2);
										shape.setVerticalAlignment(2);
										pagesSignatureAdded.add(1);
									}

									Utility.addBookmarkValueToBuilder(builder, "RECIPIENT_ENTITIES", recipients);
									com.aspose.words.PdfSaveOptions options = new com.aspose.words.PdfSaveOptions();
									options.setNumeralFormat(1);
									doc.save(tmpFile.getFileObject().getCanonicalPath(), options);
								}

								ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", attachmentId + "");
								ESDoc[] docs = ESDoc.fromRecord(docRec);

								ESDoc lastDoc = null;
								for (ESDoc esdoc : docs) {
									lastDoc = esdoc;
								}

								ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
								ESDocParams docParams = new ESDocParams(tmpFile.getFileObject());
								docParams.setDocName(lastDoc.getDocName());
								docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
								docParams.setUser(usercode);

								try {
									docAPI.lock();
									docAPI.addRevision(docParams);
								} catch (Exception e) {
									e.printStackTrace();
								} finally {
									docAPI.unlock();
								}

								// Add signatures and ta2shira annotations on the resulted PDF.

								String latestcsdocId = annotationsBO.burnPreviousSignatures(usercode,
										Integer.valueOf(attachmentId),
										Integer.valueOf(docAPI.getLatestRevision().getId()), db);
								if (latestcsdocId.isEmpty()) {
									latestcsdocId = docAPI.getLatestRevision().getId();
								}

								// Saving signature logs for new Added Signature
								for (Iterator<Integer> iterator = pagesSignatureAdded.iterator(); iterator.hasNext();) {
									int page = (Integer) iterator.next();
									annotationsBO.saveAttachmentsSignatureLogs(attachmentId + "", latestcsdocId,
											usercode, "signature", page);
								}

								// Adding Old Annotations
								annotationsBO.updateAllAnnotationsAfterReply(csDocOldId + "", latestcsdocId,
										attachmentId + "", db);

								// Update Approval Status of Attachment
								annotationsBO.updateAttachmentApprovalStatus(attachmentId + "", db);
							}
						}
					} else {
						result.put("Status", "Failure");
						result.put("Message", clsStaticData.transKeyWord("noSignaturesToApprove", language));

					}
				} else {
					result.put("Status", "Failure");
					result.put("Message", clsStaticData.transKeyWord("documentNotRegistered", language));
				}
			} else {
				// canGenerateInternalDoc = false;
				result.put("Status", "Failure");
				result.put("Message", clsStaticData.transKeyWord("noApprovePermission", language));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
			pdfDocument1.close();
			pdfDocument2.close();
		}
		
		try
		{
		//	if(result.get("Status") !="Failure")
			CTSMail.sendMailForApproveDocument(data);
		}
		catch(Exception ex)
		{
			// Ignore the exception as it is printed out inside the sendMailForApproveDocument() method.
		}
		
		processJsonO(result);
	}

	public void cmd_haspermissiontoapprove() throws Exception {
		DBUtil db = null;
		String hasPermission = "false";
		try {
			db = new DBUtil("CTS");
			String documentIds = getParamS("folderId", "");
			String userIds = getParamS("userId", "");
			String attachmentIds = getParamS("attachmentId", "");
			int documentId = 0;
			int userId = 0;
			int attachmentId = 0;
			if (documentIds != null && !documentIds.isEmpty()) {
				documentId = Integer.parseInt(documentIds);
			}
			if (userIds != null && !userIds.isEmpty()) {
				userId = Integer.parseInt(userIds);
			}
			if (attachmentIds != null && !attachmentIds.isEmpty()) {
				attachmentId = Integer.parseInt(attachmentIds);
			}
			JSONObject objj = checkApprovePermission(documentId, userId, attachmentId, db);
			hasPermission = (String) objj.get("hasPermission");

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.close(db);
		}
		processString(hasPermission);

	}

	private org.json.JSONObject generateInternalCorrespondenceFromDraft(int documentId, int transferId)
			throws Exception {

		org.json.JSONObject jsonRet = null;
		DBUtil db = null;

		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);

			jsonRet = new org.json.JSONObject();

			LinkDAO linkDao = new LinkDAO(db);

			SqlTool.execute("CTS", "update CTS_TRANSFER set transfer_status = 'Closed',CLOSEDBY_ID = 'link' "
					+ "where folder_id = " + documentId + " and transfer_type= 'TO'");
			Correspondence.completeMainCorrespondence(documentId + "");

			Map<String, String> draftMetadata = new HashMap<String, String>();
			SqlTool.selectOneRecordToMap("CTS", "select * from csfolder where dkey = " + documentId, draftMetadata);

			Map<String, String> metadata = new HashMap<String, String>();
			metadata.put("LABEL", draftMetadata.get("LABEL"));
			metadata.put("TYPE", "Internal");
			metadata.put("PRIVACY", draftMetadata.get("PRIVACY"));
			metadata.put("PRIORITY", draftMetadata.get("PRIORITY"));
			metadata.put("IMPORTANCE", draftMetadata.get("IMPORTANCE"));
			metadata.put("SECRECY", draftMetadata.get("SECRECY"));
			metadata.put("ATTACHMENT_DESCRIPTION", draftMetadata.get("ATTACHMENT_DESCRIPTION"));
			metadata.put("SERVICE_TYPE", draftMetadata.get("SERVICE_TYPE"));
			metadata.put("MAIN_SUBJECT", draftMetadata.get("MAIN_SUBJECT"));
			metadata.put("BODY", draftMetadata.get("BODY"));
			metadata.put("STATUS", "Created");
			metadata.put("CCINTERNAL", draftMetadata.get("CCINTERNAL"));

			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

			String gregorianDate = dateFormat.format(cal.getTime());
			String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
			metadata.put("CREATION_DATE", gregorianDate);
			metadata.put("RECEIVE_DATE", gregorianDate);
			metadata.put("FOLDER_DUEDATE", gregorianDate);
			metadata.put("CREATION_DATE_HIJRI", hijriDate);
			metadata.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());

			String roleName = CurrentCTSPreferences.getUserDepartement();
			RoleAPI rapi = new RoleAPI(roleName);
			String orgId = String.valueOf(rapi.getRole().getRoleID());
			metadata.put("SOURCE", orgId);

			CorrespondenceBO correspondenceBO = new CorrespondenceBO();
			org.json.JSONObject newDocObj = correspondenceBO.createDraftCorrespondence(metadata);
			String newDocId = newDocObj.getString("documentId");
			String newTransferId = newDocObj.getString("transferId");

			// Copy links and persons
			List<Map<String, String>> links = new ArrayList<Map<String, String>>();
			// M3AMER Link Internal Draft to Iternal
			// Map<String,String> linkId = new HashMap<String, String>();
			// linkId.put("LINKED_FOLDER_ID", documentId);
			// linkId.put("LINKED_FOLDER_TYPE", "6");
			// linkId.put("ISLINKED", "0");
			//
			// links.add(linkId);
			JSONArray personsArr = new JSONArray();
			DBUtil dbUtil = null;
			ResultSet rs = null;
			try {
				dbUtil = new DBUtil("CTS");
				rs = dbUtil.execQuery(
						"select LINKED_FOLDER_ID, LINKED_FOLDER_TYPE, ISLINKED from cts_folder_link where folder_id = "
								+ documentId);
				while (rs.next()) {
					Map<String, String> link = new HashMap<String, String>();
					link.put("LINKED_FOLDER_ID", rs.getString("LINKED_FOLDER_ID"));
					link.put("LINKED_FOLDER_TYPE", rs.getString("LINKED_FOLDER_TYPE"));
					link.put("ISLINKED", rs.getString("ISLINKED"));

					links.add(link);
				}
				DBUtil.closeRS(rs);

				rs = dbUtil.execQuery("select * from cts_persons where folder_id = " + documentId);
				while (rs.next()) {
					org.json.JSONObject personObj = new org.json.JSONObject();
					// personObj.put("name", rs.getString("PERSON_NAME"));
					// personObj.put("nationalId", rs.getString("PERSON_NATIONAL_ID"));
					// personObj.put("mobile", rs.getString("PERSON_MOBILE_NUM"));
					// personObj.put("nationality", rs.getString("NATIONALITY"));

					personsArr.put(personObj);
				}
			} catch (Exception ex) {
				ex.printStackTrace();
			} finally {
				DBUtil.closeRS(rs);
				DBUtil.close(dbUtil);
			}

			org.json.JSONObject origDocObj = correspondenceBO.registerDocument(newDocId, metadata, null, links, false,
					personsArr, null);
			correspondenceBO.addLinkedDocs(newDocId, links, linkDao);

			int dkey = Integer.valueOf(newTransferId);
			HashMap<String, Object> hashOld = new HashMap<>();
			TransferDAO dao = new TransferDAO(db);
			boolean oldTransfer = dao.getTransferDetails(hashOld, Integer.valueOf(transferId));
			if (oldTransfer) {
				TransferInsertVO theNVO = prepareReplyObject(hashOld);
				theNVO.setFOLDER_ID(Integer.valueOf(newDocId));
				theNVO.setPARENT_TRANSFER(dkey + "");
				List<TransferInsertVO> a = new ArrayList();
				a.add(theNVO);
				dao.createOneTransfers(a);
			}
			db.commit();
			db.setAutoCommit(true);

			jsonRet.put("transferId", newTransferId);
			jsonRet.put("documentId", newDocId);
			jsonRet.put("REFERENCE_NUMBER", origDocObj.getString("REFERENCE_NUMBER"));

			return jsonRet;
		} catch (Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	private JSONObject copyDraftAttachmentsToOriginal(String oldDocId, String newDocId, String newTransferId)
			throws JSONException {
		String attachmentId = "";
		String csdocId = "";
		JSONObject obj = new JSONObject();
		try {
			// add attachments
			Attachment att = new Attachment();
			List<Attachment> attRec = att.getAttachementByFoldIdOnly(oldDocId);

			if (attRec.size() > 0) {
				for (int i = 0; i < attRec.size(); i++) {
					Attachment a = new Attachment();

					a.setAttribute(Attachment.Table.FOLDERID, newDocId);
					if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
						a.setAttribute(Attachment.Table.TRANSFERID, "");
					} else {
						a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
					}

					a.setAttribute(Attachment.Table.TAG, attRec.get(i).getAttribute(Attachment.Table.TAG).toString());
					a.setAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID,
							attRec.get(i).getAttribute(Attachment.Table.DOCUMENT_CATEGORY_ID));
					a.setAttribute(Attachment.Table.ATTACH_NAME,
							attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));
					String attachType = "";
					if (attRec.get(i).getAttribute(Attachment.Table.TAG).toString().equalsIgnoreCase("1S")) {
						attachType = "C";
					} else {
						attachType = "A";
					}
					a.setAttribute(Attachment.Table.ATTACH_TYPE, attachType);
					a.setAttribute(Attachment.Table.CREATED_BY, CurrentESSession.getAttributeString("ctsUserId", ""));
					a.setAttribute(Attachment.Table.ROLEKEY,
							CurrentESSession.getAttributeString("ctsDepartmentID", ""));
					a.setAttribute(Attachment.Table.BRANCH_ID, CurrentESSession.getAttributeString("branch_id", ""));

					a.save();
					attachmentId = a.getID();
					es.cls.doc.ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
					String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
					ESDocParams edp = new ESDocParams(sourceuri);
					a.attach(edp);
					csdocId = a.getAttachedFiles()[0].getId();
					if (!StringUtils.isEmpty(String.valueOf(attRec.get(i).getAttribute("VIEW_NAME")))) {
						// Add attachment details for the template attachment
						Document document = new Document(docApi[0].getLatestRevision().getFile().getCanonicalPath());
						int nbPages = document.getPages().size();
						// String description = draftMetadata.get("TEMPLATE_LABEL");

						Record record = new Record("CTS", "CTS_ATTACHMENT_PAGES_DETAIL");
						Hashtable<String, Object> meta = new Hashtable<String, Object>();
						meta.put("ATTACHMENT_ID", String.valueOf(a.getAttribute("DKEY")));
						meta.put("PAGES", String.valueOf(nbPages));
						meta.put("SUBJECT", "Template");

						record.addRecord(meta, new UpdateLinksAndFT());
						record.execute(new UpdateLinksAndFT());
					} else {
						// Update the attachment details of the old attachment
						DBUtil dbUtil2 = null;
						ResultSet rs2 = null;
						try {
							dbUtil2 = new DBUtil("CTS");
							String sql = "select * from CTS_ATTACHMENT_PAGES_DETAIL where attachment_id = "
									+ attRec.get(i).getAttribute(Attachment.Table.DKEY);
							rs2 = dbUtil2.execQuery(sql);

							Record record = new Record("CTS", "CTS_ATTACHMENT_PAGES_DETAIL");
							while (rs2.next()) {
								String pages = rs2.getString("PAGES");
								String subject = rs2.getString("SUBJECT");

								Hashtable<String, Object> meta = new Hashtable<String, Object>();
								meta.put("ATTACHMENT_ID", String.valueOf(a.getAttribute("DKEY")));
								meta.put("PAGES", pages);
								meta.put("SUBJECT", subject);

								record.addRecord(meta, new UpdateLinksAndFT());
							}
							record.execute(new UpdateLinksAndFT());
						} catch (Exception ex) {
							ex.printStackTrace();
						} finally {
							DBUtil.closeRS(rs2);
							DBUtil.close(dbUtil2);
						}
					}
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		obj.put("attachmentId", attachmentId);
		obj.put("csdocId", csdocId);
		return obj;
	}

	private JSONObject checkApprovePermission(int documentId, int userId, int attachmentId, DBUtil db)
			throws JSONException {
		boolean hasPermission = false;
		String serial = "";
		String document_category_id = "";
		String viewName = "";
		String referenceNumber = "";
		String draftApproveDept = "0";
		JSONObject obj = new JSONObject();
		ResultSet res = null;
		ResultSet res2 = null;
		try {

			res = db.execQuery(
					"select SERIAL, DOCUMENT_CATEGORY_ID,VIEW_NAME from CTS_ATTACHMENT where dkey = " + attachmentId);
			while (res.next()) {
				serial = res.getString("SERIAL");
				document_category_id = res.getString("DOCUMENT_CATEGORY_ID");
				viewName = res.getString("VIEW_NAME");
			}
			DBUtil.closeRS(res);
			if (serial != null && !serial.isEmpty()) {
				if (serial.equals("1S")) {
					res2 = db.execQuery(
							"select DRAFT_APPROVE_DEPT,REFERENCE_NUMBER, DOCUMENT_CATEGORY_ID,TEMPLATE_VIEW AS VIEW_NAME from csfolder where dkey = "
									+ documentId);
					while (res2.next()) {
						draftApproveDept = res2.getString("DRAFT_APPROVE_DEPT");
						document_category_id = res2.getString("DOCUMENT_CATEGORY_ID");
						viewName = res2.getString("VIEW_NAME");
						referenceNumber = res2.getString("REFERENCE_NUMBER");
					}
					DBUtil.closeRS(res2);
				} else {
					res2 = db.execQuery("select DRAFT_APPROVE_DEPT from CSFOLDER_TEMPLATE where dkey = " + serial);
					while (res2.next()) {
						draftApproveDept = res2.getString("DRAFT_APPROVE_DEPT");
					}
					DBUtil.closeRS(res2);
				}

				// select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id =
				// "+attachmentId+" and sign_type = 'signature'
				if (draftApproveDept != null && !draftApproveDept.isEmpty()) {
					int draftApproveDeptInt = Integer.valueOf(draftApproveDept);
					int currentDept = Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", ""));

					String isManager = CurrentESSession.getAttributeString("cts_user_is_manager", "false");
					hasPermission = currentDept == draftApproveDeptInt
							&& (isManager.equalsIgnoreCase("true") || isManager.equalsIgnoreCase("1"));
				}
			}

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.closeRS(res2);
		}
		obj.put("hasPermission", String.valueOf(hasPermission));
		obj.put("serial", serial);
		obj.put("document_category_id", document_category_id);
		obj.put("viewName", viewName);
		obj.put("referenceNumber", referenceNumber);
		return obj;
	}

	private String convertWordToPDFIIS(String docPath) {
		String result = "";
		String url = "http://localhost:8090/api/wordtopdf/converttopdf?path=" + docPath;
		try {
			URL obj = new URL(url);
			HttpURLConnection con = (HttpURLConnection) obj.openConnection();
			con.setReadTimeout(15000);
			con.setConnectTimeout(15000);
			con.setRequestMethod("POST");
			con.setDoInput(true);
			con.setDoOutput(true);
			con.getOutputStream().close();

			int responseCode = con.getResponseCode();
			if (responseCode == HttpURLConnection.HTTP_OK) {
				BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
				String inputLine;
				StringBuilder response = new StringBuilder();
				while ((inputLine = in.readLine()) != null) {
					response.append(inputLine);
				}
				in.close();

				result = response.toString();
			} else {
				System.out.println("GET request not worked");
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}

		return result;
	}

	public TransferInsertVO prepareReplyObject(HashMap<String, Object> theOldVO) throws Exception {

		TransferInsertVO theNVO = new TransferInsertVO();
		theNVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
		theNVO.setTRANSFER_FROM_DEPT(CurrentESSession.getAttributeString("ctsDepartment", ""));
		theNVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
		theNVO.setTRANSFER_FROM_DEPT_ID(Integer.valueOf(CurrentESSession.getAttributeString("ctsDepartmentID", "")));
		theNVO.setTRANSFER_FROM_BRANCH_ID(Integer.valueOf(CurrentESSession.getAttributeString("branch_id", "")));

		theNVO.setTRANSFER_TO((String) theOldVO.get("TRANSFER_FROM"));
		theNVO.setTRANSFER_TO_ID((String) theOldVO.get("TRANSFER_FROM_ID"));
		theNVO.setTRANSFER_TO_DEPT((String) theOldVO.get("TRANSFER_FROM_DEPT"));
		theNVO.setTRANSFER_TO_DEPT_ID(Integer.valueOf((String) theOldVO.get("TRANSFER_FROM_DEPT_ID")));
		theNVO.setTRANSFER_TO_BRANCH_ID(Integer.valueOf((String) theOldVO.get("TRANSFER_FROM_BRANCH_ID")));
		theNVO.setTRANSFER_BY(CurrentESSession.getUserCode());

		theNVO.setISEXTERNAL(Integer.valueOf((String) theOldVO.get("ISEXTERNAL")));
		theNVO.setIS_ELECTRONIC((String) theOldVO.get("IS_ELECTRONIC"));
		theNVO.setTRANSFER_TYPE((String) theOldVO.get("TRANSFER_TYPE"));

		DateFormat dateFormat = new SimpleDateFormat("HH:mm:ss");
		Calendar cal = Calendar.getInstance();
		Date sysdate = new Date(cal.getTimeInMillis());
		String hijri_date = PSDManager.getHijriDate(sysdate, "dd-mm-yyyy");
		theNVO.setTRANSFER_TIME(dateFormat.format(cal.getTime()));
		theNVO.setTRANSFER_HIJRI_DATE(hijri_date);
		theNVO.setHIJRI_YEAR(
				Integer.valueOf(hijri_date.substring(hijri_date.lastIndexOf("-") + 1, hijri_date.length())));
		theNVO.setIS_NEW("1");
		theNVO.setTRANSFER_STATUS("Inbox");
		theNVO.setTRANSFER_PURPOSE((String) theOldVO.get("TRANSFER_PURPOSE"));
		theNVO.setTRANSFER_PRIORITY((String) theOldVO.get("TRANSFER_PRIORITY"));
		return theNVO;
	}

	private org.json.JSONObject generateReplytoLastTransfer(String documentId, String transferId) throws Exception {

		org.json.JSONObject jsonRet = null;
		DBUtil db = null;

		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			jsonRet = new org.json.JSONObject();

			HashMap<String, Object> hashOld = new HashMap<>();
			TransferDAO dao = new TransferDAO(db);
			boolean oldTransfer = dao.getTransferDetails(hashOld, Integer.valueOf(transferId));
			if (oldTransfer) {
				TransferInsertVO theNVO = prepareReplyObject(hashOld);
				theNVO.setFOLDER_ID(Integer.valueOf(documentId));
				theNVO.setPARENT_TRANSFER(transferId);

				List<TransferInsertVO> a = new ArrayList();
				a.add(theNVO);
				int resp = dao.createOneTransfers(a);
				resp = resp;
			}
			db.commit();
			db.setAutoCommit(true);

			return jsonRet;
		} catch (Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	public void cmd_savesignaturedata() throws Exception {
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		try {
			String data = getParamS("data", "");
			JSONObject jsonObject = new JSONObject(data);

			String signatureName = jsonObject.getString("signatureName");
			String signaturePin = jsonObject.getString("signaturePin");
			String signatureData = jsonObject.getString("signatureData");
			String signatureType = jsonObject.getString("signatureType");
			String type = jsonObject.getString("type");
			String imageFullPath = "";
			String signatureId = "";
			SignatureDBStore store = new SignatureDBStore();
			BufferedImage image = null;
			byte[] imageByte;
			BASE64Decoder decoder = new BASE64Decoder();
			if(!type.equalsIgnoreCase("1")) {
			imageByte = decoder.decodeBuffer(signatureData.split(",")[1]);
			ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
			image = ImageIO.read(bis);
			bis.close();
			// write the image to a file
			TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
			ImageIO.write(image, "png", tmpfile.getFileObject());
			File signatureImage = tmpfile.getFileObject();
			String certificateText = "";
			String certificatePwd = "";
			String userCode = CurrentESSession.getUserCode();
			File keyStoreFile = null;
			boolean showTitle = false;
			String signatureCount = "0";
			// if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
			// userCode = CurrentESSession.getAttributeString("delegate_for", null);
			// }
			if (signatureType.equals("signature"))
				signatureCount = SqlTool.selectOneString("dPortal",
						"select count(*) count from cssign where usercode ='" + userCode
								+ "' and sign_type='signature'");
			if (signatureCount != null && Integer.parseInt(signatureCount) > 0) {
				jsonRet.put("d", "exception");
			} else {
				certificatePwd = "123456";
				String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
				certificateText = url + "tempcert/99148d34d8afad3e0b182a1aa0d57b5086d941c04feab1d817a7513855ce2476.pfx";// signatureDBObj.getKeyStoreURI().getFileObject().getPath();
				keyStoreFile = new File(certificateText);
				store.addSignature(userCode, certificatePwd, "", showTitle, signaturePin, signatureImage, keyStoreFile,
						signatureName, signatureImage.getAbsolutePath(), signatureType);
				jsonRet.put("d", "");

				jsonRet.put("d", "done");

			}
			}else {
				File signatureImage = null;
				String certificateText = "";
				File keyStoreFile = null;
				String pin=signaturePin;
				String certificatePwd = "123456";
				boolean showTitle = getParamB("showLabel", false);
				String userCode = CurrentESSession.getUserCode();
				String signatureCount = "0";
				
				if (signatureType.equals("signature"))
					signatureCount = SqlTool.selectOneString("dPortal",
							"select count(*) count from cssign where usercode ='" + userCode
									+ "' and sign_type='signature'");
				if (signatureCount != null && Integer.parseInt(signatureCount) > 0) {
					jsonRet.put("d", "exception");
				} else {

				imageFullPath = CurrentESSession.getAttributeString("UploadedImage", StringUtils.EMPTY);
				CurrentESSession.removeAttribute("UploadedImage");
				if (imageFullPath.isEmpty()) {
					throw new ESException("No image is uploaded", null);
				}
				imageFullPath = imageFullPath.replace('\\', '/');
				signatureImage = new File(imageFullPath);

				 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
				
				certificateText = url+"tempcert/99148d34d8afad3e0b182a1aa0d57b5086d941c04feab1d817a7513855ce2476.pfx";//signatureDBObj.getKeyStoreURI().getFileObject().getPath();
				keyStoreFile = new File(certificateText);
				store.addSignature(userCode, certificatePwd,"", showTitle, pin,
						signatureImage, keyStoreFile, signatureName, imageFullPath,signatureType);
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		processJsonO(jsonRet);
	}

	public void cmd_getattachmentsuploadedbycts() throws Exception {

		@SuppressWarnings("unused")
		String token = getParamS("token", "");
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String viewMode = getParamS("viewMode", "");

		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			String usercode = CurrentCTSPreferences.getCtsUser();
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			org.json.JSONObject jObj = new org.json.JSONObject();

			StringBuilder attachQuery = new StringBuilder();
			attachQuery.append(
					" SELECT ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID , ");
			attachQuery.append(
					" ATT.VIEW_NAME AS VIEW_NAME , 'true' as IsFile , DECODE(ATT.ATTACH_TYPE , 'C' , 'true' , 'false') AS IsOriginalMail ,  ");
			attachQuery.append(
					" ATT.CREATION_DATE AS creationDate , NVL2(ATT.TAG, ATT.TAG, '2S') AS ParentAttachmentId , ATT.FOLDER_ID AS documentId, ");
			attachQuery.append(
					" NVL2(ATT.TEMPLATE_URI , 'Template' , 'File') AS attachmentType , ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser, ");
			attachQuery.append(
					" R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS   FROM CTS_ATTACHMENT ATT INNER JOIN "
							+ schema
							+ ".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
			attachQuery.append(" LEFT JOIN " + schema
					+ ".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = "
					+ documentId);
			attachQuery.append(" AND ATT.TRANSFER_ID IN (SELECT T.DKEY FROM   CTS_TRANSFER T START WITH T.dkey = "
					+ transferId + " CONNECT BY PRIOR T.PARENT_TRANSFER = T.DKEY) ");
			attachQuery.append(" AND  ATT.TAG <> '99S' ");
			// attachQuery.append(" AND ATT.ATTACHMENT_ID is null ");
			attachQuery.append(" ORDER BY ATT.DKEY DESC ");
			String sql = attachQuery.toString();
			res = db.execQuery(sql);

			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("dkey", res.getString("ItemId"));
				jObj.put("csDocId", res.getString("ItemId"));
				jObj.put("id", res.getString("Id"));

				jObj.put("text", res.getString("Name"));

				jArray.put(jObj);
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getattachmentsuploadedbyrasel() throws Exception {

		@SuppressWarnings("unused")
		String token = getParamS("token", "");
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String viewMode = getParamS("viewMode", "");

		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;
		try {
			String usercode = CurrentCTSPreferences.getCtsUser();
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			org.json.JSONObject jObj = new org.json.JSONObject();

			StringBuilder attachQuery = new StringBuilder();
			attachQuery.append(
					" SELECT ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID , ");
			attachQuery.append(
					" ATT.VIEW_NAME AS VIEW_NAME , 'true' as IsFile , DECODE(ATT.ATTACH_TYPE , 'C' , 'true' , 'false') AS IsOriginalMail ,  ");
			attachQuery.append(
					" ATT.CREATION_DATE AS creationDate , NVL2(ATT.TAG, ATT.TAG, '2S') AS ParentAttachmentId , ATT.FOLDER_ID AS documentId, ");
			attachQuery.append(
					" NVL2(ATT.TEMPLATE_URI , 'Template' , 'File') AS attachmentType , ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser, ");
			attachQuery.append(
					" R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS   FROM CTS_ATTACHMENT ATT INNER JOIN "
							+ schema
							+ ".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
			attachQuery.append(" LEFT JOIN " + schema
					+ ".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = "
					+ documentId);
			attachQuery.append(" AND ATT.TRANSFER_ID IN (SELECT T.DKEY FROM   CTS_TRANSFER T START WITH T.dkey = "
					+ transferId + " CONNECT BY PRIOR T.PARENT_TRANSFER = T.DKEY) ");
			attachQuery.append(" AND  ATT.TAG <> '99S' ");
			attachQuery.append(" AND ATT.ATTACHMENT_ID is not null ");
			attachQuery.append(" ORDER BY ATT.ATTACHMENT_ID DESC ");
			// attachQuery.append(" ORDER BY ATT.DKEY DESC ");
			String sql = attachQuery.toString();
			res = db.execQuery(sql);

			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("csDocId", res.getString("ItemId"));
				jObj.put("id", res.getString("Id"));

				jObj.put("text", res.getString("Name"));

				jArray.put(jObj);
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_mergeattachments() throws Exception {

		String AamaliSelected = getParamS("AamaliSelected", "");
		String RaselSelected = getParamS("RaselSelected", "");
		String documentId = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");

		StringBuilder dkeys = new StringBuilder();
		JSONArray jsonAamaliSelected = new JSONArray(AamaliSelected);
		JSONArray jsonRaselSelected = new JSONArray(RaselSelected);
		com.aspose.pdf.Document outputPdf = new com.aspose.pdf.Document();
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		try {
			// For Ammali Attachments
			for (int i = 0; i < jsonAamaliSelected.length(); i++) {
				org.json.JSONObject obj = jsonAamaliSelected.getJSONObject(i);
				String csDocId = obj.getString("csDocId");
				String attachId = obj.getString("id");
				// ESDocAPI esdoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
				ESDocRevision esdoc = new ESDocRevision("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
				File pdfFile222 = esdoc.getFile();
				File pdfFile = pdfFile222;
				String originalPdfFileName = pdfFile.getAbsolutePath();
				String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));
				if (!".pdf".equals(originalFileExtension.toLowerCase())) {
					TmpFile tmp = AnnotationsBO.getAttachment(esdoc);
					pdfFile = tmp.getFileObject();
				}
				InputStream file1 = new FileInputStream(pdfFile);

				com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(file1);
				outputPdf.getPages().add(pdfDocument2.getPages());

				if (dkeys.length() > 0) {
					dkeys.append(",");
				}
				dkeys.append(attachId);

			}

			// For Rasel Attachments
			for (int i = 0; i < jsonRaselSelected.length(); i++) {
				org.json.JSONObject obj = jsonRaselSelected.getJSONObject(i);
				String csDocId = obj.getString("csDocId");
				String attachId = obj.getString("id");
				// ESDocAPI esdoc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
				ESDocRevision esdoc = new ESDocRevision("getdocs:///DocMapCSDOCS.dPortal/" + csDocId + "");
				File pdfFile222 = esdoc.getFile();
				File pdfFile = pdfFile222;
				String originalPdfFileName = pdfFile.getAbsolutePath();
				String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));
				if (!".pdf".equals(originalFileExtension.toLowerCase())) {
					TmpFile tmp = AnnotationsBO.getAttachment(esdoc);
					pdfFile = tmp.getFileObject();
				}
				InputStream file1 = new FileInputStream(pdfFile);

				com.aspose.pdf.Document pdfDocument2 = new com.aspose.pdf.Document(file1);
				outputPdf.getPages().add(pdfDocument2.getPages());
				if (dkeys.length() > 0) {
					dkeys.append(",");
				}
				dkeys.append(attachId);
			}

			Attachment attach = new Attachment();
			String attachtype = "C";
			String folderId = "1S";

			File newfile = new File("outPut" + UUID.randomUUID().toString() + ".pdf");
			// File f = new File(ESServlet.getUploadedFilePath(this.params, ""));
			OutputStream foos = new FileOutputStream(newfile);
			outputPdf.save(foos);
			foos.flush();
			foos.close();
			String filename = newfile.getName();
			ESDocParams esParams = new ESDocParams(newfile);

			// attach.addFile(token, folderId, filename, documentId, esParams, attachtype,
			// Boolean.valueOf(false));
			attach.addFileWithTransferId(token, folderId, filename, documentId, esParams, attachtype,
					Boolean.valueOf(false), transferId);

			deleteMergedattachements(dkeys.toString());
			jsonRet.put("d", "done");

		} catch (Exception ex) {
			ex.printStackTrace();
		}
		processJsonO(jsonRet);
	}

	public void deleteMergedattachements(String dkeys) throws Exception {

		DBUtil db = null;
		PreparedStatement pupd = null;
		try {
			db = new DBUtil("CTS");
			DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			Date date = new Date();
			String delete = dateFormat.format(date);
			java.sql.Date dated = new java.sql.Date(CTSUtilities.converStringDate(delete).getTime());
			String SqlUpdate = "UPDATE CTS_ATTACHMENT set TAG = '99S' , DELETED_BY  = '"
					+ CurrentESSession.getUserCode() + "', DELETED_DATE = ? WHERE DKEY in( " + dkeys + " ) ";
			pupd = db.getConnection().prepareStatement(SqlUpdate);
			pupd.setDate(1, dated);
			// pupd.setString(2, dkeys);
			pupd.execute();

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closePrepareStatement(pupd);
			DBUtil.close(db);
		}
		processJsonO(new org.json.JSONObject());
	}

	public void cmd_getallattachmentsofcorres() throws Exception {

		@SuppressWarnings("unused")
		String documentIds = getParamS("documentId", "");
		String transferIds = getParamS("transferId", "");
		int documentId = 0;
		int transferId = 0;
		if (documentIds != null && !documentIds.isEmpty()) {
			documentId = Integer.parseInt(documentIds);
		}
		if (transferIds != null && !transferIds.isEmpty()) {
			transferId = Integer.parseInt(transferIds);
		}
		DBUtil db = null;
		org.json.JSONArray jArray = null;
		ResultSet res = null;

		String transfersQuery = null;
		PreparedStatement transfersSt = null;
		ResultSet transfersRes = null;
		ArrayList<String> transfersIdsArray = new ArrayList<>();
		String transfersIds = null;
		try {
			String usercode = CurrentCTSPreferences.getCtsUser();
			db = new DBUtil("CTS");
			jArray = new org.json.JSONArray();

			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			org.json.JSONObject jObj = new org.json.JSONObject();

			StringBuilder attachQuery = new StringBuilder();
			if (CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
				transfersQuery = "WITH RESULT (DKEY, PARENT_TRANSFER) AS ( "
						+ "SELECT DKEY, PARENT_TRANSFER FROM CTS_TRANSFER WHERE DKEY = ? " + "UNION ALL "
						+ "SELECT T.DKEY, T.PARENT_TRANSFER FROM CTS_TRANSFER AS T JOIN RESULT ON RESULT.PARENT_TRANSFER = T.DKEY ) "
						+ "SELECT * FROM RESULT ";

				transfersSt = db.getConnection().prepareStatement(transfersQuery.toString());
				transfersSt.setInt(1, transferId);
				transfersRes = transfersSt.executeQuery();

				while (transfersRes.next()) {
					transfersIdsArray.add(transfersRes.getString("DKEY"));
				}

				transfersIds = String.join(",", transfersIdsArray);

				attachQuery.append(
						" SELECT ATT.TRANSFER_ID AS transferId,ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID , ");
				attachQuery.append(
						" ATT.VIEW_NAME AS VIEW_NAME , 'true' as IsFile , CASE WHEN ATT.ATTACH_TYPE = 'C' THEN 'true' ELSE 'false' END AS IsOriginalMail ,  ");
				attachQuery.append(
						" ATT.CREATION_DATE AS creationDate , CASE WHEN ATT.TAG IS NOT NULL THEN ATT.TAG ELSE '2S' END AS ParentAttachmentId , ATT.FOLDER_ID AS documentId, ");
				attachQuery.append(
						" CASE WHEN ATT.TEMPLATE_URI IS NOT NULL THEN 'Template' ELSE 'File' END AS attachmentType , ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser, ");
				attachQuery.append(
						" R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS   FROM CTS_ATTACHMENT ATT INNER JOIN "
								+ schema
								+ ".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
				attachQuery.append(" LEFT JOIN " + schema
						+ ".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = "
						+ documentId);
				attachQuery.append(" AND ATT.TRANSFER_ID IN (" + transfersIds + ") ");
				attachQuery.append(" AND  ATT.TAG <> '99S' ");
				attachQuery.append(" ORDER BY ATT.DKEY DESC ");
			} else {
				attachQuery.append(
						" SELECT ATT.TRANSFER_ID AS transferId,ATT.PERSON AS CreatedBy  , DOC.DKEY AS ItemId , ATT.SERIAL AS SERIAL , ATT.DOCUMENT_CATEGORY_ID AS DOCUMENT_CATEGORY_ID , ");
				attachQuery.append(
						" ATT.VIEW_NAME AS VIEW_NAME , 'true' as IsFile , DECODE(ATT.ATTACH_TYPE , 'C' , 'true' , 'false') AS IsOriginalMail ,  ");
				attachQuery.append(
						" ATT.CREATION_DATE AS creationDate , NVL2(ATT.TAG, ATT.TAG, '2S') AS ParentAttachmentId , ATT.FOLDER_ID AS documentId, ");
				attachQuery.append(
						" NVL2(ATT.TEMPLATE_URI , 'Template' , 'File') AS attachmentType , ATT.BRANCH_ID AS branch , ATT.PERSON AS createdByUser, ");
				attachQuery.append(
						" R.DESCRIPTION_AR AS createdByDept , ATT.ATTACH_NAME AS Name , ATT.DKEY AS Id ,ATT.APPROVAL_STATUS   FROM CTS_ATTACHMENT ATT INNER JOIN "
								+ schema
								+ ".CSDOCS DOC ON (DOC.RECORDKEY =  ATT.DKEY AND DOC.TABLENAME = 'CTS_ATTACHMENT') ");
				attachQuery.append(" LEFT JOIN " + schema
						+ ".CSROLE R ON (R.DKEY = ATT.ROLEKEY) WHERE DOC.CURRENT_VERSION = 'true' AND ATT.FOLDER_ID = "
						+ documentId);
				attachQuery.append(" AND ATT.TRANSFER_ID IN (SELECT T.DKEY FROM   CTS_TRANSFER T START WITH T.dkey = "
						+ transferId + " CONNECT BY PRIOR T.PARENT_TRANSFER = T.DKEY) ");
				attachQuery.append(" AND  ATT.TAG <> '99S' ");
				attachQuery.append(" ORDER BY ATT.DKEY DESC ");
			}
			String sql = attachQuery.toString();
			res = db.execQuery(sql);

			while (res.next()) {
				jObj = new org.json.JSONObject();
				jObj.put("csDocId", res.getString("ItemId"));
				jObj.put("id", res.getString("Id"));
				jObj.put("creationDate", res.getString("creationDate"));
				jObj.put("name", res.getString("Name"));
				jObj.put("text", res.getString("Name"));
				jObj.put("tag", res.getString("ParentAttachmentId"));
				if (res.getString("transferId") != null) {
					jObj.put("transferId", res.getString("transferId"));
				} else {
					jObj.put("transferId", "0");
				}

				jArray.put(jObj);
			}
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}
		processJsonA(jArray);
	}

	public void cmd_getusersignatures() throws Exception {

		@SuppressWarnings("unused")
		String sUserCode = getParamS("token", "");
		AnnotationsBO annotationsBO = new AnnotationsBO();
		JSONArray allSignaturess = new JSONArray();
		try {
			// if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
			// sUserCode = CurrentESSession.getAttributeString("delegate_for", null);
			// }

			allSignaturess = annotationsBO.getAllSignaturesES(sUserCode);

		} catch (Exception e) {
			e.printStackTrace();
		}

		processJsonA(allSignaturess);

	}

	public void cmd_checksignaturepassword() throws Exception {

		@SuppressWarnings("unused")
		String sUserCode = getParamS("Token", "");
		String signId = getParamS("signId", "");
		String pin = getParamS("pin", "");

		AnnotationsBO annotationsBO = new AnnotationsBO();

		org.json.JSONObject obj = new org.json.JSONObject();
		try {

			// if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
			// sUserCode = CurrentESSession.getAttributeString("delegate_for", null);
			// }

			obj.put("result", annotationsBO.getCheckSignaturePassword(sUserCode, signId, pin));

		} catch (Exception e) {
			e.printStackTrace();
		}

		processJsonO(obj);

	}

	public void cmd_getallversionsofattach() throws Exception {

		@SuppressWarnings("unused")
		// String token = getParamS("token", "");
		String attachmentId = getParamS("attachmentId", "");
		String csdocId = getParamS("csdocId", "");

		org.json.JSONArray jArray = new org.json.JSONArray();
		org.json.JSONObject jObj = new org.json.JSONObject();

		ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/" + csdocId + "");
		List<ESDocRevision> allRevisions = docApi.getRevisions();
		for (ESDocRevision esDocRevision : allRevisions) {

			String docUri = esDocRevision.getURIGETDOCS().toString();
			Date crtDate = esDocRevision.getCreationDate();
			final String NEW_FORMAT = "dd/MM/yyyy  HH:mm:ss";

			String newDateString;

			SimpleDateFormat sdf = new SimpleDateFormat();

			sdf.applyPattern(NEW_FORMAT);
			newDateString = sdf.format(crtDate);

			String creationDate = newDateString;
			// String description=esDocRevision.getDescription();
			String docName = esDocRevision.getDocName();
			String id = esDocRevision.getId();
			String userName = esDocRevision.getUser();
			// String fsString=esDocRevision.getDocURI().toString();
			String ext = esDocRevision.getDocExtension(false);
			String version = esDocRevision.getVersion().getVersionMAJ();
			boolean isLatest = esDocRevision.isLatest();
			System.out.print("");
			if (ext.equalsIgnoreCase("pdf")) {

				jObj = new org.json.JSONObject();
				jObj.put("id", id);
				jObj.put("creationDate", creationDate);
				jObj.put("name", docName);
				jObj.put("version", version);
				jObj.put("docUri", docUri);
				jObj.put("userName", userName);
				jObj.put("isLatest", isLatest);

				jArray.put(jObj);

			}

		}

		processJsonA(jArray);
	}

}