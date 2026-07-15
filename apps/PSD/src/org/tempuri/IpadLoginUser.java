/**
 * IpadLoginUser.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class IpadLoginUser  implements java.io.Serializable {
    private java.lang.String systemUserName;

    private java.lang.String systemPassword;

    private java.lang.String loginUserName;

    private java.lang.String loginUPassword;

    public IpadLoginUser() {
    }

    public IpadLoginUser(
           java.lang.String systemUserName,
           java.lang.String systemPassword,
           java.lang.String loginUserName,
           java.lang.String loginUPassword) {
           this.systemUserName = systemUserName;
           this.systemPassword = systemPassword;
           this.loginUserName = loginUserName;
           this.loginUPassword = loginUPassword;
    }


    /**
     * Gets the systemUserName value for this IpadLoginUser.
     * 
     * @return systemUserName
     */
    public java.lang.String getSystemUserName() {
        return systemUserName;
    }


    /**
     * Sets the systemUserName value for this IpadLoginUser.
     * 
     * @param systemUserName
     */
    public void setSystemUserName(java.lang.String systemUserName) {
        this.systemUserName = systemUserName;
    }


    /**
     * Gets the systemPassword value for this IpadLoginUser.
     * 
     * @return systemPassword
     */
    public java.lang.String getSystemPassword() {
        return systemPassword;
    }


    /**
     * Sets the systemPassword value for this IpadLoginUser.
     * 
     * @param systemPassword
     */
    public void setSystemPassword(java.lang.String systemPassword) {
        this.systemPassword = systemPassword;
    }


    /**
     * Gets the loginUserName value for this IpadLoginUser.
     * 
     * @return loginUserName
     */
    public java.lang.String getLoginUserName() {
        return loginUserName;
    }


    /**
     * Sets the loginUserName value for this IpadLoginUser.
     * 
     * @param loginUserName
     */
    public void setLoginUserName(java.lang.String loginUserName) {
        this.loginUserName = loginUserName;
    }


    /**
     * Gets the loginUPassword value for this IpadLoginUser.
     * 
     * @return loginUPassword
     */
    public java.lang.String getLoginUPassword() {
        return loginUPassword;
    }


    /**
     * Sets the loginUPassword value for this IpadLoginUser.
     * 
     * @param loginUPassword
     */
    public void setLoginUPassword(java.lang.String loginUPassword) {
        this.loginUPassword = loginUPassword;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IpadLoginUser)) return false;
        IpadLoginUser other = (IpadLoginUser) obj;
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
            ((this.loginUserName==null && other.getLoginUserName()==null) || 
             (this.loginUserName!=null &&
              this.loginUserName.equals(other.getLoginUserName()))) &&
            ((this.loginUPassword==null && other.getLoginUPassword()==null) || 
             (this.loginUPassword!=null &&
              this.loginUPassword.equals(other.getLoginUPassword())));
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
        if (getLoginUserName() != null) {
            _hashCode += getLoginUserName().hashCode();
        }
        if (getLoginUPassword() != null) {
            _hashCode += getLoginUPassword().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IpadLoginUser.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">IpadLoginUser"));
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
        elemField.setFieldName("loginUserName");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "LoginUserName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("loginUPassword");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "LoginUPassword"));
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
