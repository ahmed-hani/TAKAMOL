/**
 * Contact.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Contact  extends es.ws.DataElement  implements java.io.Serializable {
    private java.lang.String email;

    private java.lang.String phone;

    private java.lang.String mobile;

    private java.lang.String positionId;

    private java.lang.String jobTitle;

    private java.lang.String nationalNumber;

    private java.lang.String employeeNumber;

    private java.lang.String usercode;

    private java.lang.String defaulDepName;

    private java.lang.String defaulDepId;

    private java.lang.String dsSMSVal;

    public Contact() {
    }

    public Contact(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String code,
           int active,
           java.lang.String email,
           java.lang.String phone,
           java.lang.String mobile,
           java.lang.String positionId,
           java.lang.String jobTitle,
           java.lang.String nationalNumber,
           java.lang.String employeeNumber,
           java.lang.String usercode,
           java.lang.String defaulDepName,
           java.lang.String defaulDepId,
           java.lang.String dsSMSVal) {
        super(
            id,
            name_ar,
            name_en,
            code,
            active);
        this.email = email;
        this.phone = phone;
        this.mobile = mobile;
        this.positionId = positionId;
        this.jobTitle = jobTitle;
        this.nationalNumber = nationalNumber;
        this.employeeNumber = employeeNumber;
        this.usercode = usercode;
        this.defaulDepName = defaulDepName;
        this.defaulDepId = defaulDepId;
        this.dsSMSVal = dsSMSVal;
    }


    /**
     * Gets the email value for this Contact.
     * 
     * @return email
     */
    public java.lang.String getEmail() {
        return email;
    }


    /**
     * Sets the email value for this Contact.
     * 
     * @param email
     */
    public void setEmail(java.lang.String email) {
        this.email = email;
    }


    /**
     * Gets the phone value for this Contact.
     * 
     * @return phone
     */
    public java.lang.String getPhone() {
        return phone;
    }


    /**
     * Sets the phone value for this Contact.
     * 
     * @param phone
     */
    public void setPhone(java.lang.String phone) {
        this.phone = phone;
    }


    /**
     * Gets the mobile value for this Contact.
     * 
     * @return mobile
     */
    public java.lang.String getMobile() {
        return mobile;
    }


    /**
     * Sets the mobile value for this Contact.
     * 
     * @param mobile
     */
    public void setMobile(java.lang.String mobile) {
        this.mobile = mobile;
    }


    /**
     * Gets the positionId value for this Contact.
     * 
     * @return positionId
     */
    public java.lang.String getPositionId() {
        return positionId;
    }


    /**
     * Sets the positionId value for this Contact.
     * 
     * @param positionId
     */
    public void setPositionId(java.lang.String positionId) {
        this.positionId = positionId;
    }


    /**
     * Gets the jobTitle value for this Contact.
     * 
     * @return jobTitle
     */
    public java.lang.String getJobTitle() {
        return jobTitle;
    }


    /**
     * Sets the jobTitle value for this Contact.
     * 
     * @param jobTitle
     */
    public void setJobTitle(java.lang.String jobTitle) {
        this.jobTitle = jobTitle;
    }


    /**
     * Gets the nationalNumber value for this Contact.
     * 
     * @return nationalNumber
     */
    public java.lang.String getNationalNumber() {
        return nationalNumber;
    }


    /**
     * Sets the nationalNumber value for this Contact.
     * 
     * @param nationalNumber
     */
    public void setNationalNumber(java.lang.String nationalNumber) {
        this.nationalNumber = nationalNumber;
    }


    /**
     * Gets the employeeNumber value for this Contact.
     * 
     * @return employeeNumber
     */
    public java.lang.String getEmployeeNumber() {
        return employeeNumber;
    }


    /**
     * Sets the employeeNumber value for this Contact.
     * 
     * @param employeeNumber
     */
    public void setEmployeeNumber(java.lang.String employeeNumber) {
        this.employeeNumber = employeeNumber;
    }


    /**
     * Gets the usercode value for this Contact.
     * 
     * @return usercode
     */
    public java.lang.String getUsercode() {
        return usercode;
    }


    /**
     * Sets the usercode value for this Contact.
     * 
     * @param usercode
     */
    public void setUsercode(java.lang.String usercode) {
        this.usercode = usercode;
    }


    /**
     * Gets the defaulDepName value for this Contact.
     * 
     * @return defaulDepName
     */
    public java.lang.String getDefaulDepName() {
        return defaulDepName;
    }


    /**
     * Sets the defaulDepName value for this Contact.
     * 
     * @param defaulDepName
     */
    public void setDefaulDepName(java.lang.String defaulDepName) {
        this.defaulDepName = defaulDepName;
    }


    /**
     * Gets the defaulDepId value for this Contact.
     * 
     * @return defaulDepId
     */
    public java.lang.String getDefaulDepId() {
        return defaulDepId;
    }


    /**
     * Sets the defaulDepId value for this Contact.
     * 
     * @param defaulDepId
     */
    public void setDefaulDepId(java.lang.String defaulDepId) {
        this.defaulDepId = defaulDepId;
    }


    /**
     * Gets the dsSMSVal value for this Contact.
     * 
     * @return dsSMSVal
     */
    public java.lang.String getDsSMSVal() {
        return dsSMSVal;
    }


    /**
     * Sets the dsSMSVal value for this Contact.
     * 
     * @param dsSMSVal
     */
    public void setDsSMSVal(java.lang.String dsSMSVal) {
        this.dsSMSVal = dsSMSVal;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Contact)) return false;
        Contact other = (Contact) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = super.equals(obj) && 
            ((this.email==null && other.getEmail()==null) || 
             (this.email!=null &&
              this.email.equals(other.getEmail()))) &&
            ((this.phone==null && other.getPhone()==null) || 
             (this.phone!=null &&
              this.phone.equals(other.getPhone()))) &&
            ((this.mobile==null && other.getMobile()==null) || 
             (this.mobile!=null &&
              this.mobile.equals(other.getMobile()))) &&
            ((this.positionId==null && other.getPositionId()==null) || 
             (this.positionId!=null &&
              this.positionId.equals(other.getPositionId()))) &&
            ((this.jobTitle==null && other.getJobTitle()==null) || 
             (this.jobTitle!=null &&
              this.jobTitle.equals(other.getJobTitle()))) &&
            ((this.nationalNumber==null && other.getNationalNumber()==null) || 
             (this.nationalNumber!=null &&
              this.nationalNumber.equals(other.getNationalNumber()))) &&
            ((this.employeeNumber==null && other.getEmployeeNumber()==null) || 
             (this.employeeNumber!=null &&
              this.employeeNumber.equals(other.getEmployeeNumber()))) &&
            ((this.usercode==null && other.getUsercode()==null) || 
             (this.usercode!=null &&
              this.usercode.equals(other.getUsercode()))) &&
            ((this.defaulDepName==null && other.getDefaulDepName()==null) || 
             (this.defaulDepName!=null &&
              this.defaulDepName.equals(other.getDefaulDepName()))) &&
            ((this.defaulDepId==null && other.getDefaulDepId()==null) || 
             (this.defaulDepId!=null &&
              this.defaulDepId.equals(other.getDefaulDepId()))) &&
            ((this.dsSMSVal==null && other.getDsSMSVal()==null) || 
             (this.dsSMSVal!=null &&
              this.dsSMSVal.equals(other.getDsSMSVal())));
        __equalsCalc = null;
        return _equals;
    }

    private boolean __hashCodeCalc = false;
    public synchronized int hashCode() {
        if (__hashCodeCalc) {
            return 0;
        }
        __hashCodeCalc = true;
        int _hashCode = super.hashCode();
        if (getEmail() != null) {
            _hashCode += getEmail().hashCode();
        }
        if (getPhone() != null) {
            _hashCode += getPhone().hashCode();
        }
        if (getMobile() != null) {
            _hashCode += getMobile().hashCode();
        }
        if (getPositionId() != null) {
            _hashCode += getPositionId().hashCode();
        }
        if (getJobTitle() != null) {
            _hashCode += getJobTitle().hashCode();
        }
        if (getNationalNumber() != null) {
            _hashCode += getNationalNumber().hashCode();
        }
        if (getEmployeeNumber() != null) {
            _hashCode += getEmployeeNumber().hashCode();
        }
        if (getUsercode() != null) {
            _hashCode += getUsercode().hashCode();
        }
        if (getDefaulDepName() != null) {
            _hashCode += getDefaulDepName().hashCode();
        }
        if (getDefaulDepId() != null) {
            _hashCode += getDefaulDepId().hashCode();
        }
        if (getDsSMSVal() != null) {
            _hashCode += getDsSMSVal().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Contact.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "contact"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("email");
        elemField.setXmlName(new javax.xml.namespace.QName("", "email"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("phone");
        elemField.setXmlName(new javax.xml.namespace.QName("", "phone"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("mobile");
        elemField.setXmlName(new javax.xml.namespace.QName("", "mobile"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("positionId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "positionId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jobTitle");
        elemField.setXmlName(new javax.xml.namespace.QName("", "jobTitle"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("nationalNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "nationalNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("employeeNumber");
        elemField.setXmlName(new javax.xml.namespace.QName("", "employeeNumber"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("usercode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "usercode"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("defaulDepName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "defaulDepName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("defaulDepId");
        elemField.setXmlName(new javax.xml.namespace.QName("", "defaulDepId"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dsSMSVal");
        elemField.setXmlName(new javax.xml.namespace.QName("", "dsSMSVal"));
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
