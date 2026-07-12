/**
 * SendOutboundOutboundRecRoutingInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class SendOutboundOutboundRecRoutingInfo  implements java.io.Serializable {
    private java.lang.String from;

    private java.lang.String to;

    private java.lang.String secrecyLevel;

    private java.lang.String priority;

    private java.lang.String deliveryType;

    private java.lang.String senderType;

    public SendOutboundOutboundRecRoutingInfo() {
    }

    public SendOutboundOutboundRecRoutingInfo(
           java.lang.String from,
           java.lang.String to,
           java.lang.String secrecyLevel,
           java.lang.String priority,
           java.lang.String deliveryType,
           java.lang.String senderType) {
           this.from = from;
           this.to = to;
           this.secrecyLevel = secrecyLevel;
           this.priority = priority;
           this.deliveryType = deliveryType;
           this.senderType = senderType;
    }


    /**
     * Gets the from value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @return from
     */
    public java.lang.String getFrom() {
        return from;
    }


    /**
     * Sets the from value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @param from
     */
    public void setFrom(java.lang.String from) {
        this.from = from;
    }


    /**
     * Gets the to value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @return to
     */
    public java.lang.String getTo() {
        return to;
    }


    /**
     * Sets the to value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @param to
     */
    public void setTo(java.lang.String to) {
        this.to = to;
    }


    /**
     * Gets the secrecyLevel value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @return secrecyLevel
     */
    public java.lang.String getSecrecyLevel() {
        return secrecyLevel;
    }


    /**
     * Sets the secrecyLevel value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @param secrecyLevel
     */
    public void setSecrecyLevel(java.lang.String secrecyLevel) {
        this.secrecyLevel = secrecyLevel;
    }


    /**
     * Gets the priority value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @return priority
     */
    public java.lang.String getPriority() {
        return priority;
    }


    /**
     * Sets the priority value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @param priority
     */
    public void setPriority(java.lang.String priority) {
        this.priority = priority;
    }


    /**
     * Gets the deliveryType value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @return deliveryType
     */
    public java.lang.String getDeliveryType() {
        return deliveryType;
    }


    /**
     * Sets the deliveryType value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @param deliveryType
     */
    public void setDeliveryType(java.lang.String deliveryType) {
        this.deliveryType = deliveryType;
    }


    /**
     * Gets the senderType value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @return senderType
     */
    public java.lang.String getSenderType() {
        return senderType;
    }


    /**
     * Sets the senderType value for this SendOutboundOutboundRecRoutingInfo.
     * 
     * @param senderType
     */
    public void setSenderType(java.lang.String senderType) {
        this.senderType = senderType;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SendOutboundOutboundRecRoutingInfo)) return false;
        SendOutboundOutboundRecRoutingInfo other = (SendOutboundOutboundRecRoutingInfo) obj;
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
            ((this.secrecyLevel==null && other.getSecrecyLevel()==null) || 
             (this.secrecyLevel!=null &&
              this.secrecyLevel.equals(other.getSecrecyLevel()))) &&
            ((this.priority==null && other.getPriority()==null) || 
             (this.priority!=null &&
              this.priority.equals(other.getPriority()))) &&
            ((this.deliveryType==null && other.getDeliveryType()==null) || 
             (this.deliveryType!=null &&
              this.deliveryType.equals(other.getDeliveryType()))) &&
            ((this.senderType==null && other.getSenderType()==null) || 
             (this.senderType!=null &&
              this.senderType.equals(other.getSenderType())));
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
        if (getSecrecyLevel() != null) {
            _hashCode += getSecrecyLevel().hashCode();
        }
        if (getPriority() != null) {
            _hashCode += getPriority().hashCode();
        }
        if (getDeliveryType() != null) {
            _hashCode += getDeliveryType().hashCode();
        }
        if (getSenderType() != null) {
            _hashCode += getSenderType().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SendOutboundOutboundRecRoutingInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>>SendOutbound>OutboundRec>RoutingInfo"));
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
        elemField.setFieldName("secrecyLevel");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "SecrecyLevel"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "MsgSecrecy_Enum"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("priority");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "Priority"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "MsgPriority_Enum"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("deliveryType");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "DeliveryType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "OutboundDelivery_Enum"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("senderType");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "SenderType"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://yefi.gov.sa/CSIHUBDataTypes/xml/schemas/version1.0", "OutboundSender_Enum"));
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
