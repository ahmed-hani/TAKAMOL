package es.Webservice;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.util.List;

import javax.net.ssl.HttpsURLConnection;
import javax.xml.rpc.ServiceException;

import org.apache.axis.message.MessageElement;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocDataRequest;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocDataRsponse;
import org.datacontract.schemas._2004._07.DocSystem_Bll.DocDtataDetils;
import org.json.JSONObject;
import org.json.simple.JSONArray;
import org.tempuri.AmarahServiceLocator;
import org.tempuri.CreateNewDocWebLocator;
import org.tempuri.DocWebServiceLocator;
import org.tempuri.GetDocDataLocator;
import org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.ws.DocumentLifeCycleInfo;
import es.ws.DocumentLifeCycleList;
import es.ws.ServiceResponse;

public class WebserviceTracking {
	public org.json.JSONArray maka(String external) throws Exception {
		org.json.JSONArray responsejars = new org.json.JSONArray();
		try {
			String urlPath = "https://wsrv-local.holymakkah.gov.sa/corr_integ/integ/Default/SearchCorr?makkah_ref="
					+ external;
			URL url = new URL(urlPath);

			HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
			String encoded = java.util.Base64.getEncoder()
					.encodeToString(("momracorr:848cadb4e496b09494d17b5eee5bb765").getBytes(StandardCharsets.UTF_8)); // Java
			conn.setRequestProperty("Authorization", "Basic " + encoded);
			conn.setConnectTimeout(20000);
			conn.setDoOutput(true);
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("User-Agent", "Mozilla/5.0");
			conn.setRequestProperty("Content-Type", "application/json");

			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
			String output;
			String reponsedata = "";
			while ((output = br.readLine()) != null) {

				reponsedata = reponsedata.concat(output);
			}
			conn.disconnect();

			JSONObject jsonObj = new JSONObject(reponsedata);

			JSONObject response = jsonObj.getJSONObject("return_value");

			int code = (int) jsonObj.get("code");
			if (code == 200) {
				JSONObject obj = new JSONObject();
				obj.put("external", external);
				obj.put("DEPT_NAME", response.getString("ReceivingEntity"));
				obj.put("DOCSTAT_NAME", response.getString("Status"));
				obj.put("TRN_DATE", response.getString("CreatedDate"));

				responsejars.put(obj);

			}

		} catch (MalformedURLException e) {

			e.printStackTrace();

		} catch (IOException e) {

			e.printStackTrace();

		} catch (Exception e) {

			e.printStackTrace();

		}
		return responsejars;

	}

	public org.json.JSONArray alriyad(String external) throws Exception {
		org.json.JSONArray responsejars = new org.json.JSONArray();

		try {
			int index = external.indexOf("/");
			if (index > 0) {
				external = external.substring(0, index);

			}
			String UserName = "MOMRA";
			String Password = "M0m3@";
			String token = "";
			String urlPath = "http://10.120.26.4:8088/RM/RestWS/CTS/getVisualTracking?ReferenceNumber=" + external;
			URL url = new URL(urlPath);

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(20000);
			conn.setDoOutput(true);
			conn.setRequestMethod("GET");
			conn.setRequestProperty("User-Agent", "Mozilla/5.0");
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("UserName", UserName);
			conn.setRequestProperty("Password", Password);
			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
			String output;
			String reponsedata = "";
			while ((output = br.readLine()) != null) {

				reponsedata = reponsedata.concat(output);
			}
			conn.disconnect();

			JSONObject jsonObj = new JSONObject(reponsedata);

			org.json.JSONArray responses = jsonObj.getJSONArray("TransactionFullInfo");

			boolean success = (boolean) jsonObj.get("isSuccess");
			if (success == true) {
				if (responses != null) {
					for (int i = 0; i < responses.length(); i++) {
						JSONObject response = responses.getJSONObject(i);
						JSONObject obj = new JSONObject();
						String action_AR = response.getString("action_AR");
						String trans_TYPE_AR = response.getString("trans_TYPE_AR");
						String transaction_DATE_FULL = response.getString("transaction_DATE_FULL");
						String to_DEPARTMENT_AR = response.getString("to_DEPARTMENT_AR");
						String department_AR = response.getString("department_AR");
						String executer_AR = response.getString("executer_AR");
						obj.put("external", external);
						obj.put("DEPT_NAME", response.getString("to_DEPARTMENT_AR"));
						obj.put("DOCSTAT_NAME", action_AR + " / " + trans_TYPE_AR);
						obj.put("TRN_DATE", transaction_DATE_FULL);

						responsejars.put(obj);
					}

				}
			}
		} catch (MalformedURLException e) {

			e.printStackTrace();

		} catch (IOException e) {

			e.printStackTrace();

		} catch (Exception e) {

			e.printStackTrace();

		}
		return responsejars;
	}

