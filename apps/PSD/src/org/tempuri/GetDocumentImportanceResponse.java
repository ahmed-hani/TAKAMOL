/**
 * GetDocumentImportanceResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetDocumentImportanceResponse  implements java.io.Serializable {
    private es.ws.DocumentImportanceData getDocumentImportanceResult;

    public GetDocumentImportanceResponse() {
    }

    public GetDocumentImportanceResponse(
           es.ws.DocumentImportanceData getDocumentImportanceResult) {
           this.getDocumentImportanceResult = getDocumentImportanceResult;
    }


    /**
     * Gets the getDocumentImportanceResult value for this GetDocumentImportanceResponse.
     * 
     * @return getDocumentImportanceResult
     */
    public es.ws.DocumentImportanceData getGetDocumentImportanceResult() {
        return getDocumentImportanceResult;
    }


    /**
     * Sets the getDocumentImportanceResult value for this GetDocumentImportanceResponse.
     * 
     * @param getDocumentImportanceResult
     */
    public void setGetDocumentImportanceResult(es.ws.DocumentImportanceData getDocumentImportanceResult) {
        this.getDocumentImportanceResult = getDocumentImportanceResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetDocumentImportanceResponse)) return false;
        GetDocumentImportanceResponse other = (GetDocumentImportanceResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getDocumentImportanceResult==null && other.getGetDocumentImportanceResult()==null) || 
             (this.getDocumentImportanceResult!=null &&
              this.getDocumentImportanceResult.equals(other.getGetDocumentImportanceResult())));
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
        if (getGetDocumentImportanceResult() != null) {
            _hashCode += getGetDocumentImportanceResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetDocumentImportanceResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetDocumentImportanceResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getDocumentImportanceResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetDocumentImportanceResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "documentImportanceData"));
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
