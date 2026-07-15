/**
 * DocWebResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.datacontract.schemas._2004._07.DocSystem_Bll;

public class DocWebResponse  implements java.io.Serializable {
    private java.lang.String stats;

    private java.lang.String v_doc;

    public DocWebResponse() {
    }

    public DocWebResponse(
           java.lang.String stats,
           java.lang.String v_doc) {
           this.stats = stats;
           this.v_doc = v_doc;
    }


    /**
     * Gets the stats value for this DocWebResponse.
     * 
     * @return stats
     */
    public java.lang.String getStats() {
        return stats;
    }


    /**
     * Sets the stats value for this DocWebResponse.
     * 
     * @param stats
     */
    public void setStats(java.lang.String stats) {
        this.stats = stats;
    }


    /**
     * Gets the v_doc value for this DocWebResponse.
     * 
     * @return v_doc
     */
    public java.lang.String getV_doc() {
        return v_doc;
    }


    /**
     * Sets the v_doc value for this DocWebResponse.
     * 
     * @param v_doc
     */
    public void setV_doc(java.lang.String v_doc) {
        this.v_doc = v_doc;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DocWebResponse)) return false;
        DocWebResponse other = (DocWebResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.stats==null && other.getStats()==null) || 
             (this.stats!=null &&
              this.stats.equals(other.getStats()))) &&
            ((this.v_doc==null && other.getV_doc()==null) || 
             (this.v_doc!=null &&
              this.v_doc.equals(other.getV_doc())));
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
        if (getStats() != null) {
            _hashCode += getStats().hashCode();
        }
        if (getV_doc() != null) {
            _hashCode += getV_doc().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DocWebResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocWebResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("stats");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "Stats"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("v_doc");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "v_doc"));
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
