package es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1;

public class CSIAgencyOutboundServicesInterfaceProxy implements es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesInterface {
  private String _endpoint = null;
  private es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesInterface cSIAgencyOutboundServicesInterface = null;
  
  public CSIAgencyOutboundServicesInterfaceProxy() {
    _initCSIAgencyOutboundServicesInterfaceProxy();
  }
  
  public CSIAgencyOutboundServicesInterfaceProxy(String endpoint) {
    _endpoint = endpoint;
    _initCSIAgencyOutboundServicesInterfaceProxy();
  }
  
  private void _initCSIAgencyOutboundServicesInterfaceProxy() {
    try {
      cSIAgencyOutboundServicesInterface = (new es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesPortLocator()).getCSIAgencyOutboundServicesPort();
      if (cSIAgencyOutboundServicesInterface != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)cSIAgencyOutboundServicesInterface)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)cSIAgencyOutboundServicesInterface)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (cSIAgencyOutboundServicesInterface != null)
      ((javax.xml.rpc.Stub)cSIAgencyOutboundServicesInterface)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.CSIAgencyOutboundServicesInterface getCSIAgencyOutboundServicesInterface() {
    if (cSIAgencyOutboundServicesInterface == null)
      _initCSIAgencyOutboundServicesInterfaceProxy();
    return cSIAgencyOutboundServicesInterface;
  }
  
  public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutboundResponse outboundSend(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.SendOutbound parameters) throws java.rmi.RemoteException{
    if (cSIAgencyOutboundServicesInterface == null)
      _initCSIAgencyOutboundServicesInterfaceProxy();
    return cSIAgencyOutboundServicesInterface.outboundSend(parameters);
  }
  
  public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.RejectOutboundResponse outboundReject(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.RejectOutbound parameters) throws java.rmi.RemoteException{
    if (cSIAgencyOutboundServicesInterface == null)
      _initCSIAgencyOutboundServicesInterfaceProxy();
    return cSIAgencyOutboundServicesInterface.outboundReject(parameters);
  }
  
  public es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.StatusInquiryResponse outboundStatusInquiry(es.cls.yesserintegration.sa.gov.yesser.NCS.CSIAgencyOutboundServices.version._0_1.StatusInquiry parameters) throws java.rmi.RemoteException{
    if (cSIAgencyOutboundServicesInterface == null)
      _initCSIAgencyOutboundServicesInterfaceProxy();
    return cSIAgencyOutboundServicesInterface.outboundStatusInquiry(parameters);
  }
  
  
}