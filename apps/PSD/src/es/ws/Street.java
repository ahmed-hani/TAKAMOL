/**
 * Street.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Street  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String district_id;

    private java.lang.String street_importance;

    public Street() {
    }

    public Street(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String code,
           int active,
           java.lang.String district_id,
           java.lang.String street_importance) {
        super(
            id,
            name_ar,
            name_en,
            code,
            active);
        this.district_id = district_id;
        this.street_importance = street_importance;
    }


    /**
     * Gets the district_id value for this Street.
     * 
     * @return district_id
     */
    public java.lang.String getDistrict_id() {
        return district_id;
    }


    /**
     * Sets the district_id value for this Street.
     * 
     * @param district_id
     */
    public void setDistrict_id(java.lang.String district_id) {
        this.district_id = district_id;
    }


    /**
     * Gets the street_importance value for this Street.
     * 
     * @return street_importance
     */
    public java.lang.String getStreet_importance() {
        return street_importance;
    }


    /**
     * Sets the street_importance value for this Street.
     * 
     * @param street_importance
     */
    public void setStreet_importance(java.lang.String street_importance) {
        this.street_importance = street_importance;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Street)) return false;
        Street other = (Street) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.district_id==null && other.getDistrict_id()==null) || 
             (this.district_id!=null &&
              this.district_id.equals(other.getDistrict_id()))) &&
            ((this.street_importance==null && other.getStreet_importance()==null) || 
             (this.street_importance!=null &&
              this.street_importance.equals(other.getStreet_importance())));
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
        if (getDistrict_id() != null) {
            _hashCode += getDistrict_id().hashCode();
        }
        if (getStreet_importance() != null) {
            _hashCode += getStreet_importance().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Street.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "street"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("district_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "district_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("street_importance");
        elemField.setXmlName(new javax.xml.namespace.QName("", "street_importance"));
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
