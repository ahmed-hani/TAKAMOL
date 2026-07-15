package ects.pdfjs.Servlet;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.UUID;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.pool.TmpFile;
import es.cls.services.CTSCService;
import ects.pdfjs.annotations.AnnotationsBO;
import es.srv.core.ESServlet;

/**
 * Servlet implementation class FileUploadServlet
 */

public class EctsFileScanServletForViewer extends ESServlet {
       
	private static final long serialVersionUID = 1L;
	
	// location to store file uploaded
	private static final String UPLOAD_DIRECTORY = "tmp\\";

	// upload settings
	private static final int MEMORY_THRESHOLD 	= 1024 * 1024 * 3; 	// 3MB
	private static final int MAX_FILE_SIZE 		= 1024 * 1024 * 200; // 40MB
	private static final int MAX_REQUEST_SIZE	= 1024 * 1024 * 200; // 50MB

	/**
	 * Upon receiving file upload submission, parses the request to read
	 * upload data and saves the file on disk.
	 * @throws IOException 
	 */
	public void doPost(HttpServletRequest request,
			HttpServletResponse response) throws IOException {
		// checks if the request actually contains upload file
		if (!ServletFileUpload.isMultipartContent(request)) {
			// if not, we stop here
			PrintWriter writer = response.getWriter();
			writer.println("Error: Form must has enctype=multipart/form-data.");
			writer.flush();
			return;
		}

		String userCode = request.getParameter("userCode");
		String attachmentId = request.getParameter("attachmentId");
		String dkey = request.getParameter("dkey");
		String pageId = request.getParameter("pageId");
		String key = request.getParameter("key");
		
		
		
		
		
		 org.json.JSONObject jsonRet = new org.json.JSONObject();

		// configures upload settings
		DiskFileItemFactory factory = new DiskFileItemFactory();
		// sets memory threshold - beyond which files are stored in disk 
		factory.setSizeThreshold(MEMORY_THRESHOLD);
		// sets temporary location to store files
		factory.setRepository(new File(System.getProperty("java.io.tmpdir")));

		ServletFileUpload upload = new ServletFileUpload(factory);
		
		// sets maximum size of upload file
		upload.setFileSizeMax(MAX_FILE_SIZE);
		
		// sets maximum size of request (include file + form data)
		upload.setSizeMax(MAX_REQUEST_SIZE);


		 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
		 String uploadedFileLocation="";
		 String newFilename ="";
		 
		 
		File f = null;
		String fileEx =null;
		try {
			@SuppressWarnings("unchecked")
			List<FileItem> formItems = upload.parseRequest(request);
			if (formItems != null && formItems.size() > 0) {
				// iterates over form's fields
				for (FileItem item : formItems) {
					// processes only fields that are not form fields
					if (!item.isFormField()) {
				
						
						String fileName = item.getName();
						
					
						fileEx = fileName.substring(fileName.lastIndexOf("."));
						
						 String newFilenameBase = "Filetobemerged" + UUID.randomUUID().toString();
						   newFilename = newFilenameBase + fileEx;	
						  
						   uploadedFileLocation = url+UPLOAD_DIRECTORY + newFilename;
						
					
						f = new File(uploadedFileLocation);
						 item.write(f);
						
						 
						  
						
						
						
						
					}else{
						
						
					}
					
					

				}
				
				
				String newdkey="";
				  AnnotationsBO annotationsBO = new AnnotationsBO();
				try {
					newdkey=annotationsBO.insertFilePageById(Integer.parseInt(attachmentId), Integer.parseInt(dkey), Integer.parseInt(pageId), key, uploadedFileLocation,userCode,"Scanner");
				} catch (Exception e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				
				jsonRet.put("newdkey", newdkey);
				
				PrintWriter out = response.getWriter();
				response.setContentType("application/json");
				response.setCharacterEncoding("UTF-8");
				out.print(jsonRet);
				out.flush();
			
			}
			
		

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();

		}
		
		
		

	}

	

}