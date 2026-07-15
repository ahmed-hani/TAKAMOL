package es.srv.sms;

public class IServiceProxy implements es.srv.sms.IService {
  private String _endpoint = null;
  private es.srv.sms.IService iService = null;
  
  public IServiceProxy() {
    _initIServiceProxy();
  }
  
  public IServiceProxy(String endpoint) {
    _endpoint = endpoint;
    _initIServiceProxy();
  }
  
  private void _initIServiceProxy() {
    try {
      iService = (new es.srv.sms.ServiceLocator()).getBasicHttpBinding_IService();
      if (iService != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)iService)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)iService)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (iService != null)
      ((javax.xml.rpc.Stub)iService)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public es.srv.sms.IService getIService() {
    if (iService == null)
      _initIServiceProxy();
    return iService;
  }
  
  public java.lang.String sendSMS(java.lang.String mobile_No, java.lang.String content_Message, java.lang.Integer application_Id, java.lang.String user_Application) throws java.rmi.RemoteException{
    if (iService == null)
      _initIServiceProxy();
    return iService.sendSMS(mobile_No, content_Message, application_Id, user_Application);
  }
  
  public java.lang.String sendEmail(java.lang.String emailTO, java.lang.String body, java.lang.String subject, java.lang.Integer application_Id, java.lang.String user_Application) throws java.rmi.RemoteException{
    if (iService == null)
      _initIServiceProxy();
    return iService.sendEmail(emailTO, body, subject, application_Id, user_Application);
  }
  
  
}