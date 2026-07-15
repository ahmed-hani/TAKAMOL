/**
 * IpadReplyDocumentWithAnnotations.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class IpadReplyDocumentWithAnnotations  implements java.io.Serializable {
    private java.lang.String systemUserName;

    private java.lang.String systemPassword;

    private java.lang.String loginUserName;

    private java.lang.String jsonIpadDocument;

    private java.lang.String jsonAttachments;

    private java.lang.String jsonAnnotationAttachments;

    public IpadReplyDocumentWithAnnotations() {
    }

    public IpadReplyDocumentWithAnnotations(
           java.lang.String systemUserName,
           java.lang.String systemPassword,
           java.lang.String loginUserName,
           java.lang.String jsonIpadDocument,
           java.lang.String jsonAttachments,
           java.lang.String jsonAnnotationAttachments) {
           this.systemUserName = systemUserName;
           this.systemPassword = systemPassword;
           this.loginUserName = loginUserName;
           this.jsonIpadDocument = jsonIpadDocument;
           this.jsonAttachments = jsonAttachments;
           this.jsonAnnotationAttachments = jsonAnnotationAttachments;
    }


    /**
     * Gets the systemUserName value for this IpadReplyDocumentWithAnnotations.
     * 
     * @return systemUserName
     */
    public java.lang.String getSystemUserName() {
        return systemUserName;
    }


    /**
     * Sets the systemUserName value for this IpadReplyDocumentWithAnnotations.
     * 
     * @param systemUserName
     */
    public void setSystemUserName(java.lang.String systemUserName) {
        this.systemUserName = systemUserName;
    }


    /**
     * Gets the systemPassword value for this IpadReplyDocumentWithAnnotations.
     * 
     * @return systemPassword
     */
    public java.lang.String getSystemPassword() {
        return systemPassword;
    }


    /**
     * Sets the systemPassword value for this IpadReplyDocumentWithAnnotations.
     * 
     * @param systemPassword
     */
    public void setSystemPassword(java.lang.String systemPassword) {
        this.systemPassword = systemPassword;
    }


    /**
     * Gets the loginUserName value for this IpadReplyDocumentWithAnnotations.
     * 
     * @return loginUserName
     */
    public java.lang.String getLoginUserName() {
        return loginUserName;
    }


    /**
     * Sets the loginUserName value for this IpadReplyDocumentWithAnnotations.
     * 
     * @param loginUserName
     */
    public void setLoginUserName(java.lang.String loginUserName) {
        this.loginUserName = loginUserName;
    }


    /**
     * Gets the jsonIpadDocument value for this IpadReplyDocumentWithAnnotations.
     * 
     * @return jsonIpadDocument
     */
    public java.lang.String getJsonIpadDocument() {
        return jsonIpadDocument;
    }


    /**
     * Sets the jsonIpadDocument value for this IpadReplyDocumentWithAnnotations.
     * 
     * @param jsonIpadDocument
     */
    public void setJsonIpadDocument(java.lang.String jsonIpadDocument) {
        this.jsonIpadDocument = jsonIpadDocument;
    }


    /**
     * Gets the jsonAttachments value for this IpadReplyDocumentWithAnnotations.
     * 
     * @return jsonAttachments
     */
    public java.lang.String getJsonAttachments() {
        return jsonAttachments;
    }


    /**
     * Sets the jsonAttachments value for this IpadReplyDocumentWithAnnotations.
     * 
     * @param jsonAttachments
     */
    public void setJsonAttachments(java.lang.String jsonAttachments) {
        this.jsonAttachments = jsonAttachments;
    }


    /**
     * Gets the jsonAnnotationAttachments value for this IpadReplyDocumentWithAnnotations.
     * 
     * @return jsonAnnotationAttachments
     */
    public java.lang.String getJsonAnnotationAttachments() {
        return jsonAnnotationAttachments;
    }


    /**
     * Sets the jsonAnnotationAttachments value for this IpadReplyDocumentWithAnnotations.
     * 
     * @param jsonAnnotationAttachments
     */
    public void setJsonAnnotationAttachments(java.lang.String jsonAnnotationAttachments) {
        this.jsonAnnotationAttachments = jsonAnnotationAttachments;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IpadReplyDocumentWithAnnotations)) return false;
        IpadReplyDocumentWithAnnotations other = (IpadReplyDocumentWithAnnotations) obj;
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
            ((this.jsonIpadDocument==null && other.getJsonIpadDocument()==null) || 
             (this.jsonIpadDocument!=null &&
              this.jsonIpadDocument.equals(other.getJsonIpadDocument()))) &&
            ((this.jsonAttachments==null && other.getJsonAttachments()==null) || 
             (this.jsonAttachments!=null &&
              this.jsonAttachments.equals(other.getJsonAttachments()))) &&
            ((this.jsonAnnotationAttachments==null && other.getJsonAnnotationAttachments()==null) || 
             (this.jsonAnnotationAttachments!=null &&
              this.jsonAnnotationAttachments.equals(other.getJsonAnnotationAttachments())));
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
        if (getJsonIpadDocument() != null) {
            _hashCode += getJsonIpadDocument().hashCode();
        }
        if (getJsonAttachments() != null) {
            _hashCode += getJsonAttachments().hashCode();
        }
        if (getJsonAnnotationAttachments() != null) {
            _hashCode += getJsonAnnotationAttachments().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IpadReplyDocumentWithAnnotations.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">IpadReplyDocumentWithAnnotations"));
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
        elemField.setFieldName("jsonIpadDocument");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "JsonIpadDocument"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jsonAttachments");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "JsonAttachments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jsonAnnotationAttachments");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "JsonAnnotationAttachments"));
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
