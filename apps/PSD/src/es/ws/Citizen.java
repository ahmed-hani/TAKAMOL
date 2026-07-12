/**
 * Citizen.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Citizen  implements java.io.Serializable {
    private java.lang.String active;

    private java.lang.String address;

    private es.ws.Attachment attachment;

    private java.lang.String creation_date;

    private java.lang.String dateOfBirth;

    private java.lang.String dateOfBirthHijri;

    private java.lang.String email;

    private java.lang.String familyName;

    private java.lang.String firstName;

    private java.lang.String forthName;

    private java.lang.String gender_id;

    private java.lang.String id;

    private java.lang.String identity_expairy_date;

    private java.lang.String identity_expairy_date_hijri;

    private java.lang.String identity_issue_date;

    private java.lang.String identity_issue_date_hijri;

    private java.lang.String identity_issue_place_id;

    private java.lang.String identity_number;

    private java.lang.String is_blocked;

    private java.lang.String mobile;

    private java.lang.String nationality_id;

    private java.lang.String passport_no;

    private java.lang.String password;

    private java.lang.String secondName;

    private java.lang.String thirdName;

    private java.lang.String username;

    public Citizen() {
    }

    public Citizen(
           java.lang.String active,
           java.lang.String address,
           es.ws.Attachment attachment,
           java.lang.String creation_date,
           java.lang.String dateOfBirth,
           java.lang.String dateOfBirthHijri,
           java.lang.String email,
           java.lang.String familyName,
           java.lang.String firstName,
           java.lang.String forthName,
           java.lang.String gender_id,
           java.lang.String id,
           java.lang.String identity_expairy_date,
           java.lang.String identity_expairy_date_hijri,
           java.lang.String identity_issue_date,
           java.lang.String identity_issue_date_hijri,
           java.lang.String identity_issue_place_id,
           java.lang.String identity_number,
           java.lang.String is_blocked,
           java.lang.String mobile,
           java.lang.String nationality_id,
           java.lang.String passport_no,
           java.lang.String password,
           java.lang.String secondName,
           java.lang.String thirdName,
           java.lang.String username) {
           this.active = active;
           this.address = address;
           this.attachment = attachment;
           this.creation_date = creation_date;
           this.dateOfBirth = dateOfBirth;
           this.dateOfBirthHijri = dateOfBirthHijri;
           this.email = email;
           this.familyName = familyName;
           this.firstName = firstName;
           this.forthName = forthName;
           this.gender_id = gender_id;
           this.id = id;
           this.identity_expairy_date = identity_expairy_date;
           this.identity_expairy_date_hijri = identity_expairy_date_hijri;
           this.identity_issue_date = identity_issue_date;
           this.identity_issue_date_hijri = identity_issue_date_hijri;
           this.identity_issue_place_id = identity_issue_place_id;
           this.identity_number = identity_number;
           this.is_blocked = is_blocked;
           this.mobile = mobile;
           this.nationality_id = nationality_id;
           this.passport_no = passport_no;
           this.password = password;
           this.secondName = secondName;
           this.thirdName = thirdName;
           this.username = username;
    }


    /**
     * Gets the active value for this Citizen.
     * 
     * @return active
     */
    public java.lang.String getActive() {
        return active;
    }


    /**
     * Sets the active value for this Citizen.
     * 
     * @param active
     */
    public void setActive(java.lang.String active) {
        this.active = active;
    }


    /**
     * Gets the address value for this Citizen.
     * 
     * @return address
     */
    public java.lang.String getAddress() {
        return address;
    }


    /**
     * Sets the address value for this Citizen.
     * 
     * @param address
     */
    public void setAddress(java.lang.String address) {
        this.address = address;
    }


    /**
     * Gets the attachment value for this Citizen.
     * 
     * @return attachment
     */
    public es.ws.Attachment getAttachment() {
        return attachment;
    }


    /**
     * Sets the attachment value for this Citizen.
     * 
     * @param attachment
     */
    public void setAttachment(es.ws.Attachment attachment) {
        this.attachment = attachment;
    }


    /**
     * Gets the creation_date value for this Citizen.
     * 
     * @return creation_date
     */
    public java.lang.String getCreation_date() {
        return creation_date;
    }


    /**
     * Sets the creation_date value for this Citizen.
     * 
     * @param creation_date
     */
    public void setCreation_date(java.lang.String creation_date) {
        this.creation_date = creation_date;
    }


    /**
     * Gets the dateOfBirth value for this Citizen.
     * 
     * @return dateOfBirth
     */
    public java.lang.String getDateOfBirth() {
        return dateOfBirth;
    }


    /**
     * Sets the dateOfBirth value for this Citizen.
     * 
     * @param dateOfBirth
     */
    public void setDateOfBirth(java.lang.String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }


    /**
     * Gets the dateOfBirthHijri value for this Citizen.
     * 
     * @return dateOfBirthHijri
     */
    public java.lang.String getDateOfBirthHijri() {
        return dateOfBirthHijri;
    }


    /**
     * Sets the dateOfBirthHijri value for this Citizen.
     * 
     * @param dateOfBirthHijri
     */
    public void setDateOfBirthHijri(java.lang.String dateOfBirthHijri) {
        this.dateOfBirthHijri = dateOfBirthHijri;
    }


    /**
     * Gets the email value for this Citizen.
     * 
     * @return email
     */
    public java.lang.String getEmail() {
        return email;
    }


    /**
     * Sets the email value for this Citizen.
     * 
     * @param email
     */
    public void setEmail(java.lang.String email) {
        this.email = email;
    }


    /**
     * Gets the familyName value for this Citizen.
     * 
     * @return familyName
     */
    public java.lang.String getFamilyName() {
        return familyName;
    }


    /**
     * Sets the familyName value for this Citizen.
     * 
     * @param familyName
     */
    public void setFamilyName(java.lang.String familyName) {
        this.familyName = familyName;
    }


    /**
     * Gets the firstName value for this Citizen.
     * 
     * @return firstName
     */
    public java.lang.String getFirstName() {
        return firstName;
    }


    /**
     * Sets the firstName value for this Citizen.
     * 
     * @param firstName
     */
    public void setFirstName(java.lang.String firstName) {
        this.firstName = firstName;
    }


    /**
     * Gets the forthName value for this Citizen.
     * 
     * @return forthName
     */
    public java.lang.String getForthName() {
        return forthName;
    }


    /**
     * Sets the forthName value for this Citizen.
     * 
     * @param forthName
     */
    public void setForthName(java.lang.String forthName) {
        this.forthName = forthName;
    }


    /**
     * Gets the gender_id value for this Citizen.
     * 
     * @return gender_id
     */
    public java.lang.String getGender_id() {
        return gender_id;
    }


    /**
     * Sets the gender_id value for this Citizen.
     * 
     * @param gender_id
     */
    public void setGender_id(java.lang.String gender_id) {
        this.gender_id = gender_id;
    }


    /**
     * Gets the id value for this Citizen.
     * 
     * @return id
     */
    public java.lang.String getId() {
        return id;
    }


    /**
     * Sets the id value for this Citizen.
     * 
     * @param id
     */
    public void setId(java.lang.String id) {
        this.id = id;
    }


    /**
     * Gets the identity_expairy_date value for this Citizen.
     * 
     * @return identity_expairy_date
     */
    public java.lang.String getIdentity_expairy_date() {
        return identity_expairy_date;
    }


    /**
     * Sets the identity_expairy_date value for this Citizen.
     * 
     * @param identity_expairy_date
     */
    public void setIdentity_expairy_date(java.lang.String identity_expairy_date) {
        this.identity_expairy_date = identity_expairy_date;
    }


    /**
     * Gets the identity_expairy_date_hijri value for this Citizen.
     * 
     * @return identity_expairy_date_hijri
     */
    public java.lang.String getIdentity_expairy_date_hijri() {
        return identity_expairy_date_hijri;
    }


    /**
     * Sets the identity_expairy_date_hijri value for this Citizen.
     * 
     * @param identity_expairy_date_hijri
     */
    public void setIdentity_expairy_date_hijri(java.lang.String identity_expairy_date_hijri) {
        this.identity_expairy_date_hijri = identity_expairy_date_hijri;
    }


    /**
     * Gets the identity_issue_date value for this Citizen.
     * 
     * @return identity_issue_date
     */
    public java.lang.String getIdentity_issue_date() {
        return identity_issue_date;
    }


    /**
     * Sets the identity_issue_date value for this Citizen.
     * 
     * @param identity_issue_date
     */
    public void setIdentity_issue_date(java.lang.String identity_issue_date) {
        this.identity_issue_date = identity_issue_date;
    }


    /**
     * Gets the identity_issue_date_hijri value for this Citizen.
     * 
     * @return identity_issue_date_hijri
     */
    public java.lang.String getIdentity_issue_date_hijri() {
        return identity_issue_date_hijri;
    }


    /**
     * Sets the identity_issue_date_hijri value for this Citizen.
     * 
     * @param identity_issue_date_hijri
     */
    public void setIdentity_issue_date_hijri(java.lang.String identity_issue_date_hijri) {
        this.identity_issue_date_hijri = identity_issue_date_hijri;
    }


    /**
     * Gets the identity_issue_place_id value for this Citizen.
     * 
     * @return identity_issue_place_id
     */
    public java.lang.String getIdentity_issue_place_id() {
        return identity_issue_place_id;
    }


    /**
     * Sets the identity_issue_place_id value for this Citizen.
     * 
     * @param identity_issue_place_id
     */
    public void setIdentity_issue_place_id(java.lang.String identity_issue_place_id) {
        this.identity_issue_place_id = identity_issue_place_id;
    }


    /**
     * Gets the identity_number value for this Citizen.
     * 
     * @return identity_number
     */
    public java.lang.String getIdentity_number() {
        return identity_number;
    }


    /**
     * Sets the identity_number value for this Citizen.
     * 
     * @param identity_number
     */
    public void setIdentity_number(java.lang.String identity_number) {
        this.identity_number = identity_number;
    }


    /**
     * Gets the is_blocked value for this Citizen.
     * 
     * @return is_blocked
     */
    public java.lang.String getIs_blocked() {
        return is_blocked;
    }


    /**
     * Sets the is_blocked value for this Citizen.
     * 
     * @param is_blocked
     */
    public void setIs_blocked(java.lang.String is_blocked) {
        this.is_blocked = is_blocked;
    }


    /**
     * Gets the mobile value for this Citizen.
     * 
     * @return mobile
     */
    public java.lang.String getMobile() {
        return mobile;
    }


    /**
     * Sets the mobile value for this Citizen.
     * 
     * @param mobile
     */
    public void setMobile(java.lang.String mobile) {
        this.mobile = mobile;
    }


    /**
     * Gets the nationality_id value for this Citizen.
     * 
     * @return nationality_id
     */
    public java.lang.String getNationality_id() {
        return nationality_id;
    }


    /**
     * Sets the nationality_id value for this Citizen.
     * 
     * @param nationality_id
     */
    public void setNationality_id(java.lang.String nationality_id) {
        this.nationality_id = nationality_id;
    }


    /**
     * Gets the passport_no value for this Citizen.
     * 
     * @return passport_no
     */
    public java.lang.String getPassport_no() {
        return passport_no;
    }


    /**
     * Sets the passport_no value for this Citizen.
     * 
     * @param passport_no
     */
    public void setPassport_no(java.lang.String passport_no) {
        this.passport_no = passport_no;
    }


    /**
     * Gets the password value for this Citizen.
     * 
     * @return password
     */
    public java.lang.String getPassword() {
        return password;
    }


    /**
     * Sets the password value for this Citizen.
     * 
     * @param password
     */
    public void setPassword(java.lang.String password) {
        this.password = password;
    }


    /**
     * Gets the secondName value for this Citizen.
     * 
     * @return secondName
     */
    public java.lang.String getSecondName() {
        return secondName;
    }


    /**
     * Sets the secondName value for this Citizen.
     * 
     * @param secondName
     */
    public void setSecondName(java.lang.String secondName) {
        this.secondName = secondName;
    }


    /**
     * Gets the thirdName value for this Citizen.
     * 
     * @return thirdName
     */
    public java.lang.String getThirdName() {
        return thirdName;
    }


    /**
     * Sets the thirdName value for this Citizen.
     * 
     * @param thirdName
     */
    public void setThirdName(java.lang.String thirdName) {
        this.thirdName = thirdName;
    }


    /**
     * Gets the username value for this Citizen.
     * 
     * @return username
     */
    public java.lang.String getUsername() {
        return username;
    }


    /**
     * Sets the username value for this Citizen.
     * 
     * @param username
     */
    public void setUsername(java.lang.String username) {
        this.username = username;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Citizen)) return false;
        Citizen other = (Citizen) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.active==null && other.getActive()==null) || 
             (this.active!=null &&
              this.active.equals(other.getActive()))) &&
            ((this.address==null && other.getAddress()==null) || 
             (this.address!=null &&
              this.address.equals(other.getAddress()))) &&
            ((this.attachment==null && other.getAttachment()==null) || 
             (this.attachment!=null &&
              this.attachment.equals(other.getAttachment()))) &&
            ((this.creation_date==null && other.getCreation_date()==null) || 
             (this.creation_date!=null &&
              this.creation_date.equals(other.getCreation_date()))) &&
            ((this.dateOfBirth==null && other.getDateOfBirth()==null) || 
             (this.dateOfBirth!=null &&
              this.dateOfBirth.equals(other.getDateOfBirth()))) &&
            ((this.dateOfBirthHijri==null && other.getDateOfBirthHijri()==null) || 
             (this.dateOfBirthHijri!=null &&
              this.dateOfBirthHijri.equals(other.getDateOfBirthHijri()))) &&
            ((this.email==null && other.getEmail()==null) || 
             (this.email!=null &&
              this.email.equals(other.getEmail()))) &&
            ((this.familyName==null && other.getFamilyName()==null) || 
             (this.familyName!=null &&
              this.familyName.equals(other.getFamilyName()))) &&
            ((this.firstName==null && other.getFirstName()==null) || 
             (this.firstName!=null &&
              this.firstName.equals(other.getFirstName()))) &&
            ((this.forthName==null && other.getForthName()==null) || 
             (this.forthName!=null &&
              this.forthName.equals(other.getForthName()))) &&
            ((this.gender_id==null && other.getGender_id()==null) || 
             (this.gender_id!=null &&
              this.gender_id.equals(other.getGender_id()))) &&
            ((this.id==null && other.getId()==null) || 
             (this.id!=null &&
              this.id.equals(other.getId()))) &&
            ((this.identity_expairy_date==null && other.getIdentity_expairy_date()==null) || 
             (this.identity_expairy_date!=null &&
              this.identity_expairy_date.equals(other.getIdentity_expairy_date()))) &&
            ((this.identity_expairy_date_hijri==null && other.getIdentity_expairy_date_hijri()==null) || 
             (this.identity_expairy_date_hijri!=null &&
              this.identity_expairy_date_hijri.equals(other.getIdentity_expairy_date_hijri()))) &&
            ((this.identity_issue_date==null && other.getIdentity_issue_date()==null) || 
             (this.identity_issue_date!=null &&
              this.identity_issue_date.equals(other.getIdentity_issue_date()))) &&
            ((this.identity_issue_date_hijri==null && other.getIdentity_issue_date_hijri()==null) || 
             (this.identity_issue_date_hijri!=null &&
              this.identity_issue_date_hijri.equals(other.getIdentity_issue_date_hijri()))) &&
            ((this.identity_issue_place_id==null && other.getIdentity_issue_place_id()==null) || 
             (this.identity_issue_place_id!=null &&
              this.identity_issue_place_id.equals(other.getIdentity_issue_place_id()))) &&
            ((this.identity_number==null && other.getIdentity_number()==null) || 
             (this.identity_number!=null &&
              this.identity_number.equals(other.getIdentity_number()))) &&
            ((this.is_blocked==null && other.getIs_blocked()==null) || 
             (this.is_blocked!=null &&
              this.is_blocked.equals(other.getIs_blocked()))) &&
            ((this.mobile==null && other.getMobile()==null) || 
             (this.mobile!=null &&
              this.mobile.equals(other.getMobile()))) &&
            ((this.nationality_id==null && other.getNationality_id()==null) || 
             (this.nationality_id!=null &&
              this.nationality_id.equals(other.getNationality_id()))) &&
            ((this.passport_no==null && other.getPassport_no()==null) || 
             (this.passport_no!=null &&
              this.passport_no.equals(other.getPassport_no()))) &&
            ((this.password==null && other.getPassword()==null) || 
             (this.password!=null &&
              this.password.equals(other.getPassword()))) &&
            ((this.secondName==null && other.getSecondName()==null) || 
             (this.secondName!=null &&
              this.secondName.equals(other.getSecondName()))) &&
            ((this.thirdName==null && other.getThirdName()==null) || 
             (this.thirdName!=null &&
              this.thirdName.equals(other.getThirdName()))) &&
            ((this.username==null && other.getUsername()==null) || 
             (this.username!=null &&
              this.username.equals(other.getUsername())));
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
        if (getActive() != null) {
            _hashCode += getActive().hashCode();
        }
        if (getAddress() != null) {
            _hashCode += getAddress().hashCode();
        }
        if (getAttachment() != null) {
            _hashCode += getAttachment().hashCode();
        }
        if (getCreation_date() != null) {
            _hashCode += getCreation_date().hashCode();
        }
        if (getDateOfBirth() != null) {
            _hashCode += getDateOfBirth().hashCode();
        }
        if (getDateOfBirthHijri() != null) {
            _hashCode += getDateOfBirthHijri().hashCode();
        }
        if (getEmail() != null) {
            _hashCode += getEmail().hashCode();
        }
        if (getFamilyName() != null) {
            _hashCode += getFamilyName().hashCode();
        }
        if (getFirstName() != null) {
            _hashCode += getFirstName().hashCode();
        }
        if (getForthName() != null) {
            _hashCode += getForthName().hashCode();
        }
        if (getGender_id() != null) {
            _hashCode += getGender_id().hashCode();
        }
        if (getId() != null) {
            _hashCode += getId().hashCode();
        }
        if (getIdentity_expairy_date() != null) {
            _hashCode += getIdentity_expairy_date().hashCode();
        }
        if (getIdentity_expairy_date_hijri() != null) {
            _hashCode += getIdentity_expairy_date_hijri().hashCode();
        }
        if (getIdentity_issue_date() != null) {
            _hashCode += getIdentity_issue_date().hashCode();
        }
        if (getIdentity_issue_date_hijri() != null) {
            _hashCode += getIdentity_issue_date_hijri().hashCode();
        }
        if (getIdentity_issue_place_id() != null) {
            _hashCode += getIdentity_issue_place_id().hashCode();
        }
        if (getIdentity_number() != null) {
            _hashCode += getIdentity_number().hashCode();
        }
        if (getIs_blocked() != null) {
            _hashCode += getIs_blocked().hashCode();
        }
        if (getMobile() != null) {
            _hashCode += getMobile().hashCode();
        }
        if (getNationality_id() != null) {
            _hashCode += getNationality_id().hashCode();
        }
        if (getPassport_no() != null) {
            _hashCode += getPassport_no().hashCode();
        }
        if (getPassword() != null) {
            _hashCode += getPassword().hashCode();
        }
        if (getSecondName() != null) {
            _hashCode += getSecondName().hashCode();
        }
        if (getThirdName() != null) {
            _hashCode += getThirdName().hashCode();
        }
        if (getUsername() != null) {
            _hashCode += getUsername().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Citizen.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "citizen"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("active");
        elemField.setXmlName(new javax.xml.namespace.QName("", "active"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("address");
        elemField.setXmlName(new javax.xml.namespace.QName("", "address"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachment");
        elemField.setXmlName(new javax.xml.namespace.QName("", "attachment"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "attachment"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("creation_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "creation_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dateOfBirth");
        elemField.setXmlName(new javax.xml.namespace.QName("", "dateOfBirth"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dateOfBirthHijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "dateOfBirthHijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("email");
        elemField.setXmlName(new javax.xml.namespace.QName("", "email"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("familyName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "familyName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("firstName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "firstName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("forthName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "forthName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("gender_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "gender_id"));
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
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identity_expairy_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "identity_expairy_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identity_expairy_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "identity_expairy_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identity_issue_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "identity_issue_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identity_issue_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "identity_issue_date_hijri"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identity_issue_place_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "identity_issue_place_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("identity_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "identity_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("is_blocked");
        elemField.setXmlName(new javax.xml.namespace.QName("", "is_blocked"));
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
        elemField.setFieldName("nationality_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "nationality_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("passport_no");
        elemField.setXmlName(new javax.xml.namespace.QName("", "passport_no"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("password");
        elemField.setXmlName(new javax.xml.namespace.QName("", "password"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("secondName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "secondName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("thirdName");
        elemField.setXmlName(new javax.xml.namespace.QName("", "thirdName"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("username");
        elemField.setXmlName(new javax.xml.namespace.QName("", "username"));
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
