/**
 * AmarahServiceSoap.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public interface AmarahServiceSoap extends java.rmi.Remote {
    public org.tempuri.LookUpResult getLookup(org.tempuri.Credentials login, org.tempuri.LookupsType type) throws java.rmi.RemoteException;
    public org.tempuri.Result sendDocument(org.tempuri.Credentials login, org.tempuri.IncommingDocumnet document) throws java.rmi.RemoteException;
    public org.tempuri.Result replyDocument(org.tempuri.Credentials login, org.tempuri.ReplyDocumnet document) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse incomingDocument(java.lang.String userName, java.lang.String password, org.tempuri.IncomingDocumentInfo docInfo, es.ws.Attachment[] attachments) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse initiateIncomingDocument(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse activeExport(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, java.lang.String documentNumber, int copyNumber, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse transferDocument(java.lang.String userName, java.lang.String password, java.lang.String actionByUser, java.lang.String departmentID, es.ws.WsTransferInfo transferInfo, es.ws.Attachment[] attachments) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse getLastDocumentStatus(java.lang.String userName, java.lang.String password, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public es.ws.DepartmentData getDepartments(java.lang.String userName, java.lang.String password, java.lang.String name, java.lang.String departmentID) throws java.rmi.RemoteException;
    public es.ws.DocumentImportanceData getDocumentImportance(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.ServiceTypeData getServiceTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.SecurityLevelsData getSecurityLevels(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.DeliveryModesData getDeliveryModes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.OwnerTypesData getSideTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.OrganizationData getOrganizations(java.lang.String userName, java.lang.String password, java.lang.String name, java.lang.String commercialNumber, java.lang.String code, java.lang.String organization_username) throws java.rmi.RemoteException;
    public es.ws.ActionData getTransferActions(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.OwnerTypesData getOwnerTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.TransactionTypesData getTransactionTypes(java.lang.String userName, java.lang.String password) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse initiateIncomingWithTransfer(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, es.ws.WsTransferInfo transferInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse getExDocumentLifeCycle(java.lang.String userName, java.lang.String password, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public es.ws.ServiceResponse activeExportWithTransfer(java.lang.String userName, java.lang.String password, java.lang.String departmentID, java.lang.String actionByUser, java.lang.String documentNumber, int copyNumber, es.ws.WsIncomingDocumentInfo incomingDocumentInfo, es.ws.WsTransferInfo transferInfo, java.lang.String publicNote, java.lang.String privateNote, es.ws.Attachment[] attachments) throws java.rmi.RemoteException;
    public void ipadLoginUser(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String loginUPassword) throws java.rmi.RemoteException;
    public void ipadLoginUserToken(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String loginUPassword, java.lang.String deviceToken) throws java.rmi.RemoteException;
    public void ipadReplyDocument(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String jsonIpadDocument, java.lang.String jsonAttachments) throws java.rmi.RemoteException;
    public void getUserDefaulDepartmentReceivedDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String searchValue) throws java.rmi.RemoteException;
    public void getUserDepartmentReceivedDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String searchValue, java.lang.String departmentId) throws java.rmi.RemoteException;
    public void getDocumentAllAttachments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public void downloadAttachmentById_DocNo(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String attachmentId, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public void getContactSignature(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String type) throws java.rmi.RemoteException;
    public void getRejectionReasons(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException;
    public void getLastDocumentActions(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String jsonLastDocumentInfo) throws java.rmi.RemoteException;
    public void getDocumentLifeCycleAttachments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public void getAddBookFavContacts(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException;
    public void getAddBookFavDepartments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException;
    public void getAddBookFavDepartmentsContacts(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException;
    public void ipadTransferDocument(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String departmentID, java.lang.String jsonTransferInfo, java.lang.String jsonSendTargets, java.lang.String jsonSendTargetsCopies, java.lang.String jsonAttachments) throws java.rmi.RemoteException;
    public void ipadGetTransferActions(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException;
    public void getUserDefaulDepartmentReminderDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException;
    public void getUserDepartmentReminderDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String departmentId) throws java.rmi.RemoteException;
    public void ipadCombineAttachmentsToPDF(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public void addDocumentToReminderList(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public void addDocumentToReminderListDep(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber, java.lang.String departmentId) throws java.rmi.RemoteException;
    public void endCorrespondenceReminder(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber) throws java.rmi.RemoteException;
    public void endCorrespondenceReminderDep(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String documentNumber, java.lang.String copyNumber, java.lang.String departmentId) throws java.rmi.RemoteException;
    public void sendOtpToContact(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName) throws java.rmi.RemoteException;
    public void advancedSearchDocuments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String jsonDocumentsQueryObject) throws java.rmi.RemoteException;
    public void ipadReplyDocumentWithAnnotations(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String jsonIpadDocument, java.lang.String jsonAttachments, java.lang.String jsonAnnotationAttachments) throws java.rmi.RemoteException;
    public void getAttachmentIpadAnnotations(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String loginUserName, java.lang.String attachmentId) throws java.rmi.RemoteException;
    public void getIpadCitizens(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String name, java.lang.String identityNumber) throws java.rmi.RemoteException;
    public void getIpadOrganizations(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String name, java.lang.String commercialNumber) throws java.rmi.RemoteException;
    public void getIpadOwnerTypes(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException;
    public void getIpadSideTypes(java.lang.String systemUserName, java.lang.String systemPassword) throws java.rmi.RemoteException;
    public void getIpadDepartments(java.lang.String systemUserName, java.lang.String systemPassword, java.lang.String name, java.lang.String departmentID) throws java.rmi.RemoteException;
}
