/**
 * IncidentManagementCTS_BindingStub.java
 *
 * This file was auto-generated from WSDL
 * by the Apache Axis 1.4 Apr 22, 2006 (06:55:48 PDT) WSDL2Java emitter.
 */

package es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS;

public class IncidentManagementCTS_BindingStub extends org.apache.axis.client.Stub implements es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTS_PortType {
    private java.util.Vector cachedSerClasses = new java.util.Vector();
    private java.util.Vector cachedSerQNames = new java.util.Vector();
    private java.util.Vector cachedSerFactories = new java.util.Vector();
    private java.util.Vector cachedDeserFactories = new java.util.Vector();

    static org.apache.axis.description.OperationDesc [] _operations;

    static {
        _operations = new org.apache.axis.description.OperationDesc[5];
        _initOperationDesc1();
    }

    private static void _initOperationDesc1(){
        org.apache.axis.description.OperationDesc oper;
        org.apache.axis.description.ParameterDesc param;
        oper = new org.apache.axis.description.OperationDesc();
        oper.setName("RetrieveIncidentManagementCTS");
        param = new org.apache.axis.description.ParameterDesc(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "RetrieveIncidentManagementCTSRequest"), org.apache.axis.description.ParameterDesc.IN, new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSRequest"), es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSRequest.class, false, false);
        oper.addParameter(param);
        oper.setReturnType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSResponse"));
        oper.setReturnClass(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse.class);
        oper.setReturnQName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "RetrieveIncidentManagementCTSResponse"));
        oper.setStyle(org.apache.axis.constants.Style.DOCUMENT);
        oper.setUse(org.apache.axis.constants.Use.LITERAL);
        _operations[0] = oper;

        oper = new org.apache.axis.description.OperationDesc();
        oper.setName("RetrieveIncidentManagementCTSKeysList");
        param = new org.apache.axis.description.ParameterDesc(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "RetrieveIncidentManagementCTSKeysListRequest"), org.apache.axis.description.ParameterDesc.IN, new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSKeysListRequest"), es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListRequest.class, false, false);
        oper.addParameter(param);
        oper.setReturnType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSKeysListResponse"));
        oper.setReturnClass(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse.class);
        oper.setReturnQName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "RetrieveIncidentManagementCTSKeysListResponse"));
        oper.setStyle(org.apache.axis.constants.Style.DOCUMENT);
        oper.setUse(org.apache.axis.constants.Use.LITERAL);
        _operations[1] = oper;

        oper = new org.apache.axis.description.OperationDesc();
        oper.setName("RetrieveIncidentManagementCTSList");
        param = new org.apache.axis.description.ParameterDesc(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "RetrieveIncidentManagementCTSListRequest"), org.apache.axis.description.ParameterDesc.IN, new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSListRequest"), es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListRequest.class, false, false);
        oper.addParameter(param);
        oper.setReturnType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSListResponse"));
        oper.setReturnClass(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse.class);
        oper.setReturnQName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "RetrieveIncidentManagementCTSListResponse"));
        oper.setStyle(org.apache.axis.constants.Style.DOCUMENT);
        oper.setUse(org.apache.axis.constants.Use.LITERAL);
        _operations[2] = oper;

        oper = new org.apache.axis.description.OperationDesc();
        oper.setName("CreateIncidentManagementCTS");
        param = new org.apache.axis.description.ParameterDesc(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "CreateIncidentManagementCTSRequest"), org.apache.axis.description.ParameterDesc.IN, new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">CreateIncidentManagementCTSRequest"), es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSRequest.class, false, false);
        oper.addParameter(param);
        oper.setReturnType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">CreateIncidentManagementCTSResponse"));
        oper.setReturnClass(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse.class);
        oper.setReturnQName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "CreateIncidentManagementCTSResponse"));
        oper.setStyle(org.apache.axis.constants.Style.DOCUMENT);
        oper.setUse(org.apache.axis.constants.Use.LITERAL);
        _operations[3] = oper;

        oper = new org.apache.axis.description.OperationDesc();
        oper.setName("UpdateIncidentManagementCTS");
        param = new org.apache.axis.description.ParameterDesc(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "UpdateIncidentManagementCTSRequest"), org.apache.axis.description.ParameterDesc.IN, new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">UpdateIncidentManagementCTSRequest"), es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSRequest.class, false, false);
        oper.addParameter(param);
        oper.setReturnType(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">UpdateIncidentManagementCTSResponse"));
        oper.setReturnClass(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse.class);
        oper.setReturnQName(new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "UpdateIncidentManagementCTSResponse"));
        oper.setStyle(org.apache.axis.constants.Style.DOCUMENT);
        oper.setUse(org.apache.axis.constants.Use.LITERAL);
        _operations[4] = oper;

    }

    public IncidentManagementCTS_BindingStub() throws org.apache.axis.AxisFault {
         this(null);
    }

    public IncidentManagementCTS_BindingStub(java.net.URL endpointURL, javax.xml.rpc.Service service) throws org.apache.axis.AxisFault {
         this(service);
         super.cachedEndpoint = endpointURL;
    }

    public IncidentManagementCTS_BindingStub(javax.xml.rpc.Service service) throws org.apache.axis.AxisFault {
        if (service == null) {
            super.service = new org.apache.axis.client.Service();
        } else {
            super.service = service;
        }
        ((org.apache.axis.client.Service)super.service).setTypeMappingVersion("1.2");
            java.lang.Class cls;
            javax.xml.namespace.QName qName;
            javax.xml.namespace.QName qName2;
            java.lang.Class beansf = org.apache.axis.encoding.ser.BeanSerializerFactory.class;
            java.lang.Class beandf = org.apache.axis.encoding.ser.BeanDeserializerFactory.class;
            java.lang.Class enumsf = org.apache.axis.encoding.ser.EnumSerializerFactory.class;
            java.lang.Class enumdf = org.apache.axis.encoding.ser.EnumDeserializerFactory.class;
            java.lang.Class arraysf = org.apache.axis.encoding.ser.ArraySerializerFactory.class;
            java.lang.Class arraydf = org.apache.axis.encoding.ser.ArrayDeserializerFactory.class;
            java.lang.Class simplesf = org.apache.axis.encoding.ser.SimpleSerializerFactory.class;
            java.lang.Class simpledf = org.apache.axis.encoding.ser.SimpleDeserializerFactory.class;
            java.lang.Class simplelistsf = org.apache.axis.encoding.ser.SimpleListSerializerFactory.class;
            java.lang.Class simplelistdf = org.apache.axis.encoding.ser.SimpleListDeserializerFactory.class;
            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "ArrayType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.ArrayType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "AttachmentsType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.AttachmentType[].class;
            cachedSerClasses.add(cls);
            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "AttachmentType");
            qName2 = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "attachment");
            cachedSerFactories.add(new org.apache.axis.encoding.ser.ArraySerializerFactory(qName, qName2));
            cachedDeserFactories.add(new org.apache.axis.encoding.ser.ArrayDeserializerFactory());

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "AttachmentType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.AttachmentType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "DateTimeType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.DateTimeType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(org.apache.axis.encoding.ser.BaseSerializerFactory.createFactory(org.apache.axis.encoding.ser.SimpleSerializerFactory.class, cls, qName));
            cachedDeserFactories.add(org.apache.axis.encoding.ser.BaseDeserializerFactory.createFactory(org.apache.axis.encoding.ser.SimpleDeserializerFactory.class, cls, qName));

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "MessagesType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.MessageType[].class;
            cachedSerClasses.add(cls);
            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "MessageType");
            qName2 = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "message");
            cachedSerFactories.add(new org.apache.axis.encoding.ser.ArraySerializerFactory(qName, qName2));
            cachedDeserFactories.add(new org.apache.axis.encoding.ser.ArrayDeserializerFactory());

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "MessageType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.MessageType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(org.apache.axis.encoding.ser.BaseSerializerFactory.createFactory(org.apache.axis.encoding.ser.SimpleSerializerFactory.class, cls, qName));
            cachedDeserFactories.add(org.apache.axis.encoding.ser.BaseDeserializerFactory.createFactory(org.apache.axis.encoding.ser.SimpleDeserializerFactory.class, cls, qName));

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StatusType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StatusType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(enumsf);
            cachedDeserFactories.add(enumdf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS/Common", "StringType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.Common.StringType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(org.apache.axis.encoding.ser.BaseSerializerFactory.createFactory(org.apache.axis.encoding.ser.SimpleSerializerFactory.class, cls, qName));
            cachedDeserFactories.add(org.apache.axis.encoding.ser.BaseDeserializerFactory.createFactory(org.apache.axis.encoding.ser.SimpleDeserializerFactory.class, cls, qName));

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">CreateIncidentManagementCTSRequest");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSRequest.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">CreateIncidentManagementCTSResponse");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">IncidentManagementCTSInstanceType>Description");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeDescription.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">IncidentManagementCTSInstanceType>Solution");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceTypeSolution.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSKeysListRequest");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListRequest.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSKeysListResponse");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSListRequest");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListRequest.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSListResponse");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSRequest");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSRequest.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">RetrieveIncidentManagementCTSResponse");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">UpdateIncidentManagementCTSRequest");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSRequest.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", ">UpdateIncidentManagementCTSResponse");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTSInstanceType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSInstanceType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTSKeysType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSKeysType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

            qName = new javax.xml.namespace.QName("http://servicecenter.peregrine.com/PWS", "IncidentManagementCTSModelType");
            cachedSerQNames.add(qName);
            cls = es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.IncidentManagementCTSModelType.class;
            cachedSerClasses.add(cls);
            cachedSerFactories.add(beansf);
            cachedDeserFactories.add(beandf);

    }

    protected org.apache.axis.client.Call createCall() throws java.rmi.RemoteException {
        try {
            org.apache.axis.client.Call _call = super._createCall();
            if (super.maintainSessionSet) {
                _call.setMaintainSession(super.maintainSession);
            }
            if (super.cachedUsername != null) {
                _call.setUsername(super.cachedUsername);
            }
            if (super.cachedPassword != null) {
                _call.setPassword(super.cachedPassword);
            }
            if (super.cachedEndpoint != null) {
                _call.setTargetEndpointAddress(super.cachedEndpoint);
            }
            if (super.cachedTimeout != null) {
                _call.setTimeout(super.cachedTimeout);
            }
            if (super.cachedPortName != null) {
                _call.setPortName(super.cachedPortName);
            }
            java.util.Enumeration keys = super.cachedProperties.keys();
            while (keys.hasMoreElements()) {
                java.lang.String key = (java.lang.String) keys.nextElement();
                _call.setProperty(key, super.cachedProperties.get(key));
            }
            // All the type mapping information is registered
            // when the first call is made.
            // The type mapping information is actually registered in
            // the TypeMappingRegistry of the service, which
            // is the reason why registration is only needed for the first call.
            synchronized (this) {
                if (firstCall()) {
                    // must set encoding style before registering serializers
                    _call.setEncodingStyle(null);
                    for (int i = 0; i < cachedSerFactories.size(); ++i) {
                        java.lang.Class cls = (java.lang.Class) cachedSerClasses.get(i);
                        javax.xml.namespace.QName qName =
                                (javax.xml.namespace.QName) cachedSerQNames.get(i);
                        java.lang.Object x = cachedSerFactories.get(i);
                        if (x instanceof Class) {
                            java.lang.Class sf = (java.lang.Class)
                                 cachedSerFactories.get(i);
                            java.lang.Class df = (java.lang.Class)
                                 cachedDeserFactories.get(i);
                            _call.registerTypeMapping(cls, qName, sf, df, false);
                        }
                        else if (x instanceof javax.xml.rpc.encoding.SerializerFactory) {
                            org.apache.axis.encoding.SerializerFactory sf = (org.apache.axis.encoding.SerializerFactory)
                                 cachedSerFactories.get(i);
                            org.apache.axis.encoding.DeserializerFactory df = (org.apache.axis.encoding.DeserializerFactory)
                                 cachedDeserFactories.get(i);
                            _call.registerTypeMapping(cls, qName, sf, df, false);
                        }
                    }
                }
            }
            return _call;
        }
        catch (java.lang.Throwable _t) {
            throw new org.apache.axis.AxisFault("Failure trying to get the Call object", _t);
        }
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse retrieveIncidentManagementCTS(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSRequest retrieveIncidentManagementCTSRequest) throws java.rmi.RemoteException {
        if (super.cachedEndpoint == null) {
            throw new org.apache.axis.NoEndPointException();
        }
        org.apache.axis.client.Call _call = createCall();
        _call.setOperation(_operations[0]);
        _call.setUseSOAPAction(true);
        _call.setSOAPActionURI("Retrieve");
        _call.setEncodingStyle(null);
        _call.setProperty(org.apache.axis.client.Call.SEND_TYPE_ATTR, Boolean.FALSE);
        _call.setProperty(org.apache.axis.AxisEngine.PROP_DOMULTIREFS, Boolean.FALSE);
        _call.setSOAPVersion(org.apache.axis.soap.SOAPConstants.SOAP11_CONSTANTS);
        _call.setOperationName(new javax.xml.namespace.QName("", "RetrieveIncidentManagementCTS"));

        setRequestHeaders(_call);
        setAttachments(_call);
 try {        java.lang.Object _resp = _call.invoke(new java.lang.Object[] {retrieveIncidentManagementCTSRequest});

        if (_resp instanceof java.rmi.RemoteException) {
            throw (java.rmi.RemoteException)_resp;
        }
        else {
            extractAttachments(_call);
            try {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse) _resp;
            } catch (java.lang.Exception _exception) {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse) org.apache.axis.utils.JavaUtils.convert(_resp, es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSResponse.class);
            }
        }
  } catch (org.apache.axis.AxisFault axisFaultException) {
  throw axisFaultException;
}
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse retrieveIncidentManagementCTSKeysList(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListRequest retrieveIncidentManagementCTSKeysListRequest) throws java.rmi.RemoteException {
        if (super.cachedEndpoint == null) {
            throw new org.apache.axis.NoEndPointException();
        }
        org.apache.axis.client.Call _call = createCall();
        _call.setOperation(_operations[1]);
        _call.setUseSOAPAction(true);
        _call.setSOAPActionURI("RetrieveKeysList");
        _call.setEncodingStyle(null);
        _call.setProperty(org.apache.axis.client.Call.SEND_TYPE_ATTR, Boolean.FALSE);
        _call.setProperty(org.apache.axis.AxisEngine.PROP_DOMULTIREFS, Boolean.FALSE);
        _call.setSOAPVersion(org.apache.axis.soap.SOAPConstants.SOAP11_CONSTANTS);
        _call.setOperationName(new javax.xml.namespace.QName("", "RetrieveIncidentManagementCTSKeysList"));

        setRequestHeaders(_call);
        setAttachments(_call);
 try {        java.lang.Object _resp = _call.invoke(new java.lang.Object[] {retrieveIncidentManagementCTSKeysListRequest});

        if (_resp instanceof java.rmi.RemoteException) {
            throw (java.rmi.RemoteException)_resp;
        }
        else {
            extractAttachments(_call);
            try {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse) _resp;
            } catch (java.lang.Exception _exception) {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse) org.apache.axis.utils.JavaUtils.convert(_resp, es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSKeysListResponse.class);
            }
        }
  } catch (org.apache.axis.AxisFault axisFaultException) {
  throw axisFaultException;
}
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse retrieveIncidentManagementCTSList(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListRequest retrieveIncidentManagementCTSListRequest) throws java.rmi.RemoteException {
        if (super.cachedEndpoint == null) {
            throw new org.apache.axis.NoEndPointException();
        }
        org.apache.axis.client.Call _call = createCall();
        _call.setOperation(_operations[2]);
        _call.setUseSOAPAction(true);
        _call.setSOAPActionURI("RetrieveList");
        _call.setEncodingStyle(null);
        _call.setProperty(org.apache.axis.client.Call.SEND_TYPE_ATTR, Boolean.FALSE);
        _call.setProperty(org.apache.axis.AxisEngine.PROP_DOMULTIREFS, Boolean.FALSE);
        _call.setSOAPVersion(org.apache.axis.soap.SOAPConstants.SOAP11_CONSTANTS);
        _call.setOperationName(new javax.xml.namespace.QName("", "RetrieveIncidentManagementCTSList"));

        setRequestHeaders(_call);
        setAttachments(_call);
 try {        java.lang.Object _resp = _call.invoke(new java.lang.Object[] {retrieveIncidentManagementCTSListRequest});

        if (_resp instanceof java.rmi.RemoteException) {
            throw (java.rmi.RemoteException)_resp;
        }
        else {
            extractAttachments(_call);
            try {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse) _resp;
            } catch (java.lang.Exception _exception) {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse) org.apache.axis.utils.JavaUtils.convert(_resp, es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.RetrieveIncidentManagementCTSListResponse.class);
            }
        }
  } catch (org.apache.axis.AxisFault axisFaultException) {
  throw axisFaultException;
}
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse createIncidentManagementCTS(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSRequest createIncidentManagementCTSRequest) throws java.rmi.RemoteException {
        if (super.cachedEndpoint == null) {
            throw new org.apache.axis.NoEndPointException();
        }
        org.apache.axis.client.Call _call = createCall();
        _call.setOperation(_operations[3]);
        _call.setUseSOAPAction(true);
        _call.setSOAPActionURI("Create");
        _call.setEncodingStyle(null);
        _call.setProperty(org.apache.axis.client.Call.SEND_TYPE_ATTR, Boolean.FALSE);
        _call.setProperty(org.apache.axis.AxisEngine.PROP_DOMULTIREFS, Boolean.FALSE);
        _call.setSOAPVersion(org.apache.axis.soap.SOAPConstants.SOAP11_CONSTANTS);
        _call.setOperationName(new javax.xml.namespace.QName("", "CreateIncidentManagementCTS"));

        setRequestHeaders(_call);
        setAttachments(_call);
 try {        java.lang.Object _resp = _call.invoke(new java.lang.Object[] {createIncidentManagementCTSRequest});

        if (_resp instanceof java.rmi.RemoteException) {
            throw (java.rmi.RemoteException)_resp;
        }
        else {
            extractAttachments(_call);
            try {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse) _resp;
            } catch (java.lang.Exception _exception) {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse) org.apache.axis.utils.JavaUtils.convert(_resp, es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.CreateIncidentManagementCTSResponse.class);
            }
        }
  } catch (org.apache.axis.AxisFault axisFaultException) {
  throw axisFaultException;
}
    }

    public es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse updateIncidentManagementCTS(es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSRequest updateIncidentManagementCTSRequest) throws java.rmi.RemoteException {
        if (super.cachedEndpoint == null) {
            throw new org.apache.axis.NoEndPointException();
        }
        org.apache.axis.client.Call _call = createCall();
        _call.setOperation(_operations[4]);
        _call.setUseSOAPAction(true);
        _call.setSOAPActionURI("Update");
        _call.setEncodingStyle(null);
        _call.setProperty(org.apache.axis.client.Call.SEND_TYPE_ATTR, Boolean.FALSE);
        _call.setProperty(org.apache.axis.AxisEngine.PROP_DOMULTIREFS, Boolean.FALSE);
        _call.setSOAPVersion(org.apache.axis.soap.SOAPConstants.SOAP11_CONSTANTS);
        _call.setOperationName(new javax.xml.namespace.QName("", "UpdateIncidentManagementCTS"));

        setRequestHeaders(_call);
        setAttachments(_call);
 try {        java.lang.Object _resp = _call.invoke(new java.lang.Object[] {updateIncidentManagementCTSRequest});

        if (_resp instanceof java.rmi.RemoteException) {
            throw (java.rmi.RemoteException)_resp;
        }
        else {
            extractAttachments(_call);
            try {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse) _resp;
            } catch (java.lang.Exception _exception) {
                return (es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse) org.apache.axis.utils.JavaUtils.convert(_resp, es.cls.daemintegration.manager.com.peregrine.servicecenter.PWS.UpdateIncidentManagementCTSResponse.class);
            }
        }
  } catch (org.apache.axis.AxisFault axisFaultException) {
  throw axisFaultException;
}
    }

}
