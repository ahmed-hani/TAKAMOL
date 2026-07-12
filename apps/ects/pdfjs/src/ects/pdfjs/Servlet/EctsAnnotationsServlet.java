package ects.pdfjs.Servlet;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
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
import javax.servlet.http.HttpServletResponse;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.codehaus.jackson.map.annotate.JsonDeserialize;
import org.codehaus.jettison.json.JSONObject;
import org.json.JSONArray;

import com.custom.lowagie.text.Element;
import com.google.common.base.Strings;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.PdfStamper;
import com.lowagie.text.pdf.PdfWriter;
import com.sun.jersey.core.header.FormDataContentDisposition;
import com.sun.jersey.multipart.FormDataParam;
import com.sun.jndi.toolkit.chars.BASE64Decoder;

import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.annotations.AnnotationsPOJO;
import ects.pdfjs.annotations.GenerateDocumentBarcode;
import ects.pdfjs.doc.ESDocAPI;
import es.cls.core.clsStaticData;
import es.cls.core.fs.VFile;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;


@Path("/action")
public class EctsAnnotationsServlet
{
	protected Gson gson 	= new GsonBuilder().serializeNulls().create();
	
/*
    @POST
    @Path("/SaveAnnotations")
    @Consumes(MediaType.APPLICATION_JSON)
    @JsonDeserialize
    public String saveAnnotations(String jsonString, @Context HttpServletRequest request) throws Exception
    {
    	 System.out.println("\n\n\n\n\n\n\n\n\n Annotationsss: ");
    	 
    	
    	 JSONObject json=new JSONObject(jsonString);
    	 
        AnnotationsBO annotationsBO = new AnnotationsBO();
        return annotationsBO.saveAnnotation(json).toString();
   
    	
 		
 		
    }
    */
    
    /************************************************************************************************************************************8ds*/
    
    
    @GET
    @Path("/GetAnnotations")
    public String GetAnnotations(@QueryParam("Token") String sUserCode,
            @QueryParam("attachmentId") int attachmentId ,@QueryParam("dkey") int dkey,@QueryParam("folderId") int folderId,
            @QueryParam("documentMode") String documentMode, @QueryParam("comingFrom") String comingFrom,
            @QueryParam("ctsDepartmentID") String ctsDepartmentID,@QueryParam("ctsUserId") String ctsUserId,
            @Context HttpServletResponse response, @QueryParam("language") String language, @Context HttpServletRequest request) throws Exception
    {
   
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
   
        AnnotationsBO annotationsBO = new AnnotationsBO();
    
        System.out.print("\n\n\n\n\n\n\n\n\n In Get Annotations Function "+ new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date())+"\n\n\n");
        Map annotHash 					        = new HashMap();
      
        JSONObject obj=new JSONObject();
        