	public org.json.JSONArray alhasa(String external) throws Exception {

		int externalnum = Integer.parseInt(external);
		org.json.JSONArray responsejars = new org.json.JSONArray();

		DocDataRequest docDataRequest = new DocDataRequest();
		docDataRequest.setDocno(externalnum);
		GetDocDataLocator sl = new GetDocDataLocator();
		try {
			DocDataRsponse[] dataRsponse = sl.getBasicHttpBinding_IGetDocData().getDocDataSVC(docDataRequest);
			if (dataRsponse != null) {

				for (DocDataRsponse ss : dataRsponse) {
					DocDtataDetils[] docDtataDetils = ss.getDocDtataDetils();
					if (docDtataDetils != null) {
						for (DocDtataDetils docDtataDetil : docDtataDetils) {
							docDtataDetil.getDEPT_NAME();
							JSONObject obj = new JSONObject();
							obj.put("external", external);
							obj.put("DEPT_NAME", docDtataDetil.getDEPT_NAME());
							obj.put("DOCSTAT_NAME", docDtataDetil.getDOCSTAT_NAME());
							obj.put("TRN_DATE", docDtataDetil.getTRN_DATE());

							responsejars.put(obj);

						}
					}
				}
			}

		} catch (RemoteException | ServiceException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return responsejars;

	}

	private String callToken() throws Exception {
		String urlLogin = "http://172.25.25.151/MOMRA_Services_v1.1/api/Receiver/Login";
		// String urlLogin
		// ="https://aes.ars.gov.sa/MOMRA_Services_v1.1/api/Receiver/Login";
		String UserName = "momra";
		String Password = "P@ssw0rd";
		String token = null;
		try {

			URL url = new URL(urlLogin);

			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/json");
			conn.setRequestProperty("UserName", UserName);
			conn.setRequestProperty("Password", Password);
			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
			String output;
			String reponsedata = "";
			while ((output = br.readLine()) != null) {
				reponsedata = reponsedata.concat(output);
			}
			conn.disconnect();

			JSONObject jsonObj = new JSONObject(reponsedata);
			JSONObject response = jsonObj.getJSONObject("response");
			boolean success = (boolean) response.get("isSuccess");

			if (success == true) {
				token = (String) jsonObj.get("Token");

			}

		} catch (Exception e) {

			e.printStackTrace();

		}
		return token;

	}

	public org.json.JSONArray aseer(String external) throws Exception {
		org.json.JSONArray responsejars = new org.json.JSONArray();
		/// String urlUpload
		/// ="https://aes.ars.gov.sa/MOMRA_Services_v1.1/api/Receiver/getVisualTracking";
		String urlUpload = "http://172.25.25.151/MOMRA_Services_v1.1/api/Receiver/getVisualTracking";
		try {
			String token = callToken();
			JSONObject data = new JSONObject();
			data.put("CorrespondenceType", 1);
			data.put("ReferenceNumber", external);
			String input = data.toString();
			URL url = new URL(urlUpload);
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setConnectTimeout(20000);
			conn.setDoOutput(true);
			conn.setRequestMethod("POST");
			conn.setRequestProperty("User-Agent", "Mozilla/5.0");
			conn.setRequestProperty("Content-Type", "application/json");

			conn.setRequestProperty("Token", token);

			DataOutputStream wr = new DataOutputStream(conn.getOutputStream());
			BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(wr, "UTF-8"));
			writer.write(input);
			writer.flush();

			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : " + conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));
			String output;
			String reponsedata = "";
			while ((output = br.readLine()) != null) {

				reponsedata = reponsedata.concat(output);
			}
			conn.disconnect();
			JSONObject jsonObj = new JSONObject(reponsedata);
			JSONObject responsee = jsonObj.getJSONObject("response");
			boolean success = (boolean) responsee.get("isSuccess");
			String errorDescription = (String) responsee.get("errorDescription");

			org.json.JSONArray responses = jsonObj.getJSONArray("Metadata");

			if (success == true && !errorDescription.equalsIgnoreCase("No Data Found")) {
				if (responses != null) {
					for (int i = 0; i < responses.length(); i++) {
						JSONObject response = responses.getJSONObject(i);
						JSONObject obj = new JSONObject();
						obj.put("external", external);
						obj.put("DEPT_NAME", response.getString("Status"));
						obj.put("DOCSTAT_NAME", response.getString("Status"));
						obj.put("TRN_DATE", "");

						responsejars.put(obj);
					}

				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return responsejars;

	}

	public org.json.JSONArray emptydata(String external) throws Exception {

		org.json.JSONArray responsejars = new org.json.JSONArray();

		try {
			for (int i = 0; i < 3; i++) {
				JSONObject obj = new JSONObject();
				obj.put("external", "external");
				obj.put("DEPT_NAME", "DEPT_NAME");
				obj.put("DOCSTAT_NAME", "DOCSTAT_NAME");
				obj.put("TRN_DATE", "TRN_DATE");

				responsejars.put(obj);

			}
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return responsejars;

	}

	
	
	public org.json.JSONArray Jeddah (String external) throws Exception {
		
		org.json.JSONArray responsejars = new org.json.JSONArray();

		AmarahServiceLocator loc = new AmarahServiceLocator();
		
		String[] info = external.split("/");
		
		if (info.length == 2) {
			//ServiceResponse resp = loc.getAmarahServiceSoap().getExDocumentLifeCycle("momra", "momratest", info[0], info[1]);
			DocumentLifeCycleList l = (DocumentLifeCycleList) loc.getAmarahServiceSoap().getExDocumentLifeCycle("momra", "QAm65NVA", info[0], info[1]);
			System.out.println(" getExDocumentLifeCycle " + l.getError_code() + " " + l.getError_description() + " " + l.getError_description_ar());
			if (l.isSuccess()) { 
				DocumentLifeCycleInfo[] infoL = l.getDocumentInfoList();
				
				for (DocumentLifeCycleInfo documentLifeCycleInfo : infoL) {
					System.out.println(documentLifeCycleInfo.getDepartment_en());
					
					JSONObject obj = new JSONObject();
					obj.put("external", external);
					obj.put("DEPT_NAME", documentLifeCycleInfo.getDepartment_ar() );
					obj.put("DOCSTAT_NAME", documentLifeCycleInfo.getTrans_type_ar());
					obj.put("TRN_DATE", documentLifeCycleInfo.getTransaction_hijri_date());
					responsejars.put(obj);
				}
			}
		}
		return responsejars;
		
	}

		
	public org.json.JSONArray Damam(String external) throws Exception {

		org.json.JSONArray responsejars = new org.json.JSONArray();

		DocWebServiceLocator sl = new DocWebServiceLocator();
		try {

			GetDocvMomraHistoryResponseGetDocvMomraHistoryResult docvMomraHistoryResult = sl.getDocWebServiceSoap()
					.getDocvMomraHistory(external);

			System.out.println("222");
			// docvMomraHistoryResult.
			MessageElement[] elements = docvMomraHistoryResult.get_any();

			MessageElement o1 = elements[1];
			List o2 = o1.getChildren();
			MessageElement o3 = (MessageElement) o2.get(0);
			List o4 = o3.getChildren();
			for (Object object : o4) {
				MessageElement o5 = (MessageElement) object;
				List o6 = o5.getChildren();
				JSONObject obj = new JSONObject();
				for (Object object2 : o6) {
					MessageElement o7 = (MessageElement) object2;

					obj.put("external", external);

					if (o7.getName().equals("Deptname")) {
						obj.put("DEPT_NAME", o7.getChildren().get(0).toString());
					}

					if (o7.getName().equals("TransStat")) {
						obj.put("DOCSTAT_NAME", o7.getChildren().get(0).toString());
					}

					if (o7.getName().equals("TransDateh")) {
						obj.put("TRN_DATE", o7.getChildren().get(0).toString());
					}

					
				}
				
				responsejars.put(obj);
			}

		} catch (RemoteException | ServiceException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return responsejars;

	}}
