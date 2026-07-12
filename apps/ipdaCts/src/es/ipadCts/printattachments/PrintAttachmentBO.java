package es.ipadCts.printattachments;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ects.pdfjs.annotations.AnnotationsBO;
import es.cls.core.clsStaticData;
import es.cls.core.tools.Base64String;
import es.cls.ctsc.objects.Attachment;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.ipadCts.attachment.attachmentBO.AttachmentVO;

public class PrintAttachmentBO {

	public HashMap  printAttachments( PrintAttachmentVo printAttachmentVo , HttpServletRequest request,String userCode) throws Exception {

		String AamaliSelected = printAttachmentVo.getCsDocId();
		System.out.println("------------------"+AamaliSelected);
		AnnotationsBO annotationsBO = new AnnotationsBO();
		StringBuilder dkeys = new StringBuilder();
		String[] csDocIdarray = AamaliSelected.split(",");
		HashMap<String,Object> map = new HashMap<>();
		String url=clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		com.aspose.pdf.Document outputPdf = new com.aspose.pdf.Document();
		try {
			for (int i = 0; i < csDocIdarray.length; i++) {
				ESDocRevision esdoc = new ESDocRevision("getdocs:///DocMapCSDOCS.dPortal/" + csDocIdarray[i] + "");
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
				annotationsBO.saveAttachmentsPrintLogs(csDocIdarray[i]+"",userCode,"IPADPrint","0","0");
//				dkeys.append(attachId);
			}
				
			File newfile = new File("outPut"+UUID.randomUUID().toString()+".pdf");//File("outPut" + UUID.randomUUID().toString() + ".pdf");
			OutputStream foos = new FileOutputStream(newfile);
			outputPdf.save(foos);
			foos.flush();
			foos.close();
			Base64String arrBytes = new Base64String(
					FileUtils.readFileToByteArray(newfile));
			
			map.put("Status", 1);
			map.put("url", arrBytes.toString());

		} catch (Exception ex) {
			ex.printStackTrace();
		}
		return map;
	}

}
