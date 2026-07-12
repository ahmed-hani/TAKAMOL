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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Calendar;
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
import org.apache.commons.lang.StringUtils;
import org.codehaus.jackson.map.annotate.JsonDeserialize;
import org.codehaus.jettison.json.JSONObject;
import org.json.JSONArray;

import com.aspose.words.DocumentBuilder;
import com.custom.lowagie.text.Element;
import com.es.folder.Folder;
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

import ects.cls.bo.correspondence.CorrespondenceBO;
import ects.cls.dao.LinkDAO;
import ects.cls.dao.TransferDAO;
import ects.cls.vo.correspondence.LinkVO;
import ects.cls.vo.transfer.TransferInsertVO;
import ects.pdfjs.annotations.AnnotationsBO;
import ects.pdfjs.annotations.AnnotationsPOJO;
import ects.pdfjs.annotations.GenerateDocumentBarcode;
import ects.pdfjs.doc.ESDocAPI;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.fs.VFile;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.RoleAPI;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.manager.RCJYManager;
import es.cls.ctsc.objects.Attachment;
import es.cls.ctsc.objects.Correspondence;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecord;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import services.CTSTemplate;
import services.ReplyTemplate;


@Path("/action")
public class EctsAnnotationsServlet
{
	protected Gson gson 	= new GsonBuilder().serializeNulls().create();
	

    @POST
    @Path("/SaveAnnotations")
    @Consumes(MediaType.APPLICATION_JSON)
    @JsonDeserialize
    public String saveAnnotations(String jsonString, @Context HttpServletRequest request) throws Exception
    {
    	 System.out.println("\n\n\n\n\n\n\n\n\n Annotationsss: ");
    	 
    	
    	 JSONObject json=new JSONObject(jsonString);
    	 
        AnnotationsBO annotationsBO = new AnnotationsBO();
        return annotationsBO.saveAnnotation(json,request).toString();
   
    	
 		
 		
    }
    
    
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
        	JSONObject result=annotationsBO.getTempFileIfeExist(attachmentId,dkey,sUserCode);
        	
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
//        	UsingNameWaterMarkonTemplate = "yes";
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
      	System.out.println("add watermark2============ " + new Date());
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
        
        annotationsBO.saveAttachmentsPrintLogs(attachmentId+"",sUserCode);
        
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
        
        annotationsBO.saveAttachmentsPrintLogs(attachmentId+"",sUserCode);
        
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
  public String DeletePdfpage(@QueryParam("Token") String sUserCode,
          @QueryParam("attachmentId") int attachmentId ,@QueryParam("dkey") int dkey, @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @Context HttpServletRequest request) throws Exception
  {
  	
      response.setCharacterEncoding("UTF-8");
      response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

      AnnotationsBO annotationsBO = new AnnotationsBO();
 
      String newdkey=annotationsBO.deletePdfPageById(attachmentId,dkey,pageId,sUserCode);
      
      Map objectMap=null;
      
  	
  return newdkey;
  }
  
  
 @GET
 @Path("/InsertBlankPagePdfpage")
 public String InsertBlankPagePdfpage(@QueryParam("Token") String sUserCode,
         @QueryParam("attachmentId") int attachmentId ,@QueryParam("dkey") int dkey,
         @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @QueryParam("key") String key,
         @Context HttpServletRequest request) throws Exception
 {
 	
     response.setCharacterEncoding("UTF-8");
     response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

     AnnotationsBO annotationsBO = new AnnotationsBO();

     String newdkey=annotationsBO.insertEmptyPdfPageById(attachmentId,dkey,pageId,key,sUserCode);
     
     Map objectMap=null;
     
 	
 return newdkey;
 }
 
 @GET
 @Path("/RotatePdfpage")
 public String RotatePdfpage(@QueryParam("Token") String sUserCode,
         @QueryParam("attachmentId") int attachmentId ,@QueryParam("dkey") int dkey,
         @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @QueryParam("key") String key,
         @Context HttpServletRequest request) throws Exception
 {
 	
     response.setCharacterEncoding("UTF-8");
     response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

     AnnotationsBO annotationsBO = new AnnotationsBO();

     String newdkey=annotationsBO.rotatePdfPageById(attachmentId,dkey,pageId,key,sUserCode);
     
     Map objectMap=null;
     
 	
 return newdkey;
 }
 
