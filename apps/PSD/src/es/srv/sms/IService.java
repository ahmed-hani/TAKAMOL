/**
 * IService.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.srv.sms;

public interface IService extends java.rmi.Remote {
    public java.lang.String sendSMS(java.lang.String mobile_No, java.lang.String content_Message, java.lang.Integer application_Id, java.lang.String user_Application) throws java.rmi.RemoteException;
    public java.lang.String sendEmail(java.lang.String emailTO, java.lang.String body, java.lang.String subject, java.lang.Integer application_Id, java.lang.String user_Application) throws java.rmi.RemoteException;
}
