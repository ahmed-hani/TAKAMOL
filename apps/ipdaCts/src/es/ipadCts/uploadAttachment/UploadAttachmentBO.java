package es.ipadCts.uploadAttachment;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.AttachmentTags;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.pool.TmpFile;
import es.ipadCts.baseAction.BaseAction;
import es.ipadCts.folderattachment.objects.AttachmentStatus;
import sun.misc.BASE64Decoder;

public class UploadAttachmentBO extends BaseAction
{
	// new modify
	public Object uploadNewAttachment(AttachmentInfo attachmentInfo, HttpServletRequest request) throws Exception
	{
		String 					 folderId 				 = null;
		String 					 fileName	 			 = null;
		String 					 fileContent 			 = null;
		String 					 transferId 			 = null;
		String 					 sUserCode				 = null;
		String 					 fileRelativePath 	     = null;
		AttachmentTags 			 attTag					 = new AttachmentTags();
		DBUtil 					 db						 = null;
		ResultSet 				 rs 					 = null;
		String 					 sql 					 = null;
		UploadAttachmentVO		 uploadAttachmentVO 	 = new UploadAttachmentVO();
		ESDocAPI 	             doc 					 = null;
		String 					 parentNodeName 		 = null;
		List<Element>  			 childrenElement         = new ArrayList<Element>();
		List 					 tmpList 				 = new ArrayList();
		List<Map<String,Object>> childrenAttachmentsList = new ArrayList<Map<String,Object>>();
		Map<String,Object> 		 childrenAttachmentsMap  = new HashMap<String,Object>();
		Map						 globalMap				 = new HashMap();
		HashMap					 folderMap				 = new HashMap();
		String 					 parentId				 = null;
		ESDocParams 		     edp;
//		String	   				 dbname					 = null;
		Attachment 				 obj 					 = null; 
		Element   				 tmpElement 	 		 = null;
		String tokenCode = "";
		PreparedStatement prests = null;
		try 
		{
//			request.getSession().setAttribute("language1",attachmentInfo.getLanguage().toUpperCase());
//			CurrentESSession.setAttribute("language1", json.getString("Language").toUpperCase());
			obj	  				  = new Attachment();
			db 					  = new DBUtil("CTS");
			folderId 			  = attachmentInfo.getCorrespondenceId();//json.getString("CorrespondenceId");
			fileName  			  = attachmentInfo.getFileName();//json.getString("FileName");
			fileContent 		  = attachmentInfo.getFileContent();//json.getString("FileContent");
//			sUserCode 			  = attachmentInfo.getToken();//json.getString("Token");
			tokenCode = attachmentInfo.getToken();
			sUserCode = CurrentESSession.getUserCode();
//			sUserCode = CTSServiceUtil.validate(tokenCode);
			String todayAsString = new SimpleDateFormat("ddMMyyyy").format(new Date());
			fileName = fileName.replaceFirst("[.][^.]+$", "_"+ sUserCode +"_"+todayAsString)+""+fileName.substring(fileName.lastIndexOf("."));
			fileRelativePath 	  = decodeToImage(fileName,fileContent);
			edp  	  			  = new ESDocParams(fileRelativePath);
//			dbname                = db.getDBName();
			obj.setAttribute(Attachment.Table.FOLDERID, folderId);
			obj.setAttribute(Attachment.Table.ATTACH_TYPE, 'A');
			obj.setAttribute(Attachment.Table.ATTACH_OWNER, sUserCode);
			obj.setAttribute(Attachment.Table.PERSON, sUserCode);
			obj.setAttribute(Attachment.Table.TAG, "2S");
			
			obj.setAttribute(Attachment.Table.ATTACH_NAME, fileName);
			
			sql 	= "SELECT max(transfer_id) as transfer_id from  cts_folder_transfer where folder_id = ?" ; // they need to send the transfer id inn order to replace this line
			prests = db.getConnection().prepareStatement(sql);
			prests.setInt(1, Integer.parseInt(folderId));
			rs 		= prests.executeQuery();
			while (rs != null && rs.next())
			{
				transferId = rs.getString("transfer_id");
			}
			
			obj.setAttribute(Attachment.Table.TRANSFERID, transferId);
			obj.save();
			obj.attach(edp);
			
			Element    	eltRoot 	 = attTag.getJDOMTagStructure(folderId, transferId);
			Element 	eltOther 	 = attTag.getOtherTagAttachements(folderId,transferId);
			Element 	eltCorres    = attTag.getCorrespondenceTag(folderId, transferId,sUserCode);
			eltRoot.addContent(eltOther);
			eltRoot.addContent(0, eltCorres);
			String 		xml 	  				 = ESATools.jdomToXmlString(eltRoot, true);
			List<Element> 			 eltTree 				 = getXMLElements(xml,"TAG");
			for(int i=0;i<eltTree.size();i++)
			{
				tmpList = new ArrayList<>();
				childrenElement=new ArrayList<Element>();
					parentNodeName  = eltTree.get(i).getAttribute("LABEL").getValue();
					parentId        = eltTree.get(i).getAttribute("id").getValue();
					tmpList 		= eltTree.get(i).getChildren("NODE"); 
					if(parentId.equalsIgnoreCase("-123"))
					{
						childrenElement = eltTree.get(i).getChildren("NODE");
						folderMap.put("Id",parentId);
						folderMap.put("Name",parentNodeName);
						childrenAttachmentsMap  = new HashMap<String,Object>();
						tmpElement 				= childrenElement.get(tmpList.size()-1);
						doc 					= new ESDocAPI(tmpElement.getAttribute("getDoc").getValue());
						childrenAttachmentsMap.put("AttachmentId", Integer.parseInt(tmpElement.getAttribute("idkey").getValue()));
						childrenAttachmentsMap.put("ThumbnailURL", null);
						childrenAttachmentsMap.put("IsOriginalMail", false);
						childrenAttachmentsMap.put("FileName", tmpElement.getAttribute("NAME").getValue());
						
						getAttachments(doc,childrenAttachmentsMap,request);
						childrenAttachmentsList.add(childrenAttachmentsMap);
						folderMap.put("Attachment",childrenAttachmentsMap);
						globalMap.put("ErrorMessage", null);
						globalMap.put("Status", 1);
						globalMap.put("Folder", folderMap);
						uploadAttachmentVO.setErrorMessage(null);
						uploadAttachmentVO.setStatus(1);
						uploadAttachmentVO.setFolder(folderMap);
					}
					tmpList = new ArrayList<>();
					childrenElement=new ArrayList<Element>();
			}
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally{
		prests.close();
		rs.close();
		DBUtil.close(db);
		}
		return gson.toJson(uploadAttachmentVO);
	}
	public void getAttachments(ESDocAPI docApi, Map <String,Object> folderAttachmentHash, HttpServletRequest request)
	{
		String  fileName;
		TmpFile tmpfile  	  = null;
		String  noExtfileName = null;
		try
		{
			fileName = docApi.getFile().getName();
			if (fileName.toLowerCase().endsWith(".jpg") ||fileName.toLowerCase().endsWith(".jpeg") || fileName.toLowerCase().endsWith(".gif") || fileName.toLowerCase().endsWith(".bmp") || fileName.toLowerCase().endsWith(".png") ||fileName.toLowerCase().endsWith(".tiff") /* || fileName.endsWith(".xls") */)
			{
				// Instantiate Document Object
				com.aspose.pdf.Document doc = new com.aspose.pdf.Document();
				// Add a page to pages collection of document
				com.aspose.pdf.Page docPage = doc.getPages().add();
				BufferedImage originalImage = ImageIO.read(docApi.getFile());
				ByteArrayOutputStream baos  = new ByteArrayOutputStream();
				ImageIO.write(originalImage, docApi.getLatestRevision().getDocExtension(false), baos);
				baos.flush();
				InputStream inputStream = new ByteArrayInputStream(baos.toByteArray());
				baos.close();
				// Set margins so image will fit, etc.
				docPage.getPageInfo().getMargin().setBottom(10);
				docPage.getPageInfo().getMargin().setTop(10);
				docPage.getPageInfo().getMargin().setLeft(10);
				docPage.getPageInfo().getMargin().setRight(10);
				docPage.setCropBox(new com.aspose.pdf.Rectangle(0, 0, 400, 400));
				// Create an image object
				com.aspose.pdf.Image pdfImg = new com.aspose.pdf.Image();
				// Add the image into paragraphs collection of the section
				docPage.getParagraphs().add(pdfImg);
				// Set the image file stream
				pdfImg.setImageStream(inputStream);
				
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0,docApi.getLatestRevision().getDocName().indexOf("."));
			    tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				doc.save(tmpfile.getFileObject().getAbsolutePath());
				 folderAttachmentHash.put("Status",AttachmentStatus.NOTPDF.ordinal());
				doc.dispose();
			}
			else if (fileName.toLowerCase().endsWith(".docs")||fileName.toLowerCase().endsWith("docx"))
			{
				com.aspose.words.Document wordDocument = new com.aspose.words.Document(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0, docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				folderAttachmentHash.put("Status",AttachmentStatus.NOTPDF.ordinal());
				wordDocument.save(tmpfile.getFileObject().getPath());
			}
			else if (fileName.toLowerCase().endsWith(".xlsx"))
			{
				com.aspose.cells.Workbook excelDocument = new com.aspose.cells.Workbook(docApi.getFile().getPath());
				 noExtfileName = docApi.getLatestRevision().getDocName().substring(0, docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				folderAttachmentHash.put("Status",AttachmentStatus.NOTPDF.ordinal());
				excelDocument.save(tmpfile.getFileObject().getPath());
			}
			else if (fileName.toLowerCase().endsWith(".pdf"))
			{
				com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(docApi.getFile().getPath());
				noExtfileName = docApi.getLatestRevision().getDocName().substring(0, docApi.getLatestRevision().getDocName().indexOf("."));
				tmpfile = TmpFile.createNew(noExtfileName, ".pdf", true);
				folderAttachmentHash.put("Status",AttachmentStatus.ALL.ordinal());
				pdfDocument.save(tmpfile.getFileObject().getPath());
			}
			else
			{
				folderAttachmentHash.put("Status",AttachmentStatus.NOTSUPPORTED.ordinal());
			}
			createUrl(tmpfile,folderAttachmentHash,request);
		} 
		catch (Exception e)
		{
			e.printStackTrace();
		}
	}
	private void createUrl(TmpFile tmpfile, Map<String, Object> folderAttachmentHash, HttpServletRequest request) throws UnknownHostException
	{
		String  ip			  = "";
		String  tmpUrl		  = "";
		int 	port ;
		String  ctxtPath;
		ip = InetAddress.getLocalHost().getHostAddress();
		port = request.getServerPort();
		ctxtPath = request.getContextPath();
		tmpUrl ="http://"+ip+":"+port+""+ctxtPath+"/tmp/"+tmpfile.getFileObject().getName();
		folderAttachmentHash.put("URL",tmpUrl);
	}
	 public String decodeToImage(String imageString, String fileContent)
    {
	        TmpFile 		tmpfile 		= null;
	        String 			relativePath	= null;
	        String			path			= null;
	        File			newFileName		= null;
	        String			tmpFilePath		= null;
	        String 			fileNameNoExt 	= null;
	        String 			extFile 		= null;
	        BASE64Decoder 	dec 			= new BASE64Decoder();
	        
	        try 
	        {
	        	
	        	int lastDotIndex = imageString.lastIndexOf(".");
	        	 fileNameNoExt = imageString.substring(0, lastDotIndex);
	        	 extFile = imageString.substring(lastDotIndex); // يشمل النقطة
	        	tmpfile = TmpFile.createNew(fileNameNoExt, extFile, true);
	        	FileOutputStream fo = new FileOutputStream(tmpfile.getPathName());
	        	
	       //resize image 	
//	        	BufferedImage image = null;
//	        	byte[] imageByte;
//
//	        	BASE64Decoder decoder = new BASE64Decoder();
//	        	imageByte = decoder.decodeBuffer(fileContent);
//	        	ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
//	        	image = ImageIO.read(bis);
//	        	bis.close();
//	        	
//	        	resizeImage(image, image.getType());
//	            ByteArrayOutputStream out = new ByteArrayOutputStream();
//	            ImageIO.write(image, String.valueOf(image.getType()), out);
//	            byte[] bytes = out.toByteArray();
//	            fileContent = Base64.getEncoder().encodeToString(bytes);
	          //resize image
				fo.write(dec.decodeBuffer(fileContent));
				fo.flush();
				fo.close();
				tmpFilePath 		= tmpfile.getPathName();
				path = tmpFilePath.substring(0,tmpFilePath.lastIndexOf(File.separator));
	            newFileName = new File(path+File.separator+imageString);

	        	tmpfile.getFileObject().renameTo(newFileName);
	        	relativePath = clsStaticData.getContextPath() + "/tmp"+File.separator+imageString;
	        	
	        }
	        catch (Exception e)
	        {
	            e.printStackTrace();
	        }
	        return relativePath;
	   }
/*	public String decodeToImage(String imageString, String fileContent)
	{
	    String relativePath = null;
	    BASE64Decoder dec = new BASE64Decoder();

	    try {
	        String fileNameNoExt = imageString.substring(0, imageString.indexOf("."));
	        String extFile = imageString.substring(imageString.indexOf("."));

	        TmpFile tmpfile = TmpFile.createNew(fileNameNoExt, extFile, true);
	        File finalFile = new File(tmpfile.getPathName().replace(tmpfile.getFileObject().getName(), imageString));

	        try (FileOutputStream fo = new FileOutputStream(finalFile)) {
	            fo.write(dec.decodeBuffer(fileContent));
	            fo.flush();
	        }

	        relativePath = clsStaticData.getContextPath() + "/tmp" + File.separator + imageString;

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return relativePath;
	}*/

//	 private static BufferedImage resizeImage(BufferedImage originalImage, int type) {
//	        BufferedImage resizedImage = new BufferedImage(210, 297, type);
//	        Graphics2D g = resizedImage.createGraphics();
//	        g.drawImage(originalImage, 0, 0,210, 297, null);
//	        g.dispose();
//
//	        return resizedImage;
//	    }
	
}
