package es.ipadCts.CTSIPADUtilities;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.HeaderParam;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.map.annotate.JsonDeserialize;
import org.json.JSONArray;
import org.json.JSONException;

import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import ects.cls.objects.model.CTSTracking;
import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsUser;
import es.cls.core.CoreService;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.token.es.ESToken;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.MOE.apps.MOMRA.src.es.rest.CTSServiceUtil;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.lock.LockManager;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
import es.ipadCts.DismissCopyBO.DismissCopyBO;
import es.ipadCts.advancedsearch.AdvancedSearchBO;
import es.ipadCts.annotations.AnnotationsBO;
import es.ipadCts.annotations.AnnotationsReqVO;
import es.ipadCts.attachment.GetAttachment;
import es.ipadCts.attachment.GetFileAttachment;
import es.ipadCts.attachment.attachmentBO.ApproveDocument;
import es.ipadCts.attachment.attachmentBO.AttachmentVO;
import es.ipadCts.attachment.attachmentBO.GetAttachmentBO;
import es.ipadCts.attachment.attachmentBO.GetAttachmentVO;
import es.ipadCts.attachment.attachmentBO.GetFileAttachmentVO;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.correspondence.CorrespondenceBO;
import es.ipadCts.correspondence.CorrespondenceReqOCVO;
import es.ipadCts.correspondence.GetCorrespondence;
import es.ipadCts.correspondence.GetCorrespondenceVO;
import es.ipadCts.customtransfer.CustomTransferBO;
import es.ipadCts.downloadcoredata.objects.DownloadCoreDataBO;
import es.ipadCts.executeCutsomActions.ExecuteCustomActions;
import es.ipadCts.executeCutsomActions.ExecuteCustomActionsBO;
import es.ipadCts.findrecipient.FindRicipientBO;
import es.ipadCts.folderattachment.FolderAttachment;
import es.ipadCts.folderattachment.objects.ChangeAttachmentFolderReq;
import es.ipadCts.folderattachment.objects.FolderAttachmentVO;
import es.ipadCts.folderattachment.objects.FolderAttachmentsVO;
import es.ipadCts.login.LockCorVO;
import es.ipadCts.login.LoginReq1;
import es.ipadCts.login.LoginResult;
import es.ipadCts.login.LoginVO;
import es.ipadCts.managesignature.AddSignatureBO;
import es.ipadCts.multipletransfer.CustomTransfersReqVO;
import es.ipadCts.multipletransfer.MulitpleTransferBO;
import es.ipadCts.multipletransfer.MultiTransfersReqVO;
import es.ipadCts.printattachments.PrintAttachmentBO;
import es.ipadCts.printattachments.PrintAttachmentVo;
import es.ipadCts.recall.RecallBO;
import es.ipadCts.recall.RecallReq;
import es.ipadCts.result.ActionLogData;
import es.ipadCts.result.GetActionsLogVO;
import es.ipadCts.result.ResultVO;
import es.ipadCts.searchCorresp.SearchCorrRequest;
import es.ipadCts.searchCorresp.SearchCorrespondencesBO;
import es.ipadCts.sendingMail.SendingMailBO;
import es.ipadCts.sendingMail.SendingMailRequestManyReceiptsVO;
import es.ipadCts.sendingMail.SendingMailRequestVO;
import es.ipadCts.updatesign.CustomApproveInfo;
import es.ipadCts.updatesign.ReplyToUserInfo;
import es.ipadCts.updatesign.SignatureInfo;
import es.ipadCts.updatesign.UpdateSignatureBO;
import es.ipadCts.uploadAttachment.AttachmentInfo;
import es.ipadCts.uploadAttachment.UploadAttachmentBO;

@Path("/action")
public class CTSIPADUtilities extends BaseAction {
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/Login")
	// http://localhost:8008/es/CTSIPADUtilities/action/Login?userCode=cts2user&password=123&includeIcons=true&language=EN
	// jhalap:8080/es/CTSMobileService/action/Login?userCode=admin&password=nzY1vLjyfKJuzxwygt2Oqg==&includeIcons=true&language=EN
	public Object login(@QueryParam("userCode") String sUserCode, @QueryParam("password") String sPassWord,
			@QueryParam("includeIcons") boolean includeIcons, @QueryParam("language") String language,
			@Context HttpServletResponse response, @Context HttpServletRequest request) throws Exception {
		includeIcons = true;
		LoginResult login = new LoginResult();
		Object resultValidation = null;
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			
			sUserCode = decrypt(sUserCode);
			sPassWord = decrypt(sPassWord);
			System.out.println("sUserCode :  "+sUserCode);
			//System.out.println("sPassWord :  "+sPassWord);
			UserAPI usr = new UserAPI(sUserCode, false, false);
			sUserCode = usr.getUser().getUserCode();
			Boolean validation = validation(sUserCode, sPassWord, response, request);
			resultValidation = validation
					? login.loginResult(sUserCode, includeIcons, language, sPassWord, request, response)
					: login.loginFailed();

		} catch (Exception e) {
			e.printStackTrace();
		}
		
