package ects.cls.vo.correspondence;

import java.util.HashMap;

import org.json.JSONException;
import org.json.JSONObject;

public class FolderVO {

	private String TYPE;
	private String SOURCE;
	private String TARGET;
	private String SENDER;
	private String RECEIVER;
	private String CARBON_COPY;
	private String LABEL;
	private String FOLDER_DUEDATE;
	private String REFERENCE_NUMBER;
	private String DECISION_REFERENCE_NUMBER;
	private String SERVICE_TYPE;
	private String DELEGATE_FOR;
	private String STATUS;
	private String PRIVACY;
	private String PRIORITY;
	private String CREATED_BY;
	private String RECEIVE_DATE;
	private String SOURCE_NAME;
	private String CREATION_DATE;
	private String CREATION_DATE_HIJRI;
	private int COPY_COUNT;
	private int ORIGINAL_DOCUMENT;
	private String REGISTERED_DATE;
	private String REGISTERED_BY;
	private String TEMPLATE_VIEW;
	private String DOCUMENT_CATEGORY_ID;
	private int YEAR;
	private int IMPORTANCE;
	private int SECRECY;
	private int MAIN_SUBJECT;
	private String BODY;
	private String CCInternal;
	private String CCExternal;

	private HashMap<String, Object> values = new HashMap<String, Object>();

	public HashMap<String, Object> getValues() {
		return values;
	}

	public String getTYPE() {
		return TYPE;
	}

	public String getSOURCE() {
		return SOURCE;
	}

	public String getTARGET() {
		return TARGET;
	}

	public String getSENDER() {
		return SENDER;
	}

	public String getRECEIVER() {
		return RECEIVER;
	}

	public String getCARBON_COPY() {
		return CARBON_COPY;
	}

	public String getLABEL() {
		return LABEL;
	}

	public String getFOLDER_DUEDATE() {
		return FOLDER_DUEDATE;
	}

	public String getREFERENCE_NUMBER() {
		return REFERENCE_NUMBER;
	}

	public String getSERVICE_TYPE() {
		return SERVICE_TYPE;
	}

	public String getDELEGATE_FOR() {
		return DELEGATE_FOR;
	}
	
	public String getSTATUS() {
		return STATUS;
	}
	
	public String getPRIVACY() {
		return PRIVACY;
	}
	
	public String getPRIORITY() {
		return PRIORITY;
	}
	
	public String getCREATED_BY() {
		return CREATED_BY;
	}
	
	public String getRECEIVE_DATE() {
		return RECEIVE_DATE;
	}

	public String getSOURCE_NAME() {
		return SOURCE_NAME;
	}

	public String getCREATION_DATE() {
		return CREATION_DATE;
	}

	public String getCREATION_DATE_HIJRI() {
		return CREATION_DATE_HIJRI;
	}
	
	public int getCOPY_COUNT() {
		return COPY_COUNT;
	}
	
	public int getORIGINAL_DOCUMENT() {
		return ORIGINAL_DOCUMENT;
	}

	public int getYEAR() {
		return YEAR;
	}

	public void setValues(HashMap<String, Object> values) {
		this.values = values;
	}

