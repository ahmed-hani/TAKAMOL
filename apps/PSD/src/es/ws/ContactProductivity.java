/**
 * ContactProductivity.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class ContactProductivity  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String actionId;

    private java.lang.String actionCount;

    public ContactProductivity() {
    }

    public ContactProductivity(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String code,
           int active,
           java.lang.String actionId,
           java.lang.String actionCount) {
        super(
            id,
            name_ar,
            name_en,
            code,
            active);
        this.actionId = actionId;
        this.actionCount = actionCount;
    }


    /**
     * Gets the actionId value for this ContactProductivity.
     * 
     * @return actionId
     */
    public java.lang.String getActionId() {
        return actionId;
    }


    /**
     * Sets the actionId value for this ContactProductivity.
     * 
     * @param actionId
     */
    public void setActionId(java.lang.String actionId) {
        this.actionId = actionId;
    }


    /**
     * Gets the actionCount value for this ContactProductivity.
     * 
     * @return actionCount
     */
    public java.lang.String getActionCount() {
        return actionCount;
    }


    /**
     * Sets the actionCount value for this ContactProductivity.
     * 
     * @param actionCount
     */
    public void setActionCount(java.lang.String actionCount) {
        this.actionCount = actionCount;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ContactProductivity)) return false;
        ContactProductivity other = (ContactProductivity) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.actionId==null && other.getActionId()==null) || 
             (this.actionId!=null &&
              this.actionId.equals(other.getActionId()))) &&
            ((this.actionCount==null && other.getActionCount()==null) || 
             (this.actionCount!=null &&
              this.actionCount.equals(other.getActionCount())));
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
        if (getActionId() != null) {
            _hashCode += getActionId().hashCode();
        }
        if (getActionCount() != null) {
            _hashCode += getActionCount().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ContactProductivity.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "contactProductivity"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("actionId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "actionId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("actionCount");
        elemField.setXmlName(new javax.xml.namespace.QName("", "actionCount"));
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
