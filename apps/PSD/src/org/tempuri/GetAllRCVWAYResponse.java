/**
 * GetAllRCVWAYResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetAllRCVWAYResponse  implements java.io.Serializable {
    private org.tempuri.GetAllRCVWAYResponseGetAllRCVWAYResult getAllRCVWAYResult;

    public GetAllRCVWAYResponse() {
    }

    public GetAllRCVWAYResponse(
           org.tempuri.GetAllRCVWAYResponseGetAllRCVWAYResult getAllRCVWAYResult) {
           this.getAllRCVWAYResult = getAllRCVWAYResult;
    }


    /**
     * Gets the getAllRCVWAYResult value for this GetAllRCVWAYResponse.
     * 
     * @return getAllRCVWAYResult
     */
    public org.tempuri.GetAllRCVWAYResponseGetAllRCVWAYResult getGetAllRCVWAYResult() {
        return getAllRCVWAYResult;
    }


    /**
     * Sets the getAllRCVWAYResult value for this GetAllRCVWAYResponse.
     * 
     * @param getAllRCVWAYResult
     */
    public void setGetAllRCVWAYResult(org.tempuri.GetAllRCVWAYResponseGetAllRCVWAYResult getAllRCVWAYResult) {
        this.getAllRCVWAYResult = getAllRCVWAYResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetAllRCVWAYResponse)) return false;
        GetAllRCVWAYResponse other = (GetAllRCVWAYResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getAllRCVWAYResult==null && other.getGetAllRCVWAYResult()==null) || 
             (this.getAllRCVWAYResult!=null &&
              this.getAllRCVWAYResult.equals(other.getGetAllRCVWAYResult())));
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
        if (getGetAllRCVWAYResult() != null) {
            _hashCode += getGetAllRCVWAYResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetAllRCVWAYResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetAllRCVWAYResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getAllRCVWAYResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetAllRCVWAYResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">>GetAllRCVWAYResponse>GetAllRCVWAYResult"));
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
