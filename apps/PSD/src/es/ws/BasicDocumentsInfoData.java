/**
 * BasicDocumentsInfoData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class BasicDocumentsInfoData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.BasicDocumentInfo[] basicDocumentsInfoList;

    public BasicDocumentsInfoData() {
    }

    public BasicDocumentsInfoData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.BasicDocumentInfo[] basicDocumentsInfoList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.basicDocumentsInfoList = basicDocumentsInfoList;
    }


    /**
     * Gets the basicDocumentsInfoList value for this BasicDocumentsInfoData.
     * 
     * @return basicDocumentsInfoList
     */
    public es.ws.BasicDocumentInfo[] getBasicDocumentsInfoList() {
        return basicDocumentsInfoList;
    }


    /**
     * Sets the basicDocumentsInfoList value for this BasicDocumentsInfoData.
     * 
     * @param basicDocumentsInfoList
     */
    public void setBasicDocumentsInfoList(es.ws.BasicDocumentInfo[] basicDocumentsInfoList) {
        this.basicDocumentsInfoList = basicDocumentsInfoList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof BasicDocumentsInfoData)) return false;
        BasicDocumentsInfoData other = (BasicDocumentsInfoData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.basicDocumentsInfoList==null && other.getBasicDocumentsInfoList()==null) || 
             (this.basicDocumentsInfoList!=null &&
              java.util.Arrays.equals(this.basicDocumentsInfoList, other.getBasicDocumentsInfoList())));
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = super.hashCode();
        if (getBasicDocumentsInfoList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getBasicDocumentsInfoList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getBasicDocumentsInfoList(), i);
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
        new org.apache.axis.description.TypeDesc(BasicDocumentsInfoData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "basicDocumentsInfoData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("basicDocumentsInfoList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "BasicDocumentsInfoList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "basicDocumentInfo"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "BasicDocumentInfo"));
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
