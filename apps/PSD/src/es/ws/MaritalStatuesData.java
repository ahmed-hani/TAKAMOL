/**
 * MaritalStatuesData.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class MaritalStatuesData  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.DataElement[] maritalStatuesList;

    public MaritalStatuesData() {
    }

    public MaritalStatuesData(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.DataElement[] maritalStatuesList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.maritalStatuesList = maritalStatuesList;
    }


    /**
     * Gets the maritalStatuesList value for this MaritalStatuesData.
     * 
     * @return maritalStatuesList
     */
    public es.ws.DataElement[] getMaritalStatuesList() {
        return maritalStatuesList;
    }


    /**
     * Sets the maritalStatuesList value for this MaritalStatuesData.
     * 
     * @param maritalStatuesList
     */
    public void setMaritalStatuesList(es.ws.DataElement[] maritalStatuesList) {
        this.maritalStatuesList = maritalStatuesList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof MaritalStatuesData)) return false;
        MaritalStatuesData other = (MaritalStatuesData) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.maritalStatuesList==null && other.getMaritalStatuesList()==null) || 
             (this.maritalStatuesList!=null &&
              java.util.Arrays.equals(this.maritalStatuesList, other.getMaritalStatuesList())));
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
        if (getMaritalStatuesList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getMaritalStatuesList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getMaritalStatuesList(), i);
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
        new org.apache.axis.description.TypeDesc(MaritalStatuesData.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "maritalStatuesData"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("maritalStatuesList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "MaritalStatuesList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "dataElement"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "MaritalStatus"));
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
