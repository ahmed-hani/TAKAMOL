package ects.pdfjs.Servlet;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URLDecoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.codehaus.jettison.json.JSONObject;
import org.json.JSONArray;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.fs.VFile;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.annotations.AnnotationsPOJO;
import ects.pdfjs.annotations.GenerateDocumentBarcode;
import ects.pdfjs.doc.ESDocAPI;
import es.srv.core.ESServlet;

public class PDFConnectorActions extends CTSConnectorActions {
	
	public PDFConnectorActions()
	{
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
//			Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase());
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
			String path=f.getPath();
			String newdkey="";
			
			 String originalFileExtension = filename.substring(
					 filename.lastIndexOf("."));
			
			 
			String uploadedFileLocation=path;
				
					
					if(!originalFileExtension.equalsIgnoreCase(".pdf")){
						
						
						TmpFile tempp= annotationsBO.converttoPdffile(filename, path);
						
						
						uploadedFileLocation = tempp.getPathName();
						
					}
					
					
					try {
						newdkey=annotationsBO.insertFilePageById(Integer.parseInt(attachmentId), Integer.parseInt(dkey), Integer.parseInt(pageId), key, uploadedFileLocation,userCode,"Scanner");
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					
					
				
					jsonRet.put("newdkey", newdkey);
			
			processJsonO(jsonRet);
					
				
		}
	
	public void cmd_getannotations() throws Exception {
		Gson gson 	= new GsonBuilder().serializeNulls().create();
		String sUserCode = getParamS("Token", "");
		String attachmentIdS = getParamS("ctsAttachmentId", "");
		String csDocIdS = getParamS("csDocId", "");
		String folderIdS = getParamS("documentId", "");
		String documentMode = getParamS("documentMode", "");
		String ctsDepartmentID = getParamS("ctsDepartmentID", "");
		String ctsUserId = getParamS("ctsUserId", "");
		String comingFrom = getParamS("comingFrom", "");
	
		
		HttpServletRequest request = params.getReqObj();
		String ctxtPath 		= request.getContextPath();
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		 AnnotationsBO annotationsBO = new AnnotationsBO();
		int attachmentId=0;
		int csDocId=0;
		int folderId=0;
		 
		if(attachmentIdS!=null && !attachmentIdS.isEmpty()){
			
			attachmentId=Integer.parseInt(attachmentIdS);
		}
        if(csDocIdS!=null && !csDocIdS.isEmpty()){
			
        	csDocId=Integer.parseInt(csDocIdS);
		}
        
        if(folderIdS!=null && !folderIdS.isEmpty()){
			
        	folderId=Integer.parseInt(folderIdS);
		}
		 
		 	sUserCode=CurrentESSession.getUserCode();
	
	        Map annotHash 					        = new HashMap();
	      
	        JSONObject obj=new JSONObject();
	        String newwfilename="";
	        String newId = csDocId+"";
	        String tmpUrl 	= "";
			String url  = "";
	        try
	        {
	        	
	        	JSONObject result=annotationsBO.getTempFileIfeExist(attachmentId,csDocId,sUserCode);
	        	
	        	String DKEY=(String) result.get("DKEY");
	        	String TEMP_PATH=(String) result.get("TEMP_PATH");
	        	newwfilename=(String) result.get("FILE_NAME");
	        	String CREATION_DATE=(String) result.get("CREATION_DATE");
	        	String TAG=(String) result.get("TAG");
	        	String CREATOR_NAME=(String) result.get("CREATOR_NAME");
	        	String MAX_WIDTH=(String) result.get("MAX_WIDTH");
				
	        	String MAX_HEIGHT=(String) result.get("MAX_HEIGHT");
	        	
	        	newId=(String) result.get("CSDOC_ID");
	        	
	        	String UsingNameWaterMarkonTemplate = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "UsingNameWaterMarkonTemplate", "");
	       	 if(UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes")){
	       			
	       		String responsee= addWatermark(newwfilename,sUserCode,TEMP_PATH,MAX_WIDTH,MAX_HEIGHT);
	       		
	       		if(responsee.equals("done")){
	       			newwfilename=sUserCode+newwfilename;
	       		  url=ctxtPath + "/temp/"+ newwfilename;
	       		  tmpUrl="temp/"+ newwfilename;
	       	 }
	       	
	       	 }else{
	       		 
	       		 

		            String sharedUrlurl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
			      	sharedUrlurl=sharedUrlurl+"docs/CTS/CTSATTACHMENTS_TEMP/";
		            
	       		 
	       		 File fffile=new File(sharedUrlurl+newwfilename);
	       	  newwfilename = "tmpFile" + UUID.randomUUID().toString()+".pdf";
	      	
	          String tmpfilePath=  request.getServletContext().getRealPath("tmp");
			    
				String finalFilePathname=tmpfilePath+"/"+newwfilename;

				 url  =ctxtPath + "/tmp/"+ newwfilename;
	        	 tmpUrl="tmp/"+ newwfilename;
	        	 
				File dest = new File(finalFilePathname);
				try {
				    FileUtils.copyFile(fffile, dest);
				} catch (IOException e) {
				    e.printStackTrace();
				}
	       		 
	       		 
	       		 
	       		
	       	 }
	         
	        	
	       	 
	       	 
	       	 
	        	Map  annotHashss=  annotationsBO.getAnnotationsWithNoPermissionToEdit(request, csDocId, url, sUserCode,documentMode,ctsDepartmentID,ctsUserId);
	        	
	        	int sizeit=annotHashss.size();
	        	if(sizeit>0){
	        		String folderr="tmp/";
	        				
	        		 if(UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes")){
	        			 folderr="temp/";
	        		 }
	        	      String fileNamee=  BurnAnnotationsWithnoPermission(annotHashss, newwfilename, folderr);
	        	        url=ctxtPath + "/temp/"+ fileNamee;
	        	        tmpUrl="temp/"+ fileNamee;
	        	}
	        
	            annotHash=annotationsBO.getAnnotations(request, csDocId, url, sUserCode,folderId,ctsDepartmentID,ctsUserId);
	            
	            String Annotations=gson.toJson(annotHash);
	         
	            obj.put("Annotations", gson.toJson(Annotations));
	            obj.put("url", url);
	            obj.put("tmpUrl", tmpUrl);
	          
	            obj.put("DKEY", newId);
	            
	       	 
	       
	        JSONArray allSignaturess=new JSONArray();
	      
	        String allUsersList="";
	        

	        
	        obj.put("allSignatures", allSignaturess);
	        obj.put("folderTag", TAG);
	        obj.put("CanUserEditPDF", true);
	        obj.put("allUsersList",allUsersList);
	       
	      
	        	obj.put("creator", CREATOR_NAME);
	       
	        
	        
	        }
	        catch(Exception e)
	        {
	        	e.printStackTrace();
	        }
	        
	      
	jsonRet.put("dataa", obj.toString());
			
			processJsonO(jsonRet);
	    }
	    

	
    
