/**
 * ExternalRequestStatusData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class ExternalRequestStatusData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.DataElement[] externalRequestStatusList;

    public ExternalRequestStatusData() {
    }

    public ExternalRequestStatusData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.DataElement[] externalRequestStatusList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.externalRequestStatusList = externalRequestStatusList;
    }


    /**
     * Gets the externalRequestStatusList value for this ExternalRequestStatusData.
     * 
     * @return externalRequestStatusList
     */
    public es.ws.DataElement[] getExternalRequestStatusList() {
        return externalRequestStatusList;
    }


    /**
     * Sets the externalRequestStatusList value for this ExternalRequestStatusData.
     * 
     * @param externalRequestStatusList
     */
    public void setExternalRequestStatusList(es.ws.DataElement[] externalRequestStatusList) {
        this.externalRequestStatusList = externalRequestStatusList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ExternalRequestStatusData)) return false;
        ExternalRequestStatusData other = (ExternalRequestStatusData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.externalRequestStatusList==null && other.getExternalRequestStatusList()==null) || 
             (this.externalRequestStatusList!=null &&
              java.util.Arrays.equals(this.externalRequestStatusList, other.getExternalRequestStatusList())));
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
        if (getExternalRequestStatusList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getExternalRequestStatusList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getExternalRequestStatusList(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ExternalRequestStatusData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "externalRequestStatusData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("externalRequestStatusList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "ExternalRequestStatusList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "dataElement"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "ExternalRequestStatus"));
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
