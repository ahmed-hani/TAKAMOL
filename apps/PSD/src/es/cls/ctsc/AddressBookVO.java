package es.cls.ctsc;

import org.json.JSONObject;

public class AddressBookVO 
{
	private String fieldName;
	private String value;
	private JSONObject mapopj;
	
	public String getFieldName() {
		return fieldName;
	}
	public void setFieldName(String fieldName) {
		this.fieldName = fieldName;
	}
	public String getValue() {
		return value;
	}
	public void setValue(String value) {
		this.value = value;
	}
	public JSONObject getMapopj() {
		return mapopj;
	}
	public void setMapopj(JSONObject mapopj) {
		this.mapopj = mapopj;
	}
	
	

}