    public String addWatermark(String filename,String sUserCode,String folderPath,String Pagewidth,String Pageheight) throws Exception
    {
    	System.out.println("add watermark1============ " + new Date());
    	String url=clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");;
      	String sharedUrl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
   //   	String watermartkUrl=sharedUrl+"docs/DMS/watermarkimages/";
      	String responsee="";
      	TmpFile tmpfile = null;
      	try
      	{
      		tmpfile = TmpFile.createNew("", ".pdf", true);
			PdfReader reader = new PdfReader(sharedUrl+folderPath+filename);
			PdfStamper stamper = new PdfStamper(reader, new FileOutputStream(tmpfile.getFileObject()));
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
				
				for(int i=1; i<=xnb; i++){
					for (int j = 1; j <= ynb; j++) {
						ColumnText.showTextAligned(over, Element.ALIGN_RIGHT, pp, (float) (w/ynb)*j, (float) (h/xnb)*i, -45,PdfWriter.RUN_DIRECTION_RTL,PdfWriter.RUN_DIRECTION_RTL);
					}
				}
				over.restoreState();
			}
			
			stamper.close();
			reader.close();
			responsee="done";
			FileUtils.copyFile(new File(tmpfile.getPathName()), new File(url+"temp/"+sUserCode+filename));
			tmpfile.delete();
		
		
      	}catch (Exception e) {
			e.printStackTrace();
		}
//	   	
      	System.out.println("add watermark2============ " + new Date());
			return responsee;
    }
    
    public String BurnAnnotationsWithnoPermission( Map annotHash,String filename,String folderPath ) throws Exception{
  	  
    	
    	  
        System.out.println("annotHash.size():  "+annotHash.size());
      
   	 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
  	 
   	
   	            File pdfFile = new File(url+folderPath+filename);

   	            
   	           String newFilenameBase = "FilewithBurnedAnnottaion" + UUID.randomUUID().toString();
  				String originalFileExtension = filename.substring(
  						filename.lastIndexOf("."));

  			

  				String newFilename = newFilenameBase + originalFileExtension;	
  				
   	            
   	            
  				File annotationFile = new File(url+"temp/"+newFilename);

  				

  				int b=0;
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
  				//	reader = new PdfReader(pdfFile.getAbsolutePath());
  					reader = new PdfReader(in);
  					int n = reader.getNumberOfPages();
  					System.out.println("Total Pagessssssssssssssssssssss: "+n);
  				//	out = new FileOutputStream(newPdfFile);
  					stamp = new PdfStamper(reader, out);
  					
  					
        
        
        
  					
  					
  					
        
        Iterator it = annotHash.entrySet().iterator();
        while (it.hasNext()) {
        	   List<Map> annotsPerPage = new ArrayList<Map>();
        	   
            Map.Entry pair = (Map.Entry)it.next();
            System.out.println(pair.getKey() + " = " + pair.getValue());
            
            String pageNumber=(String) pair.getKey();
            pageNumber = pageNumber.replaceAll("\'","");
            System.out.println("pageNumber:  "+pageNumber);
            annotsPerPage= (List<Map>) pair.getValue();
            for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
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
  				
  				if(map.get("Readonly")!=null)
  				annotation.setReadOnly(map.get("Readonly")+"");
  				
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
  				
  				String readOnly=annotation.getReadOnly();
  				String ImageNameee=annotation.getImageName();
  				
  				if(annotation.getImageByte()!=null && !annotation.getImageByte().isEmpty() && readOnly.equals("true") && ImageNameee.contains("Hide")){
  					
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
  					TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
  					ImageIO.write(image, "png", tmpfile.getFileObject());
  					
  				//	File tmpImage=new File("D:/tmp/out.jpg");
  					//ImageIO.write(image, "jpg",tmpImage);
  					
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
  										img.scaleToFit(reader.getPageSize(i).getWidth(),
  												img.getScaledHeight());
  										// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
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
  								//}
  								
  							

  					
  				}
  				
  				
  			
  				
  				
  				
  			
            
            }//for loop All annotations of one page
            it.remove(); // avoids a ConcurrentModificationException
        }//whilee

        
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
    
