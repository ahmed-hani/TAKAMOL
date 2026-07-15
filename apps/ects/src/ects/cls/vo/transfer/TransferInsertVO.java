package ects.cls.vo.transfer;

import java.sql.Date;
import java.util.HashMap;

import org.json.JSONException;
import org.json.JSONObject;

public class TransferInsertVO {
	
	private int    FOLDER_ID;
	private String TRANSFER_FROM;
	private String TRANSFER_TO;
	private String TRANSFER_PRIORITY;
	private String TRANSFER_TYPE;
	private String TRANSFER_BY;
	private String DELEGATE_FOR;
	private String TRANSFER_FROM_DEPT;
	private String TRANSFER_TO_DEPT;
	private String TRANSFER_SUBJECT;
	private Date   DUEDATE;
	private String TRANSFER_STATUS;
	private String PARENT_TRANSFER;
	private String TRANSFER_PURPOSE;
	private String DUEDATE_HIJRI;
	private String TRANSFER_HIJRI_DATE;
	private String IS_NEW;
	private int    TRANSFER_FROM_DEPT_ID;
	private String TRANSFER_TIME;
	private int    ISEXTERNAL;
	private String IS_ELECTRONIC;
	private int    TRANSFER_FROM_ID;
	private String TRANSFER_TO_ID;
	private int    TRANSFER_TO_DEPT_ID;
	private int    TRANSFER_FROM_BRANCH_ID;
	private int    TRANSFER_TO_BRANCH_ID;
	private int    HIJRI_YEAR;
	private int    ACCEPT_ORIGINAL;
	private int    ISCONTACT;
	private int    ACCEPTED;
	private int    REJECTED;
	private String TRANSFER_NOTE;
	private String CLOSEDBY_ID;
	private String REJECTION_REASON;
	private String TRANSFER_FOLLOWUP;
	private String CLOSE_REASON;
	private String  ISPRIVATE ;
	private Date CLOSED_DATE;
	private String  APPROVED;
	private int  WORKFLOW_ACCEPTED;
	private int  WORKFLOW_REJECTED;
	private int  WORKFLOW_ACTION_BY;
	
	private HashMap<String, Object> values = new HashMap<String, Object>();

	public int getFOLDER_ID() {
		return FOLDER_ID;
	}

	public String getTRANSFER_FROM() {
		return TRANSFER_FROM;
	}
	
	public String getISPRIVATE() {
		return ISPRIVATE;
	}

	public String getTRANSFER_TO() {
		return TRANSFER_TO;
	}

	public String getTRANSFER_PRIORITY() {
		return TRANSFER_PRIORITY;
	}

	public String getTRANSFER_TYPE() {
		return TRANSFER_TYPE;
	}

	public String getTRANSFER_BY() {
		return TRANSFER_BY;
	}

	public String getDELEGATE_FOR() {
		return DELEGATE_FOR;
	}

	public String getTRANSFER_FROM_DEPT() {
		return TRANSFER_FROM_DEPT;
	}

	public String getTRANSFER_TO_DEPT() {
		return TRANSFER_TO_DEPT;
	}

	public String getTRANSFER_SUBJECT() {
		return TRANSFER_SUBJECT;
	}

	public Date getDUEDATE() {
		return DUEDATE;
	}

	public String getTRANSFER_STATUS() {
		return TRANSFER_STATUS;
	}

	public String getPARENT_TRANSFER() {
		return PARENT_TRANSFER;
	}

	public String getTRANSFER_PURPOSE() {
		return TRANSFER_PURPOSE;
	}

	public String getDUEDATE_HIJRI() {
		return DUEDATE_HIJRI;
	}

	public String getTRANSFER_HIJRI_DATE() {
		return TRANSFER_HIJRI_DATE;
	}

	public String getIS_NEW() {
		return IS_NEW;
	}

	public int getTRANSFER_FROM_DEPT_ID() {
		return TRANSFER_FROM_DEPT_ID;
	}

	public String getTRANSFER_TIME() {
		return TRANSFER_TIME;
	}

	public int getISEXTERNAL() {
		return ISEXTERNAL;
	}

	public String getIS_ELECTRONIC() {
		return IS_ELECTRONIC;
	}

	public int getTRANSFER_FROM_ID() {
		return TRANSFER_FROM_ID;
	}

