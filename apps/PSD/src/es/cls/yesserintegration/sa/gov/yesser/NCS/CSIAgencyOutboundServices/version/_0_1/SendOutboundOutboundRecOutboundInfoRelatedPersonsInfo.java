/**
 * SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo  implements java.io.Serializable {
    private java.lang.String personFullName;

    private java.lang.String personID;

    private java.lang.String personAddress;

    private java.lang.String personEmail;

    private java.lang.String personMobileNumber;

    public SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo() {
    }

    public SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo(
           java.lang.String personFullName,
           java.lang.String personID,
           java.lang.String personAddress,
           java.lang.String personEmail,
           java.lang.String personMobileNumber) {
           this.personFullName = personFullName;
           this.personID = personID;
           this.personAddress = personAddress;
           this.personEmail = personEmail;
           this.personMobileNumber = personMobileNumber;
    }


    /**
     * Gets the personFullName value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @return personFullName
     */
    public java.lang.String getPersonFullName() {
        return personFullName;
    }


    /**
     * Sets the personFullName value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @param personFullName
     */
    public void setPersonFullName(java.lang.String personFullName) {
        this.personFullName = personFullName;
    }


    /**
     * Gets the personID value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @return personID
     */
    public java.lang.String getPersonID() {
        return personID;
    }


    /**
     * Sets the personID value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @param personID
     */
    public void setPersonID(java.lang.String personID) {
        this.personID = personID;
    }


    /**
     * Gets the personAddress value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @return personAddress
     */
    public java.lang.String getPersonAddress() {
        return personAddress;
    }


    /**
     * Sets the personAddress value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @param personAddress
     */
    public void setPersonAddress(java.lang.String personAddress) {
        this.personAddress = personAddress;
    }


    /**
     * Gets the personEmail value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @return personEmail
     */
    public java.lang.String getPersonEmail() {
        return personEmail;
    }


    /**
     * Sets the personEmail value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @param personEmail
     */
    public void setPersonEmail(java.lang.String personEmail) {
        this.personEmail = personEmail;
    }


    /**
     * Gets the personMobileNumber value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @return personMobileNumber
     */
    public java.lang.String getPersonMobileNumber() {
        return personMobileNumber;
    }


    /**
     * Sets the personMobileNumber value for this SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.
     * 
     * @param personMobileNumber
     */
    public void setPersonMobileNumber(java.lang.String personMobileNumber) {
        this.personMobileNumber = personMobileNumber;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo)) return false;
        SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo other = (SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.personFullName==null && other.getPersonFullName()==null) || 
             (this.personFullName!=null &&
              this.personFullName.equals(other.getPersonFullName()))) &&
            ((this.personID==null && other.getPersonID()==null) || 
             (this.personID!=null &&
              this.personID.equals(other.getPersonID()))) &&
            ((this.personAddress==null && other.getPersonAddress()==null) || 
             (this.personAddress!=null &&
              this.personAddress.equals(other.getPersonAddress()))) &&
            ((this.personEmail==null && other.getPersonEmail()==null) || 
             (this.personEmail!=null &&
              this.personEmail.equals(other.getPersonEmail()))) &&
            ((this.personMobileNumber==null && other.getPersonMobileNumber()==null) || 
             (this.personMobileNumber!=null &&
              this.personMobileNumber.equals(other.getPersonMobileNumber())));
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
        if (getPersonFullName() != null) {
            _hashCode += getPersonFullName().hashCode();
        }
        if (getPersonID() != null) {
            _hashCode += getPersonID().hashCode();
        }
        if (getPersonAddress() != null) {
            _hashCode += getPersonAddress().hashCode();
        }
        if (getPersonEmail() != null) {
            _hashCode += getPersonEmail().hashCode();
        }
        if (getPersonMobileNumber() != null) {
            _hashCode += getPersonMobileNumber().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(SendOutboundOutboundRecOutboundInfoRelatedPersonsInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", ">>>>SendOutbound>OutboundRec>OutboundInfo>RelatedPersonsInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("personFullName");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "PersonFullName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("personID");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "PersonID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("personAddress");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "PersonAddress"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("personEmail");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "PersonEmail"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("personMobileNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1", "PersonMobileNumber"));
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
