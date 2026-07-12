/**
 * WsTransferInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class WsTransferInfo  implements java.io.Serializable {
    private java.lang.String actionId;

    private int copyNumber;

    private java.lang.String delegateFor;

    private java.lang.String documentNumber;

    private java.lang.String isAutoReceive;

    private java.lang.String privateNote;

    private java.lang.String publicNote;

    private es.ws.InternalSendTargetInfo sendTargets;

    public WsTransferInfo() {
    }

    public WsTransferInfo(
           java.lang.String actionId,
           int copyNumber,
           java.lang.String delegateFor,
           java.lang.String documentNumber,
           java.lang.String isAutoReceive,
           java.lang.String privateNote,
           java.lang.String publicNote,
           es.ws.InternalSendTargetInfo sendTargets) {
           this.actionId = actionId;
           this.copyNumber = copyNumber;
           this.delegateFor = delegateFor;
           this.documentNumber = documentNumber;
           this.isAutoReceive = isAutoReceive;
           this.privateNote = privateNote;
           this.publicNote = publicNote;
           this.sendTargets = sendTargets;
    }


    /**
     * Gets the actionId value for this WsTransferInfo.
     * 
     * @return actionId
     */
    public java.lang.String getActionId() {
        return actionId;
    }


    /**
     * Sets the actionId value for this WsTransferInfo.
     * 
     * @param actionId
     */
    public void setActionId(java.lang.String actionId) {
        this.actionId = actionId;
    }


    /**
     * Gets the copyNumber value for this WsTransferInfo.
     * 
     * @return copyNumber
     */
    public int getCopyNumber() {
        return copyNumber;
    }


    /**
     * Sets the copyNumber value for this WsTransferInfo.
     * 
     * @param copyNumber
     */
    public void setCopyNumber(int copyNumber) {
        this.copyNumber = copyNumber;
    }


    /**
     * Gets the delegateFor value for this WsTransferInfo.
     * 
     * @return delegateFor
     */
    public java.lang.String getDelegateFor() {
        return delegateFor;
    }


    /**
     * Sets the delegateFor value for this WsTransferInfo.
     * 
     * @param delegateFor
     */
    public void setDelegateFor(java.lang.String delegateFor) {
        this.delegateFor = delegateFor;
    }


    /**
     * Gets the documentNumber value for this WsTransferInfo.
     * 
     * @return documentNumber
     */
    public java.lang.String getDocumentNumber() {
        return documentNumber;
    }


    /**
     * Sets the documentNumber value for this WsTransferInfo.
     * 
     * @param documentNumber
     */
    public void setDocumentNumber(java.lang.String documentNumber) {
        this.documentNumber = documentNumber;
    }


    /**
     * Gets the isAutoReceive value for this WsTransferInfo.
     * 
     * @return isAutoReceive
     */
    public java.lang.String getIsAutoReceive() {
        return isAutoReceive;
    }


    /**
     * Sets the isAutoReceive value for this WsTransferInfo.
     * 
     * @param isAutoReceive
     */
    public void setIsAutoReceive(java.lang.String isAutoReceive) {
        this.isAutoReceive = isAutoReceive;
    }


    /**
     * Gets the privateNote value for this WsTransferInfo.
     * 
     * @return privateNote
     */
    public java.lang.String getPrivateNote() {
        return privateNote;
    }


    /**
     * Sets the privateNote value for this WsTransferInfo.
     * 
     * @param privateNote
     */
    public void setPrivateNote(java.lang.String privateNote) {
        this.privateNote = privateNote;
    }


    /**
     * Gets the publicNote value for this WsTransferInfo.
     * 
     * @return publicNote
     */
    public java.lang.String getPublicNote() {
        return publicNote;
    }


    /**
     * Sets the publicNote value for this WsTransferInfo.
     * 
     * @param publicNote
     */
    public void setPublicNote(java.lang.String publicNote) {
        this.publicNote = publicNote;
    }


    /**
     * Gets the sendTargets value for this WsTransferInfo.
     * 
     * @return sendTargets
     */
    public es.ws.InternalSendTargetInfo getSendTargets() {
        return sendTargets;
    }


    /**
     * Sets the sendTargets value for this WsTransferInfo.
     * 
     * @param sendTargets
     */
    public void setSendTargets(es.ws.InternalSendTargetInfo sendTargets) {
        this.sendTargets = sendTargets;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof WsTransferInfo)) return false;
        WsTransferInfo other = (WsTransferInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.actionId==null && other.getActionId()==null) || 
             (this.actionId!=null &&
              this.actionId.equals(other.getActionId()))) &&
            this.copyNumber == other.getCopyNumber() &&
            ((this.delegateFor==null && other.getDelegateFor()==null) || 
             (this.delegateFor!=null &&
              this.delegateFor.equals(other.getDelegateFor()))) &&
            ((this.documentNumber==null && other.getDocumentNumber()==null) || 
             (this.documentNumber!=null &&
              this.documentNumber.equals(other.getDocumentNumber()))) &&
            ((this.isAutoReceive==null && other.getIsAutoReceive()==null) || 
             (this.isAutoReceive!=null &&
              this.isAutoReceive.equals(other.getIsAutoReceive()))) &&
            ((this.privateNote==null && other.getPrivateNote()==null) || 
             (this.privateNote!=null &&
              this.privateNote.equals(other.getPrivateNote()))) &&
            ((this.publicNote==null && other.getPublicNote()==null) || 
             (this.publicNote!=null &&
              this.publicNote.equals(other.getPublicNote()))) &&
            ((this.sendTargets==null && other.getSendTargets()==null) || 
             (this.sendTargets!=null &&
              this.sendTargets.equals(other.getSendTargets())));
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
        if (getActionId() != null) {
            _hashCode += getActionId().hashCode();
        }
        _hashCode += getCopyNumber();
        if (getDelegateFor() != null) {
            _hashCode += getDelegateFor().hashCode();
        }
        if (getDocumentNumber() != null) {
            _hashCode += getDocumentNumber().hashCode();
        }
        if (getIsAutoReceive() != null) {
            _hashCode += getIsAutoReceive().hashCode();
        }
        if (getPrivateNote() != null) {
            _hashCode += getPrivateNote().hashCode();
        }
        if (getPublicNote() != null) {
            _hashCode += getPublicNote().hashCode();
        }
        if (getSendTargets() != null) {
            _hashCode += getSendTargets().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(WsTransferInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "wsTransferInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("actionId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "actionId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copyNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "copyNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("delegateFor");
        elemField.setXmlName(new javax.xml.namespace.QName("", "delegateFor"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "documentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("isAutoReceive");
        elemField.setXmlName(new javax.xml.namespace.QName("", "isAutoReceive"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("privateNote");
        elemField.setXmlName(new javax.xml.namespace.QName("", "privateNote"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("publicNote");
        elemField.setXmlName(new javax.xml.namespace.QName("", "publicNote"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sendTargets");
        elemField.setXmlName(new javax.xml.namespace.QName("", "sendTargets"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "internalSendTargetInfo"));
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