	public void setTYPE(String tYPE) throws JSONException {
		TYPE = tYPE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tYPE);
		values.put("TYPE", obj);
	}

	public void setSOURCE(String sOURCE) throws JSONException {
		SOURCE = sOURCE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", sOURCE);
		values.put("SOURCE", obj);
	}
	
	public void setTARGET(String tARGET) throws JSONException {
		TARGET = tARGET;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tARGET);
		values.put("TARGET", obj);
	}
	
	public void setSENDER(String sENDER) throws JSONException {
		SENDER = sENDER;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", sENDER);
		values.put("SENDER", obj);
	}
	
	public void setRECEIVER(String rECEIVER) throws JSONException {
		RECEIVER = rECEIVER;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", rECEIVER);
		values.put("RECEIVER", obj);
	}
	
	public void setCARBON_COPY(String cARBON_COPY) throws JSONException {
		CARBON_COPY = cARBON_COPY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", cARBON_COPY);
		values.put("CARBON_COPY", obj);
	}
	
	public void setLABEL(String lABEL) throws JSONException {
		LABEL = lABEL;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", lABEL);
		values.put("LABEL", obj);
	}
	
	public void setFOLDER_DUEDATE(String fOLDER_DUEDATE) throws JSONException {
		FOLDER_DUEDATE = fOLDER_DUEDATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", fOLDER_DUEDATE);
		values.put("FOLDER_DUEDATE", obj);
	}
	
	public void setREFERENCE_NUMBER(String rEFERENCE_NUMBER) throws JSONException {
		REFERENCE_NUMBER = rEFERENCE_NUMBER;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", rEFERENCE_NUMBER);
		values.put("REFERENCE_NUMBER", obj);
	}
	
	public void setSERVICE_TYPE(String sERVICE_TYPE) throws JSONException {
		SERVICE_TYPE = sERVICE_TYPE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", sERVICE_TYPE);
		values.put("SERVICE_TYPE", obj);
	}
	
	public void setDELEGATE_FOR(String dELEGATE_FOR) throws JSONException {
		DELEGATE_FOR = dELEGATE_FOR;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", dELEGATE_FOR);
		values.put("DELEGATE_FOR", obj);
	}
	
	public void setSTATUS(String sTATUS) throws JSONException {
		STATUS = sTATUS;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", sTATUS);
		values.put("STATUS", obj);
	}
	
	public void setPRIVACY(String pRIVACY) throws JSONException {
		PRIVACY = pRIVACY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", pRIVACY);
		values.put("PRIVACY", obj);
	}
	
	public void setPRIORITY(String pRIORITY) throws JSONException {
		PRIORITY = pRIORITY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", pRIORITY);
		values.put("PRIORITY", obj);
	}
	
	public void setCREATED_BY(String cREATED_BY) throws JSONException {
		CREATED_BY = cREATED_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", cREATED_BY);
		values.put("CREATED_BY", obj);
	}
	
	public void setRECEIVE_DATE(String rECEIVE_DATE) throws JSONException {
		RECEIVE_DATE = rECEIVE_DATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", rECEIVE_DATE);
		values.put("RECEIVE_DATE", obj);
	}
	
	public void setSOURCE_NAME(String sOURCE_NAME) throws JSONException {
		SOURCE_NAME = sOURCE_NAME;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", SOURCE_NAME);
		values.put("SOURCE_NAME", obj);
	}
	
	public void setCREATION_DATE(String cREATION_DATE) throws JSONException {
		CREATION_DATE = cREATION_DATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", CREATION_DATE);
		values.put("CREATION_DATE", obj);
	}
	
	public void setCREATION_DATE_HIJRI(String cREATION_DATE_HIJRI) throws JSONException {
		CREATION_DATE_HIJRI = cREATION_DATE_HIJRI;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", cREATION_DATE_HIJRI);
		values.put("CREATION_DATE_HIJRI", obj);
	}
	
	public void setCOPY_COUNT(int cOPY_COUNT) throws JSONException {
		COPY_COUNT = cOPY_COUNT;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", cOPY_COUNT);
		values.put("COPY_COUNT", obj);
	}
	
	public void setIMPORTANCE(int importance) throws JSONException {
		IMPORTANCE = importance;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", importance);
		values.put("IMPORTANCE", obj);
	}
	
	public void setSECRECY(int secrecy) throws JSONException {
		SECRECY = secrecy;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", secrecy);
		values.put("SECRECY", obj);
	}
	
	public void setMAIN_SUBJECT(int mainSubject) throws JSONException {
		MAIN_SUBJECT = mainSubject;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", mainSubject);
		values.put("MAIN_SUBJECT", obj);
	}
	
	public void setORIGINAL_DOCUMENT(int oRIGINAL_DOCUMENT) throws JSONException {
		ORIGINAL_DOCUMENT = oRIGINAL_DOCUMENT;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", oRIGINAL_DOCUMENT);
		values.put("ORIGINAL_DOCUMENT", obj);
	}

	public String getREGISTERED_DATE() {
		return REGISTERED_DATE;
	}

	public void setYEAR(int yEAR) throws Exception {
		YEAR = yEAR;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", yEAR);
		values.put("YEAR", obj);
	}


	
	public void setREGISTERED_DATE(String rEGISTERED_DATE) throws JSONException {
		REGISTERED_DATE = rEGISTERED_DATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", REGISTERED_DATE);
		values.put("REGISTERED_DATE", obj);
	}

	public String getREGISTERED_BY() {
		return REGISTERED_BY;
	}

	public void setREGISTERED_BY(String rEGISTERED_BY) throws JSONException {
		REGISTERED_BY = rEGISTERED_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", REGISTERED_BY);
		values.put("REGISTERED_BY", obj);
	}

	public String getTEMPLATE_VIEW() {
		return TEMPLATE_VIEW;
	}

	public void setTEMPLATE_VIEW(String tEMPLATE_VIEW) throws JSONException {
		TEMPLATE_VIEW = tEMPLATE_VIEW;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", TEMPLATE_VIEW);
		values.put("TEMPLATE_VIEW", obj);
	}

	public String getDOCUMENT_CATEGORY_ID() {
		return DOCUMENT_CATEGORY_ID;
	}

	public void setDOCUMENT_CATEGORY_ID(String dOCUMENT_CATEGORY_ID) throws JSONException {
		DOCUMENT_CATEGORY_ID = dOCUMENT_CATEGORY_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", DOCUMENT_CATEGORY_ID);
		values.put("DOCUMENT_CATEGORY_ID", obj);
	}
	
	public int getSECRECY() {
		return SECRECY;
	}
	
	public int getIMPORTANCE() {
		return IMPORTANCE;
	}
	
	public int getMAIN_SUBJECT() {
		return MAIN_SUBJECT;
	}

	public String getDECISION_REFERENCE_NUMBER() {
		return DECISION_REFERENCE_NUMBER;
	}

	public void setDECISION_REFERENCE_NUMBER(String dECISION_REFERENCE_NUMBER) throws JSONException {
		DECISION_REFERENCE_NUMBER = dECISION_REFERENCE_NUMBER;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", DECISION_REFERENCE_NUMBER);
		values.put("DECISION_REFERENCE_NUMBER", obj);
	}

	public String getBODY() {
		return BODY;
	}

	public void setBODY(String bODY) throws JSONException{
		BODY = bODY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", BODY);
		values.put("BODY", obj);
	}

	public String getCCInternal() {
		return CCInternal;
	}

	public void setCCInternal(String cCInternal) throws JSONException{
		CCInternal = cCInternal;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", CCInternal);
		values.put("CCInternal", obj);
	}

	public String getCCExternal() {
		return CCExternal;
	}

	public void setCCExternal(String cCExternal) throws JSONException{
		CCExternal = cCExternal;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", CCExternal);
		values.put("CCExternal", obj);
	}
	
	
	
	
	
}