		return gson.toJson((LoginVO) resultValidation);
		/*
		 * return
		 * "{\"ErrorMessage\":null,\"Status\":1,\"AdvancedSearchInboxType\":{\"InboxItems\":[{\"CategoryName\":\"Incoming Correspondences\",\"CategoryNameAr\":\"ÙˆØ§Ø±Ø¯\",\"ImageName\":null,\"InboxId\":1,\"Total\":0},{\"CategoryName\":\"Outgoing Correspondences\",\"CategoryNameAr\":\"ØµØ§Ø¯Ø±\",\"ImageName\":null,\"InboxId\":5,\"Total\":0},{\"CategoryName\":\"Internal Correspondences\",\"CategoryNameAr\":\"Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":null,\"InboxId\":7,\"Total\":0},{\"CategoryName\":\"Internal Broadcast\",\"CategoryNameAr\":\"ØªØ¹Ù…ÙŠÙ… Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":null,\"InboxId\":11,\"Total\":0},{\"CategoryName\":\"Meeting Agenda\",\"CategoryNameAr\":\"Ø£Ø¬Ù†Ø¯Ø© Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":null,\"InboxId\":20,\"Total\":0},{\"CategoryName\":\"Minutes of meeting\",\"CategoryNameAr\":\"Ù…Ø­Ø¶Ø± Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":null,\"InboxId\":21,\"Total\":0}]},\"AdvancedSearchString\":null,\"AnnotationsTemplate\":[],\"BAMUrl\":\"http:\\/\\/VMFLY11:8081\\/CTSBAM\\/BAM\\/ipadBamMainPage.aspx\",\"DelegateByList\":[{\"Code\":null,\"ForGrouping\":false,\"FullName\":\"George IBRAHIM\",\"FullNameAr\":\"Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"GctId\":6268,\"Id\":25,\"IsContact\":true,\"IsCustomStructure\":false,\"IsDefaultSender\":false,\"IsDesignated\":null,\"ParentId\":12,\"Position\":null,\"PositionAr\":null,\"PrivacyLevel\":3,\"StructureReceiver\":true,\"StructureSender\":true}],\"FirstName\":\"Ø£Ù†Ø·ÙˆØ§Ù†\",\"Identities\":[{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Sari WeHbE\",\"FullNameAr\":\"Ø³Ø§Ø±ÙŠ ÙˆÙ‡Ø¨Ù‡\",\"GctId\":6264,\"Id\":23,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Senior\",\"PositionAr\":\"Ù…Ø¯Ù‚Ù‘Ù‚ Ø£ÙˆÙ„\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"George IBRAHIM\",\"FullNameAr\":\"Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"GctId\":6268,\"Id\":25,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Senior\",\"PositionAr\":\"Ù…Ø¯Ù‚Ù‘Ù‚ Ø£ÙˆÙ„\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Joelle ABOU-CHAKRA\",\"FullNameAr\":\"Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\",\"GctId\":15381,\"Id\":9080,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Counselor\",\"PositionAr\":\"Ù…Ø³ØªØ´Ø§Ø±\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Antoine EL-MURR\",\"FullNameAr\":\"Ø£Ù†Ø·ÙˆØ§Ù† Ø§Ù„Ù…Ø±\",\"GctId\":15382,\"Id\":9081,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Central Office\",\"PositionAr\":\"Ù…ÙŽØ±Ù’ÙƒÙŽØ²Ù� Ø§Ù„Ø¥Ø¯ÙŽØ§Ø±ÙŽØ©\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Jamil KASSIS\",\"FullNameAr\":\"jamil ar kassis ar\",\"GctId\":16386,\"Id\":10082,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Secretary\",\"PositionAr\":\"Ø³ÙƒØ±ØªÙŠØ±\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null}],\"Inbox\":{\"InboxItems\":[{\"CategoryName\":\"Incoming Correspondences\",\"CategoryNameAr\":\"ÙˆØ§Ø±Ø¯\",\"ImageName\":\"Incoming Correspondences.png\",\"InboxId\":1,\"Total\":5},{\"CategoryName\":\"Outgoing Correspondences\",\"CategoryNameAr\":\"ØµØ§Ø¯Ø±\",\"ImageName\":\"Outgoing Correspondences.png\",\"InboxId\":5,\"Total\":0},{\"CategoryName\":\"Internal Correspondences\",\"CategoryNameAr\":\"Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":\"Internal Correspondences.png\",\"InboxId\":7,\"Total\":2},{\"CategoryName\":\"Internal Broadcast\",\"CategoryNameAr\":\"ØªØ¹Ù…ÙŠÙ… Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":\"Internal Broadcast.png\",\"InboxId\":11,\"Total\":0},{\"CategoryName\":\"Meeting Agenda\",\"CategoryNameAr\":\"Ø£Ø¬Ù†Ø¯Ø© Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":\"\",\"InboxId\":20,\"Total\":0},{\"CategoryName\":\"Minutes of meeting\",\"CategoryNameAr\":\"Ù…Ø­Ø¶Ø± Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":\"\",\"InboxId\":21,\"Total\":0}]},\"InboxesOrder\":\"7,1,5,11\",\"InboxesType\":\"CategoryId\",\"InitialSignature\":null,\"InitialSignatureId\":null,\"LastName\":\"Ø§Ù„Ù…Ø±\",\"PrivacyList\":[{\"ExtraParams\":null,\"Text\":\"Normal\",\"TextAr\":\"Ø¹Ø§Ø¯ÙŠ\",\"Value\":1},{\"ExtraParams\":null,\"Text\":\"Confidential\",\"TextAr\":\"Ø³Ø±ÙŠ\",\"Value\":2},{\"ExtraParams\":null,\"Text\":\"High Confidential\",\"TextAr\":\"Ø³Ø±ÙŠ Ø¬Ø¯Ø§\",\"Value\":3}],\"SearchRecipients\":null,\"ServiceType\":\"sharepoint\",\"Signature\":\"data:image\\/png;base64,iVBORw0KGgoAAAANSUhEUgAAAfQAAAKbCAYAAAADnHiYAAAAAXNSR0IArs4c6QAAABxpRE9UAAAAAgAAAAAAAAFOAAAAKAAAAU4AAAFNAABnsyJEfzYAAEAASURBVHgB7J2H39zE8f+NDcaY3gymGGPAQCChhg6hhA62wfSe0AnYhlBM770YmxCKCb0XY3rvLZSYErrh+\\/tDyPPsb2dHo53VSffcnXR30t1Hr9e9pFPZ8p6dmd3VanfYMGwgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgAAIgUDYCTz5mzMUXG3PzTcaULW1IDwiAAAiAAAiAwBAE\\/rPgf2b8WtaJL\\/I\\/+xu0znzALLKIMQceCMc+BDpcBgEQAAEQAIHyEFhxZWMWGWad+bBBu7c\\/68zdsd1P2h9OvTySQkpAAARAAARAIIPA1KnsvKlVPmyEOraOXVrqv\\/wCp56BD6dBAARAAARAoBwEqDUuLXJqleufnD\\/mGDqPDQRAAARAAARAoJQEDj+CWt62Ze5+1mm79+ehU6drG26AFnopBYhEgQAIgAAIgAARWG1V6WJPOHEaHKda6yNcVzyYgQAIgAAIgAAIlJLAootKdzu10v1gOO3MXevdOviFC9FKL6UQkSgQAAEQAIH+JvDGm+LMfetc3pmHDp2uD5j334dD7+8Sg9yDAAiAAAiUksC552R0t6uudu\\/YB8zdd8Ghl1KQSBQIgAAIgEB\\/E9hiM3LQ3NUujrteC\\/3yS+DQ+7vEIPcgAAIg0AEC199gzHnnGvPIo3A6jeIePtwY+okz533o4PW12\\/8Jto2yxX0g0HYCH35ozGN2ruZZswbN9BnG7LqLMVv\\/0ZjJk425\\/DJj5s415rXXoLRtFwQiKIzAvfcOmlGj+B2vTFk6cX2U4aEA33pr0pH79+jaievjec+C61BccR0E2kLgpReN2WcfY9Zd15hlliVFtDVv+RTF7X1NPJ7y0U33yOeXXNKYDTY05pSTocRtERACzU3g628HzGJ2lHZcrtW73223QrmtB3hT190+tBOHQ69HEddAoI0E\\/vMfY6ZNM2a55VhRaU5mVki70EI0T7NW0Pg4nkzCO\\/n4mg1jUfsN6t\\/PhIFso+gQdAsETj2FyqSU8dr919+gzGZhXX75dHaZ79CtjUALPYsmzoNAgQQeetCYTTdjZ5yqkLHDrjV63iB6Z+4rAuH9Eycas+BLGMkCRYegchBYZul0pyRl+vnnUFaz8C5CPRt1KkNp1+DQs2jiPAgUQGDOHGPWXCNSzCynLd3sWnmz7pV77PVap84Of9ToAfPsMzCUBYgPQeQgMPdeKoO+EioOKK7Q2nK\\/9toop2mI\\/\\/1JZDOG\\/daUU4dDT6OJcyCQk8A55xmz+OJWKZWzZgcsBo731M0eGzhy1sPlOrW8\\/XFwj7xfr+P0aWTsIw\\/AWOYUIx7PQWCTTcQphb1I4tjd3pbhbbam69g0gbl3N8BOKvdqD4euKeIYBHIS+OprY35nB6qJseJ9NOeycsCLWMfNTto67djpS208umbPu3siJ++dujwbTQMp4cZ7+5xVcnqvDgXPKVA83jKBJZagcSHWWVM5pvIeHeuKKh8PmG\\/+i8qnBn3GtLQeuPSKkbcLg2b2bHDUHHEMAi0TuOgCwyN6oxqzGDBROPc\\/GMlulTY2dOKcfYs9fs6NbCcF54oBPSOVAGnhc9ik8FGrPqoE0Ajjl1+GkpNQv\\/5y0HzwgTGvWh7PzDPm4Yf4M8DbrBG85UZjrrt20H0aePGFxlwwk7+ZPvfvg+bEk4zZcUdjtrKfD+6\\/nzHnnG2vW1lffNGAu\\/\\/qq4259rpBc4MN4+abBwyFR58X0ueHz80fNK+\\/bswHHxnz1QJjfvyxP1qjH8ddxrVOSMq1tNTp\\/\\/PPUbnFJgT22F0aBeECLMJM74dH9oHO0aetEgb2IAACLRD48qtBs9FGkQK6Vog3YuJonRGLWtByLlbEuGU9aNYebz9l23\\/QnGadCE3CcfRRxkydaszJ9v85Zw+aQw41Zvxa0fzOccvex6cVXY7JqS9c2NsG8+ef2YHSVJkHHmjMltb5Lr1U7TzYVOERhyJ7VwkSGUSVMWFXfx9VnpLP6LBSj\\/1zJJuxqxiz8cbG7LwLy3f6jEFzk60cPPW0MZ\\/bryJaKJJdf+Scv7M+6HLvWXL+mT8fPzu\\/mvlsF2jScc+rvn7r++65BxzbJROE2wcEqIvLvSuXlnHCuIvz1krHx9aQWWM\\/djVjdre18VmzmldEcvY8YUfYPeda8uTs6edmmRpw37r3mjjuutOYvfc2ZqlltPHzzjLurVCy0U7EXyeDmfZcPUOq71f3UfdyXKlT92jHrstIfJ7u5ftdD4y+xx7TEpp\\/3tWYs62jfOQRY376geIs77a+\\/dpCepSSZT\\/UCc4zXg2FsuSlUFW5SpSHJFP5\\/9abzduRMGb8A4E+JUDdsOwwteIpI+6UMPHfGnCqAJxwgjE8kjUfvB9\\/MGbCBO3QdFr8MTky6grOF1v3n55zmzFbbOl7KELnEL22qDF+kaNUXZNiABvak9ONHa\\/EkZBrMs4Ge0+S8XOFw8steV3\\/H2nHSGy3rTHUKvvll\\/LI9idbJuN0ZnGQik\\/EbfYcyjM2IkA6La\\/UYo7J8pXx\\/5OPy1MOIE0QqASBn3+yrcK4O7fWsGujrB0ODVLj1ZOKz+Za47wR5ThlgJ13DtSa\\/9F2TRcfe3tDpPfeO+1keyNGUtqJt2Iujjbaa96hMazloeUU3kvMOI7s8CKuGQ6rftheJrXx1l6TsGiflh4+N+A+jzzqSB4b0F6J1A\\/9sMN9WWwkf3TPpVhUJIb6ohvzwuVAZD8kx6j8u8pAHBIOQAAE6hKglhA583QFU47G1aDZ+ZBSbrZ5ex3pwoV2EYcR1giIg6P4o+52nVaaG75uBkt2caedpEVc6+iGxd\\/oJrjXOFm5bveOj\\/oftHTE6Sev0385J+lInktel\\/v0Xu6Rvb6Wdsz3pRt1HYY\\/FodPEwx1S5TxvAuWraRHl8G0Yywq4qXFI9XTykP2OS4jVA6wgQAINETgJ9syH7OKMp6JLlw9+lwcwA47GEOD5hqKIOdNN97oB3xJ\\/GQ8xag6pbcO7f77u2fsG83iddcaM3o0t0gl3TpPzik452ydsDjw6L84QNrLMT3Lx7JvxDhm35PmlOJzLh3q2eT\\/oBLB8vHptM\\/R\\/S5PUsGgsKjc+bLHcdn\\/9l6Rbxw\\/hW\\/Pb7tNd+Q8cqSkV+\\/pOPuHd+heM\\/bYI+Ik5boON810hB1g6UPBEQiAQCaBn381ZvU1SGG0AU0YWKeAbHipFX+7fd+bGWCbLtBAOTH8gZNQRmHVMZ1PV6PZpe\\/4N93Ups86pPgrgCjt4pDZ2VnHbM\\/zPcycjZs6JnmQw4s+4RPHJ3tp4QfxxDL0cpZBhhQ\\/3euf5zRoo0r30PUa9pFxprS45+W\\/vT9Mt1Q4EmUrCtM963pesp2jT8+A+bbDc6V\\/\\/53kR9JXmw+fPrln0GCUu9cQ+tIljdFQ51a2X0v4UHAEAiCQSWCddUhZEsbJOos0Jdtiy0Hz04\\/dUy7nEBNpDZyMTfeFF9D3reXa7rqTBgwS499iZ+4cIzkwx5qdXZAXm8\\/hi9Avusfeqx003Uuz5o0aZcxaa\\/Mgsr32sp8CTjHmSPuu9\\/jjjTn9dB49fv5MYy652JgrrzLmmmsGzXXXG\\/f52NW2t+DYY\\/jzwb\\/9zX6vfp0x9O35FZfz\\/ReeP2jOP48\\/Mzxrhg3PLr7zl78Y94nhpP2N2W1XY7bflufyp8+RRtmehxGUTvtzDtrm1+XTOnmufIhTT5Yvyybi4GcU9PcGlQi6z4bf6TkIHn00mebG\\/s9\\/tnv6Ui4tGDZspZUsMyfnxtiJDdqyza\\/1ysYJ6QGBlghw12VSubRz90Z1yhQ6392NVnTj7rdkmqOWozUWSyxRLgM6\\/QxKK7ETrrJXLWVy2nHrV987aEYuZszmW1gHfZIxd9w1aN55xxgavNhdSTQe+xdfDJqXXjHm3nttheIKY060X0FQRYAqANQjQc7a\\/Wz+Y6dOx9ZpO2biAKTlT9csSxpb0Xgq8t95xRUUb\\/M\\/dLl79ssv78t+oyypbEya3FlZ+xTjCAQqQoDWK9dOxrWCrPF0e2W4aEDasceWR6FmnElp8YY1bNXy+VNOoX33N2r9OkdN6SW2Kt3x+3F7TvIg12kNeXrF8NRT5eHeLpqffmoMfbK3+RYDPNo\\/ctxaxsnjffftPJeDD6E4m3dIcOi+5FDPTVKWQ\\/8fMGec0Xl5+1TjCARKTkA7RXEi2lhJi4lm+7r\\/gXI4R410jHtXzs47MAiRM1jctmr1\\/d04PnAyO\\/EgfZFjp3O64sSDDgfdYLkbb+h+2rvBS8f58MODbj6DdddVDiByBn\\/6U3f4bLiBpMX3WtXIVlfYouNemCNBy6bV4\\/+zY3Ua4aXvER2ZZl\\/1tBovngOBnidA341rxYnfa6nWEXX1dvo9ZaPg77wjkf7IUbrKSZSHnewo\\/EbDK\\/o+muJU85XBa\\/qcPh5jB\\/1cZd9vF52OXgnvySftQMx\\/GvPhh91jNHY1XwnT5UzLMe34Yjt2oVfkkCcfb9tXRWl8Gjl3881gmIc9nu1hAlPsfOD1lcgOxLKtoaefKbcSUYvJ9y5Qa5gGw3lHygPIuiNIqjBlTQ\\/KaeSuW\\/p8jQaidSeViLUZAuvR4FF5n6\\/KmS5zace33EJlEtsDD3rdTOOUfs7qiWMOfiAAAjUEfrSf3kg3VroCWaWzzvymW8rvZGje76Hy0o13\\/\\/vasQlBRcMaf06n7aqlY3IGtvJBE\\/L89BM5dmxVIMADSJt\\/h37P3eXXpU7wv+pqqhCpSrc+zqwg\\/WaWXx78OiEfxFFBAsccR8rBNeWk0+HzA2aTTel6Nbal7eIltd3Z3uiuvEJnjUHW0prOkdNIdtfaGHCrzFWDMFIpBOhLA9Ed2g9VmZR7ryRHhm0Yfd3gmESOvCF+Vl\\/23Ls69ghiBoGOElh8UWWU4u5DcYB2lLGdE72jCcoZ2WmnUXplkJLkg87Jb8A88UTnDOpuf6bWuXxzHaUhbolwC33jjek8tqoR8AsFpZUzKW+1e1oeuGp5bUd6afVAr5e1nNKukS5djrnw2yEOhFl1Ag8+ZBUqaiGmvgu0jofWqa5aPvm7c3HqCUNh80vfPHciT\\/SNfI1RSlSaRo4iZ4CtigRcb1A0X0CNnOMKZKL82fO77taZ8ld2phtvmKIfdbgJYyybWnbJIn1dITB5P1Iocii+heG73X8z22xVTcPDq1mxIZVuPNmTUaDjX\\/+v\\/Y70xOMtv9iBa8PuKxsvvlBNxl0psKWLVMu0sWPSr6WXhsxJlFQhEifd6J6+tCldMUCCQKAMBEaPtkYocjjekXvDRDN5lSGdraSBFT8acJZS67\\/oovbnjXsKhKevNInx4ol8Wskdnuk2gW\\/+27wzErmTzv1cwaV9i2cuutH4nhaAKj4dCBEEeoKAViTvcOIBWxXO49SpMrKc86UHylH+3DSjbczfXXOHNvj\\/\\/gTGqY0iaGvQjz6q5BuPiWB9kspxPOd+SoXy8sv6W\\/a8KqO2P7XHjqPu4bKcaV2BtgoWgYNAFQk8\\/rg4PK1I0cIZ1gCNWrzaisMT4FhnTgZBGdy4692ee\\/fd9uWRRkCLYQ9fa3AF43fu\\/WEVSw7STAQeeIDKjtad8JhmVNSvspL3HmEXy+lnkqyf9b4MiCri8ZcgzPfrb\\/qbWz+XGeS9DgGeEzw0QtrojF2t+oqz2uqUB1lnmw0EGVl26gPmxJMo\\/+3ZgkUnVIVCGP\\/1r9Xn2x5y1Qj12mtJfin6E7UoXQ9QJHdfsfP3d2v99rLQpVn+NL+4ok1M41a56Czp8IAZ55ZaLUsOkA4QKBGBO+7ULUhvaFjJBgx\\/UlKiBLeQlHPsMp96eVFtQOi4nRNU1Eylq4w\\/GfgXXiZjha2qBE452TqklIoalSuSLy09W6+FvnjFe8Dyyu28c5lP4MhjHRFHTs6dJ56hV2bT7dK\\/eePF8yDQkwQuu5SUI3LkrkbM30TLuZnWGVY9427gkhhd2Uueo\\/0Lzxefz88+Y7b6vb1wpf1iI4uPs+qyqlr6XYU3LlPKAblyNWAetp+EukGnifKmy8H77\\/dvOTjqSNYRzSP92LJ1nAe6Om9\\/1con0ttnBHi1IlEWduy6tnxLBaZ6bURkv\\/89GQ7KZ7IXgv8f4wxLIyE1fs\\/sOdxKY55+XIIzWNY47bh9\\/xryximW+86J67FDku50rTsk548+HjS77BI6reQ911zTv+Vgxx3UlK+60hNXkkg\\/fUWpF14BlrtEI3WVJnCC\\/UaaDUzo7MTozO2R+abpXafkKa0FwN\\/CFivKU0+J4lTGSQw\\/pYG7G4uNE6F1lkDtKxXvfLicDRvmVlWjMqDKgS6De+3Vvw59rTVUZcdWtrV+ECPSWX2O157vrIwRGwhUhgAPyklvtVJrdu7cHjI2GQZVjOvzzxWbV56JLmKbEvdjHZx6tjIFskIJ\\/erryBlZ2caVYtXKXHFFLk+vvx7dp665Mhf1Fi3TxxPMjLALPon+iQPX\\/5PHL73ITCtUTJBUEOgcgbXGhQolCiS1Yn7H3rn0tDOmrbdMz6vk+ZijizUWK6\\/s4xOeEhfteUrYduYYYbeTwMOPJlvjXHmTnqAdd\\/TlqbYl71ujdP\\/nn\\/t725nmMoX9vV3hUfQhTT\\/kmuyXWbb\\/GJVJXkhLBQiMX5OVSoyQKA\\/tScmuuqp3lOh6t7542BuhW1bLLUfXituymNJ5NmDFxYWQOk9gfztlspMxtbRTemCOO86Xp61p+uSoRS46pp0YrzjW+Tx0M8bHHgttD\\/NIVJJirgPmxht6xxZ1kzvi7mECW\\/2RlSrNIJHh6eSKZO3G\\/OuvUV5tvsSo6j192vb6G94I50nPG2+ysddGW8c1cmQx8eRJI57NR2D8WnXKk3VEp53mHdAZ07PvpUrBKqv2X3mgLwC0TmTZILpn9GjPMp\\/U8DQI9DCBKftbQ2JbDt7xhDXkZ+b1lqHZfNOEERHn7t7lDZijjiwmv08+SfH4yWvEcMknbOg+rL5SLbd8six53SE533STL0t30QQqiRa6lAkqJyPdjHLVZ9JMDm6epfl5dsKFe7j4\\/BFHeZbNxIF7QaCvCEyazI6HlMg7dVIe\\/s1\\/lq73znbFVXUMxwhjilrF6amnLU9r1B1X2wLzzp25YsrX6pepkba8iM7IXvSG5P3LL6HusINi+fv7faXv40\\/C+6tPqH4Ozvo75Zd5yMRPmpFco5b7xx\\/1F5v65HC1LwnccP2gmTlz0E1ukQVg0v5eqWIFklar3T8zv7cU6btvE\\/mNWk2+NTBgaH77LF6NnpcpLb3hZsPlWmnWQB13XP44Gk0L7iuewA\\/fR\\/K0OkJlR36iQ0suWSvfMavQuUSFUsqfrfxddUXtM8WnvDwhHnoY5Zf5JSu8wpH2m2xKrLGBQJ8SuP9+aWmSIrABmTgx3VhsuhkrlVcgZXCssXnkkfTnqox26aWSefacyOHy7FX5cnj5pd7ge7b+3Pk9MANfPkLVfloWFXGyVQO3pIW5zda1esPzDvgyIOVCntlxR9K9\\/tl4YiXm4RhQ5cZVcGTdBb42d25\\/cemfEoCcDkng2\\/8as1ji204xHGlGZlw0yl3u8Xt27FdeXmuYhkxEyW\\/Yelvv0NmYWgMSG+VB84c\\/kCHJt01LDIKieKRbkRjf1CMz8OWjVN2n59zmyxDJU\\/fEkKzTVlF7yw6U9PrFzkr\\/55XZqsuk2ZRPmBDyYKduv+lXPIv+8qTZNOJ+EOgqgb+fGSqJNhh0nFx2cO2M79DluauupPB6a+MudW9Qk8aYnXy+PLtFOyxv4RjuB8ztd+SvNORLIZ7OQ+Bs9f43lK2Vq60cXnxhut7waO2UcuEqlANmXo+NWanHmBemiVioCjXxXGQYTwmLnqx6BHGt5wkcdEDo0Nk58cAbOk4uQrKNfLZGziehVKRYTz5GCtd721JRtzvzqTWwjz6abpAbJXHMMRlzVEdO\\/r5\\/5Qu\\/0XTgvvYQOOTQUM+0U6cK4j0ZMyzy6oVc3mrKntW\\/E0\\/qn3IR5N91tVsuqncRixe1p+wi1AoR2H8SGQT1HjxyIGJwnk0Mcps0STse6\\/ijkdlyf6+2GKZO9QaZDYuMNmZje\\/zx+Qxr7ZS6ViaqwpRl8CtU1Po6qTvs4MsP64rXOXLoL7+WXn7cgj1Wx3SvkOgalY\\/VVk9\\/rtdg33Nfkp+vVDt9tI696Jkbe40h8tMHBDbN+s46cuzJlueUKVaxxNHIXlUCetWh32VbUGRUQ8Pqnfra4\\/MZ1uyxCWy4Lr8kX\\/h9UJRLncUJrnzwCO2wDFn52tZm8tWWZGbhQnZk4TO+3JFz\\/2pB75eNlVZiDtL4CHmwjiz4mvbYQKCPCYxbk5UhrvWTc44d9YC5MvFOPFhARDlyUjD6PTOvN43L\\/w0xaxwbmtYLElcIUmQRMb7MjYJvPXw82V0CtWuc6xY69Xplb+tN5HIhXc7SQ0Q6SwMnr766N3VOiLz9ljjzSD\\/EPsneclhltd5mICywB4G6BOpOR2kVJenQJ65LihO2EHRlYM6c3lWs8ePF4Ybd4ZL\\/hx5sPe+1XbISF+\\/\\/dT85AGzVJRDKU8oM7UcsSteyt2kzbLmSd8b2fnomdu72eIst6z+fHXI1rmy\\/PVd+JM+OnTjzaH\\/gga3rXjUoIJUg0ACB7bbLNjSkOPe5d1c+oDXXIMUJjYr8p\\/0lPdw1fNzxYb51S4kqOSed3LpROeEEz1XzlGOeeMbLAUfVIfCN\\/TRU5Bg4pWjsyqhR9csNzfMvz\\/u9VKoHos8bq8OjmZS+957Ne1yZifJsnXjIsbbh0UwcuBcEeobASScqYyGKI7Vf66D\\/cXtobHjCmexKQC87nn+5kebZed9oo5BVM4Xk3Jn0rO+G9YbbxmflcullFC+2KhLgefqzy80SSwxdbpZehu7RYVjn5v5TmRkw06kV34Pb9tsl8y0MRFfYyc\\/N+EqgB5EgSyCQTWCmm4FMlET2oiyD5orLQ0Oxxx4pCiYVAOt4enVQHBH86ac6eSfj6ipE2azrXbnlljBsZ6wjrnTMLfh6IeBaWQk8N1\\/0SvZev8hJr7JqqGNp+aAu5bhVSuUs0UodM5bC7q3tmadCnfAVGqnMRDwtixdfGJphb9FBbkAghQCvGSyKEe2dc+LP0844I1QU\\/nwrNEisaHzupRfD+1OirPSplVcOjUxsZImZ\\/b39Nu2b3556OgyXKgfcAuNwd965t7k2T6w6T\\/DYCqVbUVkRB7Xbn4eW7fVubW8qE6yXUu5kP9x9j10dJo2kdJ11EjqR4Cb8qIfi358OzbCROHEPCFSawAP3K0OjJmmQ7t+DDwkV5cLzk0oWvdeKlO3nn8P7Kw0nJfH70uI00iOR0kV+7XWtOfQFXya4xnHwACjuck1JEE6VnsCtNysds3oiTlgc0imnNqYzI0Q\\/VdmQMEhfuVJYehwNJXDWLNYHXan1eQ158vmGgsVNINDbBN5wE1pYBYmMRNLY8DzmIQP6BEcUjfe2dW6f32efxgxTGFq1\\/skiKpJ\\/bWRokp08o225lZVmrPjcTz\\/2Pt9qlYbGUnu+Gx+RLdfLLm5MrmusSfdJ75h0O5PucdhFLBLUWI7af9cyy1Jea5kl7RPfQ0ywgQAIDJPlQUlR0pzU2mvVGpvXXzXGT\\/Rgnbt1ZP3SJfzSK8QpXN1JG561167l1WgxCwY+6QpWdJz8hLDRcHFfdwmc4GYR9M4pqWe3\\/aOxMnPrzf49epq+rrBCY+F0l8bQsf\\/1r5QPbjR4By4VGeKojwcNO\\/+hw8UdINAXBJLv5bSDqjc\\/MnXx3XmHMR980BuGpHFhcyXGcxIDI68fGg9J3zlhgjf6Pmx\\/jg2dfgLHVSCw737soLRMvaOykzG5wV+N5kTKmOx9+aDw33232rr4qX0XrtkknbdmKNf4XXuj\\/HAfCPQ4gSWXrDU4seK41mGPA2gye6uvFhrRmFXURfj++60ZVeoypdZbaNAkrgGzv3MMTSYWt3edwFa0oFHUyyJlRa+B8P77JOPGtmCqZunFoXIXdbuffVZrZa+x2Nt\\/1+Zb1LISZuFeKtGDZrttq53n9lNFDH1FIBi57YyEVxZyMHlmQOtFkLQCFnebek7a2PDa183n\\/LWaCUTCVthablKf5sPFE90lMG51cjhSMfPOV87x55CNpfFSN3GTCsuF68vheutV17ndbF8pCBNpfSdfT9D1ZIV3Eg1UxQYCIMAEVh1LCuGNArUmtCJhjeGwpJyfGOmvWZHBOfmU1g0Mv\\/4QR25lolp2bMjCtOBf+QmMXEw7qsgZK7k2k4MvvtBhKZ1VFYYfvqc4qrX991tjFh2h85astIT\\/tVM\\/0U2OVa38IrUg0DYCrptLGQRfS2YlOufs1h1U2xLdxYAffTQ0LslWw047tc5rrXH2WVWhSlYWPvyw9bC7iKyvo07KUOvXEktSWWpu4yVT2ZnT4iw6PCo7N7mWbnNhdvvuVakXI6jkeB1z\\/KJXCjqv7NQHDH9F0O0cIH4QKAkBUghd49VKQ8c8PWxJEluCZHz5VWhEkwZ7xRVbd7rxAKrAuFFLnQ3c\\/fe2HnYJ0PVdEr78SjmmpPO1urWemzylOSynUovUflmS1FPpZavaFye3zrH5SXPYupGRcl3yz7MsNscQd4NAzxJ44glSKJ6BipQkdu7RuT33hBNJCj+e5EMbHTl2xif5RGP\\/p00n1t4JJI\\/PPQeyaIxkOe566SWtW0knPGBa6c2haU651Rq+GhMdXmzRapWRuoNy6+iC6MZDD1Qrv+UomUhFzxL47BMyOgkn4pw5G6ANN4DCJIU\\/fh3ilTTQzJDeg3\\/wUWvMXGsly4hZmeRZACaZB\\/xvP4F73KIhkW4FOsZl54hD6VrzG3fV22ednibnRRgwrpLefLAdf2L77cn22MZExEZ3r9MxvVJIHYOgdOQVOzdExxOOCEGgzASS3cZS+6V9I6tBlTlv7UjbfvuSEYkMdbSPezbs\\/wcSy842moZ7qUvdGekwbI5rwGAK2EZJluO+005LlhNy5L4ieHaLPS6+\\/PmwpDxSOeQ1F8rBICsVZ06nMs4DQNn+pOeFxwyk6QOf+8wNFMyKBedBoA8JjBpJhicaXZ3qUPoQSp0snzEt28CQYT3\\/IuLZ\\/PbOO0kHIPGwsVvcjZhuPlw80R0Cm2zs5akrfOJ8Z7bo0G+\\/Q8pF+p5btd3JcyOxPvYo2xupqAoPz8iWd2uH9trLmNXdVzjp+eTnGokR94BAHxGYuJ43PKQkyRb755\\/TdWxCgKfrtEYmqvwkeR1yaB5eofHSYbPBk1RgX3YCY1aN9Crobmf5klwvvLC4chI7RdJf20p\\/\\/PE8YbePLA0qHT064mLTKumO95YVsZk4kdM\\/VJd7+1KKkEGgogT+vFuoYOw4fBfY08+U0zh0C\\/erdj57MUDa4cq5LbZsndeKy\\/mwJTy9\\/\\/GH1sPuFq9+jXfMmFpZ+lZos9O+hhSXWdqGrd89J5zjEYeXs5zw+u+hI9dMqKzTwD7+5t7mObXHkJ8ve09EKDH8A4EOEZAFEbTj0Me0MESHklKJaBYu9MZUc3LH1sjy4jWtZWXrraIWXOLTJDF6GATUGtduPBWuGmZfaUVOl2TJkwi1niqe8jR0jLoslnEw67rrkx1RPYDWWftpcKkBwY2I665je\\/P1N3y\\/zlfs4O2zGN\\/TevnBkz1M4PLL6iiOVcDpM8hwYNMExME6A2UNtDM60ppwe31348eHU3e9hEMOQB\\/b\\/\\/+4neLCVg0CvpdLnJKUmxFuZrTWc\\/Hkk1QOvBOU8GXPlYfWwy\\/6yT9uGVVUqUzbn0ufvIpw3ez86axegvgJt3AN3y\\/5Yn1grnDoRUsJ4fUEgfv+lVCaSOlEiaYeQNexaQLLLW\\/cZzWOkRgmy234IgPuPK0cpe9v9PjC8+vLYsaZrYXbaPy4rxgCP\\/+YPWETOfWxq+WX47Jpr2dcBdA6PFsmr4lausXkqPVQaDZK3xKX8h1WdsjBJ3sVXphPjNLvp\\/Pcfd96uvAkCPQkgbffsoqjnBIpi7Qk6Jinh+3JrLecKbeojW4922NZipZYXnttawbbfboWGzExZn6PVddaFllHH3zrbZI\\/Oy2tS9xyHjDbbN1a+dCZOPZYjoPC1HGIE+RR9vqJzh\\/T6yedNndMuiK9WlFZX3a5QfO9rQTpFPLCUL7sS75kz2N\\/9BM4BgEQGPbLL974iLLo\\/Sorh4oGZMOGTVibmITGho01n2t1VjdeTlPCjVoxquKQbMVAFuUk8PBDtnwM12XEt0jJmU2ZQjLOtz1nZ43TZVA7dmkRf\\/Nfuqfz28L\\/M9E77kRZps9jSW\\/iBsSAWXxxY\\/iTzTCds2b5\\/CUrAPSfv\\/MPn8E\\/EAABS8At9BArWaSEypEAUkiAJvcIjEyCXbs+SRqxaH5HEOYE\\/9pB4PobvDMip+vKCpWRSKeKckYrrBDGox08HZ9+eufLy3d29bTl7SspTouvyMQchIfdD7eVnqyZ7ViHIluknpE88nKy7ZAewgSBihNw76PI2CQckyjPT4nusIpnN3fyeVEIMja1rWhidvzxZNBa2xYfJcaQjVnc8o+cwYIvWw+7tRThqWYJ8Exo3hmxHvlpWq+6qhgZHn8SheOdZlxWbBmkOFdYlvad2963KwIuT+\\/2VWMgqPhSutS12bOzOfDCUJwPrhD5NSfITs2hhV2wgQAI1BKgd3pJYyDOnPZv0nt2bDGBp2lRm8hoJvdkfPbaq3VDyiu2+fei8TKZUWXrmmsgi1gQJT046BApH+nO9v77i5HhBx\\/YcGIHSXHJjI\\/sCKlszr27mLiGQk0j70clKqNJ3dD\\/b3S9GNmhutcSGQ0M0rHHHutMvrJTiCsgUFIC\\/LmINwKx4kXG4l\\/\\/gvJo0X30cf0K0Kabtc5rnbXpWSsLMmaxsWbZkCGb9rfWw9Z5wHH7CLiFRzIqfCTb114rToY8roIrDuH7aS4zbgBn+7LqQr7xpqjMqjzXayAM5cwp0FSGysGjkdFmoSL46hI4a4Y4EenW8t2DZIAuu7Q4A1RdSj7lv\\/5qeQSDnth4SkUoz2dJBx0kxtG37iRc2p94EsWFrcwE1llHZBiWCydHW0njSVOKycGtt9q4gopf1FK3ZYW7qgfNxRdTetqz0XgAGYTH+fN5ZqfuyzGlhyeyGjot6yWmpNY6QOF86yaeGToc3AECfUeg3ohSUiSsi15bJNJaIGRoyLjlWZf60UfJIFojqIy0M8yRgd5t1\\/YZ59pc4kwrBGidb1cWbHnQjsgftxJq9jO8rrh3nC6eqDVL6VhqWaqoF7+RXYjLpi33Ls+2nMb5jMswX7vg\\/MbLLs31EIfjwvT54ziLzw9CBIGeIPDAg5ET0cqojld181L3RFYLywQbUWW8Il5i4FqNiBfDsa0rxV8btjXGUZzYyk2gtlxQBY3KxsiRxcvv6KMSreSg7LAzLfKd88+\\/Dprf\\/87GaeNx5TRy3Mkyy\\/\\/t0r9LmRZeM3gHzhUUqpTYvEQVh3LLH6kDgS4SeKbOIC9SplGjSbmwaQITxidbEH4gGzH7\\/rvGWyM6XD6OjBkZSvXekMJF66SWVpnO\\/PQTO1DnhKy8wv2AGbdmnnKRntOfaNGeOq+AyLFOWLeYeB96OFoxLVEu\\/eDN6LUdXbfld5VVjPnss+bj1t348aRNEc9OjAtIJ42zIFAZAtaJSE070VWIlY1qhcizfdUabDHg77\\/fvBGTWNJW6opHMA\\/7LWdlQWLBvh0E3nuP5J4sF\\/7\\/1lu2p3JMg+N0azlIAzl7q9v1PhNrhAUtDex7oHyeOC6xH1wZJSdMy6C68SaNBK7u4V4qDifIR8R1o41a1y0VDQ5BoHcJ0CQPacrjz\\/Vu3lvJ2T77MK80A0eGdd6zrRsdt5qWagEl43j+udbDbiWveKZxAk89Xl+PJu3fHtnR0roj6umwvbb0Mq2\\/S99hB0q39D7UOttkGeUV4Rrnpu986UVmSGFyt31YecA4Ek0LxyCQQmDVsSmGSDkVniI25cE+PUXvLX1lJzQ4dH7uvXS9te3Yo2vDcwPlbLhk4HgQY2th46n2EuBWcJr8+NyJbjKY9qThZBc2tZSz499kk+bKJeVn2WW4rKc5VymXWhcOPoTib33jz2Qz8mDzduQRzeWh9ZTgSRCoKIHNNs9QIOtASFnzdCFXFEndZE+bXttK0Ubt+htaN2qXXWqfjV5\\/cJjhZ4R\\/w7fodWXTzYvssJUuJZxrOz8ho3yPHq3ijnSXHLx2xgccYMzPP2c7xY8\\/MYZms1ttdXbkvlyrMh+UTzrPA9Yuuig73EblcvXVGV37UZxnnpU\\/jkbTgvtAoJIE3EpegZJqwzBgnsTMTIFcL78iaew0r0Fz3rmtGx1aaSrowkzIheaSDxKDP6UhsPHGvlyQEw3kaP8X4fDqZdbNGRE5cHHi4d47ZXrNRtM+\\/\\/73xr3vHm1neuNXb\\/aeREWEnbp\\/Nnby7r4Bs8TixvAKafVS19i1adM8wzieuHLyP3PddSj\\/jZHEXX1L4KQTQ4eUVKTZt0CJdOGYc5sYnRQjZ43Pqae2zotmokt2ZcbvE60RXn\\/91sPWecBx8QR4UiHWJXGkXpcGTL6FexpLr2tZk6MNnLJy0rYMSdrc3t1r36\\/b89LSlpHl8eh1cqi2Ykn3x2UxcrJLLD5oPnFltrH0DXXX1IOybBHrGn9mO1QouA4CfUzgskusMidagt4QDXbEEFUJ\\/4O0RGZk0JJ7MnhHHJnX6aY4hcjgkgGtEqt+SuvY1bKcEZ\\/niYPaS+TppyPHrMunKzuSNlUJtc5cnPsw+wWF61EIKgL2dU+NXaDnOYxllh0w39FncwVuO2yfpls+zUVOnVtgshEUCJSHwOw5ouy1e1LyPC3O8uSyuJTwSPNaVuLc990vn5FbfHFvwCjMZKuouJwgpCIJrLU2OyPnGLVDjY6\\/+z5fuWg0rW6O98Ax27JKztvqsm65S4vblVt3v5Q7+06cyl2cBz5P\\/4cvwqPd8w5+y8rLuu6bedatkCOnocipc7PSgPMgUGkC\\/P4r20EdelhnDFFVIL77DhtuceDJ\\/Q47EMvWt7S1rr1xHTQPP5wv\\/NZThifrEVhm2bBcaJlxGan3dLHXaD6D0CGKfrOzlla2lF1Ka3B\\/Tcucn19rnDFvvNk+e5A1C6Oks1hKCA0EepDACy+FhsgrDyvx7ru3T4GriHPBglpebAy5FfGHP+TjlfYZoXMOkZE9\\/7x84VeReTXSLE6T99qh84CzzuZi111qy2ncha4dtjrWadZ2YPRo06FXb4mKRdxLMGgwyVVnyw9iqyiBTz6RrrbQILFCD5jNt4AD0aJduDBhKJVBJGYTJuTjtdnmifCVUaPwz29ioQudbhy3m0CK\\/kRlg3td2h1\\/bfj0Xff4tXx5oi7zZOs8dvJROdNOfcUVjZnZoQokTZCjKxHyekB6DlZfI59e1dLBGRDoQQLOQdE7toTjEEVf0xmEHsx4riyFxluMDu3HrJLP8JztvrUNw9dGeMaZ+cLPlW08nErgv18nnRHNzOYryuvb6VlTH+zQyafsYLmtt4oWiIkGWIp+kxNl3R9wn67RqwP6Xv3FFzqb5rffSjBM2CNKf4dwIRoQqDYB96kKDYxJtDZp9OuKy0GRaqXrjbW0KqTbfaml8vG6180058OXyoLEc4hbN702RTjTPQK1zsjLj+TG06d2L31pMdMEM1\\/915gfvqfKY\\/c3HhsiFdmQHzGcMiWfXnU\\/h0gBCHSKgBvlKsrk9+ToF12MlAtbSMAzEkdLe+d8XaUovLuZf6++YQ1XUh6qorXTDjBszfDsxL1PPkky8WVCV8LoePJkyGwoOVx\\/PTGSQXuepXA97TQ6hw0EQGBIAiMXtcqUdCKRgeIJJoYMoq9uGGVn1oodODlycebxvnUcX34VLUMZ8ReDJvvfbQjn0Drd9jx5+z+5PIiMkvsTjofMhiJ\\/5vTQietKEfGkKWmHCgPXQQAELIGll6lnkNBCTxaS5dQnStwqD41R8v6m\\/0ctcjZqYfcjL7HadIh4oI0EaqYDjntUWHYXzIQzGgr\\/wQfXsUGWJ7+KGioUXAcBEBi22ljvNIIpH23NGC302gJC82CHrTDPj8\\/XPtPcGaogUJg+XGmxLEa9KdhKRWD6jGSFLvx\\/4w2Q2VAC2z51ljjP8fXXwHAohrgOAo6AzNDkuo5Tunp\\/\\/hHKpIuK\\/hTIOXD1uoJHDOu7mz9eYgniLcbMO3U+R\\/+xlYnAX\\/4STuSyyPBQZvfcQ7LEVo9AjU7F5Z\\/14LtvYYPq8cM1EIgJ8FrJrDi+C9kbJZ5MJb697w\\/4PbY43HBP\\/PJO81nbAxDG0fcCKBmAA92XB0kZ+f9PPwFnNJTIeOIYz8xXaOXcUCHgOgiAgCOw7Ta6RSgK5Pe0TjJQeQK6AiSGhxw5d4sPmAVf5uO1zjr0vK9QuVZ\\/\\/F52sO6a1j6VOOoUgd13j2QVjH3w+vPKK\\/nKQ6fy0d14PC\\/RKdnzlLDdTR1iB4HKENhxRzI4olDekfC5AfPBBzBIWphbbKl5CTe\\/\\/+yzfLx4+lgfHlcUZAKQwdwVBp0XHOcnsM3WWeWBdemTf+crD\\/lTWO4QaqZTVpVXskETJ4JfuSWI1JWKwM67eOfhHbs\\/9\\/bbdIxNCGy3bZYBZ2Z5ezSSPSb8Xt7L44OPYOBEFmXYuxXO4gqxlxPpknsFg\\/e\\/dcX0\\/IvSu8XsuLz7hsVuO6O81wWIiyCgCfx5tzQHRQrFSvVOG1dY0umoynHYoxEZIdvlLpWh997LZ4B229WHJWHq\\/Ttumsyq0Or9dK4+1spLtSqlR8XLrPcZ5MnhP\\/+RUt4Vz6OPyqdPedKGZ0GgcgT22CNUqKRBevVVclrYhECtw\\/WtCTLiPBWo3N38nle48y29pDxefx0Grnmq7XuCp\\/u18lJOiJ25nR\\/dVfTaF3cvhMwLDvny7itCfA4LEvWClJGHjhH4\\/e\\/DLq+kQtHiDh1LTAUi2mOPbOND7F59NR8v3QPgnLn7LM5XGl58OV\\/4FUBcqSQmK1xaf\\/hapbLT8cRyCzzSKVUpkldNd9yO8t5xoSDC6hJY0y1NmO2krrgcCqWlu\\/fexMPzIqOtjfrLbo15\\/URzx7wEqw9fx0XHt98GeTRHtN13Z8sq72I97U55GcLf2b0jF4a\\/BbpF5f2F51HeyyAnpKEiBGhSB+2QkvO6X30lFEqLcv\\/9QoeedLgv5XToq63BrXEvk+h\\/VIm49BLIQ8uj68dqYqFkWeBplbuewlInQCa2kjE7vPc9Ul9\\/Sc4eGwiAQEMEeK1hqSHX7h97HA5Eg9x3X+LhDY424uSE864lPXF9VWGwXZBu5jHlNP6BLkgtjq4ev\\/KKXSHMvSf3eqP\\/L7EkdGcoAcnMiNLFrvWJj4cKAddBAARiAlOnKgeiupJFsfAOPUblDjbZ1Btvx0i996P\\/j+esAO0eDFK0FQdy5sqhz3sWTiKUSPf+PTPPyoIqXZFTT+7RQm9ENl6fkk591Ci6hg0EQKBhAgdP9QolTly3QJ9+Bg5Ewxy3Zv0KUN4xB7x+diQT5SxENs\\/Ohzy0PLp5\\/JpbNCRNf\\/jcem7Wv26msNxxf\\/FFqEtUIdLfoWNSmXLLD6krIYGDDwmVShwH7UnBnniSupexCYG1xmXzImZXX53P4U6Zkgw\\/7N5\\/dh45C2xlIPC0+wKE5OFlJK10Kgs83qIMKS1nGp61jYVkq1zbH\\/5EtJxpR6pAoJQEDj4s4UB0F7I9fgKLSwRyq536NRyZm\\/cVxQGTQnkkl7Sd91y+CkOQGfzJReDuf6W0zpX+\\/OVYyKoe4JtnWT72dZKuBGmHTivZ1Xse10AABBIEDk06dNuy0C2OvO+EE9FV\\/u9++5ORSTHk0bkXnqdrrW9BlzuFqd6fU7x4h94626KfvPVWVRbEkUd7clLT\\/gaHVI\\/5nrt7fmkt9ZnngV89frgGAjUEjjwi8dlawlk9\\/giUSkMb6rO1vN\\/NJrvcufXiu3Th0LU0unt8+WXeIaVV8i64ALpTT0Ljxtfnd87Z4FePH66BQA0BmqmptsvLO5CHHoZSaWj7DvEdet7P1mpa6IkKFhy6lkZ3j2dM8w4prYV5\\/Q3QnXoSWnll4eftDdkisUc33wx+9fjhGgjUEDjuuOzuY2p13HcflEpDG8qhv2RXj9L3N3sMh94sse7df4xbOCRbf+bem68sdC9nnYl5+eWJDy8NrB25e+U3fMB89TX4dUYSiKVnCJxwAitVWpchnZt7N5RKC5snlvFGXFoTwu\\/FF+la6xsceuvsOv3kPm6SIStveX+uRrtTeZiPOQPqiiTWnZif1ysex1P3cVwEARBIEjj5ZN\\/dJU6J93z+rjvh0DWzffapXwF6OefiKXDomna5j7fbhsuC627XTik6fv9D6E6WBH\\/6qb4ejVkF7LLY4TwIZBI47bT6ijXn9nwtzsyIK3ohbXEWXRGCQ6+oYFtI9nrr1fmO2jr17\\/8L3cnCyssAqxa5+5rDNy62+iMdYwMBEGiKwBlnpDl0r1izZ6OmrIHutVcaL2+YXnklHy+00DXtch+vtLyXO1Xq4i7k6L1wuVPf3dTNnWttTOKTTF0xPujgfHrU3dwhdhDoEoGzZtR3UG7yhy6lrYzR7rlnfV5w6GWUWnvSpB24f4\\/OTp4nBGpPvL0Q6sUXkx75hoN25nR8zt\\/h0HtBzshDhwmce45VHP3+zyqTVi58ehMKZI89Qj6aFR2\\/+mo+Q4QWesi73P98WXDOXenRiivmKwflznf+1KV9IaArSHNuA7\\/8lBFC3xG4yE1+IYaptsZ8JdZDD8rELruSoRFetfu33sxniNihR3JQDkLifAaLswTy6NafL\\/9Dcq7VF5HT7zbMVw66la9OxbvTTpZPSvkWfnknaOpUPhAPCJSKwFCzXV16CQyTFthQDv2dt\\/PxCudyr3UYWG1NS6N7x6+8RHKurdDJuV13yVcOupezzsQ8fq0MfpGTxzfonZEDYukxAtdck6FYkbE6fyYMkxb5n\\/5Un1dehz5pcv3wMVOclkb3jnnCpWyHfphbxbB76St7zCNH1C\\/nZU8\\/0gcCpSRwo5ue0hsm\\/R6LWhuYTzkU2447Jg1R2Ir+4AO63vrGS0Z6eQTdurb1AofeOtsin7z22kQ5kO7jaD9ter5yUGRaSxlWzQh3\\/5pp2WXArpQyQ6LKTyBYMSqlC3Gam6+6\\/PnoVAq33z5hyBPMPsw5mcgE+rbZzmctXbfJ\\/ew55OyxdZvA6afrShcdhxU7dvjdTmU54\\/\\/gPWPiZYGTjt1WiDbZBA69nJJDqkpP4B+3ZzsPcianngrl0kLcNpodLOlo5f8n\\/87Ha801WB7s1MlJhI4CYxq0NLp3nFwVz8mfWudRC\\/3Bh\\/KVg+7lrP0x3\\/uAZeNYJStF\\/J9XNGx\\/OhADCPQcgXvuYQciDim5\\/+tfScmwCYGtt0o3QsItr0OfODFqoUeOwTt2jvf2f8JRiCy6ud\\/yj\\/X15u23IKcs+Vxql51NW51OKq+8il3W0zgPAiCQSYBbEtlOipZXzXy4Dy9svVV9Q\\/7pZ\\/l47ZGYuCbZ\\/Y7P1spR6FYdW78c\\/PRjvnJQjly2JxXHHl2f3SzMTtke8Ai19wk8+VS2M6dW59SDYZh0Kdhiy\\/rG6Isv8vHCxDKadnmPhw\\/ncrDIMNvNnhhHwVOaljft3U7ZTjtE7OxYkbil7nqk+BXT88\\/l06Fu5w\\/xg0DXCDw3v75DnzwJyqWFs\\/mmbIxqjHhk1BcsyMcLDl3TLufx999llQEe7zBysXxloJy5Li5VMk6EdSgcI0KVoa+\\/Ab\\/iaCOkviLAc49rpz7Ao6yjd7h77QHl0gVi4z9kGXNmmHdCDDh0Tbucx489FpaB5GuRJZaAztSTnPRu8DvzhEN3FeN6T+MaCIBAJoG331TdXqRMkSOXFugOrnss8\\/G+u7DhhmkGyFeIvvs2nzGHQy9\\/kXrkkdChU6tSO\\/XV3fv18uejGyn8ZWF9\\/VlxRbqODQRAoCUCH30cGqf4nZb9XIqM1JprkLPCJgTWXz\\/kJRUfMeg\\/\\/gCHLqx6de8WDgm+QvAVOioP+OwqW\\/I166BHr6pEj\\/64RT79yY4ZV0CgDwg8\\/1z9GvNSS0HBdDFYd0K6QxeDtHBhPl5ooWva5Tw+\\/zx24FKJk3W93X\\/r6C+6KF8ZKGeui0nV3XdYdoleQNEd2mMd9GI4I5Q+JcDLfYYtDK1gcOhhwVh7PBnrepWg8P5m\\/8GhN0us8\\/cfOcRnV\\/+8Ew49SyozzyM22fbGLeec9TDOgwAI1CfAXcT2HaBSsrjlYc+tvAqMkyY4bs00h84Onrnpu5s\\/hkNvnlmnn6D59rW+JB0Ulv7MlggvWpPt0O\\/ExEnZ8HAFBIYi8Msv1jjZd+VJoyT\\/J7gu5qFC6Z\\/rY1fLZgWH3h\\/lYP0NEmUg0YWcdy6CXqYoEzPV2hyuFHOPYS8TQN5AoO0EdI057E5eaxwZL2xCYMyYhDFXPRv8blDubG2PFnpr3Dr51NLL1CkDrjx0MjXVimvllRPsEpWhn36CvamWRJHaEhLQDj08Xm1VKJgW2AorpMwMpp26vrmFYzj0FqB1\\/BGrI9oRqRXDFnXrfHc8QRWKMMFO6Q6\\/xqhQVpBUECgnAeXEY0PFLfWVx9A1bEJgmWUTLQxlkPg1hdzZ2h4OvTVunXqKxpwku4v1\\/\\/FujEWnUlOteBZ8rexMjd4MGh6fUq08IbUgUEIC2Yq23HJw6FpgPOo\\/m5e+t5VjOPRWqHXuGVpFrd6AOF5et3PpqVJM856xjYREg4ErQ9x42Gkn2JoqyRNpLS0B5aBiheNzSy6JLncttlGLo4WuefTb8QMPWr1QXezBsW11Tp0KfckqE9ffEOqO7tmg3i0s1ZxFDudBoCkCyqFHXWGibKNGwUAtWrIAAAAnc0lEQVRplIu6hTdCXmGLTd\\/d\\/DFa6M0z6+QT11wTOiXf4uTpX6dNg75kyeOUk4mNDLqN1oxQXe9XXQV2WexwHgSaIBA6KPlkjfZYaCLEqLsIhRMcesiol\\/+dfjrpijilWr257jo4pSz57747sUny+80Mi5aiffxxsMtih\\/Mg0ASBWsMkzmr0aChZCDKDle2GXWzR\\/Kx23U2MXno8z8zPH0eYH\\/xrhsAhh7J8pAfLL8zCTv7BByCfLJ48p0WiXMvrC7v\\/7DOwy2KH8yDQBIGEkqkWSK+\\/Q\\/\\/mK2NowYiHHzLmlluMoW4\\/6jbdeWdjtvqjMXvtZcwZZ9jftEFz+ulszKWyExv1qNuQHPq06cacOX3QhfPtf5s3UOuuG8Yhccl+9uzmw2yiIODWIQjQLHEii2RLfZFh\\/zMvvwz5ZCFMe10VMsx6EudBAASaIKAdetiduNTSvWOgnnramBlnGkNGeewalC+bVzsI0HWZu26\\/MO\\/clU73aD7Zx4sMD5+ndZ+bfS+4pkuXjoPDlLAvvaR35NFEAS3NrRtvZEe5WzknK3Pi5DFLXLqofv2Vyq0u12q6aauDyy6Hcp1ODmdBoGkCXtG8oWKjxd9dNx1gKR54401jDjjAGDewjxy3muJW3nvzOZtXMjZuhP+AGW6P3XnrkOUZuk4tMDJKcs4ZKFcREH5ROBQW\\/WxFgJ576VVyyo1t621Qa\\/i0Ibwdc103BrJNd41xaxuIvMM9l6k2RVzxYN94w5ZrqRg7PVPs7PktNoNDr7iIkfyyEAgclDijaM\\/TXJYlpUOn4+67B83kyQPGfy9uHfQi0nKOWruRs40duHL02nlyC54Mj32OnHN0Hxtu+V\\/rxJ3hipw5hXeQrVQMnXK+Y489ah26xEthzXu28bAajRP3NU6AZoJzlTspM5GTcjJyx42H1U933nEXcQtnWRQ9onI99WCU634qD8hrWwmo2jI5O\\/Uru0P\\/1a4\\/fv31xtCEHt7x1TpwZzyolR7lTfbcaiCHTcbGjrhVeafj4dZw0728Dw2Su5da6BSuM\\/ASLzOU9PCCFI0JcNIUH4Y8L3uKbz4cemMg23ZXqB+6vGCp4WzovCyqlG3Zez3hNeazn8cVEACBhglkG6kydrnTwCNqya7iFnqwxiHowguNhbSuteGlY+8k\\/f3+nPDw15LPu3BtOEFYUWuNrrmwonQdeUTjrY8DJtG92fGihd5woS78xh++58qblIW4UhiVA6xMmI38wANDdjHDqMI89+7GdSQ7FlwBARCwBMgxpTuRFVYsh6K9YUein25Hn6\\/o0iMOV+\\/T0y+Go5W9dvD+OIpHVSKo9Z4VPnXRfvxJ4wynTKF7Ez0FKq777ms8LBTtYgm89162nEn+22wN2WQR\\/8Mf6rOjKXWznsV5EACBpghoxxge8\\/rfTQVW2M3\\/+pcx9N0vd\\/uH6YodaNwqbuQ6OeN0x+9bW+p6Imxx6rJPhuXDsGmxz9Infw882Jyh2mST+obP5dtWEkguf97NmGOOMoa6M2+4acDF9dJLxn3PS+vcFyYIBOQI0FcScbmjSrCqaNH5\\/fcD86yiwp+\\/Rj1XrgGheskcx6wncR4EQKBJAhnO0Cpep9ZDX\\/h\\/7Pz++ldjxo+n9PwWv5f2jpKdrXeo1ihExoGdq3LG7jy1dEMjQoZXnqHPyugzsZ12MmbqQYPmb38z5sILjbnookFztHWUdI6+SZ81a9B+oz5oTnJTV2azWtzO8z5rlv3NNuaRR5o37t\\/Y79Z13gLnEedTGUKVt6zn6BOrZeynhxMn8jiDffYx5qgjbW+H\\/ab+EvsJ3C02vffZVj+9m3\\/3XWO++rr5dDdZ2Cp7O39h4OUvzGVPZbeymWt3whOVH10ZJr1pd\\/QIHwT6gsBPP2onknSIg84RtAPEr\\/83YObeawxNBzlqJCk0O\\/HQidn0KEMghpMHsnnD6p6xLWJx1Nq5x8\\/Y8Gnil9\\/Z74hpApkvvqDnm9teeF6zirrFVSs+7wBCqlCk5k05c82H8yYy473OL93rmNRlKM8neNKz9lXCqFGDZrXVjdlgg\\/+ZLTfnys\\/ee\\/PngEccbsyxxxhz0onGnHqq7S042pgddjDuvj335EoDTbSjfzRBD\\/3kHLVqaQKf7bY1rhJF12ZMG7A\\/nsxH9uedaytJD3TX8F98sZRTYhWWTZLbzPO6m77mSnPn7n73fc1NlbOoXG68YfO62LnUIyYQqBCBr7\\/JULbIidBEGkVl51E7VzO1YsaNNzxq3DoMmTBFHDc5Efq8hRyRezetHKZ2ZmRQqYXtDSs5JnFO7GwXs9e3396Yq682ZsGX+fMRvENVTlLStfba+eIgR+krJcrwRbKQePw++mQuYGTzLmmjvb3mRuhbrsKKGMfv\\/e09zDxyUlFclA73c8+xc\\/f38X+Kh2UQpdXFZWVgudO9lE73jD2uu7f3SXrkPnnWxaHCop6Gospjs+Hsugvnk2WUcOg2D1factZsmP1w\\/933cFlw5TYqb1yGWV+n7A9u\\/VAOkMcOEOCWaq3zYAM7YLbYsnVl++rrAUOrU1HrSwx\\/6LC4Ozx5zik7OWvrINy1aO+dvzgfdh5i\\/CnN9OnQwQcb8+ijrac7C\\/trr3lHxQbJpsOmTY7Z4Gc9PfR592mPCk\\/CrdnTPXKf3Yus5D7nTMmZWyfDTjxKoz4XVX7cvXSsnLB\\/jsKQVxZkfNkA83UOP5SdsND3yrHsozS5sKLwXF6i4\\/i83G\\/3Qbq7N\\/hs\\/FpUpiSPdi8yoLJqz18ws\\/gyN3SpKf8d5zsuipswjOT+9zPBrfxSRAorQeCjj1MULVI4MtbbbUfXG99ogYWDD4lmZ6NwrNKy0ReDnRKfGEZRdL0XY552T3Rt5MhBc9Thg+b5F9trGJ6bL2lP5oX\\/TyqgpTEicg6B49A87DHxFEfq9jFj4i2OPEqrvkbhpFznuDgPYWXAxuNax9apq2lt\\/QQhUiGLnDu1xGnykCgOl86oda3zI+c5Lh8H3cPx8Z4qKvLfPW\\/z4iovNnzuWWq8XBZx56pj2XHrvOjj6+x8CEXE02th8Brxojt6z2XuzjvArddkjvx0icA779Q3Un\\/6U31l+89\\/jJk7lwdahdNikrKywnJLxh4nnIkYdDGK4qTkP+31OW\\/cB8zKYwbdnOxzbqufviKx8vKO2iCRg4z+27xRRSZvfNSbofOffsxchQ230BPpIudtf7XXIpnQdUl7dK\\/nq8PygxN9a11fj46dbFXYIvsgntrrXDmQ87TngYxx2dHhROmkfHVjEZSaFrpKD6Xp\\/Q\\/zyz9v+Snj8+lfbojMB82bb4FbGeWGNFWQAHUj1zoNr2y8hrHP2HsfGDcafJVVotZT5KTFuYjT1s4hvqYMYHxdnLzs5R71n+6lH824Ru\\/DaTS4T1Hnju6\\/P42Vd27HHEPH+bbJk+vHQbIinmlMa+Xo0+avedn6c2n30bn0e2srCVnPp593slfybSUdP\\/\\/c+TIwzg4O1GmNy3BUZnkBknzy78Wn\\/TTMifIQVyh7MdfIEwh0gQDPPJZtvNnBDBv24w\\/87bM2aHws71gjZY2VNKG8Gc5Bh5d0UjTIjAbRPfRg5413mii4azCZL\\/\\/\\/5JPypzPNoWsHLjPFff75gKFR93ffZcwVl\\/OI8kMPM2bXXVhO9BqCHU66U\\/bc1fWmnKzPtw+Lz8XpDcJT8UilTVVMks4xGab+v8+++TmnyXeoc6NHJxy6ygenb6gQ+vV6dlkZuVh3ZNmvkkC+e5wArQOujWVwbJ2zTFvqViyLDVitcXZG3Lai9btWCYvfq4pS07PR89H7YnE8pNwb2VH1ZV1RbJb93E3yFOchZjJops+gd8n5NlpYxschTlnYtT6X+3ffGvP++8Y8\\/5wx1NNAn+5daL9Dp7XejznSmP2sk6TufnptQnJwMokrZ0pmLr\\/Rf3c9TG\\/YjW8re\\/H9Pg+Uv9jpCz8KK46P7k3GyaP3aZ36fITzPB3mgdLInP5naEbAPCH36rNU5rg8J8pJJPcN3eqCvZp75AsEOkzgLjcgJTRUcWvJGti\\/nsjvx7WTqTm298kzbMA5PDmnDXV8zio0tcCPP96YB12losMZbyE6GrFfk3dxSHY\\/cyblO9+2264cB3OKjKBydPPm07nOb1Qh+PRTY955Z8C8bGeje\\/KpQfclAVUOqJeAKmE33TRojv8Lz+53pv3+3E2yYyflof0tt8p\\/2dvJeuy5c84eNIfYsQdHHz1grr5K7qNnBs2t9jrdQ3sK\\/6OPuu00Qz3RZWHMmG6nrfNlopEYqWxoTmILxA5gdr1GKOIeEGiQwE3S6oychnbIpIhnnmXMhAncogoU015z98bdqtbR2BY3KaoOg46phU57WujlwMmDzgE0mLxS3cYTi6S3NIgNdX3nTfC669owYqbWgehj2yKcbWehyxsHnm+ewJdfJRyTlbeWze9+l78y13yqyv8EzUwodsPZBmsffO\\/WgBuPU\\/5cIIUgUBECV1zmFS5WPLVu8YUXDpg11fe32lmTA6dnwvXGbdeoO29HR9tr1H27mZ1h7Jn5dG+1t3PODllJK8Nxs473uuvy53GNxMArkYnsr7g0fxzVlkJ3Uv\\/O26HsRR6y32F7yCVNMjx1dKJnQ1VSaWrltOdwDgRAoAUC556TUDZqeUQ\\/eh9+7bW2VX1gZMwiB+6uUze7uldq3XSO3oOT8\\/vwg95SVjc1a5Bny0oZp9lziF2+bd31I9YiA9ei8TLBMpP5+Lb69BNPhHKJy3skHx770Grovftc6uqISmduvrm3bETvShI5qwSBk09JGCrqeo8VbsD8Yw4rHA\\/6YceiW6Y0EcqyyxhDo7NbWZCkEpCiRNJc5VLZSdvT6nB58\\/Mn+92\\/5quPKc5XXskfR9409uPz\\/7wzfNWSHPxJYwf6kctQeR69ZMRNjQOhcizl+tvvwG0ohrgOAg0TcBOZkAOPFY4U0Buv22\\/jVidN5LHkEqGz4QkjGo6q8jcGn5TFlR7fen7yGWaVJ6O7\\/5kMnA9TGz86fuNNGMA8fFt99io7YC8pF\\/3fTdvbauA9\\/VxUlmP74ss2vgzoacEjc90goN+P+5a5V7pLLgodCK0Jfcfttjv9w\\/B8N9Le6Tip9ayNOB1zS4MrQG8V4GzpO3IdR\\/haY9C85d7ldjrniG+Gm2+c9MJXdrWcri9g\\/ESvUf7ii3CArOZFxxMm9J8N6TUZIz8lI7DG6ukGSpQP81N7gdHgPuFSux+wS7LmN1DbbpMdB1UePvo4fxw+RzhqlIC8bpGu4qT875oLuSRZylTJ8cyCtldL8\\/vzbmCWZIb\\/IJCLwAZuYgffIidDRa1CUcK334DSCWD6bt4bcqoIcWXIGSlrrH75JT+rTTb2cWjjx\\/EOmC+\\/Illh6zSBffcLdURkL+Vh\\/rz8su90ntodH03TLHyoLCfL88knk\\/5gAwEQKIxA+sIJYrwGzIIFMFQCe\\/nlvYHSBt0PkJI7W9+Pd92Qwl\\/2vhdl4UIYwdbptv7kdltb2aeMmyCHRY7qnXehJ0m6fzlB6wuXZXHq1Gi4HqvTJZHhPwjkI7DOOrU1Z6lV0\\/7HLiyCkS9H7Xt6xHBxsLT3TtbxcsY+f9xjVonCpfBSHUj+OBBC8wTWmch6Ig5J5M89Wb+ZH+xMes2H2ttP7LKz1pdanXnqaTqHDQRAoDACsuSpN1RJJSwsquoHlOpgrQO255ewXwAUkcFRiQVAtFPnAXJFxIIwmiVQ+z21r9BBLuk0x62pW+i0LG5oW9D7l84NZ0GgZQJLLqmVzipc8B06atAh2MggpTj21ccW49DZOYSGT3oAFlu0mDjCPOFfIwSyKrxeXo2E0l\\/3jBiR7P3zlSB27v3FA7kFgbYTqDFU6ntRvtb2JFQiAl6DPeFolWMvbtWoRBxRq4ZksfLKcOjdKyzpciHHtLSdWKl76SpnzLTccrJFrv+vtBKYlVNySFXFCWQbqtGj6Ro2IkDf3ScrP\\/yfuxL5c7N8rL7+JmEEpXIVTbm7wYYwgvkIt\\/b0woUJuSS6jse7tQ5aC7tXn6KJqFzvhS3DpCdJ3dmGBhliAwEQKJqAd+ih0g2YlcfAoQvtl+ySobqFkTzec8\\/8BuqdtyQOei9v2YtDjxzItttSlyW2ThP46GOvIzIYTst\\/8y3yy77TeWp3fHNuk7LM7ELbMmgOOxzM2i0DhN9nBH52I9i1sQqPadnUPkOSmd377w0NlDbodHzYEfmd7aMPhfyTcUxxi+RkJhEX2kRAV+bYMVGFy36FEH3psMcecE5J9H+3M+uJE+dxBlElNaqcXpSYgTL5PP6DAAg0SYBHmWY7kX6bq70evuvtqnN6xLl2tmSwilgGkpdfTchDvac\\/\\/XRUsOrJqF3XHnxQVeaUPLgMDJjDD4NckuwPOlgxs\\/rhBw9y+S5iIaNknPgPAn1N4L33QqXTToqOt8caz3H5mHEmtcDJGMmeDZMwu+4aYplvq12YJYzr0ovzx5Evhf359C23eFlLq1PkTvtpf4NckiVj262ZWdyj4XTHc3zjNTBLMsN\\/EMhFQHclagMlx3vtBaUTwEccSSy8QUoe33tPflZrj\\/fdlBy+OHQaeDdgzjs3fxySH+wbJ3D+TC97clDykzJw6WWQS5Lm2NUiZlGPRrKFzqPgk0\\/hPwiAQMsEnnjCGyoxTrInozV1KgyVwOWFJNIc+oDrTnzxhfys+LO0qGWTqDyQPG66MX8ckh\\/sGyfwp52pYlU7MQrpCjkqLGBUy3J49GWG2BO3j8YdsHOvfQZnQAAEchDgVmWak+Jzxx4LByJ4f\\/97YiEt5lpmn36Wn9UKK1AYtWHLuf98mT8OyQ\\/2jRPgz9LS5ULO6QLXgm88vP640\\/NKts65nPcHBeQSBDpGYPbs+g7k9NPhQEQYY8YoVnpgVPxpmdzZ+n74CG8E6ZO1pCFsPWQ8mYfAqmOzK3LUc3IDFhkJ8L7\\/vtKVlAoqBtsGuPAHBIohcNVV9n3gcDZWspfWILVGZ54Hhy6kaRrLmE3bnK1y6M4QRo7ExrfccnQNWzcIrDVOyT7FQX3wEfREy+WRR7IrQKRD++8HXpoXjkGgEAIzZyYdSPif1zMuJKoeCCRkEzt3a6CWKmDqz48\\/qXUa1PqTeDb+AxlJbN0gsPoaXg7Ua6LlwvLpRqrKG+e1rsfC60uS1+mnwqGXV3pIWWUJ0Oc2SWUTB0L7Wa5LvrLZKyzhX30dcdJd7ZaPfJe+3nr5DdRTTyVlYR24dOfbePfBFweFybPZgJZYvFY2iwyjiWWkDDQbYm\\/f\\/7e\\/UdmN+DhGYSXoOprTARsIgECxBE48ybc80gZ8zb0bikfE33ZTsvKnY2TEeQ1sa6Si1xVFfK\\/P4xnsiHnVKpfKFZ37y4lkILF1g4Aey6CPST6jRkJHkjLZb39tV2gsiHLultlDD4NZkhn+g0BuAkepb6vFOYkTof2DD0HxCDJxcE5cWsyWjeZ0cAFTsp57jjaC\\/h2kOPhLL4Eschf4lgMI5a1lP2YVyCWJdfNNdVmuZffeB2CWZIb\\/IJCbwNSDSNm889CGio6fehqKR5CvcrPA1RomYkQO94wz8nM6+qjQCCYrWHeityR3eW8lgAXuU8FQ9nEr3XYrb\\/S7\\/LJvJV1lfmbFFcOynLQrZU470gYClSWw996seNIKDBVvwLz0IowVCfekk9MMlK8IFTHhy+6718ah5fL8c5BFNxTtzTeJu5e1PibHvuOOdA1bSMBXgHQZJvvCE86Ed+MfCIBAAQR22bXWiWin\\/pYzZgVEVPEgeGlUb6Q0Izp+8sn8zpYnrpE4tAPhc59+mj+OiouhK8mvN5siyf6AAyAXLZhff02xKWrWuFXHgpfmhWMQKIzAtttY5ZLRqLK3RkocFn9KVVh0lQ1oww3ICHknm2x1fPLv\\/EZqpZVkJLDEY\\/fBO\\/vK4qt0wu+4nWTrdYKPRUaD5oQT8su+0oASiU\\/7\\/FKX4003A68EMvwFgWII8IxNSWPl\\/\\/9nAR1jW3JJZdQDJysj3fMzCiauiR2Idxz5Y0AIrRC4\\/Aol+1gupBcsm\\/POh4PSXJ9+JoWX0hl8fqlp4RgECiQwcWKK8sVGa8D8+CMcOuP2lRwx5NJqG7lYUQbdfhYXGz5yFr\\/FU78ubr+DLlDsCKoJAtOmhzpCvTO6h+b6GyAbjfP2O7Su1B4fdxx4aV44BoHCCNSb0pKNVmFRVTagrxaEBlwcuRj1ddfNb6BefdWGoaeWjStVbBCXWCJ\\/HJUVQJcTnvz6QOQv+3vvhWy0iC69mHjUOnI5x0vR6idwDAIgUAgBvVynKFy4LySaSgfy3Px04yQOnQcW5svi08\\/WN4LLLAunkY9w60\\/vE30JInohcpf9fCe71sPvtSdPOzldX4TfrFl0HRsIgEDhBJZaqr4jKTzCCgY4axYxUu+y425xHsRWxBKzr7wSykGchcS73kQYwW4Vna3+GMqGHJOXz6D56EO6jk0ITJ6U5KV0x7J7\\/HHwElbYg0ChBBat083LNepCo6tkYHu5OdSTrQ5vpM47N7+BYiOXjEP+D5gDC5iJrpLwS5DoCROSDkrkwvsff8gv\\/xJks7AkbLN1fV7vvgtehcFGQCAQElDGKfHZ2ohFoXjEatz4WgMlc7lTpefsv+fndPddtXG4CpXtDaDJS044MX8codzxr1ECS7uV9JSeWHmIbFDpraU4fq2MshxxQwWolhnOgEBBBLyh4m5E3\\/Lk7viCoqlwMDSNpe5ijb\\/bjwzUrJvyO1ueac7Lgh2F\\/3\\/WjPxxVFgEXU46V6qSMqH\\/XC66nLySRT9qVH2HXrLkIjkg0EsEyGn4Fb6k5UmGigfM9VJeW8tL8A26tM5o73o0Bsx33+Z3thddlDCCamYtchyXX5Y\\/jtZyj6fiedtj2UeVXtt7stLykEuyhGhe\\/piZjcTnl0lc+A8CRRKQVoZ36tISWQWrSEWgfUtZ2Mi+qBba9BkcR9wToAbeUVy33ALHUWSpbzSs776x3KPXHqHMudW+jpvHodHQev++H7635ThRGfVzKwwafn3V+xyQQxDoOIFPP\\/eOKnYkrhXCtWl+d9jxZJUqws8+84zEoOv92msX42hPPY3C8XGF8hg0\\/3DTj5YKTV8k5t33QrloGdHxdtsWI\\/9egfme5eVb5b48Eysq01tvReewgQAIFE5gHi2NmhgIpw0WdzUXHm2lAuRFV6QXgw2Udra77VqMQT\\/xJArHj1\\/QcqDjuVg6tSvlxumIqmiJXMhp0W\\/vfYuRf1cy14ZIh5r2df\\/9wKsN2BEkCAwb9vZbpFy+Fq0dFZ0f49Y07m9SV18dMvK82PmeVNDoc54OM9uh33cfDGE3SiKvQR\\/KResJpjENpTJ3blJfwld5xx2DchwSwz8QKIiAc+hxC93OI07OPf4\\/aDbbHMpHK2lpA+4dOlWEBsx11xfD6MjDag2hjuuhB4uJp6Ci0zfBXJtZoeOK8NlnQS66MLA++B4tN8hWjQeZcSZ4aV44BoHCCLz8cn0nwmuAFxZdJQPadZckI9+jQQ73qafpf\\/5t6y0pHt0S1MeD5n7MF54fcgshuFkAlUPSlaxFhg+Ya6+Fg9JYz52Zri\\/uvbrleOWV4KV54RgECiPwzDyrXKpF7oyV+j9lSjHOqrAEdyEgmiRDD\\/JJttYXLCjGQA01Gcdll0IWXRD\\/sI02SjqosKIFuYRSOenEsMKrK0B0jMGdIS\\/8A4HCCDz+cIpDp2736HfI4cU4q8IS3IWAho9gHuLUQ4dOxr2Yrd6qdySPq66CLIoh3VwoY1dLOnSvH9SjcombP6C5MHv57qlTFa\\/48zVfCXr8EZTjXpY\\/8tZFAvfcp41T7fFfju1v5fvergUvE+1wJccbJvq\\/8grF8dnKdbnXykAqV088VVxcXSxylYt6zTVMogyEMnqMKsXYYgK77Bzy4a72\\/8Wvk157vbhKcBwpDkAABIYNu8N92xwqoOuCj7rdTzmtv5UvWAFNvYoQJ\\/vHrYoz5pMnh5UFiYP21Cvw7DPFxYWy3ziBddYm7gkdUf+LmCWw8dSU\\/85NNwt5hT1ag+bzz1GOyy9FpLCSBG5ys49lG6uzzuxvh37rrWkj3L3jPcKNTC9G9DVLTtoKhDaG8+b3tyyKodx8KCuswPqR\\/sqFrmHTBNYYp+1JpCuqMvzL\\/4ND17xwDAKFEeD3sloBw+Pzz+9v5Zs2jfIvDlz2nhHPv16MOCZP1nH5OKR1OO\\/Z\\/pZFMZSbD2VEneWFucLVfJi9\\/AQv6FRbfl1Pk\\/0qoJfzjryBQFcJXHCBdRKq9izOQ\\/ZXXEGK2b\\/bvm5WK54RzM1HnWBV5GQv7NC9IdStczqGQ+9WOfTfVLNe+IodViNMk4kvw86Jy+sJO0BusUVRKU0jhnMgUAgBnuQhVEBx5rTv9wVBNtyADFAWnwHzwQfFGahJroUexiXdvJQGOPRCinxTgfz8cyh\\/XckimfCnhk0F2fM3EyMqtzwYzpdnOj96dHH60vMgkUEQaJYAT1uabIF4Jbzjrv5WQFrXOTTivnXG55slnn1\\/soWerEjAoWeza9eVzz5TDj1lchkeANau2KsX7quvKl4pFeFRcOjVEypSXB0CRx1ZXwEffKi\\/Hbos+ygtZdmTs11iSar4FLcdMCmSRYrjQAu9OM7NhPTaK\\/X1Y9fd+lw\\/EjCfmWd1IrX8ckV46aXwDj2BDH9BoDgCBxxQ32DxyknFxVelkN55y\\/dUJFvL9P8PfyjWmE+eEsoi7BkYNM\\/OLza+KsmiW2l97AklkxRHddBBkImWTfiZp+iPLM4yYNZdH7w0LxyDQKEEdt9dGayULjLuQis0ysoENvdfIRvdOieHPvmAYlvo3NoTI1i7R5d754vOnXeEZSBZsTvheDgoLRWeBa627MrAW25A6CdwDAIgUBiBHXaob7Dee69\\/u8hmnptkY1moUe7nnF2sMV93XY5PWuayFycy59b+lUVhBb7JgHjhlRQHFVV+zz2n2DLQZPJKd3ttBci2zomVHeG+yLD\\/mb8WtNRw6TKOBIFAGQjw8qjZBuuLL\\/rXYE09mB2sONTk\\/vZ\\/FstmzdXrx3fZxcXGV4byV\\/Y0sMPO1o9rroFMtAxrK0BUCY342VcWZ2PpVI0LxyBQLIH1J1qDpFqdsfJFSvjD9\\/1rsGgEs3SzJ1vLxOn114tlM5FkIcYvZX9bwRWIYktSb4Z2gmtRaoeuHJSV0e130DVsQuACt3RqyEiX6SuvKFZnJF7sQQAELIFVxyonkurY+xfT0st4NuTQY6cecyqWzZ5qPEMcl3LseIdeLO9GQjv4EF8GtGOS40cegYPSHE89tT6v2XNQAdK8cAwChRJIn6ZR17ALja5SgVHrPM2xkjFvx4xXNJd7VnwUJxx654vPnntaBxVX4HRLnY9fehEOXUvlyCPql+EHHgAvzQvHIFAogeGLaOcdGqxF+nje5Q8\\/rG1paGfL3eOFimJYvdXW4NCLZd1oaNtuo8tBra4UOVNgo2kq83377mN5RRUgeV0lvRm0f\\/45OPQyyw9pqzwB78S1wyLl6+dpGt0c7cmWmfq\\/997FG6ZwtbVa54EWeueVTU\\/96\\/Ujko0tD19\\/U3w56Hwui4tx++2Ih7cp+pj4vfcOXcMGAiDQJgK\\/ZSrgKqv0r7G62I0oDw0T91jwuenTi2eDqV\\/bVMRzBLu6HWPiHLlU5mQfO60cgffgo7\\/bKN2hE0P6ffkVHHoPih1ZKgOB5MITujZN3Wb8XXQZUtr5NBx+KBsmZ8yt8RaDJEupzrkNDr3zUul8jMmBkYGOOKfe+TSVOcaxq4WVYOElelTmtCNtIFBpAv\\/5T3ptWpSwnxee+OMWEZugRea7wXmKy2LFH3a51xpGdLkXy7uR0IbbCVFEH9L3jYTSP\\/csuSR49Y+0kdNSEXj7rUR3YtyNyM5kxx1JOftzW24571B964LP0WCfHxfScbEbHHqxPIsJLZK5GyDqK3Tk3JfAymEpiL3ecAXIM+PKUcojOAUCIJCfgFsZKXLiSadFyrjffv3r0JPGiP7LqN12fLJG0txt1\\/qtm3kYIZy\\/0DcdQtJB0X92Ussv38\\/6kQVS8\\/LOnJhxJTnrOZwHARDIReD++yMHEnQre4XkpVVzRVHJhz\\/+pL5jXWed9hhymcudKxNeDvL\\/1lvbE28lhdSBRH+xgMuBVORcpVfpypJLkYywCYFffqmvN+PGo\\/wKK+xBoHACs2dHBsuOPnUt0GgvDuS00\\/tTAXkN+NChkjEXg77XXu3hsuYaFK5u1YRpuPSS9sRbeMHqkQB56WDfM5OUTT9\\/1pkm4s8\\/p\\/IZlln9f9PNqGxjAwEQaAuBK67wM6FxK0ScCe8vPL8\\/HcjFl2QbJTJQ089oD5f1NqhvEIteDKYthaqHAn3HjjHRDkkqdHJu5ZXbUw6qivDNNzQva0NUbwYx23ln8KqqbJHuChCYcWaogM5gqRr2ddf1pwIeephvjTvjnTBM3LNRvID32EPLo7ZSgVHuxTOvF+Lbb3sZuB4aqxtaRzZ3X0LUC6G\\/rj35lOeV7M0gPTpwMl3HBgIg0BYCO27vFVAbKmmB3Dq7P7vIttgyzbFK78WgaccnayRgN7FMovIgsqD9\\/Hn9WcFqS+FvINCXX4jKQYZM9t0X8tAY75qreXl9kTJ83HHgpXnhGAQKJbDWuEgBqVWeYrQuvrA\\/FXCppRUXYuP48J4qPjz4p1BRuMAOsIuziPFL289\\/tj\\/lUTzpxkJ88ulQHjI4TmRz8FTIQ5O8\\/oaQ1zC7\\/rmwInZnzQAvzQvHIFAogbGrJRRQnFe0ZwUtNMqKBFbbupAuxJGLtc8oTZlSXx7ocu9s8XnoQS8PmvY36dD79SuQLClccIHnJY5c9lQRvuzy9ulOVppwHgT6hsA6a4cKqA0WKeC77\\/afAqatsha3NGyLox2rrEmBmzSZeKvKhOo1IXnAoQupzuzvkS7kREVXnNSJJ\\/SfftQjP+Ra6O6rmnoh4BoIgEDLBJLfPScd+o8\\/9J\\/Buvtuev3guwrJeJMzpXO036+N702HWpyFJwJqWdx4sEkCc+ZQ+Q\\/Lgv5\\/Rpu+dmgymaW5\\/YjD6\\/EaMPw5aGmSi4SAQG8R4Jmuohahag2S0RpOTqwPt33d7HgJI27ZOKc+7Ddz2qnt4zJp\\/4RBTMjk2ecoXdg6ReB695WHHtmuek+sjpx9TvvKQqfyWGQ8PD9DQneiChHpz4svovwWyRthgUBAgKcwZQXk1rl27rSsav9t49dSTjVyqOzM7TtUa5SmTWufEd9\\/kjaGHJ+0CClujHLvbHm85FJVFuJKLsmIZYOJfkJ5bLO158U6o8vzoOHXWeEz+AcCIFAYgUjhXBdz2PoYPap9jquw5LchoJVofm7dMnZsojXj7fmbb2ofl0039QZRHLneP\\/pY++JuA8rKB3nBzPryuPZayEMLef316\\/P6\\/jvw0rxwDAIFE\\/A1aP3+nJwIj4AvOLoKBDfKVWQ8F+9QuVXWznEFa66RFq8\\/d8XlMIidLELT3WdWnn+gI7ZyN2sWXcMmBHjmPOYlLXTeS2NB7sS+igT+PwAAAP\\/\\/IMI+FwAAQABJREFU7Z2Fu13FFfZDkODFQ1vcKW0huLsGghQCFE9xC1A8uLu7Q4DgDsGKFafFC5RAv+\\/\\/+OCe9a131qw9s\\/fZ596b5Mo597z3ec7dNrZ\\/e2be8Rk1in9tS+Crr0VGjWoUvzlG94TzOeaw+39YE8cu\\/JsjMcn54HyeuQeXyYorlL9J1f+LLxpc\\/7vwa\\/f6yscf38v3mONXufkWfo8coKWP+vQzR8hrctM8JwESGDAC775bzaxM0F1ENt4UCbO7\\/pqZlDOnwS7kbLxp\\/k3wPeI3UfHAd5n6EAVkKGPkscfG7xH5e2HX08idt\\/N75N+jysc54ThmDFnlrHhOAgNK4IXny2KFRGelaLs\\/ftfuS4B33xUz8FCbKPMAnz33HNxCzqEHl\\/0fFYXEM8b7KegDmgb6cuyoIyvfI8YL\\/x733Nl9aaR3Zs15irMauzRZ9c6OT0lgNgg8eH\\/vmdUBB3VfAjz9tCqT1GqB2seZZwwuk9ZNvBaOG24Y3ALFbESnEWn18COUd6lQleIDhOreewY3PnQS1K+\\/bC3maGlacw2y6qTvybB2GAEThywRljKuhpxwQvclwN0n4J09E+8ptViM0r71++4Br8H7O\\/dckXKzZVlALryg+77J4NHu2+XDDsvSR6idZ99D08v99w9ufOg7hO1j4p13YtoJnMAlY6X3NtuMcbd9vhZDMuIIXHB+NQGWMy+Iy4h76T5eaI0wELDMwZsM0R3xThh30Icjs\\/H42mvqv4mJfI9YDX42PKDVmSJwYKULBN\\/BC1w4Pvhw96WRVgCfe7Y+3Xj6mbAbWbVix\\/skMNsETp5cLx6eAK+5tvsS4Jh5emEyevB5PBIEonXGuMceqPXwb6gIHHxAig+jVcCrtc6HH+b38G9x772JlechOHph9KBDBj\\/9eFh4JIGuI3BIpfaRJ0Kc33svhKXL\\/kK3Q95UmM4XWnDwM6R33rLR7OlbRP9juNZbf\\/DD0GVfvNfX3W\\/\\/KFKV7ij\\/PtMe4\\/dwgFdr65K3XoCPC7mzmnwSWTkrHklgwAnsvntNTTDLuJ55trsS4GuvxcxbMyPPhPLj2usMfgHn5xkxDPgO2bfwcCy6aHd9kwGP9DPp4E47Zd+jJl48+SS\\/hyM9++yyoHuc9eNFF5KVs+KRBAacwBZbxMwqz6iyRVXefqu7EuDNNzuPVCv3zAjHffcbGh6jQ9N+LFTUiPqARwQ62JLAqqtanMD4ibz2GeKFfpsbbhiaONEygG304OijPP3UF4i5CE8bfSwGZeQR+NOfNAFmAp6LF86\\/\\/LK7MqsTT0wZUinzjoyGapDgbxaxcORhKM5VRKZN667vMpwpb5nfZ4W7mrRy\\/nn8Fv599pmY0g\\/yj1AIiqtPorXp0UfJylnxSAIDTmC5ZSsJMAz6yUvXA+5lWzu4846RR22tuCEPTR2aDMkW4NApc9n3yBf8Of3vQxOOtv5YQxS41VarSSNZ\\/LiLC8sUX2K7bXtvcn\\/1VcbbAhZPSGCgCfxmYU1gNbUOL10PtH\\/t7t5KK5Uz76LFImbgH308NBnSRhvWhMNFRI+2elm70xwZ4dt2u+q3KA9SfPmloYkTnUBznXFVVqlygMLpJ0OUfjqBFcNIAoNAIG9OTKOr5xj1a6wdDoKXbezk3HnftTYZFoKO5sPQdDg0gb\\/ssnLGWNTUo6jvGha\\/GZqwdLsvu4Tlj1NrCb5F3loynYJeRJEVlvcaepavFOmoR37+mYWfAhZPSGCgCRRCERJdOREusEB3Jb4ff9D3VcHMM+tC0PX+UI4uf\\/89yxjL3ycWMDQsK6+Ic\\/4NBYHxu6SCXfgelRat6dO7K530xnzBMK0z8WqepdGbbT4jARKYZQJffGECVohWUZJGguyR+bpM0F960QbxtOqC2GTjoc649TvEGnnxjeK1jYKf5U9PizNBYOed8d0zkaqcv\\/wqnvEvEKjGV2XlhdLRc5ITYwkJDBqBp5+sZFJa87DEZzX1BeYbagEbtFftl8NhydWaDMkz84MPGloeSyxREZJK2L79hhlkvz7sbBraHn3oFfb5anGvvz608WI2X2eQrVfylKzwM1+X5SeDDJrOk0CZwMvaVOjNy16KdvHCcamx3ZVRHXN0EtA6HhdfNLQ8bCOL2GoQMkYUtPSHgpdeP\\/X00IanHHu652rrrVO8yNOHn78TNiTpHh6t3jSMYG8q+LjAa4sfBb0VOt4ngdkn8OxzvWdUtujM7PvTKS5su43yyPpHbRBcypAef3xoBfSIw+P3aZFJ2sC5TqHbueH0gpULuB3TeJP33x\\/aeNGuJJ95KsZXLWx6RSEx65GFFmaLUrt+O4ZrBBB48KGUKSHhVWul3bYX+nK\\/1wypSTwTo88\\/H9qM+6qr0IKSZh6kzNEKGQcfOrThGQFRfpZeYaMNvVBXf+RULMP64guIjym9hPiapSfuhT5L0Y+WSKB\\/BG651aeYeEZVnppzzDG43z1\\/XqAJtYssI0LGZLtsDS2LkEFmLQYhg8ym1W28EQV9KL7IuHXB2dNIOnp8+fe\\/+R3wHe57MBZAY5eQ83F2tsnNUHwx+kECXUjgiiuqgq6ZVSFkv8iZp3ePoH\\/1tUTRrmTYkcfYYRhP8P1\\/8+\\/zSyEqllH2yOJhedgujLhD\\/MprrVUv6C5U\\/\\/mWgo5Pct11qJ1rpaCm8IN8ZfIJ3ZOfDHEUpXckMGrUeWEN6iRgScw1YWoCvOiC7kmAz4Qds\\/Deef9faj7ccsvhYTHnnCbqXttxMTcxQfj4N9gESku\\/hgJeihf4Dv\\/F+gX8G3XWOangUxV1XF9w4fCkIX4aEugKAiefkhIgMiYXDa95hGlcXUFi1KjqymzOIHBRNoeHAWpDD2ORRbICl4Yj1IB0pbIQPi18TJvGTHKwv8oyy5XTSR437HywQ9AZ7h9\\/fD0nF\\/dbbsJz\\/pEACQwKgWOOzRJgTc3jttu7JwEedpi+a7W\\/OgioCepVVw5Pbdg3aXER8UIXMkn8Tju1e77RoCSCfji65JJZOiniRF5L74cjXWDkgAO1NSnbWS2Ps4irDzzAuNoF0YCvOFwEJk3KMqog6OXa4D33d08C3HSTjEXMtF08kTHZFL+h\\/1L5Ji0Ij9d2PLO0ufNDH65u8jFsYNQUJyjo1TgwYbeUhvK043H1hefZmlRlxmsSGDACB\\/w1JsAaMUci7Ka9i7EqWzkTyjJsrbl\\/95\\/hKdxcemk1XOVC1157DU+4BiwSdoBDc8+VCRWEPU8v4bwDXmIIglg\\/Xz\\/F13ffpaAPwWegF91KYKedUkblpeh07JEnw0Cx7qBTrfkaBxN1E\\/rh4fCPt+wblQsbnkn2iA3YGp6wdY+vzrv5OJcOWuweDr2\\/qc0GyArCsVXD85QvvyKr3gnyKQnMBoFVV9UE5rUNHLM5zhh8ddP13ZEAP\\/0U74nMupwZuYhiS8jZwDzbVj0cnjHmxznDN5ttL+hArwRMyMNaBCG9pHiy0MLDGzd6DfYQP1x2mWprEjglVkMcHHpHAt1FYLllLQGidlpXQz33gu7IrB59RN\\/TCzaVWgXEc\\/vtkaEP3195UFaeQZrQfPLJ8IZv+MgMlc\\/KV+OHFazK\\/JdYlOz9K1jhxuJkUyE0pC83ySMJkMCAE0BzbTXh5cJ+x23dIejnh\\/n45Yw61YJ75IQThpfDDtvCf8socax+szu7aDbCgCeCPhy0VeCSSI2eoxxPFlpoeONGH8Ef0sceL22ke5mTPRvS4NAzEuguAjvuWBaKXDRw\\/tzz3ZFZ7be\\/Zti91NBvuAEZ+vD9nXZqOXOsfqcw5W74gjeifX4WO9oV0xnxHcrfYv75uyON9Osj95KGuNNavwjSEAnMOoHd96gTdM2wYgY2XFO1Zv2NZs3mOuMqHCoZ0\\/TpwyvotstbqiXmgo4WFW56MWvfvT+2XnuzEjcqLSRLLUVBTxwRR8sFHo+rtp5CMskzEiCBASawRxT0vJk9JEAVNDSRPdMlNfQx8zRn2p4R4fjTT8OfaTd9Iw2Xh5HNmQOcMDLnsMd3Ggxn3R35t+AGOQbLlr9NcdLjph9XXQ3P+EcCJDBoBFzQPdHh6P1gOO+GGvqMGc1iHhjEWvroNhlFbjXBmGFmLQj+vaY+PPyFjkGLqMPo8FPZHt8hnWTscb0P1wEIX+df\\/6qkowonawUbxg9Jr0lgpBPYc89yidrEITaZaYLsBkF\\/eGolI6rUfOdtkz7Sv\\/zFw5m2uA0CE8O74foU9MFIrw88WN+E7OwPOpA1T3DHojHFsq8xTnphE6w235ycBiN+0k0SKAi4SKSEZ03taFLEvVdeHvkicWsYyV8u2CADciaYW1sAG8aTC8MUwqq4pOsFFmiPcA4jokHx+rZbmuOGizmOx4b9EAbF645ydPpLGv8qtfKc087jGT876oMysJ1HwLY7TKIQ+gpH6b7bYVDcL2LN0Z33XjMT4jPPQEaDTNs4uJD78SDdcGJm3Bsss2\\/9I04xjJmmh88zzXbpGhis9x8ud6+51uNHJuyZcJ329\\/aIH8PFx\\/194okaTiFdGbeJe5OTs+KRBAaNwALzW4KzgT7WnDt61K8yvktK1NVuBwhkLpZ33Qk+7fGXrynuQh7CGzPOl15kpjnQX+rSi3sXqnOnkDmYP\\/hglVOqKCCOHnwoOQ103KR7JNBE4PXXRRZbLNU+5lAx3yosZNJkdETe+MOa1YwoY6HdDu++2z4Z0RZbtA4rMk1rlh+Rn2nYXmpKEOwUJ\\/KCFM4vuaR94sewQVKPW3VdOa9jjyKn4fw+9LvLCDz1dEPuvEPkg4+6K+HNM3dFJLPmVMuM2iciXHNdFBYNI1oR8pYEhNXGRLRPeEdCSE49pRw\\/qsyvvaa70kurb3rtdeBQrpW7mONoHFvZ5n0SIAESmE0CP\\/+cZ9bNmdGCC7ZXZv2m9qMjc6yKSsg4ddzDKqu3V3hn8\\/O0hfXjj8\\/jiLHP+d9yK5njQ1lLRbklI+d07rnk1BYRmoEggZFKYPr0PLOOgh7mnVvGNG7ddsyEmkXFM05bIGekfq3hea8jQ1NxLlSp4IfuqXvubsc4MvSsTLATm7x2jnN2TQz9N6GPJNBVBK4P28PmmbXXfi1jOuCv7ZdZ2\\/S0KOqaUVYzzq76gEPwsoeFwVyRM7o6RpdFywaDDUFA2tyL00+ri4vp3tVXtV9aanOkDB4JkMDMEDi6WvtC\\/3lcxx6j\\/ttxkNkaTYP4ygvNfPElM86ZiQN9mT0wFOrKIp4XoqaFhYn6cmXkPz\\/xRMQ7LxAnIXdWN93EeDnyYwHfkASGkcAWW1smZJmOCmOpxtsjT0xrv0xo3LqeWZZFxpvd\\/\\/nP9gvzMH7i2fZ64r55HImCFQclIt7Y\\/OvZ9qbjHTj68DKn6gC5O9k10fHfmC9AAm1NwHaAMoGEILooek2jHWu7K64QM060JtTUiLg3+sBGub\\/s40LlBSg\\/Wrx5Ctur8m\\/U4UHQy2xyUb\\/vPnJiNCEBEhhUAl7bTUevpVtf6aB6PkuOL\\/N7zRhjt4C1LMQCCVoXVOQvOI8Z5yyBbWFpvXGRrxb46gpQj3BTnEDukIOMT4qTZXHn5kEtIhhvkwAJzD6Bjz7WGnmpiT2JOmoWVhOefX8G2oU\\/rpELSznTRGZ6y614D\\/4NFIHll6sKVeonRovOxRfhOf\\/2D2MN8jRUPp\\/Wht1X\\/GokQAIjhMADoQmwnOmE2kWs\\/e60U3tm1BN2ywWmWdAff7w9w92p0WY57+Lwwl\\/s6vCa6GWXkTe+7b7aNZF3WTkfPz75JDl1ahpguEmg7QmccToymDhCvKYJ+6ST27Ome+jBCHdzQcRbGx54gBnnQEa+jddTnhURz\\/uGOSjOaO9VbO\\/bHDcRXznWYCBjJd0iARIoEdi1VNMtZ0Koadx9d3sK+nHHRYHx6XVxXrTtlIcmdwp66UPP5sUee4BnOX64oCOePPsceQPxeuPAwadQNrcccazBbEZEWicBEmhNYKWVajJqr4npsV2nf511Zk24VXBCc6eKfDvOnW\\/9Fdr\\/Sb2gJ4F\\/7nkKOr7icsvWxEukp5imLr6QnNo\\/tjOEJNCxBNLgpuYaWHvWzoH6urAJRhIUzzD9OD60PHTsR2m7gPcu6D2soccvtsLymaCriKf+dKutX8pd6doubjNAJDAiCPzrX5r5xDXbve85F\\/WlxrZvbcLm85qgI9Oshr+dw96Jkad3QW9Q0ONH3XADF\\/Tm5nakrSeexH3+kQAJkMAAE3goLNeZ1XLRR5oNjNtu2\\/YVdAzC8v7yVAhJmejoORsyfmeR9TWD3XQTkYN1fvDJk+13ykl2POlkkb\\/9TWSrLRuy0YYiu+iIfizdCXNuBsdTTmoUdifr9WR9vtsEkY3U7U02LrvtftQdYRd+7rar2lX\\/Nt9U5FBdIx0DE6ecJaGb4KorRW69WeT++00kP\\/ygPb4BBb1\\/ic+27q2kqWzsAcca9I8jTZEACcwkgdNP89pEfQZ00gntISatXysPd3XJWn8GkY9Cj8JKKLAk4W8uDOiz0Gqhx5ZmtZsiy6RDM3\\/sI03uuf\\/Vo\\/v9SxxkFq9DP2vVrIUXfs07r8g+E4fve1DQW8fC\\/AkEPTWzV79njzz5DFY25B8JkAAJDDABq4F7puNC40LWkHvuHD4B6c+rLvKbmgJJjbBCEFtnsv7+LY417vUt2i3cygsBTefOP9mtC7P10faHzsCa2X13DVcvLFjzNN57710TJ7NvzWlrAxsv6RoJkEAkMN98WeaTNbUHwdLM+8OP2lvQjz02C3+RaWbCWLxTdq8wVyNQhXkT1aqgoonfauYt3Mvdrjt3QezNHzdTZ1\\/vwf8pZw\\/9dylq6DF8zsaPz3CUe0hV1orSulDGhWWY\\/ZIACQw4gZ9\\/djGsipNdW0Y94N4OqIOff4Z38PBbk3tv\\/epesw7vFprVU8Zbal4PgpvcdXvpGJ+VxNfNZ25WRTkT8up+4qNGeRN8jf2SPw3ZcvNhEPTdPb6k8LmYg8uzLwx9mAY0Mg2QY\\/vu18wpxZuGcAXDAQJNZ0iABBKBfJR4keFkwoE+22S6fc8wuKwIPwQUopm9hz1LAhya39VcIfwQ9mg+1L6zczOrU4\\/UfHgWj3OMiju8wb9YoHAzvR0RluCO+uHHcE9r\\/iGc7ne4\\/qXoJghuuhl1Y4ut8T5D+zehIujVAgmb3O177H9AuWCXF3rwjR99DHGGfyRAAiQwgAQuv6yc8QRByQRq+WU6Q9CBZOFqX3pJ1POaL965\\/AvCWtTyYTY+D7VpvQ5uxYJC4GMiHgoE+qxkPzfby7mJuds198wdnMNPn78cvxHcKvxuyFVXDf23WXedWOjIwpHC1CPTHhv6MA1gchgwpzCbInEpfzfcf3gqOQ0YbDpEAiRgBA7UjAe1LKtBROHIMusjjuisjAebyMw9T8xMY00XwljUxPXdIJr44V7pPmq\\/UUTdjJvzI8yDlV9D+EcHXibA4XnmR+5O9RwZe6jlB9GP4h2Xrs3FwL8N7JudhqwTlhYd+lhcuwJaDBfCdhFXQAsf5ZBDchFvTlf3P9RZ6WroYxp9JAESmGkCa\\/8p1kQ9U4YIxpogBOTF5zp3es1rr4k8\\/IjI2Tp4bL\\/9bZ74pZeK3HBDQ38i119vR5xfqbXdww4RmbivzT+\\/4SaYa\\/7Bzo032v3r9YgpfxN1GtnBB\\/cIVv8K7up9POvr53YPOagnbDt6tYbh8sttHvqZZ4gcf7yFefx4CQK+1NgeWWUVETyb6Q89QBawfWq1+TgvfHC3NQN9xN9iodLTVTgmYb\\/33uH7hgMUFegMCZBAuxEItVmvyZYyH9QwkAHxjwQSgQ3XrxOqWBvVeMTd1ozV0Ucn8c4LPH5++x0U9BSreEYCJDDbBL75qiZzzvppF16Ymc5sQx5hDvi0Na+lezeAC9XzzzHO4JMfd1xqcg8DB0PLF1q7TOi5C+AISxh8HRIYbgLYwtEzZs+QUwbdI5ttxsx5uL9Ru\\/nvgu7xxWcG+PWzFPTwyU46OQk62FTTGbpm2u3bMjwkQAIdTKDV1qOeOR9zDDIl\\/pFAIhBWisu7ZrIWHcQbCrqxwrr8no7qjhizkajyjARIgARmk8Buu2a1iEo\\/OmoUt9\\/KTGc2EY8463vtXu4bTi06FpeeeZ7jLvDRzz63LOhVTpdcQk4jLnHwhUhgOAmstFIm6HmtK6ye1iPvvktBH87v045+7667y9XVOP0e+9Dtq9n0vRbpS9PauUHw2\\/ELM0wkQAIdSWC0Cne15uArrNn87I58LQZ6EAnsuUcm6HGgV94\\/\\/MyzEDH+Xanb3+ZcvMDjx+GcesivQwIkMMIIzPhRM+ZK\\/2c+wGmxxTp3\\/vkI+1Rt9TrbbANBz5rdEYeyeMQ+dPtcN4dBb61r6CeeCI78IwESIIEBIuBrkXutwWrrllkPx8YfA\\/RadGYQCay6clZD926aTNBv0gV5BtH7jnH6jrtQ0EGhuF7UjzqSnDrmYzKgJNAJBNZYsyZzjhnQFVczw+mEbzjUYVx2mfo44103F5zPeINv8lBY2hWFY2\\/NwP4ASdxtrfeh\\/nr0jwRIYMQSwKC3MWMqGbTWtsaty0x5xH702Xyx1VYrx5einzjW0m+7nXEHiG2\\/cxNwL+zkgj5xb3KazahI6yRAAlUC\\/\\/5CBIuFLP3b4V8nvBo2XrcfgR13zAQ9iLhv7IMmZs5D9y\\/2yssZp1gzLwo\\/er39DhR0Z8UjCZAACZDAMBDYc88kVBCoau3zmecpVPgsb7+TOKWauTe\\/N2SF5clpGKIvvSQBEiABEnACe+yR9QvroK+81gnheo7T1gKq55\\/LOGV9514AWoj7JHiU4pEESIAESGA4COyxe3l+tQuU10KfYw09fJZ33q7W0K12Dl4oBM0\\/P2vowxF\\/6ScJkAAJkEAksPc+aaS2i3h+tL5j4jICrVktuCAFnbGEBEiABEhgGAlMmZJqnl7bdEFHzXPGDIgY\\/4xAa0GfZ24KOmMJCZAACZDAMBOw5mJtOs76hjHCffwuFKn800C08zEGBa9iwZncNM9JgARIgARIYIgJvP66yGKLW03dBWvrrSnm1c+w5JKRUSz4BFZxvr61alRt8JoESIAESIAEhoHAU0\\/rFrt3inzwAcW8Dn91ER7vmsAR4v7lN+RWx433SIAESIAESKCtCGy2qTa5j05zz3NBx\\/kbb1DQ2+qDMTAkQAIkQAIkUEdg77C8q9XGq2KO66nTKOh13HiPBEiABEiABNqKwHHHQbBbjHTXvvQbrqWgt9UHY2BIgARIgARIoI7ARRfmgh6b3osR7g057QwKeh033iMBEiABEiCBtiJwzz0u6CrmNcvk7jeRgt5WH4yBIQESIAESIIE6Aq+GQW\\/lJvdiLro2xW+8EQW9jhvvkQAJkAAJkEBbEfjvDyrYPu\\/cj1mf+tilKeht9cEYGBIgARIgARJoRSCvkVcHyNmiPK1s8j4JkAAJkAAJkEDbEFhyLGrh2uweB8NVBf7771hLb5uPxYDMHIH\\/\\/U\\/ksENFNtpQZNNNRA4+uEcmTxY56WSRyfobP6EhG64vstlmZu6sM0UuOF\\/ksstErrtO5I7bRB54QOSJJ3sEuzq9\\/XZDPv1M5L9MFDP3IWiaBEhgSAhspvlcfc3c+taffoaCPiQfgp4MLAGI8eg5dZGFuHKSNTf9UkR2u44DSFCarZZo0Qelv9G6ZKKVct0uRpBmJWB1f775RMZqyXjFVXpk7XUasvVWPTJhN5GtthJZb5wet9aCxCkNuVXD9PBUkedfFHn3XV2K8XORn35kAhvYL0\\/XSKB7CRz6t2ZBTwL\\/i5x7LvOb7o0dHfrm33yrkXbOGLFrBoeUxDwbNDJqVLZsYo298FzvV5uxrIkrFg7UDXPf54H6\\/eoRzzP\\/NBxzaZgXWaQhyy4n8sc\\/imyysciOO4j85S8ih2pLwwknNOTss0Uuv1zklhut9eCppxvy2msN+ehDka++FkGrRId+NgabBEhgNglcdVXM9zxfG51f98if\\/sT8YTYR0\\/pQEzj+eK9VQ0Rz0fTz6rFObGvuhVq82o1i31wwaHa3Vvw9sdUdawsSHhZ3X6+DuRQWe088T2ZQQFhoYZHfLyOy+hoi665nrQa77Sqy734ihx+uXQ8niUyZ8qtccWVDbr4ldTFMny7yz3+KfPGFyI9sRRjqKEz\\/SGCWCNx9Vy7gnm+kI\\/KDWXKYlkhguAjsEvZJtkjcLLq930\\/NUzERQDhjc3zTs0w8m581r6kcwlLrVhTh2mf1\\/s8xSrsJtEBQV2Bo9c51Yez7XioguFnsu7zYYiLLLSuyxprWrbD55tqasKPInns25MADtLAwSQQFq9NPEznv\\/EZoVbj2egndDvfdJ\\/LoIyLoz8PYhLf+IfL++yKffqoFiC91jMIPbGkYrrRDfzubALryQr6gXYWeXsN1rDzMqYX8zn5Dhr7rCJypIpJH5uI8E0yIXln4knCV70dhr6tN417mZuk8mFc3vcYdCgbmlotxEa5WbrfJ\\/VRocEbxmL97i7A6Sz\\/inTEuoeW7O68W7sHe3HNJGLew8G9EFl9cZOnfWivEiiuKrLqqyJraGoGmxXV0\\/MJ66zdC1wUKHFvpmIZttxPZQbsxdtpJBC0Vu+\\/ekL32sm6NffcR+au2XKBAcvBBIoccbF0dkyZZa8ZRR4oceZTI0fo75piGYO3sE06wgguOJ56oLR6Ts5+2fqAFZA8dT7GBhmPTTbWwo26eDDPxGY+zzwLfEXwxuBXf7O864PWkkxvhd+opyrvyO\\/Xvugzq30VOO9UKnGecLuK\\/M3V5VAyOxe\\/ss+w3ZYrIOefY77zzbODshReI4IflVi+5ROTSS60r7IorRK7UZu+rrha55lqRa68TuVG7x\\/BDCxjG0dx5hwhq0vfcLXLvvSL33y\\/y4IM2vubRR0Uef1wEW8U+86zIs8+JvPiCyMsvibz6qgj2hkcB+J13rAXtww9FPvmkIf\\/6lxWGv\\/xKxw7FZnZPt370NPe5DuztOlHgC3c2AdQi8+Znj8zNRxcpiHMr8c7M9FYrV\\/ueePxo\\/rkAVgoATaKV+xPDUhumirlgRu+5WQ+HXwd\\/ynZygS0zKZsrP2vFZybvx4JAbRj6UUjoNUwt7Pv38GNvbjSFK3Oz6VnTN2zFosrVrvsTnt7CymfG2zn60dN+uo7fJXzL8rdo\\/qb+3I+wm59n3ziLG7PzLUIYenHL38OP7ldz2LOwtYqbpXxBC9haAEB+Od98PaGLbtFFRJZYQgf66kI0v\\/u9yArLi6y0knbbrWYtchjfg8G\\/G6wXZxBpQXWLLUS23lpku+2twIxW0lBgniChwIyd4LD07P5\\/RYG5EQrMhx0igsLyEYeLoLCcF5TRuocxQygk44dC8G67\\/SobbiCy8aZxxtJMFoq9IH3iyT2yqxayMftp862s9bCz1a4LQj9dS7TzzoNE2CIhNkX2\\/pgzMyFRhURR5350p5JoLOG5H3X2UhN9kbgrCbzshps3NxEmt5fClyVuhKfiXsgU9J65m5kt2Hh4dYQ\\/7Bbv5Pfr7LS+Z5lRL3Y9fAhTUxj8fZP7CHdd2EfP4X74MdkJ7+D+FH5kz3Gv1+fqZsGhYq\\/GPQ+fH\\/OMuHrPn\\/HYN9cqoypLXNs9jwN+1HgUu6ssTqPrKj2Du1W3yn65WT\\/Wh7WVGx6mVs\\/LftW73cpMNX2lNNQ\\/d4owefxukQ585pCHI\\/c3nAf7xqdws8LY7TYd0bqQ+Zvb9+82s++V+1F2Qwcw43vrb4EFtNUjdFd0gTh28iteo01f+++rTXEH9WizWENuul6bv65rhCYw9O+i1HiwNrGi6eyKy\\/So89AxkhzTzI4+xprwJu7dkPG7NGQrLYWuv64262qT7u9\\/1wilWW\\/e8kgTIqBGSIvY1s+NCIpra2puzghgxyKuRrAwzS43k597wsym0Km7wW9PhLh2\\/8Mz2Pef268e6\\/zw8CazKTEkcUd4q+\\/qLOCvv1uRCXhiLYUx+qHv4H64G2V7\\/eAT3Nf3wTEwcVaWcN39ItzKyMNoHMsZfPgukS3eE9ejA1d3z47hXSPvwAPvHq\\/zDAp+2H237\\/75N+Ixxdf+sSg4g3eIQ4kt0hyeJ+bgneJ0+B5qpnwP\\/sKMH5P5EB9ivA5mEI+b7CfzZXfNzcINpPUQXzV80Q0\\/uj2\\/9uOoUb+Y2WjPwlDjX4yzeJ7sRnNgBP8yNyxd9GgeZfHWeXk4imNmJ90zd90ft+vsA8c6e5WwWVpHGKrfzL+f8ioEP4XTv2+ro6fN8NzdxhEMsm+84EK45h8JRAIzZjTkM+3Levst7f96XuRi7VdDf+xELVAcr81G6H89QJuc0NyDJqq1x2lzljZloR8Y\\/cIewTxhIGLjFxKOJgg\\/9+c4Fvc8k1JzIUH5Efdx7u64uezoNdomM4WQwU0XyJh4M\\/tFwo73gv96bu5ZpoVzuOHPzI5mTsFOJePU8Da5GcMf3Mye14XZ\\/TD\\/Mrc8kwv2PTNNwmss9ToWqjz8uF\\/iPDpljFZoiBkNMoeQ4ejz\\/JhlGgibvQO+S3QHZvmbdQaIQ2CpP7DNfxaPEL\\/wi2ZCnIvsVSCLZ+G+fn+Pa1Fw8c1K3z+ay+Oo+5nfw7kXHN2+Hws\\/irgVw4dwevz2eAp38HOz+XM9L8d3fy+z4+FxM+ka6cLEs7gX3jv5b+kguefmyuEr+xPMhHiN90ksy4zNzTxMxkPtIB2AQUw\\/4X74tpaH5Xb8m\\/f3aG5l+UH8PuF9YpixsBgFjQQGnADmlH\\/wgQimjz35pMh99\\/XIDTc0wip2Z57ZI8ceZwO3MKALg7wwZx19WysuJ7Lo4r9qd4NGTE\\/4GnFRss8TlSUg3EfC80Qbz5FJaOJOZiwzKczB3ZAA7L6V7t2N7BjdSfb0WQxTvZ08LOZOy0ylCDPMwZ7ZDQk+hq3wN5q1Z+UE7Wbyd3W3wjFzyzOT6tHcyDOvjIGHM7534Z\\/f5zGLfzXc+sunxDfFIwgovlf4xXP\\/Bq2PyT7MWNxo\\/r7lODMbYS\\/8cL96ccvf0485nyyutnw3t5ebDeJp6aL8TnUc8rDpc7gX3Up2c3s4z69z++X3LXNW3vHd\\/Pu5X4U5fe6VkZbvC7bxBzNeoCrMa9jhnudHB2mFa8AzczpIAgNN4IfvRT7T0a1oPXjpRZFp02yU7fXaBXHJxRjla6O2D9WBKljIZqedesKo4T\\/\\/2VoQ5plHE4Mm\\/JCYQgIuJ1JLZOXE6ommt2dupjaxaQLMnxfnmonkbuI8vy7MISHrs\\/w6nZfDn2c6npE0Jf4iPFW7vfnT4h0Kt\\/g8fZOBYVF880xsCj9yIcM3cIHLvofb9yPs5ueFW5md\\/pppZTePf26mWpj1MPjRzFXiYs37wJzHZY\\/bbrd8HflXGVXes46ZhzkdK+GqulF7neyU3rH0TtaFhufBTOlZ6\\/iT3GvRKhjDg9kNA5330j0S6BgCKCj863ObR45pNZhq88ijNh3nppts+g7GJ0zRKUCYSoTpXocd1ghdDyg47Dpep5Jto6NNdVoZRp2uvbZNO8Oo2mWXEVlqKVs9b\\/75G2EkbpEBFQk5ZQIpM2mdsPtnpuomrqv3qn709bxqntf9+xZ9c0qZdWa2iB\\/ZvVoR6fu5xTn7vkX8K7nV+tvXhq1kt6\\/CQtntevfKZlpxbbI7gIxa+TlY9+1dZvG9K\\/w9jKiwfP0NBb1jxIcBHfkEZswQ+eH7RkiYn2tB4zNdrOajj63AgUU3MIf3jTcb8roWPrCoDeb4ohCCRW7QtfHYY9Z6gTX3pz6k84Pvt3nC997bkLvv1t9dInfdaXOJb78Vc4t75Oab9Rh\\/KMT4z+cfY45zGHx5kM1XvuEG0e4Tm5vs5zwak1nhUAxuzfhef30jdFGhBSr\\/3aDX112n88Ov0d+1DcGgWfyu1rnjmD8e5pBfqUf9YU45llnGZk2YZ4755hdfZANoL4zz0DEvHeujY646BtNi7jrmsuObY5475sGfdPKvYX0CrFWAtQuOOdqmaB15pK1vMGmSrXeAtQ9szE1D9tHBuijwYqGm3SfYFDBMBUP32nbb2hQxFIIxhWvjjbDegq27gPUX\\/rCmyDI63cyFqu4IQcRUtVBzj8LeJPg1wldfoLFCUX\\/s52GxFggV5dkuWERhR8tCK7f6eEeIOdYHGPk5JN+QBEiABEig4wjYqnAuchDOrDVCz1Gg7e9LYY8ILAH93Q9Wi\\/3gI1385indU0ILsJgzjta1lVfWMTwr2gqSY8ZYgSIvAHgXQivht26B1Heeiz\\/Og70Wgp3czGvt+Xn27nHMDcKGcKLg9PWXeM4\\/EiABEiABEmhDAhtvoKJaCKAJehDYWJNFzb5VsD\\/7rCEvPN+Q227XVgdtgcAubljaea21RLBCY1VsZ+caYbJw+YDVqhDjGuHPx85kZrxmXrxrLMTkBZjY2oCaOMYFodXklVdav38rLrxPAiRAAiRAAkNO4LgTouhFYQuiqcLmA+TQ5I7m\\/p20KR\\/LJC85VsRq9aglx9HrUSRTDTiv6Vqt2d1z0S1q0y6i2rxfsp8LbxBquBmn0EG0gz0NQ5g+auHN7afzTNTdfni\\/dB9msYPlfhMb8pJOJR7yj0APSYAESIAESKAvAv\\/7SeRjbfp++QVMa9UBqDoGAP32Bx\\/cE\\/YqWGUVq0m7kDfXok248RzC5+bKRxdHLxx4LRoi7FNh3QxqxrFpHEIdBT0JfBLpdM\\/E3PyMI9Ah6hqeYF9r1OZOxb0g3DHM0fzcOhNn3Loihx1uLQuffkYB7ysO8TkJkAAJkMAAE8DoagzaxADNe+7RQXlXNOT0M20xKgyM23JLHeymzd2\\/RS16Lohg9VcWvOJ5FEQX6dQE78KbuVM0UavwRkH12ndhH+Iffia6dp67YYLv9kM4SjXyzGzxDgh7qqHnAu7+hgJHXPAJi3BhO+g99+wJAxKffEzkP99SvAc4StI5EiABEuhOAphdgXUe3nhDZ0w8oTMhVJQx4h0j0tfT5uxNN7Ed\\/jbSIzY5WWppkTHz1Nc+CzF2wSuEtiqGJoQuevX2aoS+N4FVv5KI57XxzO\\/CvvmfC3CxNG2ooefP3X4KTxBpf8dwTM\\/gJjaHwYqakyb1hBkHzz+HGSwU7u5MYXxrEiABEugnge\\/+YyszYqAUFl267Q7swtUI26hiF7D99hfZeWdbkRHb82LL3vnmM0Eu1UZLAuUi1vqY27VzFzU\\/ZnZbCnsyE2rMWfN5agKHmeRm7m9TQSB7h8JcIeLJL9hrWZjI3KhzH\\/bGaB8+ugUw2A5T+dBlgOmj2AK2n5+NxkiABEiABEYSge+\\/s7UGpr8u8oTWjrHPOOaWY374CZNFDjqwIRN2F9lqKxv8tYJuB7rooiJzzVkWp6rwBHHsQ5iqdvq8rggjBLMQzT78qjPXm6C6eTfj13VhdDPVZ012KuFP5lNhwe9hSthqq4lsv51ukXqEzeGf+jD2cQd3\\/pEACZAACYwoAl9\\/0wh7FnjN+K47bHEXLNSC+c1YbAULq7gYL7dCQxZTMUY\\/qgtHXvNM95rF2kdN5yLl93I3wnMVLhzLQpeJVq2wpX5gs5eZr4h1yd9Q825ttvmdYDb\\/4V1nwn4Rdrdjbtl7N3NLfqVnc81pKzliDwnsJ4ENp\\/bepyGXXi7y6aesYY+oRMqXIQESGNkEZvyoS\\/7+y1bew0CuBx7QFdlu1JXOtGl6ow0bsr7Ogd5pJ9sTIGwctKbI73T1soUWLNdIXVyTcKYBWS5keFb068bBWnjmdgo3smdut3r0TTiK+yqmhTtwM7hh64UHM9nzwk5FnP2+2XWRTO7ac70P4Y4FBbcTruGvDvjCO8INfx+YCef6rAhjnMoV7Af34KaHO\\/lduI+wQsBh1kW\\/xnzuJ6Z5rblmj+ywXUMOOVjHAujgvJtvsebwjz+hWI\\/slM23IwES6DgCGFyE1b5QM374EREsY4ulTbFk6eGHi+yzjzaV6jKjG66v\\/Zyr6yCusT0yZl6rsbro4OhCG8Qnike4V9QCoxjraOsgSn6E2aKWiXO7NmFxYfJjbhb3\\/H46h9vBrgtmEDGf06z2IWIhfH6MA75iOD1s4T2CqLsf7reLZrQP\\/0KYVfxzP8M92MnsQYT9vfUYpnsFgXUzLtjuZ35M5+afue3n4RjeAW5U3imKf\\/he\\/qwIt7vbCN0PH37UkP+rq8F1XERmgEmABEhgJBCAKH\\/4ga1H\\/+CDujb8deg3bgjWDD\\/oQJHxu9roagzi+u1Y29zGhMYFJxeH5pqxm4VQmCi4PYhBFKEoiGa2spMVnoVfFL8gZmo3illwM4hnvnhICkcQaAhQrLWiFuvn8M\\/ETMPk\\/pSEPobV\\/QoCi3vqfwiHv0sy5yKZCgwVMzEswb\\/ol4fR7SQ3UquCsTEBDc+dA9zDOyFsKHBEFvnRC0fhCHv6rjjHgLzllrUxATtqwQtdE5NPxtrzjTDtDau8ffBhQ376yfYiSDX0GA74BW7qtw3uGwkpgu9AAiRAAsNMAGtkY4GQF1\\/WpuuptnnIOefYyN+9J9qgIqzktbzudb\\/AAikjNqHIRKeo9WX3IBZRMHJhabIbzCWxLduJ4ulu6TH0AZf8g1DAfqwV4+gCBfN+HgXMhC+KS+5uMGf3XSTrw4r3cnPN71v45257WCGcfi87BvPBjDe31y+agrCY2Vgbjm74vcAlc9dFM9iD3VBrTu89j44FwI6CKHRho5Vdd7Nm7r+rOKPF5JbbddOgx0Te\\/IfIF1\\/OTg26mZGHycYjDHMioPckQAIk0G4Efp5h85FfeaVHHlJxxq5eWCAEzdh77CFhj\\/k1tD95iSW0uTrU1Ooz2rKIuXDp0YUpiIbfrxG3krnMj1grK7uf7NeJXTDb0r3M7ZLAZmEr\\/MQ9v+\\/H3H7deStzUXgr4WoZ\\/lxkcV6EKfPT7+kRAl24Ff1I1xBzDZeaw+Aw9DljU5K112mErYAxSGzSJB3Ud6Ltsoed9s7TlhMU2DDC+5thWASlrxH97ZaOGB4SIAESGBQCX3zZI6+\\/rtupPqzbbKpAo5\\/5sENsXvK66+ka2Evq6l39FudMQKoi08\\/rUBusmnUxqt4f8OtWApu\\/V3\\/MzI75aBfvXH1viK\\/fC+e5P83naG7GnPI1dJzAJhvqIL4dGrLvfrZCG77zZVpLvu2WhmA73ZdfMkHuxD2z0brTVIhzThpHftBWokFJPHSUBEiABIaCwCefijyrq0\\/dcqsImrhRi8ae02jexipVqH01ZYK9CGRRgwtmclHLz5tFJdVa656le3Xul+8lszMT7pZmswy\\/thBRy6Kvdx24MGKeM5qrV13V9gPHfGdshfm3v4mcfIrtW37T9daHjJH4\\/3hLR+Z\\/LqFfeSjiVzv5sb6ucZ6+c\\/M3QpdPO4WXYSEBEiCBgsBHH4s8\\/rgtMDJ5smX0G26gg8N+l5q6qyJVvm7O9EKGqLW+sogmc7ZDVeo7ThlonYgle2Vz9ffNz\\/pnVfvl8MHvqr3qdV34qvfcThzElYt5qVZsfct5X3ERvlhAAOeFFrJpbKHveCOb4rbPRFuA5LS\\/mxjfqNPgMB0OYvy2ivG\\/\\/62DvFiTLOL4zJz8Qbt57DtgVL592zy+P6+MZ8Y9miUBEiCBASMAwX70UWsSRc0aa2avvLIItoQsRjHHjKsQlEKEVJxqm8hdtOLAp8J8FLdCzJO54HYQtCSAxfQhte8iH5qBvcbrx+A+Mtg0wMoyWbsHYca1C7Q9q\\/idizXCp+Y9w7b3VvNVDn7txxCOqrvpfXJ+GEC1+OIiK61kLRlb6eprWPgFo6wxuh4rgu29tx71m9x5t02L+0BH4n\\/1LQVjwCL\\/LDi07DLg7zMImr\\/1JRfz+8wCVlohARLoLwFsf4h+ayzhOVFrb2uv2yMLLYyMB0KZiRcE0QU6HPMMK52b2KHfFfbzmiTES6dcQQzd3YpQFqKodsMUoiCCai+KcSG2hTjDX\\/\\/B\\/RgOfV6EI76Hv48Jp5lzEU\\/3crdcbOPAsBiWUriQeYcR1WbW3UOBZ6mxtiTnxtpigXW0999X5Kije+SssxphE4w77xB57DGR16bbkqo\\/fAe\\/+dfJBFIfer2oX3opBb2Tvy\\/DTgJtQwD9d8cdp4uYqMCsskoj9IuagEYRQ00yCCWaeyHEJnrlY3bPxb0Q52TfxNNE3cUyFA5coOOxEGi\\/xhFiHK5NSL0AYO5E4Qw15DhKWs9Hz6HhQtiDXStE2LuY+VCQcOFFQUPtuLvhGAsQfg9+YXQ8lj9F3\\/FGOpBr550bcuABNqr6fC38XH+9NVW\\/8LzIe+\\/JsIyqbpvIxYAEAkhb5Xjn8c\\/i3ONPUtAZVUiABGaCwFdfizzyiO1gNUHXfl5uBasRF4II4Q7CWTkGEfUMyJbILNVGo2Amu6l26jVTPAtiiQIBhDP4EwW2KCCYH7l4FjVztw\\/BLoVH7cRwmz0vWETRj\\/ZS2Pw9LDzoS15BNwvBaHkslbr\\/X63p+oLzRW66uRG6FV591dbH\\/j9cyWsmYhuN5gQm7BnjLdJKNf7qNQaH5uZ5TgIkQAIFgVd0zu3ll9u2k2utVd5MIwmfi18SuTyzycU4v9\\/beW6nJMwu2i7mNZlab+7WPUOTduEHauB6PUb7mJfUJu2tt7Z3n3y8DvC6qEduvU0XCNFa0Ftvi3TitKfiw\\/KkIwlg5kbeBVONz49Oo6B35IdloElgIAlgjvYDOhL55MkmYtiWsrbvGDXVQkRjM3RxnQm61yD8WGemuNd7gSBlWkl4XYA9LH6E2WqGh2fos199NZEtt7TBXtgB7KILRe6+y6a8YQ1sLK85kEzpFgkMNIEVdJnYlB6y9BbT0sUXMQ4PNHO6RwJtT+C0U0XG6ZxWrCMdRpQX4tqcSYQMxJujc3PxXm8ZTJ\\/PUNOua\\/7O\\/PHndszEXwsLWN0LLQdYB3vSoSJTzrYdpZ56uiEYQd\\/2H4IBJIGZIJAGxdWnUyygMxPO0SgJkEAnE5hyli204iIJwc3PSwJcCHYU0eK6LjPJhDaIsV4H89X7atfdaVl7NzsL6hada\\/1BF4nRPumjjxLBCN6pU0XeeUdkxn+ZcXVyPGTYZ43AuPUR7+vSn917StdsmDWXaYsESKCjCJyiC30EMY1CagPSILz1A2yqGYdPEbP7Jrre1N2yUIDMxwUc\\/d+ZyI\\/RqVeraTM4BBtN4Ndcrc3fT4t8rquAdRRYBpYEhojA2tqHXk2X+TX70IfoQ9AbEhhOAugjR8IPAqyi2tR8XSr1m9mUUeA6inEU5yYBh5tx2paJPEaHW583mvV30CbxEyc3wnraWE+dI72HMzbQ704lgLSU0mWlpq4Fcy4s06lfluEmgZkgcLY2tZcEVwW4mDLWRw09iHcw44PS9OgFgFg4gFtYjnXTTXSbUBVvNJG\\/8SYyHP6RAAkMFIEVdGpkWdDLhe\\/LLmGaGyjWdIcE2pbAIYcgodvc79QErvcKMY8Zg15Xa98Q70LA9Xzh3\\/TIppuLHHsMdrCyRU\\/a9sUZMBIYQQSwvWtZ0JGu0+\\/+h3DOPxIggRFN4Mor84wgNp9nGUGeKeA8CLjWvnE+7zw98qc\\/iWBzFOwDPaJB8eVIoI0J9NrkrmkVUzHbOPgMGgmQwEARWPg3uahDmFErLzfZBWEvau0m6C72Xksfu3QjbNxx3bUi77\\/PDGSgvg\\/dIYG+CDRPWyvvA3DZZUyPfTHkcxIYEQRefklkzDx9i3qrAXMu6KmZ3gbXzalrkv\\/xjyIHHixy5VW6GchrzFRGRIThS7QdgQ10aWEvYNcdH38CM1b4RwIk0BUE\\/vlPW3M81Mxb1MRLz9DsHpve89p83iRfylhiHzwG4P1mEZGNNxI57DAJu39hr+ZvvqXYd0VE40sOCoF11kmb\\/vjOhPmYl2mPMX0NCng6SgLtTAB96ksuGUv7hWBbM3wa1W596UWGkRcAINyhD77c5JcKAzoSPk5jKwRfa\\/I4h3tjdUT8ZroMK8T+wgtsV7F33hL57w\\/MkNo53jBsw0vAmtyz2SaVVRa59Ovwfh\\/6TgLDSuDee0XWx5aMEOdYu\\/aaeBJsz0BibV0LAGHKmx+DXRVqFXAXfzvW9M+HQoAVFOCGmw9CH3ZQs1H2889vO5ftM1Hk1FNEbrxR5OlndLeyzyj4wxph6PmwEkh96NW0hsJ4Q7j067B+HnpOAu1B4PMvbVOWsK57rEkjgyjmqkOI9X7Rj45FY+Ke5tb87jX2KPoYbJfV6INwh+so8sWzTPSLlgLcg\\/tWmw+FjehfuKf35567R1ZaCZutNOSgA0Uwzx5T6F58QeTf\\/6bot0esYigGmkDYD71IF0nULY005IknGPcHmjndI4GOJvDvz3vk3Cki64yLGQaEthBgE2wTenue17I9Y2k6luzrwB1c5\\/dQYMAvq+XjOhUg4vNgzgsF+T09LwoEVhCYZ56Gib7OmT\\/gryJnnqF7k99kNf1PPmbG19GRtEsDv9seiLdZIdjTTbzH\\/dC7NGLwtUmgvwQefVTkyCNE1lzDMhMTWa8dpMylVKMuCgHpuYt8ao7HM3\\/ux1YiXX3u19Wj29f7mcCb3zCr4c4ywTnnEllG+\\/M32lDkL38ROeEEHamv4wumPizytvbp\\/8hNYPobTWhuCAhgP\\/TagnCM09OmsaA6BJ+BXpDAyCHw4nMNOecc3bJ0R5HFF0cGEkW0EFAXWRfXfh5DIcDM9qvWXxQGKu431fxjeJruw17fYUUBAPupo0Cz7TYNOUSn56GJH7X9p3TkPrZp\\/d\\/\\/mJGOnBjevm+y\\/DIxvdXG5YZwUFz7fjuGjAQ6hgD6ri\\/RvZgn7mvCN7fWfAuhd8FveayKavm6LO7lZ4UflQwut5Nq5BXh9\\/AUBZEWz91czTH3B2MM5p1Xt3zV\\/dnH7ypy+OEi550ncsftv8oLzzfk008p+h0Tods0oCss23u6whbDbRp0BosESKCTCWAKGvr0Lr\\/cpqdtsYVOV1vaMyQXZj3WCqo\\/d5HFtd+rHt1M9RjtFO7j2qfZ6RH3WxQEINRJrKM7NYJeFCgqYQuFiMLfGK442BDuLrFEQ\\/78Z5GdduqRQw+1Gv+NN\\/WEQU1YK+CnH5kxd3LcH6ywb7RhNY77taUJDoobLPJ0lwRIoCWBL78RrbXadLRTTmrI9tuILLqoyJxzqpCpEBaCGEQ3Hxznffe\\/BMEt1741U8tE2qfRlcxEUbUR+74RDexhhS3LFE2k\\/Z5nmHp0uyrs1Tn2Lv7hCLfUbMlfLwxURN7tpYKB+2dhmW8+G82PXez22UvkuONELr64IXffJfLcCw35+CMKf8tINgIfbLutpY9yQTTF22eeRfzhHwmQAAm0EYHvdTDam2+I3HefLTwzaZJuy7p9I\\/RjL7CgjWLHtLkwlz3OXw+ZnAtzfiyJKIQamZ7W0KPoFqKaCzZq6C7C8RhEPLgL+8hEvXDhIhzdVfOj50iZbCHWHiZ3T\\/3ICxEIh00FNPc8XOE+nsUf3MN5mGmAd9Bz3MNa\\/auuKrK5jurfZx+RY46VsFnH7XeKPKN9\\/R+q+P\\/0EwsAbRTNZzooq65s37qIUzEu+fWNN\\/P7zjRUWiABEhh+At98JfLKyyJ33iFhmh1WndtOazCr6uA1LEyTi6qLXhBxCGAQb6vlB1HNxDaJatxuNgqoFQQysS3EPW9BiOdaaCj8jDX\\/UEDIVs8L15kbFo68cOCFAis8mPhn90LBxK\\/N3\\/DOcFN\\/XuAJmX3JH91Bbz4RLFKCec277oYukYacfabIddfZCP83Xhf5QtcmGP6vzBDkBJb9fSrA1X3X83XMRm6e5yRAAiQwYgh8+3UU\\/butpn\\/43xo6Ol\\/7r9dqyCJao0WmWAhvEHkVSAglBLlS+\\/FakB2TkJbvR8EPrQa5OMf7KEwEIdbr4J+bz8LRwl+EpwiTumFrAUR7QcTVLXe7hRt1YS3uBbv174UFh1bW2iFq\\/5jed9xRIuecL3LLrRL6\\/d95R+T77ygmg51wMOCy+F413xg7IA52GOg+CZAACbQtAeHMeKAAACmFSURBVMw1x5zzh6faJjKYi77XXg3ZQOem\\/05rRDM3Yh+iiv54E+rimN1zIfZndp2E1EQ7XZs5v86OJQH2+7m\\/uIdBgP7Mj24mv9bzLIwettbHuu4GK3DMpeMgxo61HfjQYrLf\\/iKTTxLBCOw7tWCFaY9o\\/v8fm\\/9nOk0cfJALun+7eIzf7robKOgzDZUWSIAEuo8AlpTF9LzQxH+uNlMfrrvJbSqy8ELavJ\\/VtluLoAtpOhatA7EAUL0uuTWbte\\/6gkIKS8mvPDxNQh8X56m5X3bDRad3PzDVD83\\/2Bp0\\/HiRSZNsVT80\\/6OQheb\\/L7+CG\\/y76EIX9Hqme+xBQWcsIQESIIEBI4Da51NP28IzZ2m\\/NGpVO+xgNdbSQjzVWnx23UrYiyZ3NVut6ZfFtD7DR429ldv19iHK+uujMDFzbnrY+if4RQuDhgH+gCEW+dl6a1v34PjjsQZCj9x9dyPM9\\/\\/4k5G70M+dt8fBkF7gKuKMsVz6txT0AUvIdIgESIAE+ksAK8xhnv5tmklfoP3RR2q\\/9G4TRNZbX2Q5NPXPUxkAhcw7tAS4ENY3e0OYbWCfm3MBNUH0mroXCJrFOA0GzEU+L0wUIlsISvLDZhtY83tL+1q7d\\/eS\\/7Hmn7tZagWoed\\/seXLH378hC+jgvxVX0JaUjWx537XXxmp\\/2v9\\/tq7p\\/2RD3n23s7bsfSzsd26sA7\\/s\\/cEa+xf0N\\/7RHAmQAAmQwBAT+O4\\/DXlLp\\/BhTf0bdNATNpnB8rM7aa0fAoXFetBvXYhntW+9qF1D4P2HjN+bzjMxdjEtuaHPIRz6K0S4MJfGC\\/gzhCMUFnJ\\/9TwX3BDWYsR\\/ueBRneMPs8lu2WxtwaIicm6\\/cCO8S\\/M7Y+Df75bpkXW16X+XXUQOPUQX\\/NEWluu16R\\/s3\\/qHyNffwN5w\\/zWH3dnbOw53+Og\\/CZAACZDAbBOA4LzxZkMeeaShU9B6BE3+h+pKdBCo9dfVvupldHlarflDnDHFDeIJ8TUBNtEO4h1EOdWIIRRFjd7FPBfaQrxjzdzFvyKu8M+F1Y9B3OFW\\/Pm1HcsCbnbsnotYKJho+PwaZvznYQ5uZYUKN1vYVTvVAo67EXjEMRLmvxZYVPzRvL2OMt1pJx1PoYxR0Lr2GhP\\/f7wpgoLYbH\\/QGgcW1DEbtQUZfBflzZ0Ea6DxFgmQAAmMZALf\\/7ch770n8qT29996m03rO\\/YYkb0nYutckYVUODDYz0WsWDY3E28X\\/ySQVnu060rTfRD3KNBwoxB7X47X7EJ8y+6lQkBZ7GHen2VuFO7GsASxTgWN4K+Le3iXcgGh7Le66++bh79YQrhc4CjCB7PRHmZJ\\/Pb3v8r66\\/XIBus3QqvKtts0wjr\\/GGvxwQciP\\/+MsPbvD10GyZ\\/EzO\\/d\\/1D\\/3eqfjzRFAiRAAiQwoghgIR80Oz+uzc\\/Yae5s7Yc+4giRCbuLYGnaVVaxEf9BWFxUXQxRe6z8UkFBn0Xz5Rp1as7P7UJwQ+05uucCXHav6p8Kr4cJ9vOwxNq3+1G44+ZxjO8R\\/EUBwe00vR8E3n7mjhc4quHBdXNhYL4xjTDlb8UVe+QPa6Jg1RO6VsDdI9MpJ5mgl1j5+2hY9947mXU7PJIACZAACZDALBP47LOGTNeV\\/B54QOTqq0ROP836\\/nfe2VoAMMcf\\/dYQ0iSwJnKFqGbPCjEN4tUshi7IxdEFGebz82C\\/KrCt3NP7QbTx3H8Ib7WwUbafh78Q7kL8c7PV8\\/zaRf+X0FKCmRL4GDfeaMwCt9j6kIftt2Mp6LMcaWmRBEigfQnMmKF9mT+IfPOtzWX+\\/HMJ25hihPkHH1qT81tv67rx2uf52mu6qtwrIi+9aNOfMAL9madsJbRp0xry8CMiD00Vuf\\/+Rlhj\\/t57JWySgnnpt+uKaTffYjVXZLjov75GB7BddbUtVnPlFbbrHBZXwTazmE984QV61NHtGOF+vv6w1Sr2mZ8yxWq\\/6P\\/GD32zZ5yefhDG004VOfUU+52sR\\/xOOrkRjnZu1xN2s+VdN9IaNKbPYYGX4jdZz+PvJL1\\/4on2w8I6mAqGHzaDOeaYhhx7rB6PFjlaR+IfdaTVzLE97N\\/+ZvPGsewu+uoPOrChP5EDD7AFZbCd7j7ahI9a4157iWCeNMI0flcRCPsOO9r0s002NpHHdLSVVtJR\\/suILLWUyCKL6Ej1BUTGjIkD\\/7y2rMdUCKiKc3btIurHWjHPzPfzeVmw3X5VjP1+\\/RE17OROZrcIa3YvFkqwMh8G6BWFhCK80azanW8+Cnr75kgMGQl0AIEZMxry+ZfWH\\/j66zYd6xHNeO6523ZUwxaqECyIE0QEU7QOOKgRMnqsJY7ax5ZbiiBjX2+c7SmOjUZWWF77H8fa3GNsPjL\\/\\/Do1Z+48I6zPLItaWpHhzZw5y2grGeosujW7YRkQ+61EYpjeKQmZfZfSdZ+16Vn5ljNnZ3aZl96nyti\\/RTz2ajbY1WZ7PcLc2uvgPfDX4n2Una1saKb4nwRIoAsJYBU0CPHjj2N97kaoRaIWeOSRVsPaUQUXc3nXWF0F9nc6YGph3ep0rtj0FzLgsvjZ1KPyvVaZUL9qWjEDq8\\/84E\\/0yzPLLMPzzLCV\\/34\\/dzs\\/9+f5MYU5G4yV+el9rrmd\\/Nzcb82nL\\/\\/drf6YC2FtKZJ5GLLzluZbCEn+7r1+K7ef\\/Kq+g7PxY3jXmjhWfPMav51P2UzyM7lp4amGIdnX51UWfl06Vtz2+FgXtvguhZ+Is+HnzfitFv\\/pkbFLWu277+WIuzAT4yuTwEgl8P13PWEA0yMP65SaQ0yM111Ha8Cb2UAb9F+OcUHOM50giNXMKWY4mkklIcv7PWOmWMrIfTCQuVVkXjAT\\/HAh1Ofh2txIGWmrTC36VfQdVu3VXNe6X2Muez8TwToz8V7khPeC2fyHd8g5NQlC5JS\\/a7OZmm9QKxLGOYQjZ+Ji4371m0H2zu4Gjn7u7uFYuVf6xsFc3Ttk7uduVc7Nrdb2nXtgnb93ZORh8WMh7B5mPxb+enyMx4xXaBovzFlNORVYYR7h1CPs+GC5aD5M09PzFI7yeVP4NVy5WX\\/u91ZbzQR91dWiO\\/4efoz+fvU1m91Hat7O9xphBND\\/+\\/iTPWGREfSX7qd9lJurUKPvEetiVzPakClgEY8oQi6glinFDDbPEHCeXxeZmWWwIZOCkIWFQVy4y+4gAwoil2W2IVPSMASxCxmfuqfHaoaJ8JZXRItuZxmjZ3DBbBG+ZM7up\\/D6+5SENtiDGTMXuGQZuZm1qVduD0d\\/tyKMsIP3wjvHH9y0UcgmEM7Kp365ezCX3iWGI3vP9H7pWXFPv1GwW3yvKC5+v3i\\/mPmH64xR+MYuSM7BWXhtMbMbzCf7Kdx+Lw+jvleMHyG8Fbv+Ds1uqH\\/Bni1OE3gj3NG+PzM33V87ltyK3yPYC98nvg\\/OCw72bfJv4G6E76N+2rW+V7Rn\\/pc5BzPRP7cHP2A2fefcX2etZkJYjFtwO7ynF2YR5mQW8enlF+DOqFHomvK4lN5HnwX7\\/0+QR4ywbI+vQwKdSQA7f91zjy1PiQFG2LJyuWVjE3ee4JHhFJmdZU4mIpaw8azIkLQGEZ4h4wl2kDFYRlLKEEIGg2fplzKadA+ZiWVGyR33z\\/30Y8jcIOxFeNVOeI9oN2SWKSywh1HEwX40Z27BvGfC+bvhvl5HIfCw23smYaoKdskc7GfvHNjETNzNhaPf04JI8b5qz7h75pvEPL1Der\\/07vEdwAV8Kv433\\/N3zt81uQvzdXZCwcPDHfwwO27e7fh1ORyRefG9jLWxyNiqu+4Ontl5XljJ7CEMhXspLLm\\/Fudyc+5mulf+XtF9vKf+PCxFOMJ7RzMx3pfNuIg6zyTGRZrK3Sh4RnEPz9yNzJ+m+KthC+9fOQb7kYWew4ylV4sbCOtRRyeRXmONujiT3vvFl5PZzswFGWoS6CACEG2s4Y05pbvqDlOrad900S\\/mmUU4pgzGMrx4XWSInnn4MWYKEAh3BxlEdu2ZXLFDGMx5xgOzqFlUxDGJP9yPGRfshJo27Lv\\/\\/TuWM9OKnRAe3Evi7Zm922t17ffzo2X8zjH61Wt4I0NlkbtTPm8tVgXfwLwses45uVUJV\\/TT3UjmUmZt99Sex4FwjKxw7veDW\\/XuF+4Gs32YcQ4ld+vYlN0pfSu360d3s+WxLg6qn4X95FetsGfuhnCovTw8JqqVb5PZycW04I3n8B9u+bkeLa14eNIRK\\/EVnKPbCAPS3dz6W3RRCXPNMQNhu+16ZPcJutmMzgbAfvM2K6ARzo8\\/RuSH78sCjS6zfOpclcGll+L78I8ESGBACXyhI79PnNwIG26ssJIuvKEjtUMiDxlTnuBxnv1UcCzTqMs4cU\\/NBjf8ubuVahbwJ8\\/EUubiZt2uHyv3exW9itt9mHW\\/68Pj\\/tuxlJnGd0z2PIzVYx4ef1Z218PQ19H8Ujdq3qmacaZw1fhVYz\\/3u1e7Lb9djT9RLHK3\\/dz9KASoFGfMrcKMio2fu307lnnWm6kLV9le2c0689m9mnDCvvP3Y3CzhjNmQsw5uqE\\/E88FFxRZVqfCoVtqdZ0a96c\\/iYzT2RRout5iCxXUbW0aHUR1331E9v+rTsfTaXiYjYHpfKf9XacTnmVTDa+4AtMSdfDoLdaSNlXHqTz5pMjzL+pWr2+IvPc+pkb2CPqxf\\/oR7zTwfysuV\\/5W1W+CKZED7ytdJIEuIvDTTyJTH7S5uxttaHNnUyY2c5lbXvqGG7XNfpUm8zxRlzK8XjJ8D19u1+\\/1fZy5d6p1r0XGXWs2ew+EN9R0dGAfNiZBxj1GM3HUen77u0bYX3ulFUUw9Q1zm\\/\\/4R9vIZJyuvb2Bfhtk5JttJrKVZuZYSnP77WxNbuzHjR3P9thdZM89bVodxigcsD\\/mWNvCKJN0zjXmXx9xuM3Jxvzs43SeNuZvI\\/P3+eAQAcwZx1Q9zCfHymqYY37eOTbvHJku5qPjd\\/FF+ru4IZinftllce76lSJX6u8qXZTlSv1hcRb8rrna1gyHqOB3\\/fX4NcImIn5+ww26kYv+4D\\/Cjznol6vbmCPvP6z2hnMc\\/XfzzTqfXn+Y74zlYPFDSxJ+d91pv7vvsumImId\\/\\/\\/32e+ABnaP\\/YEOmPiSCgZiYK42dwZ54wsQOS5w+94zo9qaY52\\/z\\/V99Vef+v\\/6rvPkPXYHubQk7n73\\/voT+308\\/FcHMiy++EPlWhfH770R+\\/BFLpFKokKViimdzGknpEd+mi7JevioJDAwBZG5oHltyyboEltU4MjHKE2KdkIb+4xbm+7KL53Vu5vbsPCX+Vnbq3Sk3NWMRC7w7aj7j1m6EJUAhjqjpHPDXniB6EDkIGoQLwgTxADdk\\/sjwX37JajbYyvLjj0Sw+AsWgsGiMAPzlegKCYwsAsdpIdLTdF06xWJHI+uN+TYkMEgEsNIW+rBCgmpRw6zWkItEVzQPJkFNZrN7pT5suw9zZjaZ80Td+pibxXlyC+cQZLzLn\\/8sss3W2n+nzY1oZjzzbKslImOYNk1k+nSRDz9qyLffDU4T4iB9KjpLAiOSANaIKPINzYMsf0lpHasRjsgX50uRwEASWGhBTSgqyiEx+dFr003ibrVZF\\/MiAaqQVpvUmwaAQfgL8fdzTbD5PffXj+FZj05d0ybnFW3DDAj0vvtZE\\/KRR0hYvvTjj3tkxv+Y4AcyXtAtEhhKAtdqN0veDZfnLSjcY7vcoQwP\\/SKBjiOw1FgkEq8l+7HcBO01ZSQwS3CpVmwD2dRerH2b0DeP5A5uVAoHcA\\/2sLY1+oORYI840vpe77tPV3l7raH7LzMRd1ykYoBJYBYITJ1qeZHnN3ZMNXTLq2bBYVohgW4ggNGrReLRmnAoEaOpS4W2PNocTdKesGx6V15DD+YhznPAvebCwEIL637J42zqyhmn26Yf01\\/RPuX\\/wE3+kQAJkMCoURhkGAr5MR9JeQ7yH92gZQwL94wnJNCSwJSzIKj5whF6HsTcElBx7jXrcFQ72dHFfNScDVl9dYyi7gkjoB98qKH900yALeHzAQmQQBMBryjkFQ0\\/x8yPJgu8QQIkYAQwvadaCu61PzuK\\/QI66AxrqGNqFLaexPQcMiUBEiCB2SXge8m7iDcfZ9cH2ieBEUrgu\\/9YTbxPES+a2xuywXoiTz1FAR+hUYKvRQLDSmCttZC3xHxJj9YC6N19up2xTv8c1gDScxJoZwJYaKRIQL2NNvdEFpvfl1hC5Pjjba\\/wdn4\\/ho0ESKBzCNjOa1me5PlOPGLhns55G4aUBIaBAJaMhKinaWdxcwYX+HjMp5QE82HwSiPsJX7ccbpC1ptMbMPw+eglCYwYAmEtDM93KmKOPOfyyziQdsR8bL7I4BHYeUcT9aY+9TxRaUIL09OQ4GJNPR\\/EAsFfaGGRvfay9aAHL7R0mQRIYCQSWH45z4e8lu7N7Xbk4jIj8avznQaFwM039sgCC5Q3SLCauwl4Lt5hKVfU0KOw+\\/x0mPGaPM6x5vgJk20p1EEJNB0lARIYMQQ2XL8q6BB2LFplAo9llUfMy\\/JFSGAoCGy5jSUqT0QQdRs456VlS1y4F0Q+NJHZYjLBTrhOCdHu\\/Ro2HNlwA5vW9prOQx+Kd6EfJEACnUNgr93rBD3mN5oPPfMszvlHAiQwUwQefFAEA9+CmAdBTwvOlGrqWgtP1yr4LuZacy8VCGIJ29yzEjfmla6ro+b\\/frJoQqXAz9QHomESGIEE9tgzy3NKeYZVEJ59jvnECPzsfKWhIoCtH\\/\\/yF9vOs1iEJjazp5q7Jbai\\/91FPZvulhcMSvZytzQBY5czDNI7\\/AhOURmqb0x\\/SKBdCEzcuzdBb8grL1PQ2+VbMRwdTuDyy0XW0NXgXLjra+DWLN\\/0LAp3ul9pvm8qjVsz24Lap7+NdgFg3+0XX2Bi7vAoxOCTQK8EpkwpCzpa\\/zzPwPmMGWxy7xUgH5LAzBL44gsV2LNEVl25nPi8OR1HT4ReMy9dowaPJnlNoKlw8Gto3vfmez8WTfgQ\\/Fjz\\/+3vRCbsZnuRv8K++Jn9fDRPAm1NYP75y\\/mK5wXjx+M+\\/0iABAaNwDffilx6qW1rOnp0lhCrze7hGn3sJtxl8dd7+jyIvpsr1dhRm4+\\/YB\\/uWA3eCwpL\\/9Z2a0NNHiNhf\\/yRiX\\/QPjodJoFBJPD6Gz2y+OKafj2Na8F\\/662ZngcROZ0mgXoCjzwscshBImOXjuIeE2UQZD130fZSdxD27H6Y8lbYiaKNZjfU5lGrj0LvR28B8GPu7vzzN2STjXVLVt0z\\/aabRN5+i5lC\\/VfjXRJoPwLYfe3OO7gaZft9GYaoKwl8+7XI9ddb8zgWnDFR9xq617hNtEfNgZHvVlP35viyaFut3Pddt4KAu4XmeDt34cfzQtz1mc+Nx30MvNt2O5ETTxK5+06R996j0HdlBOVLkwAJkAAJzBqBzz4TufxKkV21\\/3uhRVREtYkeoh0WqYkC7AvUWHMbRD\\/V0ksiHe8XffCowYd7ZsfEHIUACL0VBtytvMCQFxAg9FtuKXLM0SK33NSQ116D3\\/wjARIgARIgARLolcBXOrgOTeETJ4osls95r4i4174LQXYxRxN8FPK0Dn2srUPItcDgNfNC4N1u3dGb+v0Yzcw7r02l21un1Jx7rshU7Vb49BPW6nv9uHxIAiRAAiTQvQS++4\\/IyZN7wj7rWDK2772RY5+8Cq8Le1n8vYaOmjZq7v6zWn9eo8\\/Py039btftwA0\\/b8ji2tKw4QYiBx7QkAvOM7H\\/+COKfffGYr45CZAACZBALYEPPmyEfvh99xNZGdPkslp5Lqw4D6IemthNcAuRzwQ42SkLs9235WsLt2rtZQKf1eS9EOB+omUA4wbWWccW5jn9VJG7tL\\/+jddFfvgebvCPBEiABEiABLqcwNv\\/ELnyKpF9tKl+pZXypWdTzbk3UXbRTeKeavr5Pe+fL9\\/LBL0k+HUFBDWbFTDyMCEMCyzYkM02EZk0SeSSi0UensoRvV0etfn6JEACJEACGKl+8y26ZOzhtj783PNATOOvEF4dSa9CagJdJ8C45\\/erx1zIozsVsQ6C7X5ltffmAgHcavVTf9XdMWNEVltNZKedRI7SQXpX6WDCxx5j3z1jOgmQAAmQQBcS+P47W2TmPO3b3mOvhqy0ijXZJzF1AY\\/iHUU4ib6Jro3ERy3epr\\/Zcwhv1nevAu3N7sn9imjDfEshj34VBQ5cx3C5HRQgYhjnG9MIW9PusovI0UeZ4E+b1pCPPmb\\/fRdGdb4yCZAACXQngc91+twDD4icdbpNoVt55bzmrkIahNPmtSdRddHH4jb5s544kt4EHmKeT4UzAddnOuLehB7m4uh8+AOxbvIPbkb\\/\\/HkUdXc7FCoKN5sLA2PG9Miqq4psv4MtrHPJJdakzzn33Rnn+dYkQAIk0FUEPv9SZNo0TE1rhKl0a4\\/Tfm7dHCaINGrOUYCLGnysLWMXOpgp5tBnNevCbBDmSg091vBzMzhP11HUC39irT2EA88y0Q+C79dYpEf9ysMcCiF6f7SZwda1yy3bkC02EznoQFub\\/25dlWv6dBHMNuiqD8+XJQESIAES6B4Cb7yhc+Zv1dXlTrR+bQzGgyhWm9BdkJMoW+3Zm8qLYxDg+CyIPWrrmSBH4bVavZqrFCaC+xUz7ndhp+pH8Mf8rIbb7Kj\\/WeFhkUUaYZT+bhNEJh9vzfpYJ\\/+jDyn43RPz+aYkQAIk0CUEZswQwY5vN93cKMR+Fe2rHzO31exdXF1A\\/Vhe8CYTdhVdKwy4uPt1biY9c\\/f7d4Rge3dBdC8T8OSG1fDTde43zs1\\/FGhWWFZkM63l7\\/9XkTPP0IGJt9k2t9iRr0uiAF+TBEiABEigGwi8pVPs7rlH++vPtJr9b7TWi13pmmrwoTYdhRp941XhDbXrihgHOyqwvZhN\\/sxqIaAq5jN3Pd98us2u9uVvt61OzzvUVtq782407TcEO\\/V1QxzgO5IACZAACYxwAl9on\\/3Tz4hcd53ICSfYAL0\\/rJn67VvXkCui6oLux6KWXzHnBYDSMQp9qKkn0U8FgbIb3sLQ77CV\\/Cq7ZQWRHllwQQkj9nfY3ubkX3C+bppzl\\/Xnf6Ub\\/IzwaMDXIwESIAESGOkEPtEpaI8\\/bovoYGoa5qSvvkZDUOu1Zu8kwM0Cmz\\/DeX6dC6vdh1AnEa8zG++p8BeiXhQCcvOVGQO5oGuBI9m11obiumLO3ieGDYP75mwI9rxHTf9Qremfd45trfnySyLYE2CkxwW+HwmQAAmQwAgmgDXjXfCPU8HfRQUfa+AvEAQ\\/E+3afnJ9XghyZjYX1jh6HzXpIPZqPkyna+Ue7KK7oGXhAX5Wug38Gkd1tyrwdm2zCFKBw8Nb7uufb4ytHLjVViIH\\/LVHTtduDoxtQCvIJ5\\/AX\\/6RAAmQAAmQQAcSwHa1Tz0tcs3VNjp\\/woQeWVfXll90Ua9R69EF1YVcryGcSVhh1n4+LQ\\/P7Lm7E4U6CL2Kby74fg6xjqPyg11ch2l1LvK\\/mJvxvj0zkfcBhKHWXgovwm\\/ibm6msMMvKwDAjBUicD33XCLL\\/l5k0010jf19lMtJOnpf+WC6Iubo\\/+9\\/rO13YFRnkEmABEiguwlgUNp0HaF\\/x+2NMGgPI9U329QEb04VPggoRLAQVxX2vIZugpnEPCy4ozV0E3sT2iCmUXRRMAiiDtHWefGFfbcT7kd7sYARxDwT8RSWWCAoChdwE3Zd5GNhI\\/gdz+PzkhsIR\\/hFu9HMkkuKrL22jWs4Uls\\/LrpQ5D4d3Pjaaw35lvP0uzvh8O1JgARIoBMJ\\/POfIo88LHLZZSLHHa3N+rtgb\\/geWfg33rTuNWEVxNjcXgh1EEcX2nS0mnZZuHHPWwDC82g3PzfB1pq8FzIqZnJ\\/\\/bypcIEwxgJG6VnFrVQwyMOZvauan39+W29\\/221EDj7Ipu3ddJO1imD8Qyd+b4aZBEiABEigSwmgtvrqqzpATaeinXNOjxx6iIT97DEXf955XfRzUSyfu\\/C6cBfXsenf74ej3ws19rzWnRcWyvetuyD3M3+en7sZ3Gt1X81krQXN5tReKNS4Ww2ZU6\\/HLt2QddcTmbC7yLHH6M56l4jcfz9q+8Kpe12abvjaJEACJNCRBD7\\/XOS5FxphgBoWnzlAm\\/Y331wXpVleZJ7KAjwlAW+qNZtQJtFPwun2imfBbi7M+bkWALSW73Zm+VgS9+awuLt1flXvYebCyiuLbLmlyL77iZx2qk5nvBY77PUIWkl+\\/pk1\\/o6M\\/Aw0CZAACXQbgX\\/9S+SZZ3VUujZZn3G6yMT9dcT6Cib4qOW6OPZ+dNH2I0Q2nbuI+rF3t2LhQQsG1a6A3pvqWwt77\\/6lcDaZiwUHhHvRRUX+8IeG7LCDTt\\/T1pBzdPreLbokMdihmZ+D+rot5fB9SYAESKADCfz73yIvPN9QAWvIGWdZv\\/XWW4uE5n3tzzYhrAojrv1e+ZgLs5\\/b0c1FcY597q3cCf72o7ZuBYmK22hJyAQbbsEcwtFnwQPh0l9hDufRHqbw\\/fGPNqjvqCNFLr6wR+691wb1cbGeDoz8DDIJkAAJdBuBL7+xtfXv0hHp553fkMMniey4o87P11rtQgu76EOoK8LaJNpVMY\\/XEMxs+p2LL\\/rOXVhDjR7XarZcyHA\\/\\/YjnNse+bE7vq8hby4C54W4X4fbwqjnfztdnICR\\/k\\/tFOIswNXSMQyMsy4tBfQcd2JApU0Ruvb1HXnxZ5MuvYJd\\/JEACJEACJNDGBH78oSFv\\/kPkgQds9P6xx+qAtd0kDFz77VgV\\/VJtG+Krv5KAoiYc57ZDIGPNONSug2DqaPh434TaRNkHzBXiDDHW2ribcTfdnPsJMxB3r327f4XdImzwxwoLLupmJitA5O+WFUI8DOEdsjDNv6DIGmvaKoVYrfDSS0UefkTk\\/fcQbv6RAAmQAAmQQAcQ+OADEWwXe9P1IqeeYoPVNt9MZPkVy4P5CqFVES8WtFGRzWvYJpgurFHwo\\/gnEdX7qP1DdF14XayDWRQerCAB4XbRdvthPj2EPwpy9bmFQcMYn5v4e5jUbYxVCP4lt90NK2zEdQg0LGgNwLO55xFZUXmglv+3w7Rp\\/yKRqTrNkVvsdkAEZxBJgARIgAQSgc91g52XdHGeO+8QwaYyhx\\/uc\\/VFFlvMBTLVnF18IcxeI3eB9WMw4wJec4S53KwLdVGzL+xkYu1N+14gwBECXpi1woKHKbQCqD+l59Gs++3HspncT5urv9YfbMoeCkW33C7yhk7XSwR5RgIkQAIkQAIdQuDnnxthWdlp0xpy7TUiJ6uwTdzX9pFH7XZereWWRREFgPgLAhxFMhdjfe6152BWn4VrNwP7ud3gXllsCz\\/cr2An87s6zqAwB3fyn9tx9\\/2IMOBZrPHrudf04Tdq99h7YPcJNrMBg\\/be\\/wB2+UcCJEACJEACHUwAA9GmT5cwGh1LzaLPGovRjFsXi9NoP3poEvcmdxfRuqOLbatndfdxLxPiQrxzsyrMfdTaawsJ0S0rcOTuxXOIfiyIwH38llhCZIstjAGmMr7zNmv1HRy1GXQSIAESIIE6Ah9\\/0pBnn9MR6beJnKsj0ydNss1mFl4oin6dGGeCWRLdvEZfZ6+4l8S+XtRd7JO5kj+5qIdzM1dtVchbHQp\\/ijD2hCmKGMxYx4X3SIAESIAESGBEEnj\\/fRvUd\\/31jbDy3H4H6Ep0m9sgtjE6T71OcO1ebCIvxBw1aQhwLtatzitdAZl4h6b3UMPP7eY1dp\\/CZ88LQa\\/xF6vojciPxpciARIgARIggVkh8MUXOqjvRavtn3Um5qOLYD959O3PM08utmgWj8Iemsj9WSbOXpPOnkOUvdZt8\\/djTb5oZk\\/2XcBtpL+7n45wx2cOLKBL5c7K+9IOCZAACZAACXQtgc8+bsjjT4pcc7XICSfYnP0\\/\\/1nijns+0E2FV0Xa5sunfv58EJzX0CHcLsw+0t7EXMXdCwWxVg4R9wJBsIOCQJxeh7UEuvaj8MVJgARIgARIYKAJYOre09qnf911Jvjjx9tiNPOGWnRWww4r7MVmdRVuF2pvyg\\/ijSZ5iDqEG2Ie5uW7qMeugGD3V3nnHQr6QH9LukcCJEACJEACLQm8957IPfeLoEl\\/4kSRdcb1yIK6Al2qjVvt3oW9+X4Ud4h9nE+\\/KOb4848ESIAESIAESKA9CLyrtey777LtYnfdzbaQ9b70YtBerK2HJnuttc85p8ijj1LQ2+MLMhQkQAIkQAIk0AsBzMmfpqJ97rkif9mjIautLrKUrrO\\/\\/XYib79FMe8FHR+RAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQAAmQQGcTuOZqkbPPEnnkYZHOfhOGngRIgARIgAS6kMCDD4rMMzdEvCFz6A\\/H1degqHdhVOArkwAJkAAJdCqBb74VmXsuCUI+xxwq4nP8aqI+R0M22oSi3qnfleEmARIgARLoMgKnngIx\\/1WFXGvmKuajRvVIEPZRv4Sa+tffoMbOPxIgARIgARIggbYmsM++KuiomcfmdjvvCde4N\\/0V1tLb+gMycCRAAiRAAiQAAlOmmJiHGnrsP89r6zNmUNAZU0iABEiABEigIwgssICKdmhu10Fxo2OT+2iR8eMp5h3xARlIEiABEiABEgCB118XWXzxWFOPtfStt6aYM3aQAAmQAAmQQEcSeOYpkdtuF\\/ngA4p5R35ABpoESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESIAESGCEEvj\\/YLGChQqx+ekAAAAASUVORK5CYII=\",\"SignatureId\":\"http:\\/\\/vmfly11\\/Lists\\/SignaturesImagesGallery\\/c73b536e-1c94-44b7-95cb-6fda369d7345\",\"StructureId\":6267,\"Token\":\"glpysz3q57t4w\",\"TransferData\":{\"Priorities\":[],\"Privacies\":[],\"Purposes\":[],\"Recipients\":[],\"Sections\":[]},\"UserGctId\":15382,\"UserId\":3072,\"ValidIdentities\":[{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Sari WeHbE\",\"FullNameAr\":\"Ø³Ø§Ø±ÙŠ ÙˆÙ‡Ø¨Ù‡\",\"GctId\":6264,\"Id\":23,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Senior\",\"PositionAr\":\"Ù…Ø¯Ù‚Ù‘Ù‚ Ø£ÙˆÙ„\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"George IBRAHIM\",\"FullNameAr\":\"Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"GctId\":6268,\"Id\":25,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Senior\",\"PositionAr\":\"Ù…Ø¯Ù‚Ù‘Ù‚ Ø£ÙˆÙ„\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Joelle ABOU-CHAKRA\",\"FullNameAr\":\"Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\",\"GctId\":15381,\"Id\":9080,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Counselor\",\"PositionAr\":\"Ù…Ø³ØªØ´Ø§Ø±\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Antoine EL-MURR\",\"FullNameAr\":\"Ø£Ù†Ø·ÙˆØ§Ù† Ø§Ù„Ù…Ø±\",\"GctId\":15382,\"Id\":9081,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Central Office\",\"PositionAr\":\"Ù…ÙŽØ±Ù’ÙƒÙŽØ²Ù� Ø§Ù„Ø¥Ø¯ÙŽØ§Ø±ÙŽØ©\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null},{\"Code\":null,\"ForGrouping\":null,\"FullName\":\"Jamil KASSIS\",\"FullNameAr\":\"jamil ar kassis ar\",\"GctId\":16386,\"Id\":10082,\"IsContact\":true,\"IsCustomStructure\":null,\"IsDefaultSender\":null,\"IsDesignated\":null,\"ParentId\":null,\"Position\":\"Secretary\",\"PositionAr\":\"Ø³ÙƒØ±ØªÙŠØ±\",\"PrivacyLevel\":null,\"StructureReceiver\":null,\"StructureSender\":null}],\"VisualTrackingURL\":\"http:\\/\\/VMFLY11:8081\\/CTSVT\\/Templates\\/TransferVisualTrackingOrg.aspx\",\"VoiceNoteMaximumDuration\":null,\"showBAM\":true,\"showDelegation\":true,\"showOffline\":true,\"showReports\":true}"
		 * ;
		 */
	}


	
	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/Authenticate")
	public Object Authenticate(@HeaderParam("Authorization") String Authorization,
			LoginReq1 loginReq,@Context HttpServletRequest request,@Context HttpServletResponse response) throws JSONException {
		
		String sUserCode = "";
		String sPassWord = "";
		String tokenId = "";
		Object resultValidation = null;
		LoginVO loginVO = new LoginVO();
		LoginResult login = new LoginResult();
		try {
			String decodedText = Authorization.substring(5);
			byte[] decodedBytes = Base64.getMimeDecoder().decode(decodedText);
			String credentials = new String(decodedBytes);
			int p = credentials.indexOf(":");
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
			if (p > -1) {
				sUserCode = credentials.substring(0, p);
				sPassWord = credentials.substring(p + 1);
				
				Boolean validation = validation(sUserCode, sPassWord, response, request);
				
//				CheckUserConnect.Authenticate(sUserCode, sPassWord);
				
				ESToken token = new ESToken(sUserCode, -1, 300, true, null);
				tokenId = token.toString();
//				CurrentCTSPreferences.process();
				resultValidation = validation
						? login.loginResult(sUserCode, loginReq.getIncludeIcons(), loginReq.getLanguage(), sPassWord, request, response)
						: login.loginFailed();
						loginVO = (LoginVO) resultValidation;
						if (loginVO.getStatus() == 1){
						loginVO.setToken(tokenId);
						}
						else{
							loginVO.setStatus(0);
							loginVO.setErrorMessage("\u062E\u0637\u0623 \u0641\u064A \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644\u060C \u064A\u0631\u062C\u0649 \u0627\u0644\u062A\u0623\u0643\u062F \u0645\u0646 \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644 \u062B\u0645 \u0623\u0639\u062F \u0627\u0644\u0645\u062D\u0627\u0648\u0644\u0629");
						}
			} else {
				loginVO.setStatus(0);
				loginVO.setErrorMessage("\u062E\u0637\u0623 \u0641\u064A \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644\u060C \u064A\u0631\u062C\u0649 \u0627\u0644\u062A\u0623\u0643\u062F \u0645\u0646 \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644 \u062B\u0645 \u0623\u0639\u062F \u0627\u0644\u0645\u062D\u0627\u0648\u0644\u0629");
			}
		} catch (Exception e) {
			e.printStackTrace();
			loginVO.setStatus(0);
			loginVO.setErrorMessage("\u062E\u0637\u0623 \u0641\u064A \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644\u060C \u064A\u0631\u062C\u0649 \u0627\u0644\u062A\u0623\u0643\u062F \u0645\u0646 \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644 \u062B\u0645 \u0623\u0639\u062F \u0627\u0644\u0645\u062D\u0627\u0648\u0644\u0629");
		}
		String str = gson.toJson(loginVO);
		
		return str;
	}
	
	

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetInboxesCount")
	// http://localhost:8008/es/CTSIPADUtilities/action/Login?userCode=cts2user&password=123&includeIcons=true&language=EN
	public Object getInboxesCount(@HeaderParam("Token") String token, @QueryParam("language") String language,
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		LoginResult login = new LoginResult();
		ResultVO res = new ResultVO();
		Object resultValidation = null;
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			Object re = validateTokenEachMethod(token);
			if (re instanceof ResultVO){
				return gson.toJson(re);
			}
			String usercode = (String) re;
			resultValidation = login.getInboxesCount(usercode, language, request);
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		
		return resultValidation;
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetCorrespondences")
	// http://localhost:8008/es/CTSIPADUtilities/action/GetCorrespondences?Token=cts2user&inboxId=1&index=0&pageSize=10&language=EN
	// jhalap:8080/es/CTSMobileService/action/GetCorrespondences?Token=admin&inboxId=1&index=0&pageSize=10&language=EN

	// s.svc/GetCorrespondences?Token=corcqafw133fgc&userId=34&inboxId=1&index=0&pageSize=20&language=ar
	// HTTP/1.1
	public Object getCorrespondences(@HeaderParam("Token") String token,
			@Context HttpServletResponse response, @QueryParam("inboxId") String inboxId,
			@QueryParam("index") String index, @QueryParam("pageSize") String pageSize,
			@QueryParam("language") String language,@QueryParam("additionalFilter") String additionalFilter, @Context HttpServletRequest request) throws Exception 
	{
		String str = null;
		
		try
		{
			Object re = validateTokenEachMethod(token);
			if (re instanceof ResultVO){
				return gson.toJson(re);
			}
			String usercode = (String) re;
			GetCorrespondenceVO   correspondenceVO		= new GetCorrespondenceVO();
			if (!validStringWithDigitData(inboxId) || !validStringWithDigitData(index) || !validStringWithDigitData(pageSize)){
				correspondenceVO.setStatus(0);
				correspondenceVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
				return gson.toJson(correspondenceVO);
			}
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
	 				request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
	 		GetCorrespondence getCorrespondence = new GetCorrespondence();
		    str = getCorrespondence.correspondenceResult(usercode, inboxId, language, request, index, pageSize,additionalFilter);
		}
		finally
		{
			CurrentESSession.dispose();
		}
		
		return str;
		/*
		 * return
		 * "{\"ErrorMessage\":null,\"Status\":1,\"Inbox\":{\"Correspondences\":[{\"CategoryId\":\"7\",\"ClickableLock\":false,\"ControlList\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"MetaData\",\"QuickAction\":false},{\"Children\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"ShowAttachments\",\"QuickAction\":false}]},\"Display\":true,\"Label\":null,\"Name\":\"Attachments\",\"QuickAction\":false}]},\"CorrespondenceId\":\"1032\",\"FromUser\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"GridInfo\":[{\"Label\":\"Sender\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø© Ø§Ù„Ø¬ÙˆØ¯Ø© - Ù…Ø´Ø§Ø±ÙŠØ¹ \"},{\"Label\":\"Subject\",\"Value\":\"internal \"},{\"Label\":\"Ref#\",\"Value\":\"2017-0000039\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\"},{\"Label\":\"Date\",\"Value\":\"11\\/05\\/2017 05:49 PM\"}],\"Instructions\":null,\"IsCC\":false,\"IsDefaultSender\":false,\"IsHighPriority\":false,\"IsLocked\":true,\"IsNew\":false,\"IsSequentialWorkFlow\":false,\"IsTransferredToContact\":false,\"LockedBy\":\"Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"Metadata\":[{\"Label\":\"Ref#\",\"Value\":\"2017\\/0000039\"},{\"Label\":\"Subject\",\"Value\":\"internal \"},{\"Label\":\"Sender\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø© Ø§Ù„Ø¬ÙˆØ¯Ø© - Ù…Ø´Ø§Ø±ÙŠØ¹ \"},{\"Label\":\"Instructions From Sender\",\"Value\":\"hghg\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\"},{\"Label\":\"Date\",\"Value\":\"11\\/5\\/2017\"},{\"Label\":\"Privacy\",\"Value\":\"Ø³Ø±ÙŠ Ø¬Ø¯Ø§\"}],\"NextUser\":null,\"PreviousUser\":null,\"PriorityId\":\"1\",\"PrivacyId\":\"3\",\"PurposeId\":\"25\",\"SequentialWorkFlowUsers\":null,\"ShowLock\":true,\"Status\":1,\"ThumbnailUrl\":null,\"TransferId\":\"1058\",\"Type\":\"1\",\"VoiceNoteBytes\":null,\"isLockedByDelegateUser\":false},{\"CategoryId\":\"7\",\"ClickableLock\":false,\"ControlList\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"MetaData\",\"QuickAction\":false},{\"Children\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"ShowAttachments\",\"QuickAction\":false}]},\"Display\":true,\"Label\":null,\"Name\":\"Attachments\",\"QuickAction\":false}]},\"CorrespondenceId\":\"1035\",\"FromUser\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\",\"GridInfo\":[{\"Label\":\"Sender\",\"Value\":\"Ø£Ù�Ø±-ØºØ§Ù„Ù� \"},{\"Label\":\"Subject\",\"Value\":\"test jac\"},{\"Label\":\"Ref#\",\"Value\":\"2017-0000040\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\"},{\"Label\":\"Date\",\"Value\":\"10\\/05\\/2017 02:13 PM\"}],\"Instructions\":null,\"IsCC\":false,\"IsDefaultSender\":false,\"IsHighPriority\":false,\"IsLocked\":true,\"IsNew\":false,\"IsSequentialWorkFlow\":false,\"IsTransferredToContact\":false,\"LockedBy\":\"Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\",\"Metadata\":[{\"Label\":\"Ref#\",\"Value\":\"2017\\/0000040\"},{\"Label\":\"Subject\",\"Value\":\"test jac\"},{\"Label\":\"Sender\",\"Value\":\"Ø£Ù�Ø±-ØºØ§Ù„Ù� \"},{\"Label\":\"Instructions From Sender\",\"Value\":\"\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\"},{\"Label\":\"Date\",\"Value\":\"10\\/5\\/2017\"},{\"Label\":\"Privacy\",\"Value\":\"Ø¹Ø§Ø¯ÙŠ\"}],\"NextUser\":null,\"PreviousUser\":null,\"PriorityId\":\"1\",\"PrivacyId\":\"1\",\"PurposeId\":\"23\",\"SequentialWorkFlowUsers\":null,\"ShowLock\":true,\"Status\":1,\"ThumbnailUrl\":null,\"TransferId\":\"1045\",\"Type\":\"1\",\"VoiceNoteBytes\":null,\"isLockedByDelegateUser\":false}],\"Id\":\"7\",\"Total\":2},\"InboxItems\":{\"InboxItems\":[{\"CategoryName\":\"Incoming Correspondences\",\"CategoryNameAr\":\"ÙˆØ§Ø±Ø¯\",\"ImageName\":\"Incoming Correspondences.png\",\"InboxId\":1,\"Total\":5},{\"CategoryName\":\"Outgoing Correspondences\",\"CategoryNameAr\":\"ØµØ§Ø¯Ø±\",\"ImageName\":\"Outgoing Correspondences.png\",\"InboxId\":5,\"Total\":0},{\"CategoryName\":\"Internal Correspondences\",\"CategoryNameAr\":\"Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":\"Internal Correspondences.png\",\"InboxId\":7,\"Total\":2},{\"CategoryName\":\"Internal Broadcast\",\"CategoryNameAr\":\"ØªØ¹Ù…ÙŠÙ… Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":\"Internal Broadcast.png\",\"InboxId\":11,\"Total\":0},{\"CategoryName\":\"Meeting Agenda\",\"CategoryNameAr\":\"Ø£Ø¬Ù†Ø¯Ø© Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":\"\",\"InboxId\":20,\"Total\":0},{\"CategoryName\":\"Minutes of meeting\",\"CategoryNameAr\":\"Ù…Ø­Ø¶Ø± Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":\"\",\"InboxId\":21,\"Total\":0}]}}"
		 * ;
		 */
	}
	
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetCorrespondencesNewDes")
	// http://localhost:8008/es/CTSIPADUtilities/action/GetCorrespondences?Token=cts2user&inboxId=1&index=0&pageSize=10&language=EN
	// jhalap:8080/es/CTSMobileService/action/GetCorrespondences?Token=admin&inboxId=1&index=0&pageSize=10&language=EN

	// s.svc/GetCorrespondences?Token=corcqafw133fgc&userId=34&inboxId=1&index=0&pageSize=20&language=ar
	// HTTP/1.1
	public Object getCorrespondencesNewDes(@HeaderParam("Token") String token,
			@Context HttpServletResponse response, @QueryParam("inboxId") String inboxId,
			@QueryParam("index") String index, @QueryParam("pageSize") String pageSize,
			@QueryParam("language") String language,@QueryParam("additionalFilter") String additionalFilter, @Context HttpServletRequest request) throws Exception 
	{
		String str = null;
		
		try
		{
			Object re = validateTokenEachMethod(token);
			if (re instanceof ResultVO){
				return gson.toJson(re);
			}
			String usercode = (String) re;
			GetCorrespondenceVO   correspondenceVO		= new GetCorrespondenceVO();
			if (!validStringWithDigitData(inboxId) || !validStringWithDigitData(index) || !validStringWithDigitData(pageSize)){
				correspondenceVO.setStatus(0);
				correspondenceVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
				return gson.toJson(correspondenceVO);
			}
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
	 				request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
	 		GetCorrespondence getCorrespondence = new GetCorrespondence();
		    str = getCorrespondence.correspondenceResult(usercode, inboxId, language, request, index, pageSize,additionalFilter);
		}
		finally
		{
			CurrentESSession.dispose();
		}
		
		return str;
		/*
		 * return
		 * "{\"ErrorMessage\":null,\"Status\":1,\"Inbox\":{\"Correspondences\":[{\"CategoryId\":\"7\",\"ClickableLock\":false,\"ControlList\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"MetaData\",\"QuickAction\":false},{\"Children\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"ShowAttachments\",\"QuickAction\":false}]},\"Display\":true,\"Label\":null,\"Name\":\"Attachments\",\"QuickAction\":false}]},\"CorrespondenceId\":\"1032\",\"FromUser\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"GridInfo\":[{\"Label\":\"Sender\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø© Ø§Ù„Ø¬ÙˆØ¯Ø© - Ù…Ø´Ø§Ø±ÙŠØ¹ \"},{\"Label\":\"Subject\",\"Value\":\"internal \"},{\"Label\":\"Ref#\",\"Value\":\"2017-0000039\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\"},{\"Label\":\"Date\",\"Value\":\"11\\/05\\/2017 05:49 PM\"}],\"Instructions\":null,\"IsCC\":false,\"IsDefaultSender\":false,\"IsHighPriority\":false,\"IsLocked\":true,\"IsNew\":false,\"IsSequentialWorkFlow\":false,\"IsTransferredToContact\":false,\"LockedBy\":\"Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\",\"Metadata\":[{\"Label\":\"Ref#\",\"Value\":\"2017\\/0000039\"},{\"Label\":\"Subject\",\"Value\":\"internal \"},{\"Label\":\"Sender\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø© Ø§Ù„Ø¬ÙˆØ¯Ø© - Ù…Ø´Ø§Ø±ÙŠØ¹ \"},{\"Label\":\"Instructions From Sender\",\"Value\":\"hghg\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆØ±Ø¬ Ø¥Ø¨Ø±Ø§Ù‡ÙŠÙ…\"},{\"Label\":\"Date\",\"Value\":\"11\\/5\\/2017\"},{\"Label\":\"Privacy\",\"Value\":\"Ø³Ø±ÙŠ Ø¬Ø¯Ø§\"}],\"NextUser\":null,\"PreviousUser\":null,\"PriorityId\":\"1\",\"PrivacyId\":\"3\",\"PurposeId\":\"25\",\"SequentialWorkFlowUsers\":null,\"ShowLock\":true,\"Status\":1,\"ThumbnailUrl\":null,\"TransferId\":\"1058\",\"Type\":\"1\",\"VoiceNoteBytes\":null,\"isLockedByDelegateUser\":false},{\"CategoryId\":\"7\",\"ClickableLock\":false,\"ControlList\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"MetaData\",\"QuickAction\":false},{\"Children\":{\"CustomToolbarItems\":null,\"ToolbarItems\":[{\"Children\":null,\"Display\":true,\"Label\":null,\"Name\":\"ShowAttachments\",\"QuickAction\":false}]},\"Display\":true,\"Label\":null,\"Name\":\"Attachments\",\"QuickAction\":false}]},\"CorrespondenceId\":\"1035\",\"FromUser\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\",\"GridInfo\":[{\"Label\":\"Sender\",\"Value\":\"Ø£Ù�Ø±-ØºØ§Ù„Ù� \"},{\"Label\":\"Subject\",\"Value\":\"test jac\"},{\"Label\":\"Ref#\",\"Value\":\"2017-0000040\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\"},{\"Label\":\"Date\",\"Value\":\"10\\/05\\/2017 02:13 PM\"}],\"Instructions\":null,\"IsCC\":false,\"IsDefaultSender\":false,\"IsHighPriority\":false,\"IsLocked\":true,\"IsNew\":false,\"IsSequentialWorkFlow\":false,\"IsTransferredToContact\":false,\"LockedBy\":\"Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\",\"Metadata\":[{\"Label\":\"Ref#\",\"Value\":\"2017\\/0000040\"},{\"Label\":\"Subject\",\"Value\":\"test jac\"},{\"Label\":\"Sender\",\"Value\":\"Ø£Ù�Ø±-ØºØ§Ù„Ù� \"},{\"Label\":\"Instructions From Sender\",\"Value\":\"\"},{\"Label\":\"From User\",\"Value\":\"Ù…Ø±Ø§Ù‚Ø¨Ø©  Ø§Ù„Ø¬ÙˆØ¯Ø© ØŒ Ø¬ÙˆÙŠÙ„ Ø£Ø¨Ùˆ Ø´Ù‚Ø±Ø§\"},{\"Label\":\"Date\",\"Value\":\"10\\/5\\/2017\"},{\"Label\":\"Privacy\",\"Value\":\"Ø¹Ø§Ø¯ÙŠ\"}],\"NextUser\":null,\"PreviousUser\":null,\"PriorityId\":\"1\",\"PrivacyId\":\"1\",\"PurposeId\":\"23\",\"SequentialWorkFlowUsers\":null,\"ShowLock\":true,\"Status\":1,\"ThumbnailUrl\":null,\"TransferId\":\"1045\",\"Type\":\"1\",\"VoiceNoteBytes\":null,\"isLockedByDelegateUser\":false}],\"Id\":\"7\",\"Total\":2},\"InboxItems\":{\"InboxItems\":[{\"CategoryName\":\"Incoming Correspondences\",\"CategoryNameAr\":\"ÙˆØ§Ø±Ø¯\",\"ImageName\":\"Incoming Correspondences.png\",\"InboxId\":1,\"Total\":5},{\"CategoryName\":\"Outgoing Correspondences\",\"CategoryNameAr\":\"ØµØ§Ø¯Ø±\",\"ImageName\":\"Outgoing Correspondences.png\",\"InboxId\":5,\"Total\":0},{\"CategoryName\":\"Internal Correspondences\",\"CategoryNameAr\":\"Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":\"Internal Correspondences.png\",\"InboxId\":7,\"Total\":2},{\"CategoryName\":\"Internal Broadcast\",\"CategoryNameAr\":\"ØªØ¹Ù…ÙŠÙ… Ø¯Ø§Ø®Ù„ÙŠ\",\"ImageName\":\"Internal Broadcast.png\",\"InboxId\":11,\"Total\":0},{\"CategoryName\":\"Meeting Agenda\",\"CategoryNameAr\":\"Ø£Ø¬Ù†Ø¯Ø© Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":\"\",\"InboxId\":20,\"Total\":0},{\"CategoryName\":\"Minutes of meeting\",\"CategoryNameAr\":\"Ù…Ø­Ø¶Ø± Ø§Ù„Ø¥Ø¬ØªÙ…Ø§Ø¹\",\"ImageName\":\"\",\"InboxId\":21,\"Total\":0}]}}"
		 * ;
		 */
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/Unsign")
	// http://localhost:8008/es/CTSIPADUtilities/action/GetCorrespondences?Token=cts2user&inboxId=1&index=0&pageSize=10&language=EN
	// jhalap:8080/es/CTSMobileService/action/GetCorrespondences?Token=admin&inboxId=1&index=0&pageSize=10&language=EN

	// s.svc/GetCorrespondences?Token=corcqafw133fgc&userId=34&inboxId=1&index=0&pageSize=20&language=ar
	// HTTP/1.1
	public Object unSign(@HeaderParam("Token") String token, @QueryParam("fileId") String fileId,
			@Context HttpServletResponse response, @QueryParam("fileUrl") String fileUrl,
			@QueryParam("correspondenceId") String correspondenceId, @QueryParam("language") String language,
			@Context HttpServletRequest request) throws Exception {
		ResultVO res = new ResultVO();
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(fileId) || !validStringWithDigitData(correspondenceId)){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		GetAttachmentBO attachmentBO = new GetAttachmentBO();
		return gson.toJson(attachmentBO.removeSignaturesFromAttachment(fileId));
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/SearchCorrespondences")
	public Object searchCorrespondences(@HeaderParam("Token") String token, SearchCorrRequest searchcor, @Context HttpServletResponse response,@Context HttpServletRequest request)
			throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		 Object obj = null;
			try
			{
				String usercode = (String) re;
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
		 				request.getSession());
		 		CurrentESSession.set(ess);
		 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
		 		CurrentCTSPreferences.process();
				response.setCharacterEncoding("UTF-8");
				response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
				SearchCorrespondencesBO searchCorrespondenceBO = new SearchCorrespondencesBO();
				searchcor.setToken(token);
				obj = searchCorrespondenceBO.searchCorrspondences(searchcor,usercode);

			}
			finally
			{
				CurrentESSession.dispose();
				
			}
			return obj;
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/DismissCopy")
	// jhalap:8080/es/CTSMobileService/action/DismissCopy?Token={admin}&transferId={123}&language=EN
	public Object dismissCopy(@HeaderParam("Token") String token, @Context HttpServletResponse response,
			@QueryParam("TransferId") String transferId, @QueryParam("language") String language,
			@Context HttpServletRequest request) throws Exception {
		ResultVO res = new ResultVO();
		DismissCopyBO dismissCopyBO = null;
		String userCode = "";
		try {
			Object re = validateTokenEachMethod(token);
			if (re instanceof ResultVO){
				return gson.toJson(re);
			}
			if (!validStringWithDigitData(transferId)){
				res.setStatus(0);
				res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
				return gson.toJson(res);
			}
			userCode = (String) re;
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
			dismissCopyBO = new DismissCopyBO();
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res); 
		}
		return dismissCopyBO.dismiss(userCode, transferId);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/ConvertToInternal")
	// jhalap:8080/es/CTSMobileService/action/DismissCopy?Token={admin}&transferId={123}&language=EN
	public Object convertToInternal(@HeaderParam("Token") String token, @Context HttpServletResponse response,
			@QueryParam("TransferId") String transferId, @Context HttpServletRequest request) throws Exception {

		// UserAPI usr = new UserAPI(sUserCode, false, false);
		// String sPassWord
		// =usr.getUser().getUserPwd();//apply("").toString()+"";
		//
		// if(validationConvert(usr.getUser().getUserCode(), sPassWord,
		// response, request))
		// {
		// CurrentCTSPreferences.process();
		//
		// MulitpleTransferBO multipleTransfersBO = new MulitpleTransferBO();
		// return multipleTransfersBO.convertToInternal(transferId,sUserCode);
		// }
		// else
		// {
		// ResultVO resultVO = new ResultVO();
		// resultVO.setErrorMessage("Your Session Is Expired Please Login
		// Again");
		// resultVO.setStatus(2);
		// return gson.toJson(resultVO);
		// }
		
		return null;
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetAttachments")
	// http://localhost:8888/es/CTSIPADUtilities/action/ConvertToInternal?Token=admin&TransferId=20762920
	// http://jhalap:8080/es/CTSMobileService/action/GetAttachments?Token=admin&userId=2&docId=3213&language=EN
	public Object getAttachments(@HeaderParam("Token") String token,
			@QueryParam("docId") String folderId, @QueryParam("transferId") String transferId,@QueryParam("inboxId") String inboxId,
			@Context HttpServletResponse response, @QueryParam("language") String language,
			@Context HttpServletRequest request) throws Exception {
		GetAttachmentVO att = new GetAttachmentVO();
		String st="";
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(transferId) || !validStringWithDigitData(folderId)){
			att.setStatus(0);
			att.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(att);
		}
		try
		{
			String usercode = (String) re;
			UserAPI user = new UserAPI(usercode);
			String userId = String.valueOf(user.getUser().getUserID());
			Gson gson = new GsonBuilder().disableHtmlEscaping().create();
			response.setCharacterEncoding("UTF-8");
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
			GetAttachment getAttachment = new GetAttachment();
			GetAttachmentVO vv = new GetAttachmentVO();
			vv = getAttachment.attachmentResult(userId, folderId, transferId, usercode, language, request,inboxId);
			 st = gson.toJson(vv);
			System.out.println("getAttachmentRes ===> "+st);
		}
		finally
		{
			CurrentESSession.dispose();
			
		}
		return st;
	}
	//changed by mahmoud abdelsattar for new IPAD
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetFolders")

	public Object getFolders(@HeaderParam("Token") String token, @QueryParam("docId") String folderId,
			@QueryParam("transferId") String transferId, @Context HttpServletResponse response,
			@QueryParam("language") String language, @Context HttpServletRequest request) throws Exception {
		FolderAttachmentsVO folderAtt = new FolderAttachmentsVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		Object obj = null;
		
		try
		{
			Object re = validateTokenEachMethod(token);
			if (re instanceof ResultVO){
				return gson.toJson(re);
			}
			if (!validStringWithDigitData(transferId) || !validStringWithDigitData(folderId)){
				folderAtt.setStatus("0");
				folderAtt.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
				return gson.toJson(folderAtt);
			}
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
	 		
			String usercode = (String) re;
			FolderAttachment folderAttachmentattachment = new FolderAttachment();
			obj = folderAttachmentattachment.availableFolders(usercode, folderId, transferId, request, language);
		}
		finally
		{
			CurrentESSession.dispose();
		}
		
		
		return obj;
	}

	// added by mahmoud abdelsattar
	// new getAttachmentsInTags

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/getAttachmentsInTags")
	// http://localhost:8888/es/CTSIPADUtilities/action/ConvertToInternal?Token=admin&TransferId=20762920
	// http://jhalap:8080/es/CTSMobileService/action/GetAttachments?Token=admin&userId=2&docId=3213&language=EN
	public Object getAttachmentsInTags(@HeaderParam("Token") String token,
			@QueryParam("docId") String folderId, @QueryParam("transferId") String transferId,
			@Context HttpServletResponse response, @QueryParam("language") String language,
			@Context HttpServletRequest request) throws Exception {
		GetAttachmentVO atta = new GetAttachmentVO();
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(transferId) || !validStringWithDigitData(folderId)){
			atta.setStatus(0);
			atta.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(atta);
		}
		String usercode = (String) re;
		UserAPI user = new UserAPI(usercode);
		String userId = String.valueOf(user.getUser().getUserID());
		request.setCharacterEncoding("UTF-8");
		Gson gson = new GsonBuilder().disableHtmlEscaping().create();

		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

		GetAttachment getAttachment = new GetAttachment();

		return gson.toJson(
				getAttachment.attachmentResultInTags(userId, folderId, transferId, usercode, language, request));
	}

	//changed by mahmoud abdelsattar for new IPAD
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetAttachmentsInCorrespondence")
	// http://localhost:9090/es/CTSIPADUtilities/action/GetAttachmentsInCorrespondence?folderId=100122252&language=EN
	// http://jhalap:9090/es/CTSIPADUtilities/action/GetAttachmentsInCorrespondence?Token=admin&docId=4849&folderName=Original%20mail&folderId=-1&showThumbnails=false&language=EN
	public Object getFolderAttachmentsByTransferAttaIdAttName(@HeaderParam("Token") String token,@QueryParam("language") String language,
			@QueryParam("transferId") String transferId, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		FolderAttachmentVO folderAtt = new FolderAttachmentVO();
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(transferId)){
			folderAtt.setStatus("0");
			folderAtt.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(folderAtt);
		}
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

		FolderAttachment folderAttachmentattachment = new FolderAttachment();
		return folderAttachmentattachment.attachmentResult(transferId, request, language);
	}

	// modified by mahmoud abdelsattar
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetFolderAttachments")
	// http://jhalap:8080/es/CTSMobileService/action/GetFolderAttachments?Token=admin&docId=4849&folderName=Original%20mail&folderId=-1&showThumbnails=false&language=EN
	public Object getFolderAttachments(@HeaderParam("Token") String token,
			@QueryParam("docId") String correspondenceId, @QueryParam("transferId") String transferId,
			@QueryParam("language") String language, @QueryParam("folderName") String folderName,
			@QueryParam("folderId") String folderId, @Context HttpServletResponse response,@QueryParam("inboxId") String inboxId,
			@QueryParam("showThumbnails") boolean showThumbnails, @Context HttpServletRequest request)
			throws Exception {
		 String str="";
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		FolderAttachmentsVO folderAtt = new FolderAttachmentsVO();
		if (!validStringWithDigitData(transferId) || !validStringWithDigitData(correspondenceId) 
				|| folderId.isEmpty()){
			folderAtt.setStatus("0");
			folderAtt.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(folderAtt);
		}
		try
		{
			String usercode = (String) re;
			UserAPI user = new UserAPI(usercode);
			String userId = String.valueOf(user.getUser().getUserID());
			Gson gson = new GsonBuilder().disableHtmlEscaping().create();
			response.setCharacterEncoding("UTF-8");
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
		 				request.getSession());
		 		CurrentESSession.set(ess);
		 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
		 		CurrentCTSPreferences.process();
		
		FolderAttachment folderAttachmentattachment = new FolderAttachment();
		 str = folderAttachmentattachment.attachmentResult(usercode, correspondenceId, transferId, folderName,
				folderId, request, language,inboxId).toString();
		}
		finally
		{
			CurrentESSession.dispose();
			
		}
		return str;
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetFileAttachment")
	// http://
	// /es/CTSIPADUtilities/action//GetFileAttachment?Token=aameeri&docId=601&fileName=Confirmation.pdf&fileId=190&language=ar
	public Object getFileAttachment(@HeaderParam("Token") String token, @QueryParam("docId") String correspondenceId,
			@QueryParam("language") String language, @QueryParam("fileName") String fileName,
			@QueryParam("fileId") String fileId, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		GetFileAttachmentVO folderAtt = new GetFileAttachmentVO();
		if (!validStringWithDigitData(fileId) || !validStringWithDigitData(correspondenceId) ){
			folderAtt.setStatus(0);
			folderAtt.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(folderAtt);
		}
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		GetFileAttachment getFileAttachment = new GetFileAttachment();
		return getFileAttachment.attachmentResult(usercode, correspondenceId, fileName, fileId, request, language, null);
	}
	
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetFileAttachmentNew")
	// http://
	// /es/CTSIPADUtilities/action//GetFileAttachment?Token=aameeri&docId=601&fileName=Confirmation.pdf&fileId=190&language=ar
	public Object getFileAttachment(@HeaderParam("Token") String token, @QueryParam("docId") String correspondenceId,
			@QueryParam("language") String language, @QueryParam("fileName") String fileName,
			@QueryParam("fileId") String fileId, @QueryParam("inboxId") String inboxId, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		GetFileAttachmentVO folderAtt = new GetFileAttachmentVO();
		if (!validStringWithDigitData(fileId) || !validStringWithDigitData(correspondenceId) ){
			folderAtt.setStatus(0);
			folderAtt.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(folderAtt);
		}
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		GetFileAttachment getFileAttachment = new GetFileAttachment();
		return getFileAttachment.attachmentResult(usercode, correspondenceId, fileName, fileId, request, language, inboxId);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/BuildAdvancedSearch")
	public Object buildAdvancedSearch(@HeaderParam("Token") String token, @Context HttpServletResponse response,
			@QueryParam("language") String language, @Context HttpServletRequest request) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		AdvancedSearchBO buildAdvancedSearchBO = null;
		try {
			buildAdvancedSearchBO = new AdvancedSearchBO();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return buildAdvancedSearchBO.buildAdvancedSearch(usercode, language);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/LockCorrespondence")
	public Object lockCorrespondence(@HeaderParam("Token") String token, @QueryParam("transferId") String transferId,
			@Context HttpServletResponse response, @QueryParam("language") String language,
			@Context HttpServletRequest request) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		LockCorVO corVO = new LockCorVO();
		if (!validStringWithDigitData(transferId)){
			corVO.setStatus(0);
			corVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(corVO);
		}
		String usercode = (String) re;
		UserAPI user = new UserAPI(usercode);
		String userId = String.valueOf(user.getUser().getUserID());
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			Transfer transfer = new Transfer(transferId);
			LockManager.get().lockCorrespondence(transfer, userId);
			corVO.setStatus(1);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return gson.toJson(corVO);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/UnlockCorrespondence")
	public Object unlockCorrespondence(@HeaderParam("Token") String token,
			@QueryParam("transferId") String transferId, @Context HttpServletResponse response,
			@QueryParam("language") String language, @Context HttpServletRequest request) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		LockCorVO corVO = new LockCorVO();
		if (!validStringWithDigitData(transferId)){
			corVO.setStatus(0);
			corVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(corVO);
		}
		String usercode = (String) re;
		UserAPI user = new UserAPI(usercode);
		String userId = String.valueOf(user.getUser().getUserID());
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			Transfer transfer = new Transfer(transferId);
			LockManager.get().unlock(transfer, userId);
			corVO.setStatus(1);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return gson.toJson(corVO);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/DownloadCoreData")
	public Object downloadCoreData(@HeaderParam("Token") String token,
			@QueryParam("showThumbnails") boolean showThumbnails, @QueryParam("language") String language,
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		DownloadCoreDataBO downloadCoreDataBO = null;
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			downloadCoreDataBO = new DownloadCoreDataBO();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return downloadCoreDataBO.download(usercode, request, language);
	}

	@GET
    @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
    @Path("/ExecuteCustomActions")
    public Object executeCustomActions(@HeaderParam("Token") String token, @QueryParam("correspondenceId") String correspondenceId,
    		@QueryParam("transferId") String transferId, @QueryParam("actionType") String actionType ,
    		@Context HttpServletResponse response, @QueryParam("note") String note, @QueryParam("language") String language, 
    		@Context HttpServletRequest request)
            throws Exception
    {
		ResultVO res = new ResultVO();
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(transferId) || !validStringWithDigitData(correspondenceId) || actionType.isEmpty()){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		String usercode = (String) re;
		UserAPI user = new UserAPI(usercode);
		String userId = String.valueOf(user.getUser().getUserID());
        ExecuteCustomActionsBO executeCustomActionsBO = new ExecuteCustomActionsBO();
        Object obj = null;

 		request.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
        try
        {
        	    	ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
        	 				request.getSession());
        	 		CurrentESSession.set(ess);
        	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
        	 		obj = executeCustomActionsBO. execute(userId,usercode, correspondenceId, transferId, actionType, note, language);
        }
        finally
        {
        	CurrentESSession.dispose();
        }
        return obj;
    }

	
	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/FindRecipient")
	public Object findRecipient(@HeaderParam("Token") String token, @Context HttpServletResponse response,
			@QueryParam("language") String language) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		FindRicipientBO findRicipientBO = new FindRicipientBO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		return findRicipientBO.findRec(usercode, language);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetActionsLog")
	public Object getActionsLog(@HeaderParam("Token") String token, @Context HttpServletResponse response,
			@QueryParam("documentId") String documentId, @QueryParam("language") String language) throws Exception {
		Object re = validateTokenEachMethod(token);
		GetActionsLogVO getActionsLogVO = new GetActionsLogVO();
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(documentId)){
			getActionsLogVO.setStatus(0);
			getActionsLogVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(getActionsLogVO);
		}
		DBUtil dbUtil = null;
		ResultSet rs = null;
		PreparedStatement prests = null;
        JSONArray jsonRet = new JSONArray();
		org.json.JSONObject jsonTransfer = new org.json.JSONObject();
		org.json.JSONObject jsonTrackingTransfer = new org.json.JSONObject();

		List<ActionLogData> actionLogDataList = new ArrayList<ActionLogData>();

		try {
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
			dbUtil = new DBUtil("CTS");

			String sql = "select * from CTS_TRANSFER_TRACKING_IPAD where FOLDER_ID = ? ORDER BY transfer_date desc, DKEY asc";
			prests = dbUtil.getConnection().prepareStatement(sql);
			prests.setString(1, documentId);
			rs = prests.executeQuery();
			ResultSetMetaData md = rs.getMetaData();
			int columns = md.getColumnCount();
			while (rs.next()) {
				for (int i = 1; i <= columns; ++i) {
					Object a ="";
					if( "TRANSFER_SUBJECT".equalsIgnoreCase(md.getColumnName(i)) && rs.getObject(i)!=null){
						String subject = (String)rs.getObject(i);
						subject= subject.replace("\n", " ");
						jsonTransfer.put(md.getColumnName(i),subject);

					}else{
						jsonTransfer.put(md.getColumnName(i), rs.getObject(i)!=null?rs.getObject(i):"");
					}
					
				}
				jsonTrackingTransfer = CTSUtilities.getJsonObjectData(new CTSTracking(jsonTransfer));
				ActionLogData actionLogData = new ActionLogData();
				if (language.toUpperCase().equalsIgnoreCase("AR")) {
					actionLogData.setFromUser(jsonTrackingTransfer.getString("FromUserAr"));
					actionLogData.setToUser(jsonTrackingTransfer.getString("ToUserAr"));
					actionLogData.setPurpose(jsonTrackingTransfer.getString("PurposeAr"));
				} else {
					actionLogData.setFromUser(jsonTrackingTransfer.getString("FromUser"));
					actionLogData.setToUser(jsonTrackingTransfer.getString("ToUser"));
					actionLogData.setPurpose(jsonTrackingTransfer.getString("Purpose"));

				}
				actionLogData.setClosedReason(jsonTrackingTransfer.getString("closedReason"));
				actionLogData.setClosedDate(jsonTrackingTransfer.getString("closedDate"));
				actionLogData.setDate(jsonTrackingTransfer.getString("Date"));
				actionLogData.setInstructions(
						jsonTrackingTransfer.getString("subject") == null ? "" : jsonTrackingTransfer.getString("subject"));
				actionLogData.setCompleteInstructions("");
				actionLogData.setRecalled("");
				actionLogDataList.add(actionLogData);
				jsonRet.put((Object)CTSUtilities.getJsonObjectData(new CTSTracking(jsonTransfer)));
			
			}
//			if(jsonRet.length() == 0) {
//				throw new Exception("No transfers for this folder");
//			}
			
			getActionsLogVO.setActionsDataList(actionLogDataList);
			getActionsLogVO.setStatus(1);
		} catch (Exception ex) {
			ex.printStackTrace();
			getActionsLogVO.setStatus(0);
			getActionsLogVO.setErrorMessage("An internal server error occurs.");
		} finally {
			prests.close();
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		return gson.toJson(getActionsLogVO);
	}

	// /////////////POST METHODS///////////////////////
	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/MultipleTransfers")
	public Object multipleTransfers(@HeaderParam("Token") String token,MultiTransfersReqVO multiTransfersReqVO, @Context HttpServletRequest request,
			@Context HttpServletResponse response) throws Exception {
		
		ResultVO res = new ResultVO();
		
		Object re = validateTokenEachMethod(token);
		Object obj = null;
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		multiTransfersReqVO.setToken(re.toString());
		if (!validStringWithDigitData(multiTransfersReqVO.getCorrespondenceId())
				|| !validStringWithDigitData(multiTransfersReqVO.getTransferId()) 
//				||						!validStringWithDigitData(multiTransfersReqVO.getDepartmentId()
								){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		try
		{
			request.setCharacterEncoding("UTF-8");
			multiTransfersReqVO.getTransfers();
			
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
	 				request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
			MulitpleTransferBO multipleTransfersBO = new MulitpleTransferBO();
			obj = multipleTransfersBO.sendTransfers(multiTransfersReqVO,"directTransfer");
		}
		finally
		{
			CurrentESSession.dispose();
		}
		return obj ;
 		
		
	}
	
	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/RedirectTransfer")
	public Object redirectTransfer(@HeaderParam("Token") String token,MultiTransfersReqVO multiTransfersReqVO, @Context HttpServletRequest request,
			@Context HttpServletResponse response) throws Exception {
		
		
		ResultVO resultVO = new ResultVO();
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		multiTransfersReqVO.setToken(re.toString());
		if (!validStringWithDigitData(multiTransfersReqVO.getCorrespondenceId())
				|| !validStringWithDigitData(multiTransfersReqVO.getTransferId()) ){
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(resultVO);
		}
		
		multiTransfersReqVO.getTransfers();
		if (!CurrentESSession.isValidSession()){
		ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
				request.getSession());
		CurrentESSession.set(ess);
		CurrentESSession.loadUserInfo(re.toString().toLowerCase());}
//		
		request.setCharacterEncoding("UTF-8");
		MulitpleTransferBO multipleTransfersBO = new MulitpleTransferBO();
		resultVO =  multipleTransfersBO.redirectTransfers(multiTransfersReqVO,"redirectTransfer");
		return gson.toJson(resultVO);
	}
	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/Recall")
	public Object recallCorrespondence(@HeaderParam("Token") String token,RecallReq recallRequest, @Context HttpServletRequest request,
			@Context HttpServletResponse response) throws Exception {
		
		ResultVO resultVO = new ResultVO();
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		recallRequest.setToken(re.toString());
		if (!validStringWithDigitData(recallRequest.getDocId()) || !validStringWithDigitData(recallRequest.getTransferId())){
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(resultVO);
		}
		if (!CurrentESSession.isValidSession()){
			
		ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
				request.getSession());
		CurrentESSession.set(ess);
		CurrentESSession.loadUserInfo(re.toString().toLowerCase());}
		request.setCharacterEncoding("UTF-8");
		RecallBO recallBO = new RecallBO();
		String res = gson.toJson(recallBO.recallTransfer(recallRequest));
		return res;
	}

	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/SendEmail")
	public Object sendMail(@HeaderParam("Token") String token,SendingMailRequestVO sendingMailRequestVO, @Context HttpServletRequest request,
			@Context HttpServletResponse response) throws Exception {
		ResultVO resultVO = new ResultVO();
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		sendingMailRequestVO.setToken(re.toString());
		if (!validStringWithDigitData(sendingMailRequestVO.getTransferId())){
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(resultVO);
		}
		request.setCharacterEncoding("UTF-8");
		SendingMailBO sendingMailBO = new SendingMailBO();
		
		return sendingMailBO.sendMail(sendingMailRequestVO);
	}

	
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/SendEmailManyReceipts")
	public Object sendMailManyReceipts(@HeaderParam("Token") String token,SendingMailRequestManyReceiptsVO sendingMailManyRequestVO,
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		ResultVO resultVO = new ResultVO();
		
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		sendingMailManyRequestVO.setToken(re.toString());
		if (!validStringWithDigitData(sendingMailManyRequestVO.getTransferId())){
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(resultVO);
		}
		request.setCharacterEncoding("UTF-8");
		SendingMailBO sendingMailBO = new SendingMailBO();
		return sendingMailBO.sendMailMany(sendingMailManyRequestVO);
	}

	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/SaveAnnotations")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object saveAnnotations(@HeaderParam("Token") String token,AnnotationsReqVO annotationsReqVO, @Context HttpServletRequest request)
			throws Exception {
		
		ResultVO res = new ResultVO();
		// System.out.println("save anotttt json");
		// System.out.println(json);
		
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		annotationsReqVO.setToken(re.toString());
		if (!validStringWithDigitData(annotationsReqVO.getAttachmentId()) || !validStringWithDigitData(annotationsReqVO.getCorrespondenceId()) || !validStringWithDigitData(annotationsReqVO.getTransferId()) ) 
				{
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		if (!CurrentESSession.isValidSession()){
		ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
 				request.getSession());
 		CurrentESSession.set(ess);
 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());}
 		request.setCharacterEncoding("UTF-8");
 		String userCode = (String) re;
		AnnotationsBO annotationsBO = new AnnotationsBO();
		return annotationsBO.saveAnnotation(annotationsReqVO, request,userCode);
	}

	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/UploadAttachment")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object uploadAttachment(@HeaderParam("Token") String token,AttachmentInfo attachmentInfo, @Context HttpServletRequest request)
			throws Exception {
		
		attachmentInfo.setToken(token);
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		
		UploadAttachmentBO uploadAttachmentBO = new UploadAttachmentBO();
		try {

		} catch (Exception e) {
			e.printStackTrace();
		}
		return uploadAttachmentBO.uploadNewAttachment(attachmentInfo, request);// uploadAttachmentBO.uploadNewAttachment(attachmentInfo,request);
	}

	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/ExecuteCustomActionsWithVoice")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object executeCustomActions(@HeaderParam("Token") String token,ExecuteCustomActions customActionsVO, @Context HttpServletRequest request)
			throws Exception {
		
		// userId
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		customActionsVO.setToken(re.toString());
		ExecuteCustomActionsBO executeCustomActionsBO = new ExecuteCustomActionsBO();
		return executeCustomActionsBO.execute(customActionsVO.getUserId(), customActionsVO.getToken(),
				customActionsVO.getCorrespondenceId(), customActionsVO.getTransferId(), customActionsVO.getActionType(),
				customActionsVO.getNote(), customActionsVO.getLanguage());
		// return executeCustomActionsBO.execute(json.getString("Token"),
		// json.getString("correspondenceId"), json.getString("transferId"),
		// json.getString("actionType"), json.getString("note"),
		// json.getString("language"));
	}
	
	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/getPrinted")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	public Object getPrintedFiles(@HeaderParam("Token") String token,PrintAttachmentVo printAttachmentVo, @Context HttpServletRequest request)
			throws Exception {
		
		// userId
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		HashMap map = new HashMap();
		AttachmentVO attachmentVO = new AttachmentVO();
		PrintAttachmentBO printAttachmentBO =  new PrintAttachmentBO();
		map = printAttachmentBO.printAttachments(printAttachmentVo,request,usercode);
		return map ;
	}
	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/UpdateSignature")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@JsonDeserialize
	public Object updateSignature(@HeaderParam("Token") String token,SignatureInfo signatureInfo, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		
		ResultVO resultVO = new ResultVO();
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		signatureInfo.setToken(re.toString());
		if (!validStringWithDigitData(signatureInfo.getSignatureId())){
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(resultVO);
		}
		UpdateSignatureBO updateSignatureBO = new UpdateSignatureBO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		return updateSignatureBO.updateSignature(signatureInfo);
	}
