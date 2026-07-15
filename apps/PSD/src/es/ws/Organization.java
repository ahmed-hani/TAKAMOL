/**
 * Organization.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class Organization  implements java.io.Serializable {
    private java.lang.String id;

    private java.lang.String name_ar;

    private java.lang.String name_en;

    private java.lang.String active;

    private java.lang.String code;

    private java.lang.String type;

    private java.lang.String commercial_number;

    private java.lang.String mobile;

    private java.lang.String telephone;

    private java.lang.String fax;

    private java.lang.String email;

    private java.lang.String poBox;

    private java.lang.String postalCode;

    private java.lang.String address;

    private java.lang.String city;

    private java.lang.String contact_person;

    private java.lang.String office_id;

    private java.lang.String website;

    private java.lang.String building_id;

    private java.lang.String district_id;

    private java.lang.String area_id;

    private java.lang.String street_id;

    private java.lang.String floor_number;

    private java.lang.String username;

    private java.lang.String jm_registration_no;

    private java.lang.String commercial_expiry_date;

    private java.lang.String commercial_expiry_date_hijri;

    private java.lang.String is_blocked;

    private java.lang.String citizen_relation_type;

    private java.lang.String iban_number;

    private es.ws.Attachment attachment;

    private es.ws.RelatedCitizensData relatedCitizens;

    public Organization() {
    }

    public Organization(
           java.lang.String id,
           java.lang.String name_ar,
           java.lang.String name_en,
           java.lang.String active,
           java.lang.String code,
           java.lang.String type,
           java.lang.String commercial_number,
           java.lang.String mobile,
           java.lang.String telephone,
           java.lang.String fax,
           java.lang.String email,
           java.lang.String poBox,
           java.lang.String postalCode,
           java.lang.String address,
           java.lang.String city,
           java.lang.String contact_person,
           java.lang.String office_id,
           java.lang.String website,
           java.lang.String building_id,
           java.lang.String district_id,
           java.lang.String area_id,
           java.lang.String street_id,
           java.lang.String floor_number,
           java.lang.String username,
           java.lang.String jm_registration_no,
           java.lang.String commercial_expiry_date,
           java.lang.String commercial_expiry_date_hijri,
           java.lang.String is_blocked,
           java.lang.String citizen_relation_type,
           java.lang.String iban_number,
           es.ws.Attachment attachment,
           es.ws.RelatedCitizensData relatedCitizens) {
           this.id = id;
           this.name_ar = name_ar;
           this.name_en = name_en;
           this.active = active;
           this.code = code;
           this.type = type;
           this.commercial_number = commercial_number;
           this.mobile = mobile;
           this.telephone = telephone;
           this.fax = fax;
           this.email = email;
           this.poBox = poBox;
           this.postalCode = postalCode;
           this.address = address;
           this.city = city;
           this.contact_person = contact_person;
           this.office_id = office_id;
           this.website = website;
           this.building_id = building_id;
           this.district_id = district_id;
           this.area_id = area_id;
           this.street_id = street_id;
           this.floor_number = floor_number;
           this.username = username;
           this.jm_registration_no = jm_registration_no;
           this.commercial_expiry_date = commercial_expiry_date;
           this.commercial_expiry_date_hijri = commercial_expiry_date_hijri;
           this.is_blocked = is_blocked;
           this.citizen_relation_type = citizen_relation_type;
           this.iban_number = iban_number;
           this.attachment = attachment;
           this.relatedCitizens = relatedCitizens;
    }


    /**
     * Gets the id value for this Organization.
     * 
     * @return id
     */
    public java.lang.String getId() {
        return id;
    }


    /**
     * Sets the id value for this Organization.
     * 
     * @param id
     */
    public void setId(java.lang.String id) {
        this.id = id;
    }


    /**
     * Gets the name_ar value for this Organization.
     * 
     * @return name_ar
     */
    public java.lang.String getName_ar() {
        return name_ar;
    }


    /**
     * Sets the name_ar value for this Organization.
     * 
     * @param name_ar
     */
    public void setName_ar(java.lang.String name_ar) {
        this.name_ar = name_ar;
    }


    /**
     * Gets the name_en value for this Organization.
     * 
     * @return name_en
     */
    public java.lang.String getName_en() {
        return name_en;
    }


    /**
     * Sets the name_en value for this Organization.
     * 
     * @param name_en
     */
    public void setName_en(java.lang.String name_en) {
        this.name_en = name_en;
    }


    /**
     * Gets the active value for this Organization.
     * 
     * @return active
     */
    public java.lang.String getActive() {
        return active;
    }


    /**
     * Sets the active value for this Organization.
     * 
     * @param active
     */
    public void setActive(java.lang.String active) {
        this.active = active;
    }


    /**
     * Gets the code value for this Organization.
     * 
     * @return code
     */
    public java.lang.String getCode() {
        return code;
    }


    /**
     * Sets the code value for this Organization.
     * 
     * @param code
     */
    public void setCode(java.lang.String code) {
        this.code = code;
    }


    /**
     * Gets the type value for this Organization.
     * 
     * @return type
     */
    public java.lang.String getType() {
        return type;
    }


    /**
     * Sets the type value for this Organization.
     * 
     * @param type
     */
    public void setType(java.lang.String type) {
        this.type = type;
    }


    /**
     * Gets the commercial_number value for this Organization.
     * 
     * @return commercial_number
     */
    public java.lang.String getCommercial_number() {
        return commercial_number;
    }


    /**
     * Sets the commercial_number value for this Organization.
     * 
     * @param commercial_number
     */
    public void setCommercial_number(java.lang.String commercial_number) {
        this.commercial_number = commercial_number;
    }


    /**
     * Gets the mobile value for this Organization.
     * 
     * @return mobile
     */
    public java.lang.String getMobile() {
        return mobile;
    }


    /**
     * Sets the mobile value for this Organization.
     * 
     * @param mobile
     */
    public void setMobile(java.lang.String mobile) {
        this.mobile = mobile;
    }


    /**
     * Gets the telephone value for this Organization.
     * 
     * @return telephone
     */
    public java.lang.String getTelephone() {
        return telephone;
    }


    /**
     * Sets the telephone value for this Organization.
     * 
     * @param telephone
     */
    public void setTelephone(java.lang.String telephone) {
        this.telephone = telephone;
    }


    /**
     * Gets the fax value for this Organization.
     * 
     * @return fax
     */
    public java.lang.String getFax() {
        return fax;
    }


    /**
     * Sets the fax value for this Organization.
     * 
     * @param fax
     */
    public void setFax(java.lang.String fax) {
        this.fax = fax;
    }


    /**
     * Gets the email value for this Organization.
     * 
     * @return email
     */
    public java.lang.String getEmail() {
        return email;
    }


    /**
     * Sets the email value for this Organization.
     * 
     * @param email
     */
    public void setEmail(java.lang.String email) {
        this.email = email;
    }


    /**
     * Gets the poBox value for this Organization.
     * 
     * @return poBox
     */
    public java.lang.String getPoBox() {
        return poBox;
    }


    /**
     * Sets the poBox value for this Organization.
     * 
     * @param poBox
     */
    public void setPoBox(java.lang.String poBox) {
        this.poBox = poBox;
    }


    /**
     * Gets the postalCode value for this Organization.
     * 
     * @return postalCode
     */
    public java.lang.String getPostalCode() {
        return postalCode;
    }


    /**
     * Sets the postalCode value for this Organization.
     * 
     * @param postalCode
     */
    public void setPostalCode(java.lang.String postalCode) {
        this.postalCode = postalCode;
    }


    /**
     * Gets the address value for this Organization.
     * 
     * @return address
     */
    public java.lang.String getAddress() {
        return address;
    }


    /**
     * Sets the address value for this Organization.
     * 
     * @param address
     */
    public void setAddress(java.lang.String address) {
        this.address = address;
    }


    /**
     * Gets the city value for this Organization.
     * 
     * @return city
     */
    public java.lang.String getCity() {
        return city;
    }


    /**
     * Sets the city value for this Organization.
     * 
     * @param city
     */
    public void setCity(java.lang.String city) {
        this.city = city;
    }


    /**
     * Gets the contact_person value for this Organization.
     * 
     * @return contact_person
     */
    public java.lang.String getContact_person() {
        return contact_person;
    }


    /**
     * Sets the contact_person value for this Organization.
     * 
     * @param contact_person
     */
    public void setContact_person(java.lang.String contact_person) {
        this.contact_person = contact_person;
    }


    /**
     * Gets the office_id value for this Organization.
     * 
     * @return office_id
     */
    public java.lang.String getOffice_id() {
        return office_id;
    }


    /**
     * Sets the office_id value for this Organization.
     * 
     * @param office_id
     */
    public void setOffice_id(java.lang.String office_id) {
        this.office_id = office_id;
    }


    /**
     * Gets the website value for this Organization.
     * 
     * @return website
     */
    public java.lang.String getWebsite() {
        return website;
    }


    /**
     * Sets the website value for this Organization.
     * 
     * @param website
     */
    public void setWebsite(java.lang.String website) {
        this.website = website;
    }


    /**
     * Gets the building_id value for this Organization.
     * 
     * @return building_id
     */
    public java.lang.String getBuilding_id() {
        return building_id;
    }


    /**
     * Sets the building_id value for this Organization.
     * 
     * @param building_id
     */
    public void setBuilding_id(java.lang.String building_id) {
        this.building_id = building_id;
    }


    /**
     * Gets the district_id value for this Organization.
     * 
     * @return district_id
     */
    public java.lang.String getDistrict_id() {
        return district_id;
    }


    /**
     * Sets the district_id value for this Organization.
     * 
     * @param district_id
     */
    public void setDistrict_id(java.lang.String district_id) {
        this.district_id = district_id;
    }


    /**
     * Gets the area_id value for this Organization.
     * 
     * @return area_id
     */
    public java.lang.String getArea_id() {
        return area_id;
    }


    /**
     * Sets the area_id value for this Organization.
     * 
     * @param area_id
     */
    public void setArea_id(java.lang.String area_id) {
        this.area_id = area_id;
    }


    /**
     * Gets the street_id value for this Organization.
     * 
     * @return street_id
     */
    public java.lang.String getStreet_id() {
        return street_id;
    }


    /**
     * Sets the street_id value for this Organization.
     * 
     * @param street_id
     */
    public void setStreet_id(java.lang.String street_id) {
        this.street_id = street_id;
    }


    /**
     * Gets the floor_number value for this Organization.
     * 
     * @return floor_number
     */
    public java.lang.String getFloor_number() {
        return floor_number;
    }


    /**
     * Sets the floor_number value for this Organization.
     * 
     * @param floor_number
     */
    public void setFloor_number(java.lang.String floor_number) {
        this.floor_number = floor_number;
    }


    /**
     * Gets the username value for this Organization.
     * 
     * @return username
     */
    public java.lang.String getUsername() {
        return username;
    }


    /**
     * Sets the username value for this Organization.
     * 
     * @param username
     */
    public void setUsername(java.lang.String username) {
        this.username = username;
    }


    /**
     * Gets the jm_registration_no value for this Organization.
     * 
     * @return jm_registration_no
     */
    public java.lang.String getJm_registration_no() {
        return jm_registration_no;
    }


    /**
     * Sets the jm_registration_no value for this Organization.
     * 
     * @param jm_registration_no
     */
    public void setJm_registration_no(java.lang.String jm_registration_no) {
        this.jm_registration_no = jm_registration_no;
    }


    /**
     * Gets the commercial_expiry_date value for this Organization.
     * 
     * @return commercial_expiry_date
     */
    public java.lang.String getCommercial_expiry_date() {
        return commercial_expiry_date;
    }


    /**
     * Sets the commercial_expiry_date value for this Organization.
     * 
     * @param commercial_expiry_date
     */
    public void setCommercial_expiry_date(java.lang.String commercial_expiry_date) {
        this.commercial_expiry_date = commercial_expiry_date;
    }


    /**
     * Gets the commercial_expiry_date_hijri value for this Organization.
     * 
     * @return commercial_expiry_date_hijri
     */
    public java.lang.String getCommercial_expiry_date_hijri() {
        return commercial_expiry_date_hijri;
    }


    /**
     * Sets the commercial_expiry_date_hijri value for this Organization.
     * 
     * @param commercial_expiry_date_hijri
     */
    public void setCommercial_expiry_date_hijri(java.lang.String commercial_expiry_date_hijri) {
        this.commercial_expiry_date_hijri = commercial_expiry_date_hijri;
    }


    /**
     * Gets the is_blocked value for this Organization.
     * 
     * @return is_blocked
     */
    public java.lang.String getIs_blocked() {
        return is_blocked;
    }


    /**
     * Sets the is_blocked value for this Organization.
     * 
     * @param is_blocked
     */
    public void setIs_blocked(java.lang.String is_blocked) {
        this.is_blocked = is_blocked;
    }


    /**
     * Gets the citizen_relation_type value for this Organization.
     * 
     * @return citizen_relation_type
     */
    public java.lang.String getCitizen_relation_type() {
        return citizen_relation_type;
    }


    /**
     * Sets the citizen_relation_type value for this Organization.
     * 
     * @param citizen_relation_type
     */
    public void setCitizen_relation_type(java.lang.String citizen_relation_type) {
        this.citizen_relation_type = citizen_relation_type;
    }


    /**
     * Gets the iban_number value for this Organization.
     * 
     * @return iban_number
     */
    public java.lang.String getIban_number() {
        return iban_number;
    }


    /**
     * Sets the iban_number value for this Organization.
     * 
     * @param iban_number
     */
    public void setIban_number(java.lang.String iban_number) {
        this.iban_number = iban_number;
    }


    /**
     * Gets the attachment value for this Organization.
     * 
     * @return attachment
     */
    public es.ws.Attachment getAttachment() {
        return attachment;
    }


    /**
     * Sets the attachment value for this Organization.
     * 
     * @param attachment
     */
    public void setAttachment(es.ws.Attachment attachment) {
        this.attachment = attachment;
    }


    /**
     * Gets the relatedCitizens value for this Organization.
     * 
     * @return relatedCitizens
     */
    public es.ws.RelatedCitizensData getRelatedCitizens() {
        return relatedCitizens;
    }


    /**
     * Sets the relatedCitizens value for this Organization.
     * 
     * @param relatedCitizens
     */
    public void setRelatedCitizens(es.ws.RelatedCitizensData relatedCitizens) {
        this.relatedCitizens = relatedCitizens;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof Organization)) return false;
        Organization other = (Organization) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.id==null && other.getId()==null) || 
             (this.id!=null &&
              this.id.equals(other.getId()))) &&
            ((this.name_ar==null && other.getName_ar()==null) || 
             (this.name_ar!=null &&
              this.name_ar.equals(other.getName_ar()))) &&
            ((this.name_en==null && other.getName_en()==null) || 
             (this.name_en!=null &&
              this.name_en.equals(other.getName_en()))) &&
            ((this.active==null && other.getActive()==null) || 
             (this.active!=null &&
              this.active.equals(other.getActive()))) &&
            ((this.code==null && other.getCode()==null) || 
             (this.code!=null &&
              this.code.equals(other.getCode()))) &&
            ((this.type==null && other.getType()==null) || 
             (this.type!=null &&
              this.type.equals(other.getType()))) &&
            ((this.commercial_number==null && other.getCommercial_number()==null) || 
             (this.commercial_number!=null &&
              this.commercial_number.equals(other.getCommercial_number()))) &&
            ((this.mobile==null && other.getMobile()==null) || 
             (this.mobile!=null &&
              this.mobile.equals(other.getMobile()))) &&
            ((this.telephone==null && other.getTelephone()==null) || 
             (this.telephone!=null &&
              this.telephone.equals(other.getTelephone()))) &&
            ((this.fax==null && other.getFax()==null) || 
             (this.fax!=null &&
              this.fax.equals(other.getFax()))) &&
            ((this.email==null && other.getEmail()==null) || 
             (this.email!=null &&
              this.email.equals(other.getEmail()))) &&
            ((this.poBox==null && other.getPoBox()==null) || 
             (this.poBox!=null &&
              this.poBox.equals(other.getPoBox()))) &&
            ((this.postalCode==null && other.getPostalCode()==null) || 
             (this.postalCode!=null &&
              this.postalCode.equals(other.getPostalCode()))) &&
            ((this.address==null && other.getAddress()==null) || 
             (this.address!=null &&
              this.address.equals(other.getAddress()))) &&
            ((this.city==null && other.getCity()==null) || 
             (this.city!=null &&
              this.city.equals(other.getCity()))) &&
            ((this.contact_person==null && other.getContact_person()==null) || 
             (this.contact_person!=null &&
              this.contact_person.equals(other.getContact_person()))) &&
            ((this.office_id==null && other.getOffice_id()==null) || 
             (this.office_id!=null &&
              this.office_id.equals(other.getOffice_id()))) &&
            ((this.website==null && other.getWebsite()==null) || 
             (this.website!=null &&
              this.website.equals(other.getWebsite()))) &&
            ((this.building_id==null && other.getBuilding_id()==null) || 
             (this.building_id!=null &&
              this.building_id.equals(other.getBuilding_id()))) &&
            ((this.district_id==null && other.getDistrict_id()==null) || 
             (this.district_id!=null &&
              this.district_id.equals(other.getDistrict_id()))) &&
            ((this.area_id==null && other.getArea_id()==null) || 
             (this.area_id!=null &&
              this.area_id.equals(other.getArea_id()))) &&
            ((this.street_id==null && other.getStreet_id()==null) || 
             (this.street_id!=null &&
              this.street_id.equals(other.getStreet_id()))) &&
            ((this.floor_number==null && other.getFloor_number()==null) || 
             (this.floor_number!=null &&
              this.floor_number.equals(other.getFloor_number()))) &&
            ((this.username==null && other.getUsername()==null) || 
             (this.username!=null &&
              this.username.equals(other.getUsername()))) &&
            ((this.jm_registration_no==null && other.getJm_registration_no()==null) || 
             (this.jm_registration_no!=null &&
              this.jm_registration_no.equals(other.getJm_registration_no()))) &&
            ((this.commercial_expiry_date==null && other.getCommercial_expiry_date()==null) || 
             (this.commercial_expiry_date!=null &&
              this.commercial_expiry_date.equals(other.getCommercial_expiry_date()))) &&
            ((this.commercial_expiry_date_hijri==null && other.getCommercial_expiry_date_hijri()==null) || 
             (this.commercial_expiry_date_hijri!=null &&
              this.commercial_expiry_date_hijri.equals(other.getCommercial_expiry_date_hijri()))) &&
            ((this.is_blocked==null && other.getIs_blocked()==null) || 
             (this.is_blocked!=null &&
              this.is_blocked.equals(other.getIs_blocked()))) &&
            ((this.citizen_relation_type==null && other.getCitizen_relation_type()==null) || 
             (this.citizen_relation_type!=null &&
              this.citizen_relation_type.equals(other.getCitizen_relation_type()))) &&
            ((this.iban_number==null && other.getIban_number()==null) || 
             (this.iban_number!=null &&
              this.iban_number.equals(other.getIban_number()))) &&
            ((this.attachment==null && other.getAttachment()==null) || 
             (this.attachment!=null &&
              this.attachment.equals(other.getAttachment()))) &&
            ((this.relatedCitizens==null && other.getRelatedCitizens()==null) || 
             (this.relatedCitizens!=null &&
              this.relatedCitizens.equals(other.getRelatedCitizens())));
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
        if (getId() != null) {
            _hashCode += getId().hashCode();
        }
        if (getName_ar() != null) {
            _hashCode += getName_ar().hashCode();
        }
        if (getName_en() != null) {
            _hashCode += getName_en().hashCode();
        }
        if (getActive() != null) {
            _hashCode += getActive().hashCode();
        }
        if (getCode() != null) {
            _hashCode += getCode().hashCode();
        }
        if (getType() != null) {
            _hashCode += getType().hashCode();
        }
        if (getCommercial_number() != null) {
            _hashCode += getCommercial_number().hashCode();
        }
        if (getMobile() != null) {
            _hashCode += getMobile().hashCode();
        }
        if (getTelephone() != null) {
            _hashCode += getTelephone().hashCode();
        }
        if (getFax() != null) {
            _hashCode += getFax().hashCode();
        }
        if (getEmail() != null) {
            _hashCode += getEmail().hashCode();
        }
        if (getPoBox() != null) {
            _hashCode += getPoBox().hashCode();
        }
        if (getPostalCode() != null) {
            _hashCode += getPostalCode().hashCode();
        }
        if (getAddress() != null) {
            _hashCode += getAddress().hashCode();
        }
        if (getCity() != null) {
            _hashCode += getCity().hashCode();
        }
        if (getContact_person() != null) {
            _hashCode += getContact_person().hashCode();
        }
        if (getOffice_id() != null) {
            _hashCode += getOffice_id().hashCode();
        }
        if (getWebsite() != null) {
            _hashCode += getWebsite().hashCode();
        }
        if (getBuilding_id() != null) {
            _hashCode += getBuilding_id().hashCode();
        }
        if (getDistrict_id() != null) {
            _hashCode += getDistrict_id().hashCode();
        }
        if (getArea_id() != null) {
            _hashCode += getArea_id().hashCode();
        }
        if (getStreet_id() != null) {
            _hashCode += getStreet_id().hashCode();
        }
        if (getFloor_number() != null) {
            _hashCode += getFloor_number().hashCode();
        }
        if (getUsername() != null) {
            _hashCode += getUsername().hashCode();
        }
        if (getJm_registration_no() != null) {
            _hashCode += getJm_registration_no().hashCode();
        }
        if (getCommercial_expiry_date() != null) {
            _hashCode += getCommercial_expiry_date().hashCode();
        }
        if (getCommercial_expiry_date_hijri() != null) {
            _hashCode += getCommercial_expiry_date_hijri().hashCode();
        }
        if (getIs_blocked() != null) {
            _hashCode += getIs_blocked().hashCode();
        }
        if (getCitizen_relation_type() != null) {
            _hashCode += getCitizen_relation_type().hashCode();
        }
        if (getIban_number() != null) {
            _hashCode += getIban_number().hashCode();
        }
        if (getAttachment() != null) {
            _hashCode += getAttachment().hashCode();
        }
        if (getRelatedCitizens() != null) {
            _hashCode += getRelatedCitizens().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(Organization.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "organization"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("name_ar");
        elemField.setXmlName(new javax.xml.namespace.QName("", "name_ar"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("name_en");
        elemField.setXmlName(new javax.xml.namespace.QName("", "name_en"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("active");
        elemField.setXmlName(new javax.xml.namespace.QName("", "active"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("code");
        elemField.setXmlName(new javax.xml.namespace.QName("", "code"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("commercial_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "commercial_number"));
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
        elemField.setFieldName("telephone");
        elemField.setXmlName(new javax.xml.namespace.QName("", "telephone"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("fax");
        elemField.setXmlName(new javax.xml.namespace.QName("", "fax"));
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
        elemField.setFieldName("poBox");
        elemField.setXmlName(new javax.xml.namespace.QName("", "poBox"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("postalCode");
        elemField.setXmlName(new javax.xml.namespace.QName("", "postalCode"));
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
        elemField.setFieldName("city");
        elemField.setXmlName(new javax.xml.namespace.QName("", "city"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("contact_person");
        elemField.setXmlName(new javax.xml.namespace.QName("", "contact_person"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("office_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "office_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("website");
        elemField.setXmlName(new javax.xml.namespace.QName("", "website"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("building_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "building_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("district_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "district_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("area_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "area_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("street_id");
        elemField.setXmlName(new javax.xml.namespace.QName("", "street_id"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("floor_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "floor_number"));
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
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("jm_registration_no");
        elemField.setXmlName(new javax.xml.namespace.QName("", "jm_registration_no"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("commercial_expiry_date");
        elemField.setXmlName(new javax.xml.namespace.QName("", "commercial_expiry_date"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("commercial_expiry_date_hijri");
        elemField.setXmlName(new javax.xml.namespace.QName("", "commercial_expiry_date_hijri"));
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
        elemField.setFieldName("citizen_relation_type");
        elemField.setXmlName(new javax.xml.namespace.QName("", "citizen_relation_type"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("iban_number");
        elemField.setXmlName(new javax.xml.namespace.QName("", "iban_number"));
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
        elemField.setFieldName("relatedCitizens");
        elemField.setXmlName(new javax.xml.namespace.QName("", "relatedCitizens"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "relatedCitizensData"));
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
