/**
 * CirculateDocumentLink.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class CirculateDocumentLink  implements java.io.Serializable {
    private java.lang.String circulate_uuid;

    private java.lang.String copy_number;

    private java.lang.String document_number;

    private java.lang.String id;

    private java.lang.String link_type;

    private java.lang.String subject;

    public CirculateDocumentLink() {
    }

    public CirculateDocumentLink(
           java.lang.String circulate_uuid,
           java.lang.String copy_number,
           java.lang.String document_number,
           java.lang.String id,
           java.lang.String link_type,
           java.lang.String subject) {
           this.circulate_uuid = circulate_uuid;
           this.copy_number = copy_number;
           this.document_number = document_number;
           this.id = id;
           this.link_type = link_type;
           this.subject = subject;
    }


    /**
     * Gets the circulate_uuid value for this CirculateDocumentLink.
     * 
     * @return circulate_uuid
     */
    public java.lang.String getCirculate_uuid() {
        return circulate_uuid;
    }


    /**
     * Sets the circulate_uuid value for this CirculateDocumentLink.
     * 
     * @param circulate_uuid
     */
    public void setCirculate_uuid(java.lang.String circulate_uuid) {
        this.circulate_uuid = circulate_uuid;
    }


    /**
     * Gets the copy_number value for this CirculateDocumentLink.
     * 
     * @return copy_number
     */
    public java.lang.String getCopy_number() {
        return copy_number;
    }


    /**
     * Sets the copy_number value for this CirculateDocumentLink.
     * 
     * @param copy_number
     */
    public void setCopy_number(java.lang.String copy_number) {
        this.copy_number = copy_number;
    }


    /**
     * Gets the document_number value for this CirculateDocumentLink.
     * 
     * @return document_number
     */
    public java.lang.String getDocument_number() {
        return document_number;
    }


    /**
     * Sets the document_number value for this CirculateDocumentLink.
     * 
     * @param document_number
     */
    public void setDocument_number(java.lang.String document_number) {
        this.document_number = document_number;
    }


    /**
     * Gets the id value for this CirculateDocumentLink.
     * 
     * @return id
     */
    public java.lang.String getId() {
        return id;
    }


    /**
     * Sets the id value for this CirculateDocumentLink.
     * 
     * @param id
     */
    public void setId(java.lang.String id) {
        this.id = id;
    }


    /**
     * Gets the link_type value for this CirculateDocumentLink.
     * 
     * @return link_type
     */
    public java.lang.String getLink_type() {
        return link_type;
    }


    /**
     * Sets the link_type value for this CirculateDocumentLink.
     * 
     * @param link_type
     */
    public void setLink_type(java.lang.String link_type) {
        this.link_type = link_type;
    }


    /**
     * Gets the subject value for this CirculateDocumentLink.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this CirculateDocumentLink.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof CirculateDocumentLink)) return false;
        CirculateDocumentLink other = (CirculateDocumentLink) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.circulate_uuid==null && other.getCirculate_uuid()==null) || 
             (this.circulate_uuid!=null &&
              this.circulate_uuid.equals(other.getCirculate_uuid()))) &&
            ((this.copy_number==null && other.getCopy_number()==null) || 
             (this.copy_number!=null &&
              this.copy_number.equals(other.getCopy_number()))) &&
            ((this.document_number==null && other.getDocument_number()==null) || 
             (this.document_number!=null &&
              this.document_number.equals(other.getDocument_number()))) &&
            ((this.id==null && other.getId()==null) || 
             (this.id!=null &&
              this.id.equals(other.getId()))) &&
            ((this.link_type==null && other.getLink_type()==null) || 
             (this.link_type!=null &&
              this.link_type.equals(other.getLink_type()))) &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject())));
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
        if (getCirculate_uuid() != null) {
            _hashCode += getCirculate_uuid().hashCode();
        }
        if (getCopy_number() != null) {
            _hashCode += getCopy_number().hashCode();
        }
        if (getDocument_number() != null) {
            _hashCode += getDocument_number().hashCode();
        }
        if (getId() != null) {
            _hashCode += getId().hashCode();
        }
        if (getLink_type() != null) {
            _hashCode += getLink_type().hashCode();
        }
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(CirculateDocumentLink.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "circulateDocumentLink"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("circulate_uuid");
        elemField.setXmlName(new javax.xml.namespace.QName("", "circulate_uuid"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copy_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "copy_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("link_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "link_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("subject");
        elemField.setXmlName(new javax.xml.namespace.QName("", "subject"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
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
