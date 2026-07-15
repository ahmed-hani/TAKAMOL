/**
 * DocWebServiceSoap.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package org.tempuri;

public interface DocWebServiceSoap extends java.rmi.Remote {
    public org.tempuri.GetALLDocNATResponseGetALLDocNATResult getALLDocNAT() throws java.rmi.RemoteException;
    public org.tempuri.GetAllLTRNATResponseGetAllLTRNATResult getAllLTRNAT() throws java.rmi.RemoteException;
    public org.tempuri.GetAllLTRTYPResponseGetAllLTRTYPResult getAllLTRTYP() throws java.rmi.RemoteException;
    public org.tempuri.GetAllRCVWAYResponseGetAllRCVWAYResult getAllRCVWAY() throws java.rmi.RemoteException;
    public org.tempuri.GetAllDEPTResponseGetAllDEPTResult getAllDEPT() throws java.rmi.RemoteException;
    public org.tempuri.GetDocvMomraHistoryResponseGetDocvMomraHistoryResult getDocvMomraHistory(java.lang.String docno) throws java.rmi.RemoteException;
    public java.lang.String creatNewDoc(java.lang.String pDocdat, java.math.BigDecimal pDocnat, java.lang.String pSubject, java.lang.String pNotes, java.lang.String pCardno, java.math.BigDecimal pLtrnat, java.math.BigDecimal pRcvway, java.math.BigDecimal pLtrtyp, java.math.BigDecimal pReftyp, java.lang.String pReftypn, java.lang.String pMobno, java.lang.String pLtrno, java.lang.String pLtrdat, java.math.BigDecimal pDeptno, java.lang.String pRefDocBO, org.tempuri.Attachment[] attach) throws java.rmi.RemoteException;
}
