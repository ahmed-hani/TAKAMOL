package es.cls.ctsc.objects;

import java.sql.Date;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.ctsc.objects.model.CTSAttributes;
import es.cls.ctsc.preference.CurrentCTSPreferences;

public class FolderAuditViewer {
	List<FolderAuditRecord> records;
	private JSONObject allAttributes;
	private JSONArray priorities;
	private JSONArray classifications;
	private JSONArray statuses;
	private JSONArray categories;
	private JSONArray documentTypes;
	private JSONArray privacyLevels;
	private JSONArray purposes;
	private JSONArray serviceTypes;
	
	private void initAttributes() throws Exception {
		CTSAttributes ctsAttributes = new CTSAttributes();
		allAttributes = ctsAttributes.getAllAttributesWithoutent(CurrentCTSPreferences.getCtsUserId());
		try {
			priorities = allAttributes.getJSONArray("Priorties");
			classifications = allAttributes.getJSONArray("Classifications");
			statuses = allAttributes.getJSONArray("Statuses");
			categories = allAttributes.getJSONArray("Categories");
			documentTypes = allAttributes.getJSONArray("DocumentTypes");
			privacyLevels = allAttributes.getJSONArray("PrivacyLevels");
			purposes = allAttributes.getJSONArray("Purposes");
			serviceTypes = allAttributes.getJSONArray("ServiceTypes");
		} catch (JSONException e) {
			throw new Exception("Failed to initialize attributes due to the following error: " + e.getMessage());
		} catch (Exception e) {
			throw new Exception("Failed to initialize attributes due to the following error: " + e.getMessage());
		}
	}
	
	public FolderAuditViewer(String folderId) throws Exception {
		initAttributes();
		records = new ArrayList<FolderAuditViewer.FolderAuditRecord>();
		
		DBUtil db = null;
		ResultSet rs = null;
		StringBuilder query = new StringBuilder(200);
		query.append("SELECT CTS_AUDIT.USER_CODE USERCODE,\n");
		query.append("ACTION_DATE,\n");
		query.append("CTS_AUDIT.COMMENTS COMMENTS,\n");
		query.append("CTS_AUDIT.FULLNAME\n");
		query.append("FROM CTS_AUDIT CTS_AUDIT\n");
		query.append("WHERE CTS_AUDIT.ACTION like 'cmd_updatedocument%' AND CTS_AUDIT.FOLDER_ID = '" + folderId + "'\n");
		query.append("ORDER BY CTS_AUDIT.DKEY");
		try {
			db = new DBUtil("LOG");
			rs = db.execQuery(query.toString());
			while (rs.next()) {
				String userCode = rs.getString("USERCODE");
				String firstName = rs.getString("FULLNAME");
				String lastName = "";
				String actionDate = rs.getString("ACTION_DATE");
				String comments = rs.getString("COMMENTS");
				records.add(new FolderAuditRecord(userCode, firstName, lastName, actionDate, comments));
			}
		} catch (Exception e) {
			System.out.println("Failed to load FolderAuditRecord due to the following error: " + e.getMessage());
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(db);
		}
	}
	
	private JSONArray getModifiedFields(FolderAuditRecord currentRecord, FolderAuditRecord previousRecord) {
		JSONArray results = new JSONArray();
		Map currentFields = currentRecord.getFields();
		Map previousFields;
		if (previousRecord != null) {
			previousFields = previousRecord.getFields();
		} else {
			previousFields = new HashMap<String, String>();
		}
		if (currentFields.equals(previousFields)) {
			return results;
		}
		for (Object fieldNameObject : currentFields.keySet()) {
			String fieldName = (String)fieldNameObject;
			if ("#ukvalue#".equalsIgnoreCase(fieldName)) {
				continue;
			}
			if (previousFields.containsKey(fieldName) && previousFields.get(fieldName).equals(currentFields.get(fieldName))) {
				continue;
			}
			String modifiedFrom = null;
			if (!previousFields.containsKey(fieldName)) {
				modifiedFrom = "";
			} else if (!previousFields.get(fieldName).equals(currentFields.get(fieldName))) {
				modifiedFrom = ((String) previousFields.get(fieldName)).trim();					
			}
			String modifiedTo = ((String)currentFields.get(fieldName)).trim();
			if (modifiedFrom.equals(modifiedTo)) {
				continue;
			}
			JSONObject obj = getModifiedFieldObject(fieldName.trim(), modifiedFrom, modifiedTo);
			results.put(obj);
		}
		return results;
	}
	
	private String getTranslation(JSONArray valuesArray, String keyName, String valueToCheck, String keyToReturn) {
		String result = null;
		try {
			for (int i = 0; i < valuesArray.length(); i++) {
				JSONObject o = valuesArray.getJSONObject(i);
				if (valueToCheck.equals(o.getString(keyName))) {
					return o.getString(keyToReturn);
				}
			}
		} catch (JSONException e) {
			System.out.println(e.getMessage());
		}
		return result;
	}
	
