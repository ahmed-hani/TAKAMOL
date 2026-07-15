/**
 * SendOutbound.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class SendOutbound  implements java.io.Serializable {
    private es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRec outboundRec;

    public SendOutbound() {
    }

    public SendOutbound(
           es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRec outboundRec) {
           this.outboundRec = outboundRec;
    }


    /**
     * Gets the outboundRec value for this SendOutbound.
     * 
     * @return outboundRec
     */
    public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRec getOutboundRec() {
        return outboundRec;
    }


    /**
     * Sets the outboundRec value for this SendOutbound.
     * 
     * @param outboundRec
     */
    public void setOutboundRec(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRec outboundRec) {
        this.outboundRec = outboundRec;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SendOutbound)) return false;
        SendOutbound other = (SendOutbound) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.outboundRec==null && other.getOutboundRec()==null) || 
             (this.outboundRec!=null &&
              this.outboundRec.equals(other.getOutboundRec())));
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
        if (getOutboundRec() != null) {
            _hashCode += getOutboundRec().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SendOutbound.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">SendOutbound"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outboundRec");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "OutboundRec"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>SendOutbound>OutboundRec"));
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
