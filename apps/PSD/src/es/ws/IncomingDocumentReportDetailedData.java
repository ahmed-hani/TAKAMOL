/**
 * IncomingDocumentReportDetailedData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class IncomingDocumentReportDetailedData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.IncomingDocumentReportDetailedInfo[] incomingDocumentReportDetailedInfoList;

    public IncomingDocumentReportDetailedData() {
    }

    public IncomingDocumentReportDetailedData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.IncomingDocumentReportDetailedInfo[] incomingDocumentReportDetailedInfoList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.incomingDocumentReportDetailedInfoList = incomingDocumentReportDetailedInfoList;
    }


    /**
     * Gets the incomingDocumentReportDetailedInfoList value for this IncomingDocumentReportDetailedData.
     * 
     * @return incomingDocumentReportDetailedInfoList
     */
    public es.ws.IncomingDocumentReportDetailedInfo[] getIncomingDocumentReportDetailedInfoList() {
        return incomingDocumentReportDetailedInfoList;
    }


    /**
     * Sets the incomingDocumentReportDetailedInfoList value for this IncomingDocumentReportDetailedData.
     * 
     * @param incomingDocumentReportDetailedInfoList
     */
    public void setIncomingDocumentReportDetailedInfoList(es.ws.IncomingDocumentReportDetailedInfo[] incomingDocumentReportDetailedInfoList) {
        this.incomingDocumentReportDetailedInfoList = incomingDocumentReportDetailedInfoList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IncomingDocumentReportDetailedData)) return false;
        IncomingDocumentReportDetailedData other = (IncomingDocumentReportDetailedData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.incomingDocumentReportDetailedInfoList==null && other.getIncomingDocumentReportDetailedInfoList()==null) || 
             (this.incomingDocumentReportDetailedInfoList!=null &&
              java.util.Arrays.equals(this.incomingDocumentReportDetailedInfoList, other.getIncomingDocumentReportDetailedInfoList())));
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
        if (getIncomingDocumentReportDetailedInfoList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getIncomingDocumentReportDetailedInfoList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getIncomingDocumentReportDetailedInfoList(), i);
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
        new org.apache.axis.description.TypeDesc(IncomingDocumentReportDetailedData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "incomingDocumentReportDetailedData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingDocumentReportDetailedInfoList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "IncomingDocumentReportDetailedInfoList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "incomingDocumentReportDetailedInfo"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "IncomingDocumentReportDetailedInfo"));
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
