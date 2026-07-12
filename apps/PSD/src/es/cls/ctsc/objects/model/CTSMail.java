package es.cls.ctsc.objects.model;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.net.URLDecoder;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeUtility;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;

import com.google.common.base.Strings;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import ects.pdfjs.Servlet.EctsAnnotationsServlet;
import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.annotations.AnnotationsPOJO;
import es.cls.core.clsStaticData;
import es.cls.core.fs.VFile;
import es.cls.core.net.clsMail;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.sysobjects.UserAPI.candidateUser;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.objects.model.sms.SmsService;
import es.cls.doc.ESDocAPI;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cts.CTSService;
import freemarker.template.SimpleHash;
import freemarker.template.Template;
import freemarker.template.TemplateException;

public class CTSMail
{
  private String from;
  private String to;
  private String cc;
  private String subject;
  private String body;
  private ArrayList<ESURI> attachments;
  static final String SECRET = "BISHA CTS";
  
  public CTSMail(){
  }
  
  public CTSMail(String from, String to, String cc, String subject, String body, ArrayList<ESURI> attachments)
  {
    this.from = from;
    this.to = to;
    this.cc = cc;
    this.subject = subject;
    this.body = body;
    this.attachments = attachments;
  }
  
  public String getTo()
  {
    return this.to;
  }
  
  public void setTo(String to)
  {
    this.to = to;
  }
  
  public String getCc()
  {
    return this.cc;
  }
  
  public void setCc(String cc)
  {
    this.cc = cc;
  }
  
  public String getSubject()
  {
    return this.subject;
  }
  
  public void setSubject(String subject)
  {
    this.subject = subject;
  }
  
  public String getFrom()
  {
    return this.from;
  }
  
  public void setFrom(String from)
  {
    this.from = from;
  }
  
  public String getBody()
  {
    return this.body;
  }
  
  public void setBody(String body)
  {
    this.body = body;
  }
  
  public ArrayList<ESURI> getAttachments()
  {
    return this.attachments;
  }
  
  public void setAttachments(ArrayList<ESURI> attachments)
  {
    this.attachments = attachments;
  }
  
