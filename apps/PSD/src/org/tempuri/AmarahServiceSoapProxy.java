package org.tempuri;

public class AmarahServiceSoapProxy implements org.tempuri.AmarahServiceSoap {
  private String _endpoint = null;
  private org.tempuri.AmarahServiceSoap amarahServiceSoap = null;
  
  public AmarahServiceSoapProxy() {
    _initAmarahServiceSoapProxy();
  }
  
  public AmarahServiceSoapProxy(String endpoint) {
    _endpoint = endpoint;
    _initAmarahServiceSoapProxy();
  }
  
  private void _initAmarahServiceSoapProxy() {
    try {
      amarahServiceSoap = (new org.tempuri.AmarahServiceLocator()).getAmarahServiceSoap();
      if (amarahServiceSoap != null) {
        if (_endpoint != null)
          ((javax.xml.rpc.Stub)amarahServiceSoap)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
        else
          _endpoint = (String)((javax.xml.rpc.Stub)amarahServiceSoap)._getProperty("javax.xml.rpc.service.endpoint.address");
      }
      
    }
    catch (javax.xml.rpc.ServiceException serviceException) {}
  }
  
  public String getEndpoint() {
    return _endpoint;
  }
  
  public void setEndpoint(String endpoint) {
    _endpoint = endpoint;
    if (amarahServiceSoap != null)
      ((javax.xml.rpc.Stub)amarahServiceSoap)._setProperty("javax.xml.rpc.service.endpoint.address", _endpoint);
    
  }
  
  public org.tempuri.AmarahServiceSoap getAmarahServiceSoap() {
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap;
  }
  
