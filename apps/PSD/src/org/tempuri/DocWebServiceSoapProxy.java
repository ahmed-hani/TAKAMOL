package org.tempuri;

public class DocWebServiceSoapProxy implements org.tempuri.DocWebServiceSoap {
  private String _endpoint = null;
  private org.tempuri.DocWebServiceSoap docWebServiceSoap = null;
  
  public DocWebServiceSoapProxy() {
    _initDocWebServiceSoapProxy();
  }
  
  public DocWebServiceSoapProxy(String endpoint) {
    _endpoint = endpoint;
    _initDocWebServiceSoapProxy();
  }
  
  private void _initDocWebServiceSoapProxy() {
    try {
      docWebServiceSoap = (new org.tempuri.DocWebServiceLocator()).getDocWebServiceSoap();
      if (docWebServiceSoap != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)docWebServiceSoap)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)docWebServiceSoap)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (docWebServiceSoap != null)
      ((javax.xml.rpc.Stub)docWebServiceSoap)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public org.tempuri.DocWebServiceSoap getDocWebServiceSoap() {
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap;
  }
  
  public org.tempuri.GetALLDocNATResponseGetALLDocNATResult getALLDocNAT() throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.getALLDocNAT();
  }
  
  public org.tempuri.GetAllLTRNATResponseGetAllLTRNATResult getAllLTRNAT() throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.getAllLTRNAT();
  }
  
  public org.tempuri.GetAllLTRTYPResponseGetAllLTRTYPResult getAllLTRTYP() throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.getAllLTRTYP();
  }
  
  public org.tempuri.GetAllRCVWAYResponseGetAllRCVWAYResult getAllRCVWAY() throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.getAllRCVWAY();
  }
  
  public org.tempuri.GetAllDEPTResponseGetAllDEPTResult getAllDEPT() throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.getAllDEPT();
  }
  
  public org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getDocvMomraHistory(java.lang.String docno) throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.getDocvMomraHistory(docno);
  }
  
  public java.lang.String creatNewDoc(java.lang.String pDocdat, java.math.BigDecimal pDocnat, java.lang.String pSubject, java.lang.String pNotes, java.lang.String pCardno, java.math.BigDecimal pLtrnat, java.math.BigDecimal pRcvway, java.math.BigDecimal pLtrtyp, java.math.BigDecimal pReftyp, java.lang.String pReftypn, java.lang.String pMobno, java.lang.String pLtrno, java.lang.String pLtrdat, java.math.BigDecimal pDeptno, java.lang.String pRefDocBO, org.tempuri.Attachment[] attach) throws java.rmi.RemoteException{
    if (docWebServiceSoap == null)
      _initDocWebServiceSoapProxy();
    return docWebServiceSoap.creatNewDoc(pDocdat, pDocnat, pSubject, pNotes, pCardno, pLtrnat, pRcvway, pLtrtyp, pReftyp, pReftypn, pMobno, pLtrno, pLtrdat, pDeptno, pRefDocBO, attach);
  }
  
  
}