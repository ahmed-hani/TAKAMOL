package es.cls.dms.dbo;

import java.lang.reflect.Field;

public class DmsRecordExtDbObject extends DMSObject {

	public DmsRecordExtDbObject() throws Exception {
		super(TABLE.DB_TABLE_NAME);
	}

	public DmsRecordExtDbObject(String Id) throws Exception {
		super(TABLE.DB_TABLE_NAME, Id);
	}

	public static class TABLE {

		public static final String DB_TABLE_NAME = "DMSREC_EXT";
		public static final String DKEY = "DKEY";
		public static final String LOCKED_BY = "LOCKED_BY";
		public static final String LOCKED_ON = "LOCKED_ON";
		public static final String CURRENT_VERSION = "CURRENT_VERSION";
		public static final String FIRST_VERSION = "FIRST_VERSION";
		public static final String HDS_DATALST_KEY = "HDS_DATALST_KEY";
		public static final String MODIFIED_BY = "MODIFIED_BY";
	}

	public String getDB_TABLE_NAME() {
		return this.getStringAttribute(TABLE.DB_TABLE_NAME, "");
	}

	public String getDKEY() {
		return this.getStringAttribute(TABLE.DKEY, "");
	}

	public String getLOCKED_BY() {
		return this.getStringAttribute(TABLE.LOCKED_BY, "");
	}

	public String getLOCKED_ON() {
		return this.getStringAttribute(TABLE.LOCKED_ON, "");
	}

	public String getCURRENT_VERSION() {
		return this.getStringAttribute(TABLE.CURRENT_VERSION, "");
	}

	public String getFIRST_VERSION() {
		return this.getStringAttribute(TABLE.FIRST_VERSION, "");
	}

	public String getHDS_DATALST_KEY() {
		return this.getStringAttribute(TABLE.HDS_DATALST_KEY, "");
	}

	public String getMODIFIED_BY() {
		return this.getStringAttribute(TABLE.MODIFIED_BY, "");
	}

	public void setDB_TABLE_NAME(String value) {
		this.setAttribute(TABLE.DB_TABLE_NAME, value);
	}

	public void setDKEY(String value) {
		this.setAttribute(TABLE.DKEY, value);
	}

	public void setLOCKED_BY(String value) {
		this.setAttribute(TABLE.LOCKED_BY, value);
	}

	public void setLOCKED_ON(String value) {
		this.setAttribute(TABLE.LOCKED_ON, value);
	}

	public void setCURRENT_VERSION(String value) {
		this.setAttribute(TABLE.CURRENT_VERSION, value);
	}

	public void setFIRST_VERSION(String value) {
		this.setAttribute(TABLE.FIRST_VERSION, value);
	}

	public void setHDS_DATALST_KEY(String value) {
		this.setAttribute(TABLE.HDS_DATALST_KEY, value);
	}

	public void setMODIFIED_BY(String value) {
		this.setAttribute(TABLE.MODIFIED_BY, value);
	}

	public static void main(String[] args) {

		try {

			DmsRecordExtDbObject.TABLE table = new DmsRecordExtDbObject.TABLE();

			Field[] fields = table.getClass().getDeclaredFields();

			StringBuffer sb = new StringBuffer();

			for (Field field : fields) {
				sb.append("public String set");
				sb.append(field.getName());
				sb.append("(String value){");
				sb.append("this.setAttribute(TABLE.");
				sb.append(field.getName());
				sb.append(", value  );}\n");

				/*
				 * sb.append("staff.put(allStaff.getString(TABLE.");
				 * sb.append(field.getName()); sb.append("));\n");
				 */

			}

			System.out.println(sb.toString());

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

}
