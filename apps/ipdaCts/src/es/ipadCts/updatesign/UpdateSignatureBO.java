package es.ipadCts.updatesign;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.axiom.util.base64.Base64Utils;
import org.apache.commons.io.FileUtils;

import es.cls.ais.universalviewer.signature.SignatureDBObj;
import es.cls.core.clsStaticData;
import es.cls.ctsc.MOE.apps.ais.src.es.cls.ais.universalviewer.signature.SignatureDBStore;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocRecord;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.managesignature.UserSignaturesRes;
import es.ipadCts.result.ResultVO;
import sun.misc.BASE64Decoder;

public class UpdateSignatureBO extends BaseAction {
	//changed by mahmoud abdelsattar for new IPAD
	// new modify
	public Object updateSignature(SignatureInfo signatureInfo) {
		ResultVO resultVO = new ResultVO();
		String userCode = null;
		String tokenCode = "";
		SignatureDBObj signatureDBObj = null;
		SignatureDBStore nSore = new SignatureDBStore();
		SignatureDBStore store = new SignatureDBStore();
		try {
			userCode = signatureInfo.getToken();
			/*signatureDBObj = store.getCertificate(userCode);
			if (signatureDBObj == null) {
				nSore = store.createCertification(userCode, "123456");
				signatureDBObj = store.getCertificate(userCode);
			}*/
			String pinCode = signatureInfo.getPinCode();
			String signName = signatureInfo.getSignName();
			String dkey = signatureInfo.getSignatureId();
			//String certificatePwd = signatureDBObj.getKeyStorePassword();
		//	String certificateText = signatureDBObj.getKeyStoreURI().getFileObject().getPath();

		//	File keyStoreFile = new File(certificateText);
			String certificatePwd = "123456";//signatureDBObj.getKeyStorePassword();
			 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
			
			 String certificateText = url+"tempcert/99148d34d8afad3e0b182a1aa0d57b5086d941c04feab1d817a7513855ce2476.pfx";//signatureDBObj.getKeyStoreURI().getFileObject().getPath();
			 File keyStoreFile = new File(certificateText);
			
			String decodedImage = decodeToImage(signatureInfo.getSignature());
			File signatureImage = new File(decodedImage);

			File sigImageFolder = new File(clsStaticData.getContextPath() + "/" + "signatures");
			FileUtils.copyFileToDirectory(signatureImage, sigImageFolder);
			/*
			 * Date date = new Date(); long dateL = date.getTime(); String
			 * namePad =(String.valueOf(dateL));
			 */
			String uri = ESDocAPI.getFirstDocURI("dPortal", "CSSIGN", dkey, "");
			ESDocAPI doc = new ESDocAPI(uri);
			doc.delete(true);
			store.updateSignature(dkey,userCode, certificatePwd, "", Boolean.FALSE,pinCode, signatureImage, keyStoreFile, signName,
					decodedImage);

			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		} catch (Exception e) {
			e.printStackTrace();
			resultVO.setErrorMessage("error");
			resultVO.setStatus(0);
		}
		return gson.toJson(resultVO);
	}
	//changed by mahmoud abdelsattar for new IPAD
	public Object deleteSignature(SignatureInfo signatureInfo) {
		ResultVO resultVO = new ResultVO();
		SignatureDBStore store = new SignatureDBStore();
		try {
			String signatureId = signatureInfo.getSignatureId();
			store.deleteSignature(signatureId);
			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		} catch (Exception e) {
			e.printStackTrace();
			resultVO.setErrorMessage("error");
			resultVO.setStatus(0);
		}
		return gson.toJson(resultVO);
	}
	
	public String cmd_getsignaturedata(String signatureId) throws Exception {
		SignatureDBStore dbStore = new SignatureDBStore();
		ESDocRecord signatureRecord = new ESDocRecord(clsStaticData.dPortalDBName, "CSSIGN", signatureId);
		SignatureDBObj signature = dbStore.getSignatureById(signatureRecord);
		if (!signature.getImageURI().getFileObject().exists())
			return "";
		BufferedImage image = ImageIO.read(signature.getImageURI().getFileObject());
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		baos.flush();
		byte[] imageInByte = baos.toByteArray();
		baos.close();
		return Base64Utils.encode(imageInByte);
	}
	//changed by mahmoud abdelsattar for new IPAD ..i think it was exist already
	public Object getUserSignatures(String userCode) {
		
		ects.pdfjs.annotations.SignatureDBStore store = new ects.pdfjs.annotations.SignatureDBStore();
		List<ects.pdfjs.annotations.SignatureDBObj> signs = null;
		UserSignaturesRes result = new UserSignaturesRes();
		List<SignatureInfo> signaturesData = new ArrayList<SignatureInfo>();
		try {
			signs = store.getUserSignatures(userCode);
			result.setErrorMessage(null);
			result.setStatus(1);
			for (int i = 0 ; i< signs.size() ; i++){
				SignatureInfo newObject = new SignatureInfo();
				
				newObject.setPinCode(signs.get(i).getPin());
				newObject.setToken(userCode);
				newObject.setSignName(signs.get(i).getName());
				newObject.setSignatureId(signs.get(i).getdKey());
				newObject.setSignType(signs.get(i).getSignType());
			
				String signatureString = cmd_getsignaturedata(signs.get(i).getdKey());
				if (signatureString.equals(""))
					continue;
				newObject.setSignature(cmd_getsignaturedata(signs.get(i).getdKey()));
//				String signaturePath = signature.replace("signatures/","");
//				File file = new File(signaturePath);
//				if (!file.exists() || !file.isFile())
//					continue;
//				byte[] fileContent = FileUtils.readFileToByteArray(file);
//				String encodedString = Base64.getEncoder().encodeToString(fileContent);
//				newObject.setSignature(encodedString);
				signaturesData.add(newObject);
				
			}
			result.setSignatures(signaturesData);
		} catch (Exception e) {
			e.printStackTrace();
			signaturesData.clear();
			result.setErrorMessage("error");
			result.setStatus(0);
			result.setSignatures(signaturesData);
		}
		return gson.toJson(result);
	}
	//changed by mahmoud abdelsattar for new IPAD
	public String decodeToImage(String fileContent) {
		TmpFile tmpfile = null;
		String relativePath = null;
		// String signatures = null;
		BASE64Decoder dec = new BASE64Decoder();
		try {
			tmpfile = TmpFile.createNew("signature", "png", true);

			relativePath = TmpFile.getTempDirPath() + File.separator + tmpfile.getBaseName();

			FileOutputStream fo = new FileOutputStream(tmpfile.getPathName());
			fo.write(dec.decodeBuffer(fileContent));
			// signatures = relativePath;
			fo.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return relativePath;
	}
}
