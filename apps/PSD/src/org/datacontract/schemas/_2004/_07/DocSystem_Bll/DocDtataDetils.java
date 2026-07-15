/**
 * DocDtataDetils.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.datacontract.schemas._2004._07.DocSystem_Bll;

public class DocDtataDetils  implements java.io.Serializable {
    private java.lang.String DEPTNO;

    private java.lang.String DEPT_NAME;

    private java.lang.Integer DOCNO;

    private java.lang.Integer DOCSTAT;

    private java.lang.String DOCSTAT_NAME;

    private java.lang.Integer TRNID;

    private java.lang.String TRN_DATE;

    public DocDtataDetils() {
    }

    public DocDtataDetils(
           java.lang.String DEPTNO,
           java.lang.String DEPT_NAME,
           java.lang.Integer DOCNO,
           java.lang.Integer DOCSTAT,
           java.lang.String DOCSTAT_NAME,
           java.lang.Integer TRNID,
           java.lang.String TRN_DATE) {
           this.DEPTNO = DEPTNO;
           this.DEPT_NAME = DEPT_NAME;
           this.DOCNO = DOCNO;
           this.DOCSTAT = DOCSTAT;
           this.DOCSTAT_NAME = DOCSTAT_NAME;
           this.TRNID = TRNID;
           this.TRN_DATE = TRN_DATE;
    }


    /**
     * Gets the DEPTNO value for this DocDtataDetils.
     * 
     * @return DEPTNO
     */
    public java.lang.String getDEPTNO() {
        return DEPTNO;
    }


    /**
     * Sets the DEPTNO value for this DocDtataDetils.
     * 
     * @param DEPTNO
     */
    public void setDEPTNO(java.lang.String DEPTNO) {
        this.DEPTNO = DEPTNO;
    }


    /**
     * Gets the DEPT_NAME value for this DocDtataDetils.
     * 
     * @return DEPT_NAME
     */
    public java.lang.String getDEPT_NAME() {
        return DEPT_NAME;
    }


    /**
     * Sets the DEPT_NAME value for this DocDtataDetils.
     * 
     * @param DEPT_NAME
     */
    public void setDEPT_NAME(java.lang.String DEPT_NAME) {
        this.DEPT_NAME = DEPT_NAME;
    }


    /**
     * Gets the DOCNO value for this DocDtataDetils.
     * 
     * @return DOCNO
     */
    public java.lang.Integer getDOCNO() {
        return DOCNO;
    }


    /**
     * Sets the DOCNO value for this DocDtataDetils.
     * 
     * @param DOCNO
     */
    public void setDOCNO(java.lang.Integer DOCNO) {
        this.DOCNO = DOCNO;
    }


    /**
     * Gets the DOCSTAT value for this DocDtataDetils.
     * 
     * @return DOCSTAT
     */
    public java.lang.Integer getDOCSTAT() {
        return DOCSTAT;
    }


    /**
     * Sets the DOCSTAT value for this DocDtataDetils.
     * 
     * @param DOCSTAT
     */
    public void setDOCSTAT(java.lang.Integer DOCSTAT) {
        this.DOCSTAT = DOCSTAT;
    }


    /**
     * Gets the DOCSTAT_NAME value for this DocDtataDetils.
     * 
     * @return DOCSTAT_NAME
     */
    public java.lang.String getDOCSTAT_NAME() {
        return DOCSTAT_NAME;
    }


    /**
     * Sets the DOCSTAT_NAME value for this DocDtataDetils.
     * 
     * @param DOCSTAT_NAME
     */
    public void setDOCSTAT_NAME(java.lang.String DOCSTAT_NAME) {
        this.DOCSTAT_NAME = DOCSTAT_NAME;
    }


    /**
     * Gets the TRNID value for this DocDtataDetils.
     * 
     * @return TRNID
     */
    public java.lang.Integer getTRNID() {
        return TRNID;
    }


    /**
     * Sets the TRNID value for this DocDtataDetils.
     * 
     * @param TRNID
     */
    public void setTRNID(java.lang.Integer TRNID) {
        this.TRNID = TRNID;
    }


    /**
     * Gets the TRN_DATE value for this DocDtataDetils.
     * 
     * @return TRN_DATE
     */
    public java.lang.String getTRN_DATE() {
        return TRN_DATE;
    }


    /**
     * Sets the TRN_DATE value for this DocDtataDetils.
     * 
     * @param TRN_DATE
     */
    public void setTRN_DATE(java.lang.String TRN_DATE) {
        this.TRN_DATE = TRN_DATE;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DocDtataDetils)) return false;
        DocDtataDetils other = (DocDtataDetils) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.DEPTNO==null && other.getDEPTNO()==null) || 
             (this.DEPTNO!=null &&
              this.DEPTNO.equals(other.getDEPTNO()))) &&
            ((this.DEPT_NAME==null && other.getDEPT_NAME()==null) || 
             (this.DEPT_NAME!=null &&
              this.DEPT_NAME.equals(other.getDEPT_NAME()))) &&
            ((this.DOCNO==null && other.getDOCNO()==null) || 
             (this.DOCNO!=null &&
              this.DOCNO.equals(other.getDOCNO()))) &&
            ((this.DOCSTAT==null && other.getDOCSTAT()==null) || 
             (this.DOCSTAT!=null &&
              this.DOCSTAT.equals(other.getDOCSTAT()))) &&
            ((this.DOCSTAT_NAME==null && other.getDOCSTAT_NAME()==null) || 
             (this.DOCSTAT_NAME!=null &&
              this.DOCSTAT_NAME.equals(other.getDOCSTAT_NAME()))) &&
            ((this.TRNID==null && other.getTRNID()==null) || 
             (this.TRNID!=null &&
              this.TRNID.equals(other.getTRNID()))) &&
            ((this.TRN_DATE==null && other.getTRN_DATE()==null) || 
             (this.TRN_DATE!=null &&
              this.TRN_DATE.equals(other.getTRN_DATE())));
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
        if (getDEPTNO() != null) {
            _hashCode += getDEPTNO().hashCode();
        }
        if (getDEPT_NAME() != null) {
            _hashCode += getDEPT_NAME().hashCode();
        }
        if (getDOCNO() != null) {
            _hashCode += getDOCNO().hashCode();
        }
        if (getDOCSTAT() != null) {
            _hashCode += getDOCSTAT().hashCode();
        }
        if (getDOCSTAT_NAME() != null) {
            _hashCode += getDOCSTAT_NAME().hashCode();
        }
        if (getTRNID() != null) {
            _hashCode += getTRNID().hashCode();
        }
        if (getTRN_DATE() != null) {
            _hashCode += getTRN_DATE().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DocDtataDetils.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocDtataDetils"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DEPTNO");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DEPTNO"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DEPT_NAME");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DEPT_NAME"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DOCNO");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DOCNO"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DOCSTAT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DOCSTAT"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DOCSTAT_NAME");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DOCSTAT_NAME"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("TRNID");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "TRNID"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("TRN_DATE");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "TRN_DATE"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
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

}
