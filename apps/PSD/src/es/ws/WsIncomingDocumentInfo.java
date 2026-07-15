/**
 * WsIncomingDocumentInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class WsIncomingDocumentInfo  implements java.io.Serializable {
    private java.lang.String deliveryMode;

    private java.lang.String documentImportance;

    private java.lang.String documentSecurityLevel;

    private java.lang.String incomingDateGregorian;

    private java.lang.String incomingDateHijri;

    private java.lang.String incomingSideType;

    private java.lang.String ownerId;

    private int ownerType;

    private java.lang.String recivedDocumentNumber;

    private es.ws.RelatedOwnerInfo[] relatedOwners;

    private java.lang.String serviceType;

    private java.lang.String sideId;

    private java.lang.String subject;

    public WsIncomingDocumentInfo() {
    }

    public WsIncomingDocumentInfo(
           java.lang.String deliveryMode,
           java.lang.String documentImportance,
           java.lang.String documentSecurityLevel,
           java.lang.String incomingDateGregorian,
           java.lang.String incomingDateHijri,
           java.lang.String incomingSideType,
           java.lang.String ownerId,
           int ownerType,
           java.lang.String recivedDocumentNumber,
           es.ws.RelatedOwnerInfo[] relatedOwners,
           java.lang.String serviceType,
           java.lang.String sideId,
           java.lang.String subject) {
           this.deliveryMode = deliveryMode;
           this.documentImportance = documentImportance;
           this.documentSecurityLevel = documentSecurityLevel;
           this.incomingDateGregorian = incomingDateGregorian;
           this.incomingDateHijri = incomingDateHijri;
           this.incomingSideType = incomingSideType;
           this.ownerId = ownerId;
           this.ownerType = ownerType;
           this.recivedDocumentNumber = recivedDocumentNumber;
           this.relatedOwners = relatedOwners;
           this.serviceType = serviceType;
           this.sideId = sideId;
           this.subject = subject;
    }


    /**
     * Gets the deliveryMode value for this WsIncomingDocumentInfo.
     * 
     * @return deliveryMode
     */
    public java.lang.String getDeliveryMode() {
        return deliveryMode;
    }


    /**
     * Sets the deliveryMode value for this WsIncomingDocumentInfo.
     * 
     * @param deliveryMode
     */
    public void setDeliveryMode(java.lang.String deliveryMode) {
        this.deliveryMode = deliveryMode;
    }


    /**
     * Gets the documentImportance value for this WsIncomingDocumentInfo.
     * 
     * @return documentImportance
     */
    public java.lang.String getDocumentImportance() {
        return documentImportance;
    }


    /**
     * Sets the documentImportance value for this WsIncomingDocumentInfo.
     * 
     * @param documentImportance
     */
    public void setDocumentImportance(java.lang.String documentImportance) {
        this.documentImportance = documentImportance;
    }


    /**
     * Gets the documentSecurityLevel value for this WsIncomingDocumentInfo.
     * 
     * @return documentSecurityLevel
     */
    public java.lang.String getDocumentSecurityLevel() {
        return documentSecurityLevel;
    }


    /**
     * Sets the documentSecurityLevel value for this WsIncomingDocumentInfo.
     * 
     * @param documentSecurityLevel
     */
    public void setDocumentSecurityLevel(java.lang.String documentSecurityLevel) {
        this.documentSecurityLevel = documentSecurityLevel;
    }


    /**
     * Gets the incomingDateGregorian value for this WsIncomingDocumentInfo.
     * 
     * @return incomingDateGregorian
     */
    public java.lang.String getIncomingDateGregorian() {
        return incomingDateGregorian;
    }


    /**
     * Sets the incomingDateGregorian value for this WsIncomingDocumentInfo.
     * 
     * @param incomingDateGregorian
     */
    public void setIncomingDateGregorian(java.lang.String incomingDateGregorian) {
        this.incomingDateGregorian = incomingDateGregorian;
    }


    /**
     * Gets the incomingDateHijri value for this WsIncomingDocumentInfo.
     * 
     * @return incomingDateHijri
     */
    public java.lang.String getIncomingDateHijri() {
        return incomingDateHijri;
    }


    /**
     * Sets the incomingDateHijri value for this WsIncomingDocumentInfo.
     * 
     * @param incomingDateHijri
     */
    public void setIncomingDateHijri(java.lang.String incomingDateHijri) {
        this.incomingDateHijri = incomingDateHijri;
    }


    /**
     * Gets the incomingSideType value for this WsIncomingDocumentInfo.
     * 
     * @return incomingSideType
     */
    public java.lang.String getIncomingSideType() {
        return incomingSideType;
    }


    /**
     * Sets the incomingSideType value for this WsIncomingDocumentInfo.
     * 
     * @param incomingSideType
     */
    public void setIncomingSideType(java.lang.String incomingSideType) {
        this.incomingSideType = incomingSideType;
    }


    /**
     * Gets the ownerId value for this WsIncomingDocumentInfo.
     * 
     * @return ownerId
     */
    public java.lang.String getOwnerId() {
        return ownerId;
    }


    /**
     * Sets the ownerId value for this WsIncomingDocumentInfo.
     * 
     * @param ownerId
     */
    public void setOwnerId(java.lang.String ownerId) {
        this.ownerId = ownerId;
    }


    /**
     * Gets the ownerType value for this WsIncomingDocumentInfo.
     * 
     * @return ownerType
     */
    public int getOwnerType() {
        return ownerType;
    }


    /**
     * Sets the ownerType value for this WsIncomingDocumentInfo.
     * 
     * @param ownerType
     */
    public void setOwnerType(int ownerType) {
        this.ownerType = ownerType;
    }


    /**
     * Gets the recivedDocumentNumber value for this WsIncomingDocumentInfo.
     * 
     * @return recivedDocumentNumber
     */
    public java.lang.String getRecivedDocumentNumber() {
        return recivedDocumentNumber;
    }


    /**
     * Sets the recivedDocumentNumber value for this WsIncomingDocumentInfo.
     * 
     * @param recivedDocumentNumber
     */
    public void setRecivedDocumentNumber(java.lang.String recivedDocumentNumber) {
        this.recivedDocumentNumber = recivedDocumentNumber;
    }


    /**
     * Gets the relatedOwners value for this WsIncomingDocumentInfo.
     * 
     * @return relatedOwners
     */
    public es.ws.RelatedOwnerInfo[] getRelatedOwners() {
        return relatedOwners;
    }


    /**
     * Sets the relatedOwners value for this WsIncomingDocumentInfo.
     * 
     * @param relatedOwners
     */
    public void setRelatedOwners(es.ws.RelatedOwnerInfo[] relatedOwners) {
        this.relatedOwners = relatedOwners;
    }

    public es.ws.RelatedOwnerInfo getRelatedOwners(int i) {
        return this.relatedOwners[i];
    }

    public void setRelatedOwners(int i, es.ws.RelatedOwnerInfo _value) {
        this.relatedOwners[i] = _value;
    }


    /**
     * Gets the serviceType value for this WsIncomingDocumentInfo.
     * 
     * @return serviceType
     */
    public java.lang.String getServiceType() {
        return serviceType;
    }


    /**
     * Sets the serviceType value for this WsIncomingDocumentInfo.
     * 
     * @param serviceType
     */
    public void setServiceType(java.lang.String serviceType) {
        this.serviceType = serviceType;
    }


    /**
     * Gets the sideId value for this WsIncomingDocumentInfo.
     * 
     * @return sideId
     */
    public java.lang.String getSideId() {
        return sideId;
    }


    /**
     * Sets the sideId value for this WsIncomingDocumentInfo.
     * 
     * @param sideId
     */
    public void setSideId(java.lang.String sideId) {
        this.sideId = sideId;
    }


    /**
     * Gets the subject value for this WsIncomingDocumentInfo.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this WsIncomingDocumentInfo.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof WsIncomingDocumentInfo)) return false;
        WsIncomingDocumentInfo other = (WsIncomingDocumentInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.deliveryMode==null && other.getDeliveryMode()==null) || 
             (this.deliveryMode!=null &&
              this.deliveryMode.equals(other.getDeliveryMode()))) &&
            ((this.documentImportance==null && other.getDocumentImportance()==null) || 
             (this.documentImportance!=null &&
              this.documentImportance.equals(other.getDocumentImportance()))) &&
            ((this.documentSecurityLevel==null && other.getDocumentSecurityLevel()==null) || 
             (this.documentSecurityLevel!=null &&
              this.documentSecurityLevel.equals(other.getDocumentSecurityLevel()))) &&
            ((this.incomingDateGregorian==null && other.getIncomingDateGregorian()==null) || 
             (this.incomingDateGregorian!=null &&
              this.incomingDateGregorian.equals(other.getIncomingDateGregorian()))) &&
            ((this.incomingDateHijri==null && other.getIncomingDateHijri()==null) || 
             (this.incomingDateHijri!=null &&
              this.incomingDateHijri.equals(other.getIncomingDateHijri()))) &&
            ((this.incomingSideType==null && other.getIncomingSideType()==null) || 
             (this.incomingSideType!=null &&
              this.incomingSideType.equals(other.getIncomingSideType()))) &&
            ((this.ownerId==null && other.getOwnerId()==null) || 
             (this.ownerId!=null &&
              this.ownerId.equals(other.getOwnerId()))) &&
            this.ownerType == other.getOwnerType() &&
            ((this.recivedDocumentNumber==null && other.getRecivedDocumentNumber()==null) || 
             (this.recivedDocumentNumber!=null &&
              this.recivedDocumentNumber.equals(other.getRecivedDocumentNumber()))) &&
            ((this.relatedOwners==null && other.getRelatedOwners()==null) || 
             (this.relatedOwners!=null &&
              java.util.Arrays.equals(this.relatedOwners, other.getRelatedOwners()))) &&
            ((this.serviceType==null && other.getServiceType()==null) || 
             (this.serviceType!=null &&
              this.serviceType.equals(other.getServiceType()))) &&
            ((this.sideId==null && other.getSideId()==null) || 
             (this.sideId!=null &&
              this.sideId.equals(other.getSideId()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject())));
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
        if (getDeliveryMode() != null) {
            _hashCode += getDeliveryMode().hashCode();
        }
        if (getDocumentImportance() != null) {
            _hashCode += getDocumentImportance().hashCode();
        }
        if (getDocumentSecurityLevel() != null) {
            _hashCode += getDocumentSecurityLevel().hashCode();
        }
        if (getIncomingDateGregorian() != null) {
            _hashCode += getIncomingDateGregorian().hashCode();
        }
        if (getIncomingDateHijri() != null) {
            _hashCode += getIncomingDateHijri().hashCode();
        }
        if (getIncomingSideType() != null) {
            _hashCode += getIncomingSideType().hashCode();
        }
        if (getOwnerId() != null) {
            _hashCode += getOwnerId().hashCode();
        }
        _hashCode += getOwnerType();
        if (getRecivedDocumentNumber() != null) {
            _hashCode += getRecivedDocumentNumber().hashCode();
        }
        if (getRelatedOwners() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getRelatedOwners());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getRelatedOwners(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getServiceType() != null) {
            _hashCode += getServiceType().hashCode();
        }
        if (getSideId() != null) {
            _hashCode += getSideId().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(WsIncomingDocumentInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "wsIncomingDocumentInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("deliveryMode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "deliveryMode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentImportance");
        elemField.setXmlName(new javax.xml.namespace.QName("", "documentImportance"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentSecurityLevel");
        elemField.setXmlName(new javax.xml.namespace.QName("", "documentSecurityLevel"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingDateGregorian");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incomingDateGregorian"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingDateHijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incomingDateHijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingSideType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "incomingSideType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("ownerId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "ownerId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("ownerType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "ownerType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("recivedDocumentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "recivedDocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relatedOwners");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relatedOwners"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "relatedOwnerInfo"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setMaxOccursUnbounded(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("serviceType");
        elemField.setXmlName(new javax.xml.namespace.QName("", "serviceType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sideId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "sideId"));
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
