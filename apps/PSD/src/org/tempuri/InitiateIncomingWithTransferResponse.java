/**
 * InitiateIncomingWithTransferResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class InitiateIncomingWithTransferResponse  implements java.io.Serializable {
    private es.ws.ServiceResponse initiateIncomingWithTransferResult;

    public InitiateIncomingWithTransferResponse() {
    }

    public InitiateIncomingWithTransferResponse(
           es.ws.ServiceResponse initiateIncomingWithTransferResult) {
           this.initiateIncomingWithTransferResult = initiateIncomingWithTransferResult;
    }


    /**
     * Gets the initiateIncomingWithTransferResult value for this InitiateIncomingWithTransferResponse.
     * 
     * @return initiateIncomingWithTransferResult
     */
    public es.ws.ServiceResponse getInitiateIncomingWithTransferResult() {
        return initiateIncomingWithTransferResult;
    }


    /**
     * Sets the initiateIncomingWithTransferResult value for this InitiateIncomingWithTransferResponse.
     * 
     * @param initiateIncomingWithTransferResult
     */
    public void setInitiateIncomingWithTransferResult(es.ws.ServiceResponse initiateIncomingWithTransferResult) {
        this.initiateIncomingWithTransferResult = initiateIncomingWithTransferResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof InitiateIncomingWithTransferResponse)) return false;
        InitiateIncomingWithTransferResponse other = (InitiateIncomingWithTransferResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.initiateIncomingWithTransferResult==null && other.getInitiateIncomingWithTransferResult()==null) || 
             (this.initiateIncomingWithTransferResult!=null &&
              this.initiateIncomingWithTransferResult.equals(other.getInitiateIncomingWithTransferResult())));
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
        if (getInitiateIncomingWithTransferResult() != null) {
            _hashCode += getInitiateIncomingWithTransferResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(InitiateIncomingWithTransferResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">InitiateIncomingWithTransferResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("initiateIncomingWithTransferResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "InitiateIncomingWithTransferResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "serviceResponse"));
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
