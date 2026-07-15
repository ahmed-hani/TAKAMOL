package org.tempuri;

public class ICreateNewDocWebProxy implements org.tempuri.ICreateNewDocWeb {
  private String _endpoint = null;
  private org.tempuri.ICreateNewDocWeb iCreateNewDocWeb = null;
  
  public ICreateNewDocWebProxy() {
    _initICreateNewDocWebProxy();
  }
  
  public ICreateNewDocWebProxy(String endpoint) {
    _endpoint = endpoint;
    _initICreateNewDocWebProxy();
  }
  
  private void _initICreateNewDocWebProxy() {
    try {
      iCreateNewDocWeb = (new org.tempuri.CreateNewDocWebLocator()).getBasicHttpBinding_ICreateNewDocWeb();
      if (iCreateNewDocWeb != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)iCreateNewDocWeb)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)iCreateNewDocWeb)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (iCreateNewDocWeb != null)
      ((javax.xml.rpc.Stub)iCreateNewDocWeb)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public org.tempuri.ICreateNewDocWeb getICreateNewDocWeb() {
    if (iCreateNewDocWeb == null)
      _initICreateNewDocWebProxy();
    return iCreateNewDocWeb;
  }
  
  public org.datacontract.schemas._2004._07.DocSystem_Bll.DocWebResponse insertNewDocWeb(org.datacontract.schemas._2004._07.DocSystem_Bll.DocWebNewReuest docWebNewReuest) throws java.rmi.RemoteException{
    if (iCreateNewDocWeb == null)
      _initICreateNewDocWebProxy();
    return iCreateNewDocWeb.insertNewDocWeb(docWebNewReuest);
  }
  
  
}