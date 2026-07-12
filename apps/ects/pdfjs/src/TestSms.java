
import java.net.URLEncoder;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.json.JSONArray;
import org.json.JSONObject;
import es.cls.core.clsStaticData;
import es.cls.services.CTSCService;
public class TestSms {

	public static void main(String[] args) {
		// TODO Auto-generated method stub

		
		try {
			sendSMS();
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
		
	}
	public static  void sendSMS() throws Exception
	{
			//CTSCService ctscService = null;
			//ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String urlService = "https://msbstg.moe.gov.sa/SMSRESTEndpoint/Service1.svc/SendMoheSMS";//ctscService.getParam("URLWEBSERVICESMS").getValue();
			String username ="Aamali";// ctscService.getParam("Username_Credentials").getValue();
			String password = "AamaliSMS8885@";//ctscService.getParam("Password_Credentials").getValue();
			JSONObject requestbody = new JSONObject();
			JSONArray ToNumber=new JSONArray();
			JSONObject Tolist = new JSONObject();
			String smsText = URLEncoder.encode("⁄“Ì“Ì „Ì·«œ √Â·« Ê”Â·« ›Ì Ê“«—… «· ⁄·Ì„ ", "UTF-8");
			requestbody.put("Sender", "MOE");
			requestbody.put("IsArabic", true);
			requestbody.put("CheckActivation", false);
			requestbody.put("Text", smsText);
			ToNumber.put("0581416341");
			Tolist.put("ToNumber",(Object)ToNumber);
			requestbody.put("ToList",Tolist);
			String json = requestbody.toString();
			HttpClient httpClient = HttpClientBuilder.create().build();
			try {
				
			    HttpPost request = new HttpPost(urlService);
			    StringEntity params = new StringEntity(json);
			    request.addHeader("content-type", "application/json; charset=utf-8");
			    request.addHeader("UserName", username);
			    request.addHeader("Password", password);
			    request.setEntity(params);

			    HttpResponse response = httpClient.execute(request);
			    int statusCode = response.getStatusLine().getStatusCode();  
			    System.out.print("statusCode : "+statusCode);
			    if (statusCode != 200) {
					throw new RuntimeException("Failed : HTTP error code : "
							+ statusCode);
				}
			} catch (Exception ex) {
			     ex.printStackTrace();
			} finally {
		}
	}
}