 @GET
 @Path("/ChangePositionPdfpage")
 public String ChangePositionPdfpage(@QueryParam("Token") String sUserCode,
         @QueryParam("attachmentId") int attachmentId ,@QueryParam("dkey") int dkey,
         @Context HttpServletResponse response, @QueryParam("pageId") int pageId, @QueryParam("newPagenumber") int newPagenumber,
         @Context HttpServletRequest request) throws Exception
 {
 	
     response.setCharacterEncoding("UTF-8");
     response.setContentType(MediaType.APPLICATION_JSON + ";charset=utf-8");

     AnnotationsBO annotationsBO = new AnnotationsBO();

     String newdkey=annotationsBO.changePositionPdfPageById(attachmentId,dkey,pageId,newPagenumber,sUserCode);
     
     Map objectMap=null;
     
 	
 return newdkey;
 }
 
 @POST
 @Path("/MergePdf")
 @Consumes(MediaType.MULTIPART_FORM_DATA)
 public String uploassdFile(
		 @FormDataParam("attachmentId") int attachmentId,
		 @FormDataParam("dkey") int dkey,
		 @FormDataParam("pageId") int pageId,
		 @FormDataParam("key") String key,
		 @FormDataParam("userCode") String userCode,
 @FormDataParam("fileUploadInput") InputStream uploadedInputStream,
	@FormDataParam("fileUploadInput") FormDataContentDisposition fileDetail) {
	 
	 String newdkey="";
	 
	 AnnotationsBO annotationsBO = new AnnotationsBO();
	 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");//clsStaticData.getCoreParamString("DocJAIPrefix", "");
	  String newFilenameBase = "Filetobemerged" + UUID.randomUUID().toString();
	  
	  String originalFileExtension = fileDetail.getFileName().substring(
			  fileDetail.getFileName().lastIndexOf("."));

	

		String newFilename = newFilenameBase + originalFileExtension;	
	  
	  
 	
 	
 	String uploadedFileLocation = url+"tmp/" + newFilename;
	try {
		annotationsBO.saveToFile(uploadedInputStream, uploadedFileLocation);
		
		if(!originalFileExtension.equalsIgnoreCase(".pdf")){
			
			
			TmpFile tempp= annotationsBO.converttoPdffile(newFilename, url+"tmp/" + newFilename);
			
			
			uploadedFileLocation = tempp.getPathName();
			
		}
		try {
			newdkey=annotationsBO.insertFilePageById(attachmentId, dkey, pageId, key, uploadedFileLocation,userCode,"System");
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	} catch (IOException e) {
		
	}
 	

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
 @Path("/HasPermissionToApprove")
 public String hasPermissionToApprove(@QueryParam("folderId") int folderId, @QueryParam("userId") int userId,@Context HttpServletResponse response, @Context HttpServletRequest request) throws Exception
 {
		boolean hasPermission = checkApprovePermission(folderId, userId);
		return String.valueOf(hasPermission);
 }
 
 @POST
 @Path("/ApproveDocument")
 public String approveDocument(String requestJson, @Context HttpServletResponse response, @Context HttpServletRequest request) throws Exception
 { 
	 org.json.JSONObject result = new org.json.JSONObject();
	 result.put("Status", "Success");
	 
	 org.json.JSONObject requestObj = new org.json.JSONObject(requestJson);
	 String folderId = requestObj.getString("folderId");
	 String transferId = requestObj.getString("transferId");
	 int userId = requestObj.getInt("userId");
	 int attachmentId = requestObj.getInt("attachmentId");
	 String language = requestObj.getString("language");
	 String usercode = requestObj.getString("usercode");
	 
	 String referenceNumber = SqlTool.selectOneString("CTS", "select reference_number from csfolder where dkey = " + folderId);
	 if(StringUtils.isNotEmpty(referenceNumber))
	 {
		 boolean canGenerateInternalDoc = false;
		 boolean hasPermission = checkApprovePermission(Integer.valueOf(folderId), userId);
		 if(hasPermission)
		 {
			// Check if signature is already added manually on the document
			 int isSignatureAdded = SqlTool.selectOneInteger("CTS", "select 1 from CTS_ATTACHMENTS_SIGNATURE_LOGS where attachment_id = "+attachmentId+" and sign_type = 'signature' and usercode = '"+usercode+"'");
			 if(isSignatureAdded == 1)
			 {
				 canGenerateInternalDoc = true;
			 }
			 else
			 {
				 // Get user signature
				 AnnotationsBO annotationsBO = new AnnotationsBO();
				 UserAPI userAPI = new UserAPI(userId);
				 JSONArray allSignatures= annotationsBO.getAllSignaturesWithoutStamps(userAPI.getUser().getUserCode());
				 if(allSignatures.length() > 0)
				 {
					 Map<String, String> attachmentMeta = new HashMap<String, String>();
					 SqlTool.selectOneRecordToMap("CTS", "select document_category_id,view_name from cts_attachment where dkey = " + attachmentId, attachmentMeta);
					 
					 String documentCategoryId = attachmentMeta.get("DOCUMENT_CATEGORY_ID");
					 boolean isAttachmentTemplate = StringUtils.isNotEmpty(documentCategoryId);
					 
					 if(isAttachmentTemplate)
					 {
						 String base64Signature = "";
						 for(int i=0 ;i<allSignatures.length(); i++)
						 {
							 String signatureStr = allSignatures.getString(i);
							 org.json.JSONObject signatureObj = new org.json.JSONObject(signatureStr);
							 base64Signature = signatureObj.getString("imageBase64");
						 }
						 addSignatureToAttachment(base64Signature, usercode, folderId, transferId, attachmentId, documentCategoryId, attachmentMeta.get("VIEW_NAME"));
						 canGenerateInternalDoc = true;
						 
						es.cls.fld.Folder folder = new es.cls.fld.Folder(folderId);
						if(folder.getAttribute("TYPE").equals("External_Draft")) {
							canGenerateInternalDoc = false;
							org.json.JSONObject generatedDoc = generateExternalCorrespondenceFromDraft(folderId);
							result.put("newDocId", generatedDoc.get("documentId"));
							result.put("newTransferId", generatedDoc.get("transferId"));
						}
						
					 }
					 else
					 {
						 result.put("Status", "Failure");
						 result.put("Message", clsStaticData.transKeyWord("cantAutoSignNonTemplateDocument", language));
					 }
				 }
				 else
				 {
					 result.put("Status", "Failure");
					 result.put("Message", clsStaticData.transKeyWord("noSignaturesToApprove", language));
				 }
			 }
		 }
		 else
		 {
			 result.put("Status", "Failure");
			 result.put("Message", clsStaticData.transKeyWord("noApprovePermission", language));
		 }
		 
		 if(canGenerateInternalDoc)
		 {
			 org.json.JSONObject generatedDoc = generateInternalCorrespondenceFromDraft(folderId);
			 result.put("newDocId", generatedDoc.get("documentId"));
			 result.put("newTransferId", generatedDoc.get("transferId"));
		 }
	 }
	 else
	 {
		 result.put("Status", "Failure");
		 result.put("Message", clsStaticData.transKeyWord("documentNotRegistered", language));
	 }
	 
	 return result.toString();
 }
 
 private String addSignatureToAttachment(String signatureBase64, String usercode, String documentId, String transferId, int attachmentId, String documentCategoryId, String templateView) throws Exception
 {
	 String result = "";
	 // Burn signature on bookmark
	 JSONArray template = CTSTemplate.getTemplatesByID(documentCategoryId);
	 if (template.length() > 0) {
		 
			org.json.JSONObject templateJObject = (org.json.JSONObject) template.get(0);
			String templatePath = (String) templateJObject.get("Path");

				ReplyTemplate replyTemplate = new ReplyTemplate();
				org.json.JSONObject keyValuesObj = replyTemplate.populateBookmarksAskeyValues(templatePath, documentId,
						documentCategoryId, templateView, null);

				JSONArray bookmarkKeys = keyValuesObj.getJSONArray("keys");
				JSONArray bookmarkValues = keyValuesObj.getJSONArray("values");

				File templateFile = new File(templatePath);
				com.aspose.words.Document doc = new com.aspose.words.Document(templateFile.getCanonicalPath());
				DocumentBuilder builder = new DocumentBuilder(doc);

				for (int i = 0; i < bookmarkKeys.length(); i++) {
					String key = bookmarkKeys.getString(i);
					String value = bookmarkValues.getString(i);

					builder.moveToBookmark(key);
					builder.insertHtml(value, true);
				}

				// Add signature
				builder.moveToBookmark("SIGNATURE");

				byte[] decodedImage = Base64.getDecoder().decode(signatureBase64);
				builder.insertImage(decodedImage);

				TmpFile tmpFile = TmpFile.createNew("signed", "pdf", true);
				doc.save(tmpFile.getFileObject().getCanonicalPath());

				ESDocRecord docRec = new ESDocRecord("CTS", "CTS_ATTACHMENT", String.valueOf(attachmentId));
				ESDoc[] docs = ESDoc.fromRecord(docRec);

				ESDoc lastDoc = null;
				for (ESDoc esdoc : docs) {
					lastDoc = esdoc;
				}
			 
				ESDocAPI docAPI = new ESDocAPI("dPortal", lastDoc.getLatestRevision().getId());
				ESDocParams docParams = new ESDocParams(tmpFile.getFileObject());
				docParams.setDocName(lastDoc.getDocName());
				docParams.setRevisionType(ESDocParams.REVISION_TYPE_MAJ);
				docParams.setUser(usercode);

			try {
				docAPI.lock();
				docAPI.addRevision(docParams);
				
				result = docAPI.getLatestRevision().getId();
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				docAPI.unlock();
			}
	 }
	 
	 return result;
 }
 
	private org.json.JSONObject generateInternalCorrespondenceFromDraft(String documentId) throws Exception {
		
		org.json.JSONObject jsonRet = null;
		DBUtil db = null;

		try {
			db = new DBUtil("CTS");
			db.setAutoCommit(false);

			jsonRet = new org.json.JSONObject();

			TransferDAO transferDao = new TransferDAO(db);
			LinkDAO linkDao = new LinkDAO(db);

			// close old transfer
			/*
			 * TransferInsertVO theVO = new TransferInsertVO();
			 * theVO.setTRANSFER_STATUS("Closed");
			 * theVO.setTRANSFER_NOTE("Create Outgoing From Internal");
			 * theVO.setCLOSEDBY_ID(token);
			 * transferDao.updateOneTransfers(theVO,
			 * Integer.valueOf(transferId));
			 */

			Correspondence.completeMainCorrespondence(documentId);

			Map<String, String> draftMetadata = new HashMap<String, String>();
			SqlTool.selectOneRecordToMap("CTS", "select * from csfolder where dkey = " + documentId, draftMetadata);

			Map<String, String> metadata = new HashMap<String, String>();
			metadata.put("LABEL", draftMetadata.get("LABEL"));
			metadata.put("TYPE", "Internal");
			metadata.put("PRIVACY", draftMetadata.get("PRIVACY"));
			metadata.put("PRIORITY", draftMetadata.get("PRIORITY"));
			metadata.put("SERVICE_TYPE", draftMetadata.get("SERVICE_TYPE"));
			metadata.put("BODY", draftMetadata.get("BODY"));
			metadata.put("STATUS", "Created");

			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

			String gregorianDate = dateFormat.format(cal.getTime());
			String hijriDate = RCJYManager.convertDateToHijri(gregorianDate);
			metadata.put("CREATION_DATE", gregorianDate);
			metadata.put("RECEIVE_DATE", gregorianDate);
			metadata.put("FOLDER_DUEDATE", gregorianDate);
			metadata.put("CREATION_DATE_HIJRI", hijriDate);
			metadata.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());

			String roleName = CurrentCTSPreferences.getUserDepartement();
			RoleAPI rapi = new RoleAPI(roleName);
			String orgId = String.valueOf(rapi.getRole().getRoleID());
			metadata.put("SOURCE", orgId);

			CorrespondenceBO correspondenceBO = new CorrespondenceBO();
			org.json.JSONObject newDocObj = correspondenceBO.createDraftCorrespondence(metadata);
			String newDocId = newDocObj.getString("documentId");
			
			correspondenceBO.registerDocument(newDocId, metadata, null, null, false);

			// link between the old and new documents
			LinkVO linkVO = new LinkVO();
			linkVO.setFOLDER_ID(newDocId);
			linkVO.setLINKED_FOLDER_ID(documentId);
			linkVO.setISLINKED("1");
			linkVO.setLINKED_FOLDER_TYPE("2");
			linkDao.createOneLink(linkVO);

			TransferInsertVO transferVO = new TransferInsertVO();
			DateFormat transferDateFormat = new SimpleDateFormat("HH:mm:ss");
			java.util.Date sysdate = new java.util.Date();

			transferVO.setFOLDER_ID(Integer.valueOf(newDocId));
			transferVO.setTRANSFER_TIME(transferDateFormat.format(cal.getTime()));
			transferVO.setTRANSFER_HIJRI_DATE(RCJYManager.getHijriDate(sysdate, "dd-mm-yyyy"));
			transferVO.setTRANSFER_PRIORITY("1");
			transferVO.setTRANSFER_TYPE("TO");
			transferVO.setTRANSFER_BY(CurrentESSession.getUserCode());
			transferVO.setISEXTERNAL(0);
			transferVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
			if (CurrentCTSPreferences.isDelegationMode()) {
				transferVO.setDELEGATE_FOR(CurrentESSession.getUserCode());
			}
			transferVO.setIS_NEW("1");
			transferVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
			transferVO.setTRANSFER_FROM_DEPT(CurrentCTSPreferences.getUserDepartement());
			transferVO.setTRANSFER_STATUS("Created");

			List<TransferInsertVO> transfers = new ArrayList<>();
			transfers.add(transferVO);
			int newTransferId = transferDao.createOneTransfers(transfers);

			db.commit();
			db.setAutoCommit(true);

			// add attachments
			Attachment att = new Attachment();
			List<Attachment> attRec = att.getAttachementByFoldIdOnly(documentId);

			if (attRec.size() > 0) {
				for (int i = 0; i < attRec.size(); i++) {
					Attachment a = new Attachment();

					a.setAttribute(Attachment.Table.FOLDERID, newDocId);
					if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
						a.setAttribute(Attachment.Table.TRANSFERID, "");
					} else {
						a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
					}

					a.setAttribute(Attachment.Table.TAG, attRec.get(i).getAttribute(Attachment.Table.TAG).toString());
					a.setAttribute(Attachment.Table.ATTACH_NAME,
							attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));
					String attachType = "";
					if (attRec.get(i).getAttribute(Attachment.Table.TAG).toString().equalsIgnoreCase("1S")) {
						attachType = "C";
					} else {
						attachType = "A";
					}
					a.setAttribute(Attachment.Table.ATTACH_TYPE, attachType);

					a.save();

					es.cls.doc.ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
					String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
					ESDocParams edp = new ESDocParams(sourceuri);
					a.attach(edp);
				}
			}

			jsonRet.put("transferId", newTransferId);
			jsonRet.put("documentId", newDocId);

			return jsonRet;
		} catch (Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}