		String tmpUrl 	= "";
		int port;
		String url  = "";
		String ctxtPath;
        String newwfilename="";
        String newId = dkey+"";
        try
        {
        	ctxtPath 		= request.getContextPath();
        	JSONObject result=annotationsBO.getTempFileIfeExist(attachmentId+"",dkey+"",sUserCode);
        	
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
         
        	
       	 
       	 
       	 
        	Map  annotHashss=  annotationsBO.getAnnotationsWithNoPermissionToEdit(request, dkey, url, sUserCode,documentMode,ctsDepartmentID,ctsUserId);
        	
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
        
            annotHash=annotationsBO.getAnnotations(request, dkey, url, sUserCode,folderId,ctsDepartmentID,ctsUserId);
            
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
        
      
        return obj.toString();
    }
    
    
    
    
    public String addWatermark(String filename,String sUserCode,String folderPath,String Pagewidth,String Pageheight) throws Exception{
    	String url=clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");;
     	 String sharedUrl = clsStaticData.getCoreParamString("DocJAIPrefix", "");
       	
     	String watermartkUrl=sharedUrl+"docs/CTS/watermarkimages/";
     	
     	
     	 String responsee="";
      	TmpFile tmpfile = null;
      	try
      	{
      		tmpfile = TmpFile.createNew("", ".pdf", true);
			PdfReader reader = new PdfReader(url+folderPath+filename);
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
			float xnb = 15;
			float ynb = 15;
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
			
//      		Document pdfDocument = new Document(sharedUrl+folderPath+filename);
//      		AnnotationsBO annotationsBO = new AnnotationsBO();
//      		JSONObject watermarkObj= annotationsBO.getWaterMarkIfeExist(Integer.parseInt(Pagewidth),Integer.parseInt(Pageheight), sUserCode);
//      		String watermarkImagePath=(String) watermarkObj.get("WATERMARK_PATH");
//      		if(!watermarkImagePath.equals("null") ){
//      			watermarkImagePath=watermartkUrl+watermarkImagePath;
//	  	    }else
//	  	    {
//	  	    	byte[] imageBytee=annotationsBO.createWatermarkImage(sUserCode,Integer.parseInt(Pagewidth),Integer.parseInt(Pageheight));
//	  			BufferedImage image = null;
//	  			ByteArrayInputStream bis = new ByteArrayInputStream(imageBytee);
//	  			image = ImageIO.read(bis);
//	  			bis.close();
//   			    boolean createdDir=new File(watermartkUrl+sUserCode).mkdirs();
//	  		//	Files.createDirectories(Paths.get(watermartkUrl+sUserCode));
//	  			   String watermarkimage = "watermarkimage-" +Pagewidth+"-"+Pageheight+".png";
//	  			   watermarkImagePath=watermartkUrl+sUserCode+"/"+watermarkimage;
//	  				File tmpImage=new File(watermarkImagePath);
//	  				ImageIO.write(image, "png",tmpImage);
//	  			annotationsBO.saveUserWaterMark(sUserCode, Integer.parseInt(Pagewidth),Integer.parseInt(Pageheight), sUserCode+"/"+watermarkimage);
//	  	    }
//	       ImageStamp watermarkStamp =new ImageStamp(watermarkImagePath);
//			 
//		   watermarkStamp.setBackground(false);
//		   watermarkStamp.setOpacity(0.3);
//			   for(Page page:pdfDocument.getPages()){
//			               page.addStamp(watermarkStamp);
//			           }
//			 
//			   pdfDocument.save(url+"temp/"+sUserCode+filename);
//			   responsee="done";
		
      	}catch (Exception e) {
			e.printStackTrace();
		}
//	   	
      	/// System.out.println("add watermark2============ " + new Date());
			return responsee;
    	
    }
    
    
    
    
    @GET
    @Path("/PrintPDFwithAnnotations")
    /*public Object PrintPDFwithAnnotations(@QueryParam("Token") String sUserCode, @QueryParam("userId") String userId, @QueryParam("docId") String folderId,
            @QueryParam("atatchemntId") int atatchemntId , @Context HttpServletResponse response, @QueryParam("language") String language, @Context HttpServletRequest request) throws Exception
    {*/
    
    public String PrintPDFwithAnnotations(@QueryParam("Token") String sUserCode,
            @QueryParam("attachmentId") int attachmentId , @QueryParam("folderId") int folderId , @Context HttpServletResponse response,
            @QueryParam("language") String language,@QueryParam("ctsDepartmentID") String ctsDepartmentID,@QueryParam("ctsUserId") String ctsUserId,
            @Context HttpServletRequest request) throws Exception
    
    {
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
   
        
        JSONObject jobj=new JSONObject();
        String printPdf="";
        
        AnnotationsBO annotationsBO = new AnnotationsBO();
        
        Map annotHash 					        = new HashMap();
     annotHash= annotationsBO.getAnnotations(request, attachmentId, "", sUserCode,folderId,ctsDepartmentID,ctsUserId);
        
       annotHash.size();
        System.out.println("annotHash.size():  "+annotHash.size());
      
        
        
       // ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, attachmentId+"");
        ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+attachmentId+"");
		//String getDoc = esDoc.getLatestRevision().getFileName(3);
		//System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);
		
		File pdfFile222=docApi.getFile();//esDoc.getFile();
		File pdfFile=pdfFile222;
		String originalPdfFileName = pdfFile.getAbsolutePath();
		System.out.println("originalPdfFileName: "+originalPdfFileName);
		
		
		//boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
		
	
		
			//	pdfFile = new File(originalPdfFileName + ".old");
        
        
				String newFilenameBase = "PrintwithAnnottaion" + UUID.randomUUID().toString();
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
				if(!printWithoutWatermark.equalsIgnoreCase("true")) {
					String resp = addWatermark(printPdf, sUserCode, "/temp/", "", "");
					if (resp.equals("done")) {
						printPdf = sUserCode + printPdf;
					}
				}
       
        jobj.put("pdfUrl", printPdf);
        
      //  annotationsBO.saveAttachmentsPrintLogs(attachmentId+"",sUserCode);
        
