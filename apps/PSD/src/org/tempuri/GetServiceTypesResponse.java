/**
 * GetServiceTypesResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetServiceTypesResponse  implements java.io.Serializable {
    private es.ws.ServiceTypeData getServiceTypesResult;

    public GetServiceTypesResponse() {
    }

    public GetServiceTypesResponse(
           es.ws.ServiceTypeData getServiceTypesResult) {
           this.getServiceTypesResult = getServiceTypesResult;
    }


    /**
     * Gets the getServiceTypesResult value for this GetServiceTypesResponse.
     * 
     * @return getServiceTypesResult
     */
    public es.ws.ServiceTypeData getGetServiceTypesResult() {
        return getServiceTypesResult;
    }


    /**
     * Sets the getServiceTypesResult value for this GetServiceTypesResponse.
     * 
     * @param getServiceTypesResult
     */
    public void setGetServiceTypesResult(es.ws.ServiceTypeData getServiceTypesResult) {
        this.getServiceTypesResult = getServiceTypesResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetServiceTypesResponse)) return false;
        GetServiceTypesResponse other = (GetServiceTypesResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getServiceTypesResult==null && other.getGetServiceTypesResult()==null) || 
             (this.getServiceTypesResult!=null &&
              this.getServiceTypesResult.equals(other.getGetServiceTypesResult())));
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
        if (getGetServiceTypesResult() != null) {
            _hashCode += getGetServiceTypesResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetServiceTypesResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetServiceTypesResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getServiceTypesResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetServiceTypesResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "serviceTypeData"));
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
