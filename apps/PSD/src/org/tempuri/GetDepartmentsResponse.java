/**
 * GetDepartmentsResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class GetDepartmentsResponse  implements java.io.Serializable {
    private es.ws.DepartmentData getDepartmentsResult;

    public GetDepartmentsResponse() {
    }

    public GetDepartmentsResponse(
           es.ws.DepartmentData getDepartmentsResult) {
           this.getDepartmentsResult = getDepartmentsResult;
    }


    /**
     * Gets the getDepartmentsResult value for this GetDepartmentsResponse.
     * 
     * @return getDepartmentsResult
     */
    public es.ws.DepartmentData getGetDepartmentsResult() {
        return getDepartmentsResult;
    }


    /**
     * Sets the getDepartmentsResult value for this GetDepartmentsResponse.
     * 
     * @param getDepartmentsResult
     */
    public void setGetDepartmentsResult(es.ws.DepartmentData getDepartmentsResult) {
        this.getDepartmentsResult = getDepartmentsResult;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof GetDepartmentsResponse)) return false;
        GetDepartmentsResponse other = (GetDepartmentsResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.getDepartmentsResult==null && other.getGetDepartmentsResult()==null) || 
             (this.getDepartmentsResult!=null &&
              this.getDepartmentsResult.equals(other.getGetDepartmentsResult())));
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
        if (getGetDepartmentsResult() != null) {
            _hashCode += getGetDepartmentsResult().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(GetDepartmentsResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">GetDepartmentsResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("getDepartmentsResult");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "GetDepartmentsResult"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "departmentData"));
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
