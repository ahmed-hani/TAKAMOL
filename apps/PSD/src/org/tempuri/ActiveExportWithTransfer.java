/**
 * ActiveExportWithTransfer.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class ActiveExportWithTransfer  implements java.io.Serializable {
    private java.lang.String userName;

    private java.lang.String password;

    private java.lang.String departmentID;

    private java.lang.String actionByUser;

    private java.lang.String documentNumber;

    private int copyNumber;

    private es.ws.WsIncomingDocumentInfo incomingDocumentInfo;

    private es.ws.WsTransferInfo transferInfo;

    private java.lang.String publicNote;

    private java.lang.String privateNote;

    private es.ws.Attachment[] attachments;

    public ActiveExportWithTransfer() {
    }

    public ActiveExportWithTransfer(
           java.lang.String userName,
           java.lang.String password,
           java.lang.String departmentID,
           java.lang.String actionByUser,
           java.lang.String documentNumber,
           int copyNumber,
           es.ws.WsIncomingDocumentInfo incomingDocumentInfo,
           es.ws.WsTransferInfo transferInfo,
           java.lang.String publicNote,
           java.lang.String privateNote,
           es.ws.Attachment[] attachments) {
           this.userName = userName;
           this.password = password;
           this.departmentID = departmentID;
           this.actionByUser = actionByUser;
           this.documentNumber = documentNumber;
           this.copyNumber = copyNumber;
           this.incomingDocumentInfo = incomingDocumentInfo;
           this.transferInfo = transferInfo;
           this.publicNote = publicNote;
           this.privateNote = privateNote;
           this.attachments = attachments;
    }


    /**
     * Gets the userName value for this ActiveExportWithTransfer.
     * 
     * @return userName
     */
    public java.lang.String getUserName() {
        return userName;
    }


    /**
     * Sets the userName value for this ActiveExportWithTransfer.
     * 
     * @param userName
     */
    public void setUserName(java.lang.String userName) {
        this.userName = userName;
    }


    /**
     * Gets the password value for this ActiveExportWithTransfer.
     * 
     * @return password
     */
    public java.lang.String getPassword() {
        return password;
    }


    /**
     * Sets the password value for this ActiveExportWithTransfer.
     * 
     * @param password
     */
    public void setPassword(java.lang.String password) {
        this.password = password;
    }


    /**
     * Gets the departmentID value for this ActiveExportWithTransfer.
     * 
     * @return departmentID
     */
    public java.lang.String getDepartmentID() {
        return departmentID;
    }


    /**
     * Sets the departmentID value for this ActiveExportWithTransfer.
     * 
     * @param departmentID
     */
    public void setDepartmentID(java.lang.String departmentID) {
        this.departmentID = departmentID;
    }


    /**
     * Gets the actionByUser value for this ActiveExportWithTransfer.
     * 
     * @return actionByUser
     */
    public java.lang.String getActionByUser() {
        return actionByUser;
    }


    /**
     * Sets the actionByUser value for this ActiveExportWithTransfer.
     * 
     * @param actionByUser
     */
    public void setActionByUser(java.lang.String actionByUser) {
        this.actionByUser = actionByUser;
    }


    /**
     * Gets the documentNumber value for this ActiveExportWithTransfer.
     * 
     * @return documentNumber
     */
    public java.lang.String getDocumentNumber() {
        return documentNumber;
    }


    /**
     * Sets the documentNumber value for this ActiveExportWithTransfer.
     * 
     * @param documentNumber
     */
    public void setDocumentNumber(java.lang.String documentNumber) {
        this.documentNumber = documentNumber;
    }


    /**
     * Gets the copyNumber value for this ActiveExportWithTransfer.
     * 
     * @return copyNumber
     */
    public int getCopyNumber() {
        return copyNumber;
    }


    /**
     * Sets the copyNumber value for this ActiveExportWithTransfer.
     * 
     * @param copyNumber
     */
    public void setCopyNumber(int copyNumber) {
        this.copyNumber = copyNumber;
    }


    /**
     * Gets the incomingDocumentInfo value for this ActiveExportWithTransfer.
     * 
     * @return incomingDocumentInfo
     */
    public es.ws.WsIncomingDocumentInfo getIncomingDocumentInfo() {
        return incomingDocumentInfo;
    }


    /**
     * Sets the incomingDocumentInfo value for this ActiveExportWithTransfer.
     * 
     * @param incomingDocumentInfo
     */
    public void setIncomingDocumentInfo(es.ws.WsIncomingDocumentInfo incomingDocumentInfo) {
        this.incomingDocumentInfo = incomingDocumentInfo;
    }


    /**
     * Gets the transferInfo value for this ActiveExportWithTransfer.
     * 
     * @return transferInfo
     */
    public es.ws.WsTransferInfo getTransferInfo() {
        return transferInfo;
    }


    /**
     * Sets the transferInfo value for this ActiveExportWithTransfer.
     * 
     * @param transferInfo
     */
    public void setTransferInfo(es.ws.WsTransferInfo transferInfo) {
        this.transferInfo = transferInfo;
    }


    /**
     * Gets the publicNote value for this ActiveExportWithTransfer.
     * 
     * @return publicNote
     */
    public java.lang.String getPublicNote() {
        return publicNote;
    }


    /**
     * Sets the publicNote value for this ActiveExportWithTransfer.
     * 
     * @param publicNote
     */
    public void setPublicNote(java.lang.String publicNote) {
        this.publicNote = publicNote;
    }


    /**
     * Gets the privateNote value for this ActiveExportWithTransfer.
     * 
     * @return privateNote
     */
    public java.lang.String getPrivateNote() {
        return privateNote;
    }


    /**
     * Sets the privateNote value for this ActiveExportWithTransfer.
     * 
     * @param privateNote
     */
    public void setPrivateNote(java.lang.String privateNote) {
        this.privateNote = privateNote;
    }


    /**
     * Gets the attachments value for this ActiveExportWithTransfer.
     * 
     * @return attachments
     */
    public es.ws.Attachment[] getAttachments() {
        return attachments;
    }


    /**
     * Sets the attachments value for this ActiveExportWithTransfer.
     * 
     * @param attachments
     */
    public void setAttachments(es.ws.Attachment[] attachments) {
        this.attachments = attachments;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ActiveExportWithTransfer)) return false;
        ActiveExportWithTransfer other = (ActiveExportWithTransfer) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.userName==null && other.getUserName()==null) || 
             (this.userName!=null &&
              this.userName.equals(other.getUserName()))) &&
            ((this.password==null && other.getPassword()==null) || 
             (this.password!=null &&
              this.password.equals(other.getPassword()))) &&
            ((this.departmentID==null && other.getDepartmentID()==null) || 
             (this.departmentID!=null &&
              this.departmentID.equals(other.getDepartmentID()))) &&
            ((this.actionByUser==null && other.getActionByUser()==null) || 
             (this.actionByUser!=null &&
              this.actionByUser.equals(other.getActionByUser()))) &&
            ((this.documentNumber==null && other.getDocumentNumber()==null) || 
             (this.documentNumber!=null &&
              this.documentNumber.equals(other.getDocumentNumber()))) &&
            this.copyNumber == other.getCopyNumber() &&
            ((this.incomingDocumentInfo==null && other.getIncomingDocumentInfo()==null) || 
             (this.incomingDocumentInfo!=null &&
              this.incomingDocumentInfo.equals(other.getIncomingDocumentInfo()))) &&
            ((this.transferInfo==null && other.getTransferInfo()==null) || 
             (this.transferInfo!=null &&
              this.transferInfo.equals(other.getTransferInfo()))) &&
            ((this.publicNote==null && other.getPublicNote()==null) || 
             (this.publicNote!=null &&
              this.publicNote.equals(other.getPublicNote()))) &&
            ((this.privateNote==null && other.getPrivateNote()==null) || 
             (this.privateNote!=null &&
              this.privateNote.equals(other.getPrivateNote()))) &&
            ((this.attachments==null && other.getAttachments()==null) || 
             (this.attachments!=null &&
              java.util.Arrays.equals(this.attachments, other.getAttachments())));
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
        if (getUserName() != null) {
            _hashCode += getUserName().hashCode();
        }
        if (getPassword() != null) {
            _hashCode += getPassword().hashCode();
        }
        if (getDepartmentID() != null) {
            _hashCode += getDepartmentID().hashCode();
        }
        if (getActionByUser() != null) {
            _hashCode += getActionByUser().hashCode();
        }
        if (getDocumentNumber() != null) {
            _hashCode += getDocumentNumber().hashCode();
        }
        _hashCode += getCopyNumber();
        if (getIncomingDocumentInfo() != null) {
            _hashCode += getIncomingDocumentInfo().hashCode();
        }
        if (getTransferInfo() != null) {
            _hashCode += getTransferInfo().hashCode();
        }
        if (getPublicNote() != null) {
            _hashCode += getPublicNote().hashCode();
        }
        if (getPrivateNote() != null) {
            _hashCode += getPrivateNote().hashCode();
        }
        if (getAttachments() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getAttachments());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getAttachments(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ActiveExportWithTransfer.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", ">ActiveExportWithTransfer"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("userName");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "UserName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("password");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "Password"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("departmentID");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "DepartmentID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("actionByUser");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ActionByUser"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("documentNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "DocumentNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copyNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "CopyNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("incomingDocumentInfo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "IncomingDocumentInfo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "wsIncomingDocumentInfo"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("transferInfo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "TransferInfo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "wsTransferInfo"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("publicNote");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "PublicNote"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("privateNote");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "PrivateNote"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachments");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "Attachments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "attachment"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://tempuri.org/", "attachment"));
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
