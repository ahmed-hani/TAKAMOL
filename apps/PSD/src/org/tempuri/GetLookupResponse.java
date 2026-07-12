/**
 * GetLookupResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetLookupResponse  implements java.io.Serializable {
    private org.tempuri.LookUpResult getLookupResult;

    public GetLookupResponse() {
    }

    public GetLookupResponse(
           org.tempuri.LookUpResult getLookupResult) {
           this.getLookupResult = getLookupResult;
    }


    /**
     * Gets the getLookupResult value for this GetLookupResponse.
     * 
     * @return getLookupResult
     */
    public org.tempuri.LookUpResult getGetLookupResult() {
        return getLookupResult;
    }


    /**
     * Sets the getLookupResult value for this GetLookupResponse.
     * 
     * @param getLookupResult
     */
    public void setGetLookupResult(org.tempuri.LookUpResult getLookupResult) {
        this.getLookupResult = getLookupResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetLookupResponse)) return false;
        GetLookupResponse other = (GetLookupResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getLookupResult==null && other.getGetLookupResult()==null) || 
             (this.getLookupResult!=null &&
              this.getLookupResult.equals(other.getGetLookupResult())));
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
        if (getGetLookupResult() != null) {
            _hashCode += getGetLookupResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetLookupResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetLookupResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getLookupResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetLookupResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "LookUpResult"));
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
