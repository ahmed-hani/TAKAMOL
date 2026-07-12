package es.cls.ctsc.objects.model;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.net.ssl.HttpsURLConnection;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.SqlTool;
import es.cls.services.CTSCService;

public class CTSSMSTask implements Runnable{
	
	private String type;
	private String data;
	
	public CTSSMSTask(String data, String type) {
		this.data = data;
		this.type = type;
	}
	
	@Override
	public void run() {
		if (type.equalsIgnoreCase("Transfer")) {
			sendSMS();
		} else {
			if (type.equalsIgnoreCase("FastReply")) {
				sendFastReplySMS();
			} else if (type.equalsIgnoreCase("Managers")) {
				sendSMSToManagers();
			} else if (type.equalsIgnoreCase("Delegation")) {
				sendDelegationSMS();
			}
		}
	}
	
	private void sendSMS()
	{
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		try
		{
			JSONObject jsonOb = new JSONObject(data);
			JSONArray jsonTransfers = jsonOb.getJSONArray("transfers");
			JSONObject jsonTrans = (JSONObject) jsonTransfers.get(0);

			String recId = jsonTrans.get("RecipientGctId").toString();
			String[] splitteddept = recId.split("_");
			recId = splitteddept[1];
			String isContact = "false";
			if(jsonTrans.has("RecipientIsContact"))
			{
				isContact = jsonTrans.get("RecipientIsContact").toString();
			}
			
			List<String> smsRecipients = new ArrayList<String>();
			if (isContact.equalsIgnoreCase("true")) {
				HashMap<String, String> meta = new HashMap<String, String>();
				SqlTool.selectOneRecordToMap("dPortal", "select srv_sms, mobile from CSUSER where dkey=" + recId, meta);

				String srvSms = meta.get("SRV_SMS");
				String mobile = meta.get("MOBILE");
				if (srvSms != null && srvSms.equalsIgnoreCase("true") && mobile != null){
					smsRecipients.add(mobile);
				}
			} else {
				List<String> recievers = CTSTransferEntity.getStructReceiversForStructure(recId);
				for (String user : recievers) 
				{

					HashMap<String, String> meta = new HashMap<String, String>();
					SqlTool.selectOneRecordToMap("dPortal", "select srv_sms, mobile from CSUSER where dkey= " + user, meta);

					String srvSms = meta.get("SRV_SMS");
					String mobile = meta.get("MOBILE");
					if (srvSms != null && srvSms.equalsIgnoreCase("true") && mobile != null) 
					{
						smsRecipients.add(mobile);
					}
				}
			}
		    
			if(smsRecipients.size() > 0)
			{
				String docId = jsonOb.get("document").toString();
				Map<String, String> corr = new HashMap<String, String>();
				SqlTool.selectOneRecordToMap("CTS",
						"SELECT is_reply_required, source as source_id, priority, reference_number,label,f.CREATION_DATE_HIJRI as creationDate,type,DECODE(type,'Incoming',(SELECT org_name_ar FROM cts_ext_organization WHERE dkey = f.source),(SELECT description_ar FROM "+portalSchema+".csrole WHERE dkey = f.source)) AS source "
								+ "FROM csfolder f " + " WHERE f.dkey =" + docId,
						corr);
				
				String priority = corr.get("PRIORITY");
				String source = corr.get("SOURCE_ID");
				String type = corr.get("TYPE");
				String isReplyRequired = corr.get("IS_REPLY_REQUIRED");
				
				String[] allowedSourcesArr = {"8545","8534","8526","8542","10473","8539","8537","8538"};
				List<String> allowedSources = Arrays.asList(allowedSourcesArr);
				if(isReplyRequired != null && priority != null && source != null && type != null && isReplyRequired.equals("1") && type.equalsIgnoreCase("Incoming") && !priority.equals("1") && allowedSources.contains(source))
				{
					String referenceNumber = corr.get("REFERENCE_NUMBER");
		            String sendingDept = corr.get("SOURCE");
		           
					for (String mobile : smsRecipients) {
						if(StringUtils.isNotEmpty(mobile))
						{
							String smsText = clsStaticData.transKeyWord("SMSInternalText", "AR");
							smsText = smsText.replaceAll("<reference_number>", referenceNumber);
							smsText = smsText.replaceAll("<transfer_from_dept>", sendingDept);

							Calendar cal = Calendar.getInstance();
							SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
							SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
							String gregorianDate = dateFormat.format(cal.getTime());
							String time = timeFormat.format(cal.getTime());
							String hijriDate = CTSUtilities.convertDateToHijri(gregorianDate);

							smsText = smsText.replaceAll("<transfer_date>", hijriDate + " " + time);

						//	smsText = URLEncoder.encode(smsText, "UTF-8");
							String guid = "7B918470389EC5FEE053653D500A513D";

							// String urlStr =
							// "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy?mobile="
							// + mobile
							// + "&msg=" + smsText + "&guid=" + guid +
							// "&userApp=38";
							String urlStr = "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy/Post";

							URL url = new URL(urlStr);
							Gson gson = new GsonBuilder().serializeNulls().create();

							SmsAttribute smsAttribute = new SmsAttribute();
							smsAttribute.setGuid(guid);
							smsAttribute.setMsg(smsText);
							smsAttribute.setMobile(mobile);
							smsAttribute.setUserApp("38");
							String json = gson.toJson(smsAttribute);
							HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
				 			conn.setDoOutput(true);
							conn.setRequestMethod("POST");
							conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
				            OutputStream os = conn.getOutputStream();
							os.write(json.getBytes());
							os.flush();
							os.close();
							BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));

							String output;
							System.out.println("Output from Server .... \n");
							while ((output = br.readLine()) != null) {
								System.out.println(output);
							}

							conn.disconnect();
						}
					}
				}
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
	}
	
