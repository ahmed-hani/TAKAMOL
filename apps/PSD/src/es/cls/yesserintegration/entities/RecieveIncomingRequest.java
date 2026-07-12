package es.cls.yesserintegration.entities;

import java.io.Serializable;
import java.util.List;

public class RecieveIncomingRequest implements Serializable{

	private String label;
	private String source;
	private String target;
	private String external_reference;
	private String external_ref_date;
	private String external_ref_date_hijri;
	private String privacy;
	private String priority;
	private String serviceType;
	private String from;
	private String to;
	
	private List<RecieveIncomingAttachment> attachments;
//	private String type;  /// incoming
//	private String status;    //// created
//	private int yesser_status; 
	
	public RecieveIncomingRequest() {
		// TODO Auto-generated constructor stub
	}

	/**
	 * @return the from
	 */
	public String getFrom() {
		return from;
	}

	/**
	 * @param from the from to set
	 */
	public void setFrom(String from) {
		this.from = from;
	}

	/**
	 * @return the to
	 */
	public String getTo() {
		return to;
	}

	/**
	 * @param to the to to set
	 */
	public void setTo(String to) {
		this.to = to;
	}

	/**
	 * @return the label
	 */
	public String getLabel() {
		return label;
	}



	/**
	 * @return the attachments
	 */
	public List<RecieveIncomingAttachment> getAttachments() {
		return attachments;
	}

	/**
	 * @param attachments the attachments to set
	 */
	public void setAttachments(List<RecieveIncomingAttachment> attachments) {
		this.attachments = attachments;
	}

	/**
	 * @param label the label to set
	 */
	public void setLabel(String label) {
		this.label = label;
	}



	/**
	 * @return the source
	 */
	public String getSource() {
		return source;
	}

	/**
	 * @param source the source to set
	 */
	public void setSource(String source) {
		this.source = source;
	}

	/**
	 * @return the target
	 */
	public String getTarget() {
		return target;
	}

	/**
	 * @param target the target to set
	 */
	public void setTarget(String target) {
		this.target = target;
	}

	/**
	 * @return the external_reference
	 */
	public String getExternal_reference() {
		return external_reference;
	}

	/**
	 * @param external_reference the external_reference to set
	 */
	public void setExternal_reference(String external_reference) {
		this.external_reference = external_reference;
	}

	/**
	 * @return the external_ref_date
	 */
	public String getExternal_ref_date() {
		return external_ref_date;
	}

	/**
	 * @param external_ref_date the external_ref_date to set
	 */
	public void setExternal_ref_date(String external_ref_date) {
		this.external_ref_date = external_ref_date;
	}

	/**
	 * @return the external_ref_date_hijri
	 */
	public String getExternal_ref_date_hijri() {
		return external_ref_date_hijri;
	}

	/**
	 * @param external_ref_date_hijri the external_ref_date_hijri to set
	 */
	public void setExternal_ref_date_hijri(String external_ref_date_hijri) {
		this.external_ref_date_hijri = external_ref_date_hijri;
	}

	/**
	 * @return the privacy
	 */
	public String getPrivacy() {
		return privacy;
	}

	/**
	 * @param privacy the privacy to set
	 */
	public void setPrivacy(String privacy) {
		this.privacy = privacy;
	}

	/**
	 * @return the priority
	 */
	public String getPriority() {
		return priority;
	}

	/**
	 * @param priority the priority to set
	 */
	public void setPriority(String priority) {
		this.priority = priority;
	}

	/**
	 * @return the serviceType
	 */
	public String getServiceType() {
		return serviceType;
	}

	/**
	 * @param serviceType the serviceType to set
	 */
	public void setServiceType(String serviceType) {
		this.serviceType = serviceType;
	}

}
