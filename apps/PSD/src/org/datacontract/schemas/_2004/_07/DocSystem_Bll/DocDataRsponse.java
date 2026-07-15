/**
 * DocDataRsponse.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.datacontract.schemas._2004._07.DocSystem_Bll;

public class DocDataRsponse  implements java.io.Serializable {
    private java.lang.Integer DEPT_CURRENT;

    private java.lang.String DEPT_CURRENT_NAME;

    private java.lang.Integer DOCDAT;

    private java.lang.Integer DOCNAT;

    private java.lang.Integer DOCNO;

    private java.lang.Integer DOCSTAT;

    private java.lang.String DOCSTAT_NAME;

    private java.lang.Integer DOCYY;

    private org.datacontract.schemas._2004._07.DocSystem_Bll.DocDtataDetils[] docDtataDetils;

    private java.lang.Integer FROM_OUTDEPT;

    private java.lang.String FROM_OUTDEPT_NAME;

    private java.lang.Integer IS_FAST;

    private java.lang.Integer IS_IMPORT;

    private java.lang.Integer IS_SECRET;

    private java.lang.Boolean isFounfData;

    private java.lang.String NATNAM;

    private java.lang.String SUBJECT;

    public DocDataRsponse() {
    }

    public DocDataRsponse(
           java.lang.Integer DEPT_CURRENT,
           java.lang.String DEPT_CURRENT_NAME,
           java.lang.Integer DOCDAT,
           java.lang.Integer DOCNAT,
           java.lang.Integer DOCNO,
           java.lang.Integer DOCSTAT,
           java.lang.String DOCSTAT_NAME,
           java.lang.Integer DOCYY,
           org.datacontract.schemas._2004._07.DocSystem_Bll.DocDtataDetils[] docDtataDetils,
           java.lang.Integer FROM_OUTDEPT,
           java.lang.String FROM_OUTDEPT_NAME,
           java.lang.Integer IS_FAST,
           java.lang.Integer IS_IMPORT,
           java.lang.Integer IS_SECRET,
           java.lang.Boolean isFounfData,
           java.lang.String NATNAM,
           java.lang.String SUBJECT) {
           this.DEPT_CURRENT = DEPT_CURRENT;
           this.DEPT_CURRENT_NAME = DEPT_CURRENT_NAME;
           this.DOCDAT = DOCDAT;
           this.DOCNAT = DOCNAT;
           this.DOCNO = DOCNO;
           this.DOCSTAT = DOCSTAT;
           this.DOCSTAT_NAME = DOCSTAT_NAME;
           this.DOCYY = DOCYY;
           this.docDtataDetils = docDtataDetils;
           this.FROM_OUTDEPT = FROM_OUTDEPT;
           this.FROM_OUTDEPT_NAME = FROM_OUTDEPT_NAME;
           this.IS_FAST = IS_FAST;
           this.IS_IMPORT = IS_IMPORT;
           this.IS_SECRET = IS_SECRET;
           this.isFounfData = isFounfData;
           this.NATNAM = NATNAM;
           this.SUBJECT = SUBJECT;
    }


    /**
     * Gets the DEPT_CURRENT value for this DocDataRsponse.
     * 
     * @return DEPT_CURRENT
     */
    public java.lang.Integer getDEPT_CURRENT() {
        return DEPT_CURRENT;
    }


    /**
     * Sets the DEPT_CURRENT value for this DocDataRsponse.
     * 
     * @param DEPT_CURRENT
     */
    public void setDEPT_CURRENT(java.lang.Integer DEPT_CURRENT) {
        this.DEPT_CURRENT = DEPT_CURRENT;
    }


    /**
     * Gets the DEPT_CURRENT_NAME value for this DocDataRsponse.
     * 
     * @return DEPT_CURRENT_NAME
     */
    public java.lang.String getDEPT_CURRENT_NAME() {
        return DEPT_CURRENT_NAME;
    }


    /**
     * Sets the DEPT_CURRENT_NAME value for this DocDataRsponse.
     * 
     * @param DEPT_CURRENT_NAME
     */
    public void setDEPT_CURRENT_NAME(java.lang.String DEPT_CURRENT_NAME) {
        this.DEPT_CURRENT_NAME = DEPT_CURRENT_NAME;
    }


    /**
     * Gets the DOCDAT value for this DocDataRsponse.
     * 
     * @return DOCDAT
     */
    public java.lang.Integer getDOCDAT() {
        return DOCDAT;
    }


    /**
     * Sets the DOCDAT value for this DocDataRsponse.
     * 
     * @param DOCDAT
     */
    public void setDOCDAT(java.lang.Integer DOCDAT) {
        this.DOCDAT = DOCDAT;
    }


    /**
     * Gets the DOCNAT value for this DocDataRsponse.
     * 
     * @return DOCNAT
     */
    public java.lang.Integer getDOCNAT() {
        return DOCNAT;
    }


    /**
     * Sets the DOCNAT value for this DocDataRsponse.
     * 
     * @param DOCNAT
     */
    public void setDOCNAT(java.lang.Integer DOCNAT) {
        this.DOCNAT = DOCNAT;
    }


    /**
     * Gets the DOCNO value for this DocDataRsponse.
     * 
     * @return DOCNO
     */
    public java.lang.Integer getDOCNO() {
        return DOCNO;
    }


    /**
     * Sets the DOCNO value for this DocDataRsponse.
     * 
     * @param DOCNO
     */
    public void setDOCNO(java.lang.Integer DOCNO) {
        this.DOCNO = DOCNO;
    }


    /**
     * Gets the DOCSTAT value for this DocDataRsponse.
     * 
     * @return DOCSTAT
     */
    public java.lang.Integer getDOCSTAT() {
        return DOCSTAT;
    }


    /**
     * Sets the DOCSTAT value for this DocDataRsponse.
     * 
     * @param DOCSTAT
     */
    public void setDOCSTAT(java.lang.Integer DOCSTAT) {
        this.DOCSTAT = DOCSTAT;
    }


    /**
     * Gets the DOCSTAT_NAME value for this DocDataRsponse.
     * 
     * @return DOCSTAT_NAME
     */
    public java.lang.String getDOCSTAT_NAME() {
        return DOCSTAT_NAME;
    }


    /**
     * Sets the DOCSTAT_NAME value for this DocDataRsponse.
     * 
     * @param DOCSTAT_NAME
     */
    public void setDOCSTAT_NAME(java.lang.String DOCSTAT_NAME) {
        this.DOCSTAT_NAME = DOCSTAT_NAME;
    }


    /**
     * Gets the DOCYY value for this DocDataRsponse.
     * 
     * @return DOCYY
     */
    public java.lang.Integer getDOCYY() {
        return DOCYY;
    }


    /**
     * Sets the DOCYY value for this DocDataRsponse.
     * 
     * @param DOCYY
     */
    public void setDOCYY(java.lang.Integer DOCYY) {
        this.DOCYY = DOCYY;
    }


    /**
     * Gets the docDtataDetils value for this DocDataRsponse.
     * 
     * @return docDtataDetils
     */
    public org.datacontract.schemas._2004._07.DocSystem_Bll.DocDtataDetils[] getDocDtataDetils() {
        return docDtataDetils;
    }


    /**
     * Sets the docDtataDetils value for this DocDataRsponse.
     * 
     * @param docDtataDetils
     */
    public void setDocDtataDetils(org.datacontract.schemas._2004._07.DocSystem_Bll.DocDtataDetils[] docDtataDetils) {
        this.docDtataDetils = docDtataDetils;
    }


    /**
     * Gets the FROM_OUTDEPT value for this DocDataRsponse.
     * 
     * @return FROM_OUTDEPT
     */
    public java.lang.Integer getFROM_OUTDEPT() {
        return FROM_OUTDEPT;
    }


    /**
     * Sets the FROM_OUTDEPT value for this DocDataRsponse.
     * 
     * @param FROM_OUTDEPT
     */
    public void setFROM_OUTDEPT(java.lang.Integer FROM_OUTDEPT) {
        this.FROM_OUTDEPT = FROM_OUTDEPT;
    }


    /**
     * Gets the FROM_OUTDEPT_NAME value for this DocDataRsponse.
     * 
     * @return FROM_OUTDEPT_NAME
     */
    public java.lang.String getFROM_OUTDEPT_NAME() {
        return FROM_OUTDEPT_NAME;
    }


    /**
     * Sets the FROM_OUTDEPT_NAME value for this DocDataRsponse.
     * 
     * @param FROM_OUTDEPT_NAME
     */
    public void setFROM_OUTDEPT_NAME(java.lang.String FROM_OUTDEPT_NAME) {
        this.FROM_OUTDEPT_NAME = FROM_OUTDEPT_NAME;
    }


    /**
     * Gets the IS_FAST value for this DocDataRsponse.
     * 
     * @return IS_FAST
     */
    public java.lang.Integer getIS_FAST() {
        return IS_FAST;
    }


    /**
     * Sets the IS_FAST value for this DocDataRsponse.
     * 
     * @param IS_FAST
     */
    public void setIS_FAST(java.lang.Integer IS_FAST) {
        this.IS_FAST = IS_FAST;
    }


    /**
     * Gets the IS_IMPORT value for this DocDataRsponse.
     * 
     * @return IS_IMPORT
     */
    public java.lang.Integer getIS_IMPORT() {
        return IS_IMPORT;
    }


    /**
     * Sets the IS_IMPORT value for this DocDataRsponse.
     * 
     * @param IS_IMPORT
     */
    public void setIS_IMPORT(java.lang.Integer IS_IMPORT) {
        this.IS_IMPORT = IS_IMPORT;
    }


    /**
     * Gets the IS_SECRET value for this DocDataRsponse.
     * 
     * @return IS_SECRET
     */
    public java.lang.Integer getIS_SECRET() {
        return IS_SECRET;
    }


    /**
     * Sets the IS_SECRET value for this DocDataRsponse.
     * 
     * @param IS_SECRET
     */
    public void setIS_SECRET(java.lang.Integer IS_SECRET) {
        this.IS_SECRET = IS_SECRET;
    }


    /**
     * Gets the isFounfData value for this DocDataRsponse.
     * 
     * @return isFounfData
     */
    public java.lang.Boolean getIsFounfData() {
        return isFounfData;
    }


    /**
     * Sets the isFounfData value for this DocDataRsponse.
     * 
     * @param isFounfData
     */
    public void setIsFounfData(java.lang.Boolean isFounfData) {
        this.isFounfData = isFounfData;
    }


    /**
     * Gets the NATNAM value for this DocDataRsponse.
     * 
     * @return NATNAM
     */
    public java.lang.String getNATNAM() {
        return NATNAM;
    }


    /**
     * Sets the NATNAM value for this DocDataRsponse.
     * 
     * @param NATNAM
     */
    public void setNATNAM(java.lang.String NATNAM) {
        this.NATNAM = NATNAM;
    }


    /**
     * Gets the SUBJECT value for this DocDataRsponse.
     * 
     * @return SUBJECT
     */
    public java.lang.String getSUBJECT() {
        return SUBJECT;
    }


    /**
     * Sets the SUBJECT value for this DocDataRsponse.
     * 
     * @param SUBJECT
     */
    public void setSUBJECT(java.lang.String SUBJECT) {
        this.SUBJECT = SUBJECT;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof DocDataRsponse)) return false;
        DocDataRsponse other = (DocDataRsponse) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.DEPT_CURRENT==null && other.getDEPT_CURRENT()==null) || 
             (this.DEPT_CURRENT!=null &&
              this.DEPT_CURRENT.equals(other.getDEPT_CURRENT()))) &&
            ((this.DEPT_CURRENT_NAME==null && other.getDEPT_CURRENT_NAME()==null) || 
             (this.DEPT_CURRENT_NAME!=null &&
              this.DEPT_CURRENT_NAME.equals(other.getDEPT_CURRENT_NAME()))) &&
            ((this.DOCDAT==null && other.getDOCDAT()==null) || 
             (this.DOCDAT!=null &&
              this.DOCDAT.equals(other.getDOCDAT()))) &&
            ((this.DOCNAT==null && other.getDOCNAT()==null) || 
             (this.DOCNAT!=null &&
              this.DOCNAT.equals(other.getDOCNAT()))) &&
            ((this.DOCNO==null && other.getDOCNO()==null) || 
             (this.DOCNO!=null &&
              this.DOCNO.equals(other.getDOCNO()))) &&
            ((this.DOCSTAT==null && other.getDOCSTAT()==null) || 
             (this.DOCSTAT!=null &&
              this.DOCSTAT.equals(other.getDOCSTAT()))) &&
            ((this.DOCSTAT_NAME==null && other.getDOCSTAT_NAME()==null) || 
             (this.DOCSTAT_NAME!=null &&
              this.DOCSTAT_NAME.equals(other.getDOCSTAT_NAME()))) &&
            ((this.DOCYY==null && other.getDOCYY()==null) || 
             (this.DOCYY!=null &&
              this.DOCYY.equals(other.getDOCYY()))) &&
            ((this.docDtataDetils==null && other.getDocDtataDetils()==null) || 
             (this.docDtataDetils!=null &&
              java.util.Arrays.equals(this.docDtataDetils, other.getDocDtataDetils()))) &&
            ((this.FROM_OUTDEPT==null && other.getFROM_OUTDEPT()==null) || 
             (this.FROM_OUTDEPT!=null &&
              this.FROM_OUTDEPT.equals(other.getFROM_OUTDEPT()))) &&
            ((this.FROM_OUTDEPT_NAME==null && other.getFROM_OUTDEPT_NAME()==null) || 
             (this.FROM_OUTDEPT_NAME!=null &&
              this.FROM_OUTDEPT_NAME.equals(other.getFROM_OUTDEPT_NAME()))) &&
            ((this.IS_FAST==null && other.getIS_FAST()==null) || 
             (this.IS_FAST!=null &&
              this.IS_FAST.equals(other.getIS_FAST()))) &&
            ((this.IS_IMPORT==null && other.getIS_IMPORT()==null) || 
             (this.IS_IMPORT!=null &&
              this.IS_IMPORT.equals(other.getIS_IMPORT()))) &&
            ((this.IS_SECRET==null && other.getIS_SECRET()==null) || 
             (this.IS_SECRET!=null &&
              this.IS_SECRET.equals(other.getIS_SECRET()))) &&
            ((this.isFounfData==null && other.getIsFounfData()==null) || 
             (this.isFounfData!=null &&
              this.isFounfData.equals(other.getIsFounfData()))) &&
            ((this.NATNAM==null && other.getNATNAM()==null) || 
             (this.NATNAM!=null &&
              this.NATNAM.equals(other.getNATNAM()))) &&
            ((this.SUBJECT==null && other.getSUBJECT()==null) || 
             (this.SUBJECT!=null &&
              this.SUBJECT.equals(other.getSUBJECT())));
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
        if (getDEPT_CURRENT() != null) {
            _hashCode += getDEPT_CURRENT().hashCode();
        }
        if (getDEPT_CURRENT_NAME() != null) {
            _hashCode += getDEPT_CURRENT_NAME().hashCode();
        }
        if (getDOCDAT() != null) {
            _hashCode += getDOCDAT().hashCode();
        }
        if (getDOCNAT() != null) {
            _hashCode += getDOCNAT().hashCode();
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
        if (getDOCYY() != null) {
            _hashCode += getDOCYY().hashCode();
        }
        if (getDocDtataDetils() != null) {
            for (int i=0;
                 i<java.lang.reflect.Array.getLength(getDocDtataDetils());
                 i++) {
                java.lang.Object obj = java.lang.reflect.Array.get(getDocDtataDetils(), i);
                if (obj != null &&
                    !obj.getClass().isArray()) {
                    _hashCode += obj.hashCode();
                }
            }
        }
        if (getFROM_OUTDEPT() != null) {
            _hashCode += getFROM_OUTDEPT().hashCode();
        }
        if (getFROM_OUTDEPT_NAME() != null) {
            _hashCode += getFROM_OUTDEPT_NAME().hashCode();
        }
        if (getIS_FAST() != null) {
            _hashCode += getIS_FAST().hashCode();
        }
        if (getIS_IMPORT() != null) {
            _hashCode += getIS_IMPORT().hashCode();
        }
        if (getIS_SECRET() != null) {
            _hashCode += getIS_SECRET().hashCode();
        }
        if (getIsFounfData() != null) {
            _hashCode += getIsFounfData().hashCode();
        }
        if (getNATNAM() != null) {
            _hashCode += getNATNAM().hashCode();
        }
        if (getSUBJECT() != null) {
            _hashCode += getSUBJECT().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(DocDataRsponse.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocDataRsponse"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DEPT_CURRENT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DEPT_CURRENT"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DEPT_CURRENT_NAME");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DEPT_CURRENT_NAME"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DOCDAT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DOCDAT"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("DOCNAT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DOCNAT"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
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
        elemField.setFieldName("DOCYY");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DOCYY"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("docDtataDetils");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocDtataDetils"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocDtataDetils"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        elemField.setItemQName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "DocDtataDetils"));
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("FROM_OUTDEPT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "FROM_OUTDEPT"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("FROM_OUTDEPT_NAME");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "FROM_OUTDEPT_NAME"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("IS_FAST");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "IS_FAST"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("IS_IMPORT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "IS_IMPORT"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("IS_SECRET");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "IS_SECRET"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "int"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("isFounfData");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "IsFounfData"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "boolean"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("NATNAM");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "NATNAM"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(true);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("SUBJECT");
        elemField.setXmlName(new javax.xml.namespace.QName("http://schemas.datacontract.org/2004/07/DocSystem.Bll", "SUBJECT"));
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