	private void sendFastReplySMS()
	{
		try
		{
			JSONObject jsonOb = new JSONObject(data);
			
			String referenceNumber = jsonOb.getString("REFERENCE_NUMBER");
			
			String transferToUserId = null;
			if(jsonOb.has("TRANSFER_TO_USER_ID"))
			{
				transferToUserId = jsonOb.getString("TRANSFER_TO_USER_ID");
			}
			String transferToDeptId = jsonOb.getString("TRANSFER_TO_DEPT_ID");
			
			List<String> smsRecipients = new ArrayList<String>();
			if (transferToUserId != null) {
				HashMap<String, String> meta = new HashMap<String, String>();
				SqlTool.selectOneRecordToMap("dPortal", "select srv_sms, mobile from CSUSER where dkey=" + transferToDeptId, meta);
				
				String srvSms = meta.get("SRV_SMS");
				String mobile = meta.get("MOBILE");
				if (srvSms != null && srvSms.equalsIgnoreCase("true") && mobile != null){
					smsRecipients.add(mobile);
				}
			} else {
				List<String> recievers = CTSTransferEntity.getStructReceiversForStructure(transferToDeptId);
				for (String user : recievers) {
					
					HashMap<String, String> meta = new HashMap<String, String>();
					SqlTool.selectOneRecordToMap("dPortal", "select srv_sms, mobile from CSUSER where dkey= " + user, meta);
					
					String srvSms = meta.get("SRV_SMS");
					String mobile = meta.get("MOBILE");
					if (srvSms != null && srvSms.equalsIgnoreCase("true") && mobile != null) {
						smsRecipients.add(mobile);
					}
				}
			}
			
			if(smsRecipients.size() > 0)
			{
				try
				{
					for(String mobile : smsRecipients)
					{
						if(StringUtils.isNotEmpty(mobile))
						{
							String smsText = clsStaticData.transKeyWord("SMSFastReplyText", "AR");
							smsText = smsText.replaceAll("<reference_number>", referenceNumber);

							// smsText = URLEncoder.encode(smsText, "UTF-8");
							String guid = "7B918470389EC5FEE053653D500A513D";

							// String urlStr =
							// "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy?mobile="
							// + mobile
							// + "&msg=" + smsText + "&guid=" + guid +
							// "&userApp=38";
							String urlStr = "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy/Post";
							Gson gson = new GsonBuilder().serializeNulls().create();

							SmsAttribute smsAttribute = new SmsAttribute();
							smsAttribute.setGuid(guid);
							smsAttribute.setMsg(smsText);
							smsAttribute.setMobile(mobile);
							smsAttribute.setUserApp("38");
							String json = gson.toJson(smsAttribute);

							URL url = new URL(urlStr);

							HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
							conn.setDoOutput(true);
							conn.setRequestMethod("POST");
							conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
							OutputStream os = conn.getOutputStream();
							os.write(json.getBytes());
							os.flush();
							os.close();
							BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));

							String output;
							while ((output = br.readLine()) != null) {
								System.out.println(output);
							}

							conn.disconnect();
						}
					}
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
	private void sendSMSToManagers()  {
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
		DBUtil db = null;
		ResultSet rs = null;
		try {
			db = new DBUtil("dPortal");
			JSONObject jsonOb = new JSONObject(data);
			HashMap<String, String> roleList = new HashMap<String, String>();
			roleList = new Gson().fromJson(jsonOb.get("roles").toString(), HashMap.class);
			
			for (String role : roleList.keySet()) {
				System.out.println(role);
				
				String query = "select  " + 
						"U.MOBILE, " + 
						"R.DESCRIPTION_AR " + 
						"from  " + 
						""+portalSchema+".csuserroles UR  " + 
						"left join "+portalSchema+".csrole R on (R.dkey = UR.ROLEKEY)  " + 
						"left join "+portalSchema+".CSUSER U on (U.dkey = UR.USERKEY) " + 
						"where  " + 
						"UR.IS_MANAGER = 'true'  " + 
						"and U.SRV_SMS = 'true' " + 
						"and U.MOBILE is not null " + 
						"and R.name='"+role+"'";
				
				rs = db.execQuery(query);
				
				while (rs.next()) {
					String smsText = clsStaticData.transKeyWord("SMSToManagers", "AR");
					smsText = smsText.replaceAll("<dept>", rs.getString("DESCRIPTION_AR"));
					smsText = smsText.replaceAll("<number>", roleList.get(role));
					String guid = "7B918470389EC5FEE053653D500A513D";
					
					String urlStr = "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy/Post";
					Gson gson = new GsonBuilder().serializeNulls().create();

					SmsAttribute smsAttribute = new SmsAttribute();
					smsAttribute.setGuid(guid);
					smsAttribute.setMsg(smsText);
					smsAttribute.setMobile(rs.getString("MOBILE"));
					smsAttribute.setUserApp("38");
					String json = gson.toJson(smsAttribute);

					URL url = new URL(urlStr);

					HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
					conn.setDoOutput(true);
					conn.setRequestMethod("POST");
					conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
					OutputStream os = conn.getOutputStream();
					os.write(json.getBytes());
					os.flush();
					os.close();
					BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));

					
				}
				
			}

		}catch (Exception ex) {
			ex.printStackTrace();
		}
		finally {
			DBUtil.close(db);
			DBUtil.closeRS(rs);
		}
	}
	
