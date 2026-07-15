/**
 * Service.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.srv.sms;

public interface Service extends javax.xml.rpc.Service {
    public java.lang.String getBasicHttpBinding_IServiceAddress();

    public es.srv.sms.IService getBasicHttpBinding_IService() throws javax.xml.rpc.ServiceException;

    public es.srv.sms.IService getBasicHttpBinding_IService(java.net.URL portAddress) throws javax.xml.rpc.ServiceException;
}
