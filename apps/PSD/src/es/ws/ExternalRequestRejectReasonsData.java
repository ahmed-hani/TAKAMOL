/**
 * ExternalRequestRejectReasonsData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class ExternalRequestRejectReasonsData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.DataElement[] rejectReasonList;

    public ExternalRequestRejectReasonsData() {
    }

    public ExternalRequestRejectReasonsData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.DataElement[] rejectReasonList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.rejectReasonList = rejectReasonList;
    }


    /**
     * Gets the rejectReasonList value for this ExternalRequestRejectReasonsData.
     * 
     * @return rejectReasonList
     */
    public es.ws.DataElement[] getRejectReasonList() {
        return rejectReasonList;
    }


    /**
     * Sets the rejectReasonList value for this ExternalRequestRejectReasonsData.
     * 
     * @param rejectReasonList
     */
    public void setRejectReasonList(es.ws.DataElement[] rejectReasonList) {
        this.rejectReasonList = rejectReasonList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ExternalRequestRejectReasonsData)) return false;
        ExternalRequestRejectReasonsData other = (ExternalRequestRejectReasonsData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.rejectReasonList==null && other.getRejectReasonList()==null) || 
             (this.rejectReasonList!=null &&
              java.util.Arrays.equals(this.rejectReasonList, other.getRejectReasonList())));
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
        if (getRejectReasonList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getRejectReasonList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getRejectReasonList(), i);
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
        new org.apache.axis.description.TypeDesc(ExternalRequestRejectReasonsData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "externalRequestRejectReasonsData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("rejectReasonList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "RejectReasonList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "dataElement"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "RejectReason"));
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