  public void send()
		    throws Exception
		  {
			int attachmentID = 0;
			String attachmentURL = "";
			System.out.println("-------------this.from------------"+this.from +"------");
			System.out.println("------------------this.to-------"+this.to +"------");
			System.out.println("---------------this.subject----------"+this.subject +"------");
			
		    clsMail mailer = new clsMail("ctsc", this.from, this.to, this.subject);
		    mailer.setCharset("UTF-8");
		    if ((this.cc != null) && (this.cc.length() > 0)) {
		      mailer.addCC(this.cc);
		    }
		    
		    mailer.setSubject(MimeUtility.encodeText(this.subject, "utf-8", "B"));
		    if (this.attachments != null) {
		    	String[] csDocsInfo = null;
		    	String csDocIdStr = "";
		    	String csDocFileName = "";
		    	File pdfFile = null;
		      for (ESURI att : this.attachments) {
		    	String filePath = att.getFileObject().getPath();
		    	String fileName = att.getFileObject().getName();
		    	String extension = fileName.split("\\.")[1];
		    	String fileRealName;
		    	String printWithoutWatermark = CurrentESSession.getAttributeString("cts_without_print_watermark", "");
		    	String usercode = CurrentESSession.getAttributeString("ctsUser", "");
		    	if(printWithoutWatermark == null || !printWithoutWatermark.equals("true")) {
		    		EctsAnnotationsServlet s = new EctsAnnotationsServlet();
					String response = s.addWatermark(fileName, usercode, "/tmp/", "", "");
					if (response.equals("done")) {
						fileName = usercode + fileName;
						filePath = clsStaticData.getContextPath() + "/temp/" + fileName;
						
						System.out.println("water ATTACHMENT: " + filePath);
					}
					int csdocId = Integer.valueOf(att.toString().split("/")[att.toString().split("/").length-1]);
					String attachmentId = SqlTool.selectOneString("dPortal", "select recordkey from csdocs where dkey = " + csdocId);
					attachmentID = Integer.parseInt(attachmentId);
		    		fileRealName = SqlTool.selectOneString("CTS", "select attach_name from cts_attachment where dkey = " + attachmentId);
					if(!fileRealName.contains("."))
						fileRealName = fileRealName + ".pdf";
					else
						fileRealName = fileRealName.substring(0, fileRealName.lastIndexOf(".")) + ".pdf";
		    	}
		    	else {
		    		int attachmentId = Integer.valueOf(att.toString().split("/")[att.toString().split("/").length-2]);
		    		attachmentID = attachmentId;
		    		fileRealName = SqlTool.selectOneString("CTS", "select attach_name from cts_attachment where dkey = " + attachmentId);
		    		filePath =  clsStaticData.getContextPath() + "/tmp/" + fileName;
		    		if(!fileRealName.contains("."))
						fileRealName = fileRealName + "." + extension;
		    	}
		    	
		    	//barcode part added
		    	AnnotationsBO annotationsBO = new AnnotationsBO();
		        Map annotHash	= new HashMap();
		        int folderId = SqlTool.selectOneInteger("CTS", "select FOLDER_ID from cts_attachment where dkey = " + attachmentID);
		        //if first version is not pdf : add current version = 'true' to check if there another version
		        csDocsInfo = null;
		        csDocsInfo = SqlTool.selectOneRecordToStringArray("dPortal","select DKEY, DOCNAME from CSDOCS where tablename = 'CTS_ATTACHMENT' and recordkey = " + attachmentID
		        		+ " and CURRENT_VERSION = 'true'" ,2);
		        
		        csDocIdStr = csDocsInfo[0];
		        if(Strings.isNullOrEmpty(csDocIdStr)){
		        	csDocsInfo = SqlTool.selectOneRecordToStringArray("dPortal","select DKEY, DOCNAME from CSDOCS where tablename = 'CTS_ATTACHMENT' and recordkey = " + attachmentID,2);
		        }
		        
		        csDocIdStr = csDocsInfo[0];
		        csDocFileName = csDocsInfo[1];
		     //   extension = csDocFileName.split("\\.")[1];
		        int csDocId = Integer.parseInt(csDocIdStr);
		        
		        String ctsUserId = CurrentESSession.getAttributeString("ctsUserId", "");
		        String ctsDepartmentID = CurrentESSession.getAttributeString("ctsDepartmentID", "");
		        annotHash= annotationsBO.getAnnotations(/*request*/null, csDocId, "", usercode,folderId,ctsDepartmentID,ctsUserId);
		        int annotHashSize = annotHash.size();
//		        ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
//		        File pdfFile= docApi.getFile();
		        pdfFile = null;
		        if(!"pdf".equalsIgnoreCase(extension)){
		        	ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
		        	pdfFile= docApi.getFile();
		        	
		        }
		        else{
		        	pdfFile = new File(filePath);
		        }
		        
		        String originalPdfFileName = pdfFile.getAbsolutePath();
		    	System.out.println("originalPdfFileName: "+originalPdfFileName);
		    	
		    	System.out.println("pdf  ATTACHMENT: " + originalPdfFileName);
		    	String newFilenameBase = usercode + "_" + UUID.randomUUID().toString();
		    	String originalFileExtension = originalPdfFileName.substring(originalPdfFileName.lastIndexOf("."));
		    	
		    	String newFilename = newFilenameBase+originalFileExtension;	
		    	String filePath1 =  clsStaticData.getContextPath() + "/temp/";
		    	File annotationFile = new File(filePath1,newFilename);
				System.out.println("pdfFile.getAbsoluteFile()................ "+pdfFile.getAbsoluteFile());
				VFile pdfFile1 = new VFile(pdfFile.getAbsoluteFile());
				PdfReader reader = null;
				PdfStamper stamp = null;
				VFile newPdfFile = null;
				InputStream in = null;
				OutputStream out = null;
				
				try 
				{
					//if("pdf".equalsIgnoreCase(extension)){
						newPdfFile = new VFile(annotationFile.getAbsolutePath());
						try {
							in = pdfFile1.getInputStream();
							out = newPdfFile.getOutputStream();
						} catch (NumberFormatException e) {
							e.printStackTrace();
						} catch (Exception e) {
							e.printStackTrace();
						}
						reader = new PdfReader(in);
						int n = reader.getNumberOfPages();
						System.out.println("Total Pagessssssssssssssssssssss: "+n);
						stamp = new PdfStamper(reader, out);
			//        
						Iterator it = annotHash.entrySet().iterator();
				        while (it.hasNext()) 
				        {
				       	   List<Map> annotsPerPage = new ArrayList<Map>();
				     	   
				           Map.Entry pair = (Map.Entry)it.next();
				           System.out.println(pair.getKey() + " = " + pair.getValue());
				           
				           String pageNumber=(String) pair.getKey();
				           pageNumber = pageNumber.replaceAll("\'","");
				           System.out.println("pageNumber:  "+pageNumber);
				           annotsPerPage= (List<Map>) pair.getValue();
				           
				           for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) 
				           {
				      			Map map = (Map) iterator.next();
				      			AnnotationsPOJO annotation=new AnnotationsPOJO();
				   			
					   			if(map.get("Height")!=null)
					   			annotation.setHeight(map.get("Height")+"");
					   			
					   			if(map.get("Hidden")!=null)
					   			annotation.setHidden(map.get("Hidden")+"");
					   			
					   			if(map.get("Id")!=null)
					   			annotation.setId(map.get("Id")+"");
					   			
					   			if(map.get("ImageByte")!=null)
					   			annotation.setImageByte(map.get("ImageByte")+"");
					   			
					   			if(map.get("ImageName")!=null)
					   			annotation.setImageName(map.get("ImageName")+"");
					   			
					   			if(map.get("Page")!=null)
					   			annotation.setPage(map.get("Page")+"");
					   			
					   			if(map.get("ParentHeight")!=null)
					   			annotation.setParentHeight(map.get("ParentHeight")+"");
					   			
					   			if(map.get("ParentWidth")!=null)
					   			annotation.setParentWidth(map.get("ParentWidth")+"");
					   			
					   			if(map.get("ReadOnly")!=null)
					   			annotation.setReadOnly(map.get("ReadOnly")+"");
					   			
					   			if(map.get("Text")!=null)
					   			annotation.setText(map.get("Text")+"");
					   			
					   			if(map.get("Type")!=null)
					   			annotation.setType(map.get("Type")+"");
					   			
					   			if(map.get("Width")!=null)
					   			annotation.setWidth(map.get("Width")+"");
					   			
					   			if(map.get("X")!=null)
					   			annotation.setX(map.get("X")+"");
					   			
					   			if(map.get("Y")!=null)
					   			annotation.setY(map.get("Y")+"");
					   			
					   			if(map.get("handWritingImageByte")!=null)
					   				annotation.setImageByte(map.get("handWritingImageByte")+"");
					   			
					   			if(map.get("UserId")!=null)
					   				annotation.setCreatedBy(map.get("UserId")+"");
					   			
					   			boolean printTextAnnotation=true;
					   			if(annotation.getText()!=null && !annotation.getText().isEmpty() && (!annotation.getCreatedBy().equals(usercode) && annotation.getHidden().equals("true"))){
					   				printTextAnnotation=false;
					   			}
					   			
					   			boolean printImageAnnotation=true;
					   			if(annotation.getImageName().contains("Hide") && (!annotation.getCreatedBy().equals(usercode) && annotation.getHidden().equals("true"))){
					   				printImageAnnotation=false;
					   			}
				   			
					   			TmpFile tmpfile = null;
					   			if(annotation.getImageByte()!=null && !annotation.getImageByte().isEmpty() && printImageAnnotation )
					   			{
					   				System.out.println("annotation.getImageName():  "+annotation.getImageName());
					   				System.out.println("annotation.getCreatedBy():  "+annotation.getCreatedBy());
					   				System.out.println("annotation.getHidden():  "+annotation.getHidden());
					   				System.out.println("sUserCode:  "+usercode);
					   				String ImageByteSt=annotation.getImageByte();
					   				System.out.println("Image bytes is not empty:  "+ImageByteSt);
					   				BufferedImage image = null;
					   				byte[] imageByte;
					   				BASE64Decoder decoder = new BASE64Decoder();
					   				imageByte = decoder.decodeBuffer(ImageByteSt.split(",")[1]);
					   				ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
					   				image = ImageIO.read(bis);
					   				bis.close();
					   				// write the image to a file
					   				tmpfile = TmpFile.createNew("image.png", "image.png", true);
					   				ImageIO.write(image, "png", tmpfile.getFileObject());
					   				File barcodeImgFile=tmpfile.getFileObject();
					   				
					   				/*daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx*/
					   				PdfContentByte over;
					   				Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
					   				int i = Integer.parseInt(annotation.getPage());
					   				System.out.println("signature.getPage(): "+i);
					   				float x = 0f, y = 0f;
					   				over = stamp.getOverContent(i);
					   								
					   				com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
					   				// Converting: Width, height , X,Y based on the PDF page size, while they're received based on the viewer page size.
					   				float pdfHeight = pageSize.getHeight();
					   				float pdfWidth = pageSize.getWidth();
					   				float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
					   				float viewerPageWidth = Float.valueOf(annotation.getParentWidth());
					   				float annotationHeight = Float.valueOf(annotation.getHeight());
					   				float annotationWidth = Float.valueOf(annotation.getWidth());
					   				annotationHeight=annotationHeight*viewerPageHeight;
					   				annotationWidth=annotationWidth*viewerPageWidth;
					   				float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
					   				float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;
					   				
					   				img.scaleAbsoluteWidth(pdfSignatureWidth);
					   				img.scaleAbsoluteHeight(pdfSignatureHeight);
					   				
					   				if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
					   					img.scaleToFit(reader.getPageSize(i).getWidth(), img.getScaledHeight());
					   				}
					   				
					   				float viewerSignatureY = Float.valueOf(annotation.getY());
					   				viewerSignatureY=viewerSignatureY*viewerPageHeight;
					   				
					   				float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;
					   				float viewerSignatureX = Float.valueOf(annotation.getX());
					   				viewerSignatureX=viewerSignatureX*viewerPageWidth;
					   				float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
					   				x = pdfSignatureX;
					   				// Since the Y ordinate coming from IPAD starts at the upper left position, while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
					   				// Since coordinate system of the viewer starts from the top left, while iTextPDF coordinate system starts from the lower left.
					   				y = pdfHeight - pdfSignatureY;
					   				img.setAbsolutePosition(x, y);
					   				System.out.println("Addign imageeeee: "+i);
					   				over.addImage(img);
					   			}//if condition, if image is there
					   			else if(annotation.getText()!=null && !annotation.getText().isEmpty() && printTextAnnotation)
					   			{
					   				String texttt=URLDecoder.decode(annotation.getText(), "UTF-8");
					   				System.out.println("Textttttttttttttttttttttttttttttttt:    "+texttt);
					   				int i = Integer.parseInt(annotation.getPage());
					   				System.out.println("signature.getPage(): "+i);
					   				com.lowagie.text.Rectangle pageSize = reader.getPageSizeWithRotation(i);
					   				float pdfHeight = pageSize.getHeight();
					   				float pdfWidth = pageSize.getWidth();
					   				float viewerPageHeight = Float.valueOf(annotation.getParentHeight());
					   				float viewerPageWidth = Float.valueOf(annotation.getParentWidth());
					   				float annotationHeight = Float.valueOf(annotation.getHeight());
					   				float annotationWidth = Float.valueOf(annotation.getWidth());
					   				annotationHeight=annotationHeight*viewerPageHeight;
					   				annotationWidth=annotationWidth*viewerPageWidth;
					   				float pdfSignatureHeight = annotationHeight * pdfHeight / viewerPageHeight;
					   				float pdfSignatureWidth = annotationWidth * pdfWidth / viewerPageWidth;
					   				float ratiooo =  pdfHeight / viewerPageHeight;
					   				byte[] imageByte=annotationsBO.convertTextToImage(texttt,pdfSignatureHeight,pdfSignatureWidth,filePath,ratiooo);
					   				
					   				BufferedImage image = null;
					   				ByteArrayInputStream bis = new ByteArrayInputStream(imageByte);
					   				image = ImageIO.read(bis);
					   				bis.close();
					   				// write the image to a file
					   				tmpfile = TmpFile.createNew("image.png", "image.png", true);
					   				ImageIO.write(image, "png", tmpfile.getFileObject());
					   				File barcodeImgFile=tmpfile.getFileObject();
					   				/*daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx*/
					   				PdfContentByte over;
									Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
									float x = 0f, y = 0f;
									over = stamp.getOverContent(i);
									float viewerSignatureY = Float.valueOf(annotation.getY());
									viewerSignatureY=viewerSignatureY*viewerPageHeight;
									
									float pdfSignatureY = (viewerSignatureY + annotationHeight) * pdfHeight / viewerPageHeight;
									float viewerSignatureX = Float.valueOf(annotation.getX());
									viewerSignatureX=viewerSignatureX*viewerPageWidth;
									
									float pdfSignatureX = viewerSignatureX * pdfWidth / viewerPageWidth;
									x = pdfSignatureX;
									// Since the Y ordinate coming from IPAD starts at the upper left position, while lly is used in iTextPDF (pdfSignatureY - pdfSignatureHeight).
									// Since coordinate system of the viewer starts from the top left, while iTextPDF coordinate system starts from the lower left.
									y = pdfHeight - pdfSignatureY;
									img.setAbsolutePosition(x, y);
									System.out.println("Addign imageeeee: "+i);
									over.addImage(img);
					   			}
				   			
				   	        }//for loop All annotations of one page
				   	        it.remove(); // avoids a ConcurrentModificationException
				        }//end while
						
				        stamp.close();
				    	reader.close();
				    	reader = null;
				    	stamp = null;
				//	}	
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
				//if(annotHashSize == 0|| newPdfFile == null)
			//		attachmentURL = filePath;
					attachmentURL = pdfFile.getAbsolutePath();
				//else
				//	attachmentURL = filePath1 + newPdfFile.getName();
					fileRealName=pdfFile.getName();
				System.out.println("FINAL ATTACHMENT: " + attachmentURL);
//				mailer.addFile(filePath, fileRealName, "");
		        mailer.addFile(attachmentURL, newFilename, "");
		      }//for on attachment ids
		    }
		    mailer.setText(this.body);
		    
			System.out.println("Sending email from " + this.from + "to " + this.to + " with subject " + this.subject);