public void cmd_printpdfwithannotations() throws Exception {
		
		String sUserCode = getParamS("Token", "");
		String csDocIdS = getParamS("csDocId", "");
		String ctsAttachmentIdS = getParamS("ctsAttachmentId", "");
		String folderIdS = getParamS("documentId", "");
		String ctsDepartmentID = getParamS("ctsDepartmentID", "");
		String ctsUserId = getParamS("ctsUserId", "");
		String language = getParamS("language", "");
		
		HttpServletRequest request = params.getReqObj();
		
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		 AnnotationsBO annotationsBO = new AnnotationsBO();
    
			int csDocId=0;
			int ctsAttachmentId=0;
			int folderId=0;
			 
			if(csDocIdS!=null && !csDocIdS.isEmpty()){
				
				csDocId=Integer.parseInt(csDocIdS);
			}
	        if(ctsAttachmentIdS!=null && !ctsAttachmentIdS.isEmpty()){
				
	        	ctsAttachmentId=Integer.parseInt(ctsAttachmentIdS);
			}
	        
	        if(folderIdS!=null && !folderIdS.isEmpty()){
				
	        	folderId=Integer.parseInt(folderIdS);
			}
			 
			 	sUserCode=CurrentESSession.getUserCode();
		     
		 
		 
		 
		 
        JSONObject jobj=new JSONObject();
        String printPdf="";
      
        Map annotHash 					        = new HashMap();
        
        annotHash= annotationsBO.getAnnotations(request, csDocId, "", sUserCode,folderId,ctsDepartmentID,ctsUserId);
        
        annotHash.size();
         System.out.println("annotHash.size():  "+annotHash.size());
       
         
         
        // ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, attachmentId+"");
         ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
 		//String getDoc = esDoc.getLatestRevision().getFileName(3);
 		//System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);
 		
 		File pdfFile222=docApi.getFile();//esDoc.getFile();
 		File pdfFile=pdfFile222;
 		String originalPdfFileName = pdfFile.getAbsolutePath();
 		System.out.println("originalPdfFileName: "+originalPdfFileName);
 		
 		String attachmentOriginalName=annotationsBO.getAttachmentOriginalName(ctsAttachmentId);
		//boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
		
				String newFilenameBase = attachmentOriginalName+"_"+sUserCode;
 		

 				String originalFileExtension = originalPdfFileName.substring(
 						originalPdfFileName.lastIndexOf("."));

 				System.out.println("originalFileExtension: " + originalFileExtension);

 				String newFilename = newFilenameBase + originalFileExtension;	
 				
 			
 				String basename = FilenameUtils.getBaseName(originalPdfFileName);
 				String extension = FilenameUtils.getExtension(originalPdfFileName);
 				String pathh = FilenameUtils.getPath(originalPdfFileName);
 				String fullpathh = FilenameUtils.getPath(originalPdfFileName);
 				System.out.println(basename); // file
 				System.out.println(extension); // txt (NOT ".txt" !)
 				System.out.println(pathh);
 				System.out.println(fullpathh);
 				System.out.println(pdfFile.getPath());
 				
 				System.out.println(pdfFile.getCanonicalPath());
 				
 				 // File f = new File("");
 				 // String filePath1=   f.getAbsolutePath();
 			      String filePath=  request.getServletContext().getRealPath("temp");
 			      System.out.println("filePathfilePath:  "+filePath);
 				File annotationFile = new File(filePath,newFilename);

 				

 				int b=0;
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
         
         
         
         
 				printPdf=newFilename;
 				

 				
 				
 				
 				
 				
 				
 				System.out.println("pdfFile.getAbsoluteFile()................ "+pdfFile.getAbsoluteFile());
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
 				//	reader = new PdfReader(pdfFile.getAbsolutePath());
 					reader = new PdfReader(in);
 					int n = reader.getNumberOfPages();
 					System.out.println("Total Pagessssssssssssssssssssss: "+n);
 				//	out = new FileOutputStream(newPdfFile);
 					stamp = new PdfStamper(reader, out);
 					
 					
         
         
         
 					
 					
 					
         
         Iterator it = annotHash.entrySet().iterator();
         while (it.hasNext()) {
         	   List<Map> annotsPerPage = new ArrayList<Map>();
         	   
             Map.Entry pair = (Map.Entry)it.next();
             System.out.println(pair.getKey() + " = " + pair.getValue());
             
             String pageNumber=(String) pair.getKey();
             pageNumber = pageNumber.replaceAll("\'","");
             System.out.println("pageNumber:  "+pageNumber);
             annotsPerPage= (List<Map>) pair.getValue();
             for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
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
 				if(annotation.getText()!=null && !annotation.getText().isEmpty() && (!annotation.getCreatedBy().equals(sUserCode) && annotation.getHidden().equals("true"))){
 					printTextAnnotation=false;
 				}
 				
 				
 				
 				
 				
 				boolean printImageAnnotation=true;
 				if(annotation.getImageName().contains("Hide") && (!annotation.getCreatedBy().equals(sUserCode) && annotation.getHidden().equals("true"))){
 					printImageAnnotation=false;
 				}
 				
 				
 				
 				
 				
 				if(annotation.getImageByte()!=null && !annotation.getImageByte().isEmpty() && printImageAnnotation ){
 					 System.out.println("annotation.getImageName():  "+annotation.getImageName());
 					 System.out.println("annotation.getCreatedBy():  "+annotation.getCreatedBy());
 					 System.out.println("annotation.getHidden():  "+annotation.getHidden());
 					 System.out.println("sUserCode:  "+sUserCode);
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
 					TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
 					ImageIO.write(image, "png", tmpfile.getFileObject());
 					
 				//	File tmpImage=new File("D:/tmp/out.jpg");
 					//ImageIO.write(image, "jpg",tmpImage);
 					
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
 										img.scaleToFit(reader.getPageSize(i).getWidth(),
 												img.getScaledHeight());
 										// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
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
 								//}
 								
 							

 					
 				}//if condition, if image is there
 				else if(annotation.getText()!=null && !annotation.getText().isEmpty() && printTextAnnotation){
 					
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
 					TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
 					ImageIO.write(image, "png", tmpfile.getFileObject());
 					
 				//	File tmpImage=new File("D:/tmp/out.jpg");
 					//ImageIO.write(image, "jpg",tmpImage);
 					
 					File barcodeImgFile=tmpfile.getFileObject();
 					
 					
 					
 					
 					/*daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx*/
 							
 					PdfContentByte over;
 					
 								Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
 							
 								
 								
 							
 								
 									float x = 0f, y = 0f;
 									over = stamp.getOverContent(i);
 									
 									
 									
 									
 									
 								
 									// Converting: Width, height , X,Y based on the PDF page size, while they're received based on the viewer page size.
 									
 									//img.scaleAbsoluteWidth(pdfSignatureWidth);
 								//	img.scaleAbsoluteHeight(pdfSignatureHeight);
 									
 								//	if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
 									//	img.scaleToFit(reader.getPageSize(i).getWidth(),
 									//			img.getScaledHeight());
 										// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
 								//	}
 									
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
 								//}
 								
 							
 					
 					
 					
 				}
 				
 				
 				
 			
 				
 				
 				
 			
             
             }//for loop All annotations of one page
             it.remove(); // avoids a ConcurrentModificationException
         }//whilee

         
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
 				
 			/*	String UsingNameWaterMarkonTemplate = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "UsingNameWaterMarkonTemplate", "");
 		    	 if(UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes")){
 		    
 		    		 addWatermark(printPdf,sUserCode,"temp/");
 		    	
 		    	 }*/
         
 				String printWithoutWatermark = SqlTool.selectOneString("dPortal", "select without_print_watermark from csuserroles where userkey = " + ctsUserId + " and rolekey = " + ctsDepartmentID);
				if(!printWithoutWatermark.equalsIgnoreCase("true") && !printWithoutWatermark.equalsIgnoreCase("1")) {
					String resp = addWatermark(printPdf, sUserCode, "/temp/", "", "");
					if (resp.equals("done")) {
						printPdf = sUserCode + printPdf;
					}
				}
				
         jobj.put("pdfUrl", printPdf);
         
         annotationsBO.saveAttachmentsPrintLogs(csDocId+"",sUserCode);
         
         jsonRet.put("dataa", jobj.toString());

         processJsonO(jsonRet);
     }
     

