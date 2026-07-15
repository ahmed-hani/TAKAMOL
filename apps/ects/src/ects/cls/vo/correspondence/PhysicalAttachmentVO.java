package ects.cls.vo.correspondence;

import java.util.HashMap;

import org.json.JSONException;
import org.json.JSONObject;

public class PhysicalAttachmentVO {

	private String ATT_TYPE;
	private String ATT_DESCRIPTION;
	private String ATT_QUANTITY;
	private String FOLDER_ID;
	private String TRANSFER_ID;
	private String CREATED_BY;

	private HashMap<String, Object> values = new HashMap<String, Object>();

	public HashMap<String, Object> getValues() {
		return values;
	}

	public String getFOLDER_ID() {
		return FOLDER_ID;
	}
	
	public String getATT_TYPE() {
		return ATT_TYPE;
	}

	public String getATT_DESCRIPTION() {
		return ATT_DESCRIPTION;
	}

	public String getATT_QUANTITY() {
		return ATT_QUANTITY;
	}

	public String getTRANSFER_ID() {
		return TRANSFER_ID;
	}

	public String getCREATED_BY() {
		return CREATED_BY;
	}

	public void setFOLDER_ID(String fOLDER_ID) throws JSONException {
		FOLDER_ID = fOLDER_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", fOLDER_ID);
		values.put("FOLDER_ID", obj);
	}
	
	public void setATT_TYPE(String aTT_TYPE) throws JSONException {
		ATT_TYPE = aTT_TYPE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", aTT_TYPE);
		values.put("ATT_TYPE", obj);
	}
	
	public void setATT_DESCRIPTION(String aTT_DESCRIPTION) throws JSONException {
		ATT_DESCRIPTION = aTT_DESCRIPTION;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", aTT_DESCRIPTION);
		values.put("ATT_DESCRIPTION", obj);
	}
	
	public void setATT_QUANTITY(String aTT_QUANTITY) throws JSONException {
		ATT_QUANTITY = aTT_QUANTITY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", aTT_QUANTITY);
		values.put("ATT_QUANTITY", obj);
	}
	
	public void setTRANSFER_ID(String tRANSFER_ID) throws JSONException {
		TRANSFER_ID = tRANSFER_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_ID);
		values.put("TRANSFER_ID", obj);
	}
	
	public void setCREATED_BY(String cREATED_BY) throws JSONException {
		CREATED_BY = cREATED_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", cREATED_BY);
		values.put("CREATED_BY", obj);
	}

}
