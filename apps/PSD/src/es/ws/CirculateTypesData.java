/**
 * CirculateTypesData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class CirculateTypesData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.DataElement[] circulateTypesList;

    public CirculateTypesData() {
    }

    public CirculateTypesData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.DataElement[] circulateTypesList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.circulateTypesList = circulateTypesList;
    }


    /**
     * Gets the circulateTypesList value for this CirculateTypesData.
     * 
     * @return circulateTypesList
     */
    public es.ws.DataElement[] getCirculateTypesList() {
        return circulateTypesList;
    }


    /**
     * Sets the circulateTypesList value for this CirculateTypesData.
     * 
     * @param circulateTypesList
     */
    public void setCirculateTypesList(es.ws.DataElement[] circulateTypesList) {
        this.circulateTypesList = circulateTypesList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof CirculateTypesData)) return false;
        CirculateTypesData other = (CirculateTypesData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.circulateTypesList==null && other.getCirculateTypesList()==null) || 
             (this.circulateTypesList!=null &&
              java.util.Arrays.equals(this.circulateTypesList, other.getCirculateTypesList())));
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
        if (getCirculateTypesList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getCirculateTypesList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getCirculateTypesList(), i);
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
        new org.apache.axis.description.TypeDesc(CirculateTypesData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "circulateTypesData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulateTypesList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "CirculateTypesList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "dataElement"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "CirculateType"));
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
