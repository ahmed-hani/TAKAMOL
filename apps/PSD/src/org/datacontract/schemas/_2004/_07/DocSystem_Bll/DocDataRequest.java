/**
 * DocDataRequest.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.datacontract.schemas._2004._07.DocSystem_Bll;

public class DocDataRequest  implements java.io.Serializable {
    private java.lang.Integer dateFrom;

    private java.lang.Integer dateTo;

    private java.lang.Integer deptNum;

    private java.lang.Integer docno;

    private java.lang.Integer is_secret;

    public DocDataRequest() {
    }

    public DocDataRequest(
           java.lang.Integer dateFrom,
           java.lang.Integer dateTo,
           java.lang.Integer deptNum,
           java.lang.Integer docno,
           java.lang.Integer is_secret) {
           this.dateFrom = dateFrom;
           this.dateTo = dateTo;
           this.deptNum = deptNum;
           this.docno = docno;
           this.is_secret = is_secret;
    }


    /**
     * Gets the dateFrom value for this DocDataRequest.
     * 
     * @return dateFrom
     */
    public java.lang.Integer getDateFrom() {
        return dateFrom;
    }


    /**
     * Sets the dateFrom value for this DocDataRequest.
     * 
     * @param dateFrom
     */
    public void setDateFrom(java.lang.Integer dateFrom) {
        this.dateFrom = dateFrom;
    }


    /**
     * Gets the dateTo value for this DocDataRequest.
     * 
     * @return dateTo
     */
    public java.lang.Integer getDateTo() {
        return dateTo;
    }


    /**
     * Sets the dateTo value for this DocDataRequest.
     * 
     * @param dateTo
     */
    public void setDateTo(java.lang.Integer dateTo) {
        this.dateTo = dateTo;
    }


    /**
     * Gets the deptNum value for this DocDataRequest.
     * 
     * @return deptNum
     */
    public java.lang.Integer getDeptNum() {
        return deptNum;
    }


    /**
     * Sets the deptNum value for this DocDataRequest.
     * 
     * @param deptNum
     */
    public void setDeptNum(java.lang.Integer deptNum) {
        this.deptNum = deptNum;
    }


    /**
     * Gets the docno value for this DocDataRequest.
     * 
     * @return docno
     */
    public java.lang.Integer getDocno() {
        return docno;
    }


    /**
     * Sets the docno value for this DocDataRequest.
     * 
     * @param docno
     */
    public void setDocno(java.lang.Integer docno) {
        this.docno = docno;
    }


    /**
     * Gets the is_secret value for this DocDataRequest.
     * 
     * @return is_secret
     */
    public java.lang.Integer getIs_secret() {
        return is_secret;
    }


    /**
     * Sets the is_secret value for this DocDataRequest.
     * 
     * @param is_secret
     */
    public void setIs_secret(java.lang.Integer is_secret) {
        this.is_secret = is_secret;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DocDataRequest)) return false;
        DocDataRequest other = (DocDataRequest) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.dateFrom==null && other.getDateFrom()==null) || 
             (this.dateFrom!=null &&
              this.dateFrom.equals(other.getDateFrom()))) &&
            ((this.dateTo==null && other.getDateTo()==null) || 
             (this.dateTo!=null &&
              this.dateTo.equals(other.getDateTo()))) &&
            ((this.deptNum==null && other.getDeptNum()==null) || 
             (this.deptNum!=null &&
              this.deptNum.equals(other.getDeptNum()))) &&
            ((this.docno==null && other.getDocno()==null) || 
             (this.docno!=null &&
              this.docno.equals(other.getDocno()))) &&
            ((this.is_secret==null && other.getIs_secret()==null) || 
             (this.is_secret!=null &&
              this.is_secret.equals(other.getIs_secret())));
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
        if (getDateFrom() != null) {
            _hashCode += getDateFrom().hashCode();
        }
        if (getDateTo() != null) {
            _hashCode += getDateTo().hashCode();
        }
        if (getDeptNum() != null) {
            _hashCode += getDeptNum().hashCode();
        }
        if (getDocno() != null) {
            _hashCode += getDocno().hashCode();
        }
        if (getIs_secret() != null) {
            _hashCode += getIs_secret().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DocDataRequest.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocDataRequest"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dateFrom");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DateFrom"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("dateTo");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DateTo"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("deptNum");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DeptNum"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docno");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "docno"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("is_secret");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "is_secret"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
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