  public org.tempuri.LookUpResult getLookup(org.tempuri.Credentials login, org.tempuri.LookupsType type) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getLookup(login, type);
  }
  
  public org.tempuri.Result sendDocument(org.tempuri.Credentials login, org.tempuri.IncommingDocumnet document) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.sendDocument(login, document);
  }
  
  public org.tempuri.Result replyDocument(org.tempuri.Credentials login, org.tempuri.ReplyDocumnet document) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.replyDocument(login, document);
  }
  
  public es.ws.ServiceResponse incomingDocument(java.lang.String userName, java.lang.String password, org.tempuri.IncomingDocumentInfo docInfo, es.ws.Attachment[] attachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.incomingDocument(userName, password, docInfo, attachments);
  }
  
  public es.ws.ServiceResponse initiateIncomingDocument(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.initiateIncomingDocument(userName, password, departmentID, actionByUser, incomingDocumentInfo, publicNote, privateNote, attachments);
  }
  
  public es.ws.ServiceResponse activeExport(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, java.lang.String documentNumber, int copyNumber, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.activeExport(userName, password, departmentID, actionByUser, documentNumber, copyNumber, incomingDocumentInfo, publicNote, privateNote, attachments);
  }
  
  public es.ws.ServiceResponse transferDocument(java.lang.String userName, java.lang.String password, java.lang.String actionByUser, java.lang.String departmentID, es.ws.WsTransferInfo transferInfo, es.ws.Attachment[] attachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.transferDocument(userName, password, actionByUser, departmentID, transferInfo, attachments);
  }
  
  public es.ws.ServiceResponse getLastDocumentStatus(java.lang.String userName, java.lang.String password, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getLastDocumentStatus(userName, password, documentNumber, copyNumber);
  }
  
  public es.ws.DepartmentData getDepartments(java.lang.String userName, java.lang.String password, java.lang.String name, java.lang.String departmentID) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getDepartments(userName, password, name, departmentID);
  }
  
  public es.ws.DocumentImportanceData getDocumentImportance(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getDocumentImportance(userName, password);
  }
  
  public es.ws.ServiceTypeData getServiceTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getServiceTypes(userName, password);
  }
  
  public es.ws.SecurityLevelsData getSecurityLevels(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getSecurityLevels(userName, password);
  }
  
  public es.ws.DeliveryModesData getDeliveryModes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getDeliveryModes(userName, password);
  }
  
  public es.ws.OwnerTypesData getSideTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getSideTypes(userName, password);
  }
  
  public es.ws.OrganizationData getOrganizations(java.lang.String userName, java.lang.String password, java.lang.String name, java.lang.String commercialNumber, java.lang.String code, java.lang.String organization_username) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getOrganizations(userName, password, name, commercialNumber, code, organization_username);
  }
  
  public es.ws.ActionData getTransferActions(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getTransferActions(userName, password);
  }
  
  public es.ws.OwnerTypesData getOwnerTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getOwnerTypes(userName, password);
  }
  
  public es.ws.TransactionTypesData getTransactionTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getTransactionTypes(userName, password);
  }
  
  public es.ws.ServiceResponse initiateIncomingWithTransfer(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, es.ws.WsTransferInfo transferInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.initiateIncomingWithTransfer(userName, password, departmentID, actionByUser, incomingDocumentInfo, transferInfo, publicNote, privateNote, attachments);
  }
  
  public es.ws.ServiceResponse getExDocumentLifeCycle(java.lang.String userName, java.lang.String password, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.getExDocumentLifeCycle(userName, password, documentNumber, copyNumber);
  }
  
  public es.ws.ServiceResponse activeExportWithTransfer(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, java.lang.String documentNumber, int copyNumber, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, es.ws.WsTransferInfo transferInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    return amarahServiceSoap.activeExportWithTransfer(userName, password, departmentID, actionByUser, documentNumber, copyNumber, incomingDocumentInfo, transferInfo, publicNote, privateNote, attachments);
  }
  
  public void ipadLoginUser(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String loginUPassword) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadLoginUser(systemUserName, systemPassword, loginUserName, loginUPassword);
  }
  
  public void ipadLoginUserToken(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String loginUPassword, java.lang.String deviceToken) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadLoginUserToken(systemUserName, systemPassword, loginUserName, loginUPassword, deviceToken);
  }
  
  public void ipadReplyDocument(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String jsonIpadDocument, java.lang.String jsonAttachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadReplyDocument(systemUserName, systemPassword, loginUserName, jsonIpadDocument, jsonAttachments);
  }
  
  public void getUserDefaulDepartmentReceivedDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String searchValue) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getUserDefaulDepartmentReceivedDocuments(systemUserName, systemPassword, loginUserName, searchValue);
  }
  
  public void getUserDepartmentReceivedDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String searchValue, java.lang.String departmentId) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getUserDepartmentReceivedDocuments(systemUserName, systemPassword, loginUserName, searchValue, departmentId);
  }
  
  public void getDocumentAllAttachments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getDocumentAllAttachments(systemUserName, systemPassword, documentNumber, copyNumber);
  }
  
  public void downloadAttachmentById_DocNo(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String attachmentId, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.downloadAttachmentById_DocNo(systemUserName, systemPassword, attachmentId, documentNumber, copyNumber);
  }
  
  public void getContactSignature(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String type) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getContactSignature(systemUserName, systemPassword, loginUserName, type);
  }
  
  public void getRejectionReasons(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getRejectionReasons(systemUserName, systemPassword);
  }
  
  public void getLastDocumentActions(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String jsonLastDocumentInfo) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getLastDocumentActions(systemUserName, systemPassword, jsonLastDocumentInfo);
  }
  
  public void getDocumentLifeCycleAttachments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getDocumentLifeCycleAttachments(systemUserName, systemPassword, loginUserName, documentNumber, copyNumber);
  }
  
  public void getAddBookFavContacts(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getAddBookFavContacts(systemUserName, systemPassword, loginUserName);
  }
  
  public void getAddBookFavDepartments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getAddBookFavDepartments(systemUserName, systemPassword, loginUserName);
  }
  
  public void getAddBookFavDepartmentsContacts(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getAddBookFavDepartmentsContacts(systemUserName, systemPassword, loginUserName);
  }
  
  public void ipadTransferDocument(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String departmentID, java.lang.String jsonTransferInfo, java.lang.String jsonSendTargets, java.lang.String jsonSendTargetsCopies, java.lang.String jsonAttachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadTransferDocument(systemUserName, systemPassword, loginUserName, departmentID, jsonTransferInfo, jsonSendTargets, jsonSendTargetsCopies, jsonAttachments);
  }
  
  public void ipadGetTransferActions(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadGetTransferActions(systemUserName, systemPassword);
  }
  
  public void getUserDefaulDepartmentReminderDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getUserDefaulDepartmentReminderDocuments(systemUserName, systemPassword, loginUserName);
  }
  
  public void getUserDepartmentReminderDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String departmentId) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getUserDepartmentReminderDocuments(systemUserName, systemPassword, loginUserName, departmentId);
  }
  
  public void ipadCombineAttachmentsToPDF(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadCombineAttachmentsToPDF(systemUserName, systemPassword, documentNumber, copyNumber);
  }
  
  public void addDocumentToReminderList(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.addDocumentToReminderList(systemUserName, systemPassword, loginUserName, documentNumber, copyNumber);
  }
  
  public void addDocumentToReminderListDep(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber, java.lang.String departmentId) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.addDocumentToReminderListDep(systemUserName, systemPassword, loginUserName, documentNumber, copyNumber, departmentId);
  }
  
  public void endCorrespondenceReminder(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.endCorrespondenceReminder(systemUserName, systemPassword, loginUserName, documentNumber, copyNumber);
  }
  
  public void endCorrespondenceReminderDep(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber, java.lang.String departmentId) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.endCorrespondenceReminderDep(systemUserName, systemPassword, loginUserName, documentNumber, copyNumber, departmentId);
  }
  
  public void sendOtpToContact(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.sendOtpToContact(systemUserName, systemPassword, loginUserName);
  }
  
  public void advancedSearchDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String jsonDocumentsQueryObject) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.advancedSearchDocuments(systemUserName, systemPassword, jsonDocumentsQueryObject);
  }
  
  public void ipadReplyDocumentWithAnnotations(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String jsonIpadDocument, java.lang.String jsonAttachments, java.lang.String jsonAnnotationAttachments) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.ipadReplyDocumentWithAnnotations(systemUserName, systemPassword, loginUserName, jsonIpadDocument, jsonAttachments, jsonAnnotationAttachments);
  }
  
  public void getAttachmentIpadAnnotations(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String attachmentId) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getAttachmentIpadAnnotations(systemUserName, systemPassword, loginUserName, attachmentId);
  }
  
  public void getIpadCitizens(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String name, java.lang.String identityNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getIpadCitizens(systemUserName, systemPassword, name, identityNumber);
  }
  
  public void getIpadOrganizations(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String name, java.lang.String commercialNumber) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getIpadOrganizations(systemUserName, systemPassword, name, commercialNumber);
  }
  
  public void getIpadOwnerTypes(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getIpadOwnerTypes(systemUserName, systemPassword);
  }
  
  public void getIpadSideTypes(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getIpadSideTypes(systemUserName, systemPassword);
  }
  
  public void getIpadDepartments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String name, java.lang.String departmentID) throws java.rmi.RemoteException{
    if (amarahServiceSoap == null)
      _initAmarahServiceSoapProxy();
    amarahServiceSoap.getIpadDepartments(systemUserName, systemPassword, name, departmentID);
  }
  
  
}