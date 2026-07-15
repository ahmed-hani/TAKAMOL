/**
 * IpadTransferDocument.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class IpadTransferDocument  implements java.io.Serializable {
    private java.lang.String systemUserName;

    private java.lang.String systemPassword;

    private java.lang.String loginUserName;

    private java.lang.String departmentID;

    private java.lang.String jsonTransferInfo;

    private java.lang.String jsonSendTargets;

    private java.lang.String jsonSendTargetsCopies;

    private java.lang.String jsonAttachments;

    public IpadTransferDocument() {
    }

    public IpadTransferDocument(
           java.lang.String systemUserName,
           java.lang.String systemPassword,
           java.lang.String loginUserName,
           java.lang.String departmentID,
           java.lang.String jsonTransferInfo,
           java.lang.String jsonSendTargets,
           java.lang.String jsonSendTargetsCopies,
           java.lang.String jsonAttachments) {
           this.systemUserName = systemUserName;
           this.systemPassword = systemPassword;
           this.loginUserName = loginUserName;
           this.departmentID = departmentID;
           this.jsonTransferInfo = jsonTransferInfo;
           this.jsonSendTargets = jsonSendTargets;
           this.jsonSendTargetsCopies = jsonSendTargetsCopies;
           this.jsonAttachments = jsonAttachments;
    }


    /**
     * Gets the systemUserName value for this IpadTransferDocument.
     * 
     * @return systemUserName
     */
    public java.lang.String getSystemUserName() {
        return systemUserName;
    }


    /**
     * Sets the systemUserName value for this IpadTransferDocument.
     * 
     * @param systemUserName
     */
    public void setSystemUserName(java.lang.String systemUserName) {
        this.systemUserName = systemUserName;
    }


    /**
     * Gets the systemPassword value for this IpadTransferDocument.
     * 
     * @return systemPassword
     */
    public java.lang.String getSystemPassword() {
        return systemPassword;
    }


    /**
     * Sets the systemPassword value for this IpadTransferDocument.
     * 
     * @param systemPassword
     */
    public void setSystemPassword(java.lang.String systemPassword) {
        this.systemPassword = systemPassword;
    }


    /**
     * Gets the loginUserName value for this IpadTransferDocument.
     * 
     * @return loginUserName
     */
    public java.lang.String getLoginUserName() {
        return loginUserName;
    }


    /**
     * Sets the loginUserName value for this IpadTransferDocument.
     * 
     * @param loginUserName
     */
    public void setLoginUserName(java.lang.String loginUserName) {
        this.loginUserName = loginUserName;
    }


    /**
     * Gets the departmentID value for this IpadTransferDocument.
     * 
     * @return departmentID
     */
    public java.lang.String getDepartmentID() {
        return departmentID;
    }


    /**
     * Sets the departmentID value for this IpadTransferDocument.
     * 
     * @param departmentID
     */
    public void setDepartmentID(java.lang.String departmentID) {
        this.departmentID = departmentID;
    }


    /**
     * Gets the jsonTransferInfo value for this IpadTransferDocument.
     * 
     * @return jsonTransferInfo
     */
    public java.lang.String getJsonTransferInfo() {
        return jsonTransferInfo;
    }


    /**
     * Sets the jsonTransferInfo value for this IpadTransferDocument.
     * 
     * @param jsonTransferInfo
     */
    public void setJsonTransferInfo(java.lang.String jsonTransferInfo) {
        this.jsonTransferInfo = jsonTransferInfo;
    }


    /**
     * Gets the jsonSendTargets value for this IpadTransferDocument.
     * 
     * @return jsonSendTargets
     */
    public java.lang.String getJsonSendTargets() {
        return jsonSendTargets;
    }


    /**
     * Sets the jsonSendTargets value for this IpadTransferDocument.
     * 
     * @param jsonSendTargets
     */
    public void setJsonSendTargets(java.lang.String jsonSendTargets) {
        this.jsonSendTargets = jsonSendTargets;
    }


    /**
     * Gets the jsonSendTargetsCopies value for this IpadTransferDocument.
     * 
     * @return jsonSendTargetsCopies
     */
    public java.lang.String getJsonSendTargetsCopies() {
        return jsonSendTargetsCopies;
    }


    /**
     * Sets the jsonSendTargetsCopies value for this IpadTransferDocument.
     * 
     * @param jsonSendTargetsCopies
     */
    public void setJsonSendTargetsCopies(java.lang.String jsonSendTargetsCopies) {
        this.jsonSendTargetsCopies = jsonSendTargetsCopies;
    }


    /**
     * Gets the jsonAttachments value for this IpadTransferDocument.
     * 
     * @return jsonAttachments
     */
    public java.lang.String getJsonAttachments() {
        return jsonAttachments;
    }


    /**
     * Sets the jsonAttachments value for this IpadTransferDocument.
     * 
     * @param jsonAttachments
     */
    public void setJsonAttachments(java.lang.String jsonAttachments) {
        this.jsonAttachments = jsonAttachments;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IpadTransferDocument)) return false;
        IpadTransferDocument other = (IpadTransferDocument) obj;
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
            ((this.departmentID==null && other.getDepartmentID()==null) || 
             (this.departmentID!=null &&
              this.departmentID.equals(other.getDepartmentID()))) &&
            ((this.jsonTransferInfo==null && other.getJsonTransferInfo()==null) || 
             (this.jsonTransferInfo!=null &&
              this.jsonTransferInfo.equals(other.getJsonTransferInfo()))) &&
            ((this.jsonSendTargets==null && other.getJsonSendTargets()==null) || 
             (this.jsonSendTargets!=null &&
              this.jsonSendTargets.equals(other.getJsonSendTargets()))) &&
            ((this.jsonSendTargetsCopies==null && other.getJsonSendTargetsCopies()==null) || 
             (this.jsonSendTargetsCopies!=null &&
              this.jsonSendTargetsCopies.equals(other.getJsonSendTargetsCopies()))) &&
            ((this.jsonAttachments==null && other.getJsonAttachments()==null) || 
             (this.jsonAttachments!=null &&
              this.jsonAttachments.equals(other.getJsonAttachments())));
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
        if (getDepartmentID() != null) {
            _hashCode += getDepartmentID().hashCode();
        }
        if (getJsonTransferInfo() != null) {
            _hashCode += getJsonTransferInfo().hashCode();
        }
        if (getJsonSendTargets() != null) {
            _hashCode += getJsonSendTargets().hashCode();
        }
        if (getJsonSendTargetsCopies() != null) {
            _hashCode += getJsonSendTargetsCopies().hashCode();
        }
        if (getJsonAttachments() != null) {
            _hashCode += getJsonAttachments().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IpadTransferDocument.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">IpadTransferDocument"));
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
        elemField.setFieldName("departmentID");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "DepartmentID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jsonTransferInfo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "JsonTransferInfo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jsonSendTargets");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "JsonSendTargets"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jsonSendTargetsCopies");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "JsonSendTargetsCopies"));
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
