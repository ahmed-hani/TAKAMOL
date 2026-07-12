/**
 * GetOrganizationsResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetOrganizationsResponse  implements java.io.Serializable {
    private es.ws.OrganizationData getOrganizationsResult;

    public GetOrganizationsResponse() {
    }

    public GetOrganizationsResponse(
           es.ws.OrganizationData getOrganizationsResult) {
           this.getOrganizationsResult = getOrganizationsResult;
    }


    /**
     * Gets the getOrganizationsResult value for this GetOrganizationsResponse.
     * 
     * @return getOrganizationsResult
     */
    public es.ws.OrganizationData getGetOrganizationsResult() {
        return getOrganizationsResult;
    }


    /**
     * Sets the getOrganizationsResult value for this GetOrganizationsResponse.
     * 
     * @param getOrganizationsResult
     */
    public void setGetOrganizationsResult(es.ws.OrganizationData getOrganizationsResult) {
        this.getOrganizationsResult = getOrganizationsResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetOrganizationsResponse)) return false;
        GetOrganizationsResponse other = (GetOrganizationsResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getOrganizationsResult==null && other.getGetOrganizationsResult()==null) || 
             (this.getOrganizationsResult!=null &&
              this.getOrganizationsResult.equals(other.getGetOrganizationsResult())));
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
        if (getGetOrganizationsResult() != null) {
            _hashCode += getGetOrganizationsResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetOrganizationsResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetOrganizationsResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getOrganizationsResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetOrganizationsResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "organizationData"));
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
