package es.mail;

import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.ClientResponse;
import com.sun.jersey.api.client.WebResource;
import com.sun.jersey.api.client.config.ClientConfig;
import com.sun.jersey.api.client.config.DefaultClientConfig;

public class CTSSms {
	public static void sendSmsMessage(String userCode, String messageText) {
		try {
			ClientConfig config = new DefaultClientConfig();
			Client client = Client.create(config);

			WebResource webResource = client.resource("https://apis.deewan.sa/sms/v1/messages");

			// two params text, user code
			// get user mobile from csuser
			// get bearer auth code from csparam
			// get text from the table csparam or check there is a table for notification

			// Creating JSON object
			String inputJson = "{" + "\"messageText\":\"The SMS API has been operational\","
					+ "\"senderName\":\"CMS-TKM\"," + "\"messageType\":\"text\"," + "\"recipients\":\"966564609868\""
					+ "}";

			// Setting the Authorization header with Bearer token
			String bearerToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbiI6ImY1ZTg1NGY1M2E0ZGM3MjgzNDhkMDBhODg1MzY0ZjU5MGMwZmNjZGM5MGEyZWY5NzU2N2QxYTJjMjNhMzU4ZWYzNjc1OTY5YTcwOWFjZjZmNjAzNWVlMTVjY2NlNGE5MWZkYTUxNmRmZWNlNWE2NDE4OTdkZmNiMjNhZWIxNDhkMDQ5MGZhNGVlNmQ0NTM0MzcyNmQ4Yjg2MjFkY2RlZWEiLCJpYXQiOjE3MTk4MzM1MDcsImV4cCI6MzI5NzcxMzUwN30.V-pvh01TYEkaHAdMvbJBj1UYZ32fDQ8GTKoZVBgIkt0";
			ClientResponse response = webResource.type("application/json")
					.header("Authorization", "Bearer " + bearerToken).post(ClientResponse.class, inputJson);

			if (response.getStatus() != 200) {
				// logger the response
				throw new RuntimeException("Failed : HTTP error code : " + response.getStatus());
			}

			// logger the response
			String output = response.getEntity(String.class);
			System.out.println("Output from Server .... \n");
			System.out.println(output);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
