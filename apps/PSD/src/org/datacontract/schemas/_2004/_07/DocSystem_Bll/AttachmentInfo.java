/**
 * AttachmentInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.datacontract.schemas._2004._07.DocSystem_Bll;

public class AttachmentInfo  implements java.io.Serializable {
    private byte[] atachmentByte;

    private java.lang.String fileExt;

    public AttachmentInfo() {
    }

    public AttachmentInfo(
           byte[] atachmentByte,
           java.lang.String fileExt) {
           this.atachmentByte = atachmentByte;
           this.fileExt = fileExt;
    }


    /**
     * Gets the atachmentByte value for this AttachmentInfo.
     * 
     * @return atachmentByte
     */
    public byte[] getAtachmentByte() {
        return atachmentByte;
    }


    /**
     * Sets the atachmentByte value for this AttachmentInfo.
     * 
     * @param atachmentByte
     */
    public void setAtachmentByte(byte[] atachmentByte) {
        this.atachmentByte = atachmentByte;
    }


    /**
     * Gets the fileExt value for this AttachmentInfo.
     * 
     * @return fileExt
     */
    public java.lang.String getFileExt() {
        return fileExt;
    }


    /**
     * Sets the fileExt value for this AttachmentInfo.
     * 
     * @param fileExt
     */
    public void setFileExt(java.lang.String fileExt) {
        this.fileExt = fileExt;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof AttachmentInfo)) return false;
        AttachmentInfo other = (AttachmentInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.atachmentByte==null && other.getAtachmentByte()==null) || 
             (this.atachmentByte!=null &&
              java.util.Arrays.equals(this.atachmentByte, other.getAtachmentByte()))) &&
            ((this.fileExt==null && other.getFileExt()==null) || 
             (this.fileExt!=null &&
              this.fileExt.equals(other.getFileExt())));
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
        if (getAtachmentByte() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAtachmentByte());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAtachmentByte(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getFileExt() != null) {
            _hashCode += getFileExt().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(AttachmentInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "AttachmentInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("atachmentByte");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "AtachmentByte"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "base64Binary"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("fileExt");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "FileExt"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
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
