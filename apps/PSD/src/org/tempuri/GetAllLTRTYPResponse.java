/**
 * GetAllLTRTYPResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetAllLTRTYPResponse  implements java.io.Serializable {
    private org.tempuri.GetAllLTRTYPResponseGetAllLTRTYPResult getAllLTRTYPResult;

    public GetAllLTRTYPResponse() {
    }

    public GetAllLTRTYPResponse(
           org.tempuri.GetAllLTRTYPResponseGetAllLTRTYPResult getAllLTRTYPResult) {
           this.getAllLTRTYPResult = getAllLTRTYPResult;
    }


    /**
     * Gets the getAllLTRTYPResult value for this GetAllLTRTYPResponse.
     * 
     * @return getAllLTRTYPResult
     */
    public org.tempuri.GetAllLTRTYPResponseGetAllLTRTYPResult getGetAllLTRTYPResult() {
        return getAllLTRTYPResult;
    }


    /**
     * Sets the getAllLTRTYPResult value for this GetAllLTRTYPResponse.
     * 
     * @param getAllLTRTYPResult
     */
    public void setGetAllLTRTYPResult(org.tempuri.GetAllLTRTYPResponseGetAllLTRTYPResult getAllLTRTYPResult) {
        this.getAllLTRTYPResult = getAllLTRTYPResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetAllLTRTYPResponse)) return false;
        GetAllLTRTYPResponse other = (GetAllLTRTYPResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getAllLTRTYPResult==null && other.getGetAllLTRTYPResult()==null) || 
             (this.getAllLTRTYPResult!=null &&
              this.getAllLTRTYPResult.equals(other.getGetAllLTRTYPResult())));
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
        if (getGetAllLTRTYPResult() != null) {
            _hashCode += getGetAllLTRTYPResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetAllLTRTYPResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetAllLTRTYPResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getAllLTRTYPResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetAllLTRTYPResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">>GetAllLTRTYPResponse>GetAllLTRTYPResult"));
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
