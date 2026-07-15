/**
 * IncomingDocumentReportSummaryInfo.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.ws;

public class IncomingDocumentReportSummaryInfo  implements java.io.Serializable {
    private java.lang.String document_importance;

    private java.lang.String total_incoming_documents;

    private java.lang.String ended_documents;

    private java.lang.String exported_documents;

    private java.lang.String pended_documents;

    public IncomingDocumentReportSummaryInfo() {
    }

    public IncomingDocumentReportSummaryInfo(
           java.lang.String document_importance,
           java.lang.String total_incoming_documents,
           java.lang.String ended_documents,
           java.lang.String exported_documents,
           java.lang.String pended_documents) {
           this.document_importance = document_importance;
           this.total_incoming_documents = total_incoming_documents;
           this.ended_documents = ended_documents;
           this.exported_documents = exported_documents;
           this.pended_documents = pended_documents;
    }


    /**
     * Gets the document_importance value for this IncomingDocumentReportSummaryInfo.
     * 
     * @return document_importance
     */
    public java.lang.String getDocument_importance() {
        return document_importance;
    }


    /**
     * Sets the document_importance value for this IncomingDocumentReportSummaryInfo.
     * 
     * @param document_importance
     */
    public void setDocument_importance(java.lang.String document_importance) {
        this.document_importance = document_importance;
    }


    /**
     * Gets the total_incoming_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @return total_incoming_documents
     */
    public java.lang.String getTotal_incoming_documents() {
        return total_incoming_documents;
    }


    /**
     * Sets the total_incoming_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @param total_incoming_documents
     */
    public void setTotal_incoming_documents(java.lang.String total_incoming_documents) {
        this.total_incoming_documents = total_incoming_documents;
    }


    /**
     * Gets the ended_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @return ended_documents
     */
    public java.lang.String getEnded_documents() {
        return ended_documents;
    }


    /**
     * Sets the ended_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @param ended_documents
     */
    public void setEnded_documents(java.lang.String ended_documents) {
        this.ended_documents = ended_documents;
    }


    /**
     * Gets the exported_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @return exported_documents
     */
    public java.lang.String getExported_documents() {
        return exported_documents;
    }


    /**
     * Sets the exported_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @param exported_documents
     */
    public void setExported_documents(java.lang.String exported_documents) {
        this.exported_documents = exported_documents;
    }


    /**
     * Gets the pended_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @return pended_documents
     */
    public java.lang.String getPended_documents() {
        return pended_documents;
    }


    /**
     * Sets the pended_documents value for this IncomingDocumentReportSummaryInfo.
     * 
     * @param pended_documents
     */
    public void setPended_documents(java.lang.String pended_documents) {
        this.pended_documents = pended_documents;
    }

    private java.lang.Object __equalsCalc = null;
    public synchronized boolean equals(java.lang.Object obj) {
        if (!(obj instanceof IncomingDocumentReportSummaryInfo)) return false;
        IncomingDocumentReportSummaryInfo other = (IncomingDocumentReportSummaryInfo) obj;
        if (obj == null) return false;
        if (this == obj) return true;
        if (__equalsCalc != null) {
            return (__equalsCalc == obj);
        }
        __equalsCalc = obj;
        boolean _equals;
        _equals = true && 
            ((this.document_importance==null && other.getDocument_importance()==null) || 
             (this.document_importance!=null &&
              this.document_importance.equals(other.getDocument_importance()))) &&
            ((this.total_incoming_documents==null && other.getTotal_incoming_documents()==null) || 
             (this.total_incoming_documents!=null &&
              this.total_incoming_documents.equals(other.getTotal_incoming_documents()))) &&
            ((this.ended_documents==null && other.getEnded_documents()==null) || 
             (this.ended_documents!=null &&
              this.ended_documents.equals(other.getEnded_documents()))) &&
            ((this.exported_documents==null && other.getExported_documents()==null) || 
             (this.exported_documents!=null &&
              this.exported_documents.equals(other.getExported_documents()))) &&
            ((this.pended_documents==null && other.getPended_documents()==null) || 
             (this.pended_documents!=null &&
              this.pended_documents.equals(other.getPended_documents())));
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
        if (getDocument_importance() != null) {
            _hashCode += getDocument_importance().hashCode();
        }
        if (getTotal_incoming_documents() != null) {
            _hashCode += getTotal_incoming_documents().hashCode();
        }
        if (getEnded_documents() != null) {
            _hashCode += getEnded_documents().hashCode();
        }
        if (getExported_documents() != null) {
            _hashCode += getExported_documents().hashCode();
        }
        if (getPended_documents() != null) {
            _hashCode += getPended_documents().hashCode();
        }
        __hashCodeCalc = false;
        return _hashCode;
    }

    // Type metadata
    private static org.apache.axis.description.TypeDesc typeDesc =
        new org.apache.axis.description.TypeDesc(IncomingDocumentReportSummaryInfo.class, true);

    static {
        typeDesc.setXmlType(new javax.xml.namespace.QName("http://ws.es/", "incomingDocumentReportSummaryInfo"));
        org.apache.axis.description.ElementDesc elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("document_importance");
        elemField.setXmlName(new javax.xml.namespace.QName("", "document_importance"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("total_incoming_documents");
        elemField.setXmlName(new javax.xml.namespace.QName("", "total_incoming_documents"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("ended_documents");
        elemField.setXmlName(new javax.xml.namespace.QName("", "ended_documents"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("exported_documents");
        elemField.setXmlName(new javax.xml.namespace.QName("", "exported_documents"));
        elemField.setXmlType(new javax.xml.namespace.QName("http://www.w3.org/2001/XMLSchema", "string"));
        elemField.setMinOccurs(0);
        elemField.setNillable(false);
        typeDesc.addFieldDesc(elemField);
        elemField = new org.apache.axis.description.ElementDesc();
        elemField.setFieldName("pended_documents");
        elemField.setXmlName(new javax.xml.namespace.QName("", "pended_documents"));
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
