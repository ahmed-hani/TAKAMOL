/**
 * StatusInquiryResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class StatusInquiryResponse  implements java.io.Serializable {
    private java.lang.String outboundDocumentNumber;

    private java.lang.String inboundDocumentNumber;

    private java.lang.String inboundCreationTimestamp;

    private java.lang.String status;

    private java.util.Calendar timestamp;

    private java.lang.String errorCode;

    private java.lang.String errorMessage;

    public StatusInquiryResponse() {
    }

    public StatusInquiryResponse(
           java.lang.String outboundDocumentNumber,
           java.lang.String inboundDocumentNumber,
           java.lang.String inboundCreationTimestamp,
           java.lang.String status,
           java.util.Calendar timestamp,
           java.lang.String errorCode,
           java.lang.String errorMessage) {
           this.outboundDocumentNumber = outboundDocumentNumber;
           this.inboundDocumentNumber = inboundDocumentNumber;
           this.inboundCreationTimestamp = inboundCreationTimestamp;
           this.status = status;
           this.timestamp = timestamp;
           this.errorCode = errorCode;
           this.errorMessage = errorMessage;
    }


    /**
     * Gets the outboundDocumentNumber value for this StatusInquiryResponse.
     * 
     * @return outboundDocumentNumber
     */
    public java.lang.String getOutboundDocumentNumber() {
        return outboundDocumentNumber;
    }


    /**
     * Sets the outboundDocumentNumber value for this StatusInquiryResponse.
     * 
     * @param outboundDocumentNumber
     */
    public void setOutboundDocumentNumber(java.lang.String outboundDocumentNumber) {
        this.outboundDocumentNumber = outboundDocumentNumber;
    }


    /**
     * Gets the inboundDocumentNumber value for this StatusInquiryResponse.
     * 
     * @return inboundDocumentNumber
     */
    public java.lang.String getInboundDocumentNumber() {
        return inboundDocumentNumber;
    }


    /**
     * Sets the inboundDocumentNumber value for this StatusInquiryResponse.
     * 
     * @param inboundDocumentNumber
     */
    public void setInboundDocumentNumber(java.lang.String inboundDocumentNumber) {
        this.inboundDocumentNumber = inboundDocumentNumber;
    }


    /**
     * Gets the inboundCreationTimestamp value for this StatusInquiryResponse.
     * 
     * @return inboundCreationTimestamp
     */
    public java.lang.String getInboundCreationTimestamp() {
        return inboundCreationTimestamp;
    }


    /**
     * Sets the inboundCreationTimestamp value for this StatusInquiryResponse.
     * 
     * @param inboundCreationTimestamp
     */
    public void setInboundCreationTimestamp(java.lang.String inboundCreationTimestamp) {
        this.inboundCreationTimestamp = inboundCreationTimestamp;
    }


    /**
     * Gets the status value for this StatusInquiryResponse.
     * 
     * @return status
     */
    public java.lang.String getStatus() {
        return status;
    }


    /**
     * Sets the status value for this StatusInquiryResponse.
     * 
     * @param status
     */
    public void setStatus(java.lang.String status) {
        this.status = status;
    }


    /**
     * Gets the timestamp value for this StatusInquiryResponse.
     * 
     * @return timestamp
     */
    public java.util.Calendar getTimestamp() {
        return timestamp;
    }


    /**
     * Sets the timestamp value for this StatusInquiryResponse.
     * 
     * @param timestamp
     */
    public void setTimestamp(java.util.Calendar timestamp) {
        this.timestamp = timestamp;
    }


    /**
     * Gets the errorCode value for this StatusInquiryResponse.
     * 
     * @return errorCode
     */
    public java.lang.String getErrorCode() {
        return errorCode;
    }


    /**
     * Sets the errorCode value for this StatusInquiryResponse.
     * 
     * @param errorCode
     */
    public void setErrorCode(java.lang.String errorCode) {
        this.errorCode = errorCode;
    }


    /**
     * Gets the errorMessage value for this StatusInquiryResponse.
     * 
     * @return errorMessage
     */
    public java.lang.String getErrorMessage() {
        return errorMessage;
    }


    /**
     * Sets the errorMessage value for this StatusInquiryResponse.
     * 
     * @param errorMessage
     */
    public void setErrorMessage(java.lang.String errorMessage) {
        this.errorMessage = errorMessage;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof StatusInquiryResponse)) return false;
        StatusInquiryResponse other = (StatusInquiryResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.outboundDocumentNumber==null && other.getOutboundDocumentNumber()==null) || 
             (this.outboundDocumentNumber!=null &&
              this.outboundDocumentNumber.equals(other.getOutboundDocumentNumber()))) &&
            ((this.inboundDocumentNumber==null && other.getInboundDocumentNumber()==null) || 
             (this.inboundDocumentNumber!=null &&
              this.inboundDocumentNumber.equals(other.getInboundDocumentNumber()))) &&
            ((this.inboundCreationTimestamp==null && other.getInboundCreationTimestamp()==null) || 
             (this.inboundCreationTimestamp!=null &&
              this.inboundCreationTimestamp.equals(other.getInboundCreationTimestamp()))) &&
            ((this.status==null && other.getStatus()==null) || 
             (this.status!=null &&
              this.status.equals(other.getStatus()))) &&
            ((this.timestamp==null && other.getTimestamp()==null) || 
             (this.timestamp!=null &&
              this.timestamp.equals(other.getTimestamp()))) &&
            ((this.errorCode==null && other.getErrorCode()==null) || 
             (this.errorCode!=null &&
              this.errorCode.equals(other.getErrorCode()))) &&
            ((this.errorMessage==null && other.getErrorMessage()==null) || 
             (this.errorMessage!=null &&
              this.errorMessage.equals(other.getErrorMessage())));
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
        if (getOutboundDocumentNumber() != null) {
            _hashCode += getOutboundDocumentNumber().hashCode();
        }
        if (getInboundDocumentNumber() != null) {
            _hashCode += getInboundDocumentNumber().hashCode();
        }
        if (getInboundCreationTimestamp() != null) {
            _hashCode += getInboundCreationTimestamp().hashCode();
        }
        if (getStatus() != null) {
            _hashCode += getStatus().hashCode();
        }
        if (getTimestamp() != null) {
            _hashCode += getTimestamp().hashCode();
        }
        if (getErrorCode() != null) {
            _hashCode += getErrorCode().hashCode();
        }
        if (getErrorMessage() != null) {
            _hashCode += getErrorMessage().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(StatusInquiryResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">StatusInquiryResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outboundDocumentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "OutboundDocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("inboundDocumentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "InboundDocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("inboundCreationTimestamp");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "InboundCreationTimestamp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("status");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "Status"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "MsgStatus_Enum"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("timestamp");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "Timestamp"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "dateTime"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("errorCode");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "ErrorCode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("errorMessage");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "ErrorMessage"));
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