	public String getTRANSFER_TO_ID() {
		return TRANSFER_TO_ID;
	}

	public int getTRANSFER_TO_DEPT_ID() {
		return TRANSFER_TO_DEPT_ID;
	}

	public int getTRANSFER_FROM_BRANCH_ID() {
		return TRANSFER_FROM_BRANCH_ID;
	}

	public int getTRANSFER_TO_BRANCH_ID() {
		return TRANSFER_TO_BRANCH_ID;
	}

	public int getHIJRI_YEAR() {
		return HIJRI_YEAR;
	}
	
	public int getACCEPTED() {
		return ACCEPTED;
	}

	public int getREJECTED() {
		return REJECTED;
	}

	public int getACCEPT_ORIGINAL() {
		return ACCEPT_ORIGINAL;
	}

	public int getISCONTACT() {
		return ISCONTACT;
	}
	
	public String getTRANSFER_NOTE() {
		return TRANSFER_NOTE;
	}
	public String getCLOSEDBY_ID() {
		return CLOSEDBY_ID;
	}
	
	public String getREJECTION_REASON() {
		return REJECTION_REASON;
	}
	
	public String getTRANSFER_FOLLOWUP() {
		return TRANSFER_FOLLOWUP;
	}
	
	public Date getCLOSED_DATE() {
		return CLOSED_DATE;
	}

	public HashMap<String, Object> getValues() {
		return values;
	}

	public void setFOLDER_ID(int fOLDER_ID) throws JSONException {
		FOLDER_ID = fOLDER_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", fOLDER_ID);
		values.put("FOLDER_ID", obj);
	}

