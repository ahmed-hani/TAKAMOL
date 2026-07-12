/**
 * ActiveExportResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class ActiveExportResponse  implements java.io.Serializable {
    private es.ws.ServiceResponse activeExportResult;

    public ActiveExportResponse() {
    }

    public ActiveExportResponse(
           es.ws.ServiceResponse activeExportResult) {
           this.activeExportResult = activeExportResult;
    }


    /**
     * Gets the activeExportResult value for this ActiveExportResponse.
     * 
     * @return activeExportResult
     */
    public es.ws.ServiceResponse getActiveExportResult() {
        return activeExportResult;
    }


    /**
     * Sets the activeExportResult value for this ActiveExportResponse.
     * 
     * @param activeExportResult
     */
    public void setActiveExportResult(es.ws.ServiceResponse activeExportResult) {
        this.activeExportResult = activeExportResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ActiveExportResponse)) return false;
        ActiveExportResponse other = (ActiveExportResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.activeExportResult==null && other.getActiveExportResult()==null) || 
             (this.activeExportResult!=null &&
              this.activeExportResult.equals(other.getActiveExportResult())));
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
        if (getActiveExportResult() != null) {
            _hashCode += getActiveExportResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ActiveExportResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">ActiveExportResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("activeExportResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ActiveExportResult"));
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
