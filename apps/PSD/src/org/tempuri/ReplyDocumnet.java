/**
 * ReplyDocumnet.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class ReplyDocumnet  implements java.io.Serializable {
    private org.tempuri.ExtensionDataObject extensionData;

    private org.tempuri.Attachmet[] attachments;

    private java.lang.String issue_come;

    private java.lang.String in_accompanied;

    private int sec_level;

    private long referenceNo;

    private int ref_date_dd;

    private int ref_date_mm;

    private int ref_date_yyyy;

    private int copy_number;

    private java.lang.String subject;

    private java.lang.String id_no;

    private java.lang.String mob_no;

    private java.lang.String email;

    private java.lang.String sadirno;

    private java.lang.String sadiryear;

    public ReplyDocumnet() {
    }

    public ReplyDocumnet(
           org.tempuri.ExtensionDataObject extensionData,
           org.tempuri.Attachmet[] attachments,
           java.lang.String issue_come,
           java.lang.String in_accompanied,
           int sec_level,
           long referenceNo,
           int ref_date_dd,
           int ref_date_mm,
           int ref_date_yyyy,
           int copy_number,
           java.lang.String subject,
           java.lang.String id_no,
           java.lang.String mob_no,
           java.lang.String email,
           java.lang.String sadirno,
           java.lang.String sadiryear) {
           this.extensionData = extensionData;
           this.attachments = attachments;
           this.issue_come = issue_come;
           this.in_accompanied = in_accompanied;
           this.sec_level = sec_level;
           this.referenceNo = referenceNo;
           this.ref_date_dd = ref_date_dd;
           this.ref_date_mm = ref_date_mm;
           this.ref_date_yyyy = ref_date_yyyy;
           this.copy_number = copy_number;
           this.subject = subject;
           this.id_no = id_no;
           this.mob_no = mob_no;
           this.email = email;
           this.sadirno = sadirno;
           this.sadiryear = sadiryear;
    }


    /**
     * Gets the extensionData value for this ReplyDocumnet.
     * 
     * @return extensionData
     */
    public org.tempuri.ExtensionDataObject getExtensionData() {
        return extensionData;
    }


    /**
     * Sets the extensionData value for this ReplyDocumnet.
     * 
     * @param extensionData
     */
    public void setExtensionData(org.tempuri.ExtensionDataObject extensionData) {
        this.extensionData = extensionData;
    }


    /**
     * Gets the attachments value for this ReplyDocumnet.
     * 
     * @return attachments
     */
    public org.tempuri.Attachmet[] getAttachments() {
        return attachments;
    }


    /**
     * Sets the attachments value for this ReplyDocumnet.
     * 
     * @param attachments
     */
    public void setAttachments(org.tempuri.Attachmet[] attachments) {
        this.attachments = attachments;
    }


    /**
     * Gets the issue_come value for this ReplyDocumnet.
     * 
     * @return issue_come
     */
    public java.lang.String getIssue_come() {
        return issue_come;
    }


    /**
     * Sets the issue_come value for this ReplyDocumnet.
     * 
     * @param issue_come
     */
    public void setIssue_come(java.lang.String issue_come) {
        this.issue_come = issue_come;
    }


    /**
     * Gets the in_accompanied value for this ReplyDocumnet.
     * 
     * @return in_accompanied
     */
    public java.lang.String getIn_accompanied() {
        return in_accompanied;
    }


    /**
     * Sets the in_accompanied value for this ReplyDocumnet.
     * 
     * @param in_accompanied
     */
    public void setIn_accompanied(java.lang.String in_accompanied) {
        this.in_accompanied = in_accompanied;
    }


    /**
     * Gets the sec_level value for this ReplyDocumnet.
     * 
     * @return sec_level
     */
    public int getSec_level() {
        return sec_level;
    }


    /**
     * Sets the sec_level value for this ReplyDocumnet.
     * 
     * @param sec_level
     */
    public void setSec_level(int sec_level) {
        this.sec_level = sec_level;
    }


    /**
     * Gets the referenceNo value for this ReplyDocumnet.
     * 
     * @return referenceNo
     */
    public long getReferenceNo() {
        return referenceNo;
    }


    /**
     * Sets the referenceNo value for this ReplyDocumnet.
     * 
     * @param referenceNo
     */
    public void setReferenceNo(long referenceNo) {
        this.referenceNo = referenceNo;
    }


    /**
     * Gets the ref_date_dd value for this ReplyDocumnet.
     * 
     * @return ref_date_dd
     */
    public int getRef_date_dd() {
        return ref_date_dd;
    }


    /**
     * Sets the ref_date_dd value for this ReplyDocumnet.
     * 
     * @param ref_date_dd
     */
    public void setRef_date_dd(int ref_date_dd) {
        this.ref_date_dd = ref_date_dd;
    }


    /**
     * Gets the ref_date_mm value for this ReplyDocumnet.
     * 
     * @return ref_date_mm
     */
    public int getRef_date_mm() {
        return ref_date_mm;
    }


    /**
     * Sets the ref_date_mm value for this ReplyDocumnet.
     * 
     * @param ref_date_mm
     */
    public void setRef_date_mm(int ref_date_mm) {
        this.ref_date_mm = ref_date_mm;
    }


    /**
     * Gets the ref_date_yyyy value for this ReplyDocumnet.
     * 
     * @return ref_date_yyyy
     */
    public int getRef_date_yyyy() {
        return ref_date_yyyy;
    }


    /**
     * Sets the ref_date_yyyy value for this ReplyDocumnet.
     * 
     * @param ref_date_yyyy
     */
    public void setRef_date_yyyy(int ref_date_yyyy) {
        this.ref_date_yyyy = ref_date_yyyy;
    }


    /**
     * Gets the copy_number value for this ReplyDocumnet.
     * 
     * @return copy_number
     */
    public int getCopy_number() {
        return copy_number;
    }


    /**
     * Sets the copy_number value for this ReplyDocumnet.
     * 
     * @param copy_number
     */
    public void setCopy_number(int copy_number) {
        this.copy_number = copy_number;
    }


    /**
     * Gets the subject value for this ReplyDocumnet.
     * 
     * @return subject
     */
    public java.lang.String getSubject() {
        return subject;
    }


    /**
     * Sets the subject value for this ReplyDocumnet.
     * 
     * @param subject
     */
    public void setSubject(java.lang.String subject) {
        this.subject = subject;
    }


    /**
     * Gets the id_no value for this ReplyDocumnet.
     * 
     * @return id_no
     */
    public java.lang.String getId_no() {
        return id_no;
    }


    /**
     * Sets the id_no value for this ReplyDocumnet.
     * 
     * @param id_no
     */
    public void setId_no(java.lang.String id_no) {
        this.id_no = id_no;
    }


    /**
     * Gets the mob_no value for this ReplyDocumnet.
     * 
     * @return mob_no
     */
    public java.lang.String getMob_no() {
        return mob_no;
    }


    /**
     * Sets the mob_no value for this ReplyDocumnet.
     * 
     * @param mob_no
     */
    public void setMob_no(java.lang.String mob_no) {
        this.mob_no = mob_no;
    }


    /**
     * Gets the email value for this ReplyDocumnet.
     * 
     * @return email
     */
    public java.lang.String getEmail() {
        return email;
    }


    /**
     * Sets the email value for this ReplyDocumnet.
     * 
     * @param email
     */
    public void setEmail(java.lang.String email) {
        this.email = email;
    }


    /**
     * Gets the sadirno value for this ReplyDocumnet.
     * 
     * @return sadirno
     */
    public java.lang.String getSadirno() {
        return sadirno;
    }


    /**
     * Sets the sadirno value for this ReplyDocumnet.
     * 
     * @param sadirno
     */
    public void setSadirno(java.lang.String sadirno) {
        this.sadirno = sadirno;
    }


    /**
     * Gets the sadiryear value for this ReplyDocumnet.
     * 
     * @return sadiryear
     */
    public java.lang.String getSadiryear() {
        return sadiryear;
    }


    /**
     * Sets the sadiryear value for this ReplyDocumnet.
     * 
     * @param sadiryear
     */
    public void setSadiryear(java.lang.String sadiryear) {
        this.sadiryear = sadiryear;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof ReplyDocumnet)) return false;
        ReplyDocumnet other = (ReplyDocumnet) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.extensionData==null && other.getExtensionData()==null) || 
             (this.extensionData!=null &&
              this.extensionData.equals(other.getExtensionData()))) &&
            ((this.attachments==null && other.getAttachments()==null) || 
             (this.attachments!=null &&
              java.util.Arrays.equals(this.attachments, other.getAttachments()))) &&
            ((this.issue_come==null && other.getIssue_come()==null) || 
             (this.issue_come!=null &&
              this.issue_come.equals(other.getIssue_come()))) &&
            ((this.in_accompanied==null && other.getIn_accompanied()==null) || 
             (this.in_accompanied!=null &&
              this.in_accompanied.equals(other.getIn_accompanied()))) &&
            this.sec_level == other.getSec_level() &&
            this.referenceNo == other.getReferenceNo() &&
            this.ref_date_dd == other.getRef_date_dd() &&
            this.ref_date_mm == other.getRef_date_mm() &&
            this.ref_date_yyyy == other.getRef_date_yyyy() &&
            this.copy_number == other.getCopy_number() &&
            ((this.subject==null && other.getSubject()==null) || 
             (this.subject!=null &&
              this.subject.equals(other.getSubject()))) &&
            ((this.id_no==null && other.getId_no()==null) || 
             (this.id_no!=null &&
              this.id_no.equals(other.getId_no()))) &&
            ((this.mob_no==null && other.getMob_no()==null) || 
             (this.mob_no!=null &&
              this.mob_no.equals(other.getMob_no()))) &&
            ((this.email==null && other.getEmail()==null) || 
             (this.email!=null &&
              this.email.equals(other.getEmail()))) &&
            ((this.sadirno==null && other.getSadirno()==null) || 
             (this.sadirno!=null &&
              this.sadirno.equals(other.getSadirno()))) &&
            ((this.sadiryear==null && other.getSadiryear()==null) || 
             (this.sadiryear!=null &&
              this.sadiryear.equals(other.getSadiryear())));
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
        if (getExtensionData() != null) {
            _hashCode += getExtensionData().hashCode();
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
        if (getIssue_come() != null) {
            _hashCode += getIssue_come().hashCode();
        }
        if (getIn_accompanied() != null) {
            _hashCode += getIn_accompanied().hashCode();
        }
        _hashCode += getSec_level();
        _hashCode += new Long(getReferenceNo()).hashCode();
        _hashCode += getRef_date_dd();
        _hashCode += getRef_date_mm();
        _hashCode += getRef_date_yyyy();
        _hashCode += getCopy_number();
        if (getSubject() != null) {
            _hashCode += getSubject().hashCode();
        }
        if (getId_no() != null) {
            _hashCode += getId_no().hashCode();
        }
        if (getMob_no() != null) {
            _hashCode += getMob_no().hashCode();
        }
        if (getEmail() != null) {
            _hashCode += getEmail().hashCode();
        }
        if (getSadirno() != null) {
            _hashCode += getSadirno().hashCode();
        }
        if (getSadiryear() != null) {
            _hashCode += getSadiryear().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(ReplyDocumnet.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "ReplyDocumnet"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("extensionData");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ExtensionData"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "ExtensionDataObject"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("attachments");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "attachments"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://tempuri.org/", "attachmet"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        elemField.setItemQName(new javax.xml.namespace.QName("http://tempuri.org/", "attachmet"));
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("issue_come");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "issue_come"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("in_accompanied");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "in_accompanied"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sec_level");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "sec_level"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("referenceNo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "referenceNo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "long"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("ref_date_dd");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ref_date_dd"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("ref_date_mm");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ref_date_mm"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("ref_date_yyyy");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "ref_date_yyyy"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("copy_number");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "copy_number"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("subject");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "subject"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("id_no");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "Id_no"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("mob_no");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "mob_no"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("email");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "email"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sadirno");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "sadirno"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("sadiryear");
        elemField.setXmlName(new javax.xml.namespace.QName("http://tempuri.org/", "sadiryear"));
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
