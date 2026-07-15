package es.cls.ctsc.objects.model.sms;

import es.cls.ctsc.objects.model.http.HttpRequestUtil;
import es.cls.ctsc.objects.model.sms.dto.SmsMessage;

public class SmsService {

	private static final String BASE_URL = "https://apis.deewan.sa/sms/v1/messages";
	private static final String AUTH_TOKEN = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbiI6ImY1ZTg1NGY1M2E0ZGM3MjgzNDhkMDBhODg1MzY0ZjU5MGMwZmNjZGM5MGEyZWY5NzU2N2QxYTJjMjNhMzU4ZWYzNjc1OTY5YTcwOWFjZjZmNjAzNWVlMTVjY2NlNGE5MWZkYTUxNmRmZWNlNWE2NDE4OTdkZmNiMjNhZWIxNDhkMDQ5MGZhNGVlNmQ0NTM0MzcyNmQ4Yjg2MjFkY2RlZWEiLCJpYXQiOjE3MTk4MzM1MDcsImV4cCI6MzI5NzcxMzUwN30.V-pvh01TYEkaHAdMvbJBj1UYZ32fDQ8GTKoZVBgIkt0";
	private static final String SENDER_NAME = "CMS-TKM";
	private static final String MESSAGE_TYPE = "text";

	public static void sendSms(String message, String recipient) {

		// Create the JSON Payload
		SmsMessage smsMessage = new SmsMessage(message, SENDER_NAME, MESSAGE_TYPE, recipient);
		String jsonPayload = HttpRequestUtil.convertObjectToJson(smsMessage);

		// Perform Post Request
		HttpRequestUtil.performPostRequest(BASE_URL, jsonPayload, AUTH_TOKEN);
		
	}
	
}
