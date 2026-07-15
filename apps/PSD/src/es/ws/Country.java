/**
 * Country.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Country  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String natoinality_ar;

    private java.lang.String natoinality_en;

    private java.lang.String alfa2;

    private java.lang.String alfa3;

    private java.lang.String type;

    public Country() {
    }

    public Country(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String code,
           int active,
           java.lang.String natoinality_ar,
           java.lang.String natoinality_en,
           java.lang.String alfa2,
           java.lang.String alfa3,
           java.lang.String type) {
        super(
            id,
            name_ar,
            name_en,
            code,
            active);
        this.natoinality_ar = natoinality_ar;
        this.natoinality_en = natoinality_en;
        this.alfa2 = alfa2;
        this.alfa3 = alfa3;
        this.type = type;
    }


    /**
     * Gets the natoinality_ar value for this Country.
     * 
     * @return natoinality_ar
     */
    public java.lang.String getNatoinality_ar() {
        return natoinality_ar;
    }


    /**
     * Sets the natoinality_ar value for this Country.
     * 
     * @param natoinality_ar
     */
    public void setNatoinality_ar(java.lang.String natoinality_ar) {
        this.natoinality_ar = natoinality_ar;
    }


    /**
     * Gets the natoinality_en value for this Country.
     * 
     * @return natoinality_en
     */
    public java.lang.String getNatoinality_en() {
        return natoinality_en;
    }


    /**
     * Sets the natoinality_en value for this Country.
     * 
     * @param natoinality_en
     */
    public void setNatoinality_en(java.lang.String natoinality_en) {
        this.natoinality_en = natoinality_en;
    }


    /**
     * Gets the alfa2 value for this Country.
     * 
     * @return alfa2
     */
    public java.lang.String getAlfa2() {
        return alfa2;
    }


    /**
     * Sets the alfa2 value for this Country.
     * 
     * @param alfa2
     */
    public void setAlfa2(java.lang.String alfa2) {
        this.alfa2 = alfa2;
    }


    /**
     * Gets the alfa3 value for this Country.
     * 
     * @return alfa3
     */
    public java.lang.String getAlfa3() {
        return alfa3;
    }


    /**
     * Sets the alfa3 value for this Country.
     * 
     * @param alfa3
     */
    public void setAlfa3(java.lang.String alfa3) {
        this.alfa3 = alfa3;
    }


    /**
     * Gets the type value for this Country.
     * 
     * @return type
     */
    public java.lang.String getType() {
        return type;
    }


    /**
     * Sets the type value for this Country.
     * 
     * @param type
     */
    public void setType(java.lang.String type) {
        this.type = type;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Country)) return false;
        Country other = (Country) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.natoinality_ar==null && other.getNatoinality_ar()==null) || 
             (this.natoinality_ar!=null &&
              this.natoinality_ar.equals(other.getNatoinality_ar()))) &&
            ((this.natoinality_en==null && other.getNatoinality_en()==null) || 
             (this.natoinality_en!=null &&
              this.natoinality_en.equals(other.getNatoinality_en()))) &&
            ((this.alfa2==null && other.getAlfa2()==null) || 
             (this.alfa2!=null &&
              this.alfa2.equals(other.getAlfa2()))) &&
            ((this.alfa3==null && other.getAlfa3()==null) || 
             (this.alfa3!=null &&
              this.alfa3.equals(other.getAlfa3()))) &&
            ((this.type==null && other.getType()==null) || 
             (this.type!=null &&
              this.type.equals(other.getType())));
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
        if (getNatoinality_ar() != null) {
            _hashCode += getNatoinality_ar().hashCode();
        }
        if (getNatoinality_en() != null) {
            _hashCode += getNatoinality_en().hashCode();
        }
        if (getAlfa2() != null) {
            _hashCode += getAlfa2().hashCode();
        }
        if (getAlfa3() != null) {
            _hashCode += getAlfa3().hashCode();
        }
        if (getType() != null) {
            _hashCode += getType().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Country.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "country"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("natoinality_ar");
        elemField.setXmlName(new javax.xml.namespace.QName("", "natoinality_ar"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("natoinality_en");
        elemField.setXmlName(new javax.xml.namespace.QName("", "natoinality_en"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("alfa2");
        elemField.setXmlName(new javax.xml.namespace.QName("", "alfa2"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("alfa3");
        elemField.setXmlName(new javax.xml.namespace.QName("", "alfa3"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "type"));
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
