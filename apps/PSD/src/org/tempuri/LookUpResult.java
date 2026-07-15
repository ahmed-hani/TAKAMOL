/**
 * LookUpResult.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class LookUpResult  implements java.io.Serializable {
    private org.tempuri.ExtensionDataObject extensionData;

    private org.tempuri.Result result;

    private org.tempuri.LookUp[] lookUpData;

    public LookUpResult() {
    }

    public LookUpResult(
           org.tempuri.ExtensionDataObject extensionData,
           org.tempuri.Result result,
           org.tempuri.LookUp[] lookUpData) {
           this.extensionData = extensionData;
           this.result = result;
           this.lookUpData = lookUpData;
    }


    /**
     * Gets the extensionData value for this LookUpResult.
     * 
     * @return extensionData
     */
    public org.tempuri.ExtensionDataObject getExtensionData() {
        return extensionData;
    }


    /**
     * Sets the extensionData value for this LookUpResult.
     * 
     * @param extensionData
     */
    public void setExtensionData(org.tempuri.ExtensionDataObject extensionData) {
        this.extensionData = extensionData;
    }


    /**
     * Gets the result value for this LookUpResult.
     * 
     * @return result
     */
    public org.tempuri.Result getResult() {
        return result;
    }


    /**
     * Sets the result value for this LookUpResult.
     * 
     * @param result
     */
    public void setResult(org.tempuri.Result result) {
        this.result = result;
    }


    /**
     * Gets the lookUpData value for this LookUpResult.
     * 
     * @return lookUpData
     */
    public org.tempuri.LookUp[] getLookUpData() {
        return lookUpData;
    }


    /**
     * Sets the lookUpData value for this LookUpResult.
     * 
     * @param lookUpData
     */
    public void setLookUpData(org.tempuri.LookUp[] lookUpData) {
        this.lookUpData = lookUpData;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof LookUpResult)) return false;
        LookUpResult other = (LookUpResult) obj;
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
            ((this.result==null && other.getResult()==null) || 
             (this.result!=null &&
              this.result.equals(other.getResult()))) &&
            ((this.lookUpData==null && other.getLookUpData()==null) || 
             (this.lookUpData!=null &&
              java.util.Arrays.equals(this.lookUpData, other.getLookUpData())));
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
        if (getResult() != null) {
            _hashCode += getResult().hashCode();
        }
        if (getLookUpData() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getLookUpData());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getLookUpData(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(LookUpResult.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "LookUpResult"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("extensionData");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ExtensionData"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "ExtensionDataObject"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("result");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "result"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "Result"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("lookUpData");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "lookUpData"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "LookUp"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://tempuri.org/", "LookUp"));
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
