/**
 * Department.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Department  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String parent_id;

    private java.lang.String manager_id;

    private java.lang.String manager_name;

    private java.lang.String contactDeptCheckFinanceBlock;

    private java.lang.String contactDeptViewSearchAtt;

    private java.lang.String recieveAutoRevieve;

    private java.lang.String sendAutoRevieve;

    private java.lang.String isPrimaryDepartment;

    public Department() {
    }

    public Department(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String code,
           int active,
           java.lang.String parent_id,
           java.lang.String manager_id,
           java.lang.String manager_name,
           java.lang.String contactDeptCheckFinanceBlock,
           java.lang.String contactDeptViewSearchAtt,
           java.lang.String recieveAutoRevieve,
           java.lang.String sendAutoRevieve,
           java.lang.String isPrimaryDepartment) {
        super(
            id,
            name_ar,
            name_en,
            code,
            active);
        this.parent_id = parent_id;
        this.manager_id = manager_id;
        this.manager_name = manager_name;
        this.contactDeptCheckFinanceBlock = contactDeptCheckFinanceBlock;
        this.contactDeptViewSearchAtt = contactDeptViewSearchAtt;
        this.recieveAutoRevieve = recieveAutoRevieve;
        this.sendAutoRevieve = sendAutoRevieve;
        this.isPrimaryDepartment = isPrimaryDepartment;
    }


    /**
     * Gets the parent_id value for this Department.
     * 
     * @return parent_id
     */
    public java.lang.String getParent_id() {
        return parent_id;
    }


    /**
     * Sets the parent_id value for this Department.
     * 
     * @param parent_id
     */
    public void setParent_id(java.lang.String parent_id) {
        this.parent_id = parent_id;
    }


    /**
     * Gets the manager_id value for this Department.
     * 
     * @return manager_id
     */
    public java.lang.String getManager_id() {
        return manager_id;
    }


    /**
     * Sets the manager_id value for this Department.
     * 
     * @param manager_id
     */
    public void setManager_id(java.lang.String manager_id) {
        this.manager_id = manager_id;
    }


    /**
     * Gets the manager_name value for this Department.
     * 
     * @return manager_name
     */
    public java.lang.String getManager_name() {
        return manager_name;
    }


    /**
     * Sets the manager_name value for this Department.
     * 
     * @param manager_name
     */
    public void setManager_name(java.lang.String manager_name) {
        this.manager_name = manager_name;
    }


    /**
     * Gets the contactDeptCheckFinanceBlock value for this Department.
     * 
     * @return contactDeptCheckFinanceBlock
     */
    public java.lang.String getContactDeptCheckFinanceBlock() {
        return contactDeptCheckFinanceBlock;
    }


    /**
     * Sets the contactDeptCheckFinanceBlock value for this Department.
     * 
     * @param contactDeptCheckFinanceBlock
     */
    public void setContactDeptCheckFinanceBlock(java.lang.String contactDeptCheckFinanceBlock) {
        this.contactDeptCheckFinanceBlock = contactDeptCheckFinanceBlock;
    }


    /**
     * Gets the contactDeptViewSearchAtt value for this Department.
     * 
     * @return contactDeptViewSearchAtt
     */
    public java.lang.String getContactDeptViewSearchAtt() {
        return contactDeptViewSearchAtt;
    }


    /**
     * Sets the contactDeptViewSearchAtt value for this Department.
     * 
     * @param contactDeptViewSearchAtt
     */
    public void setContactDeptViewSearchAtt(java.lang.String contactDeptViewSearchAtt) {
        this.contactDeptViewSearchAtt = contactDeptViewSearchAtt;
    }


    /**
     * Gets the recieveAutoRevieve value for this Department.
     * 
     * @return recieveAutoRevieve
     */
    public java.lang.String getRecieveAutoRevieve() {
        return recieveAutoRevieve;
    }


    /**
     * Sets the recieveAutoRevieve value for this Department.
     * 
     * @param recieveAutoRevieve
     */
    public void setRecieveAutoRevieve(java.lang.String recieveAutoRevieve) {
        this.recieveAutoRevieve = recieveAutoRevieve;
    }


    /**
     * Gets the sendAutoRevieve value for this Department.
     * 
     * @return sendAutoRevieve
     */
    public java.lang.String getSendAutoRevieve() {
        return sendAutoRevieve;
    }


    /**
     * Sets the sendAutoRevieve value for this Department.
     * 
     * @param sendAutoRevieve
     */
    public void setSendAutoRevieve(java.lang.String sendAutoRevieve) {
        this.sendAutoRevieve = sendAutoRevieve;
    }


    /**
     * Gets the isPrimaryDepartment value for this Department.
     * 
     * @return isPrimaryDepartment
     */
    public java.lang.String getIsPrimaryDepartment() {
        return isPrimaryDepartment;
    }


    /**
     * Sets the isPrimaryDepartment value for this Department.
     * 
     * @param isPrimaryDepartment
     */
    public void setIsPrimaryDepartment(java.lang.String isPrimaryDepartment) {
        this.isPrimaryDepartment = isPrimaryDepartment;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Department)) return false;
        Department other = (Department) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.parent_id==null && other.getParent_id()==null) || 
             (this.parent_id!=null &&
              this.parent_id.equals(other.getParent_id()))) &&
            ((this.manager_id==null && other.getManager_id()==null) || 
             (this.manager_id!=null &&
              this.manager_id.equals(other.getManager_id()))) &&
            ((this.manager_name==null && other.getManager_name()==null) || 
             (this.manager_name!=null &&
              this.manager_name.equals(other.getManager_name()))) &&
            ((this.contactDeptCheckFinanceBlock==null && other.getContactDeptCheckFinanceBlock()==null) || 
             (this.contactDeptCheckFinanceBlock!=null &&
              this.contactDeptCheckFinanceBlock.equals(other.getContactDeptCheckFinanceBlock()))) &&
            ((this.contactDeptViewSearchAtt==null && other.getContactDeptViewSearchAtt()==null) || 
             (this.contactDeptViewSearchAtt!=null &&
              this.contactDeptViewSearchAtt.equals(other.getContactDeptViewSearchAtt()))) &&
            ((this.recieveAutoRevieve==null && other.getRecieveAutoRevieve()==null) || 
             (this.recieveAutoRevieve!=null &&
              this.recieveAutoRevieve.equals(other.getRecieveAutoRevieve()))) &&
            ((this.sendAutoRevieve==null && other.getSendAutoRevieve()==null) || 
             (this.sendAutoRevieve!=null &&
              this.sendAutoRevieve.equals(other.getSendAutoRevieve()))) &&
            ((this.isPrimaryDepartment==null && other.getIsPrimaryDepartment()==null) || 
             (this.isPrimaryDepartment!=null &&
              this.isPrimaryDepartment.equals(other.getIsPrimaryDepartment())));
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
        if (getParent_id() != null) {
            _hashCode += getParent_id().hashCode();
        }
        if (getManager_id() != null) {
            _hashCode += getManager_id().hashCode();
        }
        if (getManager_name() != null) {
            _hashCode += getManager_name().hashCode();
        }
        if (getContactDeptCheckFinanceBlock() != null) {
            _hashCode += getContactDeptCheckFinanceBlock().hashCode();
        }
        if (getContactDeptViewSearchAtt() != null) {
            _hashCode += getContactDeptViewSearchAtt().hashCode();
        }
        if (getRecieveAutoRevieve() != null) {
            _hashCode += getRecieveAutoRevieve().hashCode();
        }
        if (getSendAutoRevieve() != null) {
            _hashCode += getSendAutoRevieve().hashCode();
        }
        if (getIsPrimaryDepartment() != null) {
            _hashCode += getIsPrimaryDepartment().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Department.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "department"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("parent_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "parent_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("manager_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "manager_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("manager_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "manager_name"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contactDeptCheckFinanceBlock");
        elemField.setXmlName(new javax.xml.namespace.QName("", "contactDeptCheckFinanceBlock"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contactDeptViewSearchAtt");
        elemField.setXmlName(new javax.xml.namespace.QName("", "contactDeptViewSearchAtt"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("recieveAutoRevieve");
        elemField.setXmlName(new javax.xml.namespace.QName("", "recieveAutoRevieve"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sendAutoRevieve");
        elemField.setXmlName(new javax.xml.namespace.QName("", "sendAutoRevieve"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("isPrimaryDepartment");
        elemField.setXmlName(new javax.xml.namespace.QName("", "IsPrimaryDepartment"));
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
