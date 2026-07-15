package es.ipadCts.multipletransfer;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

import org.codehaus.jackson.annotate.JsonProperty;

public class TransferNode
{
	@JsonProperty("destinationId")
	private String destinationId ;
	@JsonProperty("purposeId")
    private String purposeId ;
	@JsonProperty("dueDate")
    private String dueDate ;
	@JsonProperty("note")
	private String note ;
	@JsonProperty("transferDestType")
	private String transferDestType ;
	@JsonProperty("transferSubject")
	private String transferSubject ;
	@JsonProperty("ccIds")
	private String ccIds ;
	@JsonProperty("priorityId")
    private String priorityId ;
	@JsonProperty("isCC")
    private String isCC ;
	@JsonProperty("isNotePrivate")
    private String isNotePrivate ;
    
	public String getIsNotePrivate() {
		return isNotePrivate;
	}
	public void setIsNotePrivate(String isNotePrivate) {
		this.isNotePrivate = isNotePrivate;
	}
	public String getDestinationId()
	{
		return destinationId;
	}
	public void setDestinationId(String destinationId)
	{
		this.destinationId = destinationId;
	}
	public String getPurposeId()
	{
		return purposeId;
	}
	public void setPurposeId(String purposeId)
	{
		this.purposeId = purposeId;
	}
	public String getDueDate()
	{
		return dueDate;
	}
	public void setDueDate(String dueDate)
	{
		this.dueDate = dueDate;
	}
	public String getNote()
	{
		return note;
	}
	public void setNote(String note)
	{
		this.note = note;
	}
	public String getTransferDestType()
	{
		return transferDestType;
	}
	public void setTransferDestType(String transferDestType)
	{
		this.transferDestType = transferDestType;
	}
	public String getTransferSubject()
	{
		return transferSubject;
	}
	public void setTransferSubject(String transferSubject)
	{
		this.transferSubject = transferSubject;
	}
	public String getCcIds() {
		return ccIds;
	}
	public void setCcIds(String ccIds) {
		this.ccIds = ccIds;
	}
	
	public String getPriorityId() {
		return priorityId;
	}
	public void setPriorityId(String priorityId) {
		this.priorityId = priorityId;
	}
	
	public String getIsCC() {
		return isCC;
	}
	public void setIsCC(String isCC) {
		this.isCC = isCC;
	}
    
}
