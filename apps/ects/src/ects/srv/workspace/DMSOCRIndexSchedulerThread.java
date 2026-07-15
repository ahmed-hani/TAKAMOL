package ects.srv.workspace;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ects.pdfjs.doc.ESDocAPI;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.services.CTSCService;
import es.cls.uri.ESURI;
import es.cls.uri.driver.GETDOCS;
import v441.org.apache.http.HttpResponse;
import v441.org.apache.http.client.HttpClient;
import v441.org.apache.http.client.config.RequestConfig;
import v441.org.apache.http.client.methods.HttpPost;
import v441.org.apache.http.conn.ssl.NoopHostnameVerifier;
import v441.org.apache.http.conn.ssl.SSLContextBuilder;
import v441.org.apache.http.conn.ssl.TrustSelfSignedStrategy;
import v441.org.apache.http.entity.FileEntity;
import v441.org.apache.http.entity.StringEntity;
import v441.org.apache.http.impl.client.HttpClientBuilder;
import v441.org.apache.http.impl.client.HttpClients;
import v441.org.apache.http.util.EntityUtils;

public class DMSOCRIndexSchedulerThread extends Thread {

	public void run() {

		
		System.out.println("\n---OCR start First time");
		int t=1;
		while(1==1){
		System.out.println("\n---OCR start while loop Endless "+t);
		t++;
		DBUtil DMSdb     = null;
		PreparedStatement preparestatement = null;
		ResultSet rs = null;
		StringBuffer csdockeysb = new StringBuffer();
		 String Ocr_Server = "1";
		 CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String portalschema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		try {
			
			DMSdb     = new DBUtil("DMS");

			
			String query = " SELECT top 1 cd.dkey, hdl.dkey hdsdkey from prfprofiles pp, hdsdatalst hdl, "
					+ portalschema + ".csdocs cd  "
					+ "  where cd.recordkey = hdl.obj_dkey  and pp.prfcode = hdl.obj_tablename  "
					+ "  and  pp.prfdbtable = cd.TABLENAME collate Arabic_100_CI_AS and  Cd.DBNAME = 'DMS' AND Cd.OCR  IS NULL "
					+ " AND Cd.CURRENT_VERSION = 'true' and docname like '%.pdf' order by Cd.DKEY desc";
			System.out.println("\n----query "+query);
			preparestatement = DMSdb.getConnection().prepareStatement(query);
			rs = preparestatement.executeQuery();
			JSONArray arr = new JSONArray();
			
			List<String>  ocrList = new ArrayList<String>();
			
			int ct = 0;
			while (rs.next()) {
				
				String dkey = rs.getString("DKEY");
				String hdsdkey = rs.getString("hdsdkey");
				JSONObject obj = new JSONObject();
				obj.put("DKEY", dkey);
				obj.put("HDSDKEY", hdsdkey);
				arr.put(obj);
				ocrList.add(dkey);
				if (ct == 0) {
					csdockeysb.append(dkey);
				} else {
					csdockeysb.append(", ").append(dkey);
				}
				ct++;
			}
			preparestatement.close();
			if(ocrList.size()>0)
			{
				
					preparestatement = DMSdb.getConnection().prepareStatement("UPDATE "+ portalschema + ".CSDOCS SET OCR = ? WHERE DKEY IN (" + csdockeysb.toString() + ")");
					preparestatement.setInt(1, 1);
					preparestatement.executeUpdate();
					preparestatement.close();
				
				

			for (int i = 0; i < arr.length(); i++) {
				

				JSONObject attachmentOCR = arr.getJSONObject(i);
				String CsDocDkey = attachmentOCR.getString("DKEY");
				String hdsdkey = attachmentOCR.getString("HDSDKEY");
				
				System.out.println("\n---get File -- ");
				ESDocAPI doc = new ESDocAPI("getdocs:///DocMapCSDOCS.dPortal/"+CsDocDkey);
				ESURI uri = new GETDOCS(doc.getURI());
				File file = uri.getFileObject();
				long kBytes=getFilesize(file.getAbsolutePath());
				
				
				if(file.exists() & kBytes>0 && kBytes<10240){
					try{
						
						JSONObject jObj= OCRRequest(file,"1");
						 String errorCode= (String) jObj.get("errorCode");//if error is false- means no error,
						 String errorText= (String) jObj.get("errorText");//if error is 0- means OCR is down ,
						           
						 if(errorCode.equals("false")){
							
							 String fileContent1= (String) jObj.get("data");
							 fileContent1 = unescape(fileContent1.toString());
						
							fileContent1 = "~~~ " + CsDocDkey + " start ~~~ \n" + fileContent1 + "\n ~~~ " + CsDocDkey + " end ~~~";
							
							preparestatement = DMSdb.getConnection().prepareStatement("SELECT * FROM DMS_OCR WHERE HDSDKEY = " + hdsdkey);
							rs = preparestatement.executeQuery();
							if (rs.next()) {
								String sbOriginal = rs.getString("OCR");
								
								String newFileContent = fileContent1 + " " + sbOriginal;
								preparestatement.close();
								preparestatement = DMSdb.getConnection()
										.prepareStatement("UPDATE DMS_OCR SET OCR = ? WHERE HDSDKEY =? ");
								preparestatement.setString(1, newFileContent);
								preparestatement.setString(2, hdsdkey);
								 preparestatement.executeUpdate();
								preparestatement.close();
							} else {
								preparestatement.close();
								preparestatement = DMSdb.getConnection()
										.prepareStatement("INSERT INTO  DMS_OCR (DKEY , OCR,HDSDKEY) VALUES(?,?,?)");
								preparestatement.setString(1, CsDocDkey);
								preparestatement.setString(2, fileContent1);
								preparestatement.setString(3, hdsdkey);
								preparestatement.executeUpdate();
								preparestatement.close();
							}
							preparestatement = DMSdb.getConnection()
									.prepareStatement("UPDATE "+ portalschema + ".CSDOCS SET OCR = 2 WHERE DKEY = ?");
							preparestatement.setString(1, CsDocDkey);
							  preparestatement.executeUpdate();
							preparestatement.close();
							
						} else {
							
							preparestatement = DMSdb.getConnection()
									.prepareStatement("UPDATE "+ portalschema + ".CSDOCS SET OCR = ?,OCR_ERROR=? WHERE DKEY = ?");// Error Occured
							preparestatement.setString(1, errorCode);
							preparestatement.setString(2, errorText);
							preparestatement.setString(3, CsDocDkey);
							  preparestatement.executeUpdate();
							preparestatement.close();
							
						}
					}catch (Exception e) {
						e.printStackTrace();
						preparestatement = DMSdb.getConnection()
								.prepareStatement("UPDATE "+ portalschema + ".CSDOCS SET OCR = ?,OCR_ERROR=? WHERE DKEY = ?");
						 
						 preparestatement.setString(1, "7");
						 preparestatement.setString(2, "File Corrupted");
						 preparestatement.setString(3, CsDocDkey);
							
						 preparestatement.executeUpdate();
						 preparestatement.close();
						 
					}
						
					} else {
						preparestatement = DMSdb.getConnection().prepareStatement("UPDATE "+ portalschema + ".CSDOCS SET OCR = ?,OCR_ERROR=? WHERE DKEY = ?");
						preparestatement.setString(1, "5");// File size is more than 10 MB, Other scheduler will handle this
						preparestatement.setString(2, "FilesizeExceed: "+kBytes+" KB");
						preparestatement.setString(3, CsDocDkey);
						preparestatement.execute();
						preparestatement.close();
						
						//OCRIndexLargeFilesThread th = new OCRIndexLargeFilesThread();
						//th.run(dkey, hdsdkey);
						
					}
				
				
				System.out.println("---OCR end ");
				t++;
			
	
			
			}
			
			}else{
			 System.out.println("\n OCR Thread will wait for 5 minutes...");
		        
		        try {
		            // Convert 5 minutes to milliseconds
		            long waitTime = 5 * 60 * 1000;
		            Thread.sleep(waitTime);
		        } catch (InterruptedException e) {
		            e.printStackTrace();
		        }
		        
		        System.out.println("\n OCR Wait is over!");
		}
		
	
		}catch (Exception ex) {
				ex.printStackTrace();
				
			} finally {
				try {
					if(!csdockeysb.toString().isEmpty()){
					String query = " update "+ portalschema + ".CSDOCS set OCR=8,OCR_ERROR='Exception in main loop Occured'"
							+ " where DKEY IN (" + csdockeysb.toString() + ") and OCR=1 " ;
							
					preparestatement = DMSdb.getConnection().prepareStatement(query);
									preparestatement.executeUpdate();
									preparestatement.close();
					}
					if (preparestatement != null)
						preparestatement.close();
					
					if (rs != null)
						rs.close();
					
					if(DMSdb != null)
						DBUtil.close(DMSdb);
				
				} catch ( SQLException e) {
					e.printStackTrace();
				}
			}
		
	
		
			System.out.println("\n ---OCR While end ");
		}
	}

