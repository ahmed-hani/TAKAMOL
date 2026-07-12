/**
 * GetAllDEPTResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetAllDEPTResponse  implements java.io.Serializable {
    private org.tempuri.GetAllDEPTResponseGetAllDEPTResult getAllDEPTResult;

    public GetAllDEPTResponse() {
    }

    public GetAllDEPTResponse(
           org.tempuri.GetAllDEPTResponseGetAllDEPTResult getAllDEPTResult) {
           this.getAllDEPTResult = getAllDEPTResult;
    }


    /**
     * Gets the getAllDEPTResult value for this GetAllDEPTResponse.
     * 
     * @return getAllDEPTResult
     */
    public org.tempuri.GetAllDEPTResponseGetAllDEPTResult getGetAllDEPTResult() {
        return getAllDEPTResult;
    }


    /**
     * Sets the getAllDEPTResult value for this GetAllDEPTResponse.
     * 
     * @param getAllDEPTResult
     */
    public void setGetAllDEPTResult(org.tempuri.GetAllDEPTResponseGetAllDEPTResult getAllDEPTResult) {
        this.getAllDEPTResult = getAllDEPTResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetAllDEPTResponse)) return false;
        GetAllDEPTResponse other = (GetAllDEPTResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getAllDEPTResult==null && other.getGetAllDEPTResult()==null) || 
             (this.getAllDEPTResult!=null &&
              this.getAllDEPTResult.equals(other.getGetAllDEPTResult())));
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
        if (getGetAllDEPTResult() != null) {
            _hashCode += getGetAllDEPTResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetAllDEPTResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetAllDEPTResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getAllDEPTResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetAllDEPTResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">>GetAllDEPTResponse>GetAllDEPTResult"));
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
