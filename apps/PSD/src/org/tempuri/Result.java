/**
 * Result.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class Result  implements java.io.Serializable {
    private org.tempuri.ExtensionDataObject extensionData;

    private java.lang.String message;

    private int staus;

    private java.lang.String referenctNo;

    public Result() {
    }

    public Result(
           org.tempuri.ExtensionDataObject extensionData,
           java.lang.String message,
           int staus,
           java.lang.String referenctNo) {
           this.extensionData = extensionData;
           this.message = message;
           this.staus = staus;
           this.referenctNo = referenctNo;
    }


    /**
     * Gets the extensionData value for this Result.
     * 
     * @return extensionData
     */
    public org.tempuri.ExtensionDataObject getExtensionData() {
        return extensionData;
    }


    /**
     * Sets the extensionData value for this Result.
     * 
     * @param extensionData
     */
    public void setExtensionData(org.tempuri.ExtensionDataObject extensionData) {
        this.extensionData = extensionData;
    }


    /**
     * Gets the message value for this Result.
     * 
     * @return message
     */
    public java.lang.String getMessage() {
        return message;
    }


    /**
     * Sets the message value for this Result.
     * 
     * @param message
     */
    public void setMessage(java.lang.String message) {
        this.message = message;
    }


    /**
     * Gets the staus value for this Result.
     * 
     * @return staus
     */
    public int getStaus() {
        return staus;
    }


    /**
     * Sets the staus value for this Result.
     * 
     * @param staus
     */
    public void setStaus(int staus) {
        this.staus = staus;
    }


    /**
     * Gets the referenctNo value for this Result.
     * 
     * @return referenctNo
     */
    public java.lang.String getReferenctNo() {
        return referenctNo;
    }


    /**
     * Sets the referenctNo value for this Result.
     * 
     * @param referenctNo
     */
    public void setReferenctNo(java.lang.String referenctNo) {
        this.referenctNo = referenctNo;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Result)) return false;
        Result other = (Result) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.extensionData==null && other.getExtensionData()==null) || 
             (this.extensionData!=null &&
              this.extensionData.equals(other.getExtensionData()))) &&
            ((this.message==null && other.getMessage()==null) || 
             (this.message!=null &&
              this.message.equals(other.getMessage()))) &&
            this.staus == other.getStaus() &&
            ((this.referenctNo==null && other.getReferenctNo()==null) || 
             (this.referenctNo!=null &&
              this.referenctNo.equals(other.getReferenctNo())));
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
        if (getExtensionData() != null) {
            _hashCode += getExtensionData().hashCode();
        }
        if (getMessage() != null) {
            _hashCode += getMessage().hashCode();
        }
        _hashCode += getStaus();
        if (getReferenctNo() != null) {
            _hashCode += getReferenctNo().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Result.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "Result"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("extensionData");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ExtensionData"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "ExtensionDataObject"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("message");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "message"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("staus");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "Staus"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("referenctNo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "referenctNo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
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
