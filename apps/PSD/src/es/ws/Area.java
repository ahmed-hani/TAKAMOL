/**
 * Area.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Area  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String city_id;

    private java.lang.String code;

    private java.lang.String municipality_id;

    public Area() {
    }

    public Area(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String _code,
           int active,
           java.lang.String city_id,
           java.lang.String code,
           java.lang.String municipality_id) {
        super(
            id,
            name_ar,
            name_en,
            _code,
            active);
        this.city_id = city_id;
        this.code = code;
        this.municipality_id = municipality_id;
    }


    /**
     * Gets the city_id value for this Area.
     * 
     * @return city_id
     */
    public java.lang.String getCity_id() {
        return city_id;
    }


    /**
     * Sets the city_id value for this Area.
     * 
     * @param city_id
     */
    public void setCity_id(java.lang.String city_id) {
        this.city_id = city_id;
    }


    /**
     * Gets the code value for this Area.
     * 
     * @return code
     */
    public java.lang.String getCode() {
        return code;
    }


    /**
     * Sets the code value for this Area.
     * 
     * @param code
     */
    public void setCode(java.lang.String code) {
        this.code = code;
    }


    /**
     * Gets the municipality_id value for this Area.
     * 
     * @return municipality_id
     */
    public java.lang.String getMunicipality_id() {
        return municipality_id;
    }


    /**
     * Sets the municipality_id value for this Area.
     * 
     * @param municipality_id
     */
    public void setMunicipality_id(java.lang.String municipality_id) {
        this.municipality_id = municipality_id;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Area)) return false;
        Area other = (Area) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.city_id==null && other.getCity_id()==null) || 
             (this.city_id!=null &&
              this.city_id.equals(other.getCity_id()))) &&
            ((this.code==null && other.getCode()==null) || 
             (this.code!=null &&
              this.code.equals(other.getCode()))) &&
            ((this.municipality_id==null && other.getMunicipality_id()==null) || 
             (this.municipality_id!=null &&
              this.municipality_id.equals(other.getMunicipality_id())));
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
        if (getCity_id() != null) {
            _hashCode += getCity_id().hashCode();
        }
        if (getCode() != null) {
            _hashCode += getCode().hashCode();
        }
        if (getMunicipality_id() != null) {
            _hashCode += getMunicipality_id().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Area.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "area"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("city_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "city_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("code");
        elemField.setXmlName(new javax.xml.namespace.QName("", "code"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("municipality_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "municipality_id"));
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
