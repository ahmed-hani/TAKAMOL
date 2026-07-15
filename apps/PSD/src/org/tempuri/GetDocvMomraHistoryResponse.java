/**
 * GetDocvMomraHistoryResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetDocvMomraHistoryResponse  implements java.io.Serializable {
    private org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getDocvMomraHistoryResult;

    public GetDocvMomraHistoryResponse() {
    }

    public GetDocvMomraHistoryResponse(
           org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getDocvMomraHistoryResult) {
           this.getDocvMomraHistoryResult = getDocvMomraHistoryResult;
    }


    /**
     * Gets the getDocvMomraHistoryResult value for this GetDocvMomraHistoryResponse.
     * 
     * @return getDocvMomraHistoryResult
     */
    public org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getGetDocvMomraHistoryResult() {
        return getDocvMomraHistoryResult;
    }


    /**
     * Sets the getDocvMomraHistoryResult value for this GetDocvMomraHistoryResponse.
     * 
     * @param getDocvMomraHistoryResult
     */
    public void setGetDocvMomraHistoryResult(org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getDocvMomraHistoryResult) {
        this.getDocvMomraHistoryResult = getDocvMomraHistoryResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetDocvMomraHistoryResponse)) return false;
        GetDocvMomraHistoryResponse other = (GetDocvMomraHistoryResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getDocvMomraHistoryResult==null && other.getGetDocvMomraHistoryResult()==null) || 
             (this.getDocvMomraHistoryResult!=null &&
              this.getDocvMomraHistoryResult.equals(other.getGetDocvMomraHistoryResult())));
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
        if (getGetDocvMomraHistoryResult() != null) {
            _hashCode += getGetDocvMomraHistoryResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetDocvMomraHistoryResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetDocvMomraHistoryResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getDocvMomraHistoryResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetDocvMomraHistoryResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">>GetDocvMomraHistoryResponse>GetDocvMomraHistoryResult"));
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
