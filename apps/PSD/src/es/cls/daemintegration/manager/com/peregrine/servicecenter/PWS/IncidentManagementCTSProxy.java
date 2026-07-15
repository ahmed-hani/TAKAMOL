package es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS;

public class IncidentManagementCTSProxy implements es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType {
  private String _endpoint = null;
  private es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType incidentManagementCTS_PortType = null;
  
  public IncidentManagementCTSProxy() {
    _initIncidentManagementCTSProxy();
  }
  
  public IncidentManagementCTSProxy(String endpoint) {
    _endpoint = endpoint;
    _initIncidentManagementCTSProxy();
  }
  
  private void _initIncidentManagementCTSProxy() {
    try {
      incidentManagementCTS_PortType = (new es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_ServiceLocator()).getIncidentManagementCTS();
      if (incidentManagementCTS_PortType != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)incidentManagementCTS_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)incidentManagementCTS_PortType)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (incidentManagementCTS_PortType != null)
      ((javax.xml.rpc.Stub)incidentManagementCTS_PortType)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType getIncidentManagementCTS_PortType() {
    if (incidentManagementCTS_PortType == null)
      _initIncidentManagementCTSProxy();
    return incidentManagementCTS_PortType;
  }
  
  public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse retrieveIncidentManagementCTS(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSRequest retrieveIncidentManagementCTSRequest) throws java.rmi.RemoteException{
    if (incidentManagementCTS_PortType == null)
      _initIncidentManagementCTSProxy();
    return incidentManagementCTS_PortType.retrieveIncidentManagementCTS(retrieveIncidentManagementCTSRequest);
  }
  
  public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse retrieveIncidentManagementCTSKeysList(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListRequest retrieveIncidentManagementCTSKeysListRequest) throws java.rmi.RemoteException{
    if (incidentManagementCTS_PortType == null)
      _initIncidentManagementCTSProxy();
    return incidentManagementCTS_PortType.retrieveIncidentManagementCTSKeysList(retrieveIncidentManagementCTSKeysListRequest);
  }
  
  public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse retrieveIncidentManagementCTSList(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListRequest retrieveIncidentManagementCTSListRequest) throws java.rmi.RemoteException{
    if (incidentManagementCTS_PortType == null)
      _initIncidentManagementCTSProxy();
    return incidentManagementCTS_PortType.retrieveIncidentManagementCTSList(retrieveIncidentManagementCTSListRequest);
  }
  
  public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse createIncidentManagementCTS(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSRequest createIncidentManagementCTSRequest) throws java.rmi.RemoteException{
    if (incidentManagementCTS_PortType == null)
      _initIncidentManagementCTSProxy();
    return incidentManagementCTS_PortType.createIncidentManagementCTS(createIncidentManagementCTSRequest);
  }
  
  public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse updateIncidentManagementCTS(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSRequest updateIncidentManagementCTSRequest) throws java.rmi.RemoteException{
    if (incidentManagementCTS_PortType == null)
      _initIncidentManagementCTSProxy();
    return incidentManagementCTS_PortType.updateIncidentManagementCTS(updateIncidentManagementCTSRequest);
  }
  
  
}