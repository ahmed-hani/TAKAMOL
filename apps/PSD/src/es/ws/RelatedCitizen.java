/**
 * RelatedCitizen.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class RelatedCitizen  implements java.io.Serializable {
    private es.ws.AttachmentsList attachments;

    private es.ws.Citizen citizen;

    private java.lang.String relationTypeID;

    private java.lang.String relationTypeText;

    public RelatedCitizen() {
    }

    public RelatedCitizen(
           es.ws.AttachmentsList attachments,
           es.ws.Citizen citizen,
           java.lang.String relationTypeID,
           java.lang.String relationTypeText) {
           this.attachments = attachments;
           this.citizen = citizen;
           this.relationTypeID = relationTypeID;
           this.relationTypeText = relationTypeText;
    }


    /**
     * Gets the attachments value for this RelatedCitizen.
     * 
     * @return attachments
     */
    public es.ws.AttachmentsList getAttachments() {
        return attachments;
    }


    /**
     * Sets the attachments value for this RelatedCitizen.
     * 
     * @param attachments
     */
    public void setAttachments(es.ws.AttachmentsList attachments) {
        this.attachments = attachments;
    }


    /**
     * Gets the citizen value for this RelatedCitizen.
     * 
     * @return citizen
     */
    public es.ws.Citizen getCitizen() {
        return citizen;
    }


    /**
     * Sets the citizen value for this RelatedCitizen.
     * 
     * @param citizen
     */
    public void setCitizen(es.ws.Citizen citizen) {
        this.citizen = citizen;
    }


    /**
     * Gets the relationTypeID value for this RelatedCitizen.
     * 
     * @return relationTypeID
     */
    public java.lang.String getRelationTypeID() {
        return relationTypeID;
    }


    /**
     * Sets the relationTypeID value for this RelatedCitizen.
     * 
     * @param relationTypeID
     */
    public void setRelationTypeID(java.lang.String relationTypeID) {
        this.relationTypeID = relationTypeID;
    }


    /**
     * Gets the relationTypeText value for this RelatedCitizen.
     * 
     * @return relationTypeText
     */
    public java.lang.String getRelationTypeText() {
        return relationTypeText;
    }


    /**
     * Sets the relationTypeText value for this RelatedCitizen.
     * 
     * @param relationTypeText
     */
    public void setRelationTypeText(java.lang.String relationTypeText) {
        this.relationTypeText = relationTypeText;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof RelatedCitizen)) return false;
        RelatedCitizen other = (RelatedCitizen) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.attachments==null && other.getAttachments()==null) || 
             (this.attachments!=null &&
              this.attachments.equals(other.getAttachments()))) &&
            ((this.citizen==null && other.getCitizen()==null) || 
             (this.citizen!=null &&
              this.citizen.equals(other.getCitizen()))) &&
            ((this.relationTypeID==null && other.getRelationTypeID()==null) || 
             (this.relationTypeID!=null &&
              this.relationTypeID.equals(other.getRelationTypeID()))) &&
            ((this.relationTypeText==null && other.getRelationTypeText()==null) || 
             (this.relationTypeText!=null &&
              this.relationTypeText.equals(other.getRelationTypeText())));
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
        if (getAttachments() != null) {
            _hashCode += getAttachments().hashCode();
        }
        if (getCitizen() != null) {
            _hashCode += getCitizen().hashCode();
        }
        if (getRelationTypeID() != null) {
            _hashCode += getRelationTypeID().hashCode();
        }
        if (getRelationTypeText() != null) {
            _hashCode += getRelationTypeText().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(RelatedCitizen.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "relatedCitizen"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachments");
        elemField.setXmlName(new javax.xml.namespace.QName("", "attachments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "attachmentsList"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("citizen");
        elemField.setXmlName(new javax.xml.namespace.QName("", "citizen"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "citizen"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relationTypeID");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relationTypeID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relationTypeText");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relationTypeText"));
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
