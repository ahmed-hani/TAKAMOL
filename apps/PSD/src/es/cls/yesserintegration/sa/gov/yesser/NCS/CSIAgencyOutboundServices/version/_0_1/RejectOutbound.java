/**
 * RejectOutbound.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class RejectOutbound  implements java.io.Serializable {
    private java.lang.String from;

    private java.lang.String to;

    private java.lang.String outboundDocumentNumber;

    private String rejectionDate;

    private java.lang.String rejectionCode;

    private java.lang.String rejectionReason;

    public RejectOutbound() {
    }

    public RejectOutbound(
           java.lang.String from,
           java.lang.String to,
           java.lang.String outboundDocumentNumber,
           String rejectionDate,
           java.lang.String rejectionCode,
           java.lang.String rejectionReason) {
           this.from = from;
           this.to = to;
           this.outboundDocumentNumber = outboundDocumentNumber;
           this.rejectionDate = rejectionDate;
           this.rejectionCode = rejectionCode;
           this.rejectionReason = rejectionReason;
    }


    /**
     * Gets the from value for this RejectOutbound.
     * 
     * @return from
     */
    public java.lang.String getFrom() {
        return from;
    }


    /**
     * Sets the from value for this RejectOutbound.
     * 
     * @param from
     */
    public void setFrom(java.lang.String from) {
        this.from = from;
    }


    /**
     * Gets the to value for this RejectOutbound.
     * 
     * @return to
     */
    public java.lang.String getTo() {
        return to;
    }


    /**
     * Sets the to value for this RejectOutbound.
     * 
     * @param to
     */
    public void setTo(java.lang.String to) {
        this.to = to;
    }


    /**
     * Gets the outboundDocumentNumber value for this RejectOutbound.
     * 
     * @return outboundDocumentNumber
     */
    public java.lang.String getOutboundDocumentNumber() {
        return outboundDocumentNumber;
    }


    /**
     * Sets the outboundDocumentNumber value for this RejectOutbound.
     * 
     * @param outboundDocumentNumber
     */
    public void setOutboundDocumentNumber(java.lang.String outboundDocumentNumber) {
        this.outboundDocumentNumber = outboundDocumentNumber;
    }


    /**
     * Gets the rejectionDate value for this RejectOutbound.
     * 
     * @return rejectionDate
     */
    public String getRejectionDate() {
        return rejectionDate;
    }


    /**
     * Sets the rejectionDate value for this RejectOutbound.
     * 
     * @param rejectionDate
     */
    public void setRejectionDate(String rejectionDate) {
        this.rejectionDate = rejectionDate;
    }


    /**
     * Gets the rejectionCode value for this RejectOutbound.
     * 
     * @return rejectionCode
     */
    public java.lang.String getRejectionCode() {
        return rejectionCode;
    }


    /**
     * Sets the rejectionCode value for this RejectOutbound.
     * 
     * @param rejectionCode
     */
    public void setRejectionCode(java.lang.String rejectionCode) {
        this.rejectionCode = rejectionCode;
    }


    /**
     * Gets the rejectionReason value for this RejectOutbound.
     * 
     * @return rejectionReason
     */
    public java.lang.String getRejectionReason() {
        return rejectionReason;
    }


    /**
     * Sets the rejectionReason value for this RejectOutbound.
     * 
     * @param rejectionReason
     */
    public void setRejectionReason(java.lang.String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof RejectOutbound)) return false;
        RejectOutbound other = (RejectOutbound) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.from==null && other.getFrom()==null) || 
             (this.from!=null &&
              this.from.equals(other.getFrom()))) &&
            ((this.to==null && other.getTo()==null) || 
             (this.to!=null &&
              this.to.equals(other.getTo()))) &&
            ((this.outboundDocumentNumber==null && other.getOutboundDocumentNumber()==null) || 
             (this.outboundDocumentNumber!=null &&
              this.outboundDocumentNumber.equals(other.getOutboundDocumentNumber()))) &&
            ((this.rejectionDate==null && other.getRejectionDate()==null) || 
             (this.rejectionDate!=null &&
              this.rejectionDate.equals(other.getRejectionDate()))) &&
            ((this.rejectionCode==null && other.getRejectionCode()==null) || 
             (this.rejectionCode!=null &&
              this.rejectionCode.equals(other.getRejectionCode()))) &&
            ((this.rejectionReason==null && other.getRejectionReason()==null) || 
             (this.rejectionReason!=null &&
              this.rejectionReason.equals(other.getRejectionReason())));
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
        if (getFrom() != null) {
            _hashCode += getFrom().hashCode();
        }
        if (getTo() != null) {
            _hashCode += getTo().hashCode();
        }
        if (getOutboundDocumentNumber() != null) {
            _hashCode += getOutboundDocumentNumber().hashCode();
        }
        if (getRejectionDate() != null) {
            _hashCode += getRejectionDate().hashCode();
        }
        if (getRejectionCode() != null) {
            _hashCode += getRejectionCode().hashCode();
        }
        if (getRejectionReason() != null) {
            _hashCode += getRejectionReason().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(RejectOutbound.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">RejectOutbound"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("from");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "From"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "Id_Structure"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("to");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "To"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "Id_Structure"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outboundDocumentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "OutboundDocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("rejectionDate");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "RejectionDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "dateTime"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("rejectionCode");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "RejectionCode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("rejectionReason");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "RejectionReason"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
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
