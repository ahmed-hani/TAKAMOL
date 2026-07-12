/**
 * IncidentManagementCTSKeysType.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS;

public class IncidentManagementCTSKeysType  implements java.io.Serializable {
    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType incidentID;
    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contact;

    private java.lang.String query;  // attribute

    private java.lang.Long updatecounter;  // attribute

    public IncidentManagementCTSKeysType() {
    }

    public IncidentManagementCTSKeysType(
           es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType incidentID,
           es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contact,
           java.lang.String query,
           java.lang.Long updatecounter) {
           this.incidentID = incidentID;
           this.setContact(contact);
           this.query = query;
           this.updatecounter = updatecounter;
    }


    /**
     * Gets the incidentID value for this IncidentManagementCTSKeysType.
     * 
     * @return incidentID
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getIncidentID() {
        return incidentID;
    }


    /**
     * Sets the incidentID value for this IncidentManagementCTSKeysType.
     * 
     * @param incidentID
     */
    public void setIncidentID(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType incidentID) {
        this.incidentID = incidentID;
    }


    /**
     * Gets the query value for this IncidentManagementCTSKeysType.
     * 
     * @return query
     */
    public java.lang.String getQuery() {
        return query;
    }


    /**
     * Sets the query value for this IncidentManagementCTSKeysType.
     * 
     * @param query
     */
    public void setQuery(java.lang.String query) {
        this.query = query;
    }


    /**
     * Gets the updatecounter value for this IncidentManagementCTSKeysType.
     * 
     * @return updatecounter
     */
    public java.lang.Long getUpdatecounter() {
        return updatecounter;
    }


    /**
     * Sets the updatecounter value for this IncidentManagementCTSKeysType.
     * 
     * @param updatecounter
     */
    public void setUpdatecounter(java.lang.Long updatecounter) {
        this.updatecounter = updatecounter;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IncidentManagementCTSKeysType)) return false;
        IncidentManagementCTSKeysType other = (IncidentManagementCTSKeysType) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.incidentID==null && other.getIncidentID()==null) || 
             (this.incidentID!=null &&
              this.incidentID.equals(other.getIncidentID()))) &&
            ((this.contact==null && other.getContact()==null) || 
            		(this.contact!=null &&
            		this.contact.equals(other.getContact()))) &&
            ((this.query==null && other.getQuery()==null) || 
             (this.query!=null &&
              this.query.equals(other.getQuery()))) &&
            ((this.updatecounter==null && other.getUpdatecounter()==null) || 
             (this.updatecounter!=null &&
              this.updatecounter.equals(other.getUpdatecounter())));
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
        if (getIncidentID() != null) {
            _hashCode += getIncidentID().hashCode();
        }
        if (getContact() != null) {
        	_hashCode += getContact().hashCode();
        }
        if (getQuery() != null) {
            _hashCode += getQuery().hashCode();
        }
        if (getUpdatecounter() != null) {
            _hashCode += getUpdatecounter().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IncidentManagementCTSKeysType.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTSKeysType"));
        org.apache.axis.description.AttributeDesc attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("query");
        attrField.setXmlName(new javax.xml.namespace.QName("", "query"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("updatecounter");
        attrField.setXmlName(new javax.xml.namespace.QName("", "updatecounter"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "long"));
        typeDesc.addFieldDesc(attrField);
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incidentID");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contact");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "Contact"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType"));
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

	public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType getContact() {
		return contact;
	}

	public void setContact(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType contact) {
		this.contact = contact;
	}

}
