package es.ipadCts.managesignature;

import java.io.File;
import java.io.FileOutputStream;

import org.apache.commons.io.FileUtils;

import es.cls.ais.universalviewer.signature.SignatureDBObj;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.MOE.apps.ais.src.es.cls.ais.universalviewer.signature.SignatureDBStore;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.result.ResultVO;
import es.ipadCts.updatesign.SignatureInfo;
import sun.misc.BASE64Decoder;

public class AddSignatureBO extends BaseAction {
	//changed by mahmoud abdelsattar for new IPAD
	//new modify
	public Object addSignature(SignatureInfo signatureInfo) {
		ResultVO resultVO = new ResultVO();
		String userCode = null;
		
		SignatureDBObj signatureDBObj = null;
		SignatureDBStore nSore = new SignatureDBStore();
		SignatureDBStore store = new SignatureDBStore();
		try {
			userCode = signatureInfo.getToken();
//			userCode = CTSServiceUtil.validate(signatureInfo.getToken()); 
			//signatureDBObj = store.getCertificate(userCode);
			//if (signatureDBObj == null) {
			//	nSore = store.createCertification(userCode, "123456");
			//	signatureDBObj = nSore.getCertificate(userCode);
			//}
			String pinCode = signatureInfo.getPinCode();
			String signName = signatureInfo.getSignName();
			//String certificatePwd = signatureDBObj.getKeyStorePassword();
			//String certificateText = signatureDBObj.getKeyStoreURI().getFileObject().getPath();

			//File keyStoreFile = new File(certificateText);
			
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
			String signatureCount ="0";
			String type="signature";
			 signatureCount = SqlTool.selectOneString("dPortal", "select count(*) count from cssign where UPPER(USERCODE) = UPPER('" + userCode + "')  and sign_type='signature'");
			if (signatureCount!=null &&  Integer.parseInt(signatureCount)>0) {
				type="stampsign";
			}
			store.addSignature(userCode, certificatePwd, "", Boolean.FALSE, pinCode, signatureImage, keyStoreFile,
					signName, decodedImage,type);

			resultVO.setErrorMessage(null);
			resultVO.setStatus(1);
		} catch (Exception e) {
			e.printStackTrace();
			resultVO.setErrorMessage("error");
			resultVO.setStatus(0);
		}
		return gson.toJson(resultVO);
	}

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