        return jobj.toString();
    }
    
  
    
    
    
    @GET
    @Path("/PrintPDFwithAnnotationsandbar")
    public String PrintPDFwithAnnotationsandbar(@QueryParam("Token") String sUserCode,
            @QueryParam("attachmentId") int attachmentId , @QueryParam("folderId") int folderId ,@QueryParam("transferId") String transferId , @Context HttpServletResponse response,
            @QueryParam("language") String language,@QueryParam("ctsDepartmentID") String ctsDepartmentID,@QueryParam("ctsUserId") String ctsUserId,
            @Context HttpServletRequest request) throws Exception
    
    {
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
   
        
        JSONObject jobj=new JSONObject();
        String printPdf="";
        
        AnnotationsBO annotationsBO = new AnnotationsBO();
        
        Map annotHash 					        = new HashMap();
     annotHash= annotationsBO.getAnnotations(request, attachmentId, "", sUserCode,folderId,ctsDepartmentID,ctsUserId);
        
       annotHash.size();
        System.out.println("annotHash.size():  "+annotHash.size());
      
        
        
       // ESDoc esDoc = new ESDoc(clsStaticData.dPortalDBName, attachmentId+"");
        ESDocAPI docApi = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+attachmentId+"");
		//String getDoc = esDoc.getLatestRevision().getFileName(3);
		//System.out.println("getDoccccccccccccccccccccccccccccccc: "+getDoc);
		
		File pdfFile222=docApi.getFile();//esDoc.getFile();
		File pdfFile=pdfFile222;
		String originalPdfFileName = pdfFile.getAbsolutePath();
		System.out.println("originalPdfFileName: "+originalPdfFileName);
		
		
		//boolean renamed = pdfFile.renameTo(new File(originalPdfFileName+ ".old"));
		
	
		
			//	pdfFile = new File(originalPdfFileName + ".old");
        
        
				String newFilenameBase = "PrintwithAnnottaion" + UUID.randomUUID().toString();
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
		        printPdf="temp/"+printPdf;
				}
				
				String printWithoutWatermark = SqlTool.selectOneString("dPortal", "select without_print_watermark from csuserroles where userkey = " + ctsUserId + " and rolekey = " + ctsDepartmentID);
				if(!printWithoutWatermark.equalsIgnoreCase("true")) {
					String resp = addWatermark(printPdf, sUserCode, "/", "", "");
					if (resp.equals("done")) {
						printPdf = "temp/" + sUserCode + printPdf;
					}
				}
        
				
				jobj.put("pdfUrl", printPdf);
        
      //  annotationsBO.saveAttachmentsPrintLogs(attachmentId+"",sUserCode);
        
        return jobj.toString();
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
    
	 @GET
	 @Path("/DeletePdfpage")
	 public String DeletePdfpage(@QueryParam("Token") String sUserCode,@QueryParam("nodeId") String nodeId, @QueryParam("attachmentId") String attachmentId ,
		@QueryParam("dkey") String dkey, @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @Context HttpServletRequest request) throws Exception
	 {
	 	response.setCharacterEncoding("UTF-8");
	 	response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
	 	AnnotationsBO annotationsBO = new AnnotationsBO();
	 	String newdkey= "";
	 	
	 	if(Strings.isNullOrEmpty(nodeId)){
	 		newdkey=annotationsBO.deletePdfPageById(attachmentId,dkey,pageId,sUserCode);
	 	}
	 	else{
	 		if(dkey.indexOf("DocMapCSDOCS.dPortal/") < 0)
	 			dkey = "getdocs:///DocMapCSDOCS.dPortal/" + dkey;
	 		
	 		newdkey=annotationsBO.deletePdfPageById(attachmentId,dkey,pageId,sUserCode,nodeId);
	 	}
	    
	 	Map objectMap=null;
	    return newdkey;
	 }
	
	 @GET
	 @Path("/InsertBlankPagePdfpage")
	 public String InsertBlankPagePdfpage(@QueryParam("Token") String sUserCode, @QueryParam("attachmentId") String attachmentId ,@QueryParam("dkey") String dkey,
		@QueryParam("nodeId") String nodeId, @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @QueryParam("key") String key,
		@Context HttpServletRequest request) throws Exception
	 {
	 	response.setCharacterEncoding("UTF-8");
	 	response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
	 	AnnotationsBO annotationsBO = new AnnotationsBO();
	 	String newdkey= "";
	 	
	 	if(Strings.isNullOrEmpty(nodeId)){
	 		newdkey=annotationsBO.insertEmptyPdfPageById(attachmentId,dkey,pageId,key,sUserCode);
	 	}
	 	else{
		 	if(dkey.indexOf("DocMapCSDOCS.dPortal/") < 0)
		 		dkey = "getdocs:///DocMapCSDOCS.dPortal/" + dkey;
		 	
		 	newdkey=annotationsBO.insertEmptyPdfPageById(attachmentId,dkey,pageId,key,sUserCode,nodeId);
	 	}

	 	Map objectMap=null;
	 	return newdkey;
	 }
 
 //'/BISHA/EctsAnnotationsServlet/action/RotatePdfpage?Token=admin&attachmentId=&dkey=527330&pageId=3&key=rotate90&nodeId=260'
	@GET
	@Path("/RotatePdfpage")
	public String RotatePdfpage(@QueryParam("Token") String sUserCode, @QueryParam("attachmentId") String attachmentId ,@QueryParam("dkey") String dkey,
	@QueryParam("nodeId") String nodeId, @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @QueryParam("key") String key,
	@Context HttpServletRequest request) throws Exception
	{
		response.setCharacterEncoding("UTF-8");
	    response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
	    AnnotationsBO annotationsBO = new AnnotationsBO();
	    String newdkey= "";
	    
	    if(Strings.isNullOrEmpty(nodeId)){
	    	 newdkey= annotationsBO.rotatePdfPageById(attachmentId,dkey,pageId,key,sUserCode);
	    }
	    else{
	    	if(dkey.indexOf("DocMapCSDOCS.dPortal/") < 0)
				dkey = "getdocs:///DocMapCSDOCS.dPortal/" + dkey;
	    	
	    	newdkey=annotationsBO.rotatePdfPageById(attachmentId,dkey,pageId,key,sUserCode,nodeId);
	    }
	    Map objectMap=null;
	    return newdkey;
	}
 
	@GET
	@Path("/ChangePositionPdfpage")
	public String ChangePositionPdfpage(@QueryParam("Token") String sUserCode, @QueryParam("attachmentId") String attachmentId ,@QueryParam("dkey") String dkey,
	@QueryParam("nodeId") String nodeId, @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @QueryParam("newPagenumber") int newPagenumber,
	@Context HttpServletRequest request) throws Exception
	{
		response.setCharacterEncoding("UTF-8");
	    response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");
	    AnnotationsBO annotationsBO = new AnnotationsBO();
	    String newdkey= "";
	    
	    if(Strings.isNullOrEmpty(nodeId)){
	    	newdkey=annotationsBO.changePositionPdfPageById(attachmentId,dkey,pageId,newPagenumber,sUserCode);
	    }
	    else{
	    	if(dkey.indexOf("DocMapCSDOCS.dPortal/") < 0)
	    		dkey = "getdocs:///DocMapCSDOCS.dPortal/" + dkey;
	    	
	    	newdkey=annotationsBO.changePositionPdfPageById(attachmentId,dkey,pageId,newPagenumber,sUserCode,nodeId);
	    }
	    Map objectMap=null;
	    return newdkey;
	}
 
	@POST
	@Path("/MergePdf")
	@Consumes(MediaType.MULTIPART_FORM_DATA)
	public String uploassdFile(@FormDataParam("attachmentId") String attachmentId, @FormDataParam("dkey") String dkey,@FormDataParam("nodeId") String nodeId,
	@FormDataParam("pageId") int pageId, @FormDataParam("key") String key, @FormDataParam("userCode") String userCode, 
	@FormDataParam("fileUploadInput") InputStream uploadedInputStream, @FormDataParam("fileUploadInput") FormDataContentDisposition fileDetail) 
	{	 
	 
		String newdkey="";
		String uploadedFileLocation ="";
//		AnnotationsBO annotationsBO = new AnnotationsBO();
//		String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
//		String newFilenameBase = "Filetobemerged" + UUID.randomUUID().toString();
//		String originalFileExtension = fileDetail.getFileName().substring(fileDetail.getFileName().lastIndexOf("."));
//		String newFilename = newFilenameBase + originalFileExtension;	
//	 
//	 if(Strings.isNullOrEmpty(nodeId)){
//		 uploadedFileLocation = url+"tmp/" + newFilename;
//	 }
//	 else
//	 {
//		 uploadedFileLocation = url+"tmp\\" + newFilename;
//		 
//		 if(dkey.indexOf("DocMapCSDOCS.dPortal/") < 0)
//			dkey = "getdocs:///DocMapCSDOCS.dPortal/" + dkey;
//	 }
//	 
//	 try {
//		annotationsBO.saveToFile(uploadedInputStream, uploadedFileLocation);
//		
//		if(!originalFileExtension.equalsIgnoreCase(".pdf")){
//			TmpFile tempp= null;
//			if(Strings.isNullOrEmpty(nodeId)){
//				tempp= annotationsBO.converttoPdffile(newFilename, url+"tmp/" + newFilename);
//			}
//			else{
//				tempp= annotationsBO.converttoPdffile(newFilename, url+"tmp\\" + newFilename);
//			}
//			uploadedFileLocation = tempp.getPathName();
//		}
//		try {
//			if(Strings.isNullOrEmpty(nodeId)){
//				newdkey=annotationsBO.insertFilePageById(attachmentId, dkey, pageId, key, uploadedFileLocation,userCode,"System");
//			}
//			else{
//				newdkey=annotationsBO.insertFilePageById(attachmentId, dkey, pageId, key, uploadedFileLocation,userCode,"System",nodeId);
//			}
//		} 
//		catch (Exception e) {
//			e.printStackTrace();
//		}
//	 } 
//	 catch (IOException e) {e.printStackTrace();}
	 return newdkey; 	
 }
	
 @GET
 @Path("/DeleteTempFile")
 public String DeleteTempFile(
         @Context HttpServletResponse response, @QueryParam("pdfFilePath") String pdfFilePath,
         @Context HttpServletRequest request) throws Exception
 {
	 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
    
  
     File file=new File(url+pdfFilePath);
     
   file.delete();
     
 	
return "ok";
 }
 
 
 @GET
 @Path("/GetAllDepartmentsforViewer")
 public String GetAllDepartmentsforViewer(
         @Context HttpServletResponse response, @QueryParam("search") String search,
         @Context HttpServletRequest request) throws Exception
 {
	 
	  JSONObject obj=new JSONObject();
	  AnnotationsBO annotationsBO = new AnnotationsBO();
	  
	 JSONArray result= annotationsBO.getAllDepartments(search);
	  
 	
return result.toString();
 }
 
	
 @GET
 @Path("/GetAllUsersforViewer")
 public String GetAllUsersforViewer(
         @Context HttpServletResponse response, @QueryParam("search") String search,
         @Context HttpServletRequest request) throws Exception
 {
	 
	  JSONObject obj=new JSONObject();
	  AnnotationsBO annotationsBO = new AnnotationsBO();
	  
	 JSONArray result= annotationsBO.getAllUsers(search);
	  
 	
return result.toString();
 }
 
