/**
 * WsDocCategoryInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class WsDocCategoryInfo  implements java.io.Serializable {
    private es.ws.AttachmentsList attachments;

    private java.lang.String creationDate;

    private java.lang.String description;

    private java.lang.String docTypeID;

    private java.lang.String docTypeTxt;

    private java.lang.String id;

    public WsDocCategoryInfo() {
    }

    public WsDocCategoryInfo(
           es.ws.AttachmentsList attachments,
           java.lang.String creationDate,
           java.lang.String description,
           java.lang.String docTypeID,
           java.lang.String docTypeTxt,
           java.lang.String id) {
           this.attachments = attachments;
           this.creationDate = creationDate;
           this.description = description;
           this.docTypeID = docTypeID;
           this.docTypeTxt = docTypeTxt;
           this.id = id;
    }


    /**
     * Gets the attachments value for this WsDocCategoryInfo.
     * 
     * @return attachments
     */
    public es.ws.AttachmentsList getAttachments() {
        return attachments;
    }


    /**
     * Sets the attachments value for this WsDocCategoryInfo.
     * 
     * @param attachments
     */
    public void setAttachments(es.ws.AttachmentsList attachments) {
        this.attachments = attachments;
    }


    /**
     * Gets the creationDate value for this WsDocCategoryInfo.
     * 
     * @return creationDate
     */
    public java.lang.String getCreationDate() {
        return creationDate;
    }


    /**
     * Sets the creationDate value for this WsDocCategoryInfo.
     * 
     * @param creationDate
     */
    public void setCreationDate(java.lang.String creationDate) {
        this.creationDate = creationDate;
    }


    /**
     * Gets the description value for this WsDocCategoryInfo.
     * 
     * @return description
     */
    public java.lang.String getDescription() {
        return description;
    }


    /**
     * Sets the description value for this WsDocCategoryInfo.
     * 
     * @param description
     */
    public void setDescription(java.lang.String description) {
        this.description = description;
    }


    /**
     * Gets the docTypeID value for this WsDocCategoryInfo.
     * 
     * @return docTypeID
     */
    public java.lang.String getDocTypeID() {
        return docTypeID;
    }


    /**
     * Sets the docTypeID value for this WsDocCategoryInfo.
     * 
     * @param docTypeID
     */
    public void setDocTypeID(java.lang.String docTypeID) {
        this.docTypeID = docTypeID;
    }


    /**
     * Gets the docTypeTxt value for this WsDocCategoryInfo.
     * 
     * @return docTypeTxt
     */
    public java.lang.String getDocTypeTxt() {
        return docTypeTxt;
    }


    /**
     * Sets the docTypeTxt value for this WsDocCategoryInfo.
     * 
     * @param docTypeTxt
     */
    public void setDocTypeTxt(java.lang.String docTypeTxt) {
        this.docTypeTxt = docTypeTxt;
    }


    /**
     * Gets the id value for this WsDocCategoryInfo.
     * 
     * @return id
     */
    public java.lang.String getId() {
        return id;
    }


    /**
     * Sets the id value for this WsDocCategoryInfo.
     * 
     * @param id
     */
    public void setId(java.lang.String id) {
        this.id = id;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof WsDocCategoryInfo)) return false;
        WsDocCategoryInfo other = (WsDocCategoryInfo) obj;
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
            ((this.creationDate==null && other.getCreationDate()==null) || 
             (this.creationDate!=null &&
              this.creationDate.equals(other.getCreationDate()))) &&
            ((this.description==null && other.getDescription()==null) || 
             (this.description!=null &&
              this.description.equals(other.getDescription()))) &&
            ((this.docTypeID==null && other.getDocTypeID()==null) || 
             (this.docTypeID!=null &&
              this.docTypeID.equals(other.getDocTypeID()))) &&
            ((this.docTypeTxt==null && other.getDocTypeTxt()==null) || 
             (this.docTypeTxt!=null &&
              this.docTypeTxt.equals(other.getDocTypeTxt()))) &&
            ((this.id==null && other.getId()==null) || 
             (this.id!=null &&
              this.id.equals(other.getId())));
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
        if (getCreationDate() != null) {
            _hashCode += getCreationDate().hashCode();
        }
        if (getDescription() != null) {
            _hashCode += getDescription().hashCode();
        }
        if (getDocTypeID() != null) {
            _hashCode += getDocTypeID().hashCode();
        }
        if (getDocTypeTxt() != null) {
            _hashCode += getDocTypeTxt().hashCode();
        }
        if (getId() != null) {
            _hashCode += getId().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(WsDocCategoryInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "wsDocCategoryInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachments");
        elemField.setXmlName(new javax.xml.namespace.QName("", "attachments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "attachmentsList"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creationDate");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creationDate"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("description");
        elemField.setXmlName(new javax.xml.namespace.QName("", "description"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docTypeID");
        elemField.setXmlName(new javax.xml.namespace.QName("", "docTypeID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docTypeTxt");
        elemField.setXmlName(new javax.xml.namespace.QName("", "docTypeTxt"));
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
