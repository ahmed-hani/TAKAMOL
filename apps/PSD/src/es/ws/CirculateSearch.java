/**
 * CirculateSearch.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class CirculateSearch  implements java.io.Serializable {
    private java.lang.String id;

    private java.lang.String document_number;

    private java.lang.String document_copy_number;

    private java.lang.String circulate_type_id;

    private java.lang.String circulate_type_text;

    private java.lang.String main_classification_id;

    private java.lang.String main_classification_text;

    private java.lang.String sub_classification_id;

    private java.lang.String sub_classification_text;

    private java.lang.String subject;

    private java.lang.String from_date;

    private java.lang.String to_date;

    private java.lang.String circulate_date;

    private java.lang.String circulate_date_hijri;

    private java.lang.String notes;

    private java.lang.String document_id;

    private java.lang.String transfer_id;

    private java.lang.String creator_email;

    private java.lang.String document_category_ar;

    private java.lang.String document_category_en;

    private java.lang.String document_security_level_id;

    private java.lang.String document_security_level_text;

    private java.lang.String circulate_uuid;

    private java.lang.String spid;

    private java.lang.String creator_name;

    private java.lang.String creator_department_name;

    private java.lang.String updated_by;

    private java.lang.String updated_date_hijri2;

    private es.ws.CirculateTarget[] circulateTargets;

    private es.ws.CirculateDocumentLink[] linkedDocuments;

    public CirculateSearch() {
    }

    public CirculateSearch(
           java.lang.String id,
           java.lang.String document_number,
           java.lang.String document_copy_number,
           java.lang.String circulate_type_id,
           java.lang.String circulate_type_text,
           java.lang.String main_classification_id,
           java.lang.String main_classification_text,
           java.lang.String sub_classification_id,
           java.lang.String sub_classification_text,
           java.lang.String subject,
           java.lang.String from_date,
           java.lang.String to_date,
           java.lang.String circulate_date,
           java.lang.String circulate_date_hijri,
           java.lang.String notes,
           java.lang.String document_id,
           java.lang.String transfer_id,
           java.lang.String creator_email,
           java.lang.String document_category_ar,
           java.lang.String document_category_en,
           java.lang.String document_security_level_id,
           java.lang.String document_security_level_text,
           java.lang.String circulate_uuid,
           java.lang.String spid,
           java.lang.String creator_name,
           java.lang.String creator_department_name,
           java.lang.String updated_by,
           java.lang.String updated_date_hijri2,
           es.ws.CirculateTarget[] circulateTargets,
           es.ws.CirculateDocumentLink[] linkedDocuments) {
           this.id = id;
           this.document_number = document_number;
           this.document_copy_number = document_copy_number;
           this.circulate_type_id = circulate_type_id;
           this.circulate_type_text = circulate_type_text;
           this.main_classification_id = main_classification_id;
           this.main_classification_text = main_classification_text;
           this.sub_classification_id = sub_classification_id;
           this.sub_classification_text = sub_classification_text;
           this.subject = subject;
           this.from_date = from_date;
           this.to_date = to_date;
           this.circulate_date = circulate_date;
           this.circulate_date_hijri = circulate_date_hijri;
           this.notes = notes;
           this.document_id = document_id;
           this.transfer_id = transfer_id;
           this.creator_email = creator_email;
           this.document_category_ar = document_category_ar;
           this.document_category_en = document_category_en;
           this.document_security_level_id = document_security_level_id;
           this.document_security_level_text = document_security_level_text;
           this.circulate_uuid = circulate_uuid;
           this.spid = spid;
           this.creator_name = creator_name;
           this.creator_department_name = creator_department_name;
           this.updated_by = updated_by;
           this.updated_date_hijri2 = updated_date_hijri2;
           this.circulateTargets = circulateTargets;
           this.linkedDocuments = linkedDocuments;
    }


    /**
     * Gets the id value for this CirculateSearch.
     * 
     * @return id
     */
    public java.lang.String getId() {
        return id;
    }


    /**
     * Sets the id value for this CirculateSearch.
     * 
     * @param id
     */
    public void setId(java.lang.String id) {
        this.id = id;
    }


    /**
     * Gets the document_number value for this CirculateSearch.
     * 
     * @return document_number
     */
    public java.lang.String getDocument_number() {
        return document_number;
    }


    /**
     * Sets the document_number value for this CirculateSearch.
     * 
     * @param document_number
     */
    public void setDocument_number(java.lang.String document_number) {
        this.document_number = document_number;
    }


    /**
     * Gets the document_copy_number value for this CirculateSearch.
     * 
     * @return document_copy_number
     */
    public java.lang.String getDocument_copy_number() {
        return document_copy_number;
    }


    /**
     * Sets the document_copy_number value for this CirculateSearch.
     * 
     * @param document_copy_number
     */
    public void setDocument_copy_number(java.lang.String document_copy_number) {
        this.document_copy_number = document_copy_number;
    }


    /**
     * Gets the circulate_type_id value for this CirculateSearch.
     * 
     * @return circulate_type_id
     */
    public java.lang.String getCirculate_type_id() {
        return circulate_type_id;
    }


    /**
     * Sets the circulate_type_id value for this CirculateSearch.
     * 
     * @param circulate_type_id
     */
    public void setCirculate_type_id(java.lang.String circulate_type_id) {
        this.circulate_type_id = circulate_type_id;
    }


    /**
     * Gets the circulate_type_text value for this CirculateSearch.
     * 
     * @return circulate_type_text
     */
    public java.lang.String getCirculate_type_text() {
        return circulate_type_text;
    }


    /**
     * Sets the circulate_type_text value for this CirculateSearch.
     * 
     * @param circulate_type_text
     */
    public void setCirculate_type_text(java.lang.String circulate_type_text) {
        this.circulate_type_text = circulate_type_text;
    }


    /**
     * Gets the main_classification_id value for this CirculateSearch.
     * 
     * @return main_classification_id
     */
    public java.lang.String getMain_classification_id() {
        return main_classification_id;
    }


    /**
     * Sets the main_classification_id value for this CirculateSearch.
     * 
     * @param main_classification_id
     */
    public void setMain_classification_id(java.lang.String main_classification_id) {
        this.main_classification_id = main_classification_id;
    }


    /**
     * Gets the main_classification_text value for this CirculateSearch.
     * 
     * @return main_classification_text
     */
    public java.lang.String getMain_classification_text() {
        return main_classification_text;
    }


    /**
     * Sets the main_classification_text value for this CirculateSearch.
     * 
     * @param main_classification_text
     */
    public void setMain_classification_text(java.lang.String main_classification_text) {
        this.main_classification_text = main_classification_text;
    }


    /**
     * Gets the sub_classification_id value for this CirculateSearch.
     * 
     * @return sub_classification_id
     */
    public java.lang.String getSub_classification_id() {
        return sub_classification_id;
    }


    /**
     * Sets the sub_classification_id value for this CirculateSearch.
     * 
     * @param sub_classification_id
     */
    public void setSub_classification_id(java.lang.String sub_classification_id) {
        this.sub_classification_id = sub_classification_id;
    }


    /**
     * Gets the sub_classification_text value for this CirculateSearch.
     * 
     * @return sub_classification_text
     */
    public java.lang.String getSub_classification_text() {
        return sub_classification_text;
    }


    /**
     * Sets the sub_classification_text value for this CirculateSearch.
     * 
     * @param sub_classification_text
     */
    public void setSub_classification_text(java.lang.String sub_classification_text) {
        this.sub_classification_text = sub_classification_text;
    }


    /**
     * Gets the subject value for this CirculateSearch.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this CirculateSearch.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }


    /**
     * Gets the from_date value for this CirculateSearch.
     * 
     * @return from_date
     */
    public java.lang.String getFrom_date() {
        return from_date;
    }


    /**
     * Sets the from_date value for this CirculateSearch.
     * 
     * @param from_date
     */
    public void setFrom_date(java.lang.String from_date) {
        this.from_date = from_date;
    }


    /**
     * Gets the to_date value for this CirculateSearch.
     * 
     * @return to_date
     */
    public java.lang.String getTo_date() {
        return to_date;
    }


    /**
     * Sets the to_date value for this CirculateSearch.
     * 
     * @param to_date
     */
    public void setTo_date(java.lang.String to_date) {
        this.to_date = to_date;
    }


    /**
     * Gets the circulate_date value for this CirculateSearch.
     * 
     * @return circulate_date
     */
    public java.lang.String getCirculate_date() {
        return circulate_date;
    }


    /**
     * Sets the circulate_date value for this CirculateSearch.
     * 
     * @param circulate_date
     */
    public void setCirculate_date(java.lang.String circulate_date) {
        this.circulate_date = circulate_date;
    }


    /**
     * Gets the circulate_date_hijri value for this CirculateSearch.
     * 
     * @return circulate_date_hijri
     */
    public java.lang.String getCirculate_date_hijri() {
        return circulate_date_hijri;
    }


    /**
     * Sets the circulate_date_hijri value for this CirculateSearch.
     * 
     * @param circulate_date_hijri
     */
    public void setCirculate_date_hijri(java.lang.String circulate_date_hijri) {
        this.circulate_date_hijri = circulate_date_hijri;
    }


    /**
     * Gets the notes value for this CirculateSearch.
     * 
     * @return notes
     */
    public java.lang.String getNotes() {
        return notes;
    }


    /**
     * Sets the notes value for this CirculateSearch.
     * 
     * @param notes
     */
    public void setNotes(java.lang.String notes) {
        this.notes = notes;
    }


    /**
     * Gets the document_id value for this CirculateSearch.
     * 
     * @return document_id
     */
    public java.lang.String getDocument_id() {
        return document_id;
    }


    /**
     * Sets the document_id value for this CirculateSearch.
     * 
     * @param document_id
     */
    public void setDocument_id(java.lang.String document_id) {
        this.document_id = document_id;
    }


    /**
     * Gets the transfer_id value for this CirculateSearch.
     * 
     * @return transfer_id
     */
    public java.lang.String getTransfer_id() {
        return transfer_id;
    }


    /**
     * Sets the transfer_id value for this CirculateSearch.
     * 
     * @param transfer_id
     */
    public void setTransfer_id(java.lang.String transfer_id) {
        this.transfer_id = transfer_id;
    }


    /**
     * Gets the creator_email value for this CirculateSearch.
     * 
     * @return creator_email
     */
    public java.lang.String getCreator_email() {
        return creator_email;
    }


    /**
     * Sets the creator_email value for this CirculateSearch.
     * 
     * @param creator_email
     */
    public void setCreator_email(java.lang.String creator_email) {
        this.creator_email = creator_email;
    }


    /**
     * Gets the document_category_ar value for this CirculateSearch.
     * 
     * @return document_category_ar
     */
    public java.lang.String getDocument_category_ar() {
        return document_category_ar;
    }


    /**
     * Sets the document_category_ar value for this CirculateSearch.
     * 
     * @param document_category_ar
     */
    public void setDocument_category_ar(java.lang.String document_category_ar) {
        this.document_category_ar = document_category_ar;
    }


    /**
     * Gets the document_category_en value for this CirculateSearch.
     * 
     * @return document_category_en
     */
    public java.lang.String getDocument_category_en() {
        return document_category_en;
    }


    /**
     * Sets the document_category_en value for this CirculateSearch.
     * 
     * @param document_category_en
     */
    public void setDocument_category_en(java.lang.String document_category_en) {
        this.document_category_en = document_category_en;
    }


    /**
     * Gets the document_security_level_id value for this CirculateSearch.
     * 
     * @return document_security_level_id
     */
    public java.lang.String getDocument_security_level_id() {
        return document_security_level_id;
    }


    /**
     * Sets the document_security_level_id value for this CirculateSearch.
     * 
     * @param document_security_level_id
     */
    public void setDocument_security_level_id(java.lang.String document_security_level_id) {
        this.document_security_level_id = document_security_level_id;
    }


    /**
     * Gets the document_security_level_text value for this CirculateSearch.
     * 
     * @return document_security_level_text
     */
    public java.lang.String getDocument_security_level_text() {
        return document_security_level_text;
    }


    /**
     * Sets the document_security_level_text value for this CirculateSearch.
     * 
     * @param document_security_level_text
     */
    public void setDocument_security_level_text(java.lang.String document_security_level_text) {
        this.document_security_level_text = document_security_level_text;
    }


    /**
     * Gets the circulate_uuid value for this CirculateSearch.
     * 
     * @return circulate_uuid
     */
    public java.lang.String getCirculate_uuid() {
        return circulate_uuid;
    }


    /**
     * Sets the circulate_uuid value for this CirculateSearch.
     * 
     * @param circulate_uuid
     */
    public void setCirculate_uuid(java.lang.String circulate_uuid) {
        this.circulate_uuid = circulate_uuid;
    }


    /**
     * Gets the spid value for this CirculateSearch.
     * 
     * @return spid
     */
    public java.lang.String getSpid() {
        return spid;
    }


    /**
     * Sets the spid value for this CirculateSearch.
     * 
     * @param spid
     */
    public void setSpid(java.lang.String spid) {
        this.spid = spid;
    }


    /**
     * Gets the creator_name value for this CirculateSearch.
     * 
     * @return creator_name
     */
    public java.lang.String getCreator_name() {
        return creator_name;
    }


    /**
     * Sets the creator_name value for this CirculateSearch.
     * 
     * @param creator_name
     */
    public void setCreator_name(java.lang.String creator_name) {
        this.creator_name = creator_name;
    }


    /**
     * Gets the creator_department_name value for this CirculateSearch.
     * 
     * @return creator_department_name
     */
    public java.lang.String getCreator_department_name() {
        return creator_department_name;
    }


    /**
     * Sets the creator_department_name value for this CirculateSearch.
     * 
     * @param creator_department_name
     */
    public void setCreator_department_name(java.lang.String creator_department_name) {
        this.creator_department_name = creator_department_name;
    }


    /**
     * Gets the updated_by value for this CirculateSearch.
     * 
     * @return updated_by
     */
    public java.lang.String getUpdated_by() {
        return updated_by;
    }


    /**
     * Sets the updated_by value for this CirculateSearch.
     * 
     * @param updated_by
     */
    public void setUpdated_by(java.lang.String updated_by) {
        this.updated_by = updated_by;
    }


    /**
     * Gets the updated_date_hijri2 value for this CirculateSearch.
     * 
     * @return updated_date_hijri2
     */
    public java.lang.String getUpdated_date_hijri2() {
        return updated_date_hijri2;
    }


    /**
     * Sets the updated_date_hijri2 value for this CirculateSearch.
     * 
     * @param updated_date_hijri2
     */
    public void setUpdated_date_hijri2(java.lang.String updated_date_hijri2) {
        this.updated_date_hijri2 = updated_date_hijri2;
    }


    /**
     * Gets the circulateTargets value for this CirculateSearch.
     * 
     * @return circulateTargets
     */
    public es.ws.CirculateTarget[] getCirculateTargets() {
        return circulateTargets;
    }


    /**
     * Sets the circulateTargets value for this CirculateSearch.
     * 
     * @param circulateTargets
     */
    public void setCirculateTargets(es.ws.CirculateTarget[] circulateTargets) {
        this.circulateTargets = circulateTargets;
    }

    public es.ws.CirculateTarget getCirculateTargets(int i) {
        return this.circulateTargets[i];
    }

    public void setCirculateTargets(int i, es.ws.CirculateTarget _value) {
        this.circulateTargets[i] = _value;
    }


    /**
     * Gets the linkedDocuments value for this CirculateSearch.
     * 
     * @return linkedDocuments
     */
    public es.ws.CirculateDocumentLink[] getLinkedDocuments() {
        return linkedDocuments;
    }


    /**
     * Sets the linkedDocuments value for this CirculateSearch.
     * 
     * @param linkedDocuments
     */
    public void setLinkedDocuments(es.ws.CirculateDocumentLink[] linkedDocuments) {
        this.linkedDocuments = linkedDocuments;
    }

    public es.ws.CirculateDocumentLink getLinkedDocuments(int i) {
        return this.linkedDocuments[i];
    }

    public void setLinkedDocuments(int i, es.ws.CirculateDocumentLink _value) {
        this.linkedDocuments[i] = _value;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof CirculateSearch)) return false;
        CirculateSearch other = (CirculateSearch) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.id==null && other.getId()==null) || 
             (this.id!=null &&
              this.id.equals(other.getId()))) &&
            ((this.document_number==null && other.getDocument_number()==null) || 
             (this.document_number!=null &&
              this.document_number.equals(other.getDocument_number()))) &&
            ((this.document_copy_number==null && other.getDocument_copy_number()==null) || 
             (this.document_copy_number!=null &&
              this.document_copy_number.equals(other.getDocument_copy_number()))) &&
            ((this.circulate_type_id==null && other.getCirculate_type_id()==null) || 
             (this.circulate_type_id!=null &&
              this.circulate_type_id.equals(other.getCirculate_type_id()))) &&
            ((this.circulate_type_text==null && other.getCirculate_type_text()==null) || 
             (this.circulate_type_text!=null &&
              this.circulate_type_text.equals(other.getCirculate_type_text()))) &&
            ((this.main_classification_id==null && other.getMain_classification_id()==null) || 
             (this.main_classification_id!=null &&
              this.main_classification_id.equals(other.getMain_classification_id()))) &&
            ((this.main_classification_text==null && other.getMain_classification_text()==null) || 
             (this.main_classification_text!=null &&
              this.main_classification_text.equals(other.getMain_classification_text()))) &&
            ((this.sub_classification_id==null && other.getSub_classification_id()==null) || 
             (this.sub_classification_id!=null &&
              this.sub_classification_id.equals(other.getSub_classification_id()))) &&
            ((this.sub_classification_text==null && other.getSub_classification_text()==null) || 
             (this.sub_classification_text!=null &&
              this.sub_classification_text.equals(other.getSub_classification_text()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject()))) &&
            ((this.from_date==null && other.getFrom_date()==null) || 
             (this.from_date!=null &&
              this.from_date.equals(other.getFrom_date()))) &&
            ((this.to_date==null && other.getTo_date()==null) || 
             (this.to_date!=null &&
              this.to_date.equals(other.getTo_date()))) &&
            ((this.circulate_date==null && other.getCirculate_date()==null) || 
             (this.circulate_date!=null &&
              this.circulate_date.equals(other.getCirculate_date()))) &&
            ((this.circulate_date_hijri==null && other.getCirculate_date_hijri()==null) || 
             (this.circulate_date_hijri!=null &&
              this.circulate_date_hijri.equals(other.getCirculate_date_hijri()))) &&
            ((this.notes==null && other.getNotes()==null) || 
             (this.notes!=null &&
              this.notes.equals(other.getNotes()))) &&
            ((this.document_id==null && other.getDocument_id()==null) || 
             (this.document_id!=null &&
              this.document_id.equals(other.getDocument_id()))) &&
            ((this.transfer_id==null && other.getTransfer_id()==null) || 
             (this.transfer_id!=null &&
              this.transfer_id.equals(other.getTransfer_id()))) &&
            ((this.creator_email==null && other.getCreator_email()==null) || 
             (this.creator_email!=null &&
              this.creator_email.equals(other.getCreator_email()))) &&
            ((this.document_category_ar==null && other.getDocument_category_ar()==null) || 
             (this.document_category_ar!=null &&
              this.document_category_ar.equals(other.getDocument_category_ar()))) &&
            ((this.document_category_en==null && other.getDocument_category_en()==null) || 
             (this.document_category_en!=null &&
              this.document_category_en.equals(other.getDocument_category_en()))) &&
            ((this.document_security_level_id==null && other.getDocument_security_level_id()==null) || 
             (this.document_security_level_id!=null &&
              this.document_security_level_id.equals(other.getDocument_security_level_id()))) &&
            ((this.document_security_level_text==null && other.getDocument_security_level_text()==null) || 
             (this.document_security_level_text!=null &&
              this.document_security_level_text.equals(other.getDocument_security_level_text()))) &&
            ((this.circulate_uuid==null && other.getCirculate_uuid()==null) || 
             (this.circulate_uuid!=null &&
              this.circulate_uuid.equals(other.getCirculate_uuid()))) &&
            ((this.spid==null && other.getSpid()==null) || 
             (this.spid!=null &&
              this.spid.equals(other.getSpid()))) &&
            ((this.creator_name==null && other.getCreator_name()==null) || 
             (this.creator_name!=null &&
              this.creator_name.equals(other.getCreator_name()))) &&
            ((this.creator_department_name==null && other.getCreator_department_name()==null) || 
             (this.creator_department_name!=null &&
              this.creator_department_name.equals(other.getCreator_department_name()))) &&
            ((this.updated_by==null && other.getUpdated_by()==null) || 
             (this.updated_by!=null &&
              this.updated_by.equals(other.getUpdated_by()))) &&
            ((this.updated_date_hijri2==null && other.getUpdated_date_hijri2()==null) || 
             (this.updated_date_hijri2!=null &&
              this.updated_date_hijri2.equals(other.getUpdated_date_hijri2()))) &&
            ((this.circulateTargets==null && other.getCirculateTargets()==null) || 
             (this.circulateTargets!=null &&
              java.util.Arrays.equals(this.circulateTargets, other.getCirculateTargets()))) &&
            ((this.linkedDocuments==null && other.getLinkedDocuments()==null) || 
             (this.linkedDocuments!=null &&
              java.util.Arrays.equals(this.linkedDocuments, other.getLinkedDocuments())));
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
        if (getId() != null) {
            _hashCode += getId().hashCode();
        }
        if (getDocument_number() != null) {
            _hashCode += getDocument_number().hashCode();
        }
        if (getDocument_copy_number() != null) {
            _hashCode += getDocument_copy_number().hashCode();
        }
        if (getCirculate_type_id() != null) {
            _hashCode += getCirculate_type_id().hashCode();
        }
        if (getCirculate_type_text() != null) {
            _hashCode += getCirculate_type_text().hashCode();
        }
        if (getMain_classification_id() != null) {
            _hashCode += getMain_classification_id().hashCode();
        }
        if (getMain_classification_text() != null) {
            _hashCode += getMain_classification_text().hashCode();
        }
        if (getSub_classification_id() != null) {
            _hashCode += getSub_classification_id().hashCode();
        }
        if (getSub_classification_text() != null) {
            _hashCode += getSub_classification_text().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        if (getFrom_date() != null) {
            _hashCode += getFrom_date().hashCode();
        }
        if (getTo_date() != null) {
            _hashCode += getTo_date().hashCode();
        }
        if (getCirculate_date() != null) {
            _hashCode += getCirculate_date().hashCode();
        }
        if (getCirculate_date_hijri() != null) {
            _hashCode += getCirculate_date_hijri().hashCode();
        }
        if (getNotes() != null) {
            _hashCode += getNotes().hashCode();
        }
        if (getDocument_id() != null) {
            _hashCode += getDocument_id().hashCode();
        }
        if (getTransfer_id() != null) {
            _hashCode += getTransfer_id().hashCode();
        }
        if (getCreator_email() != null) {
            _hashCode += getCreator_email().hashCode();
        }
        if (getDocument_category_ar() != null) {
            _hashCode += getDocument_category_ar().hashCode();
        }
        if (getDocument_category_en() != null) {
            _hashCode += getDocument_category_en().hashCode();
        }
        if (getDocument_security_level_id() != null) {
            _hashCode += getDocument_security_level_id().hashCode();
        }
        if (getDocument_security_level_text() != null) {
            _hashCode += getDocument_security_level_text().hashCode();
        }
        if (getCirculate_uuid() != null) {
            _hashCode += getCirculate_uuid().hashCode();
        }
        if (getSpid() != null) {
            _hashCode += getSpid().hashCode();
        }
        if (getCreator_name() != null) {
            _hashCode += getCreator_name().hashCode();
        }
        if (getCreator_department_name() != null) {
            _hashCode += getCreator_department_name().hashCode();
        }
        if (getUpdated_by() != null) {
            _hashCode += getUpdated_by().hashCode();
        }
        if (getUpdated_date_hijri2() != null) {
            _hashCode += getUpdated_date_hijri2().hashCode();
        }
        if (getCirculateTargets() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getCirculateTargets());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getCirculateTargets(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getLinkedDocuments() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getLinkedDocuments());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getLinkedDocuments(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(CirculateSearch.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "circulateSearch"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "id"));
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
        elemField.setFieldName("circulate_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulate_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulate_type_text");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulate_type_text"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("main_classification_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "main_classification_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("main_classification_text");
        elemField.setXmlName(new javax.xml.namespace.QName("", "main_classification_text"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sub_classification_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "sub_classification_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sub_classification_text");
        elemField.setXmlName(new javax.xml.namespace.QName("", "sub_classification_text"));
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
        elemField.setFieldName("from_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "from_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("to_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "to_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulate_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulate_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulate_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulate_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("notes");
        elemField.setXmlName(new javax.xml.namespace.QName("", "notes"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_id"));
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
        elemField.setFieldName("creator_email");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creator_email"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_category_ar");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_category_ar"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_category_en");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_category_en"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_security_level_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_security_level_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_security_level_text");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_security_level_text"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulate_uuid");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulate_uuid"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("spid");
        elemField.setXmlName(new javax.xml.namespace.QName("", "spid"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creator_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creator_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creator_department_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creator_department_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("updated_by");
        elemField.setXmlName(new javax.xml.namespace.QName("", "updated_by"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("updated_date_hijri2");
        elemField.setXmlName(new javax.xml.namespace.QName("", "updated_date_hijri2"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulateTargets");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulateTargets"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "circulateTarget"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setMaxOccursUnbounded(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("linkedDocuments");
        elemField.setXmlName(new javax.xml.namespace.QName("", "linkedDocuments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "circulateDocumentLink"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setMaxOccursUnbounded(true);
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
