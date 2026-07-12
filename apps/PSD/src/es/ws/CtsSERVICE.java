/**
 * CtsSERVICE.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class CtsSERVICE  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String departmentOwner;

    public CtsSERVICE() {
    }

    public CtsSERVICE(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String code,
           int active,
           java.lang.String departmentOwner) {
        super(
            id,
            name_ar,
            name_en,
            code,
            active);
        this.departmentOwner = departmentOwner;
    }


    /**
     * Gets the departmentOwner value for this CtsSERVICE.
     * 
     * @return departmentOwner
     */
    public java.lang.String getDepartmentOwner() {
        return departmentOwner;
    }


    /**
     * Sets the departmentOwner value for this CtsSERVICE.
     * 
     * @param departmentOwner
     */
    public void setDepartmentOwner(java.lang.String departmentOwner) {
        this.departmentOwner = departmentOwner;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof CtsSERVICE)) return false;
        CtsSERVICE other = (CtsSERVICE) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.departmentOwner==null && other.getDepartmentOwner()==null) || 
             (this.departmentOwner!=null &&
              this.departmentOwner.equals(other.getDepartmentOwner())));
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = super.hashCode();
        if (getDepartmentOwner() != null) {
            _hashCode += getDepartmentOwner().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(CtsSERVICE.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "ctsSERVICE"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("departmentOwner");
        elemField.setXmlName(new javax.xml.namespace.QName("", "departmentOwner"));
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