	public void setTRANSFER_FROM(String tRANSFER_FROM) throws JSONException {
		TRANSFER_FROM = tRANSFER_FROM;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_FROM);
		values.put("TRANSFER_FROM", obj);
	}

	public void setTRANSFER_TO(String tRANSFER_TO) throws JSONException {
		TRANSFER_TO = tRANSFER_TO;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_TO);
		values.put("TRANSFER_TO", obj);
	}

	public void setTRANSFER_PRIORITY(String tRANSFER_PRIORITY) throws JSONException{
		TRANSFER_PRIORITY = tRANSFER_PRIORITY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_PRIORITY);
		values.put("TRANSFER_PRIORITY", obj);
	}

	public void setTRANSFER_TYPE(String tRANSFER_TYPE)throws JSONException {
		TRANSFER_TYPE = tRANSFER_TYPE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_TYPE);
		values.put("TRANSFER_TYPE", obj);
	}

	public void setTRANSFER_BY(String tRANSFER_BY) throws JSONException{
		TRANSFER_BY = tRANSFER_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_BY);
		values.put("TRANSFER_BY", obj);
	}

	public void setDELEGATE_FOR(String dELEGATE_FOR) throws JSONException{
		DELEGATE_FOR = dELEGATE_FOR;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", dELEGATE_FOR);
		values.put("DELEGATE_FOR", obj);
	}

	public void setTRANSFER_FROM_DEPT(String tRANSFER_FROM_DEPT)throws JSONException {
		TRANSFER_FROM_DEPT = tRANSFER_FROM_DEPT;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_FROM_DEPT);
		values.put("TRANSFER_FROM_DEPT", obj);
	}

	public void setTRANSFER_TO_DEPT(String tRANSFER_TO_DEPT) throws JSONException{
		TRANSFER_TO_DEPT = tRANSFER_TO_DEPT;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_TO_DEPT);
		values.put("TRANSFER_TO_DEPT", obj);
	}

	public void setTRANSFER_SUBJECT(String tRANSFER_SUBJECT) throws JSONException {
		TRANSFER_SUBJECT = tRANSFER_SUBJECT;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_SUBJECT);
		values.put("TRANSFER_SUBJECT", obj);
	}

	public void setDUEDATE(Date dUEDATE)throws JSONException {
		DUEDATE = dUEDATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", Date.class);
		obj.put("VALUE", dUEDATE);
		values.put("DUEDATE", obj);
	}

	public void setTRANSFER_STATUS(String tRANSFER_STATUS)throws JSONException  {
		TRANSFER_STATUS = tRANSFER_STATUS;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_STATUS);
		values.put("TRANSFER_STATUS", obj);
	}

	public void setPARENT_TRANSFER(String pARENT_TRANSFER) throws JSONException{
		PARENT_TRANSFER = pARENT_TRANSFER;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", pARENT_TRANSFER);
		values.put("PARENT_TRANSFER", obj);
	}

	public void setTRANSFER_PURPOSE(String tRANSFER_PURPOSE) throws JSONException{
		TRANSFER_PURPOSE = tRANSFER_PURPOSE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_PURPOSE);
		values.put("TRANSFER_PURPOSE", obj);
	}

	public void setDUEDATE_HIJRI(String dUEDATE_HIJRI) throws JSONException{
		DUEDATE_HIJRI = dUEDATE_HIJRI;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", dUEDATE_HIJRI);
		values.put("DUEDATE_HIJRI", obj);
	}

	public void setTRANSFER_HIJRI_DATE(String tRANSFER_HIJRI_DATE) throws JSONException{
		TRANSFER_HIJRI_DATE = tRANSFER_HIJRI_DATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_HIJRI_DATE);
		values.put("TRANSFER_HIJRI_DATE",obj );
	}

	public void setIS_NEW(String iS_NEW) throws JSONException{
		IS_NEW = iS_NEW;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", iS_NEW);
		values.put("IS_NEW", obj);
	}

	public void setTRANSFER_FROM_DEPT_ID(int tRANSFER_FROM_DEPT_ID) throws JSONException{
		TRANSFER_FROM_DEPT_ID = tRANSFER_FROM_DEPT_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", tRANSFER_FROM_DEPT_ID);
		values.put("TRANSFER_FROM_DEPT_ID", obj);
	}

	public void setTRANSFER_TIME(String tRANSFER_TIME) throws JSONException{
		TRANSFER_TIME = tRANSFER_TIME;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_TIME);
		values.put("TRANSFER_TIME", obj);
	}

	public void setISEXTERNAL(int iSEXTERNAL) throws JSONException{
		ISEXTERNAL = iSEXTERNAL;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", iSEXTERNAL);
		values.put("ISEXTERNAL", obj);
	}

	public void setIS_ELECTRONIC(String iS_ELECTRONIC) throws JSONException{
		IS_ELECTRONIC = iS_ELECTRONIC;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", iS_ELECTRONIC);
		values.put("IS_ELECTRONIC", obj);
	}

	public void setTRANSFER_FROM_ID(int tRANSFER_FROM_ID) throws JSONException{
		TRANSFER_FROM_ID = tRANSFER_FROM_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", tRANSFER_FROM_ID);
		values.put("TRANSFER_FROM_ID", obj);
	}

	public void setTRANSFER_TO_ID(String tRANSFER_TO_ID) throws JSONException{
		TRANSFER_TO_ID = tRANSFER_TO_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", tRANSFER_TO_ID);
		values.put("TRANSFER_TO_ID", obj);
	}

	public void setTRANSFER_TO_DEPT_ID(int tRANSFER_TO_DEPT_ID) throws JSONException{
		TRANSFER_TO_DEPT_ID = tRANSFER_TO_DEPT_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", tRANSFER_TO_DEPT_ID);
		values.put("TRANSFER_TO_DEPT_ID", obj);
	}

	public void setTRANSFER_FROM_BRANCH_ID(int tRANSFER_FROM_BRANCH_ID) throws JSONException{
		TRANSFER_FROM_BRANCH_ID = tRANSFER_FROM_BRANCH_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", tRANSFER_FROM_BRANCH_ID);
		values.put("TRANSFER_FROM_BRANCH_ID", obj);
	}

	public void setTRANSFER_TO_BRANCH_ID(int tRANSFER_TO_BRANCH_ID) throws JSONException{
		TRANSFER_TO_BRANCH_ID = tRANSFER_TO_BRANCH_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", tRANSFER_TO_BRANCH_ID);
		values.put("TRANSFER_TO_BRANCH_ID", obj);
	}

	public void setHIJRI_YEAR(int hIJRI_YEAR) throws JSONException{
		HIJRI_YEAR = hIJRI_YEAR;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", hIJRI_YEAR);
		values.put("HIJRI_YEAR", obj);
	}

	public void setACCEPT_ORIGINAL(int aCCEPT_ORIGINAL) throws JSONException{
		ACCEPT_ORIGINAL = aCCEPT_ORIGINAL;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", aCCEPT_ORIGINAL);
		values.put("ACCEPT_ORIGINAL", obj);
	}

	public void setISCONTACT(int iSCONTACT) throws JSONException{
		ISCONTACT = iSCONTACT;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", iSCONTACT);
		values.put("ISCONTACT", obj);
	}

	public void setACCEPTED(int aCCEPTED) throws JSONException {
		ACCEPTED = aCCEPTED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", ACCEPTED);
		values.put("ACCEPTED", obj);
	}

	public void setREJECTED(int rEJECTED)throws JSONException {
		REJECTED = rEJECTED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", REJECTED);
		values.put("REJECTED", obj);
	}
	

	public void setTRANSFER_NOTE(String tRANSFER_NOTE)throws JSONException  {
		TRANSFER_NOTE = tRANSFER_NOTE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", TRANSFER_NOTE);
		values.put("TRANSFER_NOTE", obj);
	}

	public void setCLOSEDBY_ID(String cLOSEDBY_ID)throws JSONException  {
		CLOSEDBY_ID = cLOSEDBY_ID;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", CLOSEDBY_ID);
		values.put("CLOSEDBY_ID", obj);
	}
	
	public void setREJECTION_REASON(String rEJECTION_REASON)throws JSONException  {
		REJECTION_REASON = rEJECTION_REASON;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", REJECTION_REASON);
		values.put("REJECTION_REASON", obj);
	}
	
	public void setTRANSFER_FOLLOWUP(String tRANSFER_FOLLOWUP) throws JSONException  {
		TRANSFER_FOLLOWUP = tRANSFER_FOLLOWUP;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", TRANSFER_FOLLOWUP);
		values.put("TRANSFER_FOLLOWUP", obj);
	}

	public String getCLOSE_REASON() {
		return CLOSE_REASON;
	}

	public void setCLOSE_REASON(String cLOSE_REASON) throws JSONException{
		CLOSE_REASON = cLOSE_REASON;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", CLOSE_REASON);
		values.put("CLOSE_REASON", obj);
	}
	
	
	public void setISPRIVATE(String iSPRIVATE) throws JSONException  {
		ISPRIVATE = iSPRIVATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", ISPRIVATE);
		values.put("ISPRIVATE", obj);
	}

	public void setCLOSED_DATE(Date cLOSED_DATE)throws JSONException {
		CLOSED_DATE = cLOSED_DATE;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", Date.class);
		obj.put("VALUE", cLOSED_DATE);
		values.put("CLOSED_DATE", obj);
	}
	
	public String getAPPROVED() {
		return APPROVED;
	}
	
	public int getWORKFLOW_ACCEPTED() {
		return WORKFLOW_ACCEPTED;
	}
	
	public int getWORKFLOW_REJECTED() {
		return WORKFLOW_REJECTED;
	}
	
	public int getWORKFLOW_ACTION_BY() {
		return WORKFLOW_ACTION_BY;
	}

	public void setAPPROVED(String aPPROVED) throws JSONException{
		APPROVED = aPPROVED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", String.class);
		obj.put("VALUE", APPROVED);
		values.put("APPROVED", obj);
	}
	
	public void setWORKFLOW_ACCEPTED(int wORKFLOW_ACCEPTED) throws JSONException{
		WORKFLOW_ACCEPTED = wORKFLOW_ACCEPTED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", WORKFLOW_ACCEPTED);
		values.put("WORKFLOW_ACCEPTED", obj);
	}
	
	public void setWORKFLOW_REJECTED(int wORKFLOW_REJECTED) throws JSONException{
		WORKFLOW_REJECTED = wORKFLOW_REJECTED;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", WORKFLOW_REJECTED);
		values.put("WORKFLOW_REJECTED", obj);
	}
	
	public void setWORKFLOW_ACTION_BY(int wORKFLOW_ACTION_BY) throws JSONException{
		WORKFLOW_ACTION_BY = wORKFLOW_ACTION_BY;
		JSONObject obj = new JSONObject();
		obj.put("TYPE", int.class);
		obj.put("VALUE", WORKFLOW_ACTION_BY);
		values.put("WORKFLOW_ACTION_BY", obj);
	}
	
}
