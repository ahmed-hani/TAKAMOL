/**
 * DocWebServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public class DocWebServiceLocator extends org.apache.axis.client.Service implements org.tempuri.DocWebService {

    public DocWebServiceLocator() {
    }


    public DocWebServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public DocWebServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    // Use to get a proxy class for DocWebServiceSoap
    private java.lang.String DocWebServiceSoap_address = "http://10.16.16.45/WebAppDocRecv/DocWebService.asmx";

    public java.lang.String getDocWebServiceSoapAddress() {
        return DocWebServiceSoap_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String DocWebServiceSoapWSDDServiceName = "DocWebServiceSoap";

    public java.lang.String getDocWebServiceSoapWSDDServiceName() {
        return DocWebServiceSoapWSDDServiceName;
    }

    public void setDocWebServiceSoapWSDDServiceName(java.lang.String name) {
        DocWebServiceSoapWSDDServiceName = name;
    }

    public org.tempuri.DocWebServiceSoap getDocWebServiceSoap() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(DocWebServiceSoap_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getDocWebServiceSoap(endpoint);
    }

    public org.tempuri.DocWebServiceSoap getDocWebServiceSoap(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
            org.tempuri.DocWebServiceSoapStub _stub = new org.tempuri.DocWebServiceSoapStub(portAddress, this);
            _stub.setPortName(getDocWebServiceSoapWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setDocWebServiceSoapEndpointAddress(java.lang.String address) {
        DocWebServiceSoap_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (org.tempuri.DocWebServiceSoap.class.isAssignableFrom(serviceEndpointInterface)) {
                org.tempuri.DocWebServiceSoapStub _stub = new org.tempuri.DocWebServiceSoapStub(new java.net.URL(DocWebServiceSoap_address), this);
                _stub.setPortName(getDocWebServiceSoapWSDDServiceName());
                return _stub;
            }
        }
        catch (java.lang.Throwable t) {
            throw new javax.xml.rpc.ServiceException(t);
        }
        throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  " + (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        if (portName == null) {
            return getPort(serviceEndpointInterface);
        }
        java.lang.String inputPortName = portName.getLocalPart();
        if ("DocWebServiceSoap".equals(inputPortName)) {
            return getDocWebServiceSoap();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://tempuri.org/", "DocWebService");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://tempuri.org/", "DocWebServiceSoap"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("DocWebServiceSoap".equals(portName)) {
            setDocWebServiceSoapEndpointAddress(address);
        }
        else 
{ // Unknown Port Name
            throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
        }
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        setEndpointAddress(portName.getLocalPart(), address);
    }

}
