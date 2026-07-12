/**
 * StatusInquiry.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class StatusInquiry  implements java.io.Serializable {
    private java.lang.String from;

    private java.lang.String to;

    private java.lang.String outboundDocumentNumber;

    public StatusInquiry() {
    }

    public StatusInquiry(
           java.lang.String from,
           java.lang.String to,
           java.lang.String outboundDocumentNumber) {
           this.from = from;
           this.to = to;
           this.outboundDocumentNumber = outboundDocumentNumber;
    }


    /**
     * Gets the from value for this StatusInquiry.
     * 
     * @return from
     */
    public java.lang.String getFrom() {
        return from;
    }


    /**
     * Sets the from value for this StatusInquiry.
     * 
     * @param from
     */
    public void setFrom(java.lang.String from) {
        this.from = from;
    }


    /**
     * Gets the to value for this StatusInquiry.
     * 
     * @return to
     */
    public java.lang.String getTo() {
        return to;
    }


    /**
     * Sets the to value for this StatusInquiry.
     * 
     * @param to
     */
    public void setTo(java.lang.String to) {
        this.to = to;
    }


    /**
     * Gets the outboundDocumentNumber value for this StatusInquiry.
     * 
     * @return outboundDocumentNumber
     */
    public java.lang.String getOutboundDocumentNumber() {
        return outboundDocumentNumber;
    }


    /**
     * Sets the outboundDocumentNumber value for this StatusInquiry.
     * 
     * @param outboundDocumentNumber
     */
    public void setOutboundDocumentNumber(java.lang.String outboundDocumentNumber) {
        this.outboundDocumentNumber = outboundDocumentNumber;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof StatusInquiry)) return false;
        StatusInquiry other = (StatusInquiry) obj;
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
              this.outboundDocumentNumber.equals(other.getOutboundDocumentNumber())));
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
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(StatusInquiry.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">StatusInquiry"));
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
