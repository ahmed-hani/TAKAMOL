/**
 * IncidentManagementCTS_ServiceLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS;

public class IncidentManagementCTS_ServiceLocator extends org.apache.axis.client.Service implements es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_Service {

    public IncidentManagementCTS_ServiceLocator() {
    }


    public IncidentManagementCTS_ServiceLocator(org.apache.axis.EngineConfiguration config) {
        super(config);
    }

    public IncidentManagementCTS_ServiceLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName) throws javax.xml.rpc.ServiceException {
        super(wsdlLoc, sName);
    }

    //TODO change WSDL URL (stg/prod)
    // Use to get a proxy class for IncidentManagementCTS
    private java.lang.String IncidentManagementCTS_address = "http://ruhmpc-sm01.momra.net:14080/sc62server/ws"; // WSDL prod
//    private java.lang.String IncidentManagementCTS_address = "http://ruhmsv-esmapp01.momra.net:14080/sc62server/ws"; // WSDL stg

    public java.lang.String getIncidentManagementCTSAddress() {
        return IncidentManagementCTS_address;
    }

    // The WSDD service name defaults to the port name.
    private java.lang.String IncidentManagementCTSWSDDServiceName = "IncidentManagementCTS";

    public java.lang.String getIncidentManagementCTSWSDDServiceName() {
        return IncidentManagementCTSWSDDServiceName;
    }

    public void setIncidentManagementCTSWSDDServiceName(java.lang.String name) {
        IncidentManagementCTSWSDDServiceName = name;
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType getIncidentManagementCTS() throws javax.xml.rpc.ServiceException {
       java.net.URL endpoint;
        try {
            endpoint = new java.net.URL(IncidentManagementCTS_address);
        }
        catch (java.net.MalformedURLException e) {
            throw new javax.xml.rpc.ServiceException(e);
        }
        return getIncidentManagementCTS(endpoint);
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType getIncidentManagementCTS(java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
        try {
        	es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_BindingStub _stub = new es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_BindingStub(portAddress, this);
            _stub.setPortName(getIncidentManagementCTSWSDDServiceName());
            return _stub;
        }
        catch (org.apache.axis.AxisFault e) {
            return null;
        }
    }

    public void setIncidentManagementCTSEndpointAddress(java.lang.String address) {
        IncidentManagementCTS_address = address;
    }

    /**
     * For the given interface, get the stub implementation.
     * If this service has no port for the given interface,
     * then ServiceException is thrown.
     */
    public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
        try {
            if (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType.class.isAssignableFrom(serviceEndpointInterface)) {
            	es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_BindingStub _stub = new es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_BindingStub(new java.net.URL(IncidentManagementCTS_address), this);
                _stub.setPortName(getIncidentManagementCTSWSDDServiceName());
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
        if ("IncidentManagementCTS".equals(inputPortName)) {
            return getIncidentManagementCTS();
        }
        else  {
            java.rmi.Remote _stub = getPort(serviceEndpointInterface);
            ((org.apache.axis.client.Stub) _stub).setPortName(portName);
            return _stub;
        }
    }

    public javax.xml.namespace.QName getServiceName() {
        return new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTS");
    }

    private java.util.HashSet ports = null;

    public java.util.Iterator getPorts() {
        if (ports == null) {
            ports = new java.util.HashSet();
            ports.add(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTS"));
        }
        return ports.iterator();
    }

    /**
    * Set the endpoint address for the specified port name.
    */
    public void setEndpointAddress(java.lang.String portName, java.lang.String address) throws javax.xml.rpc.ServiceException {
        
if ("IncidentManagementCTS".equals(portName)) {
            setIncidentManagementCTSEndpointAddress(address);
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
