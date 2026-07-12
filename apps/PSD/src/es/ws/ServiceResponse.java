/**
 * ServiceResponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class ServiceResponse  implements java.io.Serializable {
    private java.lang.Object contents;

    private es.ws.Document document;

    private int error_code;

    private java.lang.String error_description;

    private java.lang.String error_description_ar;

    private boolean success;

    public ServiceResponse() {
    }

    public ServiceResponse(
           java.lang.Object contents,
           es.ws.Document document,
           int error_code,
           java.lang.String error_description,
           java.lang.String error_description_ar,
           boolean success) {
           this.contents = contents;
           this.document = document;
           this.error_code = error_code;
           this.error_description = error_description;
           this.error_description_ar = error_description_ar;
           this.success = success;
    }


    /**
     * Gets the contents value for this ServiceResponse.
     * 
     * @return contents
     */
    public java.lang.Object getContents() {
        return contents;
    }


    /**
     * Sets the contents value for this ServiceResponse.
     * 
     * @param contents
     */
    public void setContents(java.lang.Object contents) {
        this.contents = contents;
    }


    /**
     * Gets the document value for this ServiceResponse.
     * 
     * @return document
     */
    public es.ws.Document getDocument() {
        return document;
    }


    /**
     * Sets the document value for this ServiceResponse.
     * 
     * @param document
     */
    public void setDocument(es.ws.Document document) {
        this.document = document;
    }


    /**
     * Gets the error_code value for this ServiceResponse.
     * 
     * @return error_code
     */
    public int getError_code() {
        return error_code;
    }


    /**
     * Sets the error_code value for this ServiceResponse.
     * 
     * @param error_code
     */
    public void setError_code(int error_code) {
        this.error_code = error_code;
    }


    /**
     * Gets the error_description value for this ServiceResponse.
     * 
     * @return error_description
     */
    public java.lang.String getError_description() {
        return error_description;
    }


    /**
     * Sets the error_description value for this ServiceResponse.
     * 
     * @param error_description
     */
    public void setError_description(java.lang.String error_description) {
        this.error_description = error_description;
    }


    /**
     * Gets the error_description_ar value for this ServiceResponse.
     * 
     * @return error_description_ar
     */
    public java.lang.String getError_description_ar() {
        return error_description_ar;
    }


    /**
     * Sets the error_description_ar value for this ServiceResponse.
     * 
     * @param error_description_ar
     */
    public void setError_description_ar(java.lang.String error_description_ar) {
        this.error_description_ar = error_description_ar;
    }


    /**
     * Gets the success value for this ServiceResponse.
     * 
     * @return success
     */
    public boolean isSuccess() {
        return success;
    }


    /**
     * Sets the success value for this ServiceResponse.
     * 
     * @param success
     */
    public void setSuccess(boolean success) {
        this.success = success;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ServiceResponse)) return false;
        ServiceResponse other = (ServiceResponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.contents==null && other.getContents()==null) || 
             (this.contents!=null &&
              this.contents.equals(other.getContents()))) &&
            ((this.document==null && other.getDocument()==null) || 
             (this.document!=null &&
              this.document.equals(other.getDocument()))) &&
            this.error_code == other.getError_code() &&
            ((this.error_description==null && other.getError_description()==null) || 
             (this.error_description!=null &&
              this.error_description.equals(other.getError_description()))) &&
            ((this.error_description_ar==null && other.getError_description_ar()==null) || 
             (this.error_description_ar!=null &&
              this.error_description_ar.equals(other.getError_description_ar()))) &&
            this.success == other.isSuccess();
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
        if (getContents() != null) {
            _hashCode += getContents().hashCode();
        }
        if (getDocument() != null) {
            _hashCode += getDocument().hashCode();
        }
        _hashCode += getError_code();
        if (getError_description() != null) {
            _hashCode += getError_description().hashCode();
        }
        if (getError_description_ar() != null) {
            _hashCode += getError_description_ar().hashCode();
        }
        _hashCode += (isSuccess() ? Boolean.TRUE : Boolean.FALSE).hashCode();
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ServiceResponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "serviceResponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contents");
        elemField.setXmlName(new javax.xml.namespace.QName("", "Contents"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "anyType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "document"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("error_code");
        elemField.setXmlName(new javax.xml.namespace.QName("", "error_code"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("error_description");
        elemField.setXmlName(new javax.xml.namespace.QName("", "error_description"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("error_description_ar");
        elemField.setXmlName(new javax.xml.namespace.QName("", "error_description_ar"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("success");
        elemField.setXmlName(new javax.xml.namespace.QName("", "success"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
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