	private String translateCheckbox(String value) {
		String translation = null;
		if ("0".equals(value)) {
			translation = "X";
		} else if ("1".equals(value)) {
			translation = "\u2713";
		} else {
			translation = "";
		}
		return translation;
	}
	
	private JSONObject getModifiedFieldObject(String fieldName, String modifiedFrom, String modifiedTo) {
		JSONObject obj = new JSONObject();
		String modifiedFromValue = null;
		String modifiedToValue = null;
		switch(fieldName) {
		case "PRIVACY": 
			modifiedFromValue = getTranslation(privacyLevels, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(privacyLevels, "Value", modifiedTo, "TextAr");
			break;
		case "PRIORITY":
			modifiedFromValue = getTranslation(priorities, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(priorities, "Value", modifiedTo, "TextAr");
			break;
		case "TYPE":
			modifiedFromValue = getTranslation(documentTypes, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(documentTypes, "Value", modifiedTo, "TextAr");
			break;
		case "CLASSIFICATION":
			modifiedFromValue = getTranslation(classifications, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(classifications, "Value", modifiedTo, "TextAr");
			break;
		case "SERVICE_TYPE":
			modifiedFromValue = getTranslation(serviceTypes, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(serviceTypes, "Value", modifiedTo, "TextAr");
			break;
		case "DOCUMENT_CATEGORY_ID":
			modifiedFromValue = getTranslation(categories, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(categories, "Value", modifiedTo, "TextAr");
		case "STATUS":
			modifiedFromValue = getTranslation(statuses, "Value", modifiedFrom, "TextAr");
			modifiedToValue = getTranslation(statuses, "Value", modifiedTo, "TextAr");
		case "IS_REPLY_REQUIRED":
			modifiedFromValue = translateCheckbox(modifiedFrom);
			modifiedToValue = translateCheckbox(modifiedTo);
			break;
		default:
			modifiedFromValue = modifiedFrom;
			modifiedToValue = modifiedTo;
			break;
		}
		
		try {
			obj.put("modifiedField", clsStaticData.transKeyWord(fieldName, "AR"));
			obj.put("modifiedFrom", modifiedFromValue);
			obj.put("modifiedTo", modifiedToValue);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return obj;
	}

	public JSONArray getViewRecords() {	
		JSONArray view = new JSONArray();
		
		for (Iterator<FolderAuditRecord> itr = records.listIterator(); itr.hasNext();) {
			FolderAuditRecord rec = itr.next();		
			try {	
				JSONObject obj = new JSONObject();
				obj.put("userCode", rec.getUserCode());
				obj.put("firstName", rec.getFirstName());
				obj.put("lastName", rec.getLastName());
				obj.put("actionDate", rec.getActionDate());
				
				if (records.indexOf(rec) == 0) {
					obj.put("modifiedFields", getModifiedFields(rec, null));
				} else {
					obj.put("modifiedFields", getModifiedFields(rec, records.get(records.indexOf(rec) -1)));
				}
				if (obj.getJSONArray("modifiedFields").length() == 0) {
					continue;
				}
				view.put(obj);			
			} catch (JSONException e) {
				e.printStackTrace();
			}
		}
		return view;
	}
	
	class FolderAuditRecord {
		private String userCode;
		private String firstName;
		private String lastName;
		private String actionDate;
		private Map<String, String> fields;
		
		public FolderAuditRecord(String userCode, String firstName, String lastName, String actionDate2, String fieldsString) {
			this.userCode = userCode;
			this.firstName = firstName;
			this.lastName = lastName;
			this.actionDate = actionDate2;
			String[] fieldsArray = fieldsString.substring(1, fieldsString.length() - 1).split(",");
			if (fieldsArray.length > 0) {
				this.fields = new HashMap<String, String>(fieldsArray.length);
				for (String field : fieldsArray) {
					String[] tmpArr = field.split("=");
					if (tmpArr.length == 0) {
						continue;
					} else if (tmpArr.length == 1) {
						this.fields.put(tmpArr[0],"");
					} else if (tmpArr.length == 2) {
						this.fields.put(tmpArr[0],tmpArr[1]);
					} else if (tmpArr.length > 2) {
						StringBuilder tmpStr = new StringBuilder(tmpArr.toString().length());
						for (int i = 1; i < tmpArr.length; i++) {
							tmpStr.append(tmpArr[i] + "=");
						}
						this.fields.put(tmpArr[0],tmpStr.toString());
					}
				}
			}
		}
		
		public String getUserCode() {
			return userCode;
		}

		public String getFirstName() {
			return firstName;
		}

		public String getLastName() {
			return lastName;
		}

		public String getActionDate() {
			return actionDate;
		}

		public Map<String, String> getFields() {
			return fields;
		}
	}

}
