package ects.pdfjs.annotations;

import java.awt.image.BufferedImage;
import java.io.BufferedInputStream;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;

import org.apache.axiom.util.base64.Base64Utils;
import org.apache.commons.lang.StringUtils;
//import org.imgscalr.Scalr;
import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.base.Strings;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.transaction.RecordSet.Record;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.coreext.dispatcher.BaseDispatcher;
//import es.cls.coreext.ocr.impl.Tesseract;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;
//import net.sourceforge.tess4j.TessAPI;
//import es.cls.ocr.impl.TesseractOCR;
import net.sourceforge.tess4j.Tesseract;

public class PdfjsViewerConnectorActions extends BaseDispatcher {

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

	

	/* MANAGE SIGNATURES */

	public void cmd_getallsignaturessigned() throws Exception {
		JSONArray jsonRet = new JSONArray();
		JSONObject jsonSignature = null;
		String csDocsId = getParamS("csDocsId", "");
		String attachmentId=getParamS("attachmentId", "");
		
		
		String sql 			= "";
		DBUtil db = null;
		ResultSet rs = null;
		try
		{
		 db= new DBUtil("CTS");
		 
		 String DPORTALSCHEMANAME = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "DPORTALSCHEMANAME", "");
		 
		 if(CurrentESSession.getAttributeString("cts_db_type", "oracle").equalsIgnoreCase("sqlserver")) {
			 sql = " select cu.usercode, CONCAT(cu.FIRSTNAME_AR, ' ', cu.LASTNAME_AR) FULL_NAME_AR, CONCAT(cu2.FIRSTNAME_AR, ' ', cu2.LASTNAME_AR) DELEGATED_BY_FULL_NAME_AR, " + 
				   " CONCAT(cu.FIRSTNAME, ' ', cu.LASTNAME) FULL_NAME_EN ,ctsl.CREATION_DATE,ctsl.SIGN_TYPE from CTS_ATTACHMENTS_SIGNATURE_LOGS ctsl" + 
				   " join " + DPORTALSCHEMANAME + ".csuser cu on UPPER(ctsl.usercode) = UPPER(cu.usercode) " + 
				   " left join " + DPORTALSCHEMANAME + ".csuser cu2 on UPPER(ctsl.delegated_by) = UPPER(cu2.usercode) where ATTACHMENT_ID=" + attachmentId+" order by ctsl.dkey asc"; 
		 }
		 else {
			 sql = " select cu.usercode, cu.FIRSTNAME_AR||' '|| cu.LASTNAME_AR FULL_NAME_AR, cu2.FIRSTNAME_AR||' '|| cu2.LASTNAME_AR DELEGATED_BY_FULL_NAME_AR, " + 
				   " cu.FIRSTNAME||' '|| cu.LASTNAME FULL_NAME_EN ,ctsl.CREATION_DATE,ctsl.SIGN_TYPE from CTS_ATTACHMENTS_SIGNATURE_LOGS ctsl" + 
				   " join " + DPORTALSCHEMANAME + ".csuser cu on UPPER(ctsl.usercode)=UPPER(cu.usercode) " + 
				   " left join " + DPORTALSCHEMANAME + ".csuser cu2 on UPPER(ctsl.delegated_by)=UPPER(cu2.usercode) where  ATTACHMENT_ID="+attachmentId+" order by ctsl.dkey asc"; 
		 }
		rs 				= db.execQuery(sql);
		int count=1;
		while (rs != null && rs.next())
		{
			String FULL_NAME_AR = rs.getString("FULL_NAME_AR");
			String usercode = rs.getString("usercode");
			String CREATION_DATE=rs.getString("CREATION_DATE");
			jsonSignature = new JSONObject();
			
			jsonSignature.put("Name", FULL_NAME_AR);
			jsonSignature.put("usercode", usercode);
			jsonSignature.put("count", count);
			jsonSignature.put("CREATION_DATE", CREATION_DATE);
			jsonSignature.put("SIGN_TYPE", rs.getString("SIGN_TYPE"));
			jsonSignature.put("DELEGATED_BY", rs.getString("DELEGATED_BY_FULL_NAME_AR"));
			
			jsonRet.put(jsonSignature);
			count++;
		}
		
		}
		finally
		{
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
	
		processJsonA(jsonRet);
	}
	
