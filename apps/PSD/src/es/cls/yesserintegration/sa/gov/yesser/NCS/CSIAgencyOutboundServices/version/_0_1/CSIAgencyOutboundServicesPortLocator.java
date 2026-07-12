/**
 * CSIAgencyOutboundServicesPortLocator.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class CSIAgencyOutboundServicesPortLocator extends org.apache.axis.client.Service implements
		es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesPort {

	public CSIAgencyOutboundServicesPortLocator() {
	}

	public CSIAgencyOutboundServicesPortLocator(org.apache.axis.EngineConfiguration config) {
		super(config);
	}

	public CSIAgencyOutboundServicesPortLocator(java.lang.String wsdlLoc, javax.xml.namespace.QName sName)
			throws javax.xml.rpc.ServiceException {
		super(wsdlLoc, sName);
	}

	// Use to get a proxy class for CSIAgencyOutboundServicesPort
	// private java.lang.String CSIAgencyOutboundServicesPort_address =
	// "http://localhost/CSIAgencyOutboundServices";
	// private java.lang.String CSIAgencyOutboundServicesPort_address =
	// "http://ruhmtv-murysr01.momra.net/AgencyOutboundService/YESSER.NCS.CSI.AgencyOutboundServices.AgencyOutboundServices.svc";
	private java.lang.String CSIAgencyOutboundServicesPort_address = "http://ruhmpv-murysr01.momra.net/AgencyOutboundService/YESSER.NCS.CSI.AgencyOutboundServices.AgencyOutboundServices.svc";

	@Override
	public java.lang.String getCSIAgencyOutboundServicesPortAddress() {
		return CSIAgencyOutboundServicesPort_address;
	}

	// The WSDD service name defaults to the port name.
	private java.lang.String CSIAgencyOutboundServicesPortWSDDServiceName = "CSIAgencyOutboundServicesPort";

	public java.lang.String getCSIAgencyOutboundServicesPortWSDDServiceName() {
		return CSIAgencyOutboundServicesPortWSDDServiceName;
	}

	public void setCSIAgencyOutboundServicesPortWSDDServiceName(java.lang.String name) {
		CSIAgencyOutboundServicesPortWSDDServiceName = name;
	}

	@Override
	public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesInterface getCSIAgencyOutboundServicesPort()
			throws javax.xml.rpc.ServiceException {
		java.net.URL endpoint;
		try {
			endpoint = new java.net.URL(CSIAgencyOutboundServicesPort_address);
		} catch (java.net.MalformedURLException e) {
			throw new javax.xml.rpc.ServiceException(e);
		}
		return getCSIAgencyOutboundServicesPort(endpoint);
	}

	@Override
	public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesInterface getCSIAgencyOutboundServicesPort(
			java.net.URL portAddress) throws javax.xml.rpc.ServiceException {
		try {
			es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub _stub = new es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub(
					portAddress, this);
			_stub.setPortName(getCSIAgencyOutboundServicesPortWSDDServiceName());
			return _stub;
		} catch (org.apache.axis.AxisFault e) {
			return null;
		}
	}

	public void setCSIAgencyOutboundServicesPortEndpointAddress(java.lang.String address) {
		CSIAgencyOutboundServicesPort_address = address;
	}

	/**
	 * For the given interface, get the stub implementation. If this service has
	 * no port for the given interface, then ServiceException is thrown.
	 */
	@Override
	public java.rmi.Remote getPort(Class serviceEndpointInterface) throws javax.xml.rpc.ServiceException {
		try {
			if (es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesInterface.class
					.isAssignableFrom(serviceEndpointInterface)) {
				es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub _stub = new es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.BasicHttpBinding_CSIAgencyOutboundServicesInterfaceStub(
						new java.net.URL(CSIAgencyOutboundServicesPort_address), this);
				_stub.setPortName(getCSIAgencyOutboundServicesPortWSDDServiceName());
				return _stub;
			}
		} catch (java.lang.Throwable t) {
			throw new javax.xml.rpc.ServiceException(t);
		}
		throw new javax.xml.rpc.ServiceException("There is no stub implementation for the interface:  "
				+ (serviceEndpointInterface == null ? "null" : serviceEndpointInterface.getName()));
	}

	/**
	 * For the given interface, get the stub implementation. If this service has
	 * no port for the given interface, then ServiceException is thrown.
	 */
	@Override
	public java.rmi.Remote getPort(javax.xml.namespace.QName portName, Class serviceEndpointInterface)
			throws javax.xml.rpc.ServiceException {
		if (portName == null) {
			return getPort(serviceEndpointInterface);
		}
		java.lang.String inputPortName = portName.getLocalPart();
		if ("CSIAgencyOutboundServicesPort".equals(inputPortName)) {
			return getCSIAgencyOutboundServicesPort();
		} else {
			java.rmi.Remote _stub = getPort(serviceEndpointInterface);
			((org.apache.axis.client.Stub) _stub).setPortName(portName);
			return _stub;
		}
	}

	@Override
	public javax.xml.namespace.QName getServiceName() {
		return new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1",
				"CSIAgencyOutboundServicesPort");
	}

	private java.util.HashSet ports = null;

	@Override
	public java.util.Iterator getPorts() {
		if (ports == null) {
			ports = new java.util.HashSet();
			ports.add(new javax.xml.namespace.QName("http://yesser.gov.sa/NCS/CSIAgencyOutboundServices/version/0.1",
					"CSIAgencyOutboundServicesPort"));
		}
		return ports.iterator();
	}

	/**
	 * Set the endpoint address for the specified port name.
	 */
	public void setEndpointAddress(java.lang.String portName, java.lang.String address)
			throws javax.xml.rpc.ServiceException {

		if ("CSIAgencyOutboundServicesPort".equals(portName)) {
			setCSIAgencyOutboundServicesPortEndpointAddress(address);
		} else { // Unknown Port Name
			throw new javax.xml.rpc.ServiceException(" Cannot set Endpoint Address for Unknown Port" + portName);
		}
	}

	/**
	 * Set the endpoint address for the specified port name.
	 */
	public void setEndpointAddress(javax.xml.namespace.QName portName, java.lang.String address)
			throws javax.xml.rpc.ServiceException {
		setEndpointAddress(portName.getLocalPart(), address);
	}

}
