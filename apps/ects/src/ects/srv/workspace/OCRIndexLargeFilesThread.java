package ects.srv.workspace;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.json.JSONArray;
import org.json.JSONObject;

import com.aspose.pdf.Document;
import com.aspose.pdf.Page;

import ects.pdfjs.doc.ESDocAPI;
import ects.srv.util.Utility;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.driver.GETDOCS;

public class OCRIndexLargeFilesThread extends Thread {

	public void run(String csDocId,String csFolderId) {
		
			
			System.out.println("---OCR start on large File "+csDocId);
			Statement st  = null;
			Statement st1  = null;
			DBUtil dPortaldb = null;
			DBUtil CTSdb     = null;
			PreparedStatement updateStatement = null;
			ResultSet rs = null;
			Connection ConnectionDBPortal = null;
			Connection ConnectionDBCTS = null;
			 String url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "RootDirectoryPath", "");
			try {
				dPortaldb = new DBUtil("dPortal");
				CTSdb     = new DBUtil("CTS");
				
				ConnectionDBPortal = dPortaldb.getConnection();
				ConnectionDBCTS    = CTSdb.getConnection();
				
				
					String dkey = csDocId;
					String folderId =csFolderId;
				
					System.out.println("---get File -- ");
					ESDocAPI doc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+dkey);
					ESURI uri = new GETDOCS(doc.getURI());
					File originalfile = uri.getFileObject();
					
					
					Document pdfDocumentOriginal = new Document(originalfile.getAbsolutePath());
					
					int pageCount = 1;

					// Loop through all the pages
					for (Page pdfPage : pdfDocumentOriginal.getPages()) {
						// Create a new document
						Document newDocument = new Document();
						
						// Add page to the document
						newDocument.getPages().add(pdfPage);

						// Save as PDF
						File ocrFile = new File(url+"temp/"+"OCR_" + pageCount + "_out_"+dkey+ ".pdf");
						newDocument.save(ocrFile.getAbsolutePath());
						System.out.println("---pageCount -- "+pageCount);
						long kBytes=getFilesize(ocrFile.getAbsolutePath());
						if(ocrFile.exists() & kBytes>0 && kBytes<10240){
							
						 JSONObject jObj= OCRIndexSchedulerThread.OCRRequest(ocrFile,"1");
						 String error= (String) jObj.get("error");
						 if(error.equals("false")){
						 
							 String fileContent1= (String) jObj.get("data");
							  fileContent1 = unescape(fileContent1.toString());
							
							st1 = ConnectionDBCTS.createStatement();
							rs = st1.executeQuery("SELECT * FROM CTS_OCR WHERE FOLDER_ID = "+folderId);
							if(rs.next())
							{
								String sbOriginal = rs.getString("OCR") ;
								
								String newFileContent = fileContent1+" "+sbOriginal;
								
								updateStatement = ConnectionDBCTS.prepareStatement("UPDATE CTS_OCR SET OCR = ? WHERE FOLDER_ID =? ");
								updateStatement.setString(1, newFileContent);
								updateStatement.setString(2, folderId);
								updateStatement.execute();
								updateStatement.close();
							}
							else
							{
								updateStatement = ConnectionDBCTS.prepareStatement("INSERT INTO  CTS_OCR (DKEY , OCR,FOLDER_ID) VALUES(?,?,?)");
								updateStatement.setString(1, dkey);
								updateStatement.setString(2, fileContent1);
								updateStatement.setString(3, folderId);
								updateStatement.execute();
								updateStatement.close();
							}
						 
						 }
						 }
						 
						
						pageCount++;
					}
					
					
					
					updateStatement = ConnectionDBPortal.prepareStatement("UPDATE CSDOCS SET OCR = 2 WHERE DKEY = ?");
					updateStatement.setString(1, dkey);
					updateStatement.execute();
					updateStatement.close();
					if (st1 != null)
						st1.close();
					
		
				System.out.println("---OCR on large file end ");
				
			} 
			catch (Exception ex) {
				ex.printStackTrace();
				
			} finally {
				try {
					if(ConnectionDBCTS!=null)
						ConnectionDBCTS.close();
					
					if(ConnectionDBPortal!=null)
						ConnectionDBPortal.close();
					
					if (updateStatement != null)
						updateStatement.close();
					
					if (rs != null)
						rs.close();
					
					if (st != null)
						st.close();
					if (st1 != null)
						st1.close();
					
//					if(CTSdb != null)
//						DBUtil.close(CTSdb);
//					
//					if(dPortaldb != null)
//						DBUtil.close(dPortaldb);
				} catch ( SQLException e) {
					e.printStackTrace();
				}
			}
		
	}
	
	public  String unescape(String input) {
		String ss="";
		try{
		StringBuilder builder = new StringBuilder();

		int i = 0;
		while (i < input.length()) {
			char delimiter = input.charAt(i);
			i++; // consume letter or backslash

			if (delimiter == '\\' && i < input.length()) {

				// consume first after backslash
				char ch = input.charAt(i);
				i++;

				if (ch == '\\' || ch == '/' || ch == '"' || ch == '\'') {
					builder.append(ch);
				} else if (ch == 'n')
					builder.append('\n');
				else if (ch == 'r')
					builder.append('\r');
				else if (ch == 't')
					builder.append('\t');
				else if (ch == 'b')
					builder.append('\b');
				else if (ch == 'f')
					builder.append('\f');
				else if (ch == 'u') {

					StringBuilder hex = new StringBuilder();

					// expect 4 digits
					if (i + 4 > input.length()) {
						continue;
						// throw new RuntimeException("Not enough unicode digits! ");
					}
					for (char x : input.substring(i, i + 4).toCharArray()) {
						if (!Character.isLetterOrDigit(x)) {
							continue;
							// throw new RuntimeException("Bad character in unicode escape.");
						}
						hex.append(Character.toLowerCase(x));
					}
					i += 4; // consume those four digits.

					try{
					int code = Integer.parseInt(hex.toString(), 16);
					builder.append((char) code);
					}catch (Exception e) {
						e.printStackTrace();
					}
				
				} else {
					continue;
					// throw new RuntimeException("Illegal escape sequence: \\" + ch);
				}
			} else { // it's not a backslash, or it's the last character.
				builder.append(delimiter);
			}
		}
		
		ss=builder.toString();
		}
		catch (Exception e) {
			e.printStackTrace();
		}
		return ss;
	}
	
	public static long getFilesize(String fileName) {

        Path path = Paths.get(fileName);
        long kbytes=0;
        try {

            // size of a file (in bytes)
            long bytes = Files.size(path);
          
           kbytes=bytes / 1024;

        } catch (IOException e) {
            e.printStackTrace();
        }
	return kbytes;
	}
}