/*
 
 @GET
 @Path("/GetUserSignatures")
 public String GetUserSignatures(@QueryParam("Token") String sUserCode, @Context HttpServletResponse response,
		 @Context HttpServletRequest request) throws Exception
 {

     response.setCharacterEncoding("UTF-8");
     response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

     AnnotationsBO annotationsBO = new AnnotationsBO();
     
     JSONObject obj=new JSONObject();
     try
     {
     
    
     JSONArray allSignaturess=new JSONArray();
     
		if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
			sUserCode = CurrentESSession.getAttributeString("delegate_for", null);
		}
    
     	allSignaturess=annotationsBO.getAllSignaturesES(sUserCode);
        
     	
     
     obj.put("allSignatures", allSignaturess);
   
  
     }
     catch(Exception e)
     {
     	e.printStackTrace();
     }
     
    
     
     
     return obj.toString();
 }
 
	@GET
	@Path("/CheckSignaturePassword")
	public String CheckSignaturePassword(@QueryParam("Token") String sUserCode, @QueryParam("signId") String signId,
			@QueryParam("pin") String pin, @Context HttpServletResponse response,
			@Context HttpServletRequest request) throws Exception {

		response.setCharacterEncoding("UTF-8");
		response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

		AnnotationsBO annotationsBO = new AnnotationsBO();

		JSONObject obj = new JSONObject();
		try {

			if (CurrentESSession.getAttributeString("delegate_for", null) != null) {
				sUserCode = CurrentESSession.getAttributeString("delegate_for", null);
			}

			obj.put("result", annotationsBO.getCheckSignaturePassword(sUserCode, signId, pin));

		} catch (Exception e) {
			e.printStackTrace();
		}

		return obj.toString();
	}
 */
}
