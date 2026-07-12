/**
 * TransferDocumentResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class TransferDocumentResponse  implements java.io.Serializable {
    private es.ws.ServiceResponse transferDocumentResult;

    public TransferDocumentResponse() {
    }

    public TransferDocumentResponse(
           es.ws.ServiceResponse transferDocumentResult) {
           this.transferDocumentResult = transferDocumentResult;
    }


    /**
     * Gets the transferDocumentResult value for this TransferDocumentResponse.
     * 
     * @return transferDocumentResult
     */
    public es.ws.ServiceResponse getTransferDocumentResult() {
        return transferDocumentResult;
    }


    /**
     * Sets the transferDocumentResult value for this TransferDocumentResponse.
     * 
     * @param transferDocumentResult
     */
    public void setTransferDocumentResult(es.ws.ServiceResponse transferDocumentResult) {
        this.transferDocumentResult = transferDocumentResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof TransferDocumentResponse)) return false;
        TransferDocumentResponse other = (TransferDocumentResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.transferDocumentResult==null && other.getTransferDocumentResult()==null) || 
             (this.transferDocumentResult!=null &&
              this.transferDocumentResult.equals(other.getTransferDocumentResult())));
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
        if (getTransferDocumentResult() != null) {
            _hashCode += getTransferDocumentResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(TransferDocumentResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">TransferDocumentResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transferDocumentResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "TransferDocumentResult"));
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
