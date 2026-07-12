/**
 * RelatedOwnerDataElement.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class RelatedOwnerDataElement  implements java.io.Serializable {
    private java.lang.String related_owner_type_id;

    private java.lang.String owner_type_name_ar;

    private java.lang.String owner_type_name_en;

    private java.lang.String relation_type_id;

    private java.lang.String relation_type_name_ar;

    private java.lang.String relation_type_name_en;

    private java.lang.String relatedOwner_id;

    private java.lang.String relatedOwner_name;

    public RelatedOwnerDataElement() {
    }

    public RelatedOwnerDataElement(
           java.lang.String related_owner_type_id,
           java.lang.String owner_type_name_ar,
           java.lang.String owner_type_name_en,
           java.lang.String relation_type_id,
           java.lang.String relation_type_name_ar,
           java.lang.String relation_type_name_en,
           java.lang.String relatedOwner_id,
           java.lang.String relatedOwner_name) {
           this.related_owner_type_id = related_owner_type_id;
           this.owner_type_name_ar = owner_type_name_ar;
           this.owner_type_name_en = owner_type_name_en;
           this.relation_type_id = relation_type_id;
           this.relation_type_name_ar = relation_type_name_ar;
           this.relation_type_name_en = relation_type_name_en;
           this.relatedOwner_id = relatedOwner_id;
           this.relatedOwner_name = relatedOwner_name;
    }


    /**
     * Gets the related_owner_type_id value for this RelatedOwnerDataElement.
     * 
     * @return related_owner_type_id
     */
    public java.lang.String getRelated_owner_type_id() {
        return related_owner_type_id;
    }


    /**
     * Sets the related_owner_type_id value for this RelatedOwnerDataElement.
     * 
     * @param related_owner_type_id
     */
    public void setRelated_owner_type_id(java.lang.String related_owner_type_id) {
        this.related_owner_type_id = related_owner_type_id;
    }


    /**
     * Gets the owner_type_name_ar value for this RelatedOwnerDataElement.
     * 
     * @return owner_type_name_ar
     */
    public java.lang.String getOwner_type_name_ar() {
        return owner_type_name_ar;
    }


    /**
     * Sets the owner_type_name_ar value for this RelatedOwnerDataElement.
     * 
     * @param owner_type_name_ar
     */
    public void setOwner_type_name_ar(java.lang.String owner_type_name_ar) {
        this.owner_type_name_ar = owner_type_name_ar;
    }


    /**
     * Gets the owner_type_name_en value for this RelatedOwnerDataElement.
     * 
     * @return owner_type_name_en
     */
    public java.lang.String getOwner_type_name_en() {
        return owner_type_name_en;
    }


    /**
     * Sets the owner_type_name_en value for this RelatedOwnerDataElement.
     * 
     * @param owner_type_name_en
     */
    public void setOwner_type_name_en(java.lang.String owner_type_name_en) {
        this.owner_type_name_en = owner_type_name_en;
    }


    /**
     * Gets the relation_type_id value for this RelatedOwnerDataElement.
     * 
     * @return relation_type_id
     */
    public java.lang.String getRelation_type_id() {
        return relation_type_id;
    }


    /**
     * Sets the relation_type_id value for this RelatedOwnerDataElement.
     * 
     * @param relation_type_id
     */
    public void setRelation_type_id(java.lang.String relation_type_id) {
        this.relation_type_id = relation_type_id;
    }


    /**
     * Gets the relation_type_name_ar value for this RelatedOwnerDataElement.
     * 
     * @return relation_type_name_ar
     */
    public java.lang.String getRelation_type_name_ar() {
        return relation_type_name_ar;
    }


    /**
     * Sets the relation_type_name_ar value for this RelatedOwnerDataElement.
     * 
     * @param relation_type_name_ar
     */
    public void setRelation_type_name_ar(java.lang.String relation_type_name_ar) {
        this.relation_type_name_ar = relation_type_name_ar;
    }


    /**
     * Gets the relation_type_name_en value for this RelatedOwnerDataElement.
     * 
     * @return relation_type_name_en
     */
    public java.lang.String getRelation_type_name_en() {
        return relation_type_name_en;
    }


    /**
     * Sets the relation_type_name_en value for this RelatedOwnerDataElement.
     * 
     * @param relation_type_name_en
     */
    public void setRelation_type_name_en(java.lang.String relation_type_name_en) {
        this.relation_type_name_en = relation_type_name_en;
    }


    /**
     * Gets the relatedOwner_id value for this RelatedOwnerDataElement.
     * 
     * @return relatedOwner_id
     */
    public java.lang.String getRelatedOwner_id() {
        return relatedOwner_id;
    }


    /**
     * Sets the relatedOwner_id value for this RelatedOwnerDataElement.
     * 
     * @param relatedOwner_id
     */
    public void setRelatedOwner_id(java.lang.String relatedOwner_id) {
        this.relatedOwner_id = relatedOwner_id;
    }


    /**
     * Gets the relatedOwner_name value for this RelatedOwnerDataElement.
     * 
     * @return relatedOwner_name
     */
    public java.lang.String getRelatedOwner_name() {
        return relatedOwner_name;
    }


    /**
     * Sets the relatedOwner_name value for this RelatedOwnerDataElement.
     * 
     * @param relatedOwner_name
     */
    public void setRelatedOwner_name(java.lang.String relatedOwner_name) {
        this.relatedOwner_name = relatedOwner_name;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof RelatedOwnerDataElement)) return false;
        RelatedOwnerDataElement other = (RelatedOwnerDataElement) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.related_owner_type_id==null && other.getRelated_owner_type_id()==null) || 
             (this.related_owner_type_id!=null &&
              this.related_owner_type_id.equals(other.getRelated_owner_type_id()))) &&
            ((this.owner_type_name_ar==null && other.getOwner_type_name_ar()==null) || 
             (this.owner_type_name_ar!=null &&
              this.owner_type_name_ar.equals(other.getOwner_type_name_ar()))) &&
            ((this.owner_type_name_en==null && other.getOwner_type_name_en()==null) || 
             (this.owner_type_name_en!=null &&
              this.owner_type_name_en.equals(other.getOwner_type_name_en()))) &&
            ((this.relation_type_id==null && other.getRelation_type_id()==null) || 
             (this.relation_type_id!=null &&
              this.relation_type_id.equals(other.getRelation_type_id()))) &&
            ((this.relation_type_name_ar==null && other.getRelation_type_name_ar()==null) || 
             (this.relation_type_name_ar!=null &&
              this.relation_type_name_ar.equals(other.getRelation_type_name_ar()))) &&
            ((this.relation_type_name_en==null && other.getRelation_type_name_en()==null) || 
             (this.relation_type_name_en!=null &&
              this.relation_type_name_en.equals(other.getRelation_type_name_en()))) &&
            ((this.relatedOwner_id==null && other.getRelatedOwner_id()==null) || 
             (this.relatedOwner_id!=null &&
              this.relatedOwner_id.equals(other.getRelatedOwner_id()))) &&
            ((this.relatedOwner_name==null && other.getRelatedOwner_name()==null) || 
             (this.relatedOwner_name!=null &&
              this.relatedOwner_name.equals(other.getRelatedOwner_name())));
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
        if (getRelated_owner_type_id() != null) {
            _hashCode += getRelated_owner_type_id().hashCode();
        }
        if (getOwner_type_name_ar() != null) {
            _hashCode += getOwner_type_name_ar().hashCode();
        }
        if (getOwner_type_name_en() != null) {
            _hashCode += getOwner_type_name_en().hashCode();
        }
        if (getRelation_type_id() != null) {
            _hashCode += getRelation_type_id().hashCode();
        }
        if (getRelation_type_name_ar() != null) {
            _hashCode += getRelation_type_name_ar().hashCode();
        }
        if (getRelation_type_name_en() != null) {
            _hashCode += getRelation_type_name_en().hashCode();
        }
        if (getRelatedOwner_id() != null) {
            _hashCode += getRelatedOwner_id().hashCode();
        }
        if (getRelatedOwner_name() != null) {
            _hashCode += getRelatedOwner_name().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(RelatedOwnerDataElement.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "relatedOwnerDataElement"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("related_owner_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "related_owner_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_type_name_ar");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_type_name_ar"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("owner_type_name_en");
        elemField.setXmlName(new javax.xml.namespace.QName("", "owner_type_name_en"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relation_type_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relation_type_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relation_type_name_ar");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relation_type_name_ar"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relation_type_name_en");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relation_type_name_en"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relatedOwner_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relatedOwner_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("relatedOwner_name");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relatedOwner_name"));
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
