/**
 * SendOutboundOutboundRec.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class SendOutboundOutboundRec  implements java.io.Serializable {
    private es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecOutboundInfo outboundInfo;

    private es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecRoutingInfo routingInfo;

    private es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec[] attachmentRec;

    public SendOutboundOutboundRec() {
    }

    public SendOutboundOutboundRec(
           es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecOutboundInfo outboundInfo,
           es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecRoutingInfo routingInfo,
           es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec[] attachmentRec) {
           this.outboundInfo = outboundInfo;
           this.routingInfo = routingInfo;
           this.attachmentRec = attachmentRec;
    }


    /**
     * Gets the outboundInfo value for this SendOutboundOutboundRec.
     * 
     * @return outboundInfo
     */
    public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecOutboundInfo getOutboundInfo() {
        return outboundInfo;
    }


    /**
     * Sets the outboundInfo value for this SendOutboundOutboundRec.
     * 
     * @param outboundInfo
     */
    public void setOutboundInfo(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecOutboundInfo outboundInfo) {
        this.outboundInfo = outboundInfo;
    }


    /**
     * Gets the routingInfo value for this SendOutboundOutboundRec.
     * 
     * @return routingInfo
     */
    public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecRoutingInfo getRoutingInfo() {
        return routingInfo;
    }


    /**
     * Sets the routingInfo value for this SendOutboundOutboundRec.
     * 
     * @param routingInfo
     */
    public void setRoutingInfo(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecRoutingInfo routingInfo) {
        this.routingInfo = routingInfo;
    }


    /**
     * Gets the attachmentRec value for this SendOutboundOutboundRec.
     * 
     * @return attachmentRec
     */
    public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec[] getAttachmentRec() {
        return attachmentRec;
    }


    /**
     * Sets the attachmentRec value for this SendOutboundOutboundRec.
     * 
     * @param attachmentRec
     */
    public void setAttachmentRec(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec[] attachmentRec) {
        this.attachmentRec = attachmentRec;
    }

    public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec getAttachmentRec(int i) {
        return this.attachmentRec[i];
    }

    public void setAttachmentRec(int i, es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundOutboundRecAttachmentRec _value) {
        this.attachmentRec[i] = _value;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SendOutboundOutboundRec)) return false;
        SendOutboundOutboundRec other = (SendOutboundOutboundRec) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.outboundInfo==null && other.getOutboundInfo()==null) || 
             (this.outboundInfo!=null &&
              this.outboundInfo.equals(other.getOutboundInfo()))) &&
            ((this.routingInfo==null && other.getRoutingInfo()==null) || 
             (this.routingInfo!=null &&
              this.routingInfo.equals(other.getRoutingInfo()))) &&
            ((this.attachmentRec==null && other.getAttachmentRec()==null) || 
             (this.attachmentRec!=null &&
              java.util.Arrays.equals(this.attachmentRec, other.getAttachmentRec())));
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
        if (getOutboundInfo() != null) {
            _hashCode += getOutboundInfo().hashCode();
        }
        if (getRoutingInfo() != null) {
            _hashCode += getRoutingInfo().hashCode();
        }
        if (getAttachmentRec() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAttachmentRec());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAttachmentRec(), i);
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
        new org.apache.axis.description.TypeDesc(SendOutboundOutboundRec.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>SendOutbound>OutboundRec"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("outboundInfo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "OutboundInfo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>>SendOutbound>OutboundRec>OutboundInfo"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("routingInfo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "RoutingInfo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>>SendOutbound>OutboundRec>RoutingInfo"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentRec");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "AttachmentRec"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>>SendOutbound>OutboundRec>AttachmentRec"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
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
