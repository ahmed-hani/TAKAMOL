package es.cls.ctsMob;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.imageio.ImageIO;

import org.jdom.Element;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsMob.objects.model.MOBNode;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.objects.Transfer;
import es.cls.ctsc.objects.UserDelegation;
import es.cls.ctsc.objects.model.CTSNode;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.ctsvip.objects.model.CTSGridRecord;
import es.cls.data.core.CoreDao;
import es.cls.data.core.CsRoleObject;
import es.cls.data.core.CsUserObject;
import es.cls.doc.ESDocAPI;
import es.cls.fld.Folder;
import es.cls.pool.TmpFile;	

public class CTSMobConnectorActions extends BaseDispatcher {

	private static final String dPortalDBName = "dPortal";
	private static final String ctsDBName = "CTS";

	public CTSMobConnectorActions() {
	}
	
	public void cmd_getmobilectsnodelist() throws Exception
	{
//		JSONArray jsonRet =  new MOBNode().getUserNodes(CurrentESSession.getAttributeString("userkey", ""),
//				CTSUtilities.getTreeStructure(CurrentESSession.getAttributeString("userkey", "")), CurrentCTSPreferences.getUserDepartement());
//		
//		processJsonA(jsonRet);
	
		String token = CurrentESSession.getAttributeString("userkey", "");
		UserAPI user = new UserAPI(Long.valueOf(token));
		CurrentCTSPreferences.getUserDefaultDepartmentPrivacy(user.getUser().getUserCode(), null);
		JSONArray jArr = new JSONArray();
		JSONArray nodeArray = new CTSNode().getUserMobNodes(token);
		System.out.println(nodeArray.length());
		processJsonA(nodeArray);

	}
	
	public void cmd_settransopened() throws Exception
	{
		String transferId   = getParamS("transferId", "");
		JSONObject transferObj = new CTSGridRecord().getTransferById(transferId);
		String mode = transferObj.getString("TransferStatusId");
		Transfer transfer = new Transfer(transferId);
		if ("Inbox".equals(mode)) {
			transfer.updateOpenedBy(transferId, CurrentESSession.getUserCode(), "");
		}
	}
	
	public void cmd_getnbofdays() throws Exception{
		String priorityId = params.getRequestParam("priorityId", "");
		int nbOfDays = SqlTool.selectOneInteger("CTS", "select NUMBEROFDAYS from CTS_TRANSFER_PRIORITY where dkey =" + priorityId);
		processString(nbOfDays+"");
	}
	
	public void cmd_updatedocumentinfo() throws Exception
	{
		String folderId           = getParamS("FolderId", "");
		String label              = getParamS("label", "");
		String target             = getParamS("target", "");
		String priority           = getParamS("priority", "");
		String privacy            = getParamS("privacy", "");
		String folderDuedate      = getParamS("folderDuedate", "");
		String folderHijriDuedate = getParamS("folderHijriDuedate", "");
		String folderPurpose      = getParamS("folderPurpose", "");
		try
		{
//			label,status,target,priority,privacy,folder_duedate,folder_hijriduedate,folder_purpose
			SqlTool.execute("CTS", "update csfolder set label = "+label+",target='"+target+"',priority="+priority + ",status='Created'"
					+",PRIVACY = "+ privacy +",FOLDER_DUEDATE ='"+folderDuedate+"',FOLDER_HIJRIDUEDATE = '"+folderHijriDuedate+"',FOLDER_PURPOSE = "+ folderPurpose
					+" where DKEY = "+ folderId);

		}
		catch (Exception e)
		{
			processString("Error");
			e.printStackTrace();
		}
	}

	public void cmd_getattachmenturl() throws Exception
	{
		String itemId   = getParamS("itemId", "");
		String fileName;
		TmpFile tmpfile 		= null;
		String noExtfileName 	= null;
		try
		{
			ESDocAPI docApi = new ESDocAPI("getDocs:///DocMapCSDOCS.dPortal/"+itemId);
			fileName 			= docApi.getFile().getName();
			
			if (fileName.toLowerCase().endsWith(".jpg")
					|| fileName.toLowerCase().endsWith(".jpeg")
					|| fileName.toLowerCase().endsWith(".gif")
					|| fileName.toLowerCase().endsWith(".bmp")
					|| fileName.toLowerCase().endsWith(".png")
					|| fileName.toLowerCase().endsWith(".tiff") /*
																 * ||
																 * fileName.endsWith
																 * (".xls")
																 */)
			{
				com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
				com.aspose.pdf.Page docPage = doc.getPages().add();
				BufferedImage originalImage = ImageIO.read(docApi.getFile());
				ByteArrayOutputStream baos 	= new ByteArrayOutputStream();
				
				ImageIO.write(originalImage, docApi.getLatestRevision().getDocExtension(false), baos);
				
				baos.flush();
				
				InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
				
				baos.close();
				
				// Set margins so image will fit, etc.
				docPage.getPageInfo().getMargin().setBottom(10);
				docPage.getPageInfo().getMargin().setTop(10);
				docPage.getPageInfo().getMargin().setLeft(10);
				docPage.getPageInfo().getMargin().setRight(10);
				docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 2560,1600));
				
				// Create an image object
				com.aspose.pdf.Image pdfImg = new com.aspose.pdf.Image();
				// Add the image into paragraphs collection of the section
				docPage.getParagraphs().add(pdfImg);
				// Set the image file stream
				pdfImg.setImageStream(inputStream);
				
				noExtfileName 	= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile 		= TmpFile.createNew(noExtfileName, ".pdf", true);
				
				doc.save(tmpfile.getFileObject().getAbsolutePath());
				doc.dispose();
			} else if (fileName.toLowerCase().endsWith(".docs")
					|| fileName.toLowerCase().endsWith(".docx")
					|| fileName.toLowerCase().endsWith(".doc"))
			{
				com.aspose.words.Document wordDocument 	= new com.aspose.words.Document(docApi.getFile().getPath());
				noExtfileName 							= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile 								= TmpFile.createNew(noExtfileName, ".pdf", true);
				
				wordDocument.save(tmpfile.getFileObject().getPath());
			} 
			else if (fileName.toLowerCase().endsWith(".xlsx") || fileName.toLowerCase().endsWith(".xls"))
			{
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi.getFile().getPath());
				noExtfileName 							= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
				
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				
				excelDocument.save(tmpfile.getFileObject().getPath());
			} 
			else if (fileName.toLowerCase().endsWith(".pdf"))
			{
				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(docApi.getFile().getPath());
				noExtfileName 						= docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile 							= TmpFile.createNew(noExtfileName, ".pdf", true);
				
				pdfDocument.save(tmpfile.getFileObject().getPath());
			} 
			
			processString(tmpfile.getFileObject().getName());
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	
	@Override
	protected Element buildDefaultRootElement() {
		return null;
	}

	@Override
	protected String getFMRoot() {
		return null;
	}

}
