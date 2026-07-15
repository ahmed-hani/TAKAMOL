/**
 * IncomingDocumentReportSummaryData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class IncomingDocumentReportSummaryData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.IncomingDocumentReportSummaryInfo[] incomingDocumentReportSummaryInfoList;

    public IncomingDocumentReportSummaryData() {
    }

    public IncomingDocumentReportSummaryData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.IncomingDocumentReportSummaryInfo[] incomingDocumentReportSummaryInfoList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.incomingDocumentReportSummaryInfoList = incomingDocumentReportSummaryInfoList;
    }


    /**
     * Gets the incomingDocumentReportSummaryInfoList value for this IncomingDocumentReportSummaryData.
     * 
     * @return incomingDocumentReportSummaryInfoList
     */
    public es.ws.IncomingDocumentReportSummaryInfo[] getIncomingDocumentReportSummaryInfoList() {
        return incomingDocumentReportSummaryInfoList;
    }


    /**
     * Sets the incomingDocumentReportSummaryInfoList value for this IncomingDocumentReportSummaryData.
     * 
     * @param incomingDocumentReportSummaryInfoList
     */
    public void setIncomingDocumentReportSummaryInfoList(es.ws.IncomingDocumentReportSummaryInfo[] incomingDocumentReportSummaryInfoList) {
        this.incomingDocumentReportSummaryInfoList = incomingDocumentReportSummaryInfoList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IncomingDocumentReportSummaryData)) return false;
        IncomingDocumentReportSummaryData other = (IncomingDocumentReportSummaryData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.incomingDocumentReportSummaryInfoList==null && other.getIncomingDocumentReportSummaryInfoList()==null) || 
             (this.incomingDocumentReportSummaryInfoList!=null &&
              java.util.Arrays.equals(this.incomingDocumentReportSummaryInfoList, other.getIncomingDocumentReportSummaryInfoList())));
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
        if (getIncomingDocumentReportSummaryInfoList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getIncomingDocumentReportSummaryInfoList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getIncomingDocumentReportSummaryInfoList(), i);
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
        new org.apache.axis.description.TypeDesc(IncomingDocumentReportSummaryData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "incomingDocumentReportSummaryData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingDocumentReportSummaryInfoList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "IncomingDocumentReportSummaryInfoList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "incomingDocumentReportSummaryInfo"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "IncomingDocumentReportSummaryInfo"));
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