	private org.json.JSONObject generateExternalCorrespondenceFromDraft(String documentId) throws Exception {
		
		org.json.JSONObject jsonRet = null;
		DBUtil db = null;
		
		try {
			CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
			db = new DBUtil("CTS");
			db.setAutoCommit(false);
			
			jsonRet = new org.json.JSONObject();
			
			TransferDAO transferDao = new TransferDAO(db);
			LinkDAO linkDao = new LinkDAO(db);
			
			String strSQL = "SELECT DKEY FROM "+ ctscService.getParam("CTSSCHEMANAME").getValue() +".CTS_TRANSFER WHERE FOLDER_ID = " + documentId;
			PreparedStatement ps = db.getConnection().prepareStatement(strSQL);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				// close old transfer
				 TransferInsertVO theVO = new TransferInsertVO();
				 theVO.setTRANSFER_STATUS("Closed");
				 theVO.setTRANSFER_NOTE("Create Outgoing From External_Draft");
				 theVO.setCLOSEDBY_ID(CurrentESSession.getUserCode());
				 transferDao.updateOneTransfers(theVO,rs.getInt("DKEY"));
			}
			
			Correspondence.completeMainCorrespondence(documentId);
			
			// createDraftCorrespondence
			Map<String, String> draftMetadata = new HashMap<String, String>();
			SqlTool.selectOneRecordToMap("CTS", "select * from csfolder where dkey = " + documentId, draftMetadata);
			
			Map<String, String> metadata = new HashMap<String, String>();
			metadata.put("LABEL", draftMetadata.get("LABEL"));
			metadata.put("TYPE", "Outgoing");
			metadata.put("PRIVACY", draftMetadata.get("PRIVACY"));
			metadata.put("PRIORITY", draftMetadata.get("PRIORITY"));
			metadata.put("SERVICE_TYPE", draftMetadata.get("SERVICE_TYPE"));
			metadata.put("BODY", draftMetadata.get("BODY"));
			metadata.put("STATUS", "Created");
			
			Calendar cal = Calendar.getInstance();
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
			
			String gregorianDate = dateFormat.format(cal.getTime());
			String hijriDate = RCJYManager.convertDateToHijri(gregorianDate);
			metadata.put("CREATION_DATE", gregorianDate);
			metadata.put("RECEIVE_DATE", gregorianDate);
			metadata.put("FOLDER_DUEDATE", gregorianDate);
			metadata.put("CREATION_DATE_HIJRI", hijriDate);
			metadata.put("CREATED_BY", CurrentCTSPreferences.getCtsUser());
			
			String roleName = CurrentCTSPreferences.getUserDepartement();
			RoleAPI rapi = new RoleAPI(roleName);
			String orgId = String.valueOf(rapi.getRole().getRoleID());
			metadata.put("SOURCE", orgId);
			
			CorrespondenceBO correspondenceBO = new CorrespondenceBO();
			org.json.JSONObject newDocObj = correspondenceBO.createDraftCorrespondence(metadata);
			String newDocId = newDocObj.getString("documentId");
			String newTransferId = newDocObj.getString("transferId");
			
			// registerDocumnet
			correspondenceBO.registerDocument(newDocId, metadata, null, null, false);
			
			// link between the old and new documents
			LinkVO linkVO = new LinkVO();
			linkVO.setFOLDER_ID(newDocId);
			linkVO.setLINKED_FOLDER_ID(documentId);
			linkVO.setISLINKED("1");
			linkVO.setLINKED_FOLDER_TYPE("2");
			linkDao.createOneLink(linkVO);
			
//			close old transfer			
			TransferInsertVO theVO = new TransferInsertVO();
			theVO.setTRANSFER_STATUS("Closed");
			theVO.setTRANSFER_NOTE("Create Outgoing From External_Draft");
			theVO.setCLOSEDBY_ID(CurrentESSession.getUserCode());
			transferDao.updateOneTransfers(theVO,Integer.parseInt(newTransferId));
			
//			sendTransfer
			TransferInsertVO transferVO = new TransferInsertVO();
			DateFormat transferDateFormat = new SimpleDateFormat("HH:mm:ss");
			java.util.Date sysdate = new java.util.Date();
			
			transferVO.setFOLDER_ID(Integer.valueOf(newDocId));
			transferVO.setPARENT_TRANSFER(newTransferId);
			transferVO.setTRANSFER_STATUS("Inbox");
			transferVO.setTRANSFER_TIME(transferDateFormat.format(cal.getTime()));
			transferVO.setTRANSFER_HIJRI_DATE(RCJYManager.getHijriDate(sysdate, "dd-mm-yyyy"));
			transferVO.setTRANSFER_PRIORITY("1");
			transferVO.setTRANSFER_TYPE("TO");
			transferVO.setTRANSFER_BY(CurrentESSession.getUserCode());
			transferVO.setISEXTERNAL(0);
			transferVO.setTRANSFER_FROM_ID(Integer.valueOf(CurrentESSession.getAttributeString("userkey", "")));
			if (CurrentCTSPreferences.isDelegationMode()) {
				transferVO.setDELEGATE_FOR(CurrentESSession.getUserCode());
			}
			transferVO.setIS_NEW("1");
			transferVO.setTRANSFER_FROM(CurrentESSession.getUserCode());
			transferVO.setTRANSFER_FROM_DEPT(CurrentCTSPreferences.getUserDepartement());
			RoleAPI fromRole = new RoleAPI(CurrentCTSPreferences.getUserDepartement());
			
			int destDept = SqlTool.selectOneInteger("CTS", "SELECT DEST_ID FROM "+schema+".EXTERNAL_DRAFT_DESTINATION WHERE ROLE_ID = " + fromRole.getRole().getRoleID());
			transferVO.setTRANSFER_TO_DEPT_ID(destDept);
			RoleAPI toRole = new RoleAPI(destDept);
			transferVO.setTRANSFER_TO_DEPT(toRole.getRole().getRoleName());
			
			List<TransferInsertVO> transfers = new ArrayList<>();
			transfers.add(transferVO);
			newTransferId = String.valueOf(transferDao.createOneTransfers(transfers));
			
			db.commit();
			db.setAutoCommit(true);
			
			// add attachments
			Attachment att = new Attachment();
			List<Attachment> attRec = att.getAttachementByFoldIdOnly(documentId);
			
			if (attRec.size() > 0) {
				for (int i = 0; i < attRec.size(); i++) {
					Attachment a = new Attachment();
					
					a.setAttribute(Attachment.Table.FOLDERID, newDocId);
					if (attRec.get(i).getAttribute(Attachment.Table.TRANSFERID) == "") {
						a.setAttribute(Attachment.Table.TRANSFERID, "");
					} else {
						a.setAttribute(Attachment.Table.TRANSFERID, newTransferId);
					}
					
					a.setAttribute(Attachment.Table.TAG, attRec.get(i).getAttribute(Attachment.Table.TAG).toString());
					a.setAttribute(Attachment.Table.ATTACH_NAME,
							attRec.get(i).getAttribute(Attachment.Table.ATTACH_NAME));
					String attachType = "";
					if (attRec.get(i).getAttribute(Attachment.Table.TAG).toString().equalsIgnoreCase("1S")) {
						attachType = "C";
					} else {
						attachType = "A";
					}
					a.setAttribute(Attachment.Table.ATTACH_TYPE, attachType);
					
					a.save();
					
					es.cls.doc.ESDocAPI[] docApi = attRec.get(i).getAttachedFiles();
					String sourceuri = docApi[0].getLatestRevision().getDocURI().toString();
					ESDocParams edp = new ESDocParams(sourceuri);
					a.attach(edp);
				}
			}
			
			jsonRet.put("transferId", newTransferId);
			jsonRet.put("documentId", newDocId);
			
			return jsonRet;
		} catch (Exception e) {
			e.printStackTrace();
			db.getConnection().rollback();
			db.setAutoCommit(true);
			throw new Exception();
		} finally {
			db.commit();
			db.setAutoCommit(true);
			DBUtil.close(db);
		}
	}
 
 private boolean checkApprovePermission(int documentId, int userId)
 {
		boolean hasPermission = false;
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String schema = ctscService.getParam("CTSSCHEMANAME").getValue();
		
		Map<String, Object> permissionsMetadata = new HashMap<String, Object>();
		SqlTool.selectOneRecordToMapObject("dPortal", "select ur.is_manager, r.type " + 
				"from csuser u  " + 
				"join "+schema+".cts_preferences p on u.usercode = p.user_name " + 
				"join csrole r on p.default_department = r.name " + 
				"join csuserroles ur on r.dkey = ur.rolekey and u.dkey = ur.userkey " + 
				"where u.dkey = " + userId, permissionsMetadata);
		
		boolean isManager = false;
		if(permissionsMetadata.get("IS_MANAGER") != null){
			if(permissionsMetadata.get("IS_MANAGER").toString().equals("1")) {
				isManager = true;
			}else {
				isManager = Boolean.valueOf(permissionsMetadata.get("IS_MANAGER").toString());
			}
		}
		
		int currentDeptType = 100; // By defualt max dept type
		if(permissionsMetadata.get("TYPE") != null)
		{
			currentDeptType = Integer.valueOf(permissionsMetadata.get("TYPE").toString());
		}
		
		int creatorDestType = SqlTool.selectOneInteger("dPortal",
				"select dr.destination_org_type from " + schema + ".DRAFT_DOCUMENT_ROUTING dr "
						+ " join csrole r on dr.org_type = r.type " + " join " + schema
						+ ".csfolder f on f.source = r.dkey where f.dkey = " + documentId);
		
		if (isManager && currentDeptType <= creatorDestType) {
			hasPermission = true;
		}

		return hasPermission;
 }
 
}