// added by mahmoud abdelsattar for new IPAD
	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/DeleteSignature")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@JsonDeserialize
	public Object deleteSignature(@HeaderParam("Token") String token,SignatureInfo signatureInfo, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		ResultVO resultVO = new ResultVO();
		
		signatureInfo.setToken(token);
		Object re = validateTokenEachMethod(token);;
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		signatureInfo.setToken(re.toString());
		if (!validStringWithDigitData(signatureInfo.getSignatureId())){
			resultVO.setStatus(0);
			resultVO.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(resultVO);
		}
		UpdateSignatureBO updateSignatureBO = new UpdateSignatureBO();
		try {
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		return updateSignatureBO.deleteSignature(signatureInfo);
	}
	//changed by mahmoud abdelsattar for new IPAD
	@GET
	@Path("/GetUserSignatures")
	@Produces("application/json; charset=utf-8")
	public Object getUserSignatures(@HeaderParam("Token") String token, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String userCode = (String) re;
		UpdateSignatureBO updateSignatureBO = new UpdateSignatureBO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		return updateSignatureBO.getUserSignatures(userCode);
	}
	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/AddSignature")
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@JsonDeserialize
	public Object addSignature(@HeaderParam("Token") String token,SignatureInfo signatureInfo, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		ResultVO res = new ResultVO();
		
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		signatureInfo.setToken(re.toString());
		if (signatureInfo.getSignName().isEmpty() || signatureInfo.getSignature().isEmpty()){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		AddSignatureBO addSignatureBO = new AddSignatureBO();
		return addSignatureBO.addSignature(signatureInfo);
		
	}

	@POST
	@Path("/testRest")
	@Consumes(MediaType.APPLICATION_XML)
	@Produces(MediaType.APPLICATION_XML)
	public Object testRest(String input) {
		return input;
	}
	
	@GET
	@Path("/testRest1")
	@Produces("application/json; charset=utf-8")
	public Object testRest() {
		return "Miled";
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/CustomTransfers")
	public Object CustomTransfers(@HeaderParam("Token") String token,CustomTransfersReqVO multiTransfersReqVO, @Context HttpServletRequest request,
			@Context HttpServletResponse response) throws Exception {
		ResultVO res = new ResultVO();
		
		
		Object re = validateTokenEachMethod(token);
		Object obj = null;
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		multiTransfersReqVO.setToken(re.toString());
		if (!validStringWithDigitData(multiTransfersReqVO.getCorrespondenceId()) || !validStringWithDigitData(multiTransfersReqVO.getTransferId()) )
		{
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		try
		{
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
	 				request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
			CustomTransferBO multipleTransfersBO = new CustomTransferBO();
			 obj =  multipleTransfersBO.sendTransfers(multiTransfersReqVO);	
		}
		finally
		{
			CurrentESSession.dispose();
		}
		
		return obj;
	}

	@GET
	@Path("/SwitchDepartment")
	@Produces("application/json; charset=utf-8")
	public Object SwitchDepartment(@HeaderParam("Token") String token, @QueryParam("language") String language,
			@QueryParam("departmentId") String departmentId, @QueryParam("includeIcons") boolean includeIcons,
			@Context HttpServletResponse response, @Context HttpServletRequest request) throws Exception {
		ResultVO res = new ResultVO();
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		if (!validStringWithDigitData(departmentId)){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		String usercode = (String) re;
		LoginVO resultValidation = null;
		LoginResult login = new LoginResult();

		// DepartmentInboxesVO departmentInboxesVO = new DepartmentInboxesVO();
		try {
			
			 resultValidation = (LoginVO) login.switchDepartment(usercode, includeIcons, language, departmentId, request,
					response);
//			CurrentESSession.loadUserInfo(usercode.toLowerCase());
//			if (!CurrentESSession.isValidSession()){
//			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
//	 				request.getSession());
//	 		CurrentESSession.set(ess);
//	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
			 
//			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		resultValidation.setToken(token);
		return gson.toJson(resultValidation);
	}

	@GET
	@Path("/favDepartment")
	@Produces("application/json; charset=utf-8")
	public Object favDepartment(@HeaderParam("Token") String token,
			@QueryParam("departments") String departments) throws Exception {
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		String usercode = (String) re;
		CTSCService ctscService = null;
		GetActionsLogVO getActionsLogVO = new GetActionsLogVO();
		String[] departmentsID = departments.split(",");
		DBUtil dbUtil = null;
		Statement stmt = null;
		Connection conn = null;
		PreparedStatement prests = null;
		PreparedStatement prests1 = null;
		try {
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
			dbUtil = new DBUtil("CTS");
			String sql = "DELETE FROM CTS_USER_FAVORITE WHERE USER_CODE  = ? ";
			prests = dbUtil.getConnection().prepareStatement(sql);
			prests.setString(1, usercode);
			prests.executeUpdate();
			
			if(departments.length() != 0){
			String strTemp = "";
			 prests1 = dbUtil.getConnection().prepareStatement(
					"insert into CTS_USER_FAVORITE (USER_CODE , FAVORITE_TYPE , FAVORITE_NAME) select '"
							+ usercode + "','dept',? ");
			
				for (int i = 0; i < departmentsID.length; i++) {
				
				
				prests1.setString(1, departmentsID[i]);
				prests1.addBatch();
				}
			
			
			prests1.executeBatch();
			}
			getActionsLogVO.setStatus(1);
		} catch (Exception e) {
			e.printStackTrace();
			getActionsLogVO.setStatus(0);
		} finally {

			DBUtil.closePrepareStatement(prests);
			DBUtil.closePrepareStatement(prests1);
			DBUtil.close(dbUtil);
		}
		return gson.toJson(getActionsLogVO);
	}

	// changeFolderAttachment
	// param attachmentId, tagId
	//changed by mahmoud abdelsattar for new IPAD
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/changeFolderAttachment")
	// http://localhost:9090/es/CTSIPADUtilities/action/changeFolderAttachment?attachmentId=123&tagId=123&language=EN
	// http://jhalap:9090/es/CTSIPADUtilities/action/GetAttachmentsInCorrespondence?Token=admin&docId=4849&folderName=Original%20mail&folderId=-1&showThumbnails=false&language=EN
	public Object changeFolderAttachment(@HeaderParam("Token") String token,ChangeAttachmentFolderReq requestParam, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		ResultVO res = new ResultVO();
		
		// validateSession(sUserCode);
		
		Object re = validateTokenEachMethod(token);
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		requestParam.setToken(re.toString());
		if (!validStringWithDigitData(requestParam.getAttachmentId()) || 
				requestParam.getFolderId().isEmpty()){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		requestParam.getAttachmentId();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		FolderAttachment folderAttachment = new FolderAttachment();
		String attachmentId = requestParam.getAttachmentId();
		String folderId = requestParam.getFolderId();
		return folderAttachment.changeAttachmentFolder(attachmentId, folderId);
	}
	public void validateSession(String sUserCode){
    	try {
	    	if(sUserCode!=null){
	    		if(CurrentESSession.getUserCode()==null || !CurrentESSession.getUserCode().equals(sUserCode) || CurrentESSession.getUserCode().equals("guest")){
	    			ESSession ess = CurrentESSession.createAndLoadUser(ESSession.RUNAS_WEBSERVICE,
	                        ESSession.RUNMODE_BACKGROUND,
	                        null,
	                        sUserCode);
					CurrentESSession.set(ess);
					CurrentCTSPreferences.process();
	    		}
	    		if(CurrentESSession.getAttribute("ctsUserDepartmentPrivacy")==null) {
	    			CurrentCTSPreferences.process();
	    		}
	    	}
    	} catch (Exception e) {
			e.printStackTrace();
		}
    }
	
	
	private boolean validStringWithDigitData(String str){
		boolean res = true;
		if (StringUtils.isBlank(str) || !str.matches("[0-9]+"))
			return false;
		return res;
	}
	
	//mahmoud
	private Object validateTokenEachMethod(String token) throws Exception{
		ResultVO res = new ResultVO();
		String usercode = null;
		try {
			usercode = CTSServiceUtil.validate(token);
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return res;
		}
		if (usercode == null || usercode.isEmpty()){
			res.setStatus(2);
			res.setErrorMessage("Your Session Is Expired Please Login Again");
			return res;
		}
		return usercode;
	}
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/approveCorrespondence")
	public Object approveCorrespondence(@HeaderParam("Token") String token,CustomApproveInfo customApproveInfo, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		ResultVO resVo=new ResultVO();
		Object re = validateTokenEachMethod(token);;
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
	
		try
		{
			String usercode = (String) re;
			UserAPI user = new UserAPI(usercode);
			String userId = String.valueOf(user.getUser().getUserID());
			Gson gson = new GsonBuilder().disableHtmlEscaping().create();
			response.setCharacterEncoding("UTF-8");
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
		 				request.getSession());
		 		CurrentESSession.set(ess);
		 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
		 		CurrentCTSPreferences.process();
		String attachmentId=customApproveInfo.getAttachmentId();
		String CsDocId=customApproveInfo.getCsDocId();
		String folderId=customApproveInfo.getDocumentId();
		String transferId=customApproveInfo.getTransferId();
		
		try {
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		
		resVo=ApproveDocument.approvedocumentIPAD(folderId,attachmentId,transferId,CsDocId,"AR",usercode);
		}
		finally
		{
			CurrentESSession.dispose();
			
		}
		return resVo;
	}
	
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/replytouser")
	public Object replytouser(@HeaderParam("Token") String token,ReplyToUserInfo replytoUserInfo, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {
		ResultVO resVo=new ResultVO();
		Object re = validateTokenEachMethod(token);;
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
	
		try
		{
			String usercode = (String) re;
			UserAPI user = new UserAPI(usercode);
			String userId = String.valueOf(user.getUser().getUserID());
			Gson gson = new GsonBuilder().disableHtmlEscaping().create();
			response.setCharacterEncoding("UTF-8");
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
		 				request.getSession());
		 		CurrentESSession.set(ess);
		 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
		 		CurrentCTSPreferences.process();
		String notes=replytoUserInfo.getNotes();
		String purposeId=replytoUserInfo.getPurposeId();
		String folderId=replytoUserInfo.getDocumentId();
		String transferId=replytoUserInfo.getTransferId();
		
		try {
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		} catch (Exception e) {
			e.printStackTrace();
		}
		AnnotationsBO annotationsBO = new AnnotationsBO();
		resVo=annotationsBO.cmd_reply(transferId,notes,purposeId);
		}
		finally
		{
			CurrentESSession.dispose();
			
		}
		return resVo;
	}
	
	@POST
    @Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
    @Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
    @Path("/CreateCorrespondenceOC")
    public Object createCorrespondenceOC(@HeaderParam("Token") String Token, CorrespondenceReqOCVO correspondenceReqVO,@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception
    {
        String userCode =correspondenceReqVO.getToken();// ServicesUtil.validateIpadToken(Token);
      //  if(userCode.equals("invalid"))
      //  	return ServicesUtil.invalidTokenResponse();
        
//        validateSession(userCode);
    	String usercode = SqlTool.selectOneString("dPortal", "select USERCODE from CSUSER where lower(email) = lower('"+userCode+"')");
    	if(Strings.isNullOrEmpty(usercode)) {
    		ResultVO resultVO = new ResultVO();
			resultVO.setErrorMessage("Your email address does not exist in CTS system");
			resultVO.setStatus(2);
			return gson.toJson(resultVO);
    	}else {
    		ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
			CurrentESSession.set(ess);
    		CurrentESSession.loadUserInfo(usercode);
        	CurrentCTSPreferences.process();
        	
            request.setCharacterEncoding("UTF-8");
            CorrespondenceBO correspondence = new CorrespondenceBO();
            return correspondence.CreateCorrespondenceOC(correspondenceReqVO, request);
    	}
    }

	
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/MultipleTransfersNewDes")
	public Object multipleTransfersNewDes(@HeaderParam("Token") String token,MultiTransfersReqVO multiTransfersReqVO, @Context HttpServletRequest request,
			@Context HttpServletResponse response) throws Exception {
		
		ResultVO res = new ResultVO();
		
		Object re = validateTokenEachMethod(token);
		Object obj = null;
		if (re instanceof ResultVO){
			return gson.toJson(re);
		}
		multiTransfersReqVO.setToken(re.toString());
		if (!validStringWithDigitData(multiTransfersReqVO.getCorrespondenceId())
				|| !validStringWithDigitData(multiTransfersReqVO.getTransferId()) 
//				||						!validStringWithDigitData(multiTransfersReqVO.getDepartmentId()
								){
			res.setStatus(0);
			res.setErrorMessage("\u064A\u0648\u062C\u062F \u062E\u0637\u0623 \u0628\u0627\u0644\u0628\u064A\u0627\u0646\u0627\u062A \u0627\u0644\u0645\u062F\u062E\u0644\u0629");
			return gson.toJson(res);
		}
		try
		{
			request.setCharacterEncoding("UTF-8");
			multiTransfersReqVO.getTransfers();
			
			ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND,
	 				request.getSession());
	 		CurrentESSession.set(ess);
	 		CurrentESSession.loadUserInfo(re.toString().toLowerCase());
	 		CurrentCTSPreferences.process();
			MulitpleTransferBO multipleTransfersBO = new MulitpleTransferBO();
			obj = multipleTransfersBO.sendTransfersNewDes(multiTransfersReqVO,"directTransfer");
		}
		finally
		{
			CurrentESSession.dispose();
		}
		return obj ;
 		
		
	}
	
	/* MMS TMS
	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/CreateNewProject")
	public Object createNewProject(
			@HeaderParam("Token") String token,String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;

		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
//			Object re = validateTokenEachMethod(token);
//			if (re instanceof ResultVO){
//				return gson.toJson(re);
//			}
//			String usercode = (String) re;
			
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";
			
			JSONObject dataObj = new JSONObject(data);

			JSONObject jret = new ProjectBO().insertNewProject(userId, dataObj.getJSONObject("project")).toJSONObject();
			new TaskBO().insertTaskList(userId, jret.getString("PROJECT_ID"), "1", 
					dataObj.getJSONArray("tasks"), null);
			new CheckListBO().insertNewCheckListArrayWithTasks(userId, dataObj.getJSONArray("tasks"), dataObj.getJSONArray("checklist"));
			resultValidation = gson.toJson(jret.getString("PROJECT_ID"));
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/LoadProjects")
	public Object loadProjects(
			@HeaderParam("Token") String token, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;

		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";

			resultValidation = gson.toJson(new ProjectBO().getProjectsByUserAndStatus(userId, "'Active'","", ""));
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/GetProjectDataById")
	public Object getProjectDataById(
			@HeaderParam("Token") String token, String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;

		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";
			
			JSONObject dataObj = new JSONObject(data);

			JSONObject project = new JSONObject();
			project.put("tasks", new TaskBO().getTasksByProjectId(dataObj.getString("ProjectId"), true, userId, "'Active', 'Completed'"));
			project.put("users", new UserBO().getUsersByProjectId(dataObj.getString("ProjectId")));
			project.put("checklist", new CheckListBO().getChecklistByProjectId(dataObj.getString("ProjectId")));
			
			resultValidation = gson.toJson(project);
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/AssignTaskToProject")
	public Object assignTaskToProject(
			@HeaderParam("Token") String token, String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;

		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";
			
			JSONObject dataObj = new JSONObject(data);

			JSONArray actionArray = new JSONArray(new JSONObject(data).getString("actions"));
			resultValidation = gson.toJson(new TaskBO().saveTask(actionArray, userId));
			
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/AssignUserToProject")
	public Object assignUserToProject(
			@HeaderParam("Token") String token, String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;

		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";
			
			JSONObject dataObj = new JSONObject(data);
			
			resultValidation = gson.toJson(new ProjectBO().addMembersToProject(userId, dataObj));
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/AssignChecklistToTask")
	public Object assignChecklistToTask(
			@HeaderParam("Token") String token, String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;

		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";
			
			JSONObject dataObj = new JSONObject(data);
			
			resultValidation = gson.toJson(new CheckListBO().insertNewCheckList(userId, dataObj));
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/SyncTasksAndChecklist")
	public Object syncTasksAndChecklist(
			@HeaderParam("Token") String token, String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;
		
		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";
			
			JSONObject dataObj = new JSONObject(data);
			new TaskBO().insertTaskList(userId, dataObj.getJSONArray("tasks"));
			new CheckListBO().insertNewCheckListArray(userId, dataObj.getJSONArray("checklist"));
			resultValidation = gson.toJson("");
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}
	

	@POST
	@Consumes(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/MMSAction")
	public Object mmsAction(
			@HeaderParam("Token") String token, String data, 
			@Context HttpServletRequest request, @Context HttpServletResponse response) throws Exception {
		Object resultValidation = null;
		
		ResultVO res = new ResultVO();
		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
		try {
			String usercode = token;
			UserAPI user = new UserAPI(usercode);
			String userId = user.getUser().getUserID()+"";

			data = URLDecoder.decode(data, "UTF-8");
			JSONObject dataObj = new JSONObject(data);
			
			new MMSCNEW().executeAction(dataObj);
			
			resultValidation = gson.toJson("");
		} catch (Exception e) {
			e.printStackTrace();
			res.setStatus(0);
			res.setErrorMessage("");
			return gson.toJson(res);
		}
		return resultValidation;
	}*/
	
	@POST
	@Produces(MediaType.APPLICATION_JSON + ";charset=utf-8")
	@Path("/AzureAuthenticate")
	public Object AzureAuthenticate(@HeaderParam("Authorization") String Authorization,
			LoginReq1 loginReq,@Context HttpServletRequest request,@Context HttpServletResponse response) throws JSONException {
		
		String sUserCode = "";
		String sPassWord = "";
		String tokenId = "";
		Object resultValidation = null;
		LoginVO loginVO = new LoginVO();
		LoginResult login = new LoginResult();
		try {
			String decodedText = Authorization.substring(5);
			byte[] decodedBytes = Base64.getMimeDecoder().decode(decodedText);
			String credentials = new String(decodedBytes);
			int p = credentials.indexOf(":");
			response.setCharacterEncoding("UTF-8");
			response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
			if (p > -1) {
				long lBegin = System.currentTimeMillis();
				sUserCode = credentials.substring(0, p);
				sPassWord = credentials.substring(p + 1);
		        sUserCode = sUserCode.replace("@@", "");        
				Boolean validation = validation(sUserCode, sPassWord, response, request);
				
//				CheckUserConnect.Authenticate(sUserCode, sPassWord);
				ESSession ess = CurrentESSession.create(ESSession.RUNAS_SERVLET, ESSession.RUNMODE_BACKGROUND, request.getSession());
				CurrentESSession.set(ess);
				CurrentESSession.loadUserInfo(sUserCode);
				

				CoreService.checkMaintenance(sUserCode, CurrentESSession.getRunMode(), false);
//				CurrentESSession.addSubjectAttributesToSession(subject);
				CurrentESSession.loadUserInfo(sUserCode);
				setUserCookies(response, sUserCode, sPassWord);
				long lEnd	 = System.currentTimeMillis();
				bamTools.logActionUser(bamActionsUser.USERCNX, bamTools.CONTEXT_LOGIN, "", sUserCode, null, String.valueOf(lEnd - lBegin), "1");

				ESToken token = new ESToken(sUserCode, -1, 300, true, null);
				tokenId = token.toString();
//				CurrentCTSPreferences.process();
				resultValidation = login.loginResult(sUserCode, loginReq.getIncludeIcons(), loginReq.getLanguage(), sPassWord, request, response);
//				resultValidation = validation
//						? login.loginResult(sUserCode, loginReq.getIncludeIcons(), loginReq.getLanguage(), sPassWord, request, response)
//						: login.loginFailed();
						loginVO = (LoginVO) resultValidation;
						if (loginVO.getStatus() == 1){
						loginVO.setToken(tokenId);
						}
						else{
							loginVO.setStatus(0);
							loginVO.setErrorMessage("\u062E\u0637\u0623 \u0641\u064A \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644\u060C \u064A\u0631\u062C\u0649 \u0627\u0644\u062A\u0623\u0643\u062F \u0645\u0646 \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644 \u062B\u0645 \u0623\u0639\u062F \u0627\u0644\u0645\u062D\u0627\u0648\u0644\u0629");
						}
			} else {
				loginVO.setStatus(0);
				loginVO.setErrorMessage("\u062E\u0637\u0623 \u0641\u064A \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644\u060C \u064A\u0631\u062C\u0649 \u0627\u0644\u062A\u0623\u0643\u062F \u0645\u0646 \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644 \u062B\u0645 \u0623\u0639\u062F \u0627\u0644\u0645\u062D\u0627\u0648\u0644\u0629");
			}
		} catch (Exception e) {
			e.printStackTrace();
			loginVO.setStatus(0);
			loginVO.setErrorMessage("\u062E\u0637\u0623 \u0641\u064A \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644\u060C \u064A\u0631\u062C\u0649 \u0627\u0644\u062A\u0623\u0643\u062F \u0645\u0646 \u0628\u064A\u0627\u0646\u0627\u062A \u062A\u0633\u062C\u064A\u0644 \u0627\u0644\u062F\u062E\u0648\u0644 \u062B\u0645 \u0623\u0639\u062F \u0627\u0644\u0645\u062D\u0627\u0648\u0644\u0629");
		}
		String str = gson.toJson(loginVO);
		
		return str;
	}
	
	
}
