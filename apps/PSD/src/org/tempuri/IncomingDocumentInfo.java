/**
 * IncomingDocumentInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class IncomingDocumentInfo  implements java.io.Serializable {
    private java.lang.String documentNumber;

    private java.lang.String copyNumber;

    private java.lang.String documentImportance;

    private java.lang.String documentSecurityLevel;

    private java.lang.String recivedDocumentNumber;

    private java.lang.String incomingDateGregorian;

    private java.lang.String sideId;

    private java.lang.String subject;

    private java.lang.String publicNote;

    private java.lang.String privateNote;

    public IncomingDocumentInfo() {
    }

    public IncomingDocumentInfo(
           java.lang.String documentNumber,
           java.lang.String copyNumber,
           java.lang.String documentImportance,
           java.lang.String documentSecurityLevel,
           java.lang.String recivedDocumentNumber,
           java.lang.String incomingDateGregorian,
           java.lang.String sideId,
           java.lang.String subject,
           java.lang.String publicNote,
           java.lang.String privateNote) {
           this.documentNumber = documentNumber;
           this.copyNumber = copyNumber;
           this.documentImportance = documentImportance;
           this.documentSecurityLevel = documentSecurityLevel;
           this.recivedDocumentNumber = recivedDocumentNumber;
           this.incomingDateGregorian = incomingDateGregorian;
           this.sideId = sideId;
           this.subject = subject;
           this.publicNote = publicNote;
           this.privateNote = privateNote;
    }


    /**
     * Gets the documentNumber value for this IncomingDocumentInfo.
     * 
     * @return documentNumber
     */
    public java.lang.String getDocumentNumber() {
        return documentNumber;
    }


    /**
     * Sets the documentNumber value for this IncomingDocumentInfo.
     * 
     * @param documentNumber
     */
    public void setDocumentNumber(java.lang.String documentNumber) {
        this.documentNumber = documentNumber;
    }


    /**
     * Gets the copyNumber value for this IncomingDocumentInfo.
     * 
     * @return copyNumber
     */
    public java.lang.String getCopyNumber() {
        return copyNumber;
    }


    /**
     * Sets the copyNumber value for this IncomingDocumentInfo.
     * 
     * @param copyNumber
     */
    public void setCopyNumber(java.lang.String copyNumber) {
        this.copyNumber = copyNumber;
    }


    /**
     * Gets the documentImportance value for this IncomingDocumentInfo.
     * 
     * @return documentImportance
     */
    public java.lang.String getDocumentImportance() {
        return documentImportance;
    }


    /**
     * Sets the documentImportance value for this IncomingDocumentInfo.
     * 
     * @param documentImportance
     */
    public void setDocumentImportance(java.lang.String documentImportance) {
        this.documentImportance = documentImportance;
    }


    /**
     * Gets the documentSecurityLevel value for this IncomingDocumentInfo.
     * 
     * @return documentSecurityLevel
     */
    public java.lang.String getDocumentSecurityLevel() {
        return documentSecurityLevel;
    }


    /**
     * Sets the documentSecurityLevel value for this IncomingDocumentInfo.
     * 
     * @param documentSecurityLevel
     */
    public void setDocumentSecurityLevel(java.lang.String documentSecurityLevel) {
        this.documentSecurityLevel = documentSecurityLevel;
    }


    /**
     * Gets the recivedDocumentNumber value for this IncomingDocumentInfo.
     * 
     * @return recivedDocumentNumber
     */
    public java.lang.String getRecivedDocumentNumber() {
        return recivedDocumentNumber;
    }


    /**
     * Sets the recivedDocumentNumber value for this IncomingDocumentInfo.
     * 
     * @param recivedDocumentNumber
     */
    public void setRecivedDocumentNumber(java.lang.String recivedDocumentNumber) {
        this.recivedDocumentNumber = recivedDocumentNumber;
    }


    /**
     * Gets the incomingDateGregorian value for this IncomingDocumentInfo.
     * 
     * @return incomingDateGregorian
     */
    public java.lang.String getIncomingDateGregorian() {
        return incomingDateGregorian;
    }


    /**
     * Sets the incomingDateGregorian value for this IncomingDocumentInfo.
     * 
     * @param incomingDateGregorian
     */
    public void setIncomingDateGregorian(java.lang.String incomingDateGregorian) {
        this.incomingDateGregorian = incomingDateGregorian;
    }


    /**
     * Gets the sideId value for this IncomingDocumentInfo.
     * 
     * @return sideId
     */
    public java.lang.String getSideId() {
        return sideId;
    }


    /**
     * Sets the sideId value for this IncomingDocumentInfo.
     * 
     * @param sideId
     */
    public void setSideId(java.lang.String sideId) {
        this.sideId = sideId;
    }


    /**
     * Gets the subject value for this IncomingDocumentInfo.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this IncomingDocumentInfo.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }


    /**
     * Gets the publicNote value for this IncomingDocumentInfo.
     * 
     * @return publicNote
     */
    public java.lang.String getPublicNote() {
        return publicNote;
    }


    /**
     * Sets the publicNote value for this IncomingDocumentInfo.
     * 
     * @param publicNote
     */
    public void setPublicNote(java.lang.String publicNote) {
        this.publicNote = publicNote;
    }


    /**
     * Gets the privateNote value for this IncomingDocumentInfo.
     * 
     * @return privateNote
     */
    public java.lang.String getPrivateNote() {
        return privateNote;
    }


    /**
     * Sets the privateNote value for this IncomingDocumentInfo.
     * 
     * @param privateNote
     */
    public void setPrivateNote(java.lang.String privateNote) {
        this.privateNote = privateNote;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IncomingDocumentInfo)) return false;
        IncomingDocumentInfo other = (IncomingDocumentInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.documentNumber==null && other.getDocumentNumber()==null) || 
             (this.documentNumber!=null &&
              this.documentNumber.equals(other.getDocumentNumber()))) &&
            ((this.copyNumber==null && other.getCopyNumber()==null) || 
             (this.copyNumber!=null &&
              this.copyNumber.equals(other.getCopyNumber()))) &&
            ((this.documentImportance==null && other.getDocumentImportance()==null) || 
             (this.documentImportance!=null &&
              this.documentImportance.equals(other.getDocumentImportance()))) &&
            ((this.documentSecurityLevel==null && other.getDocumentSecurityLevel()==null) || 
             (this.documentSecurityLevel!=null &&
              this.documentSecurityLevel.equals(other.getDocumentSecurityLevel()))) &&
            ((this.recivedDocumentNumber==null && other.getRecivedDocumentNumber()==null) || 
             (this.recivedDocumentNumber!=null &&
              this.recivedDocumentNumber.equals(other.getRecivedDocumentNumber()))) &&
            ((this.incomingDateGregorian==null && other.getIncomingDateGregorian()==null) || 
             (this.incomingDateGregorian!=null &&
              this.incomingDateGregorian.equals(other.getIncomingDateGregorian()))) &&
            ((this.sideId==null && other.getSideId()==null) || 
             (this.sideId!=null &&
              this.sideId.equals(other.getSideId()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject()))) &&
            ((this.publicNote==null && other.getPublicNote()==null) || 
             (this.publicNote!=null &&
              this.publicNote.equals(other.getPublicNote()))) &&
            ((this.privateNote==null && other.getPrivateNote()==null) || 
             (this.privateNote!=null &&
              this.privateNote.equals(other.getPrivateNote())));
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
        if (getDocumentNumber() != null) {
            _hashCode += getDocumentNumber().hashCode();
        }
        if (getCopyNumber() != null) {
            _hashCode += getCopyNumber().hashCode();
        }
        if (getDocumentImportance() != null) {
            _hashCode += getDocumentImportance().hashCode();
        }
        if (getDocumentSecurityLevel() != null) {
            _hashCode += getDocumentSecurityLevel().hashCode();
        }
        if (getRecivedDocumentNumber() != null) {
            _hashCode += getRecivedDocumentNumber().hashCode();
        }
        if (getIncomingDateGregorian() != null) {
            _hashCode += getIncomingDateGregorian().hashCode();
        }
        if (getSideId() != null) {
            _hashCode += getSideId().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        if (getPublicNote() != null) {
            _hashCode += getPublicNote().hashCode();
        }
        if (getPrivateNote() != null) {
            _hashCode += getPrivateNote().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IncomingDocumentInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "IncomingDocumentInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "DocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copyNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "CopyNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentImportance");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "documentImportance"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentSecurityLevel");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "documentSecurityLevel"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("recivedDocumentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "recivedDocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingDateGregorian");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "incomingDateGregorian"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sideId");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "sideId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("subject");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "subject"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("publicNote");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "PublicNote"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("privateNote");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "PrivateNote"));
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
