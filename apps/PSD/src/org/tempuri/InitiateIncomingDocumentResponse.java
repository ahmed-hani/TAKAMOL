/**
 * InitiateIncomingDocumentResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class InitiateIncomingDocumentResponse  implements java.io.Serializable {
    private es.ws.ServiceResponse initiateIncomingDocumentResult;

    public InitiateIncomingDocumentResponse() {
    }

    public InitiateIncomingDocumentResponse(
           es.ws.ServiceResponse initiateIncomingDocumentResult) {
           this.initiateIncomingDocumentResult = initiateIncomingDocumentResult;
    }


    /**
     * Gets the initiateIncomingDocumentResult value for this InitiateIncomingDocumentResponse.
     * 
     * @return initiateIncomingDocumentResult
     */
    public es.ws.ServiceResponse getInitiateIncomingDocumentResult() {
        return initiateIncomingDocumentResult;
    }


    /**
     * Sets the initiateIncomingDocumentResult value for this InitiateIncomingDocumentResponse.
     * 
     * @param initiateIncomingDocumentResult
     */
    public void setInitiateIncomingDocumentResult(es.ws.ServiceResponse initiateIncomingDocumentResult) {
        this.initiateIncomingDocumentResult = initiateIncomingDocumentResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof InitiateIncomingDocumentResponse)) return false;
        InitiateIncomingDocumentResponse other = (InitiateIncomingDocumentResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.initiateIncomingDocumentResult==null && other.getInitiateIncomingDocumentResult()==null) || 
             (this.initiateIncomingDocumentResult!=null &&
              this.initiateIncomingDocumentResult.equals(other.getInitiateIncomingDocumentResult())));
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
        if (getInitiateIncomingDocumentResult() != null) {
            _hashCode += getInitiateIncomingDocumentResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(InitiateIncomingDocumentResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">InitiateIncomingDocumentResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("initiateIncomingDocumentResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "InitiateIncomingDocumentResult"));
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
