package es.cls.ctsc;

public class LinkVO {
	
	private String DBName;
	private String TableName;
	private String SrcFields;
	private String ReturnField;
	private String listName;
	private String ValueField;
	private String DisplayField;
	private String FieldToCalculateDateFrom;
	private String DateFieldToAdjust;
	private String HijriDateFieldToAdjust;
	private String OrderBy;
	private String SendingRules;
	
	public String getValueField() {
		return ValueField;
	}
	public void setValueField(String valueField) {
		ValueField = valueField;
	}
	public String getDisplayField() {
		return DisplayField;
	}
	public void setDisplayField(String displayField) {
		DisplayField = displayField;
	}
	public String getFieldToCalculateDateFrom() {
		return FieldToCalculateDateFrom;
	}
	public void setFieldToCalculateDateFrom(String fieldToCalculateDateFrom) {
		FieldToCalculateDateFrom = fieldToCalculateDateFrom;
	}
	public String getDateFieldToAdjust() {
		return DateFieldToAdjust;
	}
	public void setDateFieldToAdjust(String dateFieldToAdjust) {
		DateFieldToAdjust = dateFieldToAdjust;
	}
	public String getDBName() {
		return DBName;
	}
	public void setDBName(String dBName) {
		DBName = dBName;
	}
	public String getTableName() {
		return TableName;
	}
	public void setTableName(String tableName) {
		TableName = tableName;
	}
	public String getSrcFields() {
		return SrcFields;
	}
	public void setSrcFields(String srcFields) {
		SrcFields = srcFields;
	}
	public String getReturnField() {
		return ReturnField;
	}
	public void setReturnField(String returnField) {
		ReturnField = returnField;
	}
	public String getListName() {
		return listName;
	}
	public void setListName(String listName) {
		this.listName = listName;
	}
	public String getHijriDateFieldToAdjust() {
		return HijriDateFieldToAdjust;
	}
	public void setHijriDateFieldToAdjust(String hijriDateFieldToAdjust) {
		HijriDateFieldToAdjust = hijriDateFieldToAdjust;
	}
	public final String getOrderBy() {
		return OrderBy;
	}
	public final void setOrderBy(String orderBy) {
		OrderBy = orderBy;
	}
	public String getSendingRules() {
		return SendingRules;
	}
	public void setSendingRules(String sendingRules) {
		SendingRules = sendingRules;
	}
	
	
	
	

}