			mailer.sendMail();
		    
		  }
  
  public static void sendMailForTransfer(String data)
    throws Exception
  {
	  CTSMailTask mailTask = new CTSMailTask(data, "Transfer");
	  CTSService.mailExecutor.submit(mailTask);
	  
//	  CTSSMSTask smsTask = new CTSSMSTask(data, "Transfer");
//	  CTSService.smsExecutor.submit(smsTask);
  }
  
	public static void sendMailForTransferWorkflow(String data,String type) throws Exception {
		CTSMailTask mailTask = new CTSMailTask(data, "WorkFlow",type);
		CTSService.mailExecutor.submit(mailTask);

//			  CTSSMSTask smsTask = new CTSSMSTask(data, "Transfer");
//			  CTSService.smsExecutor.submit(smsTask);
	}
  
  public static void sendMailForDelegation(String data)
		  throws Exception
  {
	  CTSMailTask mailTask = new CTSMailTask(data, "Delegation");
	  CTSService.mailExecutor.submit(mailTask);
	  
	  CTSSMSTask smsTask = new CTSSMSTask(data, "Delegation");
	  CTSService.smsExecutor.submit(smsTask);
  }
  
  public static void sendMailForApproveDocument(String data)
		  throws Exception
  {
	  CTSMailTask mailTask = new CTSMailTask(data, "ApproveDocument");
	  CTSService.mailExecutor.submit(mailTask);
	  
	  /*CTSSMSTask smsTask = new CTSSMSTask(data, "Delegation");
	  CTSService.smsExecutor.submit(smsTask);*/
  }
  
  public static void sendMailForComplete(String transferId)
    throws Exception
  {
    /*String toEmail = "";
    String toContact = "";
    String refereneceNumber = "";
    String subjectCorr = "";
    String dateRegistered = "";
    String priorityText = "";
    String privacyText = "";
    String sendingOrg = "";
    String receivingOrg = "";
    String body = "";
    Transfer firstTransfer = Transfer.getFirstTransfer(transferId);
    
    String fromUser = "CTS-notification@ecra.gov.sa";
    
    String recId = firstTransfer.getStringAttribute("TRANSFER_FROM", "");
    if (!recId.equalsIgnoreCase("")) {
      recId = String.valueOf(new UserAPI(recId).getUser().getUserID());
    }
    if (!recId.equalsIgnoreCase(""))
    {
      toContact = new UserAPI(Long.parseLong(recId)).getUser().getUserFirstName();
      toContact = "Dear <b>" + toContact + "</b>,";
      if (CTSUtilities.checkServiceEmail(recId)) {
        toEmail = new UserAPI(Long.parseLong(recId)).getUser().getUserEMail();
      }
    }
    String docId = firstTransfer.getFolderID();
    Correspondence corr = new Correspondence(docId);
    refereneceNumber = corr.getStringAttribute("REFERENCE_NUMBER");
    subjectCorr = corr.getStringAttribute("LABEL");
    dateRegistered = corr.getStringAttribute("REGISTERED_DATE");
    priorityText = TransferPriority.getPriorityNameById(corr.getStringAttribute("PRIORITY"));
    privacyText = FolderPrivacy.getPrivacyNameById(corr.getStringAttribute("PRIVACY"));
    sendingOrg = corr.getStringAttribute("SOURCE_NAME");
    receivingOrg = corr.getStringAttribute("TARGET_NAME");
    
    body = " <head>    <title></title> </head><body>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00295b' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" + 
    toContact + 
      "                    </td>" + 
      "                </tr>" + 
      "                <tr>" + 
      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" + 
      "                        A  correspondence has been completed. Kindly refer to the below" + 
      "                        table for information about the  correspondence." + 
      "                        <br />" + 
      "                    </td>" + 
      "                </tr>" +
      "                <tr>" + 
      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; font-size: 14px' >" + 
      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
      "                                    <td style= 'background-color: #00295b;' >" + 
      "                                        Mail Ref #" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
      "                                        Sending Entity" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
      "                                        Receiving Entity" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
      "                                        Subject" + 
      "                                    </td>" + 
      "                                   " + 
      "                                    <td style= 'background-color: #00295b;' >" + 
      "                                        Date Registered" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t <td style= 'background-color: #00295b;' >" + 
      "                                        Priority" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
      "                                      Privacy State                        " + 
      "\t\t\t\t\t\t\t\t\t  </td>" + 
      "                                    <td>" + 
      "                                        &nbsp" + 
      "                                    </td>" + 
      "                               </tr>" + 
      "                            </thead>" + 
      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
      "                                <tr>" + 
      "                                    <td colspan= '3' >" + 
      "                                    </td>" + 
      "                                </tr>" + 
      "\t\t\t\t\t\t\t\t<tr>" + 
      "\t\t\t\t\t\t\t\t     <td>" + 
      refereneceNumber + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td>" + 
      sendingOrg + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t <td>" + 
      receivingOrg + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td>" + 
      subjectCorr + 
      "                                    </td>" + 
      "                                    <td>" + 
      dateRegistered + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t <td>" + 
      priorityText + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td>" + 
      privacyText + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t<td>" + 
      "                                        &nbsp" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t</tr>" + 
      "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
      "                            </tbody>" + 
      "                        </table>" + 
      "                    </td>" + 
      "                </tr>" + 
      "                <tr>" + 
      "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
      "                        Regards,<br />" + 
      "                        <br />" + 
      "                        <b>LEB Office Correspondence Management System</b><br />" + 
      "                    </td>" + 
      "                </tr>" + 
      "            </table>" + 
      "        </div>" + 
      "    </div>" + 
      "\t</body>" + 
      "</html>";
    
    String value = "CMS - Correspondence No. " + refereneceNumber + " â€“ Complete ";
    byte[] ptext = value.getBytes();
    String subjectMail = new String(ptext, "UTF-8");
    ArrayList<ESURI> att = new ArrayList();
    if (!toEmail.equalsIgnoreCase(""))
    {
      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
      ctsMail.send();
    }*/
  }
  
  public static void sendMailforOverdue(String transferId)
    throws Exception
  {
    /*String toEmail = "";
    String toContact = "";
    String refereneceNumber = "";
    String subjectCorr = "";
    String dateRegistered = "";
    String priorityText = "";
    String privacyText = "";
    String sendingOrg = "";
    String receivingOrg = "";
    String body = "";
    String dueDate = "";
    Transfer transfer = new Transfer(transferId);
    String fromUser = "CTS-notification@ecra.gov.sa";
    
    String recId = transfer.getStringAttribute("TRANSFER_TO", "");
    if (!recId.equalsIgnoreCase("")) {
      recId = String.valueOf(new UserAPI(recId).getUser().getUserID());
    }
    String depId = transfer.getStringAttribute("TRANSFER_TO_DEPT", "");
    if (!depId.equalsIgnoreCase("")) {
      depId = String.valueOf(new RoleAPI(recId).getRole().getRoleID());
    }
    if (!recId.equalsIgnoreCase(""))
    {
      toContact = new UserAPI(Long.parseLong(recId)).getUser().getUserFirstName();
      toContact = "Dear <b>" + toContact + "</b>,";
      if (CTSUtilities.checkServiceEmail(recId)) {
        toEmail = new UserAPI(Long.parseLong(recId)).getUser().getUserEMail();
      }
    }
    else if (!depId.equalsIgnoreCase(""))
    {
      List<String> list = CTSTransferEntity.getStructReceiversForStructure(depId);
      String roleName = new RoleAPI(Long.parseLong(depId)).getRole().getRoleName();
      List<Object> listTo = new ArrayList();
      for (String user : list) {
        if (CTSUtilities.checkServiceEmail(user))
        {
          String email = new UserAPI(Long.parseLong(user)).getUser().getUserEMail();
          listTo.add(email);
        }
      }
      if (!listTo.isEmpty()) {
        toEmail = StringUtils.join(listTo, ";");
      }
      toContact = "Dear <b>" + roleName + "</b> Users,";
    }
    String docId = transfer.getFolderID();
    Correspondence corr = new Correspondence(docId);
    refereneceNumber = corr.getStringAttribute("REFERENCE_NUMBER");
    subjectCorr = corr.getStringAttribute("LABEL");
    dateRegistered = corr.getStringAttribute("REGISTERED_DATE");
    priorityText = TransferPriority.getPriorityNameById(corr.getStringAttribute("PRIORITY"));
    privacyText = FolderPrivacy.getPrivacyNameById(corr.getStringAttribute("PRIVACY"));
    sendingOrg = corr.getStringAttribute("SOURCE_NAME");
    receivingOrg = corr.getStringAttribute("TARGET_NAME");
    
    dueDate = transfer.getStringAttribute("DUEDATE", "");
    
    body = "<head>  <title></title>\t</head>\t<body>\t    <div style='width: 100%; text-align: center; font-family: Arial; font-size: 12px;'>\t<div style='width: 700px; text-align: left; border: solid 1px #00295b'>\t            <table border='0' cellspacing='0' cellpadding='0' style='width: 100%; font-family: Calibri; font-size: 14px'>\t\t\t\t<tr>\t\t\t\t<td>\t                </td>\t\t\t\t\t</tr>\t                <tr>\t                    <td style='padding: 10px 10px 10px 10px; text-align: justify;'>" + 
    












      toContact + 
      "\t                    </td>" + 
      "\t                </tr>" + 
      "\t                <tr>" + 
      "\t                    <td style='padding: 10px 10px 10px 10px; text-align: justify;'>" + 
      "                       Reminder: this correspondence is overdue" + 
      "                        <br />" + 
      "\t\t                    </td>" + 
      "\t\t                </tr>" + 
      "\t\t\t\t\t<tr>" + 
      "\t\t\t\t<td style='padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold'>" + 
      "\t                        For issues accessing the application contact 1234 or itsupport@qcb.org.qa" + 
      "                 </td>" + 
      "\t\t\t\t\t\t</tr>" + 
      "\t                <tr>" + 
      "                    <td style='padding: 10px 10px 10px 10px; text-align: center;'>" + 
      "                        <table border='0' style='border: solid 1px #d70d57; width: 100%; font-family: Calibri; font-size: 14px'>" + 
      "                            <thead style='background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;'>" + 
      "                                <tr style='background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;''>" + 
      "                                    <td style='background-color: #00295b;'>" + 
      "                                        Mail Ref #" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t   <td style='background-color: #00295b;'>" + 
      "\t                                        Sending Entity" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t<td style='background-color: #00295b;'>" + 
      "                                 Receiving Entity" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t<td style='background-color: #00295b;'>" + 
      "                                 Subject" + 
      "                                    </td>" + 
      "                                 <td style='background-color: #00295b;'>" + 
      "                                  Date Registered" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t <td style='background-color: #00295b;'>" + 
      "                                 Priority" + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t<td style='background-color: #00295b;'>" + 
      "                               Privacy State" + 
      "\t\t\t\t\t\t\t\t\t  </td>" + 
      "\t\t\t\t\t\t\t\t\t<td style='background-color: #00295b;''>" + 
      "                               Due Date" + 
      "\t\t\t\t\t\t\t\t\t  </td>" + 
      "                                 <td>" + 
      "                                  &nbsp" + 
      "                           </td>" + 
      "                    </tr>" + 
      "             </thead>" + 
      "          <tbody style='background-color: #efefef; line-height: 30px;'>" + 
      "           <tr>" + 
      "\t                                    <td colspan='3'>" + 
      "                                    </td>" + 
      "                                </tr>" + 
      "\t\t\t\t\t\t\t<tr>" + 
      "\t\t\t\t\t\t     <td>" + 
      refereneceNumber + 
      "                      </td>" + 
      "\t\t\t\t\t<td>" + 
      sendingOrg + 
      "              </td>" + 
      "\t\t <td>" + 
      receivingOrg + 
      "                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t\t<td>" + 
      subjectCorr + 
      "\t                                    </td>" + 
      "\t                                    <td>" + 
      dateRegistered + 
      "\t                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t\t <td>" + 
      priorityText + 
      "\t                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t\t<td>" + 
      privacyText + 
      "\t                                    </td>" + 
      "\t                                    <td>" + 
      dueDate + 
      "\t                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t\t<td>" + 
      "\t                                        &nbsp" + 
      "\t                                    </td>" + 
      "\t\t\t\t\t\t\t\t\t</tr>" + 
      "\t                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
      "\t\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
      "\t                            </tbody>" + 
      "\t                        </table>" + 
      "\t                    </td>" + 
      "\t                </tr>" + 
      "\t                <tr>" + 
      "\t                    <td style='padding: 10px 10px 20px 10px; text-align: justify;'>" + 
      "\t                        Regards,<br />" + 
      "\t                        <br />" + 
      "\t                        <b>LEB Office Correspondence Management System</b><br />" + 
      "\t                    </td>" + 
      "\t                </tr>" + 
      "\t            </table>" + 
      "\t        </div>" + 
      "\t    </div>" + 
      "\t</body>" + 
      "\t</html> ";
    
    String value = "CMS - Correspondence No. " + refereneceNumber + " Reminder ";
    byte[] ptext = value.getBytes();
    String subjectMail = new String(ptext, "UTF-8");
    ArrayList<ESURI> att = new ArrayList();
    if (!toEmail.equalsIgnoreCase(""))
    {
      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
      ctsMail.send();
    }*/
  }
  
  
  
  
  
  
  public static void sendMailReminder(org.json.JSONObject json) throws Exception {
	  System.out.print("sending email start");
	    String toEmail = json.getString("email");
	    String subject = "تذكير: للمعاملة رقم " + json.getString("referenceNumber");

	    String body = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\r\n"
	            + "<html xmlns=\"http://www.w3.org/1999/xhtml\" lang=\"ar\">\r\n"
	            + "<head>\r\n"
	            + "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=utf-8\">\r\n"
	            + "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\r\n"
	            + "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\r\n"
	            + "    <title>Takamol Dynamics Notifications</title>\r\n"
	            + "</head>\r\n"
	            + "<style>\r\n"
	            + "    body { font-family: Arial, Helvetica, sans-serif; font-size: 12px; text-align: right; direction: rtl; }\r\n"
	            + "</style>\r\n"
	            + "<body style=\"padding: 0; margin: 0 !important;\" dir=\"rtl\">\r\n"

				+ "    <table style=\"width: 600px; margin: 0 auto; border: 1px solid #2d2e80; padding: 12px;\">\r\n"
				+ "        <tr>\r\n" + "            <td>\r\n" + "\r\n"
				+ "                <table style=\"margin: 0;width: 600px; height: 73px; border-collapse: collapse;\">\r\n"
				+ "                    <tr>\r\n"
				+ "                        <th style=\"background-color: #2d2e80; width: 60%; padding: 12px 40px 10px 0; font-size: 16px; color: #f3ce5f; font-weight: 600; text-align: right;\">\r\n"
				+ "                            إشعارات الطلبات\r\n" + "                        </th>\r\n"
				+ "                        <td style=\"background-color: #2d2e80; padding: 12px 0 10px 40px; text-align: left;\">\r\n"
				+ "                            <img src= "
				+ "\"data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAFoAAABaCAYAAAA4qEECAAAAAXNSR0IArs4c6QAAAARnQU1BAACxjwv8YQUAAAAJcEhZcwAADsMAAA7DAcdvqGQAAAeXSURBVHhe7ZppjBRFGIbZ4ZRD4hUUBU/ECGIARQwBlETwAuVMkETjEQXRhMMf+geDURD8oUbClSCGVWKiEZEjMdxeRAQ5orLEgKLEuCgoIDfs+rw11ZMB5qiZnWEH9nuSd7+vjq7u/qq6u6p26hmGYRiGYRiGYRiGYRiGYRiGYRiGYRiGYRiGYRhGFqqqqhZXA/YI5lKfXRQ4xzF/rg2Yhj67pIh5Wwya6U9ZWVljbr6+yykeDbzV/ZTF3dKimIEueXgCnmMQdPXJolJnA02Qn8C8TaCX4d8Xzy0edTLQBPcuzHRea7r/lqiD8tNB/Rid0ULCb4rKUHOfbu6r1Q5cxCouwoHfymcXBdqv8ufZiGnks1NCnU5ot68vZuNm/IBSp4sq+mM2oytx//XpE75aRurUiFaAMB8xki9TGvsFZiz2uNLpoNzhk+qUGDF2sSM76ENfZwJNYJpgygnMjT69Aw2LxWIHlc4E9Rw+qU6pop0qJch2ttZg9JTUq4OyWaoj8Pei631RVjhE7+RGXg18umGU56vVDtxISQSatILyosoFdQ6g3r74rFG0yT03s4rHS1933ezlPKKVriAJ8hWEtriN4znpoa39mEps9Agn4Fx6lNXWJswd6JjyffuP4s4hrz6+8p/iWspVfjap7UDr0fsaN+P0ynMILUcv0NYul+NJF2iyb8V8SbqF0pTruEUqQpotbEc/oHWB7+om6BXcpuhH2p2p07rC2kKB5qIc+ClfHRQ1omxLvFYY1P8dtfZNOEinfHXgD1V+JjjmJNqF+vnD0kKd1ih4KplMSc06uPDtaGsK/YLcFIwRdBXmHfnZ4JiTSBtOqeTmv7QXQ5r2LSZ4DynvnIKLznlE47f3RadAURllg9BRX28PJrEjSDrdiNbqTQuUVOqFXkZu8SLwd6IL/OFnQFneI7pocCEFC7SgWMvgSl/vEOroi9IGOgSO6YYO+uOPY9x3JRWUnx+vjkzweOsDFn14tBrTAqTG0O53mJ+8r+3Wa+QXmuBA03t6fLvI+qzzAoKrzlsXT7n7POVDWyhyCXRPzDfYlQS8Wzz3vKHoU7SgQBNYLShepfcbI73D+rsCI5jQEX0DulMOI3oP5g35BUAjSQuRiIK8d/PA/dutmIQGeoD/UIh5rKK0HA6GY10nnQ6dpq/2jnjK8ZLPy5eLUE7Hcz7d123xlKMTeem+Q4l9a+7pJCb4lRP0YePEqzG9sWq4M4He7AoywOsmsQSHfRw6ifQKrEawOvhBdDVaiJZQ5vZ1Kf8P85f8FLRVPepoid2D61ivTM71J/mtyNciZBzSUj0EjeShaHzS+dXGHDQfJV+HOmQU9UYpQb2lnP8B+QWDG9lFw5o7aqGgdX5WFGgdkwnq/I3aoVlIq7ggqHsUJUYh/jRfVCNoR8t7zaUzQh3NpZ/2pw8i9NURLTg0MvXIBOOurLp6rf74rGS02dOfUfI89hmqaPGyF+nfRGlFXSn5Ol4jX5tDecPxFZi+aCr+EZeZAsp0H0swH8Rzwgh6ddCBxwiGNrr3Ytug5A9YSjjme+p1xlXntMdvh+1DOnrXbyXvW+xOrAsax2hWoyVwyHXtj44TtN0c9SKvGzZ0AAm9qtZy3AZ0iGP1atLW7b3oClWI8OVrfF23Q1hQCMA2TuDA7+Kz00I1La2jZa12xtw2ZV0mtOf1T8yIScQv28+uHqHHo3d5BX7WvV4DNIqRfkPnwJ+H2uCe8oiTbkL+cHTA1zuBedgX5w3ttEIzT9NE2j6jw8m/nfy0G0M1hbYbcI5xWP0epLDQaH0afxO5nSuBqxnDp2g8GoMmowqU+Grj66NRk3mxg3aaoX5oJKr0fk/aPuOJJF8dPdonC47uh/ZXoZz2RII+hoKG9ZGajh7jVZD1OC7oK8wg5prp5sQ5wzXcgllEm26HjbQWQgOQZgLl5G8lbzj+xVziDK5BP/Vah68nbAS+fmrwG+nZ6Dh1teH/JNKKVHNvtdeMspXYFVgNlu74Osc20u9j9bH8HDuC8/2BDSL460yjh9HjuIM5kTaX9AXWq0GjXNI8WK+XCvQsF9WH+gULcho0K1iKtIB6j/Mm7gd/CGYg1/EPVlus2q9ZSFoLr0H4YirSoNE2qdppg9ZTPg3bkiBrQTUX6f+afcmfgIIHZzK5TIMcBG8B6oF7HRd9D1YbTAOR/ud2E3kdKJ+BzfjrnwKh7c1rkf7bouldtGehkan9mIlch1Z6mgZuRB2oc1gWCb1np3O9Gqk/oyn4n2A1WNQxmlfPJ28JdrI6CZsXOQc6gpPrX/+rsVqKfoZWIM2Jz8ovdxhtmjJ+iHajTSi5Y7VqnI30s1z9d1xz4vFII38niqj2HSGSF0BHvVV59JOvGt1X3oEuAfSR1Qjehy7xfsQM9BbqTpBvxl6ItMhSZygdBEFezvFD6NT7SY7GX+YHktrpqk5UvRDOtUDrtyEKop6oPdz0WNzBSFsEr5PW0llL6fWUa+4+BnUk/2OsRvMwpA2jNUgsQNHofRdpC1gs5piD6Fc0kvTdaAv+FKQgT0D6Sdm5PFANwzAMwzAMwzAMwzAMwzAMwzAMwzAMwzAMwzCMfKhX739Zk/jIW/em8gAAAABJRU5ErkJggg==\""
				+ " alt=\"Takamol Logo\" height=\"40\" style=\"height: 40px; width: auto;\">\r\n"
				+ "                        </td>\r\n" + "                    </tr>\r\n" + "\r\n"
				+ "                </table>\r\n" + "                <br>\r\n" + "                <br>\r\n"


	            // JSON DATA TABLE
	          
				
				+ "                <table style=\"width: 100%; text-align: right; font-size: 13px;\">\r\n"
				+ "                <table style=\"text-align: right; width: 100%;border: 1px solid #dddddd; background-color: #f8f8f8; \">\r\n"
				+ "                    <tr>\r\n"
				+ "                        <th style=\"width: 20%; padding: 10px 10px 10px 5px; text-align: right;color: #5a5cff; font-size: 14px;\">الموضوع:</th>\r\n"
				+ "                        <td colspan=\"3\" style=\"padding:10px 10px 10px 5px; text-align: right;font-size: 14px;\">"
				+ json.getString("label") + "</td>\r\n" + "                    </tr>\r\n"
				+ "                </table>\r\n" + "\r\n"
				+ "                <table style=\"width: 600px !important; \">\r\n" + "                \r\n"
				+ "                    <tr>\r\n" + "                        <td>\r\n"
				+ "                            <table style=\"text-align: right; width: 100%;\">\r\n"
				+ "                                <tr style=\"vertical-align: top; \">\r\n"
				+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">من <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
				+ "                                    <td colspan=\"3\"  style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
				+ json.getString("from_name") + " (" + json.getString("from_name_dept") + ") </td>\r\n" + "                                </tr>\r\n"
				+ "                                <tr style=\"vertical-align: top; \">\r\n"
				+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">إلى <br><span style=\"font-size: 10px;color:#aaa\"></span></th>\r\n"
				+ "                                    <td colspan=\"3\" style=\"padding: 10px 5px 5px 5px; text-align: right;\">"
				+ json.getString("to_name") + " (" + json.getString("to_name_dept") + ")</td>\r\n"
				+ "                                </tr>\r\n" + "                            </table>\r\n"
				+ "                            <br>\r\n" + "\r\n"
				+ "                            <table style=\"text-align: right; width: 100%; \">\r\n"
				+ "                                <tr style=\"vertical-align: top; \">\r\n"
				+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">رقم الطلب</th>\r\n"
				+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
				+ json.getString("referenceNumber") + "</td>\r\n" + "\r\n"
				+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">تاريخ استحقاق الاحالة </th>\r\n"
				+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"+json.getString("TRANSFER_DUEDATE")+"</td>\r\n"
				+ "                                </tr>\r\n"
				+ "                                <tr style=\"vertical-align: top; \">\r\n"
				+ "                                    <th style=\"width: 20%; color: #2d2e80; padding: 10px 5px 5px 10px; text-align: right;\">تاريخ استحقاق المعاملة </th>\r\n"
				+ "                                    <td style=\"width: 30%; padding: 10px 5px 5px 5px; text-align: right;\">"
				+ json.getString("FOLDER_DUEDATE") + "</td>\r\n" + "\r\n"
				+ "                                </tr>\r\n" + "                            </table>\r\n"
				+ "\r\n" + "                            <br>\r\n" + "                            <br>\r\n"
				+ "\r\n"
				
				
				
				
				
				
				

				+ "            <table style='width:100%; text-align:right; border-collapse:collapse;'>\r\n"
				+ "                <tr>\r\n"
				+ "                    <td colspan='2' style='border-top:1px solid #ddd; width:100%; padding-top:15px;'></td>\r\n"
				+ "                </tr>\r\n"
				+ "                <tr style='vertical-align:top;'>\r\n"
				+ "                    <td style='padding:10px 5px 5px 10px;'>\r\n"
				+ "                        للوصول إلى النظام الرجاء الضغط على التالي:\r\n"
				+ "                        <a href='https://dms.takamol.sa/' "
				+ "                           style='color:#2d2e80; text-decoration:underline; font-size:12px;'>\r\n"
				+ "                            الدخول إلى النظام\r\n"
				+ "                        </a>\r\n"
				+ "                    </td>\r\n"
				+ "                </tr>\r\n"
				+ "            </table>\r\n"
		
				+ "            <br/>\r\n"
		
				+ "            <table style='width:100%;'>\r\n"
				+ "                <tr>\r\n"
				+ "                    <td style='padding:10px 5px 5px 10px; text-align:right;'>\r\n"
				+ "                            <img src= "
				+ "\"data:image/png;base64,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\""
				+ "                             alt=\"Footer Logo\" height='40' style='height:40px; width:auto;'>\r\n"
				+ "                    </td>\r\n"
				+ "                </tr>\r\n"
				+ "            </table>\r\n"
				+ "<br><br>\r\n"
				+ "<table style='width:100%; border-collapse:collapse; margin-top:20px;'>\r\n"
				+ "    <tr>\r\n"
				+ "        <td style='background-color:#2d2e80; padding:15px; text-align:center; "
				+ "                   color:#ffffff; font-size:12px;'>\r\n"					
				+ "        </td>\r\n"
				+ "    </tr>\r\n"
				+ "</table>\r\n"
		
				+ "        </td></tr>\r\n"
				+ "    </table>\r\n"
		
				+ "</body>\r\n"
				+ "</html>";

	    
	    
	    

	    CTSMail ctsMail = new CTSMail("cms@takamol.sa", toEmail, "", subject, body, new ArrayList<>());
	//    CTSMail ctsMail = new CTSMail("cms@takamol.sa", "M.Bayssari-c@takamol.sa", "", subject, body, new ArrayList<>());
	    ctsMail.send();
	    System.out.print("sending email finish");
	}

  
  
  public static void sendMailToManagerWhenClose(org.json.JSONObject mngInfo ) throws Exception {
		try {
			  String toEmail = mngInfo.getString("email");
			    String body = "";
			    
			    String fromUser = "ctsstgadmin@momra.gov.sa";
			    
			    
			    body = " <html>\r\n" + 
			    		"<head><title></title></head>\r\n" + 
			    		"<body dir='rtl'>\r\n" + 
			    		"<div style='width: 100%; text-align: center; font-family: Arial; font-size: 12px;'>\r\n" + 
			    		"    <div style='width: 700px; text-align: left; border: solid 1px #00295b'>\r\n" + 
			    		"        <table border='0' cellspacing='0' cellpadding='0' style='width: 100%; font-family: Calibri;font-size: 14px'>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td></td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 10px 10px 10px 10px; text-align: justify;'></td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold'> Ø§Ù„Ø³ÙŠØ¯ / "+mngInfo.getString("manager_name")+" " + 
			    		"                </td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold'> Ù…Ø¯ÙŠØ± Ù‚Ø³Ù… / "+mngInfo.getString("description")+" " + 
			    		"                </td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <td style='padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold'>ØªÙ… Ø¥ØºÙ„Ø§Ù‚ Ø§Ù„Ù…Ø¹Ø§Ù…Ù„Ø© Ø§Ø¯Ù†Ø§Ù‡Ø§ Ø¨Ù†Ø¬Ø§Ø­ \r\n" + 
			    		"            </td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 10px 10px 10px 10px; text-align: center;'>\r\n" + 
			    		"                    <table border='0'\r\n" + 
			    		"                           style='border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px'>\r\n" + 
			    		"                        <thead style='background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;'>\r\n" + 
			    		"                        <tr style='background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;'>\r\n" + 
			    		"                            <td style='background-color: #00295b;'> رقم المعاملة</td>\r\n" + 
			    		"                            <td style='background-color: #00295b;'> وصف المعاملة</td>\r\n" + 
			    		"                            <td style='background-color: #00295b;'> اسم الموظف</td>\r\n" + 
			    		"                        </tr>\r\n" + 
			    		"                        </thead>\r\n" + 
			    		"                        <tbody style='background-color: #efefef; line-height: 30px;'>\r\n" + 
			    		"                        <tr>\r\n" + 
			    		"                            <td colspan='3'></td>\r\n" + 
			    		"                        </tr>\r\n" + 
			    		"                        <tr>\r\n" + 
			    		"                            <td>"+mngInfo.getString("reference_number")+"</td>\r\n" + 
			    		"                            <td>"+mngInfo.getString("label")+"</td>\r\n" + 
			    		"                            <td>"+mngInfo.getString("employee_name")+"</td>\r\n" + 
			    		"                        </tr>\r\n" + 
			    		"                        </tbody>\r\n" + 
			    		"                    </table>\r\n" + 
			    		"                </td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 10px ; text-align: center;'> شاكرين لكم حسن تعاونكم</td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 1px 1px 2px 10px; text-align: left;'> منصة المعاملات الالكترونية الموحده</td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"            <tr>\r\n" + 
			    		"                <td style='padding: 1px 1px 20px 50px; text-align: left;'> (بلدى - راسل)</td>\r\n" + 
			    		"            </tr>\r\n" + 
			    		"        </table>\r\n" + 
			    		"    </div>\r\n" + 
			    		"</div>\r\n" + 
			    		"</body>\r\n" + 
			    		"</html>" ;
			    
			    String value = "CMS - Correspondence No. Complete ";
			    byte[] ptext = value.getBytes();
			    String subjectMail = new String(ptext, "UTF-8");
			    ArrayList<ESURI> att = new ArrayList();
			    if (!toEmail.equalsIgnoreCase(""))
			    {
			      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
			      ctsMail.send();
			    }
		} catch (Exception e) {
			e.printStackTrace();
		}
  	}
  
  public static void sendEsclationMailToEmployee(org.json.JSONObject jEsclationInfo) throws Exception {

	    String toEmail = jEsclationInfo.getString("employeeEmail");
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    if(jEsclationInfo.getString("action").equalsIgnoreCase("AFTER")){
	    	
		    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00295b' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
		  	      "                    </td>" + 
		  	      "                </tr>" + 
		  	      "\t\t\t\t<tr>" + 
		  	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        السيد /  " + 
		  	      jEsclationInfo.getString("managerName")  +
		  	      "                    </td>" + 
		  	      "\t\t\t\t</tr>" +
		  	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        يرجى العلم بأن المعاملة المذكوره فى الجدول أدناه قد انتهى الزمن المخصص لها منذ " +
		  	      "(" + jEsclationInfo.getString("days")  + ")" +
		  	      " يوم فى تاريخ " + 
		  	      jEsclationInfo.getString("dueDate") + "  لذا يرجى الدخول إلى النظام وإتخاذ إجراء عليها علماً بأن المعاملة سيتم تصعيدها حسب الأصول إلى المعنيين فيها  " +
		  	      "                    </td>" + 
		  	      "\t\t\t\t</tr>" +
		  	      "                <tr>" + 
		  	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
		  	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
		  	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
		  	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
		  	      "                                    <td style= 'background-color: #00295b;' >" + 
		  	      "                                        رقم المعاملة" + 
		  	      "                                    </td>" + 
		  	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
		  	      "                                        تاريخ المعاملة" + 
		  	      "                                    </td>" + 
		  	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
		  	      "                                        وصف المعاملة" + 
		  	      "                                    </td>" + 
		  	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
		  	      "                                        اسم الموظف" + 
		  	      "                                    </td>" + 
		  	      "                               </tr>" + 
		  	      "                            </thead>" + 
		  	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
		  	      "                                <tr>" + 
		  	      "                                    <td colspan= '3' >" + 
		  	      "                                    </td>" + 
		  	      "                                </tr>" ;
		    
	    }else{
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00295b' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        السيد /  " + 
	      jEsclationInfo.getString("managerName")  +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        يرجى العلم بأن المعاملة المذكوره فى الجدول أدناه ينتهى مدة العمل عليها فى تاريخ " +
	      (String) jEsclationInfo.get("dueDate") + "   .الرجاء الدخول إلى النظام وإتخاذ الإجراء المناسب " +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        رقم المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        تاريخ المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        وصف المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        اسم الموظف" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    }
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>\t\t\t\t\t\t\t\t <td>" + 
	    			jEsclationInfo.getString("refNum") + 
	    			"</td> \t\t\t\t\t\t\t\t\t <td>" + 
	    			jEsclationInfo.getString("dueDate") + 
	    			"</td> \t\t\t\t\t\t\t\t <td>" + 
	    			jEsclationInfo.getString("label") + 
	    			"</td> \t\t\t\t\t\t\t\t\t <td>" +
	    			jEsclationInfo.getString("employeeName") + 
	    			" </td>\t\t\t\t\t\t\t\t</tr>"  ;
	     
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" + 
	      " <td style= 'padding: 10px ; text-align: center;' >                       شاكرين لكم حسن تعاونكم</td>                </tr>  " +
	      " <tr>  <td style= 'padding: 1px 1px 2px 10px; text-align: left;' >  منصة المعاملات الالكترونية الموحده </td>    </tr>      " +
	      " <tr><td style= 'padding: 1px 1px 20px 50px; text-align: left;' >  (بلدى - راسل) </td>  </tr>   " +
	      " </table> </div>    </div>	</body></html> ";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}
  
  public static void sendEsclationMailToManager(org.json.JSONObject jEsclationInfo) throws Exception {

	    String toEmail = jEsclationInfo.getString("managerEmail");
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00295b' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        السيد /  " + 
	      jEsclationInfo.getString("managerName")  +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مرسل بيانات المعاملة المطلوب الانتهاء منها " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        رقم المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        تاريخ المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        وصف المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        اسم الموظف" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>\t\t\t\t\t\t\t\t <td>" + 
	    			jEsclationInfo.getString("refNum") + 
	    			"</td> \t\t\t\t\t\t\t\t\t <td>" + 
	    			(Date)jEsclationInfo.get("transferDate") + 
	    			"</td> \t\t\t\t\t\t\t\t <td>" + 
	    			 jEsclationInfo.getString("label") + 
	    			"</td> \t\t\t\t\t\t\t\t\t <td>" +
	    			jEsclationInfo.getString("employeeName") + 
	    			" </td>\t\t\t\t\t\t\t\t</tr>"  ;
	     
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
	      "                        تحياتى,<br />" + 
	      "                        <br />" + 
	      "                        <b>قسم الدعم الفنى اتصالات ادارى</b><br />" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "            </table>" + 
	      "        </div>" + 
	      "    </div>" + 
	      "\t</body>" + 
	      "</html>";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}
  
  public static void sendMailToEmployee(org.json.JSONObject jEmpInfo , org.json.JSONArray jArray) throws Exception {

	    String toEmail = jEmpInfo.getString("email");
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00AE8D' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        السيد /  " + 
	      jEmpInfo.getString("firstName") + " " + jEmpInfo.getString("lastName") +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مرسل جدول بالمعاملات التى تمت خلال هذا اليوم " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        رقم المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        تاريخ المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        وصف المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        حالة المعاملة" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    for(int i = 0 ; i < jArray.length() ; i++){
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			jArray.getJSONObject(i).getString("transferNo") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			jArray.getJSONObject(i).getString("transferDate") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t <td>" + 
	    			jArray.getJSONObject(i).getString("label") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" ;
	    			body += jArray.getJSONObject(i).getString("type").equals("Closed") ? "مغلق" : "قيد الانجاز" ; 
	    			body += "                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t</tr>"  ;
	    }
	     
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
	      "                        تحياتى,<br />" + 
	      "                        <br />" + 
	      "                        <b>قسم الدعم الفنى اتصالات ادارى</b><br />" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "            </table>" + 
	      "        </div>" + 
	      "    </div>" + 
	      "\t</body>" + 
	      "</html>";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}
  
	public static void sendMailToManagerNotAcceptCorr(org.json.JSONObject correspondenceMailData) throws Exception {

	    String toEmail = correspondenceMailData.getString("email");
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00AE8D' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        السيد /  " + 
	      correspondenceMailData.getString("userFirstName") + " " + correspondenceMailData.getString("userLastName") +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مدير قسم /  " + 
	      correspondenceMailData.getString("transferToDept") +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مرسل جدول بالمعاملات التي لم تستلم خلال هذا اليوم " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        رقم المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        تاريخ المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        وصف المعاملة" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    for(int i = 0 ; i < correspondenceMailData.length() ; i++){
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			correspondenceMailData.getString("referenceNo") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			correspondenceMailData.getString("transferHijriDate") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t <td>" + 
	    			correspondenceMailData.getString("label") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" ;
	    }
	     
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
	      "                        تحياتى,<br />" + 
	      "                        <br />" + 
	      "                        <b>قسم الدعم الفنى اتصالات ادارى</b><br />" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "            </table>" + 
	      "        </div>" + 
	      "    </div>" + 
	      "\t</body>" + 
	      "</html>";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}
  
	public static void sendMailToManager(org.json.JSONObject jDetpInfo , org.json.JSONArray jArray) throws Exception {

	    String toEmail = jDetpInfo.getString("uEmail");
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00AE8D' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        السيد /  " + 
	      jDetpInfo.getString("uFirstName") + " " + jDetpInfo.getString("uLastName") +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مدير قسم /  " + 
	      jDetpInfo.getString("dDescription") +
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مرسل جدول بالمعاملات التى تمت خلال الاسبوع الماضى " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        رقم المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        تاريخ المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        وصف المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        حالة المعاملة" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    for(int i = 0 ; i < jArray.length() ; i++){
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			jArray.getJSONObject(i).getString("transferNo") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			jArray.getJSONObject(i).getString("transferDate") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t <td>" + 
	    			jArray.getJSONObject(i).getString("label") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" ;
	    			body += jArray.getJSONObject(i).getString("type").equals("Closed") ? "مغلق" : "قيد الانجاز" ; 
	    			body += "                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t</tr>"  ;
	    }
	     
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
	      "                        تحياتى,<br />" + 
	      "                        <br />" + 
	      "                        <b>قسم الدعم الفنى اتصالات ادارى</b><br />" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "            </table>" + 
	      "        </div>" + 
	      "    </div>" + 
	      "\t</body>" + 
	      "</html>";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}
	

	public static void sendMailToCyberSecurityForCorrespondence(org.json.JSONObject info ) throws Exception {

	    String toEmail = "CSCompliance@MOMRA.GOV.SA";
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00AE8D' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                       السيد المحترم  / مسئول الامن السيبرانى " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مرسل بيانات المعاملة التى تم تعديل الخصوصيه بها وكذلك بيانات الموظف المسؤل عن التعديل " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        رقم المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        وصف المعاملة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        الخصوصية السابقة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        الخصوصية الحالية" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			info.getString("REFERENCE_NUMBER") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			info.getString("LABEL") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t <td>" ;
	    	     body += info.getString("OLD_PRIVACY").equals("1") ? "عادى" : info.getString("OLD_PRIVACY").equals("2") ? "سرى" : "عالى السرية" ; 
	    	     body += "                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" ;
	    	     body += info.getString("NEW_PRIVACY").equals("1") ? "عادى" : info.getString("OLD_PRIVACY").equals("2") ? "سرى" : "عالى السرية" ; 
	    			body += "                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t</tr>"  ;	
	    			
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" ;
	    
	    
	     body +=  "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        اسم الموظف" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        كود الموظف" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			info.getString("USER_NAME") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			info.getString("USER_CODE") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t</tr>"  ;	
	    			
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" ;
	    
	    body +=  "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
	      "                        تحياتى,<br />" + 
	      "                        <br />" + 
	      "                        <b>قسم الدعم الفنى اتصالات ادارى</b><br />" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "            </table>" + 
	      "        </div>" + 
	      "    </div>" + 
	      "\t</body>" + 
	      "</html>";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}


	public static void sendMailToCyberSecurityForUserPermission(org.json.JSONObject info ) throws Exception {

	    String toEmail = "CSCompliance@MOMRA.GOV.SA";
	    String body = "";
	    
	    String fromUser = "ctsstgadmin@momra.gov.sa";
	    
	    
	    body = " <head>    <title></title> </head><body dir='rtl'>   <div style= 'width: 100%; text-align: center; font-family: Arial; font-size: 12px;' >       <div style= 'width: 700px; text-align: left; border: solid 1px #00AE8D' >            <table border= '0'  cellspacing= '0'  cellpadding= '0' style= 'width: 100%; font-family: Calibri;font-size: 14px' >\t\t\t\t<tr>\t\t\t\t<td>                </td>\t\t\t\t</tr>                <tr>                    <td style= 'padding: 10px 10px 10px 10px; text-align: justify;' >" +  
	      "                    </td>" + 
	      "                </tr>" + 
	      "\t\t\t\t<tr>" + 
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                       السيد المحترم  / مسئول الامن السيبرانى " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "\t\t\t\t<td style= 'padding: 10px 10px 10px 10px; text-align: justify;font-weight:bold' >                        مرسل بيانات الموظف التى تم تعديل صلاحيته وكذلك بيانات الموظف المسؤل عن التعديل " + 
	      "                    </td>" + 
	      "\t\t\t\t</tr>" +
	      "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        اسم الموظف" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        الادارة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        الخصوصية السابقة" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        الخصوصية الحالية" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t\t<td style= 'background-color: #00295b;' >" + 
	      "                                        مدير" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			info.getString("FIRSTNAME") + " " + info.getString("LASTNAME") +  
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			info.getString("ROLE_NAME") + " / " + info.getString("ROLE_DESC") +  
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t <td>" ;
	    	     body += info.getString("OLD_PRIVACY").equals("1") ? "عادى" : info.getString("OLD_PRIVACY").equals("2") ? "سرى" : "عالى السرية" ; 
	    	     body += "                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" ;
	    	     body += info.getString("NEW_PRIVACY").equals("1") ? "عادى" : info.getString("OLD_PRIVACY").equals("2") ? "سرى" : "عالى السرية" ; 
	    		body += "                                    </td>" + 
	    	    		"\t\t\t\t\t\t\t\t\t<td>" ;
		    	     body += info.getString("IS_MANAGER").equals("true") ? "نعم" : "لا" ; 
		    			body += "                                    </td>" + 

	    			"\t\t\t\t\t\t\t\t</tr>"  ;	
	    			
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" ;
	    
	    
	     body +=  "                <tr>" + 
	      "                    <td style= 'padding: 10px 10px 10px 10px; text-align: center;' >" + 
	      "                        <table border= '0'  style= 'border: solid 1px #d70d57; width: 100%; font-family: Calibri; text-align: center; font-size: 14px' >" + 
	      "                            <thead style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                <tr style= 'background-color: #00295b; color: #fff; font-weight: bold; line-height: 30px;' >" + 
	      "                                    <td style= 'background-color: #00295b;' >" + 
	      "                                        اسم الموظف" + 
	      "                                    </td>" + 
	      "\t\t\t\t\t\t\t\t   <td style= 'background-color: #00295b;' >" + 
	      "                                        كود الموظف" + 
	      "                                    </td>" + 
	      "                               </tr>" + 
	      "                            </thead>" + 
	      "                            <tbody style= 'background-color: #efefef; line-height: 30px;' >" + 
	      "                                <tr>" + 
	      "                                    <td colspan= '3' >" + 
	      "                                    </td>" + 
	      "                                </tr>" ;
	    
	    	
	    	
	    	body +=  "\t\t\t\t\t\t\t\t<tr>" + 
	    			"\t\t\t\t\t\t\t\t     <td>" + 
	    			info.getString("USER_NAME") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t\t<td>" + 
	    			info.getString("USER_CODE") + 
	    			"                                    </td>" + 
	    			"\t\t\t\t\t\t\t\t</tr>"  ;	
	    			
	    body += "                                <!-- FOR EACH MAIL RECIPIENT MAIL" + 
	      "\t\t\t\t\t\t\t\t<!-- FOR EACH MAIL RECIPIENT MAIL-->" + 
	      "                            </tbody>" + 
	      "                        </table>" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "                <tr>" ;
	    
	    body +=  "                    <td style= 'padding: 10px 10px 20px 10px; text-align: justify;' >" + 
	      "                        تحياتى,<br />" + 
	      "                        <br />" + 
	      "                        <b>قسم الدعم الفنى اتصالات ادارى</b><br />" + 
	      "                    </td>" + 
	      "                </tr>" + 
	      "            </table>" + 
	      "        </div>" + 
	      "    </div>" + 
	      "\t</body>" + 
	      "</html>";
	    
	    String value = "CMS - Correspondence No. Complete ";
	    byte[] ptext = value.getBytes();
	    String subjectMail = new String(ptext, "UTF-8");
	    ArrayList<ESURI> att = new ArrayList();
	    if (!toEmail.equalsIgnoreCase(""))
	    {
	      CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
	      ctsMail.send();
	    }
	}
	
	
	public static void sendMail(String transferId, boolean overdue) throws Exception
	{
		if(1==2) {
		SimpleHash shRoot = null;
		String toEmail = "";
		String refereneceNumber = "";
		String correspondenceType = "";
		String dateRegistered = "";
		String priority = "";

		String sendingOrg = "";
		String body = "";
		String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		Template mailForTransfertpl = new Template("MailForTransfer",
				new FileReader(new File(url + "apps/ects/templates/Notification/mailForTransfer.html")));
		Map<String, String> transferHashMap = new HashMap();
		SqlTool.selectOneRecordToMap("CTS",
				"select ACCEPT_ORIGINAL,TRANSFER_TO, TRANSFER_TO_DEPT,TRANSFER_FROM_DEPT, TRANSFER_FROM_DEPT_ID, TRANSFER_TO_DEPT_ID, FOLDER_ID, TRANSFER_FROM from cts_transfer where DKEY = '" + transferId + "'",
				transferHashMap);
		Map<String, String> folderHashMap = new HashMap();
		SqlTool.selectOneRecordToMap("CTS",
				"select TYPE, REFERENCE_NUMBER, SOURCE, REGISTERED_DATE, PRIORITY, PRIVACY, LABEL "
						+ " from csfolder where DKEY = '" + transferHashMap.get("FOLDER_ID") + "'",
				folderHashMap);
		String docId = transferHashMap.get("FOLDER_ID");
		final String fromUser = "cms@takamol.sa";

		String recId = transferHashMap.get("TRANSFER_TO");
		String sendId = transferHashMap.get("TRANSFER_FROM");
		String acceptOriginal = transferHashMap.get("ACCEPT_ORIGINAL");
		String recName = "";
		String sendName = "";
		if (!Strings.isNullOrEmpty(recId)) {
			candidateUser recUser = new UserAPI(recId).getUser();
			recId = String.valueOf(recUser.getUserID());
			recName = recUser.getUserFirstNameAr() + " " + recUser.getUserLastNameAr();
		}

		if (!Strings.isNullOrEmpty(sendId)) {
//			sendName = SqlTool.selectOneString("dPortal", "select concat(firstname_ar, ' ', lastname_ar) from csuser where dkey = " + sendId);
			candidateUser sendUser = new UserAPI(sendId).getUser();
			sendName = sendUser.getUserFirstNameAr() + " " + sendUser.getUserLastNameAr();
		}
		
		String depFromId = transferHashMap.get("TRANSFER_FROM_DEPT");
		RoleAPI.candidateRole depFrom = null;
		if (!Strings.isNullOrEmpty(depFromId)) {
			depFrom = new RoleAPI(depFromId).getRole();
			depFrom.getSuppFields();
			depFromId = String.valueOf(depFrom.getRoleID());
		}
		String depToId = transferHashMap.get("TRANSFER_TO_DEPT");
		RoleAPI.candidateRole depTo = null;
		if (!Strings.isNullOrEmpty(depToId)) {
			depTo = new RoleAPI(depToId).getRole();
			depToId = String.valueOf(depTo.getRoleID());
		}
		Map<String, String> userMap = new HashMap<String, String>();
		if (!Strings.isNullOrEmpty(recId)) {
			userMap = new HashMap<String, String>();
			userMap = SqlTool.selectOneRecordToMap("dPortal",
					"select EMAIL, SRV_EMAIL from csuser where dkey = '" + recId + "'", userMap);
			if (!Strings.isNullOrEmpty(userMap.get("SRV_EMAIL")) && userMap.get("SRV_EMAIL").equalsIgnoreCase("true")) {
				if (!Strings.isNullOrEmpty(userMap.get("EMAIL"))) {
					toEmail = userMap.get("EMAIL");
				}
			}
		} else if (!Strings.isNullOrEmpty(depToId)) {
			List<String> list = CTSTransferEntity.getStructReceiversForStructure(depToId);
			String roleName = new RoleAPI(Long.parseLong(depToId)).getRole().getRoleName();
			List<Object> listTo = new ArrayList();
			String email = "";
			for (String user : list) {
				userMap = new HashMap<String, String>();
				userMap = SqlTool.selectOneRecordToMap("dPortal",
						"select EMAIL, SRV_EMAIL from csuser where dkey = '" + user + "'", userMap);
				if (!Strings.isNullOrEmpty(userMap.get("SRV_EMAIL"))
						&& userMap.get("SRV_EMAIL").equalsIgnoreCase("true")) {
					email = userMap.get("EMAIL");
					if (!Strings.isNullOrEmpty(email)) {
						listTo.add(email);
					}
				}
			}
			if (!listTo.isEmpty()) {
				toEmail = StringUtils.join(listTo, ";");
			}
		}
//			    String docId = transfer.getFolderID();
//			    Correspondence corr = new Correspondence(docId);
		refereneceNumber = folderHashMap.get("REFERENCE_NUMBER");
		correspondenceType = folderHashMap.get("TYPE");

		String sourceId = folderHashMap.get("SOURCE");
		Map<String, String> sendingOrgHashMap = new HashMap<String, String>();
		if (correspondenceType.equals("Incoming")) {
			SqlTool.selectOneRecordToMap("CTS",
					"select ORG_NAME as SENDING_ORG_EN, ORG_NAME_AR as SENDING_ORG_AR from CTS_EXT_ORGANIZATION where DKEY = '"
							+ sourceId + "'",
					sendingOrgHashMap);
		} else {
			SqlTool.selectOneRecordToMap("dPortal",
					"select DESCRIPTION as SENDING_ORG_EN, DESCRIPTION_AR as SENDING_ORG_AR from CSROLE where DKEY = '"
							+ sourceId + "'",
					sendingOrgHashMap);
		}

		dateRegistered = folderHashMap.get("REGISTERED_DATE");
	//	String hijriDateRegistered = CTSUtilities.convertDateToHijri(dateRegistered);

		priority = folderHashMap.get("PRIORITY").toString();
		Map<String, String> priorityHashMap = new HashMap<String, String>();
		SqlTool.selectOneRecordToMap("CTS",
				"select PRIORITY_NAME_EN, PRIORITY_NAME_AR from CTS_TRANSFER_PRIORITY where DKEY = '" + priority + "'",
				priorityHashMap);
		String privacy = folderHashMap.get("PRIORITY").toString();
		final Map<String, String> privacyHashMap = new HashMap<String, String>();
		SqlTool.selectOneRecordToMap("CTS",
				"select PRIVACY_NAME_EN, PRIVACY_NAME_AR from CTS_PRIVACY where DKEY = '" + privacy + "'",
				(Map) privacyHashMap);

//		String host = clsStaticData.getParamString("core-contexturl", "");
//		String link = host + "/WorkspaceServlet?p=";
//		String linkParameter = "Template=apps/ects/templates/Workspace/Workspace.html&UseFM=yes&transferId="
//				+ transferId + "&documentId=" + docId + "&documentCatgeory=" + correspondenceType + "&nodeId=30214";
//		link = link + stringEncrypt(linkParameter);

		String overDueDisplay = "none";
		if (overdue) {
			overDueDisplay = "initial";
		}

		shRoot = new SimpleHash();
		shRoot.put("referenceNumber", refereneceNumber);
		shRoot.put("dateRegistered", dateRegistered);
		shRoot.put("priorityTextAr", priorityHashMap.get("PRIORITY_NAME_AR"));
		shRoot.put("privacyTextAr", privacyHashMap.get("PRIVACY_NAME_AR"));
		shRoot.put("subject", folderHashMap.get("LABEL"));
		if(Strings.isNullOrEmpty(sendName)) {
			shRoot.put("transferFromAr", depFrom.getSuppField("DESCRIPTION_AR"));
		}else {
			shRoot.put("transferFromAr", depFrom.getSuppField("DESCRIPTION_AR") + " - " + sendName);
		}
		if(Strings.isNullOrEmpty(recName)) {
			shRoot.put("transferToAr", depTo.getSuppField("DESCRIPTION_AR"));
		}else {
			shRoot.put("transferToAr", depTo.getSuppField("DESCRIPTION_AR") + " - " + recName);
		}

		Writer out = new StringWriter();
		try {
			mailForTransfertpl.process(shRoot, new PrintWriter(out));
		} catch (TemplateException e) {
			e.printStackTrace();
		}

		body = out.toString();
		
		String value = clsStaticData.transKeyWord("Reference Number", "AR")+": " + refereneceNumber + " - " + clsStaticData.transKeyWord("NewCorrespondence", "AR");
	
		if(acceptOriginal!=null && acceptOriginal.equals("1")){
			value = clsStaticData.transKeyWord("Reference Number", "AR")+": " + refereneceNumber + " - " + clsStaticData.transKeyWord("AcceeptOriginalEmail", "AR");
		}
		byte[] ptext = value.getBytes();
//		String subjectMail = new String(ptext, "UTF-8");
		String subjectMail = value;
		ArrayList<ESURI> att = new ArrayList();
		if (!toEmail.equalsIgnoreCase("")) {
			CTSMail ctsMail = new CTSMail(fromUser, toEmail, "", subjectMail, body, att);
			ctsMail.send();
			System.out.println("send email for transfer has been done");
		}
	}
	}
	
	public static String stringEncrypt(String plaintext) throws GeneralSecurityException {
		byte[] secret = (SECRET.hashCode() + "").substring(0, 8).getBytes();
		Cipher des = Cipher.getInstance("DES");
		des.init(1, new SecretKeySpec(secret, "DES"));
		byte[] ciphertext = des.doFinal(plaintext.getBytes());
		return Base64.getEncoder().encodeToString(ciphertext);
	}

	public static String stringDecrypt(String ciphertext) throws GeneralSecurityException {
		byte[] secret = (SECRET.hashCode() + "").substring(0, 8).getBytes();
		Cipher des = Cipher.getInstance("DES");
		des.init(2, new SecretKeySpec(secret, "DES"));
		byte[] plaintext = des.doFinal(Base64.getDecoder().decode(ciphertext));
		return new String(plaintext);
	}
}