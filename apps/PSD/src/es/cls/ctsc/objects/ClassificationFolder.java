package es.cls.ctsc.objects;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.ctsc.definitions.ACTSDBObject;
import es.cls.ctsc.definitions.CTSObjectsFactory;

public class ClassificationFolder  extends ACTSDBObject
{
	  public ClassificationFolder() throws Exception
	  {
	    super("LKP_AGENCY_CLASSIFICATION");
	  }
	  
	  public ClassificationFolder(String id) throws Exception
	  {
	    super("LKP_AGENCY_CLASSIFICATION", id);
	  }
	  
	  public static List<ClassificationFolder> getAllClassificationFolders(String agencyId) throws Exception
	  {
	    CTSObjectsFactory<ClassificationFolder> fct = new CTSObjectsFactory(ClassificationFolder.class, "LKP_AGENCY_CLASSIFICATION");
	    return fct.list("select * from LKP_AGENCY_CLASSIFICATION where agency_id = " + agencyId);
	  }
	  
	  public static final class Table
	  {
	    public static final String TableName 			= "LKP_AGENCY_CLASSIFICATION";
	    public static final String DKEY 				= "DKEY";
	    public static final String DESCRIPTION 		    = "DESCRIPTION";
	    public static final String DESCRIPTION_AR 		= "DESCRIPTION_AR";
	    public static final String CLASSIFICATION_TYPE  = "CLASSIFICATION_TYPE";
	    public static final String CREATED_BY 		    = "CREATED_BY";
	    public static final String AGENCY_ID 		    = "AGENCY_ID";
	  }
	  
	  public static void main(String[] args) throws Exception {
		  JSONArray jar = new JSONArray();
			URL url = new URL("https://task.momra.gov.sa/Instructions/GetDocumentEmployees.svc/GetTasksEmployees?id=3496962");
			HttpURLConnection conn = (HttpURLConnection) url.openConnection();
			conn.setRequestMethod("GET");
			conn.setRequestProperty("Accept", "application/json");

			if (conn.getResponseCode() != 200) {
				throw new RuntimeException("Failed : HTTP error code : "
						+ conn.getResponseCode());
			}

			BufferedReader br = new BufferedReader(new InputStreamReader(
				(conn.getInputStream()), Charset.forName("UTF-8")));

			String output;
			while ((output = br.readLine()) != null) {
				JSONObject obj = new JSONObject();
				obj.put("text", output);
				jar.put(obj);
			}

			conn.disconnect();
		}
	}