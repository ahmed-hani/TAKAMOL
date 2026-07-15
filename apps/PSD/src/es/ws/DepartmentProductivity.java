/**
 * DepartmentProductivity.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class DepartmentProductivity  implements java.io.Serializable {
    private java.lang.String actionCount;

    private java.lang.String actionId;

    public DepartmentProductivity() {
    }

    public DepartmentProductivity(
           java.lang.String actionCount,
           java.lang.String actionId) {
           this.actionCount = actionCount;
           this.actionId = actionId;
    }


    /**
     * Gets the actionCount value for this DepartmentProductivity.
     * 
     * @return actionCount
     */
    public java.lang.String getActionCount() {
        return actionCount;
    }


    /**
     * Sets the actionCount value for this DepartmentProductivity.
     * 
     * @param actionCount
     */
    public void setActionCount(java.lang.String actionCount) {
        this.actionCount = actionCount;
    }


    /**
     * Gets the actionId value for this DepartmentProductivity.
     * 
     * @return actionId
     */
    public java.lang.String getActionId() {
        return actionId;
    }


    /**
     * Sets the actionId value for this DepartmentProductivity.
     * 
     * @param actionId
     */
    public void setActionId(java.lang.String actionId) {
        this.actionId = actionId;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DepartmentProductivity)) return false;
        DepartmentProductivity other = (DepartmentProductivity) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.actionCount==null && other.getActionCount()==null) || 
             (this.actionCount!=null &&
              this.actionCount.equals(other.getActionCount()))) &&
            ((this.actionId==null && other.getActionId()==null) || 
             (this.actionId!=null &&
              this.actionId.equals(other.getActionId())));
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
        if (getActionCount() != null) {
            _hashCode += getActionCount().hashCode();
        }
        if (getActionId() != null) {
            _hashCode += getActionId().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DepartmentProductivity.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "departmentProductivity"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("actionCount");
        elemField.setXmlName(new javax.xml.namespace.QName("", "actionCount"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("actionId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "actionId"));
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