	private void sendDelegationSMS() {
		try {
			JSONObject jsonOb = new JSONObject(data);
			
			String fromUserCode = jsonOb.getString("FROM_USER_CODE");
			String toUserCode = jsonOb.getString("TO_USER_CODE");
			String toUserId = jsonOb.getString("TO_USER_ID");
			String startHijriDate = jsonOb.getString("START_HIGRI_DATE");
			String endHijriDate = jsonOb.getString("END_HIGRI_DATE");
			if(endHijriDate == null || "".equals(endHijriDate)) {
				endHijriDate = "€Ì— „Õœœ";
			}
			String type = jsonOb.getString("TYPE");
			
			List<String> smsRecipients = new ArrayList<String>();
			HashMap<String, String> meta = new HashMap<String, String>();
			SqlTool.selectOneRecordToMap("dPortal", "select srv_sms, mobile from CSUSER where dkey=" + toUserId, meta);
			
			String srvSms = meta.get("SRV_SMS");
			String mobile = meta.get("MOBILE");
			if (srvSms != null && srvSms.equalsIgnoreCase("true") && mobile != null){
				smsRecipients.add(mobile);
			}
			
			if(smsRecipients.size() > 0) {
				try {
					for(String recipientMobile : smsRecipients) {
						if(StringUtils.isNotEmpty(mobile)) {
							String smsText = "‰Êœ «‘⁄«—ﬂ «‰Â  „  ›ÊÌ÷ﬂ „‰ ﬁ»· " + fromUserCode + " „‰  «—ÌŒ " + startHijriDate + " «·Ï  «—ÌŒ " + endHijriDate;

							// smsText = URLEncoder.encode(smsText, "UTF-8");
							String guid = "7B918470389EC5FEE053653D500A513D";
							
							String urlStr = "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy/Post";
							Gson gson = new GsonBuilder().serializeNulls().create();

							SmsAttribute smsAttribute = new SmsAttribute();
							smsAttribute.setGuid(guid);
							smsAttribute.setMsg(smsText);
							smsAttribute.setMobile(recipientMobile);
							smsAttribute.setUserApp("38");
							String json = gson.toJson(smsAttribute);

							URL url = new URL(urlStr);

							HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();
							conn.setDoOutput(true);
							conn.setRequestMethod("POST");
							conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
							OutputStream os = conn.getOutputStream();
							os.write(json.getBytes());
							os.flush();
							os.close();
							BufferedReader br = new BufferedReader(new InputStreamReader((conn.getInputStream())));

							String output;
							while ((output = br.readLine()) != null) {
								System.out.println(output);
							}

							conn.disconnect();
						}
					}
				} catch (Exception ex) {
					ex.printStackTrace();
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
	}
}
