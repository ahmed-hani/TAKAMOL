package org.tempuri;

public class IGetDocDataProxy implements org.tempuri.IGetDocData {
  private String _endpoint = null;
  private org.tempuri.IGetDocData iGetDocData = null;
  
  public IGetDocDataProxy() {
    _initIGetDocDataProxy();
  }
  
  public IGetDocDataProxy(String endpoint) {
    _endpoint = endpoint;
    _initIGetDocDataProxy();
  }
  
  private void _initIGetDocDataProxy() {
    try {
      iGetDocData = (new org.tempuri.GetDocDataLocator()).getBasicHttpBinding_IGetDocData();
      if (iGetDocData != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)iGetDocData)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)iGetDocData)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (iGetDocData != null)
      ((javax.xml.rpc.Stub)iGetDocData)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public org.tempuri.IGetDocData getIGetDocData() {
    if (iGetDocData == null)
      _initIGetDocDataProxy();
    return iGetDocData;
  }
  
  public org.datacontract.schemas._2004._07.DocSystem_Bll.DocDataRsponse[] getDocDataSVC(org.datacontract.schemas._2004._07.DocSystem_Bll.DocDataRequest docDataRequest) throws java.rmi.RemoteException{
    if (iGetDocData == null)
      _initIGetDocDataProxy();
    return iGetDocData.getDocDataSVC(docDataRequest);
  }
  
  
}