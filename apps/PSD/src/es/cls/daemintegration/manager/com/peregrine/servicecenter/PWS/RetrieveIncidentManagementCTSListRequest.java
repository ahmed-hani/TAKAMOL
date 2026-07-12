/**
 * RetrieveIncidentManagementCTSKeysListRequest.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS;

public class RetrieveIncidentManagementCTSListRequest  implements java.io.Serializable {
    private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSKeysType keys;

    private java.lang.Boolean attachmentInfo;  // attribute

    private java.lang.Boolean attachmentData;  // attribute

    private java.lang.Boolean ignoreEmptyElements;  // attribute

    private java.lang.Boolean updatecounter;  // attribute

    private java.lang.String handle;  // attribute

    private java.lang.Long count;  // attribute

    private java.lang.Long start;  // attribute
    private java.lang.Long attachmentType;  // attribute

    public RetrieveIncidentManagementCTSListRequest() {
    }

    public RetrieveIncidentManagementCTSListRequest(
           es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSKeysType keys,
           java.lang.Boolean attachmentInfo,
           java.lang.Boolean attachmentData,
           java.lang.Boolean ignoreEmptyElements,
           java.lang.Boolean updatecounter,
           java.lang.String handle,
           java.lang.Long count,
           java.lang.Long start,
           java.lang.Long attachmentType) {
           this.keys = keys;
           this.attachmentInfo = attachmentInfo;
           this.attachmentData = attachmentData;
           this.ignoreEmptyElements = ignoreEmptyElements;
           this.updatecounter = updatecounter;
           this.handle = handle;
           this.count = count;
           this.start = start;
           this.attachmentType = attachmentType;
    }


    /**
     * Gets the model value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return model
     */
    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSKeysType getKeys() {
        return keys;
    }


    /**
     * Sets the model value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param model
     */
    public void setKeys(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSKeysType keys) {
        this.keys = keys;
    }


    /**
     * Gets the attachmentInfo value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return attachmentInfo
     */
    public java.lang.Boolean getAttachmentInfo() {
        return attachmentInfo;
    }


    /**
     * Sets the attachmentInfo value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param attachmentInfo
     */
    public void setAttachmentInfo(java.lang.Boolean attachmentInfo) {
        this.attachmentInfo = attachmentInfo;
    }


    /**
     * Gets the attachmentData value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return attachmentData
     */
    public java.lang.Boolean getAttachmentData() {
        return attachmentData;
    }


    /**
     * Sets the attachmentData value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param attachmentData
     */
    public void setAttachmentData(java.lang.Boolean attachmentData) {
        this.attachmentData = attachmentData;
    }


    /**
     * Gets the ignoreEmptyElements value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return ignoreEmptyElements
     */
    public java.lang.Boolean getIgnoreEmptyElements() {
        return ignoreEmptyElements;
    }


    /**
     * Sets the ignoreEmptyElements value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param ignoreEmptyElements
     */
    public void setIgnoreEmptyElements(java.lang.Boolean ignoreEmptyElements) {
        this.ignoreEmptyElements = ignoreEmptyElements;
    }


    /**
     * Gets the updatecounter value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return updatecounter
     */
    public java.lang.Boolean getUpdatecounter() {
        return updatecounter;
    }


    /**
     * Sets the updatecounter value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param updatecounter
     */
    public void setUpdatecounter(java.lang.Boolean updatecounter) {
        this.updatecounter = updatecounter;
    }


    /**
     * Gets the handle value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return handle
     */
    public java.lang.String getHandle() {
        return handle;
    }


    /**
     * Sets the handle value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param handle
     */
    public void setHandle(java.lang.String handle) {
        this.handle = handle;
    }


    /**
     * Gets the count value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return count
     */
    public java.lang.Long getCount() {
        return count;
    }


    /**
     * Sets the count value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param count
     */
    public void setCount(java.lang.Long count) {
        this.count = count;
    }


    /**
     * Gets the start value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @return start
     */
    public java.lang.Long getStart() {
        return start;
    }


    /**
     * Sets the start value for this RetrieveIncidentManagementCTSKeysListRequest.
     * 
     * @param start
     */
    public void setStart(java.lang.Long start) {
        this.start = start;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof RetrieveIncidentManagementCTSListRequest)) return false;
        RetrieveIncidentManagementCTSListRequest other = (RetrieveIncidentManagementCTSListRequest) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.keys==null && other.getKeys()==null) || 
             (this.keys!=null &&
              this.keys.equals(other.getKeys()))) &&
            ((this.attachmentInfo==null && other.getAttachmentInfo()==null) || 
             (this.attachmentInfo!=null &&
              this.attachmentInfo.equals(other.getAttachmentInfo()))) &&
            ((this.attachmentData==null && other.getAttachmentData()==null) || 
             (this.attachmentData!=null &&
              this.attachmentData.equals(other.getAttachmentData()))) &&
            ((this.ignoreEmptyElements==null && other.getIgnoreEmptyElements()==null) || 
             (this.ignoreEmptyElements!=null &&
              this.ignoreEmptyElements.equals(other.getIgnoreEmptyElements()))) &&
            ((this.updatecounter==null && other.getUpdatecounter()==null) || 
             (this.updatecounter!=null &&
              this.updatecounter.equals(other.getUpdatecounter()))) &&
            ((this.handle==null && other.getHandle()==null) || 
             (this.handle!=null &&
              this.handle.equals(other.getHandle()))) &&
            ((this.count==null && other.getCount()==null) || 
             (this.count!=null &&
              this.count.equals(other.getCount()))) &&
            ((this.attachmentType==null && other.getAttachmentType()==null) || 
            		(this.attachmentType!=null &&
            		this.attachmentType.equals(other.getAttachmentType()))) &&
            ((this.start==null && other.getStart()==null) || 
             (this.start!=null &&
              this.start.equals(other.getStart())));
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
        if (getKeys() != null) {
            _hashCode += getKeys().hashCode();
        }
        if (getAttachmentInfo() != null) {
            _hashCode += getAttachmentInfo().hashCode();
        }
        if (getAttachmentData() != null) {
            _hashCode += getAttachmentData().hashCode();
        }
        if (getIgnoreEmptyElements() != null) {
            _hashCode += getIgnoreEmptyElements().hashCode();
        }
        if (getUpdatecounter() != null) {
            _hashCode += getUpdatecounter().hashCode();
        }
        if (getHandle() != null) {
            _hashCode += getHandle().hashCode();
        }
        if (getCount() != null) {
            _hashCode += getCount().hashCode();
        }
        if (getStart() != null) {
            _hashCode += getStart().hashCode();
        }
        if (getAttachmentType() != null) {
        	_hashCode += getAttachmentType().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(RetrieveIncidentManagementCTSListRequest.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSListRequest"));
        org.apache.axis.description.AttributeDesc attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("attachmentInfo");
        attrField.setXmlName(new javax.xml.namespace.QName("", "attachmentInfo"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("attachmentData");
        attrField.setXmlName(new javax.xml.namespace.QName("", "attachmentData"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("ignoreEmptyElements");
        attrField.setXmlName(new javax.xml.namespace.QName("", "ignoreEmptyElements"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("updatecounter");
        attrField.setXmlName(new javax.xml.namespace.QName("", "updatecounter"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("handle");
        attrField.setXmlName(new javax.xml.namespace.QName("", "handle"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("count");
        attrField.setXmlName(new javax.xml.namespace.QName("", "count"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "long"));
        typeDesc.addFieldDesc(attrField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("start");
        attrField.setXmlName(new javax.xml.namespace.QName("", "start"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "long"));
        typeDesc.addFieldDesc(attrField);
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("keys");
        elemField.setXmlName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "keys"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTSKeysType"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        attrField = new org.apache.axis.description.AttributeDesc();
        attrField.setFieldName("attachmentType");
        attrField.setXmlName(new javax.xml.namespace.QName("", "attachmentType"));
        attrField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "long"));
        typeDesc.addFieldDesc(attrField);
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

	public java.lang.Long getAttachmentType() {
		return attachmentType;
	}

	public void setAttachmentType(java.lang.Long attachmentType) {
		this.attachmentType = attachmentType;
	}

}
