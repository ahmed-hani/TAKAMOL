/**
 * GetTransferActionsResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetTransferActionsResponse  implements java.io.Serializable {
    private es.ws.ActionData getTransferActionsResult;

    public GetTransferActionsResponse() {
    }

    public GetTransferActionsResponse(
           es.ws.ActionData getTransferActionsResult) {
           this.getTransferActionsResult = getTransferActionsResult;
    }


    /**
     * Gets the getTransferActionsResult value for this GetTransferActionsResponse.
     * 
     * @return getTransferActionsResult
     */
    public es.ws.ActionData getGetTransferActionsResult() {
        return getTransferActionsResult;
    }


    /**
     * Sets the getTransferActionsResult value for this GetTransferActionsResponse.
     * 
     * @param getTransferActionsResult
     */
    public void setGetTransferActionsResult(es.ws.ActionData getTransferActionsResult) {
        this.getTransferActionsResult = getTransferActionsResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetTransferActionsResponse)) return false;
        GetTransferActionsResponse other = (GetTransferActionsResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getTransferActionsResult==null && other.getGetTransferActionsResult()==null) || 
             (this.getTransferActionsResult!=null &&
              this.getTransferActionsResult.equals(other.getGetTransferActionsResult())));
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
        if (getGetTransferActionsResult() != null) {
            _hashCode += getGetTransferActionsResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetTransferActionsResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetTransferActionsResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getTransferActionsResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetTransferActionsResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "actionData"));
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