public void cmd_printpdfwithannotationsandbar() throws Exception {
	
		String sUserCode = getParamS("Token", "");
		String csDocIdS = getParamS("csDocId", "");
		String ctsAttachmentIdS = getParamS("ctsAttachmentId", "");
		String folderIdS = getParamS("documentId", "");
		String transferId = getParamS("transferId", "");
		String ctsDepartmentID = getParamS("ctsDepartmentID", "");
		String ctsUserId = getParamS("ctsUserId", "");
		String language = getParamS("language", "");
		
		HttpServletRequest request = params.getReqObj();
		
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		 AnnotationsBO annotationsBO = new AnnotationsBO();
  
			int csDocId=0;
			int ctsAttachmentId=0;
			int folderId=0;
		
			 
			if(csDocIdS!=null && !csDocIdS.isEmpty()){
				
				csDocId=Integer.parseInt(csDocIdS);
			}
	        if(ctsAttachmentIdS!=null && !ctsAttachmentIdS.isEmpty()){
				
	        	ctsAttachmentId=Integer.parseInt(ctsAttachmentIdS);
			}
	        
	        if(folderIdS!=null && !folderIdS.isEmpty()){
				
	        	folderId=Integer.parseInt(folderIdS);
			}
	        
	    
			 	sUserCode=CurrentESSession.getUserCode();


    
    JSONObject jobj=new JSONObject();
    String printPdf="";
 
    Map annotHash 					        = new HashMap();
 annotHash= annotationsBO.getAnnotations(request, csDocId, "", sUserCode,folderId,ctsDepartmentID,ctsUserId);

 annotHash.size();
 System.out.println("annotHash.size():  "+annotHash.size());

 
 
// ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, attachmentId+"");
 ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+csDocId+"");
	//String getDoc = esDoc.getLatestRevision().getFileName(3);
	//System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);
	
	File pdfFile222=docApi.getFile();//esDoc.getFile();
	File pdfFile=pdfFile222;
	String originalPdfFileName = pdfFile.getAbsolutePath();
	System.out.println("originalPdfFileName: "+originalPdfFileName);
	
	String attachmentOriginalName=annotationsBO.getAttachmentOriginalName(ctsAttachmentId);
	
    
    
	String newFilenameBase = attachmentOriginalName+"_"+sUserCode;
			String originalFileExtension = originalPdfFileName.substring(
					originalPdfFileName.lastIndexOf("."));

			System.out.println("originalFileExtension: " + originalFileExtension);

			String newFilename = newFilenameBase + originalFileExtension;	
			
		
			String basename = FilenameUtils.getBaseName(originalPdfFileName);
			String extension = FilenameUtils.getExtension(originalPdfFileName);
			String pathh = FilenameUtils.getPath(originalPdfFileName);
			String fullpathh = FilenameUtils.getPath(originalPdfFileName);
			System.out.println(basename); // file
			System.out.println(extension); // txt (NOT ".txt" !)
			System.out.println(pathh);
			System.out.println(fullpathh);
			System.out.println(pdfFile.getPath());
			
			System.out.println(pdfFile.getCanonicalPath());
			
			 // File f = new File("");
			 // String filePath1=   f.getAbsolutePath();
		      String filePath=  request.getServletContext().getRealPath("temp");
		      System.out.println("filePathfilePath:  "+filePath);
			File annotationFile = new File(filePath,newFilename);

			

			int b=0;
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
 
 
 
 
			printPdf=newFilename;
			

			
			
			
			
			
			
			System.out.println("pdfFile.getAbsoluteFile()................ "+pdfFile.getAbsoluteFile());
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
			//	reader = new PdfReader(pdfFile.getAbsolutePath());
				reader = new PdfReader(in);
				int n = reader.getNumberOfPages();
				System.out.println("Total Pagessssssssssssssssssssss: "+n);
			//	out = new FileOutputStream(newPdfFile);
				stamp = new PdfStamper(reader, out);
				
				
 
 
 
				
				
				
 
 Iterator it = annotHash.entrySet().iterator();
 while (it.hasNext()) {
 	   List<Map> annotsPerPage = new ArrayList<Map>();
 	   
     Map.Entry pair = (Map.Entry)it.next();
     System.out.println(pair.getKey() + " = " + pair.getValue());
     
     String pageNumber=(String) pair.getKey();
     pageNumber = pageNumber.replaceAll("\'","");
     System.out.println("pageNumber:  "+pageNumber);
     annotsPerPage= (List<Map>) pair.getValue();
     for (Iterator iterator = annotsPerPage.iterator(); iterator.hasNext();) {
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
			if(annotation.getText()!=null && !annotation.getText().isEmpty() && (!annotation.getCreatedBy().equals(sUserCode) && annotation.getHidden().equals("true"))){
				printTextAnnotation=false;
			}
			
			
			
			
			
			boolean printImageAnnotation=true;
			if(annotation.getImageName().contains("Hide") && (!annotation.getCreatedBy().equals(sUserCode) && annotation.getHidden().equals("true"))){
				printImageAnnotation=false;
			}
			
			
			
			
			
			if(annotation.getImageByte()!=null && !annotation.getImageByte().isEmpty() && printImageAnnotation ){
				 System.out.println("annotation.getImageName():  "+annotation.getImageName());
				 System.out.println("annotation.getCreatedBy():  "+annotation.getCreatedBy());
				 System.out.println("annotation.getHidden():  "+annotation.getHidden());
				 System.out.println("sUserCode:  "+sUserCode);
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
				TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
				ImageIO.write(image, "png", tmpfile.getFileObject());
				
			//	File tmpImage=new File("D:/tmp/out.jpg");
				//ImageIO.write(image, "jpg",tmpImage);
				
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
									img.scaleToFit(reader.getPageSize(i).getWidth(),
											img.getScaledHeight());
									// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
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
							//}
							
						

				
			}//if condition, if image is there
			else if(annotation.getText()!=null && !annotation.getText().isEmpty() && printTextAnnotation){
				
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
				TmpFile tmpfile = TmpFile.createNew("image.png", "image.png", true);
				ImageIO.write(image, "png", tmpfile.getFileObject());
				
			//	File tmpImage=new File("D:/tmp/out.jpg");
				//ImageIO.write(image, "jpg",tmpImage);
				
				File barcodeImgFile=tmpfile.getFileObject();
				
				
				
				
				/*daxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx*/
						
				PdfContentByte over;
				
							Image img = Image.getInstance(barcodeImgFile.getAbsolutePath());
						
							
							
						
							
								float x = 0f, y = 0f;
								over = stamp.getOverContent(i);
								
								
								
								
								
							
								// Converting: Width, height , X,Y based on the PDF page size, while they're received based on the viewer page size.
								
								//img.scaleAbsoluteWidth(pdfSignatureWidth);
							//	img.scaleAbsoluteHeight(pdfSignatureHeight);
								
							//	if (img.getScaledWidth() > reader.getPageSize(i).getWidth()) {
								//	img.scaleToFit(reader.getPageSize(i).getWidth(),
								//			img.getScaledHeight());
									// img.scaleAbsoluteWidth(reader.getPageSize(i).getWidth());
							//	}
								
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
							//}
							
						
				
				
				
			}
			
			
			
		
			
			
			
		
     
     }//for loop All annotations of one page
     it.remove(); // avoids a ConcurrentModificationException
 }//whilee

 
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
			
		/*	String UsingNameWaterMarkonTemplate = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "UsingNameWaterMarkonTemplate", "");
	    	 if(UsingNameWaterMarkonTemplate.equalsIgnoreCase("yes")){
	    
	    		 addWatermark(printPdf,sUserCode,"temp/");
	    	
	    	 }*/
			printPdf=filePath+"/"+printPdf;
			if(transferId!=null && !transferId.isEmpty() && transferId!=""){
	        GenerateDocumentBarcode sdds=new  GenerateDocumentBarcode();
	       
	        
	        HashMap map= annotationsBO.getTransferDetails(transferId);
	        printPdf= sdds.process(map,printPdf,filePath,"bar_"+newFilename);
	        printPdf="/"+printPdf;
			}
			
			String printWithoutWatermark = SqlTool.selectOneString("dPortal", "select without_print_watermark from csuserroles where userkey = " + ctsUserId + " and rolekey = " + ctsDepartmentID);
			if(!printWithoutWatermark.equalsIgnoreCase("true") && !printWithoutWatermark.equalsIgnoreCase("1")) {
				String resp = addWatermark(printPdf, sUserCode, "temp/"+sUserCode, "", "");
				if (resp.equals("done")) {
					printPdf = "/temp/" + sUserCode + printPdf;
				}
			}else {
				printPdf = "/temp/"+ printPdf;
			}
			
			jobj.put("pdfUrl", printPdf);
 
 annotationsBO.saveAttachmentsPrintLogs(csDocId+"",sUserCode);
 
 jsonRet.put("dataa", jobj.toString());

 processJsonO(jsonRet);
}
    
	}
	
	
