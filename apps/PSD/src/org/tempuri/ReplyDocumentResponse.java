/**
 * ReplyDocumentResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class ReplyDocumentResponse  implements java.io.Serializable {
    private org.tempuri.Result replyDocumentResult;

    public ReplyDocumentResponse() {
    }

    public ReplyDocumentResponse(
           org.tempuri.Result replyDocumentResult) {
           this.replyDocumentResult = replyDocumentResult;
    }


    /**
     * Gets the replyDocumentResult value for this ReplyDocumentResponse.
     * 
     * @return replyDocumentResult
     */
    public org.tempuri.Result getReplyDocumentResult() {
        return replyDocumentResult;
    }


    /**
     * Sets the replyDocumentResult value for this ReplyDocumentResponse.
     * 
     * @param replyDocumentResult
     */
    public void setReplyDocumentResult(org.tempuri.Result replyDocumentResult) {
        this.replyDocumentResult = replyDocumentResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ReplyDocumentResponse)) return false;
        ReplyDocumentResponse other = (ReplyDocumentResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.replyDocumentResult==null && other.getReplyDocumentResult()==null) || 
             (this.replyDocumentResult!=null &&
              this.replyDocumentResult.equals(other.getReplyDocumentResult())));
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
        if (getReplyDocumentResult() != null) {
            _hashCode += getReplyDocumentResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ReplyDocumentResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">ReplyDocumentResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("replyDocumentResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ReplyDocumentResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "Result"));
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
