/**
 * SendOutboundOutboundRecAttachmentRec.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class SendOutboundOutboundRecAttachmentRec  implements java.io.Serializable {
    private java.lang.String attachmentId;

    private byte[] attachmentBase64;

    private java.lang.String remarks;

    private java.lang.String attachementType;

    private java.lang.String attachmentContentType;

    private java.lang.String attachmentFileName;

    private java.lang.String attachementURL;

    private boolean isObject;

    private byte[] attachmentBarcode;

    private java.lang.String contentClassification;

    public SendOutboundOutboundRecAttachmentRec() {
    }

    public SendOutboundOutboundRecAttachmentRec(
           java.lang.String attachmentId,
           byte[] attachmentBase64,
           java.lang.String remarks,
           java.lang.String attachementType,
           java.lang.String attachmentContentType,
           java.lang.String attachmentFileName,
           java.lang.String attachementURL,
           boolean isObject,
           byte[] attachmentBarcode,
           java.lang.String contentClassification) {
           this.attachmentId = attachmentId;
           this.attachmentBase64 = attachmentBase64;
           this.remarks = remarks;
           this.attachementType = attachementType;
           this.attachmentContentType = attachmentContentType;
           this.attachmentFileName = attachmentFileName;
           this.attachementURL = attachementURL;
           this.isObject = isObject;
           this.attachmentBarcode = attachmentBarcode;
           this.contentClassification = contentClassification;
    }


    /**
     * Gets the attachmentId value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachmentId
     */
    public java.lang.String getAttachmentId() {
        return attachmentId;
    }


    /**
     * Sets the attachmentId value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachmentId
     */
    public void setAttachmentId(java.lang.String attachmentId) {
        this.attachmentId = attachmentId;
    }


    /**
     * Gets the attachmentBase64 value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachmentBase64
     */
    public byte[] getAttachmentBase64() {
        return attachmentBase64;
    }


    /**
     * Sets the attachmentBase64 value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachmentBase64
     */
    public void setAttachmentBase64(byte[] attachmentBase64) {
        this.attachmentBase64 = attachmentBase64;
    }


    /**
     * Gets the remarks value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return remarks
     */
    public java.lang.String getRemarks() {
        return remarks;
    }


    /**
     * Sets the remarks value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param remarks
     */
    public void setRemarks(java.lang.String remarks) {
        this.remarks = remarks;
    }


    /**
     * Gets the attachementType value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachementType
     */
    public java.lang.String getAttachementType() {
        return attachementType;
    }


    /**
     * Sets the attachementType value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachementType
     */
    public void setAttachementType(java.lang.String attachementType) {
        this.attachementType = attachementType;
    }


    /**
     * Gets the attachmentContentType value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachmentContentType
     */
    public java.lang.String getAttachmentContentType() {
        return attachmentContentType;
    }


    /**
     * Sets the attachmentContentType value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachmentContentType
     */
    public void setAttachmentContentType(java.lang.String attachmentContentType) {
        this.attachmentContentType = attachmentContentType;
    }


    /**
     * Gets the attachmentFileName value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachmentFileName
     */
    public java.lang.String getAttachmentFileName() {
        return attachmentFileName;
    }


    /**
     * Sets the attachmentFileName value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachmentFileName
     */
    public void setAttachmentFileName(java.lang.String attachmentFileName) {
        this.attachmentFileName = attachmentFileName;
    }


    /**
     * Gets the attachementURL value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachementURL
     */
    public java.lang.String getAttachementURL() {
        return attachementURL;
    }


    /**
     * Sets the attachementURL value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachementURL
     */
    public void setAttachementURL(java.lang.String attachementURL) {
        this.attachementURL = attachementURL;
    }


    /**
     * Gets the isObject value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return isObject
     */
    public boolean isIsObject() {
        return isObject;
    }


    /**
     * Sets the isObject value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param isObject
     */
    public void setIsObject(boolean isObject) {
        this.isObject = isObject;
    }


    /**
     * Gets the attachmentBarcode value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return attachmentBarcode
     */
    public byte[] getAttachmentBarcode() {
        return attachmentBarcode;
    }


    /**
     * Sets the attachmentBarcode value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param attachmentBarcode
     */
    public void setAttachmentBarcode(byte[] attachmentBarcode) {
        this.attachmentBarcode = attachmentBarcode;
    }


    /**
     * Gets the contentClassification value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @return contentClassification
     */
    public java.lang.String getContentClassification() {
        return contentClassification;
    }


    /**
     * Sets the contentClassification value for this SendOutboundOutboundRecAttachmentRec.
     * 
     * @param contentClassification
     */
    public void setContentClassification(java.lang.String contentClassification) {
        this.contentClassification = contentClassification;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SendOutboundOutboundRecAttachmentRec)) return false;
        SendOutboundOutboundRecAttachmentRec other = (SendOutboundOutboundRecAttachmentRec) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.attachmentId==null && other.getAttachmentId()==null) || 
             (this.attachmentId!=null &&
              this.attachmentId.equals(other.getAttachmentId()))) &&
            ((this.attachmentBase64==null && other.getAttachmentBase64()==null) || 
             (this.attachmentBase64!=null &&
              java.util.Arrays.equals(this.attachmentBase64, other.getAttachmentBase64()))) &&
            ((this.remarks==null && other.getRemarks()==null) || 
             (this.remarks!=null &&
              this.remarks.equals(other.getRemarks()))) &&
            ((this.attachementType==null && other.getAttachementType()==null) || 
             (this.attachementType!=null &&
              this.attachementType.equals(other.getAttachementType()))) &&
            ((this.attachmentContentType==null && other.getAttachmentContentType()==null) || 
             (this.attachmentContentType!=null &&
              this.attachmentContentType.equals(other.getAttachmentContentType()))) &&
            ((this.attachmentFileName==null && other.getAttachmentFileName()==null) || 
             (this.attachmentFileName!=null &&
              this.attachmentFileName.equals(other.getAttachmentFileName()))) &&
            ((this.attachementURL==null && other.getAttachementURL()==null) || 
             (this.attachementURL!=null &&
              this.attachementURL.equals(other.getAttachementURL()))) &&
            this.isObject == other.isIsObject() &&
            ((this.attachmentBarcode==null && other.getAttachmentBarcode()==null) || 
             (this.attachmentBarcode!=null &&
              java.util.Arrays.equals(this.attachmentBarcode, other.getAttachmentBarcode()))) &&
            ((this.contentClassification==null && other.getContentClassification()==null) || 
             (this.contentClassification!=null &&
              this.contentClassification.equals(other.getContentClassification())));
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
        if (getAttachmentId() != null) {
            _hashCode += getAttachmentId().hashCode();
        }
        if (getAttachmentBase64() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAttachmentBase64());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAttachmentBase64(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getRemarks() != null) {
            _hashCode += getRemarks().hashCode();
        }
        if (getAttachementType() != null) {
            _hashCode += getAttachementType().hashCode();
        }
        if (getAttachmentContentType() != null) {
            _hashCode += getAttachmentContentType().hashCode();
        }
        if (getAttachmentFileName() != null) {
            _hashCode += getAttachmentFileName().hashCode();
        }
        if (getAttachementURL() != null) {
            _hashCode += getAttachementURL().hashCode();
        }
        _hashCode += (isIsObject() ? Boolean.TRUE : Boolean.FALSE).hashCode();
        if (getAttachmentBarcode() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAttachmentBarcode());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAttachmentBarcode(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getContentClassification() != null) {
            _hashCode += getContentClassification().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SendOutboundOutboundRecAttachmentRec.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>>SendOutbound>OutboundRec>AttachmentRec"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentId");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachmentId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentBase64");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachmentBase64"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "base64Binary"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("remarks");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "Remarks"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachementType");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachementType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "AttachementType_Enum"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentContentType");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachmentContentType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "AttachementContent_Enum"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentFileName");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachmentFileName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachementURL");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachementURL"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("isObject");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "IsObject"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentBarcode");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachmentBarcode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "base64Binary"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contentClassification");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "ContentClassification"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "ContentClassification_Enum"));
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
