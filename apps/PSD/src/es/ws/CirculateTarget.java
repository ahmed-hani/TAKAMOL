/**
 * CirculateTarget.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class CirculateTarget  implements java.io.Serializable {
    private java.lang.String target_type;

    private java.lang.String target_email;

    private java.lang.String is_active;

    public CirculateTarget() {
    }

    public CirculateTarget(
           java.lang.String target_type,
           java.lang.String target_email,
           java.lang.String is_active) {
           this.target_type = target_type;
           this.target_email = target_email;
           this.is_active = is_active;
    }


    /**
     * Gets the target_type value for this CirculateTarget.
     * 
     * @return target_type
     */
    public java.lang.String getTarget_type() {
        return target_type;
    }


    /**
     * Sets the target_type value for this CirculateTarget.
     * 
     * @param target_type
     */
    public void setTarget_type(java.lang.String target_type) {
        this.target_type = target_type;
    }


    /**
     * Gets the target_email value for this CirculateTarget.
     * 
     * @return target_email
     */
    public java.lang.String getTarget_email() {
        return target_email;
    }


    /**
     * Sets the target_email value for this CirculateTarget.
     * 
     * @param target_email
     */
    public void setTarget_email(java.lang.String target_email) {
        this.target_email = target_email;
    }


    /**
     * Gets the is_active value for this CirculateTarget.
     * 
     * @return is_active
     */
    public java.lang.String getIs_active() {
        return is_active;
    }


    /**
     * Sets the is_active value for this CirculateTarget.
     * 
     * @param is_active
     */
    public void setIs_active(java.lang.String is_active) {
        this.is_active = is_active;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof CirculateTarget)) return false;
        CirculateTarget other = (CirculateTarget) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.target_type==null && other.getTarget_type()==null) || 
             (this.target_type!=null &&
              this.target_type.equals(other.getTarget_type()))) &&
            ((this.target_email==null && other.getTarget_email()==null) || 
             (this.target_email!=null &&
              this.target_email.equals(other.getTarget_email()))) &&
            ((this.is_active==null && other.getIs_active()==null) || 
             (this.is_active!=null &&
              this.is_active.equals(other.getIs_active())));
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
        if (getTarget_type() != null) {
            _hashCode += getTarget_type().hashCode();
        }
        if (getTarget_email() != null) {
            _hashCode += getTarget_email().hashCode();
        }
        if (getIs_active() != null) {
            _hashCode += getIs_active().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(CirculateTarget.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "circulateTarget"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("target_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "target_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("target_email");
        elemField.setXmlName(new javax.xml.namespace.QName("", "target_email"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("is_active");
        elemField.setXmlName(new javax.xml.namespace.QName("", "is_active"));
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
