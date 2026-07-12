package es.cls.ctsc.objects.model.http;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.util.EntityUtils;
import org.codehaus.jackson.map.ObjectMapper;

@SuppressWarnings("deprecation")
public class HttpRequestUtil {

	private static final ObjectMapper objectMapper = new ObjectMapper(); 

	public static String performGetRequest(String url) {
		HttpClient httpClient = null;
		String responseBody = null;
		try {
			System.out.println("URL GET: " + url);

			httpClient = new DefaultHttpClient();
			HttpGet httpGet = new HttpGet(url);

			// Set headers
			httpGet.setHeader("Accept", "application/json");

			// Execute the request
			HttpResponse response = httpClient.execute(httpGet);

			// Process the response
			int statusCode = response.getStatusLine().getStatusCode();
			System.out.println("Response status: " + statusCode);

			HttpEntity responseEntity = response.getEntity();
			responseBody = responseEntity != null ? EntityUtils.toString(responseEntity) : null;

			System.out.println("Response body: " + responseBody);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (httpClient != null) {
				httpClient.getConnectionManager().shutdown();
			}
		}
		return responseBody;
	}

	public static String performPostRequest(String url, String jsonPayload, String authToken) {
		HttpClient httpClient = null;
		String responseBody = null;
		try {
			System.out.println("URL POST: " + url);
			System.out.println("POST JSON Payload: " + jsonPayload);
			
			httpClient = new DefaultHttpClient();
			HttpPost httpPost = new HttpPost(url);

			// Set headers
			httpPost.setHeader("Content-Type", "application/json");
			
			// Set Authorization if authToken is not null 
			if (authToken != null && !authToken.isEmpty()) {
	            httpPost.setHeader("Authorization", authToken);
	        }

			// Set the payload as the request body
			StringEntity entity = new StringEntity(jsonPayload, "UTF-8");
			httpPost.setEntity(entity);

			// Execute the request
			HttpResponse response = httpClient.execute(httpPost);

			// Process the response
			int statusCode = response.getStatusLine().getStatusCode();
			System.out.println("Response status: " + statusCode);

			HttpEntity responseEntity = response.getEntity();
			responseBody = responseEntity != null ? EntityUtils.toString(responseEntity) : null;

			System.out.println("Response body: " + responseBody);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (httpClient != null) {
				httpClient.getConnectionManager().shutdown();
			}
		}
		return responseBody;
	}
	
	public static String convertObjectToJson(Object object)  {
		try {
			return objectMapper.writeValueAsString(object);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return null;
	}
}
