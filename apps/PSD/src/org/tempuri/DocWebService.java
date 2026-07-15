/**
 * DocWebService.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public interface DocWebService extends javax.xml.rpc.Service {
    public java.lang.String getDocWebServiceSoapAddress();

    public org.tempuri.DocWebServiceSoap getDocWebServiceSoap() throws javax.xml.rpc.ServiceException;

    public org.tempuri.DocWebServiceSoap getDocWebServiceSoap(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
}