	public String unescape(String input) {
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
		long kbytes = 0;
		try {

			// size of a file (in bytes)
			long bytes = Files.size(path);

			kbytes = bytes / 1024;

		} catch (IOException e) {
			e.printStackTrace();
		}
		return kbytes;
	}
	


	public static JSONObject OCRRequest(File file,String ocrserver) throws UnsupportedEncodingException, JSONException {
		System.out.print("\n\n\n\n Sending OCR"+"\n\n\n");
		JSONObject accessTokenObj= getOCRToken(ocrserver);
		String accessTokenError= (String) accessTokenObj.get("errorText");
		String accessToken= (String) accessTokenObj.get("accessToken");
		String data="";
		 JSONObject jobj=new JSONObject();
		 if(!accessToken.equals("0")){
			
			try {
				 String Ocr_Url = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "Ocr_Url"+ocrserver, "");
				 
				 String urlParameters = "lang=paddle&format=text&string_response=false";
				  StringEntity params = new StringEntity(urlParameters);
				 
				HttpPost request=new HttpPost(Ocr_Url);
			
			    request.addHeader("Content-Type", "application/pdf");
			    request.addHeader("Authorization", "bearer "+accessToken);
			    request.addHeader("Accept-Charset", "UTF-8");
			    request.setEntity(params);
			    request.setEntity(new FileEntity(file));
			    RequestConfig.Builder requestBuilder = RequestConfig.custom();
			    requestBuilder.setConnectTimeout(3000);
			    requestBuilder.setConnectionRequestTimeout(3000);
			    requestBuilder.setSocketTimeout(600000);

			    HttpClientBuilder builder = HttpClientBuilder.create();     
			    builder.setDefaultRequestConfig(requestBuilder.build());
			    HttpClient client = builder.build();
			   /* HttpClient client = HttpClients
			            .custom()
			            .setSslcontext(new SSLContextBuilder().loadTrustMaterial(null, TrustSelfSignedStrategy.INSTANCE).build())
			            .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
			            .build();*/
			    
			    HttpResponse response = client.execute(request);
			    int statusCode = response.getStatusLine().getStatusCode();  
			 
			   
			    if (statusCode != 200) {
					//throw new RuntimeException("Failed : HTTP error code : "
					//		+ statusCode);
			    	String jsonss = EntityUtils.toString(response.getEntity());
			    	 jobj.put("errorCode", "3");
			    	 jobj.put("errorText", jsonss);
					  System.out.println("\n\n\n\n\n OCR jsonss Response Error:   "+jsonss+"\n\n\n");
				}else{
					
					String jsonss = EntityUtils.toString(response.getEntity());
					 //System.out.println("\n\n\n\n\n OCR jsonss Data:   "+jsonss+"\n\n\n");
					 JSONArray jArray = new JSONArray(jsonss);
					 boolean production=false;
					 if(production){
						 JSONArray jArray2 =  (JSONArray) jArray.get(0);
						 for (int i = 0; i < jArray2.length(); i++) {
							 data=data+(String) jArray2.get(i);
						 }
					 }else{
						 for (int i = 0; i < jArray.length(); i++) {
							 data=data+(String) jArray.get(i);
						 }
					 }
					
					
					 jobj.put("errorCode", "false");
					 jobj.put("errorText", "");
					  System.out.println("\n\n\n\n\n OCR jsonss Resposne Done:   \n\n\n");
					  
					 
				}
			} 
			catch (Exception ex) 
			{
				 jobj.put("errorCode", "3");
				 jobj.put("errorText", ex.getMessage());
			     ex.printStackTrace();
			} 
		 }else{
			 jobj.put("errorCode", "6");
			 jobj.put("errorText", accessTokenError);
		 }
		 jobj.put("data", data);
		return jobj;
	}

	public static JSONObject getOCRToken(String ocrserver) throws JSONException {
		String accessToken="";
		 JSONObject jobj=new JSONObject();
		try {
			
			 String Ocr_ClientId = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "Ocr_ClientId"+ocrserver, "");
			 String Ocr_ClientSecret = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "Ocr_ClientSecret"+ocrserver, "");
			 String Ocr_GetTokenURL = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "Ocr_GetTokenURL"+ocrserver, "");
			
			String urlParameters = "client_id="+Ocr_ClientId+"&client_secret="+Ocr_ClientSecret+"&grant_type=password"
					+ "&scope=IdentityServerApi&username=admin&password=P@$$w0rd1234";
		    HttpPost request = new HttpPost(Ocr_GetTokenURL);
			
		
		    StringEntity params = new StringEntity(urlParameters);
		    request.addHeader("Content-Type", "application/x-www-form-urlencoded");
		   
		    request.setEntity(params);
		    RequestConfig.Builder requestBuilder = RequestConfig.custom();
		    requestBuilder.setConnectTimeout(3000);
		    requestBuilder.setConnectionRequestTimeout(3000);

		    HttpClientBuilder builder = HttpClientBuilder.create();     
		    builder.setDefaultRequestConfig(requestBuilder.build());
		 //   HttpClient client = builder.build();
		    HttpClient client = HttpClients
		            .custom()
		            .setSslcontext(new SSLContextBuilder().loadTrustMaterial(null, TrustSelfSignedStrategy.INSTANCE).build())
		            .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
		            .build();
		    
		    HttpResponse response = client.execute(request);
		    int statusCode = response.getStatusLine().getStatusCode();  
		   
		    if (statusCode != 200) {
		    	String jsonss = EntityUtils.toString(response.getEntity());
				  System.out.println("\n\n\n\n\n OCR Token jsonss Error:   "+jsonss +"\n\n\n");
				  jobj.put("accessToken", "0");;
					 jobj.put("errorText", jsonss);
			}else{
				
				String jsonss = EntityUtils.toString(response.getEntity());
				System.out.println("\n\n\n\n\n jsonss:   "+jsonss +"\n\n\n");
				  JSONObject myObject = new JSONObject(jsonss);
				 accessToken=  (String) myObject.get("access_token");
				 jobj.put("accessToken", accessToken);
				 jobj.put("errorText", "");
			}
		} 
		catch (Exception ex) 
		{
		     ex.printStackTrace();
		     jobj.put("accessToken", "0");
			 jobj.put("errorText", ex.getMessage());
		} 
		
	return jobj;
	}
	
}
