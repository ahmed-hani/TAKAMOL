package es.ipadCts.correspondence;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.db.Record;
import es.cls.core.db.UpdateLinksAndFT;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.manager.PSDManager;
import es.cls.ctsc.objects.CTSTemplate;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.result.ResultVO;
import es.ipadCts.uploadAttachment.AttachmentInfo;
import es.ipadCts.uploadAttachment.UploadAttachmentBO;

public class CorrespondenceBO  extends BaseAction{
	
	public String CreateCorrespondenceOC(CorrespondenceReqOCVO correspondence, HttpServletRequest request) {
		try {
			Map<String, String> metadata = new HashMap<String, String>();
			String documentId = correspondence.getDocumentId();
			String transferId = correspondence.getTransferId();
			System.out.println("correspondence.getLabel().toString()>>>>>>>>>>>>>>>>>>>");
			System.out.println(correspondence);

			metadata.put("LABEL", correspondence.getLabel().toString());
			metadata.put("TYPE", correspondence.getCorrespondenceType());
			if(correspondence.getCorrespondenceType().equalsIgnoreCase("Internal_Draft")) {
				String lang = CurrentESSession.getPreferedUserLanguage();
				if(com.google.common.base.Strings.isNullOrEmpty(lang)) {
					lang = "AR";
				}
				JSONArray templateArray = new CTSTemplate().getTemplatesforATypeNew("Internal_Draft", "true");
				if(templateArray.length()>0) {
					JSONObject template = (JSONObject) templateArray.get(0);
					metadata.put("TEMPLATE_VIEW", template.getString("VIEW_NAME"));
					metadata.put("DOCUMENT_CATEGORY_ID", template.getString("ID"));
				}
			}
			metadata.put("BODY", correspondence.getBody().toString());
			metadata.put("STATUS", "Created");
			
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
			
			String gregorianDate = dateFormat.format(cal.getTime());
			String hijriDate = PSDManager.convertDateToHijri(gregorianDate);
			metadata.put("CREATION_DATE", gregorianDate);
			metadata.put("RECEIVE_DATE", gregorianDate);
			metadata.put("FOLDER_DUEDATE", gregorianDate);
			metadata.put("CREATION_DATE_HIJRI", hijriDate);
			metadata.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());
			
			
				
			// create new correspondence
			ects.cls.bo.correspondence.CorrespondenceBO correspondenceBO = new ects.cls.bo.correspondence.CorrespondenceBO();
			org.json.JSONObject newDocObj = correspondenceBO.createDraftCorrespondence(metadata);
			documentId = newDocObj.getString("documentId");
			transferId = newDocObj.getString("transferId");
			
			Record othersRec = new Record("CTS", "OTHERS");
			Hashtable<String, Object> recordMetadata = new Hashtable<String, Object>();
			recordMetadata.put("FOLDER_ID", documentId);
			recordMetadata.put("BODY", correspondence.getBody().replaceAll("\n", "<br>"));
			othersRec.addRecord(recordMetadata, new UpdateLinksAndFT());
			othersRec.execute(new UpdateLinksAndFT());
			
			List<AttachmentInfo> attList = correspondence.getAtachmentList();
			if(attList!=null && attList.size()>0) {
				for (int i = 0; i < attList.size(); i++) {
					
					attList.get(i).setCorrespondenceId(documentId);
					UploadAttachmentBO uploadAttachmentBO = new UploadAttachmentBO();
					uploadAttachmentBO.uploadNewAttachment(attList.get(i), request);
				}
			}
			
			//org.json.JSONObject origDocObj = correspondenceBO.registerDocument(documentId, metadata, null, null, false, null, null);
			CorrespondenceResponseVo correspondenceResponseAfterCreating = new CorrespondenceResponseVo();
			correspondenceResponseAfterCreating.setDocumentId(documentId);
			correspondenceResponseAfterCreating.setTransferId(transferId);
			correspondenceResponseAfterCreating.setStatus(1);
			
			return gson.toJson(correspondenceResponseAfterCreating);
			
		} catch (Exception e) {
			e.printStackTrace();
			
    		ResultVO resultVO = new ResultVO();
			resultVO.setErrorMessage(e.getMessage());
			resultVO.setStatus(0);
			return gson.toJson(resultVO);
		} finally
		{
			CurrentESSession.dispose();
			
		}
	}

}

