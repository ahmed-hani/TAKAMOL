/**
 * LastDocumentAction.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class LastDocumentAction  implements java.io.Serializable {
    private java.lang.String document_id;

    private java.lang.String document_number;

    private java.lang.String document_copy_number;

    private java.lang.String owner_id;

    private java.lang.String owner_type_id;

    private java.lang.String owner_name;

    private java.lang.String owner_mobile;

    private java.lang.String owner_email;

    private java.lang.String owner_identity;

    private java.lang.String organization_commercial_no;

    private java.lang.String organization_code;

    private java.lang.String created_by_contact_id;

    private java.lang.String created_by_contact_name;

    private java.lang.String created_by_department_id;

    private java.lang.String created_by_department_name;

    private java.lang.String service_type_id;

    private java.lang.String service_type_name;

    private java.lang.String security_level_id;

    private java.lang.String security_level_name;

    private java.lang.String document_type;

    private java.lang.String subject;

    private java.lang.String received_document_number;

    private java.lang.String received_document_date;

    private java.lang.String received_document_date_hijri;

    private java.lang.String incoming_side_id;

    private java.lang.String incoming_side_type_id;

    private java.lang.String incoming_side_name;

    private java.lang.String document_date;

    private java.lang.String document_date_hijri;

    private java.lang.String doc_barcode;

    private java.lang.String state_name;

    private java.lang.String last_action_id;

    private java.lang.String last_action_name;

    private java.lang.String last_transaction_date;

    private java.lang.String last_transaction_date_hjri;

    private java.lang.String last_transaction_usr_id;

    private java.lang.String last_transaction_usr_name;

    private java.lang.String last_transaction_prv_note;

    private java.lang.String last_transaction_pub_note;

    private java.lang.String last_transfer_trans_timestamp;

    private java.lang.String last_transfer_trans_timestamp_hjri;

    private java.lang.String last_transfer_trans_usr_id;

    private java.lang.String last_transfer_trans_usr_name;

    private java.lang.String last_transfer_from_dept_id;

    private java.lang.String last_transfer_from_dept_name;

    private java.lang.String last_transfer_is_rej;

    private java.lang.String last_transfer_rej_reason_id;

    private java.lang.String last_transfer_rej_reason_name;

    private java.lang.String last_transfer_to_dept_id;

    private java.lang.String last_transfer_to_dept_name;

    private java.lang.String last_transfer_type_id;

    private java.lang.String last_transfer_type_name;

    private java.lang.String last_receive_timestamp;

    private java.lang.String last_receive_usr_id;

    private java.lang.String last_receive_usr_name;

    private java.lang.String last_receive_dept_id;

    private java.lang.String last_receive_dept_name;

    private java.lang.String last_receive_is_receved;

    private java.lang.String last_receive_timestamp_hjri;

    private java.lang.String last_export_trans_timestamp;

    private java.lang.String last_export_trans_timestamp_hjri;

    private java.lang.String last_export_trans_usr_id;

    private java.lang.String last_export_trans_usr_name;

    private java.lang.String last_export_to_id;

    private java.lang.String last_export_to_type;

    private java.lang.String last_export_to_name;

    private java.lang.String last_export_reason_id;

    private java.lang.String last_export_reason_name;

    private java.lang.String last_close_trans_timestamp;

    private java.lang.String last_close_trans_timestamp_hjri;

    private java.lang.String last_close_trans_usr_id;

    private java.lang.String last_close_trans_usr_name;

    private java.lang.String last_close_reason_id;

    private java.lang.String last_close_reason_name;

    private java.lang.String attached_to;

    private java.lang.String document_status_message;

    private java.lang.String description;

    private java.lang.String message;

    public LastDocumentAction() {
    }

    public LastDocumentAction(
           java.lang.String document_id,
           java.lang.String document_number,
           java.lang.String document_copy_number,
           java.lang.String owner_id,
           java.lang.String owner_type_id,
           java.lang.String owner_name,
           java.lang.String owner_mobile,
           java.lang.String owner_email,
           java.lang.String owner_identity,
           java.lang.String organization_commercial_no,
           java.lang.String organization_code,
           java.lang.String created_by_contact_id,
           java.lang.String created_by_contact_name,
           java.lang.String created_by_department_id,
           java.lang.String created_by_department_name,
           java.lang.String service_type_id,
           java.lang.String service_type_name,
           java.lang.String security_level_id,
           java.lang.String security_level_name,
           java.lang.String document_type,
           java.lang.String subject,
           java.lang.String received_document_number,
           java.lang.String received_document_date,
           java.lang.String received_document_date_hijri,
           java.lang.String incoming_side_id,
           java.lang.String incoming_side_type_id,
           java.lang.String incoming_side_name,
           java.lang.String document_date,
           java.lang.String document_date_hijri,
           java.lang.String doc_barcode,
           java.lang.String state_name,
           java.lang.String last_action_id,
           java.lang.String last_action_name,
           java.lang.String last_transaction_date,
           java.lang.String last_transaction_date_hjri,
           java.lang.String last_transaction_usr_id,
           java.lang.String last_transaction_usr_name,
           java.lang.String last_transaction_prv_note,
           java.lang.String last_transaction_pub_note,
           java.lang.String last_transfer_trans_timestamp,
           java.lang.String last_transfer_trans_timestamp_hjri,
           java.lang.String last_transfer_trans_usr_id,
           java.lang.String last_transfer_trans_usr_name,
           java.lang.String last_transfer_from_dept_id,
           java.lang.String last_transfer_from_dept_name,
           java.lang.String last_transfer_is_rej,
           java.lang.String last_transfer_rej_reason_id,
           java.lang.String last_transfer_rej_reason_name,
           java.lang.String last_transfer_to_dept_id,
           java.lang.String last_transfer_to_dept_name,
           java.lang.String last_transfer_type_id,
           java.lang.String last_transfer_type_name,
           java.lang.String last_receive_timestamp,
           java.lang.String last_receive_usr_id,
           java.lang.String last_receive_usr_name,
           java.lang.String last_receive_dept_id,
           java.lang.String last_receive_dept_name,
           java.lang.String last_receive_is_receved,
           java.lang.String last_receive_timestamp_hjri,
           java.lang.String last_export_trans_timestamp,
           java.lang.String last_export_trans_timestamp_hjri,
           java.lang.String last_export_trans_usr_id,
           java.lang.String last_export_trans_usr_name,
           java.lang.String last_export_to_id,
           java.lang.String last_export_to_type,
           java.lang.String last_export_to_name,
           java.lang.String last_export_reason_id,
           java.lang.String last_export_reason_name,
           java.lang.String last_close_trans_timestamp,
           java.lang.String last_close_trans_timestamp_hjri,
           java.lang.String last_close_trans_usr_id,
           java.lang.String last_close_trans_usr_name,
           java.lang.String last_close_reason_id,
           java.lang.String last_close_reason_name,
           java.lang.String attached_to,
           java.lang.String document_status_message,
           java.lang.String description,
           java.lang.String message) {
           this.document_id = document_id;
           this.document_number = document_number;
           this.document_copy_number = document_copy_number;
           this.owner_id = owner_id;
           this.owner_type_id = owner_type_id;
           this.owner_name = owner_name;
           this.owner_mobile = owner_mobile;
           this.owner_email = owner_email;
           this.owner_identity = owner_identity;
           this.organization_commercial_no = organization_commercial_no;
           this.organization_code = organization_code;
           this.created_by_contact_id = created_by_contact_id;
           this.created_by_contact_name = created_by_contact_name;
           this.created_by_department_id = created_by_department_id;
           this.created_by_department_name = created_by_department_name;
           this.service_type_id = service_type_id;
           this.service_type_name = service_type_name;
           this.security_level_id = security_level_id;
           this.security_level_name = security_level_name;
           this.document_type = document_type;
           this.subject = subject;
           this.received_document_number = received_document_number;
           this.received_document_date = received_document_date;
           this.received_document_date_hijri = received_document_date_hijri;
           this.incoming_side_id = incoming_side_id;
           this.incoming_side_type_id = incoming_side_type_id;
           this.incoming_side_name = incoming_side_name;
           this.document_date = document_date;
           this.document_date_hijri = document_date_hijri;
           this.doc_barcode = doc_barcode;
           this.state_name = state_name;
           this.last_action_id = last_action_id;
           this.last_action_name = last_action_name;
           this.last_transaction_date = last_transaction_date;
           this.last_transaction_date_hjri = last_transaction_date_hjri;
           this.last_transaction_usr_id = last_transaction_usr_id;
           this.last_transaction_usr_name = last_transaction_usr_name;
           this.last_transaction_prv_note = last_transaction_prv_note;
           this.last_transaction_pub_note = last_transaction_pub_note;
           this.last_transfer_trans_timestamp = last_transfer_trans_timestamp;
           this.last_transfer_trans_timestamp_hjri = last_transfer_trans_timestamp_hjri;
           this.last_transfer_trans_usr_id = last_transfer_trans_usr_id;
           this.last_transfer_trans_usr_name = last_transfer_trans_usr_name;
           this.last_transfer_from_dept_id = last_transfer_from_dept_id;
           this.last_transfer_from_dept_name = last_transfer_from_dept_name;
           this.last_transfer_is_rej = last_transfer_is_rej;
           this.last_transfer_rej_reason_id = last_transfer_rej_reason_id;
           this.last_transfer_rej_reason_name = last_transfer_rej_reason_name;
           this.last_transfer_to_dept_id = last_transfer_to_dept_id;
           this.last_transfer_to_dept_name = last_transfer_to_dept_name;
           this.last_transfer_type_id = last_transfer_type_id;
           this.last_transfer_type_name = last_transfer_type_name;
           this.last_receive_timestamp = last_receive_timestamp;
           this.last_receive_usr_id = last_receive_usr_id;
           this.last_receive_usr_name = last_receive_usr_name;
           this.last_receive_dept_id = last_receive_dept_id;
           this.last_receive_dept_name = last_receive_dept_name;
           this.last_receive_is_receved = last_receive_is_receved;
           this.last_receive_timestamp_hjri = last_receive_timestamp_hjri;
           this.last_export_trans_timestamp = last_export_trans_timestamp;
           this.last_export_trans_timestamp_hjri = last_export_trans_timestamp_hjri;
           this.last_export_trans_usr_id = last_export_trans_usr_id;
           this.last_export_trans_usr_name = last_export_trans_usr_name;
           this.last_export_to_id = last_export_to_id;
           this.last_export_to_type = last_export_to_type;
           this.last_export_to_name = last_export_to_name;
           this.last_export_reason_id = last_export_reason_id;
           this.last_export_reason_name = last_export_reason_name;
           this.last_close_trans_timestamp = last_close_trans_timestamp;
           this.last_close_trans_timestamp_hjri = last_close_trans_timestamp_hjri;
           this.last_close_trans_usr_id = last_close_trans_usr_id;
           this.last_close_trans_usr_name = last_close_trans_usr_name;
           this.last_close_reason_id = last_close_reason_id;
           this.last_close_reason_name = last_close_reason_name;
           this.attached_to = attached_to;
           this.document_status_message = document_status_message;
           this.description = description;
           this.message = message;
    }


    /**
     * Gets the document_id value for this LastDocumentAction.
     * 
     * @return document_id
     */
    public java.lang.String getDocument_id() {
        return document_id;
    }


    /**
     * Sets the document_id value for this LastDocumentAction.
     * 
     * @param document_id
     */
    public void setDocument_id(java.lang.String document_id) {
        this.document_id = document_id;
    }


    /**
     * Gets the document_number value for this LastDocumentAction.
     * 
     * @return document_number
     */
    public java.lang.String getDocument_number() {
        return document_number;
    }


    /**
     * Sets the document_number value for this LastDocumentAction.
     * 
     * @param document_number
     */
    public void setDocument_number(java.lang.String document_number) {
        this.document_number = document_number;
    }


    /**
     * Gets the document_copy_number value for this LastDocumentAction.
     * 
     * @return document_copy_number
     */
    public java.lang.String getDocument_copy_number() {
        return document_copy_number;
    }


    /**
     * Sets the document_copy_number value for this LastDocumentAction.
     * 
     * @param document_copy_number
     */
    public void setDocument_copy_number(java.lang.String document_copy_number) {
        this.document_copy_number = document_copy_number;
    }


    /**
     * Gets the owner_id value for this LastDocumentAction.
     * 
     * @return owner_id
     */
    public java.lang.String getOwner_id() {
        return owner_id;
    }


    /**
     * Sets the owner_id value for this LastDocumentAction.
     * 
     * @param owner_id
     */
    public void setOwner_id(java.lang.String owner_id) {
        this.owner_id = owner_id;
    }


    /**
     * Gets the owner_type_id value for this LastDocumentAction.
     * 
     * @return owner_type_id
     */
    public java.lang.String getOwner_type_id() {
        return owner_type_id;
    }


    /**
     * Sets the owner_type_id value for this LastDocumentAction.
     * 
     * @param owner_type_id
     */
    public void setOwner_type_id(java.lang.String owner_type_id) {
        this.owner_type_id = owner_type_id;
    }


    /**
     * Gets the owner_name value for this LastDocumentAction.
     * 
     * @return owner_name
     */
    public java.lang.String getOwner_name() {
        return owner_name;
    }


    /**
     * Sets the owner_name value for this LastDocumentAction.
     * 
     * @param owner_name
     */
    public void setOwner_name(java.lang.String owner_name) {
        this.owner_name = owner_name;
    }


    /**
     * Gets the owner_mobile value for this LastDocumentAction.
     * 
     * @return owner_mobile
     */
    public java.lang.String getOwner_mobile() {
        return owner_mobile;
    }


    /**
     * Sets the owner_mobile value for this LastDocumentAction.
     * 
     * @param owner_mobile
     */
    public void setOwner_mobile(java.lang.String owner_mobile) {
        this.owner_mobile = owner_mobile;
    }


    /**
     * Gets the owner_email value for this LastDocumentAction.
     * 
     * @return owner_email
     */
    public java.lang.String getOwner_email() {
        return owner_email;
    }


    /**
     * Sets the owner_email value for this LastDocumentAction.
     * 
     * @param owner_email
     */
    public void setOwner_email(java.lang.String owner_email) {
        this.owner_email = owner_email;
    }


    /**
     * Gets the owner_identity value for this LastDocumentAction.
     * 
     * @return owner_identity
     */
    public java.lang.String getOwner_identity() {
        return owner_identity;
    }


    /**
     * Sets the owner_identity value for this LastDocumentAction.
     * 
     * @param owner_identity
     */
    public void setOwner_identity(java.lang.String owner_identity) {
        this.owner_identity = owner_identity;
    }


    /**
     * Gets the organization_commercial_no value for this LastDocumentAction.
     * 
     * @return organization_commercial_no
     */
    public java.lang.String getOrganization_commercial_no() {
        return organization_commercial_no;
    }


    /**
     * Sets the organization_commercial_no value for this LastDocumentAction.
     * 
     * @param organization_commercial_no
     */
    public void setOrganization_commercial_no(java.lang.String organization_commercial_no) {
        this.organization_commercial_no = organization_commercial_no;
    }


    /**
     * Gets the organization_code value for this LastDocumentAction.
     * 
     * @return organization_code
     */
    public java.lang.String getOrganization_code() {
        return organization_code;
    }


    /**
     * Sets the organization_code value for this LastDocumentAction.
     * 
     * @param organization_code
     */
    public void setOrganization_code(java.lang.String organization_code) {
        this.organization_code = organization_code;
    }


    /**
     * Gets the created_by_contact_id value for this LastDocumentAction.
     * 
     * @return created_by_contact_id
     */
    public java.lang.String getCreated_by_contact_id() {
        return created_by_contact_id;
    }


    /**
     * Sets the created_by_contact_id value for this LastDocumentAction.
     * 
     * @param created_by_contact_id
     */
    public void setCreated_by_contact_id(java.lang.String created_by_contact_id) {
        this.created_by_contact_id = created_by_contact_id;
    }


    /**
     * Gets the created_by_contact_name value for this LastDocumentAction.
     * 
     * @return created_by_contact_name
     */
    public java.lang.String getCreated_by_contact_name() {
        return created_by_contact_name;
    }


    /**
     * Sets the created_by_contact_name value for this LastDocumentAction.
     * 
     * @param created_by_contact_name
     */
    public void setCreated_by_contact_name(java.lang.String created_by_contact_name) {
        this.created_by_contact_name = created_by_contact_name;
    }


    /**
     * Gets the created_by_department_id value for this LastDocumentAction.
     * 
     * @return created_by_department_id
     */
    public java.lang.String getCreated_by_department_id() {
        return created_by_department_id;
    }


    /**
     * Sets the created_by_department_id value for this LastDocumentAction.
     * 
     * @param created_by_department_id
     */
    public void setCreated_by_department_id(java.lang.String created_by_department_id) {
        this.created_by_department_id = created_by_department_id;
    }


    /**
     * Gets the created_by_department_name value for this LastDocumentAction.
     * 
     * @return created_by_department_name
     */
    public java.lang.String getCreated_by_department_name() {
        return created_by_department_name;
    }


    /**
     * Sets the created_by_department_name value for this LastDocumentAction.
     * 
     * @param created_by_department_name
     */
    public void setCreated_by_department_name(java.lang.String created_by_department_name) {
        this.created_by_department_name = created_by_department_name;
    }


    /**
     * Gets the service_type_id value for this LastDocumentAction.
     * 
     * @return service_type_id
     */
    public java.lang.String getService_type_id() {
        return service_type_id;
    }


    /**
     * Sets the service_type_id value for this LastDocumentAction.
     * 
     * @param service_type_id
     */
    public void setService_type_id(java.lang.String service_type_id) {
        this.service_type_id = service_type_id;
    }


    /**
     * Gets the service_type_name value for this LastDocumentAction.
     * 
     * @return service_type_name
     */
    public java.lang.String getService_type_name() {
        return service_type_name;
    }


    /**
     * Sets the service_type_name value for this LastDocumentAction.
     * 
     * @param service_type_name
     */
    public void setService_type_name(java.lang.String service_type_name) {
        this.service_type_name = service_type_name;
    }


    /**
     * Gets the security_level_id value for this LastDocumentAction.
     * 
     * @return security_level_id
     */
    public java.lang.String getSecurity_level_id() {
        return security_level_id;
    }


    /**
     * Sets the security_level_id value for this LastDocumentAction.
     * 
     * @param security_level_id
     */
    public void setSecurity_level_id(java.lang.String security_level_id) {
        this.security_level_id = security_level_id;
    }


    /**
     * Gets the security_level_name value for this LastDocumentAction.
     * 
     * @return security_level_name
     */
    public java.lang.String getSecurity_level_name() {
        return security_level_name;
    }


    /**
     * Sets the security_level_name value for this LastDocumentAction.
     * 
     * @param security_level_name
     */
    public void setSecurity_level_name(java.lang.String security_level_name) {
        this.security_level_name = security_level_name;
    }


    /**
     * Gets the document_type value for this LastDocumentAction.
     * 
     * @return document_type
     */
    public java.lang.String getDocument_type() {
        return document_type;
    }


    /**
     * Sets the document_type value for this LastDocumentAction.
     * 
     * @param document_type
     */
    public void setDocument_type(java.lang.String document_type) {
        this.document_type = document_type;
    }


    /**
     * Gets the subject value for this LastDocumentAction.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this LastDocumentAction.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }


    /**
     * Gets the received_document_number value for this LastDocumentAction.
     * 
     * @return received_document_number
     */
    public java.lang.String getReceived_document_number() {
        return received_document_number;
    }


    /**
     * Sets the received_document_number value for this LastDocumentAction.
     * 
     * @param received_document_number
     */
    public void setReceived_document_number(java.lang.String received_document_number) {
        this.received_document_number = received_document_number;
    }


    /**
     * Gets the received_document_date value for this LastDocumentAction.
     * 
     * @return received_document_date
     */
    public java.lang.String getReceived_document_date() {
        return received_document_date;
    }


    /**
     * Sets the received_document_date value for this LastDocumentAction.
     * 
     * @param received_document_date
     */
    public void setReceived_document_date(java.lang.String received_document_date) {
        this.received_document_date = received_document_date;
    }


    /**
     * Gets the received_document_date_hijri value for this LastDocumentAction.
     * 
     * @return received_document_date_hijri
     */
    public java.lang.String getReceived_document_date_hijri() {
        return received_document_date_hijri;
    }


    /**
     * Sets the received_document_date_hijri value for this LastDocumentAction.
     * 
     * @param received_document_date_hijri
     */
    public void setReceived_document_date_hijri(java.lang.String received_document_date_hijri) {
        this.received_document_date_hijri = received_document_date_hijri;
    }


    /**
     * Gets the incoming_side_id value for this LastDocumentAction.
     * 
     * @return incoming_side_id
     */
    public java.lang.String getIncoming_side_id() {
        return incoming_side_id;
    }


    /**
     * Sets the incoming_side_id value for this LastDocumentAction.
     * 
     * @param incoming_side_id
     */
    public void setIncoming_side_id(java.lang.String incoming_side_id) {
        this.incoming_side_id = incoming_side_id;
    }


    /**
     * Gets the incoming_side_type_id value for this LastDocumentAction.
     * 
     * @return incoming_side_type_id
     */
    public java.lang.String getIncoming_side_type_id() {
        return incoming_side_type_id;
    }


    /**
     * Sets the incoming_side_type_id value for this LastDocumentAction.
     * 
     * @param incoming_side_type_id
     */
    public void setIncoming_side_type_id(java.lang.String incoming_side_type_id) {
        this.incoming_side_type_id = incoming_side_type_id;
    }


    /**
     * Gets the incoming_side_name value for this LastDocumentAction.
     * 
     * @return incoming_side_name
     */
    public java.lang.String getIncoming_side_name() {
        return incoming_side_name;
    }


    /**
     * Sets the incoming_side_name value for this LastDocumentAction.
     * 
     * @param incoming_side_name
     */
    public void setIncoming_side_name(java.lang.String incoming_side_name) {
        this.incoming_side_name = incoming_side_name;
    }


    /**
     * Gets the document_date value for this LastDocumentAction.
     * 
     * @return document_date
     */
    public java.lang.String getDocument_date() {
        return document_date;
    }


    /**
     * Sets the document_date value for this LastDocumentAction.
     * 
     * @param document_date
     */
    public void setDocument_date(java.lang.String document_date) {
        this.document_date = document_date;
    }


    /**
     * Gets the document_date_hijri value for this LastDocumentAction.
     * 
     * @return document_date_hijri
     */
    public java.lang.String getDocument_date_hijri() {
        return document_date_hijri;
    }


    /**
     * Sets the document_date_hijri value for this LastDocumentAction.
     * 
     * @param document_date_hijri
     */
    public void setDocument_date_hijri(java.lang.String document_date_hijri) {
        this.document_date_hijri = document_date_hijri;
    }


    /**
     * Gets the doc_barcode value for this LastDocumentAction.
     * 
     * @return doc_barcode
     */
    public java.lang.String getDoc_barcode() {
        return doc_barcode;
    }


    /**
     * Sets the doc_barcode value for this LastDocumentAction.
     * 
     * @param doc_barcode
     */
    public void setDoc_barcode(java.lang.String doc_barcode) {
        this.doc_barcode = doc_barcode;
    }


    /**
     * Gets the state_name value for this LastDocumentAction.
     * 
     * @return state_name
     */
    public java.lang.String getState_name() {
        return state_name;
    }


    /**
     * Sets the state_name value for this LastDocumentAction.
     * 
     * @param state_name
     */
    public void setState_name(java.lang.String state_name) {
        this.state_name = state_name;
    }


    /**
     * Gets the last_action_id value for this LastDocumentAction.
     * 
     * @return last_action_id
     */
    public java.lang.String getLast_action_id() {
        return last_action_id;
    }


    /**
     * Sets the last_action_id value for this LastDocumentAction.
     * 
     * @param last_action_id
     */
    public void setLast_action_id(java.lang.String last_action_id) {
        this.last_action_id = last_action_id;
    }


    /**
     * Gets the last_action_name value for this LastDocumentAction.
     * 
     * @return last_action_name
     */
    public java.lang.String getLast_action_name() {
        return last_action_name;
    }


    /**
     * Sets the last_action_name value for this LastDocumentAction.
     * 
     * @param last_action_name
     */
    public void setLast_action_name(java.lang.String last_action_name) {
        this.last_action_name = last_action_name;
    }


    /**
     * Gets the last_transaction_date value for this LastDocumentAction.
     * 
     * @return last_transaction_date
     */
    public java.lang.String getLast_transaction_date() {
        return last_transaction_date;
    }


    /**
     * Sets the last_transaction_date value for this LastDocumentAction.
     * 
     * @param last_transaction_date
     */
    public void setLast_transaction_date(java.lang.String last_transaction_date) {
        this.last_transaction_date = last_transaction_date;
    }


    /**
     * Gets the last_transaction_date_hjri value for this LastDocumentAction.
     * 
     * @return last_transaction_date_hjri
     */
    public java.lang.String getLast_transaction_date_hjri() {
        return last_transaction_date_hjri;
    }


    /**
     * Sets the last_transaction_date_hjri value for this LastDocumentAction.
     * 
     * @param last_transaction_date_hjri
     */
    public void setLast_transaction_date_hjri(java.lang.String last_transaction_date_hjri) {
        this.last_transaction_date_hjri = last_transaction_date_hjri;
    }


    /**
     * Gets the last_transaction_usr_id value for this LastDocumentAction.
     * 
     * @return last_transaction_usr_id
     */
    public java.lang.String getLast_transaction_usr_id() {
        return last_transaction_usr_id;
    }


    /**
     * Sets the last_transaction_usr_id value for this LastDocumentAction.
     * 
     * @param last_transaction_usr_id
     */
    public void setLast_transaction_usr_id(java.lang.String last_transaction_usr_id) {
        this.last_transaction_usr_id = last_transaction_usr_id;
    }


    /**
     * Gets the last_transaction_usr_name value for this LastDocumentAction.
     * 
     * @return last_transaction_usr_name
     */
    public java.lang.String getLast_transaction_usr_name() {
        return last_transaction_usr_name;
    }


    /**
     * Sets the last_transaction_usr_name value for this LastDocumentAction.
     * 
     * @param last_transaction_usr_name
     */
    public void setLast_transaction_usr_name(java.lang.String last_transaction_usr_name) {
        this.last_transaction_usr_name = last_transaction_usr_name;
    }


    /**
     * Gets the last_transaction_prv_note value for this LastDocumentAction.
     * 
     * @return last_transaction_prv_note
     */
    public java.lang.String getLast_transaction_prv_note() {
        return last_transaction_prv_note;
    }


    /**
     * Sets the last_transaction_prv_note value for this LastDocumentAction.
     * 
     * @param last_transaction_prv_note
     */
    public void setLast_transaction_prv_note(java.lang.String last_transaction_prv_note) {
        this.last_transaction_prv_note = last_transaction_prv_note;
    }


    /**
     * Gets the last_transaction_pub_note value for this LastDocumentAction.
     * 
     * @return last_transaction_pub_note
     */
    public java.lang.String getLast_transaction_pub_note() {
        return last_transaction_pub_note;
    }


    /**
     * Sets the last_transaction_pub_note value for this LastDocumentAction.
     * 
     * @param last_transaction_pub_note
     */
    public void setLast_transaction_pub_note(java.lang.String last_transaction_pub_note) {
        this.last_transaction_pub_note = last_transaction_pub_note;
    }


    /**
     * Gets the last_transfer_trans_timestamp value for this LastDocumentAction.
     * 
     * @return last_transfer_trans_timestamp
     */
    public java.lang.String getLast_transfer_trans_timestamp() {
        return last_transfer_trans_timestamp;
    }


    /**
     * Sets the last_transfer_trans_timestamp value for this LastDocumentAction.
     * 
     * @param last_transfer_trans_timestamp
     */
    public void setLast_transfer_trans_timestamp(java.lang.String last_transfer_trans_timestamp) {
        this.last_transfer_trans_timestamp = last_transfer_trans_timestamp;
    }


    /**
     * Gets the last_transfer_trans_timestamp_hjri value for this LastDocumentAction.
     * 
     * @return last_transfer_trans_timestamp_hjri
     */
    public java.lang.String getLast_transfer_trans_timestamp_hjri() {
        return last_transfer_trans_timestamp_hjri;
    }


    /**
     * Sets the last_transfer_trans_timestamp_hjri value for this LastDocumentAction.
     * 
     * @param last_transfer_trans_timestamp_hjri
     */
    public void setLast_transfer_trans_timestamp_hjri(java.lang.String last_transfer_trans_timestamp_hjri) {
        this.last_transfer_trans_timestamp_hjri = last_transfer_trans_timestamp_hjri;
    }


    /**
     * Gets the last_transfer_trans_usr_id value for this LastDocumentAction.
     * 
     * @return last_transfer_trans_usr_id
     */
    public java.lang.String getLast_transfer_trans_usr_id() {
        return last_transfer_trans_usr_id;
    }


    /**
     * Sets the last_transfer_trans_usr_id value for this LastDocumentAction.
     * 
     * @param last_transfer_trans_usr_id
     */
    public void setLast_transfer_trans_usr_id(java.lang.String last_transfer_trans_usr_id) {
        this.last_transfer_trans_usr_id = last_transfer_trans_usr_id;
    }


    /**
     * Gets the last_transfer_trans_usr_name value for this LastDocumentAction.
     * 
     * @return last_transfer_trans_usr_name
     */
    public java.lang.String getLast_transfer_trans_usr_name() {
        return last_transfer_trans_usr_name;
    }


    /**
     * Sets the last_transfer_trans_usr_name value for this LastDocumentAction.
     * 
     * @param last_transfer_trans_usr_name
     */
    public void setLast_transfer_trans_usr_name(java.lang.String last_transfer_trans_usr_name) {
        this.last_transfer_trans_usr_name = last_transfer_trans_usr_name;
    }


    /**
     * Gets the last_transfer_from_dept_id value for this LastDocumentAction.
     * 
     * @return last_transfer_from_dept_id
     */
    public java.lang.String getLast_transfer_from_dept_id() {
        return last_transfer_from_dept_id;
    }


    /**
     * Sets the last_transfer_from_dept_id value for this LastDocumentAction.
     * 
     * @param last_transfer_from_dept_id
     */
    public void setLast_transfer_from_dept_id(java.lang.String last_transfer_from_dept_id) {
        this.last_transfer_from_dept_id = last_transfer_from_dept_id;
    }


    /**
     * Gets the last_transfer_from_dept_name value for this LastDocumentAction.
     * 
     * @return last_transfer_from_dept_name
     */
    public java.lang.String getLast_transfer_from_dept_name() {
        return last_transfer_from_dept_name;
    }


    /**
     * Sets the last_transfer_from_dept_name value for this LastDocumentAction.
     * 
     * @param last_transfer_from_dept_name
     */
    public void setLast_transfer_from_dept_name(java.lang.String last_transfer_from_dept_name) {
        this.last_transfer_from_dept_name = last_transfer_from_dept_name;
    }


    /**
     * Gets the last_transfer_is_rej value for this LastDocumentAction.
     * 
     * @return last_transfer_is_rej
     */
    public java.lang.String getLast_transfer_is_rej() {
        return last_transfer_is_rej;
    }


    /**
     * Sets the last_transfer_is_rej value for this LastDocumentAction.
     * 
     * @param last_transfer_is_rej
     */
    public void setLast_transfer_is_rej(java.lang.String last_transfer_is_rej) {
        this.last_transfer_is_rej = last_transfer_is_rej;
    }


    /**
     * Gets the last_transfer_rej_reason_id value for this LastDocumentAction.
     * 
     * @return last_transfer_rej_reason_id
     */
    public java.lang.String getLast_transfer_rej_reason_id() {
        return last_transfer_rej_reason_id;
    }


    /**
     * Sets the last_transfer_rej_reason_id value for this LastDocumentAction.
     * 
     * @param last_transfer_rej_reason_id
     */
    public void setLast_transfer_rej_reason_id(java.lang.String last_transfer_rej_reason_id) {
        this.last_transfer_rej_reason_id = last_transfer_rej_reason_id;
    }


    /**
     * Gets the last_transfer_rej_reason_name value for this LastDocumentAction.
     * 
     * @return last_transfer_rej_reason_name
     */
    public java.lang.String getLast_transfer_rej_reason_name() {
        return last_transfer_rej_reason_name;
    }


    /**
     * Sets the last_transfer_rej_reason_name value for this LastDocumentAction.
     * 
     * @param last_transfer_rej_reason_name
     */
    public void setLast_transfer_rej_reason_name(java.lang.String last_transfer_rej_reason_name) {
        this.last_transfer_rej_reason_name = last_transfer_rej_reason_name;
    }


    /**
     * Gets the last_transfer_to_dept_id value for this LastDocumentAction.
     * 
     * @return last_transfer_to_dept_id
     */
    public java.lang.String getLast_transfer_to_dept_id() {
        return last_transfer_to_dept_id;
    }


    /**
     * Sets the last_transfer_to_dept_id value for this LastDocumentAction.
     * 
     * @param last_transfer_to_dept_id
     */
    public void setLast_transfer_to_dept_id(java.lang.String last_transfer_to_dept_id) {
        this.last_transfer_to_dept_id = last_transfer_to_dept_id;
    }


    /**
     * Gets the last_transfer_to_dept_name value for this LastDocumentAction.
     * 
     * @return last_transfer_to_dept_name
     */
    public java.lang.String getLast_transfer_to_dept_name() {
        return last_transfer_to_dept_name;
    }


    /**
     * Sets the last_transfer_to_dept_name value for this LastDocumentAction.
     * 
     * @param last_transfer_to_dept_name
     */
    public void setLast_transfer_to_dept_name(java.lang.String last_transfer_to_dept_name) {
        this.last_transfer_to_dept_name = last_transfer_to_dept_name;
    }


    /**
     * Gets the last_transfer_type_id value for this LastDocumentAction.
     * 
     * @return last_transfer_type_id
     */
    public java.lang.String getLast_transfer_type_id() {
        return last_transfer_type_id;
    }


    /**
     * Sets the last_transfer_type_id value for this LastDocumentAction.
     * 
     * @param last_transfer_type_id
     */
    public void setLast_transfer_type_id(java.lang.String last_transfer_type_id) {
        this.last_transfer_type_id = last_transfer_type_id;
    }


    /**
     * Gets the last_transfer_type_name value for this LastDocumentAction.
     * 
     * @return last_transfer_type_name
     */
    public java.lang.String getLast_transfer_type_name() {
        return last_transfer_type_name;
    }


    /**
     * Sets the last_transfer_type_name value for this LastDocumentAction.
     * 
     * @param last_transfer_type_name
     */
    public void setLast_transfer_type_name(java.lang.String last_transfer_type_name) {
        this.last_transfer_type_name = last_transfer_type_name;
    }


    /**
     * Gets the last_receive_timestamp value for this LastDocumentAction.
     * 
     * @return last_receive_timestamp
     */
    public java.lang.String getLast_receive_timestamp() {
        return last_receive_timestamp;
    }


    /**
     * Sets the last_receive_timestamp value for this LastDocumentAction.
     * 
     * @param last_receive_timestamp
     */
    public void setLast_receive_timestamp(java.lang.String last_receive_timestamp) {
        this.last_receive_timestamp = last_receive_timestamp;
    }


    /**
     * Gets the last_receive_usr_id value for this LastDocumentAction.
     * 
     * @return last_receive_usr_id
     */
    public java.lang.String getLast_receive_usr_id() {
        return last_receive_usr_id;
    }


    /**
     * Sets the last_receive_usr_id value for this LastDocumentAction.
     * 
     * @param last_receive_usr_id
     */
    public void setLast_receive_usr_id(java.lang.String last_receive_usr_id) {
        this.last_receive_usr_id = last_receive_usr_id;
    }


    /**
     * Gets the last_receive_usr_name value for this LastDocumentAction.
     * 
     * @return last_receive_usr_name
     */
    public java.lang.String getLast_receive_usr_name() {
        return last_receive_usr_name;
    }


    /**
     * Sets the last_receive_usr_name value for this LastDocumentAction.
     * 
     * @param last_receive_usr_name
     */
    public void setLast_receive_usr_name(java.lang.String last_receive_usr_name) {
        this.last_receive_usr_name = last_receive_usr_name;
    }


    /**
     * Gets the last_receive_dept_id value for this LastDocumentAction.
     * 
     * @return last_receive_dept_id
     */
    public java.lang.String getLast_receive_dept_id() {
        return last_receive_dept_id;
    }


    /**
     * Sets the last_receive_dept_id value for this LastDocumentAction.
     * 
     * @param last_receive_dept_id
     */
    public void setLast_receive_dept_id(java.lang.String last_receive_dept_id) {
        this.last_receive_dept_id = last_receive_dept_id;
    }


    /**
     * Gets the last_receive_dept_name value for this LastDocumentAction.
     * 
     * @return last_receive_dept_name
     */
    public java.lang.String getLast_receive_dept_name() {
        return last_receive_dept_name;
    }


    /**
     * Sets the last_receive_dept_name value for this LastDocumentAction.
     * 
     * @param last_receive_dept_name
     */
    public void setLast_receive_dept_name(java.lang.String last_receive_dept_name) {
        this.last_receive_dept_name = last_receive_dept_name;
    }


    /**
     * Gets the last_receive_is_receved value for this LastDocumentAction.
     * 
     * @return last_receive_is_receved
     */
    public java.lang.String getLast_receive_is_receved() {
        return last_receive_is_receved;
    }


    /**
     * Sets the last_receive_is_receved value for this LastDocumentAction.
     * 
     * @param last_receive_is_receved
     */
    public void setLast_receive_is_receved(java.lang.String last_receive_is_receved) {
        this.last_receive_is_receved = last_receive_is_receved;
    }


    /**
     * Gets the last_receive_timestamp_hjri value for this LastDocumentAction.
     * 
     * @return last_receive_timestamp_hjri
     */
    public java.lang.String getLast_receive_timestamp_hjri() {
        return last_receive_timestamp_hjri;
    }


    /**
     * Sets the last_receive_timestamp_hjri value for this LastDocumentAction.
     * 
     * @param last_receive_timestamp_hjri
     */
    public void setLast_receive_timestamp_hjri(java.lang.String last_receive_timestamp_hjri) {
        this.last_receive_timestamp_hjri = last_receive_timestamp_hjri;
    }


    /**
     * Gets the last_export_trans_timestamp value for this LastDocumentAction.
     * 
     * @return last_export_trans_timestamp
     */
    public java.lang.String getLast_export_trans_timestamp() {
        return last_export_trans_timestamp;
    }


    /**
     * Sets the last_export_trans_timestamp value for this LastDocumentAction.
     * 
     * @param last_export_trans_timestamp
     */
    public void setLast_export_trans_timestamp(java.lang.String last_export_trans_timestamp) {
        this.last_export_trans_timestamp = last_export_trans_timestamp;
    }


    /**
     * Gets the last_export_trans_timestamp_hjri value for this LastDocumentAction.
     * 
     * @return last_export_trans_timestamp_hjri
     */
    public java.lang.String getLast_export_trans_timestamp_hjri() {
        return last_export_trans_timestamp_hjri;
    }


    /**
     * Sets the last_export_trans_timestamp_hjri value for this LastDocumentAction.
     * 
     * @param last_export_trans_timestamp_hjri
     */
    public void setLast_export_trans_timestamp_hjri(java.lang.String last_export_trans_timestamp_hjri) {
        this.last_export_trans_timestamp_hjri = last_export_trans_timestamp_hjri;
    }


    /**
     * Gets the last_export_trans_usr_id value for this LastDocumentAction.
     * 
     * @return last_export_trans_usr_id
     */
    public java.lang.String getLast_export_trans_usr_id() {
        return last_export_trans_usr_id;
    }


    /**
     * Sets the last_export_trans_usr_id value for this LastDocumentAction.
     * 
     * @param last_export_trans_usr_id
     */
    public void setLast_export_trans_usr_id(java.lang.String last_export_trans_usr_id) {
        this.last_export_trans_usr_id = last_export_trans_usr_id;
    }


    /**
     * Gets the last_export_trans_usr_name value for this LastDocumentAction.
     * 
     * @return last_export_trans_usr_name
     */
    public java.lang.String getLast_export_trans_usr_name() {
        return last_export_trans_usr_name;
    }


    /**
     * Sets the last_export_trans_usr_name value for this LastDocumentAction.
     * 
     * @param last_export_trans_usr_name
     */
    public void setLast_export_trans_usr_name(java.lang.String last_export_trans_usr_name) {
        this.last_export_trans_usr_name = last_export_trans_usr_name;
    }


    /**
     * Gets the last_export_to_id value for this LastDocumentAction.
     * 
     * @return last_export_to_id
     */
    public java.lang.String getLast_export_to_id() {
        return last_export_to_id;
    }


    /**
     * Sets the last_export_to_id value for this LastDocumentAction.
     * 
     * @param last_export_to_id
     */
    public void setLast_export_to_id(java.lang.String last_export_to_id) {
        this.last_export_to_id = last_export_to_id;
    }


    /**
     * Gets the last_export_to_type value for this LastDocumentAction.
     * 
     * @return last_export_to_type
     */
    public java.lang.String getLast_export_to_type() {
        return last_export_to_type;
    }


    /**
     * Sets the last_export_to_type value for this LastDocumentAction.
     * 
     * @param last_export_to_type
     */
    public void setLast_export_to_type(java.lang.String last_export_to_type) {
        this.last_export_to_type = last_export_to_type;
    }


    /**
     * Gets the last_export_to_name value for this LastDocumentAction.
     * 
     * @return last_export_to_name
     */
    public java.lang.String getLast_export_to_name() {
        return last_export_to_name;
    }


    /**
     * Sets the last_export_to_name value for this LastDocumentAction.
     * 
     * @param last_export_to_name
     */
    public void setLast_export_to_name(java.lang.String last_export_to_name) {
        this.last_export_to_name = last_export_to_name;
    }


    /**
     * Gets the last_export_reason_id value for this LastDocumentAction.
     * 
     * @return last_export_reason_id
     */
    public java.lang.String getLast_export_reason_id() {
        return last_export_reason_id;
    }


    /**
     * Sets the last_export_reason_id value for this LastDocumentAction.
     * 
     * @param last_export_reason_id
     */
    public void setLast_export_reason_id(java.lang.String last_export_reason_id) {
        this.last_export_reason_id = last_export_reason_id;
    }


    /**
     * Gets the last_export_reason_name value for this LastDocumentAction.
     * 
     * @return last_export_reason_name
     */
    public java.lang.String getLast_export_reason_name() {
        return last_export_reason_name;
    }


    /**
     * Sets the last_export_reason_name value for this LastDocumentAction.
     * 
     * @param last_export_reason_name
     */
    public void setLast_export_reason_name(java.lang.String last_export_reason_name) {
        this.last_export_reason_name = last_export_reason_name;
    }


    /**
     * Gets the last_close_trans_timestamp value for this LastDocumentAction.
     * 
     * @return last_close_trans_timestamp
     */
    public java.lang.String getLast_close_trans_timestamp() {
        return last_close_trans_timestamp;
    }


    /**
     * Sets the last_close_trans_timestamp value for this LastDocumentAction.
     * 
     * @param last_close_trans_timestamp
     */
    public void setLast_close_trans_timestamp(java.lang.String last_close_trans_timestamp) {
        this.last_close_trans_timestamp = last_close_trans_timestamp;
    }


    /**
     * Gets the last_close_trans_timestamp_hjri value for this LastDocumentAction.
     * 
     * @return last_close_trans_timestamp_hjri
     */
    public java.lang.String getLast_close_trans_timestamp_hjri() {
        return last_close_trans_timestamp_hjri;
    }


    /**
     * Sets the last_close_trans_timestamp_hjri value for this LastDocumentAction.
     * 
     * @param last_close_trans_timestamp_hjri
     */
    public void setLast_close_trans_timestamp_hjri(java.lang.String last_close_trans_timestamp_hjri) {
        this.last_close_trans_timestamp_hjri = last_close_trans_timestamp_hjri;
    }


    /**
     * Gets the last_close_trans_usr_id value for this LastDocumentAction.
     * 
     * @return last_close_trans_usr_id
     */
    public java.lang.String getLast_close_trans_usr_id() {
        return last_close_trans_usr_id;
    }


    /**
     * Sets the last_close_trans_usr_id value for this LastDocumentAction.
     * 
     * @param last_close_trans_usr_id
     */
    public void setLast_close_trans_usr_id(java.lang.String last_close_trans_usr_id) {
        this.last_close_trans_usr_id = last_close_trans_usr_id;
    }


    /**
     * Gets the last_close_trans_usr_name value for this LastDocumentAction.
     * 
     * @return last_close_trans_usr_name
     */
    public java.lang.String getLast_close_trans_usr_name() {
        return last_close_trans_usr_name;
    }


    /**
     * Sets the last_close_trans_usr_name value for this LastDocumentAction.
     * 
     * @param last_close_trans_usr_name
     */
    public void setLast_close_trans_usr_name(java.lang.String last_close_trans_usr_name) {
        this.last_close_trans_usr_name = last_close_trans_usr_name;
    }


    /**
     * Gets the last_close_reason_id value for this LastDocumentAction.
     * 
     * @return last_close_reason_id
     */
    public java.lang.String getLast_close_reason_id() {
        return last_close_reason_id;
    }


    /**
     * Sets the last_close_reason_id value for this LastDocumentAction.
     * 
     * @param last_close_reason_id
     */
    public void setLast_close_reason_id(java.lang.String last_close_reason_id) {
        this.last_close_reason_id = last_close_reason_id;
    }


    /**
     * Gets the last_close_reason_name value for this LastDocumentAction.
     * 
     * @return last_close_reason_name
     */
    public java.lang.String getLast_close_reason_name() {
        return last_close_reason_name;
    }


    /**
     * Sets the last_close_reason_name value for this LastDocumentAction.
     * 
     * @param last_close_reason_name
     */
    public void setLast_close_reason_name(java.lang.String last_close_reason_name) {
        this.last_close_reason_name = last_close_reason_name;
    }


    /**
     * Gets the attached_to value for this LastDocumentAction.
     * 
     * @return attached_to
     */
    public java.lang.String getAttached_to() {
        return attached_to;
    }


    /**
     * Sets the attached_to value for this LastDocumentAction.
     * 
     * @param attached_to
     */
    public void setAttached_to(java.lang.String attached_to) {
        this.attached_to = attached_to;
    }


    /**
     * Gets the document_status_message value for this LastDocumentAction.
     * 
     * @return document_status_message
     */
    public java.lang.String getDocument_status_message() {
        return document_status_message;
    }


    /**
     * Sets the document_status_message value for this LastDocumentAction.
     * 
     * @param document_status_message
     */
    public void setDocument_status_message(java.lang.String document_status_message) {
        this.document_status_message = document_status_message;
    }


    /**
     * Gets the description value for this LastDocumentAction.
     * 
     * @return description
     */
    public java.lang.String getDescription() {
        return description;
    }


    /**
     * Sets the description value for this LastDocumentAction.
     * 
     * @param description
     */
    public void setDescription(java.lang.String description) {
        this.description = description;
    }


    /**
     * Gets the message value for this LastDocumentAction.
     * 
     * @return message
     */
    public java.lang.String getMessage() {
        return message;
    }


    /**
     * Sets the message value for this LastDocumentAction.
     * 
     * @param message
     */
    public void setMessage(java.lang.String message) {
        this.message = message;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof LastDocumentAction)) return false;
        LastDocumentAction other = (LastDocumentAction) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.document_id==null && other.getDocument_id()==null) || 
             (this.document_id!=null &&
              this.document_id.equals(other.getDocument_id()))) &&
            ((this.document_number==null && other.getDocument_number()==null) || 
             (this.document_number!=null &&
              this.document_number.equals(other.getDocument_number()))) &&
            ((this.document_copy_number==null && other.getDocument_copy_number()==null) || 
             (this.document_copy_number!=null &&
              this.document_copy_number.equals(other.getDocument_copy_number()))) &&
            ((this.owner_id==null && other.getOwner_id()==null) || 
             (this.owner_id!=null &&
              this.owner_id.equals(other.getOwner_id()))) &&
            ((this.owner_type_id==null && other.getOwner_type_id()==null) || 
             (this.owner_type_id!=null &&
              this.owner_type_id.equals(other.getOwner_type_id()))) &&
            ((this.owner_name==null && other.getOwner_name()==null) || 
             (this.owner_name!=null &&
              this.owner_name.equals(other.getOwner_name()))) &&
            ((this.owner_mobile==null && other.getOwner_mobile()==null) || 
             (this.owner_mobile!=null &&
              this.owner_mobile.equals(other.getOwner_mobile()))) &&
            ((this.owner_email==null && other.getOwner_email()==null) || 
             (this.owner_email!=null &&
              this.owner_email.equals(other.getOwner_email()))) &&
            ((this.owner_identity==null && other.getOwner_identity()==null) || 
             (this.owner_identity!=null &&
              this.owner_identity.equals(other.getOwner_identity()))) &&
            ((this.organization_commercial_no==null && other.getOrganization_commercial_no()==null) || 
             (this.organization_commercial_no!=null &&
              this.organization_commercial_no.equals(other.getOrganization_commercial_no()))) &&
            ((this.organization_code==null && other.getOrganization_code()==null) || 
             (this.organization_code!=null &&
              this.organization_code.equals(other.getOrganization_code()))) &&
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
            ((this.service_type_id==null && other.getService_type_id()==null) || 
             (this.service_type_id!=null &&
              this.service_type_id.equals(other.getService_type_id()))) &&
            ((this.service_type_name==null && other.getService_type_name()==null) || 
             (this.service_type_name!=null &&
              this.service_type_name.equals(other.getService_type_name()))) &&
            ((this.security_level_id==null && other.getSecurity_level_id()==null) || 
             (this.security_level_id!=null &&
              this.security_level_id.equals(other.getSecurity_level_id()))) &&
            ((this.security_level_name==null && other.getSecurity_level_name()==null) || 
             (this.security_level_name!=null &&
              this.security_level_name.equals(other.getSecurity_level_name()))) &&
            ((this.document_type==null && other.getDocument_type()==null) || 
             (this.document_type!=null &&
              this.document_type.equals(other.getDocument_type()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject()))) &&
            ((this.received_document_number==null && other.getReceived_document_number()==null) || 
             (this.received_document_number!=null &&
              this.received_document_number.equals(other.getReceived_document_number()))) &&
            ((this.received_document_date==null && other.getReceived_document_date()==null) || 
             (this.received_document_date!=null &&
              this.received_document_date.equals(other.getReceived_document_date()))) &&
            ((this.received_document_date_hijri==null && other.getReceived_document_date_hijri()==null) || 
             (this.received_document_date_hijri!=null &&
              this.received_document_date_hijri.equals(other.getReceived_document_date_hijri()))) &&
            ((this.incoming_side_id==null && other.getIncoming_side_id()==null) || 
             (this.incoming_side_id!=null &&
              this.incoming_side_id.equals(other.getIncoming_side_id()))) &&
            ((this.incoming_side_type_id==null && other.getIncoming_side_type_id()==null) || 
             (this.incoming_side_type_id!=null &&
              this.incoming_side_type_id.equals(other.getIncoming_side_type_id()))) &&
            ((this.incoming_side_name==null && other.getIncoming_side_name()==null) || 
             (this.incoming_side_name!=null &&
              this.incoming_side_name.equals(other.getIncoming_side_name()))) &&
            ((this.document_date==null && other.getDocument_date()==null) || 
             (this.document_date!=null &&
              this.document_date.equals(other.getDocument_date()))) &&
            ((this.document_date_hijri==null && other.getDocument_date_hijri()==null) || 
             (this.document_date_hijri!=null &&
              this.document_date_hijri.equals(other.getDocument_date_hijri()))) &&
            ((this.doc_barcode==null && other.getDoc_barcode()==null) || 
             (this.doc_barcode!=null &&
              this.doc_barcode.equals(other.getDoc_barcode()))) &&
            ((this.state_name==null && other.getState_name()==null) || 
             (this.state_name!=null &&
              this.state_name.equals(other.getState_name()))) &&
            ((this.last_action_id==null && other.getLast_action_id()==null) || 
             (this.last_action_id!=null &&
              this.last_action_id.equals(other.getLast_action_id()))) &&
            ((this.last_action_name==null && other.getLast_action_name()==null) || 
             (this.last_action_name!=null &&
              this.last_action_name.equals(other.getLast_action_name()))) &&
            ((this.last_transaction_date==null && other.getLast_transaction_date()==null) || 
             (this.last_transaction_date!=null &&
              this.last_transaction_date.equals(other.getLast_transaction_date()))) &&
            ((this.last_transaction_date_hjri==null && other.getLast_transaction_date_hjri()==null) || 
             (this.last_transaction_date_hjri!=null &&
              this.last_transaction_date_hjri.equals(other.getLast_transaction_date_hjri()))) &&
            ((this.last_transaction_usr_id==null && other.getLast_transaction_usr_id()==null) || 
             (this.last_transaction_usr_id!=null &&
              this.last_transaction_usr_id.equals(other.getLast_transaction_usr_id()))) &&
            ((this.last_transaction_usr_name==null && other.getLast_transaction_usr_name()==null) || 
             (this.last_transaction_usr_name!=null &&
              this.last_transaction_usr_name.equals(other.getLast_transaction_usr_name()))) &&
            ((this.last_transaction_prv_note==null && other.getLast_transaction_prv_note()==null) || 
             (this.last_transaction_prv_note!=null &&
              this.last_transaction_prv_note.equals(other.getLast_transaction_prv_note()))) &&
            ((this.last_transaction_pub_note==null && other.getLast_transaction_pub_note()==null) || 
             (this.last_transaction_pub_note!=null &&
              this.last_transaction_pub_note.equals(other.getLast_transaction_pub_note()))) &&
            ((this.last_transfer_trans_timestamp==null && other.getLast_transfer_trans_timestamp()==null) || 
             (this.last_transfer_trans_timestamp!=null &&
              this.last_transfer_trans_timestamp.equals(other.getLast_transfer_trans_timestamp()))) &&
            ((this.last_transfer_trans_timestamp_hjri==null && other.getLast_transfer_trans_timestamp_hjri()==null) || 
             (this.last_transfer_trans_timestamp_hjri!=null &&
              this.last_transfer_trans_timestamp_hjri.equals(other.getLast_transfer_trans_timestamp_hjri()))) &&
            ((this.last_transfer_trans_usr_id==null && other.getLast_transfer_trans_usr_id()==null) || 
             (this.last_transfer_trans_usr_id!=null &&
              this.last_transfer_trans_usr_id.equals(other.getLast_transfer_trans_usr_id()))) &&
            ((this.last_transfer_trans_usr_name==null && other.getLast_transfer_trans_usr_name()==null) || 
             (this.last_transfer_trans_usr_name!=null &&
              this.last_transfer_trans_usr_name.equals(other.getLast_transfer_trans_usr_name()))) &&
            ((this.last_transfer_from_dept_id==null && other.getLast_transfer_from_dept_id()==null) || 
             (this.last_transfer_from_dept_id!=null &&
              this.last_transfer_from_dept_id.equals(other.getLast_transfer_from_dept_id()))) &&
            ((this.last_transfer_from_dept_name==null && other.getLast_transfer_from_dept_name()==null) || 
             (this.last_transfer_from_dept_name!=null &&
              this.last_transfer_from_dept_name.equals(other.getLast_transfer_from_dept_name()))) &&
            ((this.last_transfer_is_rej==null && other.getLast_transfer_is_rej()==null) || 
             (this.last_transfer_is_rej!=null &&
              this.last_transfer_is_rej.equals(other.getLast_transfer_is_rej()))) &&
            ((this.last_transfer_rej_reason_id==null && other.getLast_transfer_rej_reason_id()==null) || 
             (this.last_transfer_rej_reason_id!=null &&
              this.last_transfer_rej_reason_id.equals(other.getLast_transfer_rej_reason_id()))) &&
            ((this.last_transfer_rej_reason_name==null && other.getLast_transfer_rej_reason_name()==null) || 
             (this.last_transfer_rej_reason_name!=null &&
              this.last_transfer_rej_reason_name.equals(other.getLast_transfer_rej_reason_name()))) &&
            ((this.last_transfer_to_dept_id==null && other.getLast_transfer_to_dept_id()==null) || 
             (this.last_transfer_to_dept_id!=null &&
              this.last_transfer_to_dept_id.equals(other.getLast_transfer_to_dept_id()))) &&
            ((this.last_transfer_to_dept_name==null && other.getLast_transfer_to_dept_name()==null) || 
             (this.last_transfer_to_dept_name!=null &&
              this.last_transfer_to_dept_name.equals(other.getLast_transfer_to_dept_name()))) &&
            ((this.last_transfer_type_id==null && other.getLast_transfer_type_id()==null) || 
             (this.last_transfer_type_id!=null &&
              this.last_transfer_type_id.equals(other.getLast_transfer_type_id()))) &&
            ((this.last_transfer_type_name==null && other.getLast_transfer_type_name()==null) || 
             (this.last_transfer_type_name!=null &&
              this.last_transfer_type_name.equals(other.getLast_transfer_type_name()))) &&
            ((this.last_receive_timestamp==null && other.getLast_receive_timestamp()==null) || 
             (this.last_receive_timestamp!=null &&
              this.last_receive_timestamp.equals(other.getLast_receive_timestamp()))) &&
            ((this.last_receive_usr_id==null && other.getLast_receive_usr_id()==null) || 
             (this.last_receive_usr_id!=null &&
              this.last_receive_usr_id.equals(other.getLast_receive_usr_id()))) &&
            ((this.last_receive_usr_name==null && other.getLast_receive_usr_name()==null) || 
             (this.last_receive_usr_name!=null &&
              this.last_receive_usr_name.equals(other.getLast_receive_usr_name()))) &&
            ((this.last_receive_dept_id==null && other.getLast_receive_dept_id()==null) || 
             (this.last_receive_dept_id!=null &&
              this.last_receive_dept_id.equals(other.getLast_receive_dept_id()))) &&
            ((this.last_receive_dept_name==null && other.getLast_receive_dept_name()==null) || 
             (this.last_receive_dept_name!=null &&
              this.last_receive_dept_name.equals(other.getLast_receive_dept_name()))) &&
            ((this.last_receive_is_receved==null && other.getLast_receive_is_receved()==null) || 
             (this.last_receive_is_receved!=null &&
              this.last_receive_is_receved.equals(other.getLast_receive_is_receved()))) &&
            ((this.last_receive_timestamp_hjri==null && other.getLast_receive_timestamp_hjri()==null) || 
             (this.last_receive_timestamp_hjri!=null &&
              this.last_receive_timestamp_hjri.equals(other.getLast_receive_timestamp_hjri()))) &&
            ((this.last_export_trans_timestamp==null && other.getLast_export_trans_timestamp()==null) || 
             (this.last_export_trans_timestamp!=null &&
              this.last_export_trans_timestamp.equals(other.getLast_export_trans_timestamp()))) &&
            ((this.last_export_trans_timestamp_hjri==null && other.getLast_export_trans_timestamp_hjri()==null) || 
             (this.last_export_trans_timestamp_hjri!=null &&
              this.last_export_trans_timestamp_hjri.equals(other.getLast_export_trans_timestamp_hjri()))) &&
            ((this.last_export_trans_usr_id==null && other.getLast_export_trans_usr_id()==null) || 
             (this.last_export_trans_usr_id!=null &&
              this.last_export_trans_usr_id.equals(other.getLast_export_trans_usr_id()))) &&
            ((this.last_export_trans_usr_name==null && other.getLast_export_trans_usr_name()==null) || 
             (this.last_export_trans_usr_name!=null &&
              this.last_export_trans_usr_name.equals(other.getLast_export_trans_usr_name()))) &&
            ((this.last_export_to_id==null && other.getLast_export_to_id()==null) || 
             (this.last_export_to_id!=null &&
              this.last_export_to_id.equals(other.getLast_export_to_id()))) &&
            ((this.last_export_to_type==null && other.getLast_export_to_type()==null) || 
             (this.last_export_to_type!=null &&
              this.last_export_to_type.equals(other.getLast_export_to_type()))) &&
            ((this.last_export_to_name==null && other.getLast_export_to_name()==null) || 
             (this.last_export_to_name!=null &&
              this.last_export_to_name.equals(other.getLast_export_to_name()))) &&
            ((this.last_export_reason_id==null && other.getLast_export_reason_id()==null) || 
             (this.last_export_reason_id!=null &&
              this.last_export_reason_id.equals(other.getLast_export_reason_id()))) &&
            ((this.last_export_reason_name==null && other.getLast_export_reason_name()==null) || 
             (this.last_export_reason_name!=null &&
              this.last_export_reason_name.equals(other.getLast_export_reason_name()))) &&
            ((this.last_close_trans_timestamp==null && other.getLast_close_trans_timestamp()==null) || 
             (this.last_close_trans_timestamp!=null &&
              this.last_close_trans_timestamp.equals(other.getLast_close_trans_timestamp()))) &&
            ((this.last_close_trans_timestamp_hjri==null && other.getLast_close_trans_timestamp_hjri()==null) || 
             (this.last_close_trans_timestamp_hjri!=null &&
              this.last_close_trans_timestamp_hjri.equals(other.getLast_close_trans_timestamp_hjri()))) &&
            ((this.last_close_trans_usr_id==null && other.getLast_close_trans_usr_id()==null) || 
             (this.last_close_trans_usr_id!=null &&
              this.last_close_trans_usr_id.equals(other.getLast_close_trans_usr_id()))) &&
            ((this.last_close_trans_usr_name==null && other.getLast_close_trans_usr_name()==null) || 
             (this.last_close_trans_usr_name!=null &&
              this.last_close_trans_usr_name.equals(other.getLast_close_trans_usr_name()))) &&
            ((this.last_close_reason_id==null && other.getLast_close_reason_id()==null) || 
             (this.last_close_reason_id!=null &&
              this.last_close_reason_id.equals(other.getLast_close_reason_id()))) &&
            ((this.last_close_reason_name==null && other.getLast_close_reason_name()==null) || 
             (this.last_close_reason_name!=null &&
              this.last_close_reason_name.equals(other.getLast_close_reason_name()))) &&
            ((this.attached_to==null && other.getAttached_to()==null) || 
             (this.attached_to!=null &&
              this.attached_to.equals(other.getAttached_to()))) &&
            ((this.document_status_message==null && other.getDocument_status_message()==null) || 
             (this.document_status_message!=null &&
              this.document_status_message.equals(other.getDocument_status_message()))) &&
            ((this.description==null && other.getDescription()==null) || 
             (this.description!=null &&
              this.description.equals(other.getDescription()))) &&
            ((this.message==null && other.getMessage()==null) || 
             (this.message!=null &&
              this.message.equals(other.getMessage())));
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
        if (getDocument_id() != null) {
            _hashCode += getDocument_id().hashCode();
        }
        if (getDocument_number() != null) {
            _hashCode += getDocument_number().hashCode();
        }
        if (getDocument_copy_number() != null) {
            _hashCode += getDocument_copy_number().hashCode();
        }
        if (getOwner_id() != null) {
            _hashCode += getOwner_id().hashCode();
        }
        if (getOwner_type_id() != null) {
            _hashCode += getOwner_type_id().hashCode();
        }
        if (getOwner_name() != null) {
            _hashCode += getOwner_name().hashCode();
        }
        if (getOwner_mobile() != null) {
            _hashCode += getOwner_mobile().hashCode();
        }
        if (getOwner_email() != null) {
            _hashCode += getOwner_email().hashCode();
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
        if (getService_type_id() != null) {
            _hashCode += getService_type_id().hashCode();
        }
        if (getService_type_name() != null) {
            _hashCode += getService_type_name().hashCode();
        }
        if (getSecurity_level_id() != null) {
            _hashCode += getSecurity_level_id().hashCode();
        }
        if (getSecurity_level_name() != null) {
            _hashCode += getSecurity_level_name().hashCode();
        }
        if (getDocument_type() != null) {
            _hashCode += getDocument_type().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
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
        if (getIncoming_side_id() != null) {
            _hashCode += getIncoming_side_id().hashCode();
        }
        if (getIncoming_side_type_id() != null) {
            _hashCode += getIncoming_side_type_id().hashCode();
        }
        if (getIncoming_side_name() != null) {
            _hashCode += getIncoming_side_name().hashCode();
        }
        if (getDocument_date() != null) {
            _hashCode += getDocument_date().hashCode();
        }
        if (getDocument_date_hijri() != null) {
            _hashCode += getDocument_date_hijri().hashCode();
        }
        if (getDoc_barcode() != null) {
            _hashCode += getDoc_barcode().hashCode();
        }
        if (getState_name() != null) {
            _hashCode += getState_name().hashCode();
        }
        if (getLast_action_id() != null) {
            _hashCode += getLast_action_id().hashCode();
        }
        if (getLast_action_name() != null) {
            _hashCode += getLast_action_name().hashCode();
        }
        if (getLast_transaction_date() != null) {
            _hashCode += getLast_transaction_date().hashCode();
        }
        if (getLast_transaction_date_hjri() != null) {
            _hashCode += getLast_transaction_date_hjri().hashCode();
        }
        if (getLast_transaction_usr_id() != null) {
            _hashCode += getLast_transaction_usr_id().hashCode();
        }
        if (getLast_transaction_usr_name() != null) {
            _hashCode += getLast_transaction_usr_name().hashCode();
        }
        if (getLast_transaction_prv_note() != null) {
            _hashCode += getLast_transaction_prv_note().hashCode();
        }
        if (getLast_transaction_pub_note() != null) {
            _hashCode += getLast_transaction_pub_note().hashCode();
        }
        if (getLast_transfer_trans_timestamp() != null) {
            _hashCode += getLast_transfer_trans_timestamp().hashCode();
        }
        if (getLast_transfer_trans_timestamp_hjri() != null) {
            _hashCode += getLast_transfer_trans_timestamp_hjri().hashCode();
        }
        if (getLast_transfer_trans_usr_id() != null) {
            _hashCode += getLast_transfer_trans_usr_id().hashCode();
        }
        if (getLast_transfer_trans_usr_name() != null) {
            _hashCode += getLast_transfer_trans_usr_name().hashCode();
        }
        if (getLast_transfer_from_dept_id() != null) {
            _hashCode += getLast_transfer_from_dept_id().hashCode();
        }
        if (getLast_transfer_from_dept_name() != null) {
            _hashCode += getLast_transfer_from_dept_name().hashCode();
        }
        if (getLast_transfer_is_rej() != null) {
            _hashCode += getLast_transfer_is_rej().hashCode();
        }
        if (getLast_transfer_rej_reason_id() != null) {
            _hashCode += getLast_transfer_rej_reason_id().hashCode();
        }
        if (getLast_transfer_rej_reason_name() != null) {
            _hashCode += getLast_transfer_rej_reason_name().hashCode();
        }
        if (getLast_transfer_to_dept_id() != null) {
            _hashCode += getLast_transfer_to_dept_id().hashCode();
        }
        if (getLast_transfer_to_dept_name() != null) {
            _hashCode += getLast_transfer_to_dept_name().hashCode();
        }
        if (getLast_transfer_type_id() != null) {
            _hashCode += getLast_transfer_type_id().hashCode();
        }
        if (getLast_transfer_type_name() != null) {
            _hashCode += getLast_transfer_type_name().hashCode();
        }
        if (getLast_receive_timestamp() != null) {
            _hashCode += getLast_receive_timestamp().hashCode();
        }
        if (getLast_receive_usr_id() != null) {
            _hashCode += getLast_receive_usr_id().hashCode();
        }
        if (getLast_receive_usr_name() != null) {
            _hashCode += getLast_receive_usr_name().hashCode();
        }
        if (getLast_receive_dept_id() != null) {
            _hashCode += getLast_receive_dept_id().hashCode();
        }
        if (getLast_receive_dept_name() != null) {
            _hashCode += getLast_receive_dept_name().hashCode();
        }
        if (getLast_receive_is_receved() != null) {
            _hashCode += getLast_receive_is_receved().hashCode();
        }
        if (getLast_receive_timestamp_hjri() != null) {
            _hashCode += getLast_receive_timestamp_hjri().hashCode();
        }
        if (getLast_export_trans_timestamp() != null) {
            _hashCode += getLast_export_trans_timestamp().hashCode();
        }
        if (getLast_export_trans_timestamp_hjri() != null) {
            _hashCode += getLast_export_trans_timestamp_hjri().hashCode();
        }
        if (getLast_export_trans_usr_id() != null) {
            _hashCode += getLast_export_trans_usr_id().hashCode();
        }
        if (getLast_export_trans_usr_name() != null) {
            _hashCode += getLast_export_trans_usr_name().hashCode();
        }
        if (getLast_export_to_id() != null) {
            _hashCode += getLast_export_to_id().hashCode();
        }
        if (getLast_export_to_type() != null) {
            _hashCode += getLast_export_to_type().hashCode();
        }
        if (getLast_export_to_name() != null) {
            _hashCode += getLast_export_to_name().hashCode();
        }
        if (getLast_export_reason_id() != null) {
            _hashCode += getLast_export_reason_id().hashCode();
        }
        if (getLast_export_reason_name() != null) {
            _hashCode += getLast_export_reason_name().hashCode();
        }
        if (getLast_close_trans_timestamp() != null) {
            _hashCode += getLast_close_trans_timestamp().hashCode();
        }
        if (getLast_close_trans_timestamp_hjri() != null) {
            _hashCode += getLast_close_trans_timestamp_hjri().hashCode();
        }
        if (getLast_close_trans_usr_id() != null) {
            _hashCode += getLast_close_trans_usr_id().hashCode();
        }
        if (getLast_close_trans_usr_name() != null) {
            _hashCode += getLast_close_trans_usr_name().hashCode();
        }
        if (getLast_close_reason_id() != null) {
            _hashCode += getLast_close_reason_id().hashCode();
        }
        if (getLast_close_reason_name() != null) {
            _hashCode += getLast_close_reason_name().hashCode();
        }
        if (getAttached_to() != null) {
            _hashCode += getAttached_to().hashCode();
        }
        if (getDocument_status_message() != null) {
            _hashCode += getDocument_status_message().hashCode();
        }
        if (getDescription() != null) {
            _hashCode += getDescription().hashCode();
        }
        if (getMessage() != null) {
            _hashCode += getMessage().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(LastDocumentAction.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "lastDocumentAction"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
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
        elemField.setFieldName("owner_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_id"));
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
        elemField.setFieldName("owner_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_mobile");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_mobile"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_email");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_email"));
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
        elemField.setFieldName("document_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_type"));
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
        elemField.setFieldName("incoming_side_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incoming_side_id"));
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
        elemField.setFieldName("incoming_side_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incoming_side_name"));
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
        elemField.setFieldName("doc_barcode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "doc_barcode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("state_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "state_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_action_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_action_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_action_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_action_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transaction_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transaction_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transaction_date_hjri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transaction_date_hjri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transaction_usr_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transaction_usr_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transaction_usr_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transaction_usr_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transaction_prv_note");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transaction_prv_note"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transaction_pub_note");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transaction_pub_note"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_trans_timestamp");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_trans_timestamp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_trans_timestamp_hjri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_trans_timestamp_hjri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_trans_usr_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_trans_usr_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_trans_usr_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_trans_usr_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_from_dept_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_from_dept_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_from_dept_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_from_dept_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_is_rej");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_is_rej"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_rej_reason_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_rej_reason_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_rej_reason_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_rej_reason_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_to_dept_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_to_dept_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_to_dept_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_to_dept_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_transfer_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_transfer_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_timestamp");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_timestamp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_usr_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_usr_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_usr_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_usr_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_dept_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_dept_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_dept_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_dept_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_is_receved");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_is_receved"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_receive_timestamp_hjri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_receive_timestamp_hjri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_trans_timestamp");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_trans_timestamp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_trans_timestamp_hjri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_trans_timestamp_hjri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_trans_usr_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_trans_usr_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_trans_usr_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_trans_usr_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_to_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_to_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_to_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_to_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_to_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_to_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_reason_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_reason_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_export_reason_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_export_reason_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_close_trans_timestamp");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_close_trans_timestamp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_close_trans_timestamp_hjri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_close_trans_timestamp_hjri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_close_trans_usr_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_close_trans_usr_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_close_trans_usr_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_close_trans_usr_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_close_reason_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_close_reason_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("last_close_reason_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "last_close_reason_name"));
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
        elemField.setFieldName("document_status_message");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_status_message"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("description");
        elemField.setXmlName(new javax.xml.namespace.QName("", "description"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("message");
        elemField.setXmlName(new javax.xml.namespace.QName("", "message"));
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
