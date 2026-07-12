/**
 * AddDocumentToReminderListDep.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class AddDocumentToReminderListDep  implements java.io.Serializable {
    private java.lang.String systemUserName;

    private java.lang.String systemPassword;

    private java.lang.String loginUserName;

    private java.lang.String documentNumber;

    private java.lang.String copyNumber;

    private java.lang.String departmentId;

    public AddDocumentToReminderListDep() {
    }

    public AddDocumentToReminderListDep(
           java.lang.String systemUserName,
           java.lang.String systemPassword,
           java.lang.String loginUserName,
           java.lang.String documentNumber,
           java.lang.String copyNumber,
           java.lang.String departmentId) {
           this.systemUserName = systemUserName;
           this.systemPassword = systemPassword;
           this.loginUserName = loginUserName;
           this.documentNumber = documentNumber;
           this.copyNumber = copyNumber;
           this.departmentId = departmentId;
    }


    /**
     * Gets the systemUserName value for this AddDocumentToReminderListDep.
     * 
     * @return systemUserName
     */
    public java.lang.String getSystemUserName() {
        return systemUserName;
    }


    /**
     * Sets the systemUserName value for this AddDocumentToReminderListDep.
     * 
     * @param systemUserName
     */
    public void setSystemUserName(java.lang.String systemUserName) {
        this.systemUserName = systemUserName;
    }


    /**
     * Gets the systemPassword value for this AddDocumentToReminderListDep.
     * 
     * @return systemPassword
     */
    public java.lang.String getSystemPassword() {
        return systemPassword;
    }


    /**
     * Sets the systemPassword value for this AddDocumentToReminderListDep.
     * 
     * @param systemPassword
     */
    public void setSystemPassword(java.lang.String systemPassword) {
        this.systemPassword = systemPassword;
    }


    /**
     * Gets the loginUserName value for this AddDocumentToReminderListDep.
     * 
     * @return loginUserName
     */
    public java.lang.String getLoginUserName() {
        return loginUserName;
    }


    /**
     * Sets the loginUserName value for this AddDocumentToReminderListDep.
     * 
     * @param loginUserName
     */
    public void setLoginUserName(java.lang.String loginUserName) {
        this.loginUserName = loginUserName;
    }


    /**
     * Gets the documentNumber value for this AddDocumentToReminderListDep.
     * 
     * @return documentNumber
     */
    public java.lang.String getDocumentNumber() {
        return documentNumber;
    }


    /**
     * Sets the documentNumber value for this AddDocumentToReminderListDep.
     * 
     * @param documentNumber
     */
    public void setDocumentNumber(java.lang.String documentNumber) {
        this.documentNumber = documentNumber;
    }


    /**
     * Gets the copyNumber value for this AddDocumentToReminderListDep.
     * 
     * @return copyNumber
     */
    public java.lang.String getCopyNumber() {
        return copyNumber;
    }


    /**
     * Sets the copyNumber value for this AddDocumentToReminderListDep.
     * 
     * @param copyNumber
     */
    public void setCopyNumber(java.lang.String copyNumber) {
        this.copyNumber = copyNumber;
    }


    /**
     * Gets the departmentId value for this AddDocumentToReminderListDep.
     * 
     * @return departmentId
     */
    public java.lang.String getDepartmentId() {
        return departmentId;
    }


    /**
     * Sets the departmentId value for this AddDocumentToReminderListDep.
     * 
     * @param departmentId
     */
    public void setDepartmentId(java.lang.String departmentId) {
        this.departmentId = departmentId;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof AddDocumentToReminderListDep)) return false;
        AddDocumentToReminderListDep other = (AddDocumentToReminderListDep) obj;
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
            ((this.documentNumber==null && other.getDocumentNumber()==null) || 
             (this.documentNumber!=null &&
              this.documentNumber.equals(other.getDocumentNumber()))) &&
            ((this.copyNumber==null && other.getCopyNumber()==null) || 
             (this.copyNumber!=null &&
              this.copyNumber.equals(other.getCopyNumber()))) &&
            ((this.departmentId==null && other.getDepartmentId()==null) || 
             (this.departmentId!=null &&
              this.departmentId.equals(other.getDepartmentId())));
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
        if (getDocumentNumber() != null) {
            _hashCode += getDocumentNumber().hashCode();
        }
        if (getCopyNumber() != null) {
            _hashCode += getCopyNumber().hashCode();
        }
        if (getDepartmentId() != null) {
            _hashCode += getDepartmentId().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(AddDocumentToReminderListDep.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">addDocumentToReminderListDep"));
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
        elemField.setFieldName("documentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "DocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copyNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "CopyNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("departmentId");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "DepartmentId"));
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
