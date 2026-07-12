/**
 * CopyInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class CopyInfo  implements java.io.Serializable {
    private java.lang.String documentNumber;

    private int copyNumber;

    private java.lang.String sendTargetID;

    public CopyInfo() {
    }

    public CopyInfo(
           java.lang.String documentNumber,
           int copyNumber,
           java.lang.String sendTargetID) {
           this.documentNumber = documentNumber;
           this.copyNumber = copyNumber;
           this.sendTargetID = sendTargetID;
    }


    /**
     * Gets the documentNumber value for this CopyInfo.
     * 
     * @return documentNumber
     */
    public java.lang.String getDocumentNumber() {
        return documentNumber;
    }


    /**
     * Sets the documentNumber value for this CopyInfo.
     * 
     * @param documentNumber
     */
    public void setDocumentNumber(java.lang.String documentNumber) {
        this.documentNumber = documentNumber;
    }


    /**
     * Gets the copyNumber value for this CopyInfo.
     * 
     * @return copyNumber
     */
    public int getCopyNumber() {
        return copyNumber;
    }


    /**
     * Sets the copyNumber value for this CopyInfo.
     * 
     * @param copyNumber
     */
    public void setCopyNumber(int copyNumber) {
        this.copyNumber = copyNumber;
    }


    /**
     * Gets the sendTargetID value for this CopyInfo.
     * 
     * @return sendTargetID
     */
    public java.lang.String getSendTargetID() {
        return sendTargetID;
    }


    /**
     * Sets the sendTargetID value for this CopyInfo.
     * 
     * @param sendTargetID
     */
    public void setSendTargetID(java.lang.String sendTargetID) {
        this.sendTargetID = sendTargetID;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof CopyInfo)) return false;
        CopyInfo other = (CopyInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.documentNumber==null && other.getDocumentNumber()==null) || 
             (this.documentNumber!=null &&
              this.documentNumber.equals(other.getDocumentNumber()))) &&
            this.copyNumber == other.getCopyNumber() &&
            ((this.sendTargetID==null && other.getSendTargetID()==null) || 
             (this.sendTargetID!=null &&
              this.sendTargetID.equals(other.getSendTargetID())));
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
        if (getDocumentNumber() != null) {
            _hashCode += getDocumentNumber().hashCode();
        }
        _hashCode += getCopyNumber();
        if (getSendTargetID() != null) {
            _hashCode += getSendTargetID().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(CopyInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "copyInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "documentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copyNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "copyNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sendTargetID");
        elemField.setXmlName(new javax.xml.namespace.QName("", "sendTargetID"));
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
