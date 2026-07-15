/**
 * DocumentFullInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class DocumentFullInfo  implements java.io.Serializable {
    private java.lang.String document_number;

    private java.lang.String document_copy_number;

    private java.lang.String owner_type_id;

    private java.lang.String owner_type_name;

    private java.lang.String owner_id;

    private java.lang.String owner_name;

    private java.lang.String owner_identity;

    private java.lang.String organization_commercial_no;

    private java.lang.String organization_code;

    private java.lang.String subject;

    private java.lang.String security_level_id;

    private java.lang.String security_level_name;

    private java.lang.String importance_id;

    private java.lang.String importance_name;

    private java.lang.String delivery_id;

    private java.lang.String delivery_name;

    private java.lang.String service_type_id;

    private java.lang.String service_type_name;

    private java.lang.String document_date;

    private java.lang.String document_date_hijri;

    private java.lang.String document_type;

    private java.lang.String created_by_contact_id;

    private java.lang.String created_by_contact_name;

    private java.lang.String created_by_department_id;

    private java.lang.String created_by_department_name;

    private java.lang.String received_document_number;

    private java.lang.String received_document_date;

    private java.lang.String received_document_date_hijri;

    private java.lang.String incoming_side_type_id;

    private java.lang.String incoming_side_type_name;

    private java.lang.String incoming_side_id;

    private java.lang.String incoming_side_name;

    private java.lang.String outgoing_side_type_id;

    private java.lang.String outgoing_side_type_name;

    private java.lang.String outgoing_side_id;

    private java.lang.String outgoing_side_name;

    private java.lang.String action_date;

    private java.lang.String action_date_hijri;

    private java.lang.String action_type_id;

    private java.lang.String action_type_name;

    private java.lang.String from_contact_id;

    private java.lang.String from_contact_name;

    private java.lang.String from_department_id;

    private java.lang.String from_department_name;

    private java.lang.String delegate_for_id;

    private java.lang.String delegate_for_name;

    private java.lang.String to_contact_id;

    private java.lang.String to_contact_name;

    private java.lang.String to_department_id;

    private java.lang.String to_department_name;

    private java.lang.String public_note;

    private java.lang.String private_note;

    private java.lang.String documentStatusMessage;

    private java.lang.String transfer_date;

    private java.lang.String transfer_date_hijri;

    private java.lang.String action_department;

    private java.lang.String attached_to;

    private java.lang.String docDescription;

    private java.lang.String action_from_date;

    private java.lang.String action_to_date;

    public DocumentFullInfo() {
    }

    public DocumentFullInfo(
           java.lang.String document_number,
           java.lang.String document_copy_number,
           java.lang.String owner_type_id,
           java.lang.String owner_type_name,
           java.lang.String owner_id,
           java.lang.String owner_name,
           java.lang.String owner_identity,
           java.lang.String organization_commercial_no,
           java.lang.String organization_code,
           java.lang.String subject,
           java.lang.String security_level_id,
           java.lang.String security_level_name,
           java.lang.String importance_id,
           java.lang.String importance_name,
           java.lang.String delivery_id,
           java.lang.String delivery_name,
           java.lang.String service_type_id,
           java.lang.String service_type_name,
           java.lang.String document_date,
           java.lang.String document_date_hijri,
           java.lang.String document_type,
           java.lang.String created_by_contact_id,
           java.lang.String created_by_contact_name,
           java.lang.String created_by_department_id,
           java.lang.String created_by_department_name,
           java.lang.String received_document_number,
           java.lang.String received_document_date,
           java.lang.String received_document_date_hijri,
           java.lang.String incoming_side_type_id,
           java.lang.String incoming_side_type_name,
           java.lang.String incoming_side_id,
           java.lang.String incoming_side_name,
           java.lang.String outgoing_side_type_id,
           java.lang.String outgoing_side_type_name,
           java.lang.String outgoing_side_id,
           java.lang.String outgoing_side_name,
           java.lang.String action_date,
           java.lang.String action_date_hijri,
           java.lang.String action_type_id,
           java.lang.String action_type_name,
           java.lang.String from_contact_id,
           java.lang.String from_contact_name,
           java.lang.String from_department_id,
           java.lang.String from_department_name,
           java.lang.String delegate_for_id,
           java.lang.String delegate_for_name,
           java.lang.String to_contact_id,
           java.lang.String to_contact_name,
           java.lang.String to_department_id,
           java.lang.String to_department_name,
           java.lang.String public_note,
           java.lang.String private_note,
           java.lang.String documentStatusMessage,
           java.lang.String transfer_date,
           java.lang.String transfer_date_hijri,
           java.lang.String action_department,
           java.lang.String attached_to,
           java.lang.String docDescription,
           java.lang.String action_from_date,
           java.lang.String action_to_date) {
           this.document_number = document_number;
           this.document_copy_number = document_copy_number;
           this.owner_type_id = owner_type_id;
           this.owner_type_name = owner_type_name;
           this.owner_id = owner_id;
           this.owner_name = owner_name;
           this.owner_identity = owner_identity;
           this.organization_commercial_no = organization_commercial_no;
           this.organization_code = organization_code;
           this.subject = subject;
           this.security_level_id = security_level_id;
           this.security_level_name = security_level_name;
           this.importance_id = importance_id;
           this.importance_name = importance_name;
           this.delivery_id = delivery_id;
           this.delivery_name = delivery_name;
           this.service_type_id = service_type_id;
           this.service_type_name = service_type_name;
           this.document_date = document_date;
           this.document_date_hijri = document_date_hijri;
           this.document_type = document_type;
           this.created_by_contact_id = created_by_contact_id;
           this.created_by_contact_name = created_by_contact_name;
           this.created_by_department_id = created_by_department_id;
           this.created_by_department_name = created_by_department_name;
           this.received_document_number = received_document_number;
           this.received_document_date = received_document_date;
           this.received_document_date_hijri = received_document_date_hijri;
           this.incoming_side_type_id = incoming_side_type_id;
           this.incoming_side_type_name = incoming_side_type_name;
           this.incoming_side_id = incoming_side_id;
           this.incoming_side_name = incoming_side_name;
           this.outgoing_side_type_id = outgoing_side_type_id;
           this.outgoing_side_type_name = outgoing_side_type_name;
           this.outgoing_side_id = outgoing_side_id;
           this.outgoing_side_name = outgoing_side_name;
           this.action_date = action_date;
           this.action_date_hijri = action_date_hijri;
           this.action_type_id = action_type_id;
           this.action_type_name = action_type_name;
           this.from_contact_id = from_contact_id;
           this.from_contact_name = from_contact_name;
           this.from_department_id = from_department_id;
           this.from_department_name = from_department_name;
           this.delegate_for_id = delegate_for_id;
           this.delegate_for_name = delegate_for_name;
           this.to_contact_id = to_contact_id;
           this.to_contact_name = to_contact_name;
           this.to_department_id = to_department_id;
           this.to_department_name = to_department_name;
           this.public_note = public_note;
           this.private_note = private_note;
           this.documentStatusMessage = documentStatusMessage;
           this.transfer_date = transfer_date;
           this.transfer_date_hijri = transfer_date_hijri;
           this.action_department = action_department;
           this.attached_to = attached_to;
           this.docDescription = docDescription;
           this.action_from_date = action_from_date;
           this.action_to_date = action_to_date;
    }


    /**
     * Gets the document_number value for this DocumentFullInfo.
     * 
     * @return document_number
     */
    public java.lang.String getDocument_number() {
        return document_number;
    }


    /**
     * Sets the document_number value for this DocumentFullInfo.
     * 
     * @param document_number
     */
    public void setDocument_number(java.lang.String document_number) {
        this.document_number = document_number;
    }


    /**
     * Gets the document_copy_number value for this DocumentFullInfo.
     * 
     * @return document_copy_number
     */
    public java.lang.String getDocument_copy_number() {
        return document_copy_number;
    }


    /**
     * Sets the document_copy_number value for this DocumentFullInfo.
     * 
     * @param document_copy_number
     */
    public void setDocument_copy_number(java.lang.String document_copy_number) {
        this.document_copy_number = document_copy_number;
    }


    /**
     * Gets the owner_type_id value for this DocumentFullInfo.
     * 
     * @return owner_type_id
     */
    public java.lang.String getOwner_type_id() {
        return owner_type_id;
    }


    /**
     * Sets the owner_type_id value for this DocumentFullInfo.
     * 
     * @param owner_type_id
     */
    public void setOwner_type_id(java.lang.String owner_type_id) {
        this.owner_type_id = owner_type_id;
    }


    /**
     * Gets the owner_type_name value for this DocumentFullInfo.
     * 
     * @return owner_type_name
     */
    public java.lang.String getOwner_type_name() {
        return owner_type_name;
    }


    /**
     * Sets the owner_type_name value for this DocumentFullInfo.
     * 
     * @param owner_type_name
     */
    public void setOwner_type_name(java.lang.String owner_type_name) {
        this.owner_type_name = owner_type_name;
    }


    /**
     * Gets the owner_id value for this DocumentFullInfo.
     * 
     * @return owner_id
     */
    public java.lang.String getOwner_id() {
        return owner_id;
    }


    /**
     * Sets the owner_id value for this DocumentFullInfo.
     * 
     * @param owner_id
     */
    public void setOwner_id(java.lang.String owner_id) {
        this.owner_id = owner_id;
    }


    /**
     * Gets the owner_name value for this DocumentFullInfo.
     * 
     * @return owner_name
     */
    public java.lang.String getOwner_name() {
        return owner_name;
    }


    /**
     * Sets the owner_name value for this DocumentFullInfo.
     * 
     * @param owner_name
     */
    public void setOwner_name(java.lang.String owner_name) {
        this.owner_name = owner_name;
    }


    /**
     * Gets the owner_identity value for this DocumentFullInfo.
     * 
     * @return owner_identity
     */
    public java.lang.String getOwner_identity() {
        return owner_identity;
    }


    /**
     * Sets the owner_identity value for this DocumentFullInfo.
     * 
     * @param owner_identity
     */
    public void setOwner_identity(java.lang.String owner_identity) {
        this.owner_identity = owner_identity;
    }


    /**
     * Gets the organization_commercial_no value for this DocumentFullInfo.
     * 
     * @return organization_commercial_no
     */
    public java.lang.String getOrganization_commercial_no() {
        return organization_commercial_no;
    }


    /**
     * Sets the organization_commercial_no value for this DocumentFullInfo.
     * 
     * @param organization_commercial_no
     */
    public void setOrganization_commercial_no(java.lang.String organization_commercial_no) {
        this.organization_commercial_no = organization_commercial_no;
    }


    /**
     * Gets the organization_code value for this DocumentFullInfo.
     * 
     * @return organization_code
     */
    public java.lang.String getOrganization_code() {
        return organization_code;
    }


    /**
     * Sets the organization_code value for this DocumentFullInfo.
     * 
     * @param organization_code
     */
    public void setOrganization_code(java.lang.String organization_code) {
        this.organization_code = organization_code;
    }


    /**
     * Gets the subject value for this DocumentFullInfo.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this DocumentFullInfo.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }


    /**
     * Gets the security_level_id value for this DocumentFullInfo.
     * 
     * @return security_level_id
     */
    public java.lang.String getSecurity_level_id() {
        return security_level_id;
    }


    /**
     * Sets the security_level_id value for this DocumentFullInfo.
     * 
     * @param security_level_id
     */
    public void setSecurity_level_id(java.lang.String security_level_id) {
        this.security_level_id = security_level_id;
    }


    /**
     * Gets the security_level_name value for this DocumentFullInfo.
     * 
     * @return security_level_name
     */
    public java.lang.String getSecurity_level_name() {
        return security_level_name;
    }


    /**
     * Sets the security_level_name value for this DocumentFullInfo.
     * 
     * @param security_level_name
     */
    public void setSecurity_level_name(java.lang.String security_level_name) {
        this.security_level_name = security_level_name;
    }


    /**
     * Gets the importance_id value for this DocumentFullInfo.
     * 
     * @return importance_id
     */
    public java.lang.String getImportance_id() {
        return importance_id;
    }


    /**
     * Sets the importance_id value for this DocumentFullInfo.
     * 
     * @param importance_id
     */
    public void setImportance_id(java.lang.String importance_id) {
        this.importance_id = importance_id;
    }


    /**
     * Gets the importance_name value for this DocumentFullInfo.
     * 
     * @return importance_name
     */
    public java.lang.String getImportance_name() {
        return importance_name;
    }


    /**
     * Sets the importance_name value for this DocumentFullInfo.
     * 
     * @param importance_name
     */
    public void setImportance_name(java.lang.String importance_name) {
        this.importance_name = importance_name;
    }


    /**
     * Gets the delivery_id value for this DocumentFullInfo.
     * 
     * @return delivery_id
     */
    public java.lang.String getDelivery_id() {
        return delivery_id;
    }


    /**
     * Sets the delivery_id value for this DocumentFullInfo.
     * 
     * @param delivery_id
     */
    public void setDelivery_id(java.lang.String delivery_id) {
        this.delivery_id = delivery_id;
    }


    /**
     * Gets the delivery_name value for this DocumentFullInfo.
     * 
     * @return delivery_name
     */
    public java.lang.String getDelivery_name() {
        return delivery_name;
    }


    /**
     * Sets the delivery_name value for this DocumentFullInfo.
     * 
     * @param delivery_name
     */
    public void setDelivery_name(java.lang.String delivery_name) {
        this.delivery_name = delivery_name;
    }


    /**
     * Gets the service_type_id value for this DocumentFullInfo.
     * 
     * @return service_type_id
     */
    public java.lang.String getService_type_id() {
        return service_type_id;
    }


    /**
     * Sets the service_type_id value for this DocumentFullInfo.
     * 
     * @param service_type_id
     */
    public void setService_type_id(java.lang.String service_type_id) {
        this.service_type_id = service_type_id;
    }


    /**
     * Gets the service_type_name value for this DocumentFullInfo.
     * 
     * @return service_type_name
     */
    public java.lang.String getService_type_name() {
        return service_type_name;
    }


    /**
     * Sets the service_type_name value for this DocumentFullInfo.
     * 
     * @param service_type_name
     */
    public void setService_type_name(java.lang.String service_type_name) {
        this.service_type_name = service_type_name;
    }


    /**
     * Gets the document_date value for this DocumentFullInfo.
     * 
     * @return document_date
     */
    public java.lang.String getDocument_date() {
        return document_date;
    }


    /**
     * Sets the document_date value for this DocumentFullInfo.
     * 
     * @param document_date
     */
    public void setDocument_date(java.lang.String document_date) {
        this.document_date = document_date;
    }


    /**
     * Gets the document_date_hijri value for this DocumentFullInfo.
     * 
     * @return document_date_hijri
     */
    public java.lang.String getDocument_date_hijri() {
        return document_date_hijri;
    }


    /**
     * Sets the document_date_hijri value for this DocumentFullInfo.
     * 
     * @param document_date_hijri
     */
    public void setDocument_date_hijri(java.lang.String document_date_hijri) {
        this.document_date_hijri = document_date_hijri;
    }


    /**
     * Gets the document_type value for this DocumentFullInfo.
     * 
     * @return document_type
     */
    public java.lang.String getDocument_type() {
        return document_type;
    }


    /**
     * Sets the document_type value for this DocumentFullInfo.
     * 
     * @param document_type
     */
    public void setDocument_type(java.lang.String document_type) {
        this.document_type = document_type;
    }


    /**
     * Gets the created_by_contact_id value for this DocumentFullInfo.
     * 
     * @return created_by_contact_id
     */
    public java.lang.String getCreated_by_contact_id() {
        return created_by_contact_id;
    }


    /**
     * Sets the created_by_contact_id value for this DocumentFullInfo.
     * 
     * @param created_by_contact_id
     */
    public void setCreated_by_contact_id(java.lang.String created_by_contact_id) {
        this.created_by_contact_id = created_by_contact_id;
    }


    /**
     * Gets the created_by_contact_name value for this DocumentFullInfo.
     * 
     * @return created_by_contact_name
     */
    public java.lang.String getCreated_by_contact_name() {
        return created_by_contact_name;
    }


    /**
     * Sets the created_by_contact_name value for this DocumentFullInfo.
     * 
     * @param created_by_contact_name
     */
    public void setCreated_by_contact_name(java.lang.String created_by_contact_name) {
        this.created_by_contact_name = created_by_contact_name;
    }


    /**
     * Gets the created_by_department_id value for this DocumentFullInfo.
     * 
     * @return created_by_department_id
     */
    public java.lang.String getCreated_by_department_id() {
        return created_by_department_id;
    }


    /**
     * Sets the created_by_department_id value for this DocumentFullInfo.
     * 
     * @param created_by_department_id
     */
    public void setCreated_by_department_id(java.lang.String created_by_department_id) {
        this.created_by_department_id = created_by_department_id;
    }


    /**
     * Gets the created_by_department_name value for this DocumentFullInfo.
     * 
     * @return created_by_department_name
     */
    public java.lang.String getCreated_by_department_name() {
        return created_by_department_name;
    }


    /**
     * Sets the created_by_department_name value for this DocumentFullInfo.
     * 
     * @param created_by_department_name
     */
    public void setCreated_by_department_name(java.lang.String created_by_department_name) {
        this.created_by_department_name = created_by_department_name;
    }


    /**
     * Gets the received_document_number value for this DocumentFullInfo.
     * 
     * @return received_document_number
     */
    public java.lang.String getReceived_document_number() {
        return received_document_number;
    }


    /**
     * Sets the received_document_number value for this DocumentFullInfo.
     * 
     * @param received_document_number
     */
    public void setReceived_document_number(java.lang.String received_document_number) {
        this.received_document_number = received_document_number;
    }


    /**
     * Gets the received_document_date value for this DocumentFullInfo.
     * 
     * @return received_document_date
     */
    public java.lang.String getReceived_document_date() {
        return received_document_date;
    }


    /**
     * Sets the received_document_date value for this DocumentFullInfo.
     * 
     * @param received_document_date
     */
    public void setReceived_document_date(java.lang.String received_document_date) {
        this.received_document_date = received_document_date;
    }


    /**
     * Gets the received_document_date_hijri value for this DocumentFullInfo.
     * 
     * @return received_document_date_hijri
     */
    public java.lang.String getReceived_document_date_hijri() {
        return received_document_date_hijri;
    }


    /**
     * Sets the received_document_date_hijri value for this DocumentFullInfo.
     * 
     * @param received_document_date_hijri
     */
    public void setReceived_document_date_hijri(java.lang.String received_document_date_hijri) {
        this.received_document_date_hijri = received_document_date_hijri;
    }


    /**
     * Gets the incoming_side_type_id value for this DocumentFullInfo.
     * 
     * @return incoming_side_type_id
     */
    public java.lang.String getIncoming_side_type_id() {
        return incoming_side_type_id;
    }


    /**
     * Sets the incoming_side_type_id value for this DocumentFullInfo.
     * 
     * @param incoming_side_type_id
     */
    public void setIncoming_side_type_id(java.lang.String incoming_side_type_id) {
        this.incoming_side_type_id = incoming_side_type_id;
    }


    /**
     * Gets the incoming_side_type_name value for this DocumentFullInfo.
     * 
     * @return incoming_side_type_name
     */
    public java.lang.String getIncoming_side_type_name() {
        return incoming_side_type_name;
    }


    /**
     * Sets the incoming_side_type_name value for this DocumentFullInfo.
     * 
     * @param incoming_side_type_name
     */
    public void setIncoming_side_type_name(java.lang.String incoming_side_type_name) {
        this.incoming_side_type_name = incoming_side_type_name;
    }


    /**
     * Gets the incoming_side_id value for this DocumentFullInfo.
     * 
     * @return incoming_side_id
     */
    public java.lang.String getIncoming_side_id() {
        return incoming_side_id;
    }


    /**
     * Sets the incoming_side_id value for this DocumentFullInfo.
     * 
     * @param incoming_side_id
     */
    public void setIncoming_side_id(java.lang.String incoming_side_id) {
        this.incoming_side_id = incoming_side_id;
    }


    /**
     * Gets the incoming_side_name value for this DocumentFullInfo.
     * 
     * @return incoming_side_name
     */
    public java.lang.String getIncoming_side_name() {
        return incoming_side_name;
    }


    /**
     * Sets the incoming_side_name value for this DocumentFullInfo.
     * 
     * @param incoming_side_name
     */
    public void setIncoming_side_name(java.lang.String incoming_side_name) {
        this.incoming_side_name = incoming_side_name;
    }


    /**
     * Gets the outgoing_side_type_id value for this DocumentFullInfo.
     * 
     * @return outgoing_side_type_id
     */
    public java.lang.String getOutgoing_side_type_id() {
        return outgoing_side_type_id;
    }


    /**
     * Sets the outgoing_side_type_id value for this DocumentFullInfo.
     * 
     * @param outgoing_side_type_id
     */
    public void setOutgoing_side_type_id(java.lang.String outgoing_side_type_id) {
        this.outgoing_side_type_id = outgoing_side_type_id;
    }


    /**
     * Gets the outgoing_side_type_name value for this DocumentFullInfo.
     * 
     * @return outgoing_side_type_name
     */
    public java.lang.String getOutgoing_side_type_name() {
        return outgoing_side_type_name;
    }


    /**
     * Sets the outgoing_side_type_name value for this DocumentFullInfo.
     * 
     * @param outgoing_side_type_name
     */
    public void setOutgoing_side_type_name(java.lang.String outgoing_side_type_name) {
        this.outgoing_side_type_name = outgoing_side_type_name;
    }


    /**
     * Gets the outgoing_side_id value for this DocumentFullInfo.
     * 
     * @return outgoing_side_id
     */
    public java.lang.String getOutgoing_side_id() {
        return outgoing_side_id;
    }


    /**
     * Sets the outgoing_side_id value for this DocumentFullInfo.
     * 
     * @param outgoing_side_id
     */
    public void setOutgoing_side_id(java.lang.String outgoing_side_id) {
        this.outgoing_side_id = outgoing_side_id;
    }


    /**
     * Gets the outgoing_side_name value for this DocumentFullInfo.
     * 
     * @return outgoing_side_name
     */
    public java.lang.String getOutgoing_side_name() {
        return outgoing_side_name;
    }


    /**
     * Sets the outgoing_side_name value for this DocumentFullInfo.
     * 
     * @param outgoing_side_name
     */
    public void setOutgoing_side_name(java.lang.String outgoing_side_name) {
        this.outgoing_side_name = outgoing_side_name;
    }


    /**
     * Gets the action_date value for this DocumentFullInfo.
     * 
     * @return action_date
     */
    public java.lang.String getAction_date() {
        return action_date;
    }


    /**
     * Sets the action_date value for this DocumentFullInfo.
     * 
     * @param action_date
     */
    public void setAction_date(java.lang.String action_date) {
        this.action_date = action_date;
    }


    /**
     * Gets the action_date_hijri value for this DocumentFullInfo.
     * 
     * @return action_date_hijri
     */
    public java.lang.String getAction_date_hijri() {
        return action_date_hijri;
    }


    /**
     * Sets the action_date_hijri value for this DocumentFullInfo.
     * 
     * @param action_date_hijri
     */
    public void setAction_date_hijri(java.lang.String action_date_hijri) {
        this.action_date_hijri = action_date_hijri;
    }


    /**
     * Gets the action_type_id value for this DocumentFullInfo.
     * 
     * @return action_type_id
     */
    public java.lang.String getAction_type_id() {
        return action_type_id;
    }


    /**
     * Sets the action_type_id value for this DocumentFullInfo.
     * 
     * @param action_type_id
     */
    public void setAction_type_id(java.lang.String action_type_id) {
        this.action_type_id = action_type_id;
    }


    /**
     * Gets the action_type_name value for this DocumentFullInfo.
     * 
     * @return action_type_name
     */
    public java.lang.String getAction_type_name() {
        return action_type_name;
    }


    /**
     * Sets the action_type_name value for this DocumentFullInfo.
     * 
     * @param action_type_name
     */
    public void setAction_type_name(java.lang.String action_type_name) {
        this.action_type_name = action_type_name;
    }


    /**
     * Gets the from_contact_id value for this DocumentFullInfo.
     * 
     * @return from_contact_id
     */
    public java.lang.String getFrom_contact_id() {
        return from_contact_id;
    }


    /**
     * Sets the from_contact_id value for this DocumentFullInfo.
     * 
     * @param from_contact_id
     */
    public void setFrom_contact_id(java.lang.String from_contact_id) {
        this.from_contact_id = from_contact_id;
    }


    /**
     * Gets the from_contact_name value for this DocumentFullInfo.
     * 
     * @return from_contact_name
     */
    public java.lang.String getFrom_contact_name() {
        return from_contact_name;
    }


    /**
     * Sets the from_contact_name value for this DocumentFullInfo.
     * 
     * @param from_contact_name
     */
    public void setFrom_contact_name(java.lang.String from_contact_name) {
        this.from_contact_name = from_contact_name;
    }


    /**
     * Gets the from_department_id value for this DocumentFullInfo.
     * 
     * @return from_department_id
     */
    public java.lang.String getFrom_department_id() {
        return from_department_id;
    }


    /**
     * Sets the from_department_id value for this DocumentFullInfo.
     * 
     * @param from_department_id
     */
    public void setFrom_department_id(java.lang.String from_department_id) {
        this.from_department_id = from_department_id;
    }


    /**
     * Gets the from_department_name value for this DocumentFullInfo.
     * 
     * @return from_department_name
     */
    public java.lang.String getFrom_department_name() {
        return from_department_name;
    }


    /**
     * Sets the from_department_name value for this DocumentFullInfo.
     * 
     * @param from_department_name
     */
    public void setFrom_department_name(java.lang.String from_department_name) {
        this.from_department_name = from_department_name;
    }


    /**
     * Gets the delegate_for_id value for this DocumentFullInfo.
     * 
     * @return delegate_for_id
     */
    public java.lang.String getDelegate_for_id() {
        return delegate_for_id;
    }


    /**
     * Sets the delegate_for_id value for this DocumentFullInfo.
     * 
     * @param delegate_for_id
     */
    public void setDelegate_for_id(java.lang.String delegate_for_id) {
        this.delegate_for_id = delegate_for_id;
    }


    /**
     * Gets the delegate_for_name value for this DocumentFullInfo.
     * 
     * @return delegate_for_name
     */
    public java.lang.String getDelegate_for_name() {
        return delegate_for_name;
    }


    /**
     * Sets the delegate_for_name value for this DocumentFullInfo.
     * 
     * @param delegate_for_name
     */
    public void setDelegate_for_name(java.lang.String delegate_for_name) {
        this.delegate_for_name = delegate_for_name;
    }


    /**
     * Gets the to_contact_id value for this DocumentFullInfo.
     * 
     * @return to_contact_id
     */
    public java.lang.String getTo_contact_id() {
        return to_contact_id;
    }


    /**
     * Sets the to_contact_id value for this DocumentFullInfo.
     * 
     * @param to_contact_id
     */
    public void setTo_contact_id(java.lang.String to_contact_id) {
        this.to_contact_id = to_contact_id;
    }


    /**
     * Gets the to_contact_name value for this DocumentFullInfo.
     * 
     * @return to_contact_name
     */
    public java.lang.String getTo_contact_name() {
        return to_contact_name;
    }


    /**
     * Sets the to_contact_name value for this DocumentFullInfo.
     * 
     * @param to_contact_name
     */
    public void setTo_contact_name(java.lang.String to_contact_name) {
        this.to_contact_name = to_contact_name;
    }


    /**
     * Gets the to_department_id value for this DocumentFullInfo.
     * 
     * @return to_department_id
     */
    public java.lang.String getTo_department_id() {
        return to_department_id;
    }


    /**
     * Sets the to_department_id value for this DocumentFullInfo.
     * 
     * @param to_department_id
     */
    public void setTo_department_id(java.lang.String to_department_id) {
        this.to_department_id = to_department_id;
    }


    /**
     * Gets the to_department_name value for this DocumentFullInfo.
     * 
     * @return to_department_name
     */
    public java.lang.String getTo_department_name() {
        return to_department_name;
    }


    /**
     * Sets the to_department_name value for this DocumentFullInfo.
     * 
     * @param to_department_name
     */
    public void setTo_department_name(java.lang.String to_department_name) {
        this.to_department_name = to_department_name;
    }


    /**
     * Gets the public_note value for this DocumentFullInfo.
     * 
     * @return public_note
     */
    public java.lang.String getPublic_note() {
        return public_note;
    }


    /**
     * Sets the public_note value for this DocumentFullInfo.
     * 
     * @param public_note
     */
    public void setPublic_note(java.lang.String public_note) {
        this.public_note = public_note;
    }


    /**
     * Gets the private_note value for this DocumentFullInfo.
     * 
     * @return private_note
     */
    public java.lang.String getPrivate_note() {
        return private_note;
    }


    /**
     * Sets the private_note value for this DocumentFullInfo.
     * 
     * @param private_note
     */
    public void setPrivate_note(java.lang.String private_note) {
        this.private_note = private_note;
    }


    /**
     * Gets the documentStatusMessage value for this DocumentFullInfo.
     * 
     * @return documentStatusMessage
     */
    public java.lang.String getDocumentStatusMessage() {
        return documentStatusMessage;
    }


    /**
     * Sets the documentStatusMessage value for this DocumentFullInfo.
     * 
     * @param documentStatusMessage
     */
    public void setDocumentStatusMessage(java.lang.String documentStatusMessage) {
        this.documentStatusMessage = documentStatusMessage;
    }


    /**
     * Gets the transfer_date value for this DocumentFullInfo.
     * 
     * @return transfer_date
     */
    public java.lang.String getTransfer_date() {
        return transfer_date;
    }


    /**
     * Sets the transfer_date value for this DocumentFullInfo.
     * 
     * @param transfer_date
     */
    public void setTransfer_date(java.lang.String transfer_date) {
        this.transfer_date = transfer_date;
    }


    /**
     * Gets the transfer_date_hijri value for this DocumentFullInfo.
     * 
     * @return transfer_date_hijri
     */
    public java.lang.String getTransfer_date_hijri() {
        return transfer_date_hijri;
    }


    /**
     * Sets the transfer_date_hijri value for this DocumentFullInfo.
     * 
     * @param transfer_date_hijri
     */
    public void setTransfer_date_hijri(java.lang.String transfer_date_hijri) {
        this.transfer_date_hijri = transfer_date_hijri;
    }


    /**
     * Gets the action_department value for this DocumentFullInfo.
     * 
     * @return action_department
     */
    public java.lang.String getAction_department() {
        return action_department;
    }


    /**
     * Sets the action_department value for this DocumentFullInfo.
     * 
     * @param action_department
     */
    public void setAction_department(java.lang.String action_department) {
        this.action_department = action_department;
    }


    /**
     * Gets the attached_to value for this DocumentFullInfo.
     * 
     * @return attached_to
     */
    public java.lang.String getAttached_to() {
        return attached_to;
    }


    /**
     * Sets the attached_to value for this DocumentFullInfo.
     * 
     * @param attached_to
     */
    public void setAttached_to(java.lang.String attached_to) {
        this.attached_to = attached_to;
    }


    /**
     * Gets the docDescription value for this DocumentFullInfo.
     * 
     * @return docDescription
     */
    public java.lang.String getDocDescription() {
        return docDescription;
    }


    /**
     * Sets the docDescription value for this DocumentFullInfo.
     * 
     * @param docDescription
     */
    public void setDocDescription(java.lang.String docDescription) {
        this.docDescription = docDescription;
    }


    /**
     * Gets the action_from_date value for this DocumentFullInfo.
     * 
     * @return action_from_date
     */
    public java.lang.String getAction_from_date() {
        return action_from_date;
    }


    /**
     * Sets the action_from_date value for this DocumentFullInfo.
     * 
     * @param action_from_date
     */
    public void setAction_from_date(java.lang.String action_from_date) {
        this.action_from_date = action_from_date;
    }


    /**
     * Gets the action_to_date value for this DocumentFullInfo.
     * 
     * @return action_to_date
     */
    public java.lang.String getAction_to_date() {
        return action_to_date;
    }


    /**
     * Sets the action_to_date value for this DocumentFullInfo.
     * 
     * @param action_to_date
     */
    public void setAction_to_date(java.lang.String action_to_date) {
        this.action_to_date = action_to_date;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DocumentFullInfo)) return false;
        DocumentFullInfo other = (DocumentFullInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.document_number==null && other.getDocument_number()==null) || 
             (this.document_number!=null &&
              this.document_number.equals(other.getDocument_number()))) &&
            ((this.document_copy_number==null && other.getDocument_copy_number()==null) || 
             (this.document_copy_number!=null &&
              this.document_copy_number.equals(other.getDocument_copy_number()))) &&
            ((this.owner_type_id==null && other.getOwner_type_id()==null) || 
             (this.owner_type_id!=null &&
              this.owner_type_id.equals(other.getOwner_type_id()))) &&
            ((this.owner_type_name==null && other.getOwner_type_name()==null) || 
             (this.owner_type_name!=null &&
              this.owner_type_name.equals(other.getOwner_type_name()))) &&
            ((this.owner_id==null && other.getOwner_id()==null) || 
             (this.owner_id!=null &&
              this.owner_id.equals(other.getOwner_id()))) &&
            ((this.owner_name==null && other.getOwner_name()==null) || 
             (this.owner_name!=null &&
              this.owner_name.equals(other.getOwner_name()))) &&
            ((this.owner_identity==null && other.getOwner_identity()==null) || 
             (this.owner_identity!=null &&
              this.owner_identity.equals(other.getOwner_identity()))) &&
            ((this.organization_commercial_no==null && other.getOrganization_commercial_no()==null) || 
             (this.organization_commercial_no!=null &&
              this.organization_commercial_no.equals(other.getOrganization_commercial_no()))) &&
            ((this.organization_code==null && other.getOrganization_code()==null) || 
             (this.organization_code!=null &&
              this.organization_code.equals(other.getOrganization_code()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject()))) &&
            ((this.security_level_id==null && other.getSecurity_level_id()==null) || 
             (this.security_level_id!=null &&
              this.security_level_id.equals(other.getSecurity_level_id()))) &&
            ((this.security_level_name==null && other.getSecurity_level_name()==null) || 
             (this.security_level_name!=null &&
              this.security_level_name.equals(other.getSecurity_level_name()))) &&
            ((this.importance_id==null && other.getImportance_id()==null) || 
             (this.importance_id!=null &&
              this.importance_id.equals(other.getImportance_id()))) &&
            ((this.importance_name==null && other.getImportance_name()==null) || 
             (this.importance_name!=null &&
              this.importance_name.equals(other.getImportance_name()))) &&
            ((this.delivery_id==null && other.getDelivery_id()==null) || 
             (this.delivery_id!=null &&
              this.delivery_id.equals(other.getDelivery_id()))) &&
            ((this.delivery_name==null && other.getDelivery_name()==null) || 
             (this.delivery_name!=null &&
              this.delivery_name.equals(other.getDelivery_name()))) &&
            ((this.service_type_id==null && other.getService_type_id()==null) || 
             (this.service_type_id!=null &&
              this.service_type_id.equals(other.getService_type_id()))) &&
            ((this.service_type_name==null && other.getService_type_name()==null) || 
             (this.service_type_name!=null &&
              this.service_type_name.equals(other.getService_type_name()))) &&
            ((this.document_date==null && other.getDocument_date()==null) || 
             (this.document_date!=null &&
              this.document_date.equals(other.getDocument_date()))) &&
            ((this.document_date_hijri==null && other.getDocument_date_hijri()==null) || 
             (this.document_date_hijri!=null &&
              this.document_date_hijri.equals(other.getDocument_date_hijri()))) &&
            ((this.document_type==null && other.getDocument_type()==null) || 
             (this.document_type!=null &&
              this.document_type.equals(other.getDocument_type()))) &&
            ((this.created_by_contact_id==null && other.getCreated_by_contact_id()==null) || 
             (this.created_by_contact_id!=null &&
              this.created_by_contact_id.equals(other.getCreated_by_contact_id()))) &&
            ((this.created_by_contact_name==null && other.getCreated_by_contact_name()==null) || 
             (this.created_by_contact_name!=null &&
              this.created_by_contact_name.equals(other.getCreated_by_contact_name()))) &&
            ((this.created_by_department_id==null && other.getCreated_by_department_id()==null) || 
             (this.created_by_department_id!=null &&
              this.created_by_department_id.equals(other.getCreated_by_department_id()))) &&
            ((this.created_by_department_name==null && other.getCreated_by_department_name()==null) || 
             (this.created_by_department_name!=null &&
              this.created_by_department_name.equals(other.getCreated_by_department_name()))) &&
            ((this.received_document_number==null && other.getReceived_document_number()==null) || 
             (this.received_document_number!=null &&
              this.received_document_number.equals(other.getReceived_document_number()))) &&
            ((this.received_document_date==null && other.getReceived_document_date()==null) || 
             (this.received_document_date!=null &&
              this.received_document_date.equals(other.getReceived_document_date()))) &&
            ((this.received_document_date_hijri==null && other.getReceived_document_date_hijri()==null) || 
             (this.received_document_date_hijri!=null &&
              this.received_document_date_hijri.equals(other.getReceived_document_date_hijri()))) &&
            ((this.incoming_side_type_id==null && other.getIncoming_side_type_id()==null) || 
             (this.incoming_side_type_id!=null &&
              this.incoming_side_type_id.equals(other.getIncoming_side_type_id()))) &&
            ((this.incoming_side_type_name==null && other.getIncoming_side_type_name()==null) || 
             (this.incoming_side_type_name!=null &&
              this.incoming_side_type_name.equals(other.getIncoming_side_type_name()))) &&
            ((this.incoming_side_id==null && other.getIncoming_side_id()==null) || 
             (this.incoming_side_id!=null &&
              this.incoming_side_id.equals(other.getIncoming_side_id()))) &&
            ((this.incoming_side_name==null && other.getIncoming_side_name()==null) || 
             (this.incoming_side_name!=null &&
              this.incoming_side_name.equals(other.getIncoming_side_name()))) &&
            ((this.outgoing_side_type_id==null && other.getOutgoing_side_type_id()==null) || 
             (this.outgoing_side_type_id!=null &&
              this.outgoing_side_type_id.equals(other.getOutgoing_side_type_id()))) &&
            ((this.outgoing_side_type_name==null && other.getOutgoing_side_type_name()==null) || 
             (this.outgoing_side_type_name!=null &&
              this.outgoing_side_type_name.equals(other.getOutgoing_side_type_name()))) &&
            ((this.outgoing_side_id==null && other.getOutgoing_side_id()==null) || 
             (this.outgoing_side_id!=null &&
              this.outgoing_side_id.equals(other.getOutgoing_side_id()))) &&
            ((this.outgoing_side_name==null && other.getOutgoing_side_name()==null) || 
             (this.outgoing_side_name!=null &&
              this.outgoing_side_name.equals(other.getOutgoing_side_name()))) &&
            ((this.action_date==null && other.getAction_date()==null) || 
             (this.action_date!=null &&
              this.action_date.equals(other.getAction_date()))) &&
            ((this.action_date_hijri==null && other.getAction_date_hijri()==null) || 
             (this.action_date_hijri!=null &&
              this.action_date_hijri.equals(other.getAction_date_hijri()))) &&
            ((this.action_type_id==null && other.getAction_type_id()==null) || 
             (this.action_type_id!=null &&
              this.action_type_id.equals(other.getAction_type_id()))) &&
            ((this.action_type_name==null && other.getAction_type_name()==null) || 
             (this.action_type_name!=null &&
              this.action_type_name.equals(other.getAction_type_name()))) &&
            ((this.from_contact_id==null && other.getFrom_contact_id()==null) || 
             (this.from_contact_id!=null &&
              this.from_contact_id.equals(other.getFrom_contact_id()))) &&
            ((this.from_contact_name==null && other.getFrom_contact_name()==null) || 
             (this.from_contact_name!=null &&
              this.from_contact_name.equals(other.getFrom_contact_name()))) &&
            ((this.from_department_id==null && other.getFrom_department_id()==null) || 
             (this.from_department_id!=null &&
              this.from_department_id.equals(other.getFrom_department_id()))) &&
            ((this.from_department_name==null && other.getFrom_department_name()==null) || 
             (this.from_department_name!=null &&
              this.from_department_name.equals(other.getFrom_department_name()))) &&
            ((this.delegate_for_id==null && other.getDelegate_for_id()==null) || 
             (this.delegate_for_id!=null &&
              this.delegate_for_id.equals(other.getDelegate_for_id()))) &&
            ((this.delegate_for_name==null && other.getDelegate_for_name()==null) || 
             (this.delegate_for_name!=null &&
              this.delegate_for_name.equals(other.getDelegate_for_name()))) &&
            ((this.to_contact_id==null && other.getTo_contact_id()==null) || 
             (this.to_contact_id!=null &&
              this.to_contact_id.equals(other.getTo_contact_id()))) &&
            ((this.to_contact_name==null && other.getTo_contact_name()==null) || 
             (this.to_contact_name!=null &&
              this.to_contact_name.equals(other.getTo_contact_name()))) &&
            ((this.to_department_id==null && other.getTo_department_id()==null) || 
             (this.to_department_id!=null &&
              this.to_department_id.equals(other.getTo_department_id()))) &&
            ((this.to_department_name==null && other.getTo_department_name()==null) || 
             (this.to_department_name!=null &&
              this.to_department_name.equals(other.getTo_department_name()))) &&
            ((this.public_note==null && other.getPublic_note()==null) || 
             (this.public_note!=null &&
              this.public_note.equals(other.getPublic_note()))) &&
            ((this.private_note==null && other.getPrivate_note()==null) || 
             (this.private_note!=null &&
              this.private_note.equals(other.getPrivate_note()))) &&
            ((this.documentStatusMessage==null && other.getDocumentStatusMessage()==null) || 
             (this.documentStatusMessage!=null &&
              this.documentStatusMessage.equals(other.getDocumentStatusMessage()))) &&
            ((this.transfer_date==null && other.getTransfer_date()==null) || 
             (this.transfer_date!=null &&
              this.transfer_date.equals(other.getTransfer_date()))) &&
            ((this.transfer_date_hijri==null && other.getTransfer_date_hijri()==null) || 
             (this.transfer_date_hijri!=null &&
              this.transfer_date_hijri.equals(other.getTransfer_date_hijri()))) &&
            ((this.action_department==null && other.getAction_department()==null) || 
             (this.action_department!=null &&
              this.action_department.equals(other.getAction_department()))) &&
            ((this.attached_to==null && other.getAttached_to()==null) || 
             (this.attached_to!=null &&
              this.attached_to.equals(other.getAttached_to()))) &&
            ((this.docDescription==null && other.getDocDescription()==null) || 
             (this.docDescription!=null &&
              this.docDescription.equals(other.getDocDescription()))) &&
            ((this.action_from_date==null && other.getAction_from_date()==null) || 
             (this.action_from_date!=null &&
              this.action_from_date.equals(other.getAction_from_date()))) &&
            ((this.action_to_date==null && other.getAction_to_date()==null) || 
             (this.action_to_date!=null &&
              this.action_to_date.equals(other.getAction_to_date())));
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = 1;
        if (getDocument_number() != null) {
            _hashCode += getDocument_number().hashCode();
        }
        if (getDocument_copy_number() != null) {
            _hashCode += getDocument_copy_number().hashCode();
        }
        if (getOwner_type_id() != null) {
            _hashCode += getOwner_type_id().hashCode();
        }
        if (getOwner_type_name() != null) {
            _hashCode += getOwner_type_name().hashCode();
        }
        if (getOwner_id() != null) {
            _hashCode += getOwner_id().hashCode();
        }
        if (getOwner_name() != null) {
            _hashCode += getOwner_name().hashCode();
        }
        if (getOwner_identity() != null) {
            _hashCode += getOwner_identity().hashCode();
        }
        if (getOrganization_commercial_no() != null) {
            _hashCode += getOrganization_commercial_no().hashCode();
        }
        if (getOrganization_code() != null) {
            _hashCode += getOrganization_code().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        if (getSecurity_level_id() != null) {
            _hashCode += getSecurity_level_id().hashCode();
        }
        if (getSecurity_level_name() != null) {
            _hashCode += getSecurity_level_name().hashCode();
        }
        if (getImportance_id() != null) {
            _hashCode += getImportance_id().hashCode();
        }
        if (getImportance_name() != null) {
            _hashCode += getImportance_name().hashCode();
        }
        if (getDelivery_id() != null) {
            _hashCode += getDelivery_id().hashCode();
        }
        if (getDelivery_name() != null) {
            _hashCode += getDelivery_name().hashCode();
        }
        if (getService_type_id() != null) {
            _hashCode += getService_type_id().hashCode();
        }
        if (getService_type_name() != null) {
            _hashCode += getService_type_name().hashCode();
        }
        if (getDocument_date() != null) {
            _hashCode += getDocument_date().hashCode();
        }
        if (getDocument_date_hijri() != null) {
            _hashCode += getDocument_date_hijri().hashCode();
        }
        if (getDocument_type() != null) {
            _hashCode += getDocument_type().hashCode();
        }
        if (getCreated_by_contact_id() != null) {
            _hashCode += getCreated_by_contact_id().hashCode();
        }
        if (getCreated_by_contact_name() != null) {
            _hashCode += getCreated_by_contact_name().hashCode();
        }
        if (getCreated_by_department_id() != null) {
            _hashCode += getCreated_by_department_id().hashCode();
        }
        if (getCreated_by_department_name() != null) {
            _hashCode += getCreated_by_department_name().hashCode();
        }
        if (getReceived_document_number() != null) {
            _hashCode += getReceived_document_number().hashCode();
        }
        if (getReceived_document_date() != null) {
            _hashCode += getReceived_document_date().hashCode();
        }
        if (getReceived_document_date_hijri() != null) {
            _hashCode += getReceived_document_date_hijri().hashCode();
        }
        if (getIncoming_side_type_id() != null) {
            _hashCode += getIncoming_side_type_id().hashCode();
        }
        if (getIncoming_side_type_name() != null) {
            _hashCode += getIncoming_side_type_name().hashCode();
        }
        if (getIncoming_side_id() != null) {
            _hashCode += getIncoming_side_id().hashCode();
        }
        if (getIncoming_side_name() != null) {
            _hashCode += getIncoming_side_name().hashCode();
        }
        if (getOutgoing_side_type_id() != null) {
            _hashCode += getOutgoing_side_type_id().hashCode();
        }
        if (getOutgoing_side_type_name() != null) {
            _hashCode += getOutgoing_side_type_name().hashCode();
        }
        if (getOutgoing_side_id() != null) {
            _hashCode += getOutgoing_side_id().hashCode();
        }
        if (getOutgoing_side_name() != null) {
            _hashCode += getOutgoing_side_name().hashCode();
        }
        if (getAction_date() != null) {
            _hashCode += getAction_date().hashCode();
        }
        if (getAction_date_hijri() != null) {
            _hashCode += getAction_date_hijri().hashCode();
        }
        if (getAction_type_id() != null) {
            _hashCode += getAction_type_id().hashCode();
        }
        if (getAction_type_name() != null) {
            _hashCode += getAction_type_name().hashCode();
        }
        if (getFrom_contact_id() != null) {
            _hashCode += getFrom_contact_id().hashCode();
        }
        if (getFrom_contact_name() != null) {
            _hashCode += getFrom_contact_name().hashCode();
        }
        if (getFrom_department_id() != null) {
            _hashCode += getFrom_department_id().hashCode();
        }
        if (getFrom_department_name() != null) {
            _hashCode += getFrom_department_name().hashCode();
        }
        if (getDelegate_for_id() != null) {
            _hashCode += getDelegate_for_id().hashCode();
        }
        if (getDelegate_for_name() != null) {
            _hashCode += getDelegate_for_name().hashCode();
        }
        if (getTo_contact_id() != null) {
            _hashCode += getTo_contact_id().hashCode();
        }
        if (getTo_contact_name() != null) {
            _hashCode += getTo_contact_name().hashCode();
        }
        if (getTo_department_id() != null) {
            _hashCode += getTo_department_id().hashCode();
        }
        if (getTo_department_name() != null) {
            _hashCode += getTo_department_name().hashCode();
        }
        if (getPublic_note() != null) {
            _hashCode += getPublic_note().hashCode();
        }
        if (getPrivate_note() != null) {
            _hashCode += getPrivate_note().hashCode();
        }
        if (getDocumentStatusMessage() != null) {
            _hashCode += getDocumentStatusMessage().hashCode();
        }
        if (getTransfer_date() != null) {
            _hashCode += getTransfer_date().hashCode();
        }
        if (getTransfer_date_hijri() != null) {
            _hashCode += getTransfer_date_hijri().hashCode();
        }
        if (getAction_department() != null) {
            _hashCode += getAction_department().hashCode();
        }
        if (getAttached_to() != null) {
            _hashCode += getAttached_to().hashCode();
        }
        if (getDocDescription() != null) {
            _hashCode += getDocDescription().hashCode();
        }
        if (getAction_from_date() != null) {
            _hashCode += getAction_from_date().hashCode();
        }
        if (getAction_to_date() != null) {
            _hashCode += getAction_to_date().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DocumentFullInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "documentFullInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_copy_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_copy_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_identity");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_identity"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("organization_commercial_no");
        elemField.setXmlName(new javax.xml.namespace.QName("", "organization_commercial_no"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("organization_code");
        elemField.setXmlName(new javax.xml.namespace.QName("", "organization_code"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("subject");
        elemField.setXmlName(new javax.xml.namespace.QName("", "subject"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("security_level_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "security_level_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("security_level_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "security_level_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("importance_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "importance_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("importance_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "importance_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delivery_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delivery_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delivery_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delivery_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("service_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "service_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("service_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "service_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("created_by_contact_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "created_by_contact_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("created_by_contact_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "created_by_contact_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("created_by_department_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "created_by_department_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("created_by_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "created_by_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("received_document_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "received_document_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("received_document_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "received_document_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("received_document_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "received_document_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incoming_side_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incoming_side_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incoming_side_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incoming_side_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incoming_side_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incoming_side_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incoming_side_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incoming_side_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outgoing_side_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "outgoing_side_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outgoing_side_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "outgoing_side_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outgoing_side_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "outgoing_side_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outgoing_side_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "outgoing_side_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("from_contact_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "from_contact_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("from_contact_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "from_contact_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("from_department_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "from_department_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("from_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "from_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delegate_for_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delegate_for_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delegate_for_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delegate_for_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("to_contact_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "to_contact_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("to_contact_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "to_contact_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("to_department_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "to_department_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("to_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "to_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("public_note");
        elemField.setXmlName(new javax.xml.namespace.QName("", "public_note"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("private_note");
        elemField.setXmlName(new javax.xml.namespace.QName("", "private_note"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentStatusMessage");
        elemField.setXmlName(new javax.xml.namespace.QName("", "documentStatusMessage"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_department");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_department"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attached_to");
        elemField.setXmlName(new javax.xml.namespace.QName("", "attached_to"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docDescription");
        elemField.setXmlName(new javax.xml.namespace.QName("", "docDescription"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_from_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_from_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("action_to_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "action_to_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
    }

    /**
     * Return type metadata object
     */
    public static org.apache.axis.description.TypeDesc getTypeDesc() {
        return typeDesc;
    }

    /**
     * Get Custom Serializer
     */
    public static org.apache.axis.encoding.Serializer getSerializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanSerializer(
            _javaType, _xmlType, typeDesc);
    }

    /**
     * Get Custom Deserializer
     */
    public static org.apache.axis.encoding.Deserializer getDeserializer(
           java.lang.String mechType, 
           java.lang.Class _javaType,  
           javax.xml.namespace.QName _xmlType) {
        return 
          new  org.apache.axis.encoding.ser.BeanDeserializer(
            _javaType, _xmlType, typeDesc);
    }

}
