package ects.cls.vo.correspondence;

import java.sql.Date;
import java.util.HashMap;

import org.json.JSONException;
import org.json.JSONObject;

public class LinkVO {

	private String FOLDER_ID;
	private String LINKED_FOLDER_ID;
	private String LINKED_BY;
	private String DATE_LINKED;
	private String DELEGATE_FOR;
	private String ORIGINAL_LINK_BY;
	private String ISLINKED;
	private String LINKED_FOLDER_TYPE;

	private HashMap<String, Object> values = new HashMap<String, Object>();

	public HashMap<String, Object> getValues() {
		return values;
	}

	public String getFOLDER_ID() {
		return FOLDER_ID;
	}

	public String getLINKED_FOLDER_ID() {
		return LINKED_FOLDER_ID;
	}

	public String getLINKED_BY() {
		return LINKED_BY;
	}

	public String getDATE_LINKED() {
		return DATE_LINKED;
	}

	public String getDELEGATE_FOR() {
		return DELEGATE_FOR;
	}

	public String getORIGINAL_LINK_BY() {
		return ORIGINAL_LINK_BY;
	}

	public String getISLINKED() {
		return ISLINKED;
	}

	public String getLINKED_FOLDER_TYPE() {
		return LINKED_FOLDER_TYPE;
	}

	public void setFOLDER_ID(String fOLDER_ID) throws JSONException {
		FOLDER_ID = fOLDER_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", fOLDER_ID);
		values.put("FOLDER_ID", obj);
	}

	public void setLINKED_FOLDER_ID(String lINKED_FOLDER_ID) throws JSONException {
		LINKED_FOLDER_ID = lINKED_FOLDER_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", lINKED_FOLDER_ID);
		values.put("LINKED_FOLDER_ID", obj);
	}

	public void setLINKED_BY(String lINKED_BY) throws JSONException {
		LINKED_BY = lINKED_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", lINKED_BY);
		values.put("LINKED_BY", obj);
	}

	public void setDATE_LINKED(String dATE_LINKED) throws JSONException {
		DATE_LINKED = dATE_LINKED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", dATE_LINKED);
		values.put("DATE_LINKED", obj);
	}

	public void setDELEGATE_FOR(String dELEGATE_FOR) throws JSONException {
		DELEGATE_FOR = dELEGATE_FOR;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", dELEGATE_FOR);
		values.put("DELEGATE_FOR", obj);
	}

	public void setORIGINAL_LINK_BY(String oRIGINAL_LINK_BY) throws JSONException {
		ORIGINAL_LINK_BY = oRIGINAL_LINK_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", oRIGINAL_LINK_BY);
		values.put("ORIGINAL_LINK_BY", obj);
	}

	public void setISLINKED(String iSLINKED) throws JSONException {
		ISLINKED = iSLINKED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", iSLINKED);
		values.put("ISLINKED", obj);
	}

	public void setLINKED_FOLDER_TYPE(String lINKED_FOLDER_TYPE) throws JSONException {
		LINKED_FOLDER_TYPE = lINKED_FOLDER_TYPE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", lINKED_FOLDER_TYPE);
		values.put("LINKED_FOLDER_TYPE", obj);
	}
}