	public void cmd_getallsignatures() throws Exception {
		JSONArray jsonRet = new JSONArray();
		JSONObject jsonSignature = null;

		SignatureDBStore dbStore = new SignatureDBStore();
		List<SignatureDBObj> signatures = dbStore.getUserSignatures(CurrentESSession.getUserCode());
		for (SignatureDBObj item : signatures) {
			if(item.getImageURI() != null) {
				ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
				jsonSignature = new JSONObject();
				jsonSignature.put("Id", item.getdKey());
				jsonSignature.put("Name", item.getName());
				jsonSignature.put("Description", item.getTitle());
				jsonSignature.put("Type", item.getSignType());
				jsonSignature.put("Pin", item.getPin());
				jsonSignature.put("ImageUrl", docApi.getFile().getCanonicalPath());
				jsonSignature.put("ImageFilePath", "");
				jsonRet.put(jsonSignature);
			}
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
						//ESDocAPI docApi = new ESDocAPI(item.getImageURI().toString());
					//	jsonSignatureStore = new JSONObject();
					//	jsonSignatureStore.put("Id", item.getdKey());
					//	jsonSignatureStore.put("Name", item.getName());
					//	jsonSignatureStore.put("Description", item.getTitle());
					//	jsonSignatureStore.put("Type", 1);
					//	jsonSignatureStore.put("Pin", item.getPin());
					//	jsonSignatureStore.put("ImageUrl", docApi.getFile().getCanonicalPath());
					//	jsonSignatureStore.put("ImageFilePath", "");
					//	jsonRet.put(jsonSignatureStore);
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
			jsonSignature.put("Type", item.getSignType());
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
		String type = signatureEntry.getString("Type");
		
		SignatureDBObj signatureDBObj = new SignatureDBObj();
		SignatureDBStore store = new SignatureDBStore();
	//	String fileuri = CurrentESSession.getAttributeString("docURI", getParamS("docURI", ""));
//		ESDocAPI doc = new ESDocAPI(fileuri);
//		BamActionsViewer action = new BamActionsViewer(BamActionsViewer.Actions.ADDSIGNATURE);
//		action.setUriObject(doc.getLatestRevision().getURIGETDOCS());
//		action.setTime("");
//
//		bamTools.logAction(action);

		String certificateText = "";
		String certificatePwd = getParamS("certificatePwd", "");
		String userCode = CurrentESSession.getUserCode();
		File keyStoreFile = null;
		boolean showTitle = getParamB("showLabel", false);
		//signatureDBObj = store.getCertificate(userCode);
		String signatureCount ="0";
		
//		if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
//			userCode = CurrentESSession.getAttributeString("delegate_for", null);
//		}
		
		if(type.equals("signature") && !editMode.equalsIgnoreCase("true"))
		 signatureCount = SqlTool.selectOneString("dPortal", "select count(*) count from cssign where usercode ='"+userCode+"' and sign_type='signature'");
		
		if (signatureCount!=null &&  Integer.parseInt(signatureCount)>0) {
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
//				ViewerFile cache = new ViewerFile(fileuri);
//				clsStaticData.tra.error("===================");
//				clsStaticData.tra.error("sig folder");
//				clsStaticData.tra.error(cache.getSigFolder());
//				clsStaticData.tra.error("===================");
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
				certificatePwd = "123456";//signatureDBObj.getKeyStorePassword();
				 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
				
				certificateText = url+"tempcert/99148d34d8afad3e0b182a1aa0d57b5086d941c04feab1d817a7513855ce2476.pfx";//signatureDBObj.getKeyStoreURI().getFileObject().getPath();
				keyStoreFile = new File(certificateText);
				store.addSignature(userCode, certificatePwd, description, showTitle, pin,
						signatureImage, keyStoreFile, name, imageFullPath,type);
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
	
	@Override
	protected Element buildDefaultRootElement() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	protected String getFMRoot() {
		// TODO Auto-generated method stub
		return null;
	}

	
}
