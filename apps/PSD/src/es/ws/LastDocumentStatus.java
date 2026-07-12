/**
 * LastDocumentStatus.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class LastDocumentStatus  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private java.lang.String document_id;

    private java.lang.String reference_number;

    private java.lang.String document_copy_number;

    private java.lang.String barcode;

    private java.lang.String subject;

    private java.lang.String main_service_type;

    private java.lang.String main_service_type_name;

    private java.lang.String document_security_level;

    private java.lang.String security_level_name;

    private java.lang.String document_importance;

    private java.lang.String document_importance_name;

    private java.lang.String delivery_mode;

    private java.lang.String delivery_mode_name;

    private java.lang.String is_circular;

    private java.lang.String is_regulation;

    private java.lang.String owner_organization;

    private java.lang.String owner_organization_name;

    private java.lang.String owner_citizen;

    private java.lang.String owner_citizen_name;

    private java.lang.String owner_department;

    private java.lang.String owner_department_name;

    private java.lang.String lst_received_document_number;

    private java.lang.String transfer_id;

    private java.lang.String parent_transfer;

    private java.lang.String transfer_date;

    private java.lang.String transfer_date_hijri;

    private java.lang.String transfer_to_department;

    private java.lang.String transfer_to_department_name;

    private java.lang.String transfer_to_contact;

    private java.lang.String transfer_to_contact_name;

    private java.lang.String transfer_to_organization;

    private java.lang.String transfer_to_org_name;

    private java.lang.String transfer_to_citizen;

    private java.lang.String transfer_to_citizen_name;

    private java.lang.String transfer_side_type;

    private java.lang.String transfer_action_id;

    private java.lang.String transfer_action_name;

    private java.lang.String transfer_close_notes;

    private java.lang.String transfer_reject_reason;

    private java.lang.String transfer_rej_reason_name;

    private java.lang.String transfer_closure_reason;

    private java.lang.String transfer_close_reason_name;

    private java.lang.String transfer_is_received;

    private java.lang.String transfer_is_canceled;

    private java.lang.String transfer_closed;

    private java.lang.String transfer_auto_closed;

    private java.lang.String transfer_created_by_department;

    private java.lang.String transfer_created_by_dep_name;

    private java.lang.String transfer_created_by;

    private java.lang.String transfer_created_by_name;

    private java.lang.String transfer_delegate_for;

    private java.lang.String transfer_delegate_for_name;

    private java.lang.String transaction_id;

    private java.lang.String transaction_type_id;

    private java.lang.String transaction_type_name;

    private java.lang.String transaction_executor_id;

    private java.lang.String transaction_executor_name;

    private java.lang.String transaction_delegate_for_id;

    private java.lang.String transaction_delegate_for_name;

    private java.lang.String transaction_department_id;

    private java.lang.String transaction_department_name;

    private java.lang.String transaction_private_note;

    private java.lang.String transaction_public_note;

    private java.lang.String transaction_date;

    private java.lang.String transaction_hijri_date;

    private java.lang.String transaction_is_admin;

    private java.lang.String document_date_hijri;

    private java.lang.String message;

    public LastDocumentStatus() {
    }

    public LastDocumentStatus(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           java.lang.String document_id,
           java.lang.String reference_number,
           java.lang.String document_copy_number,
           java.lang.String barcode,
           java.lang.String subject,
           java.lang.String main_service_type,
           java.lang.String main_service_type_name,
           java.lang.String document_security_level,
           java.lang.String security_level_name,
           java.lang.String document_importance,
           java.lang.String document_importance_name,
           java.lang.String delivery_mode,
           java.lang.String delivery_mode_name,
           java.lang.String is_circular,
           java.lang.String is_regulation,
           java.lang.String owner_organization,
           java.lang.String owner_organization_name,
           java.lang.String owner_citizen,
           java.lang.String owner_citizen_name,
           java.lang.String owner_department,
           java.lang.String owner_department_name,
           java.lang.String lst_received_document_number,
           java.lang.String transfer_id,
           java.lang.String parent_transfer,
           java.lang.String transfer_date,
           java.lang.String transfer_date_hijri,
           java.lang.String transfer_to_department,
           java.lang.String transfer_to_department_name,
           java.lang.String transfer_to_contact,
           java.lang.String transfer_to_contact_name,
           java.lang.String transfer_to_organization,
           java.lang.String transfer_to_org_name,
           java.lang.String transfer_to_citizen,
           java.lang.String transfer_to_citizen_name,
           java.lang.String transfer_side_type,
           java.lang.String transfer_action_id,
           java.lang.String transfer_action_name,
           java.lang.String transfer_close_notes,
           java.lang.String transfer_reject_reason,
           java.lang.String transfer_rej_reason_name,
           java.lang.String transfer_closure_reason,
           java.lang.String transfer_close_reason_name,
           java.lang.String transfer_is_received,
           java.lang.String transfer_is_canceled,
           java.lang.String transfer_closed,
           java.lang.String transfer_auto_closed,
           java.lang.String transfer_created_by_department,
           java.lang.String transfer_created_by_dep_name,
           java.lang.String transfer_created_by,
           java.lang.String transfer_created_by_name,
           java.lang.String transfer_delegate_for,
           java.lang.String transfer_delegate_for_name,
           java.lang.String transaction_id,
           java.lang.String transaction_type_id,
           java.lang.String transaction_type_name,
           java.lang.String transaction_executor_id,
           java.lang.String transaction_executor_name,
           java.lang.String transaction_delegate_for_id,
           java.lang.String transaction_delegate_for_name,
           java.lang.String transaction_department_id,
           java.lang.String transaction_department_name,
           java.lang.String transaction_private_note,
           java.lang.String transaction_public_note,
           java.lang.String transaction_date,
           java.lang.String transaction_hijri_date,
           java.lang.String transaction_is_admin,
           java.lang.String document_date_hijri,
           java.lang.String message) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.document_id = document_id;
        this.reference_number = reference_number;
        this.document_copy_number = document_copy_number;
        this.barcode = barcode;
        this.subject = subject;
        this.main_service_type = main_service_type;
        this.main_service_type_name = main_service_type_name;
        this.document_security_level = document_security_level;
        this.security_level_name = security_level_name;
        this.document_importance = document_importance;
        this.document_importance_name = document_importance_name;
        this.delivery_mode = delivery_mode;
        this.delivery_mode_name = delivery_mode_name;
        this.is_circular = is_circular;
        this.is_regulation = is_regulation;
        this.owner_organization = owner_organization;
        this.owner_organization_name = owner_organization_name;
        this.owner_citizen = owner_citizen;
        this.owner_citizen_name = owner_citizen_name;
        this.owner_department = owner_department;
        this.owner_department_name = owner_department_name;
        this.lst_received_document_number = lst_received_document_number;
        this.transfer_id = transfer_id;
        this.parent_transfer = parent_transfer;
        this.transfer_date = transfer_date;
        this.transfer_date_hijri = transfer_date_hijri;
        this.transfer_to_department = transfer_to_department;
        this.transfer_to_department_name = transfer_to_department_name;
        this.transfer_to_contact = transfer_to_contact;
        this.transfer_to_contact_name = transfer_to_contact_name;
        this.transfer_to_organization = transfer_to_organization;
        this.transfer_to_org_name = transfer_to_org_name;
        this.transfer_to_citizen = transfer_to_citizen;
        this.transfer_to_citizen_name = transfer_to_citizen_name;
        this.transfer_side_type = transfer_side_type;
        this.transfer_action_id = transfer_action_id;
        this.transfer_action_name = transfer_action_name;
        this.transfer_close_notes = transfer_close_notes;
        this.transfer_reject_reason = transfer_reject_reason;
        this.transfer_rej_reason_name = transfer_rej_reason_name;
        this.transfer_closure_reason = transfer_closure_reason;
        this.transfer_close_reason_name = transfer_close_reason_name;
        this.transfer_is_received = transfer_is_received;
        this.transfer_is_canceled = transfer_is_canceled;
        this.transfer_closed = transfer_closed;
        this.transfer_auto_closed = transfer_auto_closed;
        this.transfer_created_by_department = transfer_created_by_department;
        this.transfer_created_by_dep_name = transfer_created_by_dep_name;
        this.transfer_created_by = transfer_created_by;
        this.transfer_created_by_name = transfer_created_by_name;
        this.transfer_delegate_for = transfer_delegate_for;
        this.transfer_delegate_for_name = transfer_delegate_for_name;
        this.transaction_id = transaction_id;
        this.transaction_type_id = transaction_type_id;
        this.transaction_type_name = transaction_type_name;
        this.transaction_executor_id = transaction_executor_id;
        this.transaction_executor_name = transaction_executor_name;
        this.transaction_delegate_for_id = transaction_delegate_for_id;
        this.transaction_delegate_for_name = transaction_delegate_for_name;
        this.transaction_department_id = transaction_department_id;
        this.transaction_department_name = transaction_department_name;
        this.transaction_private_note = transaction_private_note;
        this.transaction_public_note = transaction_public_note;
        this.transaction_date = transaction_date;
        this.transaction_hijri_date = transaction_hijri_date;
        this.transaction_is_admin = transaction_is_admin;
        this.document_date_hijri = document_date_hijri;
        this.message = message;
    }


    /**
     * Gets the document_id value for this LastDocumentStatus.
     * 
     * @return document_id
     */
    public java.lang.String getDocument_id() {
        return document_id;
    }


    /**
     * Sets the document_id value for this LastDocumentStatus.
     * 
     * @param document_id
     */
    public void setDocument_id(java.lang.String document_id) {
        this.document_id = document_id;
    }


    /**
     * Gets the reference_number value for this LastDocumentStatus.
     * 
     * @return reference_number
     */
    public java.lang.String getReference_number() {
        return reference_number;
    }


    /**
     * Sets the reference_number value for this LastDocumentStatus.
     * 
     * @param reference_number
     */
    public void setReference_number(java.lang.String reference_number) {
        this.reference_number = reference_number;
    }


    /**
     * Gets the document_copy_number value for this LastDocumentStatus.
     * 
     * @return document_copy_number
     */
    public java.lang.String getDocument_copy_number() {
        return document_copy_number;
    }


    /**
     * Sets the document_copy_number value for this LastDocumentStatus.
     * 
     * @param document_copy_number
     */
    public void setDocument_copy_number(java.lang.String document_copy_number) {
        this.document_copy_number = document_copy_number;
    }


    /**
     * Gets the barcode value for this LastDocumentStatus.
     * 
     * @return barcode
     */
    public java.lang.String getBarcode() {
        return barcode;
    }


    /**
     * Sets the barcode value for this LastDocumentStatus.
     * 
     * @param barcode
     */
    public void setBarcode(java.lang.String barcode) {
        this.barcode = barcode;
    }


    /**
     * Gets the subject value for this LastDocumentStatus.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this LastDocumentStatus.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }


    /**
     * Gets the main_service_type value for this LastDocumentStatus.
     * 
     * @return main_service_type
     */
    public java.lang.String getMain_service_type() {
        return main_service_type;
    }


    /**
     * Sets the main_service_type value for this LastDocumentStatus.
     * 
     * @param main_service_type
     */
    public void setMain_service_type(java.lang.String main_service_type) {
        this.main_service_type = main_service_type;
    }


    /**
     * Gets the main_service_type_name value for this LastDocumentStatus.
     * 
     * @return main_service_type_name
     */
    public java.lang.String getMain_service_type_name() {
        return main_service_type_name;
    }


    /**
     * Sets the main_service_type_name value for this LastDocumentStatus.
     * 
     * @param main_service_type_name
     */
    public void setMain_service_type_name(java.lang.String main_service_type_name) {
        this.main_service_type_name = main_service_type_name;
    }


    /**
     * Gets the document_security_level value for this LastDocumentStatus.
     * 
     * @return document_security_level
     */
    public java.lang.String getDocument_security_level() {
        return document_security_level;
    }


    /**
     * Sets the document_security_level value for this LastDocumentStatus.
     * 
     * @param document_security_level
     */
    public void setDocument_security_level(java.lang.String document_security_level) {
        this.document_security_level = document_security_level;
    }


    /**
     * Gets the security_level_name value for this LastDocumentStatus.
     * 
     * @return security_level_name
     */
    public java.lang.String getSecurity_level_name() {
        return security_level_name;
    }


    /**
     * Sets the security_level_name value for this LastDocumentStatus.
     * 
     * @param security_level_name
     */
    public void setSecurity_level_name(java.lang.String security_level_name) {
        this.security_level_name = security_level_name;
    }


    /**
     * Gets the document_importance value for this LastDocumentStatus.
     * 
     * @return document_importance
     */
    public java.lang.String getDocument_importance() {
        return document_importance;
    }


    /**
     * Sets the document_importance value for this LastDocumentStatus.
     * 
     * @param document_importance
     */
    public void setDocument_importance(java.lang.String document_importance) {
        this.document_importance = document_importance;
    }


    /**
     * Gets the document_importance_name value for this LastDocumentStatus.
     * 
     * @return document_importance_name
     */
    public java.lang.String getDocument_importance_name() {
        return document_importance_name;
    }


    /**
     * Sets the document_importance_name value for this LastDocumentStatus.
     * 
     * @param document_importance_name
     */
    public void setDocument_importance_name(java.lang.String document_importance_name) {
        this.document_importance_name = document_importance_name;
    }


    /**
     * Gets the delivery_mode value for this LastDocumentStatus.
     * 
     * @return delivery_mode
     */
    public java.lang.String getDelivery_mode() {
        return delivery_mode;
    }


    /**
     * Sets the delivery_mode value for this LastDocumentStatus.
     * 
     * @param delivery_mode
     */
    public void setDelivery_mode(java.lang.String delivery_mode) {
        this.delivery_mode = delivery_mode;
    }


    /**
     * Gets the delivery_mode_name value for this LastDocumentStatus.
     * 
     * @return delivery_mode_name
     */
    public java.lang.String getDelivery_mode_name() {
        return delivery_mode_name;
    }


    /**
     * Sets the delivery_mode_name value for this LastDocumentStatus.
     * 
     * @param delivery_mode_name
     */
    public void setDelivery_mode_name(java.lang.String delivery_mode_name) {
        this.delivery_mode_name = delivery_mode_name;
    }


    /**
     * Gets the is_circular value for this LastDocumentStatus.
     * 
     * @return is_circular
     */
    public java.lang.String getIs_circular() {
        return is_circular;
    }


    /**
     * Sets the is_circular value for this LastDocumentStatus.
     * 
     * @param is_circular
     */
    public void setIs_circular(java.lang.String is_circular) {
        this.is_circular = is_circular;
    }


    /**
     * Gets the is_regulation value for this LastDocumentStatus.
     * 
     * @return is_regulation
     */
    public java.lang.String getIs_regulation() {
        return is_regulation;
    }


    /**
     * Sets the is_regulation value for this LastDocumentStatus.
     * 
     * @param is_regulation
     */
    public void setIs_regulation(java.lang.String is_regulation) {
        this.is_regulation = is_regulation;
    }


    /**
     * Gets the owner_organization value for this LastDocumentStatus.
     * 
     * @return owner_organization
     */
    public java.lang.String getOwner_organization() {
        return owner_organization;
    }


    /**
     * Sets the owner_organization value for this LastDocumentStatus.
     * 
     * @param owner_organization
     */
    public void setOwner_organization(java.lang.String owner_organization) {
        this.owner_organization = owner_organization;
    }


    /**
     * Gets the owner_organization_name value for this LastDocumentStatus.
     * 
     * @return owner_organization_name
     */
    public java.lang.String getOwner_organization_name() {
        return owner_organization_name;
    }


    /**
     * Sets the owner_organization_name value for this LastDocumentStatus.
     * 
     * @param owner_organization_name
     */
    public void setOwner_organization_name(java.lang.String owner_organization_name) {
        this.owner_organization_name = owner_organization_name;
    }


    /**
     * Gets the owner_citizen value for this LastDocumentStatus.
     * 
     * @return owner_citizen
     */
    public java.lang.String getOwner_citizen() {
        return owner_citizen;
    }


    /**
     * Sets the owner_citizen value for this LastDocumentStatus.
     * 
     * @param owner_citizen
     */
    public void setOwner_citizen(java.lang.String owner_citizen) {
        this.owner_citizen = owner_citizen;
    }


    /**
     * Gets the owner_citizen_name value for this LastDocumentStatus.
     * 
     * @return owner_citizen_name
     */
    public java.lang.String getOwner_citizen_name() {
        return owner_citizen_name;
    }


    /**
     * Sets the owner_citizen_name value for this LastDocumentStatus.
     * 
     * @param owner_citizen_name
     */
    public void setOwner_citizen_name(java.lang.String owner_citizen_name) {
        this.owner_citizen_name = owner_citizen_name;
    }


    /**
     * Gets the owner_department value for this LastDocumentStatus.
     * 
     * @return owner_department
     */
    public java.lang.String getOwner_department() {
        return owner_department;
    }


    /**
     * Sets the owner_department value for this LastDocumentStatus.
     * 
     * @param owner_department
     */
    public void setOwner_department(java.lang.String owner_department) {
        this.owner_department = owner_department;
    }


    /**
     * Gets the owner_department_name value for this LastDocumentStatus.
     * 
     * @return owner_department_name
     */
    public java.lang.String getOwner_department_name() {
        return owner_department_name;
    }


    /**
     * Sets the owner_department_name value for this LastDocumentStatus.
     * 
     * @param owner_department_name
     */
    public void setOwner_department_name(java.lang.String owner_department_name) {
        this.owner_department_name = owner_department_name;
    }


    /**
     * Gets the lst_received_document_number value for this LastDocumentStatus.
     * 
     * @return lst_received_document_number
     */
    public java.lang.String getLst_received_document_number() {
        return lst_received_document_number;
    }


    /**
     * Sets the lst_received_document_number value for this LastDocumentStatus.
     * 
     * @param lst_received_document_number
     */
    public void setLst_received_document_number(java.lang.String lst_received_document_number) {
        this.lst_received_document_number = lst_received_document_number;
    }


    /**
     * Gets the transfer_id value for this LastDocumentStatus.
     * 
     * @return transfer_id
     */
    public java.lang.String getTransfer_id() {
        return transfer_id;
    }


    /**
     * Sets the transfer_id value for this LastDocumentStatus.
     * 
     * @param transfer_id
     */
    public void setTransfer_id(java.lang.String transfer_id) {
        this.transfer_id = transfer_id;
    }


    /**
     * Gets the parent_transfer value for this LastDocumentStatus.
     * 
     * @return parent_transfer
     */
    public java.lang.String getParent_transfer() {
        return parent_transfer;
    }


    /**
     * Sets the parent_transfer value for this LastDocumentStatus.
     * 
     * @param parent_transfer
     */
    public void setParent_transfer(java.lang.String parent_transfer) {
        this.parent_transfer = parent_transfer;
    }


    /**
     * Gets the transfer_date value for this LastDocumentStatus.
     * 
     * @return transfer_date
     */
    public java.lang.String getTransfer_date() {
        return transfer_date;
    }


    /**
     * Sets the transfer_date value for this LastDocumentStatus.
     * 
     * @param transfer_date
     */
    public void setTransfer_date(java.lang.String transfer_date) {
        this.transfer_date = transfer_date;
    }


    /**
     * Gets the transfer_date_hijri value for this LastDocumentStatus.
     * 
     * @return transfer_date_hijri
     */
    public java.lang.String getTransfer_date_hijri() {
        return transfer_date_hijri;
    }


    /**
     * Sets the transfer_date_hijri value for this LastDocumentStatus.
     * 
     * @param transfer_date_hijri
     */
    public void setTransfer_date_hijri(java.lang.String transfer_date_hijri) {
        this.transfer_date_hijri = transfer_date_hijri;
    }


    /**
     * Gets the transfer_to_department value for this LastDocumentStatus.
     * 
     * @return transfer_to_department
     */
    public java.lang.String getTransfer_to_department() {
        return transfer_to_department;
    }


    /**
     * Sets the transfer_to_department value for this LastDocumentStatus.
     * 
     * @param transfer_to_department
     */
    public void setTransfer_to_department(java.lang.String transfer_to_department) {
        this.transfer_to_department = transfer_to_department;
    }


    /**
     * Gets the transfer_to_department_name value for this LastDocumentStatus.
     * 
     * @return transfer_to_department_name
     */
    public java.lang.String getTransfer_to_department_name() {
        return transfer_to_department_name;
    }


    /**
     * Sets the transfer_to_department_name value for this LastDocumentStatus.
     * 
     * @param transfer_to_department_name
     */
    public void setTransfer_to_department_name(java.lang.String transfer_to_department_name) {
        this.transfer_to_department_name = transfer_to_department_name;
    }


    /**
     * Gets the transfer_to_contact value for this LastDocumentStatus.
     * 
     * @return transfer_to_contact
     */
    public java.lang.String getTransfer_to_contact() {
        return transfer_to_contact;
    }


    /**
     * Sets the transfer_to_contact value for this LastDocumentStatus.
     * 
     * @param transfer_to_contact
     */
    public void setTransfer_to_contact(java.lang.String transfer_to_contact) {
        this.transfer_to_contact = transfer_to_contact;
    }


    /**
     * Gets the transfer_to_contact_name value for this LastDocumentStatus.
     * 
     * @return transfer_to_contact_name
     */
    public java.lang.String getTransfer_to_contact_name() {
        return transfer_to_contact_name;
    }


    /**
     * Sets the transfer_to_contact_name value for this LastDocumentStatus.
     * 
     * @param transfer_to_contact_name
     */
    public void setTransfer_to_contact_name(java.lang.String transfer_to_contact_name) {
        this.transfer_to_contact_name = transfer_to_contact_name;
    }


    /**
     * Gets the transfer_to_organization value for this LastDocumentStatus.
     * 
     * @return transfer_to_organization
     */
    public java.lang.String getTransfer_to_organization() {
        return transfer_to_organization;
    }


    /**
     * Sets the transfer_to_organization value for this LastDocumentStatus.
     * 
     * @param transfer_to_organization
     */
    public void setTransfer_to_organization(java.lang.String transfer_to_organization) {
        this.transfer_to_organization = transfer_to_organization;
    }


    /**
     * Gets the transfer_to_org_name value for this LastDocumentStatus.
     * 
     * @return transfer_to_org_name
     */
    public java.lang.String getTransfer_to_org_name() {
        return transfer_to_org_name;
    }


    /**
     * Sets the transfer_to_org_name value for this LastDocumentStatus.
     * 
     * @param transfer_to_org_name
     */
    public void setTransfer_to_org_name(java.lang.String transfer_to_org_name) {
        this.transfer_to_org_name = transfer_to_org_name;
    }


    /**
     * Gets the transfer_to_citizen value for this LastDocumentStatus.
     * 
     * @return transfer_to_citizen
     */
    public java.lang.String getTransfer_to_citizen() {
        return transfer_to_citizen;
    }


    /**
     * Sets the transfer_to_citizen value for this LastDocumentStatus.
     * 
     * @param transfer_to_citizen
     */
    public void setTransfer_to_citizen(java.lang.String transfer_to_citizen) {
        this.transfer_to_citizen = transfer_to_citizen;
    }


    /**
     * Gets the transfer_to_citizen_name value for this LastDocumentStatus.
     * 
     * @return transfer_to_citizen_name
     */
    public java.lang.String getTransfer_to_citizen_name() {
        return transfer_to_citizen_name;
    }


    /**
     * Sets the transfer_to_citizen_name value for this LastDocumentStatus.
     * 
     * @param transfer_to_citizen_name
     */
    public void setTransfer_to_citizen_name(java.lang.String transfer_to_citizen_name) {
        this.transfer_to_citizen_name = transfer_to_citizen_name;
    }


    /**
     * Gets the transfer_side_type value for this LastDocumentStatus.
     * 
     * @return transfer_side_type
     */
    public java.lang.String getTransfer_side_type() {
        return transfer_side_type;
    }


    /**
     * Sets the transfer_side_type value for this LastDocumentStatus.
     * 
     * @param transfer_side_type
     */
    public void setTransfer_side_type(java.lang.String transfer_side_type) {
        this.transfer_side_type = transfer_side_type;
    }


    /**
     * Gets the transfer_action_id value for this LastDocumentStatus.
     * 
     * @return transfer_action_id
     */
    public java.lang.String getTransfer_action_id() {
        return transfer_action_id;
    }


    /**
     * Sets the transfer_action_id value for this LastDocumentStatus.
     * 
     * @param transfer_action_id
     */
    public void setTransfer_action_id(java.lang.String transfer_action_id) {
        this.transfer_action_id = transfer_action_id;
    }


    /**
     * Gets the transfer_action_name value for this LastDocumentStatus.
     * 
     * @return transfer_action_name
     */
    public java.lang.String getTransfer_action_name() {
        return transfer_action_name;
    }


    /**
     * Sets the transfer_action_name value for this LastDocumentStatus.
     * 
     * @param transfer_action_name
     */
    public void setTransfer_action_name(java.lang.String transfer_action_name) {
        this.transfer_action_name = transfer_action_name;
    }


    /**
     * Gets the transfer_close_notes value for this LastDocumentStatus.
     * 
     * @return transfer_close_notes
     */
    public java.lang.String getTransfer_close_notes() {
        return transfer_close_notes;
    }


    /**
     * Sets the transfer_close_notes value for this LastDocumentStatus.
     * 
     * @param transfer_close_notes
     */
    public void setTransfer_close_notes(java.lang.String transfer_close_notes) {
        this.transfer_close_notes = transfer_close_notes;
    }


    /**
     * Gets the transfer_reject_reason value for this LastDocumentStatus.
     * 
     * @return transfer_reject_reason
     */
    public java.lang.String getTransfer_reject_reason() {
        return transfer_reject_reason;
    }


    /**
     * Sets the transfer_reject_reason value for this LastDocumentStatus.
     * 
     * @param transfer_reject_reason
     */
    public void setTransfer_reject_reason(java.lang.String transfer_reject_reason) {
        this.transfer_reject_reason = transfer_reject_reason;
    }


    /**
     * Gets the transfer_rej_reason_name value for this LastDocumentStatus.
     * 
     * @return transfer_rej_reason_name
     */
    public java.lang.String getTransfer_rej_reason_name() {
        return transfer_rej_reason_name;
    }


    /**
     * Sets the transfer_rej_reason_name value for this LastDocumentStatus.
     * 
     * @param transfer_rej_reason_name
     */
    public void setTransfer_rej_reason_name(java.lang.String transfer_rej_reason_name) {
        this.transfer_rej_reason_name = transfer_rej_reason_name;
    }


    /**
     * Gets the transfer_closure_reason value for this LastDocumentStatus.
     * 
     * @return transfer_closure_reason
     */
    public java.lang.String getTransfer_closure_reason() {
        return transfer_closure_reason;
    }


    /**
     * Sets the transfer_closure_reason value for this LastDocumentStatus.
     * 
     * @param transfer_closure_reason
     */
    public void setTransfer_closure_reason(java.lang.String transfer_closure_reason) {
        this.transfer_closure_reason = transfer_closure_reason;
    }


    /**
     * Gets the transfer_close_reason_name value for this LastDocumentStatus.
     * 
     * @return transfer_close_reason_name
     */
    public java.lang.String getTransfer_close_reason_name() {
        return transfer_close_reason_name;
    }


    /**
     * Sets the transfer_close_reason_name value for this LastDocumentStatus.
     * 
     * @param transfer_close_reason_name
     */
    public void setTransfer_close_reason_name(java.lang.String transfer_close_reason_name) {
        this.transfer_close_reason_name = transfer_close_reason_name;
    }


    /**
     * Gets the transfer_is_received value for this LastDocumentStatus.
     * 
     * @return transfer_is_received
     */
    public java.lang.String getTransfer_is_received() {
        return transfer_is_received;
    }


    /**
     * Sets the transfer_is_received value for this LastDocumentStatus.
     * 
     * @param transfer_is_received
     */
    public void setTransfer_is_received(java.lang.String transfer_is_received) {
        this.transfer_is_received = transfer_is_received;
    }


    /**
     * Gets the transfer_is_canceled value for this LastDocumentStatus.
     * 
     * @return transfer_is_canceled
     */
    public java.lang.String getTransfer_is_canceled() {
        return transfer_is_canceled;
    }


    /**
     * Sets the transfer_is_canceled value for this LastDocumentStatus.
     * 
     * @param transfer_is_canceled
     */
    public void setTransfer_is_canceled(java.lang.String transfer_is_canceled) {
        this.transfer_is_canceled = transfer_is_canceled;
    }


    /**
     * Gets the transfer_closed value for this LastDocumentStatus.
     * 
     * @return transfer_closed
     */
    public java.lang.String getTransfer_closed() {
        return transfer_closed;
    }


    /**
     * Sets the transfer_closed value for this LastDocumentStatus.
     * 
     * @param transfer_closed
     */
    public void setTransfer_closed(java.lang.String transfer_closed) {
        this.transfer_closed = transfer_closed;
    }


    /**
     * Gets the transfer_auto_closed value for this LastDocumentStatus.
     * 
     * @return transfer_auto_closed
     */
    public java.lang.String getTransfer_auto_closed() {
        return transfer_auto_closed;
    }


    /**
     * Sets the transfer_auto_closed value for this LastDocumentStatus.
     * 
     * @param transfer_auto_closed
     */
    public void setTransfer_auto_closed(java.lang.String transfer_auto_closed) {
        this.transfer_auto_closed = transfer_auto_closed;
    }


    /**
     * Gets the transfer_created_by_department value for this LastDocumentStatus.
     * 
     * @return transfer_created_by_department
     */
    public java.lang.String getTransfer_created_by_department() {
        return transfer_created_by_department;
    }


    /**
     * Sets the transfer_created_by_department value for this LastDocumentStatus.
     * 
     * @param transfer_created_by_department
     */
    public void setTransfer_created_by_department(java.lang.String transfer_created_by_department) {
        this.transfer_created_by_department = transfer_created_by_department;
    }


    /**
     * Gets the transfer_created_by_dep_name value for this LastDocumentStatus.
     * 
     * @return transfer_created_by_dep_name
     */
    public java.lang.String getTransfer_created_by_dep_name() {
        return transfer_created_by_dep_name;
    }


    /**
     * Sets the transfer_created_by_dep_name value for this LastDocumentStatus.
     * 
     * @param transfer_created_by_dep_name
     */
    public void setTransfer_created_by_dep_name(java.lang.String transfer_created_by_dep_name) {
        this.transfer_created_by_dep_name = transfer_created_by_dep_name;
    }


    /**
     * Gets the transfer_created_by value for this LastDocumentStatus.
     * 
     * @return transfer_created_by
     */
    public java.lang.String getTransfer_created_by() {
        return transfer_created_by;
    }


    /**
     * Sets the transfer_created_by value for this LastDocumentStatus.
     * 
     * @param transfer_created_by
     */
    public void setTransfer_created_by(java.lang.String transfer_created_by) {
        this.transfer_created_by = transfer_created_by;
    }


    /**
     * Gets the transfer_created_by_name value for this LastDocumentStatus.
     * 
     * @return transfer_created_by_name
     */
    public java.lang.String getTransfer_created_by_name() {
        return transfer_created_by_name;
    }


    /**
     * Sets the transfer_created_by_name value for this LastDocumentStatus.
     * 
     * @param transfer_created_by_name
     */
    public void setTransfer_created_by_name(java.lang.String transfer_created_by_name) {
        this.transfer_created_by_name = transfer_created_by_name;
    }


    /**
     * Gets the transfer_delegate_for value for this LastDocumentStatus.
     * 
     * @return transfer_delegate_for
     */
    public java.lang.String getTransfer_delegate_for() {
        return transfer_delegate_for;
    }


    /**
     * Sets the transfer_delegate_for value for this LastDocumentStatus.
     * 
     * @param transfer_delegate_for
     */
    public void setTransfer_delegate_for(java.lang.String transfer_delegate_for) {
        this.transfer_delegate_for = transfer_delegate_for;
    }


    /**
     * Gets the transfer_delegate_for_name value for this LastDocumentStatus.
     * 
     * @return transfer_delegate_for_name
     */
    public java.lang.String getTransfer_delegate_for_name() {
        return transfer_delegate_for_name;
    }


    /**
     * Sets the transfer_delegate_for_name value for this LastDocumentStatus.
     * 
     * @param transfer_delegate_for_name
     */
    public void setTransfer_delegate_for_name(java.lang.String transfer_delegate_for_name) {
        this.transfer_delegate_for_name = transfer_delegate_for_name;
    }


    /**
     * Gets the transaction_id value for this LastDocumentStatus.
     * 
     * @return transaction_id
     */
    public java.lang.String getTransaction_id() {
        return transaction_id;
    }


    /**
     * Sets the transaction_id value for this LastDocumentStatus.
     * 
     * @param transaction_id
     */
    public void setTransaction_id(java.lang.String transaction_id) {
        this.transaction_id = transaction_id;
    }


    /**
     * Gets the transaction_type_id value for this LastDocumentStatus.
     * 
     * @return transaction_type_id
     */
    public java.lang.String getTransaction_type_id() {
        return transaction_type_id;
    }


    /**
     * Sets the transaction_type_id value for this LastDocumentStatus.
     * 
     * @param transaction_type_id
     */
    public void setTransaction_type_id(java.lang.String transaction_type_id) {
        this.transaction_type_id = transaction_type_id;
    }


    /**
     * Gets the transaction_type_name value for this LastDocumentStatus.
     * 
     * @return transaction_type_name
     */
    public java.lang.String getTransaction_type_name() {
        return transaction_type_name;
    }


    /**
     * Sets the transaction_type_name value for this LastDocumentStatus.
     * 
     * @param transaction_type_name
     */
    public void setTransaction_type_name(java.lang.String transaction_type_name) {
        this.transaction_type_name = transaction_type_name;
    }


    /**
     * Gets the transaction_executor_id value for this LastDocumentStatus.
     * 
     * @return transaction_executor_id
     */
    public java.lang.String getTransaction_executor_id() {
        return transaction_executor_id;
    }


    /**
     * Sets the transaction_executor_id value for this LastDocumentStatus.
     * 
     * @param transaction_executor_id
     */
    public void setTransaction_executor_id(java.lang.String transaction_executor_id) {
        this.transaction_executor_id = transaction_executor_id;
    }


    /**
     * Gets the transaction_executor_name value for this LastDocumentStatus.
     * 
     * @return transaction_executor_name
     */
    public java.lang.String getTransaction_executor_name() {
        return transaction_executor_name;
    }


    /**
     * Sets the transaction_executor_name value for this LastDocumentStatus.
     * 
     * @param transaction_executor_name
     */
    public void setTransaction_executor_name(java.lang.String transaction_executor_name) {
        this.transaction_executor_name = transaction_executor_name;
    }


    /**
     * Gets the transaction_delegate_for_id value for this LastDocumentStatus.
     * 
     * @return transaction_delegate_for_id
     */
    public java.lang.String getTransaction_delegate_for_id() {
        return transaction_delegate_for_id;
    }


    /**
     * Sets the transaction_delegate_for_id value for this LastDocumentStatus.
     * 
     * @param transaction_delegate_for_id
     */
    public void setTransaction_delegate_for_id(java.lang.String transaction_delegate_for_id) {
        this.transaction_delegate_for_id = transaction_delegate_for_id;
    }


    /**
     * Gets the transaction_delegate_for_name value for this LastDocumentStatus.
     * 
     * @return transaction_delegate_for_name
     */
    public java.lang.String getTransaction_delegate_for_name() {
        return transaction_delegate_for_name;
    }


    /**
     * Sets the transaction_delegate_for_name value for this LastDocumentStatus.
     * 
     * @param transaction_delegate_for_name
     */
    public void setTransaction_delegate_for_name(java.lang.String transaction_delegate_for_name) {
        this.transaction_delegate_for_name = transaction_delegate_for_name;
    }


    /**
     * Gets the transaction_department_id value for this LastDocumentStatus.
     * 
     * @return transaction_department_id
     */
    public java.lang.String getTransaction_department_id() {
        return transaction_department_id;
    }


    /**
     * Sets the transaction_department_id value for this LastDocumentStatus.
     * 
     * @param transaction_department_id
     */
    public void setTransaction_department_id(java.lang.String transaction_department_id) {
        this.transaction_department_id = transaction_department_id;
    }


    /**
     * Gets the transaction_department_name value for this LastDocumentStatus.
     * 
     * @return transaction_department_name
     */
    public java.lang.String getTransaction_department_name() {
        return transaction_department_name;
    }


    /**
     * Sets the transaction_department_name value for this LastDocumentStatus.
     * 
     * @param transaction_department_name
     */
    public void setTransaction_department_name(java.lang.String transaction_department_name) {
        this.transaction_department_name = transaction_department_name;
    }


    /**
     * Gets the transaction_private_note value for this LastDocumentStatus.
     * 
     * @return transaction_private_note
     */
    public java.lang.String getTransaction_private_note() {
        return transaction_private_note;
    }


    /**
     * Sets the transaction_private_note value for this LastDocumentStatus.
     * 
     * @param transaction_private_note
     */
    public void setTransaction_private_note(java.lang.String transaction_private_note) {
        this.transaction_private_note = transaction_private_note;
    }


    /**
     * Gets the transaction_public_note value for this LastDocumentStatus.
     * 
     * @return transaction_public_note
     */
    public java.lang.String getTransaction_public_note() {
        return transaction_public_note;
    }


    /**
     * Sets the transaction_public_note value for this LastDocumentStatus.
     * 
     * @param transaction_public_note
     */
    public void setTransaction_public_note(java.lang.String transaction_public_note) {
        this.transaction_public_note = transaction_public_note;
    }


    /**
     * Gets the transaction_date value for this LastDocumentStatus.
     * 
     * @return transaction_date
     */
    public java.lang.String getTransaction_date() {
        return transaction_date;
    }


    /**
     * Sets the transaction_date value for this LastDocumentStatus.
     * 
     * @param transaction_date
     */
    public void setTransaction_date(java.lang.String transaction_date) {
        this.transaction_date = transaction_date;
    }


    /**
     * Gets the transaction_hijri_date value for this LastDocumentStatus.
     * 
     * @return transaction_hijri_date
     */
    public java.lang.String getTransaction_hijri_date() {
        return transaction_hijri_date;
    }


    /**
     * Sets the transaction_hijri_date value for this LastDocumentStatus.
     * 
     * @param transaction_hijri_date
     */
    public void setTransaction_hijri_date(java.lang.String transaction_hijri_date) {
        this.transaction_hijri_date = transaction_hijri_date;
    }


    /**
     * Gets the transaction_is_admin value for this LastDocumentStatus.
     * 
     * @return transaction_is_admin
     */
    public java.lang.String getTransaction_is_admin() {
        return transaction_is_admin;
    }


    /**
     * Sets the transaction_is_admin value for this LastDocumentStatus.
     * 
     * @param transaction_is_admin
     */
    public void setTransaction_is_admin(java.lang.String transaction_is_admin) {
        this.transaction_is_admin = transaction_is_admin;
    }


    /**
     * Gets the document_date_hijri value for this LastDocumentStatus.
     * 
     * @return document_date_hijri
     */
    public java.lang.String getDocument_date_hijri() {
        return document_date_hijri;
    }


    /**
     * Sets the document_date_hijri value for this LastDocumentStatus.
     * 
     * @param document_date_hijri
     */
    public void setDocument_date_hijri(java.lang.String document_date_hijri) {
        this.document_date_hijri = document_date_hijri;
    }


    /**
     * Gets the message value for this LastDocumentStatus.
     * 
     * @return message
     */
    public java.lang.String getMessage() {
        return message;
    }


    /**
     * Sets the message value for this LastDocumentStatus.
     * 
     * @param message
     */
    public void setMessage(java.lang.String message) {
        this.message = message;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof LastDocumentStatus)) return false;
        LastDocumentStatus other = (LastDocumentStatus) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.document_id==null && other.getDocument_id()==null) || 
             (this.document_id!=null &&
              this.document_id.equals(other.getDocument_id()))) &&
            ((this.reference_number==null && other.getReference_number()==null) || 
             (this.reference_number!=null &&
              this.reference_number.equals(other.getReference_number()))) &&
            ((this.document_copy_number==null && other.getDocument_copy_number()==null) || 
             (this.document_copy_number!=null &&
              this.document_copy_number.equals(other.getDocument_copy_number()))) &&
            ((this.barcode==null && other.getBarcode()==null) || 
             (this.barcode!=null &&
              this.barcode.equals(other.getBarcode()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject()))) &&
            ((this.main_service_type==null && other.getMain_service_type()==null) || 
             (this.main_service_type!=null &&
              this.main_service_type.equals(other.getMain_service_type()))) &&
            ((this.main_service_type_name==null && other.getMain_service_type_name()==null) || 
             (this.main_service_type_name!=null &&
              this.main_service_type_name.equals(other.getMain_service_type_name()))) &&
            ((this.document_security_level==null && other.getDocument_security_level()==null) || 
             (this.document_security_level!=null &&
              this.document_security_level.equals(other.getDocument_security_level()))) &&
            ((this.security_level_name==null && other.getSecurity_level_name()==null) || 
             (this.security_level_name!=null &&
              this.security_level_name.equals(other.getSecurity_level_name()))) &&
            ((this.document_importance==null && other.getDocument_importance()==null) || 
             (this.document_importance!=null &&
              this.document_importance.equals(other.getDocument_importance()))) &&
            ((this.document_importance_name==null && other.getDocument_importance_name()==null) || 
             (this.document_importance_name!=null &&
              this.document_importance_name.equals(other.getDocument_importance_name()))) &&
            ((this.delivery_mode==null && other.getDelivery_mode()==null) || 
             (this.delivery_mode!=null &&
              this.delivery_mode.equals(other.getDelivery_mode()))) &&
            ((this.delivery_mode_name==null && other.getDelivery_mode_name()==null) || 
             (this.delivery_mode_name!=null &&
              this.delivery_mode_name.equals(other.getDelivery_mode_name()))) &&
            ((this.is_circular==null && other.getIs_circular()==null) || 
             (this.is_circular!=null &&
              this.is_circular.equals(other.getIs_circular()))) &&
            ((this.is_regulation==null && other.getIs_regulation()==null) || 
             (this.is_regulation!=null &&
              this.is_regulation.equals(other.getIs_regulation()))) &&
            ((this.owner_organization==null && other.getOwner_organization()==null) || 
             (this.owner_organization!=null &&
              this.owner_organization.equals(other.getOwner_organization()))) &&
            ((this.owner_organization_name==null && other.getOwner_organization_name()==null) || 
             (this.owner_organization_name!=null &&
              this.owner_organization_name.equals(other.getOwner_organization_name()))) &&
            ((this.owner_citizen==null && other.getOwner_citizen()==null) || 
             (this.owner_citizen!=null &&
              this.owner_citizen.equals(other.getOwner_citizen()))) &&
            ((this.owner_citizen_name==null && other.getOwner_citizen_name()==null) || 
             (this.owner_citizen_name!=null &&
              this.owner_citizen_name.equals(other.getOwner_citizen_name()))) &&
            ((this.owner_department==null && other.getOwner_department()==null) || 
             (this.owner_department!=null &&
              this.owner_department.equals(other.getOwner_department()))) &&
            ((this.owner_department_name==null && other.getOwner_department_name()==null) || 
             (this.owner_department_name!=null &&
              this.owner_department_name.equals(other.getOwner_department_name()))) &&
            ((this.lst_received_document_number==null && other.getLst_received_document_number()==null) || 
             (this.lst_received_document_number!=null &&
              this.lst_received_document_number.equals(other.getLst_received_document_number()))) &&
            ((this.transfer_id==null && other.getTransfer_id()==null) || 
             (this.transfer_id!=null &&
              this.transfer_id.equals(other.getTransfer_id()))) &&
            ((this.parent_transfer==null && other.getParent_transfer()==null) || 
             (this.parent_transfer!=null &&
              this.parent_transfer.equals(other.getParent_transfer()))) &&
            ((this.transfer_date==null && other.getTransfer_date()==null) || 
             (this.transfer_date!=null &&
              this.transfer_date.equals(other.getTransfer_date()))) &&
            ((this.transfer_date_hijri==null && other.getTransfer_date_hijri()==null) || 
             (this.transfer_date_hijri!=null &&
              this.transfer_date_hijri.equals(other.getTransfer_date_hijri()))) &&
            ((this.transfer_to_department==null && other.getTransfer_to_department()==null) || 
             (this.transfer_to_department!=null &&
              this.transfer_to_department.equals(other.getTransfer_to_department()))) &&
            ((this.transfer_to_department_name==null && other.getTransfer_to_department_name()==null) || 
             (this.transfer_to_department_name!=null &&
              this.transfer_to_department_name.equals(other.getTransfer_to_department_name()))) &&
            ((this.transfer_to_contact==null && other.getTransfer_to_contact()==null) || 
             (this.transfer_to_contact!=null &&
              this.transfer_to_contact.equals(other.getTransfer_to_contact()))) &&
            ((this.transfer_to_contact_name==null && other.getTransfer_to_contact_name()==null) || 
             (this.transfer_to_contact_name!=null &&
              this.transfer_to_contact_name.equals(other.getTransfer_to_contact_name()))) &&
            ((this.transfer_to_organization==null && other.getTransfer_to_organization()==null) || 
             (this.transfer_to_organization!=null &&
              this.transfer_to_organization.equals(other.getTransfer_to_organization()))) &&
            ((this.transfer_to_org_name==null && other.getTransfer_to_org_name()==null) || 
             (this.transfer_to_org_name!=null &&
              this.transfer_to_org_name.equals(other.getTransfer_to_org_name()))) &&
            ((this.transfer_to_citizen==null && other.getTransfer_to_citizen()==null) || 
             (this.transfer_to_citizen!=null &&
              this.transfer_to_citizen.equals(other.getTransfer_to_citizen()))) &&
            ((this.transfer_to_citizen_name==null && other.getTransfer_to_citizen_name()==null) || 
             (this.transfer_to_citizen_name!=null &&
              this.transfer_to_citizen_name.equals(other.getTransfer_to_citizen_name()))) &&
            ((this.transfer_side_type==null && other.getTransfer_side_type()==null) || 
             (this.transfer_side_type!=null &&
              this.transfer_side_type.equals(other.getTransfer_side_type()))) &&
            ((this.transfer_action_id==null && other.getTransfer_action_id()==null) || 
             (this.transfer_action_id!=null &&
              this.transfer_action_id.equals(other.getTransfer_action_id()))) &&
            ((this.transfer_action_name==null && other.getTransfer_action_name()==null) || 
             (this.transfer_action_name!=null &&
              this.transfer_action_name.equals(other.getTransfer_action_name()))) &&
            ((this.transfer_close_notes==null && other.getTransfer_close_notes()==null) || 
             (this.transfer_close_notes!=null &&
              this.transfer_close_notes.equals(other.getTransfer_close_notes()))) &&
            ((this.transfer_reject_reason==null && other.getTransfer_reject_reason()==null) || 
             (this.transfer_reject_reason!=null &&
              this.transfer_reject_reason.equals(other.getTransfer_reject_reason()))) &&
            ((this.transfer_rej_reason_name==null && other.getTransfer_rej_reason_name()==null) || 
             (this.transfer_rej_reason_name!=null &&
              this.transfer_rej_reason_name.equals(other.getTransfer_rej_reason_name()))) &&
            ((this.transfer_closure_reason==null && other.getTransfer_closure_reason()==null) || 
             (this.transfer_closure_reason!=null &&
              this.transfer_closure_reason.equals(other.getTransfer_closure_reason()))) &&
            ((this.transfer_close_reason_name==null && other.getTransfer_close_reason_name()==null) || 
             (this.transfer_close_reason_name!=null &&
              this.transfer_close_reason_name.equals(other.getTransfer_close_reason_name()))) &&
            ((this.transfer_is_received==null && other.getTransfer_is_received()==null) || 
             (this.transfer_is_received!=null &&
              this.transfer_is_received.equals(other.getTransfer_is_received()))) &&
            ((this.transfer_is_canceled==null && other.getTransfer_is_canceled()==null) || 
             (this.transfer_is_canceled!=null &&
              this.transfer_is_canceled.equals(other.getTransfer_is_canceled()))) &&
            ((this.transfer_closed==null && other.getTransfer_closed()==null) || 
             (this.transfer_closed!=null &&
              this.transfer_closed.equals(other.getTransfer_closed()))) &&
            ((this.transfer_auto_closed==null && other.getTransfer_auto_closed()==null) || 
             (this.transfer_auto_closed!=null &&
              this.transfer_auto_closed.equals(other.getTransfer_auto_closed()))) &&
            ((this.transfer_created_by_department==null && other.getTransfer_created_by_department()==null) || 
             (this.transfer_created_by_department!=null &&
              this.transfer_created_by_department.equals(other.getTransfer_created_by_department()))) &&
            ((this.transfer_created_by_dep_name==null && other.getTransfer_created_by_dep_name()==null) || 
             (this.transfer_created_by_dep_name!=null &&
              this.transfer_created_by_dep_name.equals(other.getTransfer_created_by_dep_name()))) &&
            ((this.transfer_created_by==null && other.getTransfer_created_by()==null) || 
             (this.transfer_created_by!=null &&
              this.transfer_created_by.equals(other.getTransfer_created_by()))) &&
            ((this.transfer_created_by_name==null && other.getTransfer_created_by_name()==null) || 
             (this.transfer_created_by_name!=null &&
              this.transfer_created_by_name.equals(other.getTransfer_created_by_name()))) &&
            ((this.transfer_delegate_for==null && other.getTransfer_delegate_for()==null) || 
             (this.transfer_delegate_for!=null &&
              this.transfer_delegate_for.equals(other.getTransfer_delegate_for()))) &&
            ((this.transfer_delegate_for_name==null && other.getTransfer_delegate_for_name()==null) || 
             (this.transfer_delegate_for_name!=null &&
              this.transfer_delegate_for_name.equals(other.getTransfer_delegate_for_name()))) &&
            ((this.transaction_id==null && other.getTransaction_id()==null) || 
             (this.transaction_id!=null &&
              this.transaction_id.equals(other.getTransaction_id()))) &&
            ((this.transaction_type_id==null && other.getTransaction_type_id()==null) || 
             (this.transaction_type_id!=null &&
              this.transaction_type_id.equals(other.getTransaction_type_id()))) &&
            ((this.transaction_type_name==null && other.getTransaction_type_name()==null) || 
             (this.transaction_type_name!=null &&
              this.transaction_type_name.equals(other.getTransaction_type_name()))) &&
            ((this.transaction_executor_id==null && other.getTransaction_executor_id()==null) || 
             (this.transaction_executor_id!=null &&
              this.transaction_executor_id.equals(other.getTransaction_executor_id()))) &&
            ((this.transaction_executor_name==null && other.getTransaction_executor_name()==null) || 
             (this.transaction_executor_name!=null &&
              this.transaction_executor_name.equals(other.getTransaction_executor_name()))) &&
            ((this.transaction_delegate_for_id==null && other.getTransaction_delegate_for_id()==null) || 
             (this.transaction_delegate_for_id!=null &&
              this.transaction_delegate_for_id.equals(other.getTransaction_delegate_for_id()))) &&
            ((this.transaction_delegate_for_name==null && other.getTransaction_delegate_for_name()==null) || 
             (this.transaction_delegate_for_name!=null &&
              this.transaction_delegate_for_name.equals(other.getTransaction_delegate_for_name()))) &&
            ((this.transaction_department_id==null && other.getTransaction_department_id()==null) || 
             (this.transaction_department_id!=null &&
              this.transaction_department_id.equals(other.getTransaction_department_id()))) &&
            ((this.transaction_department_name==null && other.getTransaction_department_name()==null) || 
             (this.transaction_department_name!=null &&
              this.transaction_department_name.equals(other.getTransaction_department_name()))) &&
            ((this.transaction_private_note==null && other.getTransaction_private_note()==null) || 
             (this.transaction_private_note!=null &&
              this.transaction_private_note.equals(other.getTransaction_private_note()))) &&
            ((this.transaction_public_note==null && other.getTransaction_public_note()==null) || 
             (this.transaction_public_note!=null &&
              this.transaction_public_note.equals(other.getTransaction_public_note()))) &&
            ((this.transaction_date==null && other.getTransaction_date()==null) || 
             (this.transaction_date!=null &&
              this.transaction_date.equals(other.getTransaction_date()))) &&
            ((this.transaction_hijri_date==null && other.getTransaction_hijri_date()==null) || 
             (this.transaction_hijri_date!=null &&
              this.transaction_hijri_date.equals(other.getTransaction_hijri_date()))) &&
            ((this.transaction_is_admin==null && other.getTransaction_is_admin()==null) || 
             (this.transaction_is_admin!=null &&
              this.transaction_is_admin.equals(other.getTransaction_is_admin()))) &&
            ((this.document_date_hijri==null && other.getDocument_date_hijri()==null) || 
             (this.document_date_hijri!=null &&
              this.document_date_hijri.equals(other.getDocument_date_hijri()))) &&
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
        int _hashCode = super.hashCode();
        if (getDocument_id() != null) {
            _hashCode += getDocument_id().hashCode();
        }
        if (getReference_number() != null) {
            _hashCode += getReference_number().hashCode();
        }
        if (getDocument_copy_number() != null) {
            _hashCode += getDocument_copy_number().hashCode();
        }
        if (getBarcode() != null) {
            _hashCode += getBarcode().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        if (getMain_service_type() != null) {
            _hashCode += getMain_service_type().hashCode();
        }
        if (getMain_service_type_name() != null) {
            _hashCode += getMain_service_type_name().hashCode();
        }
        if (getDocument_security_level() != null) {
            _hashCode += getDocument_security_level().hashCode();
        }
        if (getSecurity_level_name() != null) {
            _hashCode += getSecurity_level_name().hashCode();
        }
        if (getDocument_importance() != null) {
            _hashCode += getDocument_importance().hashCode();
        }
        if (getDocument_importance_name() != null) {
            _hashCode += getDocument_importance_name().hashCode();
        }
        if (getDelivery_mode() != null) {
            _hashCode += getDelivery_mode().hashCode();
        }
        if (getDelivery_mode_name() != null) {
            _hashCode += getDelivery_mode_name().hashCode();
        }
        if (getIs_circular() != null) {
            _hashCode += getIs_circular().hashCode();
        }
        if (getIs_regulation() != null) {
            _hashCode += getIs_regulation().hashCode();
        }
        if (getOwner_organization() != null) {
            _hashCode += getOwner_organization().hashCode();
        }
        if (getOwner_organization_name() != null) {
            _hashCode += getOwner_organization_name().hashCode();
        }
        if (getOwner_citizen() != null) {
            _hashCode += getOwner_citizen().hashCode();
        }
        if (getOwner_citizen_name() != null) {
            _hashCode += getOwner_citizen_name().hashCode();
        }
        if (getOwner_department() != null) {
            _hashCode += getOwner_department().hashCode();
        }
        if (getOwner_department_name() != null) {
            _hashCode += getOwner_department_name().hashCode();
        }
        if (getLst_received_document_number() != null) {
            _hashCode += getLst_received_document_number().hashCode();
        }
        if (getTransfer_id() != null) {
            _hashCode += getTransfer_id().hashCode();
        }
        if (getParent_transfer() != null) {
            _hashCode += getParent_transfer().hashCode();
        }
        if (getTransfer_date() != null) {
            _hashCode += getTransfer_date().hashCode();
        }
        if (getTransfer_date_hijri() != null) {
            _hashCode += getTransfer_date_hijri().hashCode();
        }
        if (getTransfer_to_department() != null) {
            _hashCode += getTransfer_to_department().hashCode();
        }
        if (getTransfer_to_department_name() != null) {
            _hashCode += getTransfer_to_department_name().hashCode();
        }
        if (getTransfer_to_contact() != null) {
            _hashCode += getTransfer_to_contact().hashCode();
        }
        if (getTransfer_to_contact_name() != null) {
            _hashCode += getTransfer_to_contact_name().hashCode();
        }
        if (getTransfer_to_organization() != null) {
            _hashCode += getTransfer_to_organization().hashCode();
        }
        if (getTransfer_to_org_name() != null) {
            _hashCode += getTransfer_to_org_name().hashCode();
        }
        if (getTransfer_to_citizen() != null) {
            _hashCode += getTransfer_to_citizen().hashCode();
        }
        if (getTransfer_to_citizen_name() != null) {
            _hashCode += getTransfer_to_citizen_name().hashCode();
        }
        if (getTransfer_side_type() != null) {
            _hashCode += getTransfer_side_type().hashCode();
        }
        if (getTransfer_action_id() != null) {
            _hashCode += getTransfer_action_id().hashCode();
        }
        if (getTransfer_action_name() != null) {
            _hashCode += getTransfer_action_name().hashCode();
        }
        if (getTransfer_close_notes() != null) {
            _hashCode += getTransfer_close_notes().hashCode();
        }
        if (getTransfer_reject_reason() != null) {
            _hashCode += getTransfer_reject_reason().hashCode();
        }
        if (getTransfer_rej_reason_name() != null) {
            _hashCode += getTransfer_rej_reason_name().hashCode();
        }
        if (getTransfer_closure_reason() != null) {
            _hashCode += getTransfer_closure_reason().hashCode();
        }
        if (getTransfer_close_reason_name() != null) {
            _hashCode += getTransfer_close_reason_name().hashCode();
        }
        if (getTransfer_is_received() != null) {
            _hashCode += getTransfer_is_received().hashCode();
        }
        if (getTransfer_is_canceled() != null) {
            _hashCode += getTransfer_is_canceled().hashCode();
        }
        if (getTransfer_closed() != null) {
            _hashCode += getTransfer_closed().hashCode();
        }
        if (getTransfer_auto_closed() != null) {
            _hashCode += getTransfer_auto_closed().hashCode();
        }
        if (getTransfer_created_by_department() != null) {
            _hashCode += getTransfer_created_by_department().hashCode();
        }
        if (getTransfer_created_by_dep_name() != null) {
            _hashCode += getTransfer_created_by_dep_name().hashCode();
        }
        if (getTransfer_created_by() != null) {
            _hashCode += getTransfer_created_by().hashCode();
        }
        if (getTransfer_created_by_name() != null) {
            _hashCode += getTransfer_created_by_name().hashCode();
        }
        if (getTransfer_delegate_for() != null) {
            _hashCode += getTransfer_delegate_for().hashCode();
        }
        if (getTransfer_delegate_for_name() != null) {
            _hashCode += getTransfer_delegate_for_name().hashCode();
        }
        if (getTransaction_id() != null) {
            _hashCode += getTransaction_id().hashCode();
        }
        if (getTransaction_type_id() != null) {
            _hashCode += getTransaction_type_id().hashCode();
        }
        if (getTransaction_type_name() != null) {
            _hashCode += getTransaction_type_name().hashCode();
        }
        if (getTransaction_executor_id() != null) {
            _hashCode += getTransaction_executor_id().hashCode();
        }
        if (getTransaction_executor_name() != null) {
            _hashCode += getTransaction_executor_name().hashCode();
        }
        if (getTransaction_delegate_for_id() != null) {
            _hashCode += getTransaction_delegate_for_id().hashCode();
        }
        if (getTransaction_delegate_for_name() != null) {
            _hashCode += getTransaction_delegate_for_name().hashCode();
        }
        if (getTransaction_department_id() != null) {
            _hashCode += getTransaction_department_id().hashCode();
        }
        if (getTransaction_department_name() != null) {
            _hashCode += getTransaction_department_name().hashCode();
        }
        if (getTransaction_private_note() != null) {
            _hashCode += getTransaction_private_note().hashCode();
        }
        if (getTransaction_public_note() != null) {
            _hashCode += getTransaction_public_note().hashCode();
        }
        if (getTransaction_date() != null) {
            _hashCode += getTransaction_date().hashCode();
        }
        if (getTransaction_hijri_date() != null) {
            _hashCode += getTransaction_hijri_date().hashCode();
        }
        if (getTransaction_is_admin() != null) {
            _hashCode += getTransaction_is_admin().hashCode();
        }
        if (getDocument_date_hijri() != null) {
            _hashCode += getDocument_date_hijri().hashCode();
        }
        if (getMessage() != null) {
            _hashCode += getMessage().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(LastDocumentStatus.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "lastDocumentStatus"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("reference_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "reference_number"));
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
        elemField.setFieldName("barcode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "barcode"));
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
        elemField.setFieldName("main_service_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "main_service_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("main_service_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "main_service_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_security_level");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_security_level"));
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
        elemField.setFieldName("document_importance");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_importance"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_importance_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_importance_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delivery_mode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delivery_mode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delivery_mode_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delivery_mode_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("is_circular");
        elemField.setXmlName(new javax.xml.namespace.QName("", "is_circular"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("is_regulation");
        elemField.setXmlName(new javax.xml.namespace.QName("", "is_regulation"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_organization");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_organization"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_organization_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_organization_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_citizen");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_citizen"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_citizen_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_citizen_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_department");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_department"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("lst_received_document_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "lst_received_document_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("parent_transfer");
        elemField.setXmlName(new javax.xml.namespace.QName("", "parent_transfer"));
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
        elemField.setFieldName("transfer_to_department");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_department"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_contact");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_contact"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_contact_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_contact_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_organization");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_organization"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_org_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_org_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_citizen");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_citizen"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_to_citizen_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_to_citizen_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_side_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_side_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_action_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_action_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_action_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_action_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_close_notes");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_close_notes"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_reject_reason");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_reject_reason"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_rej_reason_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_rej_reason_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_closure_reason");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_closure_reason"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_close_reason_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_close_reason_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_is_received");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_is_received"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_is_canceled");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_is_canceled"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_closed");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_closed"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_auto_closed");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_auto_closed"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_created_by_department");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_created_by_department"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_created_by_dep_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_created_by_dep_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_created_by");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_created_by"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_created_by_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_created_by_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_delegate_for");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_delegate_for"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transfer_delegate_for_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transfer_delegate_for_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_type_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_type_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_executor_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_executor_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_executor_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_executor_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_delegate_for_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_delegate_for_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_delegate_for_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_delegate_for_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_department_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_department_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_private_note");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_private_note"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_public_note");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_public_note"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_hijri_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_hijri_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transaction_is_admin");
        elemField.setXmlName(new javax.xml.namespace.QName("", "transaction_is_admin"));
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
