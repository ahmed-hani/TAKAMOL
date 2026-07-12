/**
 * ActiveExportWithTransferResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class ActiveExportWithTransferResponse  implements java.io.Serializable {
    private es.ws.ServiceResponse activeExportWithTransferResult;

    public ActiveExportWithTransferResponse() {
    }

    public ActiveExportWithTransferResponse(
           es.ws.ServiceResponse activeExportWithTransferResult) {
           this.activeExportWithTransferResult = activeExportWithTransferResult;
    }


    /**
     * Gets the activeExportWithTransferResult value for this ActiveExportWithTransferResponse.
     * 
     * @return activeExportWithTransferResult
     */
    public es.ws.ServiceResponse getActiveExportWithTransferResult() {
        return activeExportWithTransferResult;
    }


    /**
     * Sets the activeExportWithTransferResult value for this ActiveExportWithTransferResponse.
     * 
     * @param activeExportWithTransferResult
     */
    public void setActiveExportWithTransferResult(es.ws.ServiceResponse activeExportWithTransferResult) {
        this.activeExportWithTransferResult = activeExportWithTransferResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ActiveExportWithTransferResponse)) return false;
        ActiveExportWithTransferResponse other = (ActiveExportWithTransferResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.activeExportWithTransferResult==null && other.getActiveExportWithTransferResult()==null) || 
             (this.activeExportWithTransferResult!=null &&
              this.activeExportWithTransferResult.equals(other.getActiveExportWithTransferResult())));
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
        if (getActiveExportWithTransferResult() != null) {
            _hashCode += getActiveExportWithTransferResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ActiveExportWithTransferResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">ActiveExportWithTransferResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("activeExportWithTransferResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ActiveExportWithTransferResult"));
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
