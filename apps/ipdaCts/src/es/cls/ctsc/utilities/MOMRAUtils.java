package es.cls.ctsc.utilities;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringWriter;
import java.net.URL;
import java.nio.charset.Charset;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Hashtable;
import java.util.List;
import java.util.Random;

import javax.net.ssl.HttpsURLConnection;

import org.apache.commons.lang.StringUtils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.transaction.RecordSet;
import es.cls.ctsc.objects.model.CTSUtilities;
import es.cls.ctsc.objects.model.SmsAttribute;
import es.cls.pki.PKICipherAES;
import es.cls.services.CTSCService;

public class MOMRAUtils {

	/**
	 * Fake data until we set agencyId in the session.
	 * @param departmentName
	 * @return
	 */
	public static long getRoleAgency(String departmentName)
	{
		DBUtil db =  null;
		ResultSet rs = null;
		Long agency= null;
		try
		{
			db = new DBUtil("dPortal");
			rs = db.execQuery("select agency_code from csrole where name = '"+departmentName+"'");
			
			while(rs.next())
			{
				agency = rs.getLong("agency_code");
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return agency;
	}
	
	/**
	 * Fake data until we set main department in the session.
	 * @param departmentName
	 * @return
	 */
	public static String getUserMainDepartment(String usercode)
	{
		return "Minister";
	}
	
//	public static boolean isAllowed(String documentId , String transferId)
//	{
//		boolean result = false;
//		StringBuffer sb = new StringBuffer();
//		sb.append("SELECT * FROM CTS_TRANSFER WHERE 1 =1 ");
//		if(!documentId.isEmpty())
//		{
//			sb.append(" AND FOLDER_ID = "+documentId);
//		}
//		if(!transferId.isEmpty())
//		{
//			sb.append( "and dkey = "+transferId);
//		}
//  		if(!(( "true".equals(CurrentESSession.getAttributeString(" ACCESS_ALL", ""))) ||  ("1".equals(CurrentESSession.getAttributeString("ACCESS_ALL", ""))))){
//		sb.append(" and (TRANSFER_FROM_DEPT in ("+CurrentESSession.getAttributeString("ctsDepartments", "")+")");
//		sb.append(" OR TRANSFER_TO_DEPT IN ("+CurrentESSession.getAttributeString("ctsDepartments", "")+"))");
//		}
//		int i = SqlTool.execute("CTS", sb.toString());
//		if(i!=0)
//		{
//			result = true;
//		}
//		return result;
//	}
	public static boolean isDepartmentBelongToSecretOffice(String usercode)
	{
		boolean isBelong = false;
		 
		DBUtil db =  null;
		ResultSet rs = null;
		String rec_exists= null;
		try
		{
			db = new DBUtil("dPortal");
		//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
		String  name =	"select case when exists (select us.* from  CSUSERROLES us   join  CSUSER  "
				+ "  u  on  u.dkey = us.USERKEY   join  CSROLE  r  on  r.dkey = us.rolekey   where   r.name ='8'   and u.dkey"
				+ "  = '"+usercode+"' ) then 'Y' else 'N' end as rec_exists from dual" ;
		rs = db.execQuery(name);
			while(rs.next())
			{
				rec_exists = rs.getString("rec_exists");
			}
			
			if(rec_exists.equalsIgnoreCase("Y"))
			{
				isBelong =  true;
			}
			else
			{
				isBelong =  false;
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
	 
	
	return isBelong;
}
	
	public static boolean isDepartmentBelongToGenerealConsultant(String usercode)
	{
		boolean isBelong = false;
		 
		DBUtil db =  null;
		ResultSet rs = null;
		String rec_exists= null;
		try
		{
			db = new DBUtil("dPortal");
		//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
		String  name =	"select case when exists (select us.* from  CSUSERROLES us   join  CSUSER  "
				+ "  u  on  u.dkey = us.USERKEY   join  CSROLE  r  on  r.dkey = us.rolekey   where   r.name ='400'   and u.dkey"
				+ "  = '"+usercode+"' ) then 'Y' else 'N' end as rec_exists from dual" ;
		rs = db.execQuery(name);
			while(rs.next())
			{
				rec_exists = rs.getString("rec_exists");
			}
			
			if(rec_exists.equalsIgnoreCase("Y"))
			{
				isBelong =  true;
			}
			else
			{
				isBelong =  false;
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
	 
	
	return isBelong;
}
	
	
	public static boolean isUserBelongToMinistryOffice(String usercode)
	{
		boolean isBelong = false;
		 
		DBUtil db =  null;
		ResultSet rs = null;
		String rec_exists= null;
		try
		{
			db = new DBUtil("dPortal");
		//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
		String  name =	"select case when exists (select us.* from  CSUSERROLES us   join  CSUSER  "
				+ "  u  on  u.dkey = us.USERKEY   join  CSROLE  r  on  r.dkey = us.rolekey   where   r.agency_code ='2'   and u.dkey"
				+ "  = '"+usercode+"' ) then 'Y' else 'N' end as rec_exists from dual" ;
		rs = db.execQuery(name);
			while(rs.next())
			{
				rec_exists = rs.getString("rec_exists");
			}
			
			if(rec_exists.equalsIgnoreCase("Y"))
			{
				isBelong =  true;
			}
			else
			{
				isBelong =  false;
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
	 
	
	return isBelong;
}
	
	public static boolean isDepartmentBelongToMinistryOffice(String departmentCode)
	{
		boolean isBelong = false;
		if(departmentCode== "2")
		{
			isBelong =  true;
		}
		else
		{
			DBUtil db =  null;
			ResultSet rs = null;
			String agency= null;
			try
			{
				db = new DBUtil("dPortal");
				rs = db.execQuery("select agency_code from csrole where name = '"+departmentCode+"'");
				
				while(rs.next())
				{
					agency = rs.getString("agency_code");
				}
				if(agency==null){
					agency="false";
				}
				if(agency.trim().equalsIgnoreCase("2"))
				{
					isBelong =  true;
				}
				else
				{
					isBelong =  false;
				}
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			
		}
		
		return isBelong;
	}
	
	public static boolean isDepartmentBelongToGAgency97(String usercode)
	{
		boolean isBelong = false;
		 
		DBUtil db =  null;
		ResultSet rs = null;
		String rec_exists= null;
		try
		{
			db = new DBUtil("dPortal");
		//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
		String  name =	"select case when exists (select us.* from  CSUSERROLES us   join  CSUSER  "
				+ "  u  on  u.dkey = us.USERKEY   join  CSROLE  r  on  r.dkey = us.rolekey   where   r.agency_code ='97'   and u.dkey"
				+ "  = '"+usercode+"' ) then 'Y' else 'N' end as rec_exists from dual" ;
		rs = db.execQuery(name);
			while(rs.next())
			{
				rec_exists = rs.getString("rec_exists");
			}
			
			if(rec_exists.equalsIgnoreCase("Y"))
			{
				isBelong =  true;
			}
			else
			{
				isBelong =  false;
			}
			
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		
	 
	
	return isBelong;
}
	
	public static final  String encrypt(String value) {
	   	PKICipherAES aes;
			try {
	           String userLabel = Class.forName( "es.cls.Information" ).newInstance().toString();
				// empty value gives an empty decoded value then insert a character
				// in the beginning to ensure non empty encoded value
				StringWriter val = new StringWriter().append((char)('a' + (int)(Math.random()*25))).append(value);
	           aes = new PKICipherAES( userLabel.getBytes( Charset.forName( "ISO-8859-1" ) ) );
	           byte[] crypt = aes.encrypt( val.toString().getBytes( Charset.forName( "ISO-8859-1" ) ) );
	           String encryptedvalue = new String( org.apache.commons.codec.binary.Base64.encodeBase64( crypt ) );
	           return encryptedvalue.replace("+", "plus");
			}
			catch (Exception e) {
			    clsStaticData.tra.error( e.getMessage(), e );
			}
	   	return value;
	   }
	
	
	
	
	public static final String decrypt(String value) {
	   	PKICipherAES aes;
			try {
				value = value.replaceAll("plus", "+");
	           String userLabel = Class.forName( "es.cls.Information" ).newInstance().toString();
	           aes = new PKICipherAES( userLabel.getBytes( Charset.forName( "ISO-8859-1" ) ) );
	           byte[] b64b = org.apache.commons.codec.binary.Base64.decodeBase64( value.getBytes( Charset.forName( "ISO-8859-1" ) ) );

	           String ret = new String( aes.decrypt( b64b ) );
				//empty value gives an empty decoded value then...
				if (ret.length() > 0) {
					return ret.substring(1);
				}
			}
			catch (Exception e) {
				clsStaticData.tra.info("decrypt failed for \"" + value + "\" perhaps value isn't crypted...");
			}
	   	return value;
	   }
	
	
	public static final  String encrypt_UTF(String value) {
	   	PKICipherAES aes;
			try {
	           String userLabel = Class.forName( "es.cls.Information" ).newInstance().toString();
				// empty value gives an empty decoded value then insert a character
				// in the beginning to ensure non empty encoded value
				StringWriter val = new StringWriter().append((char)('a' + (int)(Math.random()*25))).append(value);
	           aes = new PKICipherAES( userLabel.getBytes( Charset.forName( "UTF-8" ) ) );
	           byte[] crypt = aes.encrypt( val.toString().getBytes( Charset.forName( "UTF-8" ) ) );
	           String encryptedvalue = new String( org.apache.commons.codec.binary.Base64.encodeBase64( crypt ) );
	           return encryptedvalue.replace("+", "plus");
			}
			catch (Exception e) {
			    clsStaticData.tra.error( e.getMessage(), e );
			}
	   	return value;
	   }
	
	
	
	
	public static final String decrypt_UTF(String value) {
	   	PKICipherAES aes;
			try {
				value = value.replaceAll("plus", "+");
	           String userLabel = Class.forName( "es.cls.Information" ).newInstance().toString();
	           aes = new PKICipherAES( userLabel.getBytes( Charset.forName( "UTF-8" ) ) );
	           byte[] b64b = org.apache.commons.codec.binary.Base64.decodeBase64( value.getBytes( Charset.forName( "UTF-8" ) ) );

	           String ret = new String( aes.decrypt( b64b ) );
				//empty value gives an empty decoded value then...
				if (ret.length() > 0) {
					return ret.substring(1);
				}
			}
			catch (Exception e) {
				clsStaticData.tra.info("decrypt failed for \"" + value + "\" perhaps value isn't crypted...");
			}
	   	return value;
	   }
	
	
	public static boolean isDocumentImportant(String documentId) {
		String sql = "select priority from csfolder WHERE DKEY =" + documentId;
		DBUtil db = null;
		ResultSet rs = null;
		boolean isImportant = false;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sql);
			while (rs.next()) {
				String priority = rs.getString("priority");

				if (StringUtils.isNumeric(priority))
					isImportant = Integer.parseInt(priority) > 1 ? true : false;
				// int priority = Integer.parseInt(rs.getString("priority"));
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return isImportant;
	}
	public static boolean isExpertsDocumentSource(String documentId) {
		String sql = "select source from csfolder WHERE TYPE ='Incoming' and  DKEY =" + documentId;
		DBUtil db = null;
		ResultSet rs = null;
		boolean isExpertsDocument = false;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sql);
			while (rs.next()) {
				int source = rs.getInt("source");
				isExpertsDocument = (source == 8542) ? true : false;
 			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return isExpertsDocument;
	}
	public static boolean isExpertsDocumentTarget(String documentId) {
		String sql = "select target from csfolder WHERE   TYPE ='Outgoing' and DKEY =" + documentId;
		DBUtil db = null;
		ResultSet rs = null;
		boolean isExpertsDocument = false;
		try {
			db = new DBUtil("CTS");
			rs = db.execQuery(sql);
			while (rs.next()) {
				int source = rs.getInt("target");
				isExpertsDocument = (source == 8542) ? true : false;
 			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
		return isExpertsDocument;
	}
	
	public static String getFollowupDepName()
	{
		return "12";
	}
	
	public static String getFirstReplyDepName()
	{
		return "2226";
	}
	public static String getExpertsDepName()
	{
		return "8542";
	}
	public static String getfinancialpDepName()
	{
		return "280";
	}
	
	public static void sendSMS(List<Integer> transferIds)
	{
		DBUtil dbUtil = null;
		ResultSet rs = null;
		CTSCService ctscService = null;

		try{
			
			ctscService = (CTSCService) clsStaticData.getService("ctsc");
			String schema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

			dbUtil = new DBUtil("CTS");
			
			String docType = "";
			String transType = "";
			String refNumber = "";
			String transferDate = "";
			String mobileNo = "";
			String fromDept = "";
			String toDept = "";
			
			Calendar cal = null;
			SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
			SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
			String gregorianDate = null;
			String time = null;
			String hijriDate = null;

			String guid = "7B918470389EC5FEE053653D500A513D";
			String urlStr = "https://osbweb.momra.gov.sa/ESB/MomraSMS/sendSmsRestProxy/Post";

			URL url = null;
			Gson gson = null;
			SmsAttribute smsAttribute = null;

			
			for(int transferId : transferIds)
			{
				String query = "select f.type, t.transfer_type, f.reference_number, f.PHONE_NUMBER, t.TRANSFER_HIJRI_DATE, fromDept.description_ar as transfer_from_dept,toDept.description_ar as transfer_to_dept  from cts_transfer t join csfolder f on t.folder_id = f.dkey "
						+ " left join "+schema+".csrole fromDept on t.transfer_from_dept = fromDept.name "
						+ " left join "+schema+".csrole toDept on t.transfer_to_dept = toDept.name "
						+ "where t.dkey = " + transferId;
				
				rs = dbUtil.execQuery(query);
				if(rs.next())
				{
					docType = rs.getString("type");
					transType = rs.getString("transfer_type");
					mobileNo = rs.getString("PHONE_NUMBER");
					transferDate = rs.getString("TRANSFER_HIJRI_DATE");
					refNumber = rs.getString("reference_number");
					fromDept = rs.getString("transfer_from_dept");
					toDept = rs.getString("transfer_to_dept");
				}
				
				if(docType.equalsIgnoreCase("Incoming")&& transType.equalsIgnoreCase("TO") && !StringUtils.isEmpty(mobileNo))
				{
					
					String smsText = clsStaticData.transKeyWord("SMSText", "AR");
					smsText = smsText.replaceAll("<reference_number>", refNumber);
					smsText = smsText.replaceAll("<transfer_from_dept>", fromDept);
					smsText = smsText.replaceAll("<transfer_to_dept>", toDept);
					smsText = smsText.replaceAll("<transfer_date>", transferDate);
					
					
					 cal = Calendar.getInstance();
					 gregorianDate = dateFormat.format(cal.getTime());
					 time = timeFormat.format(cal.getTime());
					 hijriDate = CTSUtilities.convertDateToHijri(gregorianDate);

					smsText = smsText.replaceAll("<transfer_date>", hijriDate + " " + time);

					 url = new URL(urlStr);
					 gson = new GsonBuilder().serializeNulls().create();

					smsAttribute = new SmsAttribute();
					smsAttribute.setGuid(guid);
					smsAttribute.setMsg(smsText);
					smsAttribute.setMobile(mobileNo);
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
				
				//DBUtil.closeRS(rs);
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
	}
	
	public static void reopenDocument(String documentId) throws Exception
	{
		Hashtable<String, Object> fields = new Hashtable<String, Object>();
        fields.put("STATUS", "Created");
        
        CTSCService ctscService = (CTSCService)clsStaticData.getService("ctsc");
        RecordSet.Record record = new RecordSet.Record(ctscService.getDBName(), "CSFOLDER", null, null, documentId, fields);
        record.save();
	}
	
	public static List<String> getDirectIndirectLinkedDocumentsForSMS(String folderId, String type)
	{
		DBUtil dbUtil = null;
		ResultSet rs = null;
		List<String> result = new ArrayList<String>();
		try
		{
			dbUtil = new DBUtil("CTS");
			String sql = "select * from ( " + 
					"            select distinct f4.dkey, f4.type,f4.linkedsms, f4.phone_number  " + 
					"            from CTS_FOLDER_LINK l  " + 
					"            join CSFOLDER f4 on f4.dkey = l.LINKED_FOLDER_ID " + 
					"            where l.ISLINKED='1' " + 
					"            start with l.FOLDER_ID = " +  folderId +
					"            connect by nocycle prior l.LINKED_FOLDER_ID= l.FOLDER_ID " + 
					"        ) " + 
					"        where type = '"+type+"' and linkedSMS = 0 and phone_number is not null";
			rs = dbUtil.execQuery(sql);
			while(rs.next())
			{
				result.add(rs.getString("DKEY"));
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally
		{
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		return result;
	}
	
	public static String isAttachmentTagBelongToDepartment(String attachmentTag)
	{
 		 
			DBUtil db =  null;
			ResultSet rs = null;
			String rec_exists= null;
			try
			{
				db = new DBUtil("CTS");
			//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
			String  name =	" select NVL(MIN(parent_dkey),'AAA') as rec_exists from (select * from "
					+ "( select rownum as rn,t.* from CTS_ATTACHMENT_TAG  t start with "
					+ " to_char(t.dkey)  =     '"+attachmentTag+"' connect by prior t.PARENT_DKEY =  to_char(t.dkey) order by rn desc)where rownum =1) ";
 
			rs = db.execQuery(name);
				while(rs.next())
				{
					rec_exists = rs.getString("rec_exists");
				}
				
			 
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			
		 
		
		return rec_exists;
	}
	
	public static String isAttachmentBelongToDepartment(String attachment_Id)
	{
 		 
			DBUtil db =  null;
			ResultSet rs = null;
			String rec_exists= null;
			try
			{
				db = new DBUtil("CTS");
			//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
			String  name =	" select NVL(MIN(parent_dkey),'"+attachment_Id+"') as rec_exists from (select * from "
					+ "( select rownum as rn,t.* from CTS_ATTACHMENT_TAG  t start with "
					+ " to_char(t.dkey)  =     '"+attachment_Id+"' connect by prior t.PARENT_DKEY =  to_char(t.dkey) order by rn desc)where rownum =1) ";
 
			rs = db.execQuery(name);
				while(rs.next())
				{
					rec_exists = rs.getString("rec_exists");
				}
				
			 
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			
		 
		
		return rec_exists;
	}
	
		public static boolean isDepartmentBelongToPrivateMinistryOffice(String usercode)
	{
		boolean isBelong = false;
		 
			DBUtil db =  null;
			ResultSet rs = null;
			String rec_exists= null;
			try
			{
				db = new DBUtil("dPortal");
			//	rs = db.execQuery("select name from csrole where name = '"+usercode+"'");
			String  name =	"select case when exists (select us.* from  CSUSERROLES us   join  CSUSER  "
					+ "  u  on  u.dkey = us.USERKEY   join  CSROLE  r  on  r.dkey = us.rolekey   where   r.name in ('MinistryArchive','8')   and u.dkey"
					+ "  = '"+usercode+"' ) then 'Y' else 'N' end as rec_exists from dual" ;
			rs = db.execQuery(name);
				while(rs.next())
				{
					rec_exists = rs.getString("rec_exists");
				}
				
				if(rec_exists.equalsIgnoreCase("Y"))
				{
					isBelong =  true;
				}
				else
				{
					isBelong =  false;
				}
				
			}
			catch(Exception e)
			{
				e.printStackTrace();
			}
			finally
			{
				DBUtil.closeRS(rs);
				DBUtil.close(db);
			}
			
		 
		
		return isBelong;
	}

	public String replaceStr(String str, String target, String newStr) {
		String result = str.replace(target, newStr);
		return result;
	}
	
	public static String sendVertificationCode(String mobileNo)
	{
		String verificationCode = "0000";
		try{
			 
		  verificationCode = otpGenerator();
			 
			
			String smsText = clsStaticData.transKeyWord("VERTIFACTIONCODE", "AR");
			smsText = smsText.replaceAll("<CODE>", verificationCode);
			 
			
		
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
			smsAttribute.setMobile(mobileNo);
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
		
		
		}catch (Exception e) {
		e.printStackTrace();
		}
		return verificationCode;
	}
	private static  String otpGenerator() 
	 { 
	     String numbers = "0123456789"; 
	     String x="";
	     Random rndm_method = new Random(); 
	     char[] otp = new char[4]; 
	     for (int i = 0; i <4; i++) 
	     { 
	         otp[i]=numbers.charAt(rndm_method.nextInt(numbers.length())); 
	         x=x+otp[i];
	     } 

	     return x; 
	 }
	//added by mahmoud abdelsattar
		//get diffBetween two dates in format of days hours minues
		public static String diffBetweenDates(java.util.Date date1, java.util.Date date2){
			long diff = date1.getTime() - date2.getTime();
			long diffSeconds = diff / 1000 % 60;
	        long diffMinutes = diff / (60 * 1000) % 60;
	        long diffHours = diff / (60 * 60 * 1000) % 24;
	        long diffDays = diff / (24 * 60 * 60 * 1000);
	        String formatedResult = "("+diffDays+" íæã) | ("+ diffHours+" ÓÇÚÉ) | ("+diffMinutes+" ÏÞíÞÉ)";
			return formatedResult;
		}
		
		//creationDate from firstTransfer to get 
			//elapsed time in hours and minutes
		//added by mahmoud abdelsattar
			public static java.util.Date getFirstTransferDate(String folderId)
			{
				DBUtil db =  null;
				ResultSet rs = null;
				java.util.Date transDate = null;
				try
				{
					db = new DBUtil("CTS");
					rs = db.execQuery("select pa.transfer_date transfer_date from cts_folder_transfer pa where pa.folder_id = '"+folderId+"' and pa.transfer_id = (select min(inn.transfer_id) from cts_folder_transfer inn where inn.folder_id = pa.folder_id)");
					
					while(rs.next())
					{
						transDate = rs.getTimestamp("transfer_date");
					}
					
				}
				catch(Exception e)
				{
					e.printStackTrace();
				}
				finally
				{
					DBUtil.closeRS(rs);
					DBUtil.close(db);
				}
				return transDate;
			}

}
