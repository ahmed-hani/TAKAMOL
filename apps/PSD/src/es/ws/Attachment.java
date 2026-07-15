/**
 * Attachment.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Attachment  implements java.io.Serializable {
    private byte[] attachmentBytes;

    private java.lang.String dateCreated;

    private java.lang.String description;

    private java.lang.String docTypeId;

    private java.lang.String docTypeNameAr;

    private java.lang.String docTypeNameEn;

    private java.lang.String fileName;

    private java.lang.String id;

    public Attachment() {
    }

    public Attachment(
           byte[] attachmentBytes,
           java.lang.String dateCreated,
           java.lang.String description,
           java.lang.String docTypeId,
           java.lang.String docTypeNameAr,
           java.lang.String docTypeNameEn,
           java.lang.String fileName,
           java.lang.String id) {
           this.attachmentBytes = attachmentBytes;
           this.dateCreated = dateCreated;
           this.description = description;
           this.docTypeId = docTypeId;
           this.docTypeNameAr = docTypeNameAr;
           this.docTypeNameEn = docTypeNameEn;
           this.fileName = fileName;
           this.id = id;
    }


    /**
     * Gets the attachmentBytes value for this Attachment.
     * 
     * @return attachmentBytes
     */
    public byte[] getAttachmentBytes() {
        return attachmentBytes;
    }


    /**
     * Sets the attachmentBytes value for this Attachment.
     * 
     * @param attachmentBytes
     */
    public void setAttachmentBytes(byte[] attachmentBytes) {
        this.attachmentBytes = attachmentBytes;
    }


    /**
     * Gets the dateCreated value for this Attachment.
     * 
     * @return dateCreated
     */
    public java.lang.String getDateCreated() {
        return dateCreated;
    }


    /**
     * Sets the dateCreated value for this Attachment.
     * 
     * @param dateCreated
     */
    public void setDateCreated(java.lang.String dateCreated) {
        this.dateCreated = dateCreated;
    }


    /**
     * Gets the description value for this Attachment.
     * 
     * @return description
     */
    public java.lang.String getDescription() {
        return description;
    }


    /**
     * Sets the description value for this Attachment.
     * 
     * @param description
     */
    public void setDescription(java.lang.String description) {
        this.description = description;
    }


    /**
     * Gets the docTypeId value for this Attachment.
     * 
     * @return docTypeId
     */
    public java.lang.String getDocTypeId() {
        return docTypeId;
    }


    /**
     * Sets the docTypeId value for this Attachment.
     * 
     * @param docTypeId
     */
    public void setDocTypeId(java.lang.String docTypeId) {
        this.docTypeId = docTypeId;
    }


    /**
     * Gets the docTypeNameAr value for this Attachment.
     * 
     * @return docTypeNameAr
     */
    public java.lang.String getDocTypeNameAr() {
        return docTypeNameAr;
    }


    /**
     * Sets the docTypeNameAr value for this Attachment.
     * 
     * @param docTypeNameAr
     */
    public void setDocTypeNameAr(java.lang.String docTypeNameAr) {
        this.docTypeNameAr = docTypeNameAr;
    }


    /**
     * Gets the docTypeNameEn value for this Attachment.
     * 
     * @return docTypeNameEn
     */
    public java.lang.String getDocTypeNameEn() {
        return docTypeNameEn;
    }


    /**
     * Sets the docTypeNameEn value for this Attachment.
     * 
     * @param docTypeNameEn
     */
    public void setDocTypeNameEn(java.lang.String docTypeNameEn) {
        this.docTypeNameEn = docTypeNameEn;
    }


    /**
     * Gets the fileName value for this Attachment.
     * 
     * @return fileName
     */
    public java.lang.String getFileName() {
        return fileName;
    }


    /**
     * Sets the fileName value for this Attachment.
     * 
     * @param fileName
     */
    public void setFileName(java.lang.String fileName) {
        this.fileName = fileName;
    }


    /**
     * Gets the id value for this Attachment.
     * 
     * @return id
     */
    public java.lang.String getId() {
        return id;
    }


    /**
     * Sets the id value for this Attachment.
     * 
     * @param id
     */
    public void setId(java.lang.String id) {
        this.id = id;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Attachment)) return false;
        Attachment other = (Attachment) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.attachmentBytes==null && other.getAttachmentBytes()==null) || 
             (this.attachmentBytes!=null &&
              java.util.Arrays.equals(this.attachmentBytes, other.getAttachmentBytes()))) &&
            ((this.dateCreated==null && other.getDateCreated()==null) || 
             (this.dateCreated!=null &&
              this.dateCreated.equals(other.getDateCreated()))) &&
            ((this.description==null && other.getDescription()==null) || 
             (this.description!=null &&
              this.description.equals(other.getDescription()))) &&
            ((this.docTypeId==null && other.getDocTypeId()==null) || 
             (this.docTypeId!=null &&
              this.docTypeId.equals(other.getDocTypeId()))) &&
            ((this.docTypeNameAr==null && other.getDocTypeNameAr()==null) || 
             (this.docTypeNameAr!=null &&
              this.docTypeNameAr.equals(other.getDocTypeNameAr()))) &&
            ((this.docTypeNameEn==null && other.getDocTypeNameEn()==null) || 
             (this.docTypeNameEn!=null &&
              this.docTypeNameEn.equals(other.getDocTypeNameEn()))) &&
            ((this.fileName==null && other.getFileName()==null) || 
             (this.fileName!=null &&
              this.fileName.equals(other.getFileName()))) &&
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
        if (getAttachmentBytes() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAttachmentBytes());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAttachmentBytes(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getDateCreated() != null) {
            _hashCode += getDateCreated().hashCode();
        }
        if (getDescription() != null) {
            _hashCode += getDescription().hashCode();
        }
        if (getDocTypeId() != null) {
            _hashCode += getDocTypeId().hashCode();
        }
        if (getDocTypeNameAr() != null) {
            _hashCode += getDocTypeNameAr().hashCode();
        }
        if (getDocTypeNameEn() != null) {
            _hashCode += getDocTypeNameEn().hashCode();
        }
        if (getFileName() != null) {
            _hashCode += getFileName().hashCode();
        }
        if (getId() != null) {
            _hashCode += getId().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Attachment.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "attachment"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachmentBytes");
        elemField.setXmlName(new javax.xml.namespace.QName("", "attachmentBytes"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "base64Binary"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dateCreated");
        elemField.setXmlName(new javax.xml.namespace.QName("", "dateCreated"));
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
        elemField.setFieldName("docTypeId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "docTypeId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docTypeNameAr");
        elemField.setXmlName(new javax.xml.namespace.QName("", "docTypeNameAr"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docTypeNameEn");
        elemField.setXmlName(new javax.xml.namespace.QName("", "docTypeNameEn"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("fileName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "fileName"));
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
