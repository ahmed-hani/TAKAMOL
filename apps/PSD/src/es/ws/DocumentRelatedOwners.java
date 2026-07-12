/**
 * DocumentRelatedOwners.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class DocumentRelatedOwners  extends es.ws.ServiceResponse  implements java.io.Serializable {
    private es.ws.RelatedOwnerDataElement[] relatedOwnersList;

    public DocumentRelatedOwners() {
    }

    public DocumentRelatedOwners(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success,
           es.ws.RelatedOwnerDataElement[] relatedOwnersList) {
        super(
            contents,
            document,
            error_code,
            error_description,
            error_description_ar,
            success);
        this.relatedOwnersList = relatedOwnersList;
    }


    /**
     * Gets the relatedOwnersList value for this DocumentRelatedOwners.
     * 
     * @return relatedOwnersList
     */
    public es.ws.RelatedOwnerDataElement[] getRelatedOwnersList() {
        return relatedOwnersList;
    }


    /**
     * Sets the relatedOwnersList value for this DocumentRelatedOwners.
     * 
     * @param relatedOwnersList
     */
    public void setRelatedOwnersList(es.ws.RelatedOwnerDataElement[] relatedOwnersList) {
        this.relatedOwnersList = relatedOwnersList;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DocumentRelatedOwners)) return false;
        DocumentRelatedOwners other = (DocumentRelatedOwners) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.relatedOwnersList==null && other.getRelatedOwnersList()==null) || 
             (this.relatedOwnersList!=null &&
              java.util.Arrays.equals(this.relatedOwnersList, other.getRelatedOwnersList())));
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
        if (getRelatedOwnersList() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getRelatedOwnersList());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getRelatedOwnersList(), i);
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
        new org.apache.axis.description.TypeDesc(DocumentRelatedOwners.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "documentRelatedOwners"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relatedOwnersList");
        elemField.setXmlName(new javax.xml.namespace.QName("", "RelatedOwnersList"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "relatedOwnerDataElement"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://ws.es/", "DocumentRelatedOwner"));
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
