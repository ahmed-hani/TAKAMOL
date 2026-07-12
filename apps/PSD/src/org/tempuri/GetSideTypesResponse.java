/**
 * GetSideTypesResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetSideTypesResponse  implements java.io.Serializable {
    private es.ws.OwnerTypesData getSideTypesResult;

    public GetSideTypesResponse() {
    }

    public GetSideTypesResponse(
           es.ws.OwnerTypesData getSideTypesResult) {
           this.getSideTypesResult = getSideTypesResult;
    }


    /**
     * Gets the getSideTypesResult value for this GetSideTypesResponse.
     * 
     * @return getSideTypesResult
     */
    public es.ws.OwnerTypesData getGetSideTypesResult() {
        return getSideTypesResult;
    }


    /**
     * Sets the getSideTypesResult value for this GetSideTypesResponse.
     * 
     * @param getSideTypesResult
     */
    public void setGetSideTypesResult(es.ws.OwnerTypesData getSideTypesResult) {
        this.getSideTypesResult = getSideTypesResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetSideTypesResponse)) return false;
        GetSideTypesResponse other = (GetSideTypesResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getSideTypesResult==null && other.getGetSideTypesResult()==null) || 
             (this.getSideTypesResult!=null &&
              this.getSideTypesResult.equals(other.getGetSideTypesResult())));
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
        if (getGetSideTypesResult() != null) {
            _hashCode += getGetSideTypesResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetSideTypesResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetSideTypesResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getSideTypesResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetSideTypesResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "ownerTypesData"));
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
