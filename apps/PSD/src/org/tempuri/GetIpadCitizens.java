/**
 * GetIpadCitizens.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetIpadCitizens  implements java.io.Serializable {
    private java.lang.String systemUserName;

    private java.lang.String systemPassword;

    private java.lang.String name;

    private java.lang.String identityNumber;

    public GetIpadCitizens() {
    }

    public GetIpadCitizens(
           java.lang.String systemUserName,
           java.lang.String systemPassword,
           java.lang.String name,
           java.lang.String identityNumber) {
           this.systemUserName = systemUserName;
           this.systemPassword = systemPassword;
           this.name = name;
           this.identityNumber = identityNumber;
    }


    /**
     * Gets the systemUserName value for this GetIpadCitizens.
     * 
     * @return systemUserName
     */
    public java.lang.String getSystemUserName() {
        return systemUserName;
    }


    /**
     * Sets the systemUserName value for this GetIpadCitizens.
     * 
     * @param systemUserName
     */
    public void setSystemUserName(java.lang.String systemUserName) {
        this.systemUserName = systemUserName;
    }


    /**
     * Gets the systemPassword value for this GetIpadCitizens.
     * 
     * @return systemPassword
     */
    public java.lang.String getSystemPassword() {
        return systemPassword;
    }


    /**
     * Sets the systemPassword value for this GetIpadCitizens.
     * 
     * @param systemPassword
     */
    public void setSystemPassword(java.lang.String systemPassword) {
        this.systemPassword = systemPassword;
    }


    /**
     * Gets the name value for this GetIpadCitizens.
     * 
     * @return name
     */
    public java.lang.String getName() {
        return name;
    }


    /**
     * Sets the name value for this GetIpadCitizens.
     * 
     * @param name
     */
    public void setName(java.lang.String name) {
        this.name = name;
    }


    /**
     * Gets the identityNumber value for this GetIpadCitizens.
     * 
     * @return identityNumber
     */
    public java.lang.String getIdentityNumber() {
        return identityNumber;
    }


    /**
     * Sets the identityNumber value for this GetIpadCitizens.
     * 
     * @param identityNumber
     */
    public void setIdentityNumber(java.lang.String identityNumber) {
        this.identityNumber = identityNumber;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetIpadCitizens)) return false;
        GetIpadCitizens other = (GetIpadCitizens) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.systemUserName==null && other.getSystemUserName()==null) || 
             (this.systemUserName!=null &&
              this.systemUserName.equals(other.getSystemUserName()))) &&
            ((this.systemPassword==null && other.getSystemPassword()==null) || 
             (this.systemPassword!=null &&
              this.systemPassword.equals(other.getSystemPassword()))) &&
            ((this.name==null && other.getName()==null) || 
             (this.name!=null &&
              this.name.equals(other.getName()))) &&
            ((this.identityNumber==null && other.getIdentityNumber()==null) || 
             (this.identityNumber!=null &&
              this.identityNumber.equals(other.getIdentityNumber())));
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
        if (getSystemUserName() != null) {
            _hashCode += getSystemUserName().hashCode();
        }
        if (getSystemPassword() != null) {
            _hashCode += getSystemPassword().hashCode();
        }
        if (getName() != null) {
            _hashCode += getName().hashCode();
        }
        if (getIdentityNumber() != null) {
            _hashCode += getIdentityNumber().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetIpadCitizens.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetIpadCitizens"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("systemUserName");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "SystemUserName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("systemPassword");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "SystemPassword"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("name");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identityNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "identityNumber"));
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
