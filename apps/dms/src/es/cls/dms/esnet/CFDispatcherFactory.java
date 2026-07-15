/*
 * package es.cls.dms.esnet;
 * 
 * import java.io.File; import java.io.StringReader; import
 * java.io.UnsupportedEncodingException; import java.util.Date; import
 * java.util.Hashtable; import java.util.Iterator; import java.util.List; import
 * java.util.TimeZone; import java.util.Vector;
 * 
 * import org.jdom.Element; import org.xml.sax.InputSource;
 * 
 * import es.cls.core.HashtableParams; import es.cls.core.clsParams; import
 * es.cls.core.clsStaticData; import es.cls.core.security.check.Check; import
 * es.cls.core.service.ServiceManager.serviceList; import
 * es.cls.core.session.CurrentESSession; import es.cls.core.sysobjects.Dico;
 * import es.cls.core.tools.xml.clsJDOM; import
 * es.cls.dms.esnet.CFDispatcherNormal.cfParams; import esnet.cls.ESNETService;
 * import esnet.cls.sync.CFDispatcher; import esnet.cls.sync.XmlElements;
 * 
 * public class CFDispatcherFactory {
 * 
 * private clsParams params;
 * 
 * private HashtableParams hsParam;
 * 
 * private String sCmd;
 * 
 * private Element eltReturnFm;
 * 
 * private Date beginDate;
 * 
 * private String error;
 * 
 * private ESNETService service;
 * 
 * static Hashtable<String, Vector<String>> htParams;
 * 
 * static Hashtable<String, Object> htMetaData;
 * 
 * private File fileToSend;
 * 
 * private static Dico dico;
 * 
 * private static String lang;
 * 
 * private static String defaultVersioning;
 * 
 * private boolean isFmProcess;
 * 
 * private boolean isProcessXML;
 * 
 * 
 * //------ ajd Custom Variables (DMS) private String choosenDmsNode;
 * 
 * class CfDmsSessionVaraiables{ public static final String FOLDER_ID_FOR_CT=
 * "folderId"; }
 * 
 * public CFDispatcherFactory(clsParams params) throws Exception {
 * choosenDmsNode = clsStaticData.getServiceParamValue(serviceList.STR_ESNET ,
 * "DMS_CONNECTOR_NODE" , "");
 * 
 * if (choosenDmsNode.isEmpty()) { this.params = params; } else {
 * CFDispatcherFactory.lang = CurrentESSession.getPreferedUserLanguage();
 * CFDispatcherFactory.dico = clsStaticData.getDico(); this.service =
 * (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
 * CFDispatcherFactory.defaultVersioning = service.getDefaultVersioningType();
 * this.error = null; this.params = params; this.beginDate = new Date();
 * this.fileToSend = null; this.isFmProcess = false; isProcessXML = false;
 * this.eltReturnFm = new Element("ActionResponse");
 * TimeZone.setDefault(TimeZone.getTimeZone("UTC")); loadParams(); }
 * 
 * }
 * 
 * public ACFDispatcher createDispatcher() throws Exception {
 * 
 * if (choosenDmsNode.isEmpty()) return new CFDispatcher(params);
 * 
 * if ((htParams.containsKey(cfParams.parentId.toLowerCase()) &&
 * htParams.get(cfParams.parentId.toLowerCase()).get(0).equals(choosenDmsNode))
 * || (htParams.containsKey(cfParams.listGuid.toLowerCase()) &&
 * htParams.get(cfParams.listGuid.toLowerCase()).get(0) .equals(choosenDmsNode))
 * || (htParams.containsKey(cfParams.listID.toLowerCase()) &&
 * htParams.get(cfParams.listID.toLowerCase()).get(0) .equals(choosenDmsNode)))
 * 
 * return new CFDispatcherDMS(params , hsParam , sCmd , eltReturnFm , beginDate
 * , error , service , htParams , htMetaData , fileToSend , dico , lang ,
 * defaultVersioning , isFmProcess , isProcessXML);
 * 
 * return new CFDispatcherNormal(params , hsParam , sCmd , eltReturnFm ,
 * beginDate , error , service , htParams , htMetaData , fileToSend , dico ,
 * lang , defaultVersioning , isFmProcess , isProcessXML);
 * 
 * }
 * 
 *//**
 * loads the incoming parameters into htParams and htMetaData
 *
 * @throws Exception
 */
/*
 * 
 * private void loadParams() throws Exception {
 * 
 * String requestType = getParamS(cfParams.requestType ,
 * cfParams.actionRequest).replace("\r\n" , ""); // case of showtemplate or
 * listJobs or insertdocument or listob this.sCmd = getParamS("action" , null);
 * isProcessXML = getParamB("isProcessXML" , "false"); this.hsParam =
 * params.getVector().firstElement(); if (!requestType.equals("")) { // if all
 * the actions other than download and upload if
 * (requestType.equals(cfParams.actionRequest)) { loadParameters(); } // if
 * download action else if (requestType.equalsIgnoreCase("downloadfiles")) {
 * this.sCmd = cfParams.downloadFiles; } else { // if upload action String
 * metadata = getParamS(cfParams.metadataFields , ""); this.sCmd =
 * cfParams.uploadFiles; loadMetaData(metadata);
 * 
 * }
 * 
 * //ajd For List Content Type as the Clinet is not sending the folder Id if
 * (htParams.containsKey(cfParams.folderID.toLowerCase())) {
 * CurrentESSession.setAttribute(CfDmsSessionVaraiables.FOLDER_ID_FOR_CT ,
 * htParams.get(cfParams.folderID.toLowerCase()).get(0)); } } }
 * 
 *//**
 * fills the htParams
 *
 * @throws Exception
 */
/*
 * private void loadParameters() throws Exception { HashtableParams htClsParams
 * = new HashtableParams(); htParams = new Hashtable<String, Vector<String>>();
 * Iterator<Element> itParam = null , itValue = null;
 * 
 * String action = getParamS(cfParams.action , ""); action =
 * action.substring(action.indexOf("<?xml")); StringReader sr = new
 * StringReader(action); Check.xml(new InputSource(sr)); clsJDOM cls = new
 * clsJDOM(action); this.sCmd =
 * cls.getRootElement().getChild(XmlElements.xmlIncomingTags.actionName).getText
 * (); Element eltRoot = cls.getRootElement(); if (eltRoot != null) { if
 * (eltRoot.getChild(XmlElements.xmlIncomingTags.parameters) != null) { itParam
 * = eltRoot.getChild(XmlElements.xmlIncomingTags.parameters).getChildren().
 * iterator(); } } if (itParam != null) { while (itParam.hasNext()) {
 * 
 * Element eltParam = itParam.next(); String name =
 * eltParam.getChildText(XmlElements.xmlIncomingTags.parameterName); Element
 * eltValue = eltParam.getChild(XmlElements.xmlIncomingTags.parameterValue);
 * List<Element> list = eltValue.getChildren(); if (list != null) { itValue =
 * list.iterator(); } Vector<String> vValues = new Vector<String>(); while
 * (itValue.hasNext()) { eltValue = itValue.next();
 * 
 * String sValue = eltValue.getText(); if (!htClsParams.containsKey(name)) {
 * htClsParams.put(name , sValue); } else { String values = (String)
 * htClsParams.get(name); values = values.concat("¤").concat(sValue);
 * htClsParams.put(name , values); } vValues.add(decodeUTF8(sValue)); }
 * 
 * htParams.put(name.toLowerCase() , vValues); }
 * 
 * this.params.checkServletParams(htClsParams); }
 * 
 * }
 * 
 *//**
 * fills the htMetaData only for upload action
 *
 * @param xmlToLoad
 *
 * @throws Exception
 */
/*
 * 
 * private void loadMetaData(String xmlToLoad) throws Exception {
 * 
 * Iterator<Element> itParam = null; HashtableParams htClsParams = new HashtableParams(); htMetaData = new Hashtable<String, Object>(); clsJDOM cls = new clsJDOM(xmlToLoad); Element eltRoot = cls.getRootElement(); if (eltRoot != null) { if (eltRoot.getName().equalsIgnoreCase(XmlElements.xmlTags.metadata)) { itParam = eltRoot.getChildren().iterator(); } else { Iterator<Element> itParameters = eltRoot.getChildren().iterator(); itParam =
 * eltRoot.getChild(XmlElements.xmlTags.metadata).getChildren().iterator(); while (itParameters.hasNext()) { Element eltParam = itParameters.next(); if (!eltParam.getName().equalsIgnoreCase(XmlElements.xmlTags.metadata)) { htMetaData.put(decodeUTF8(eltParam.getName()) , decodeUTF8(eltParam.getText())); } } }
 * 
 * while (itParam.hasNext()) { Element eltParam = itParam.next(); String name = eltParam.getChildText(XmlElements.xmlFieldTags.fieldName); String value = decodeUTF8(eltParam.getChildText(XmlElements.xmlFieldTags.fValue));
 * 
 * htMetaData.put(name , value); htClsParams.put(name , value);
 * 
 * }
 * 
 * this.params.checkServletParams(htClsParams);
 * 
 * } }
 * 
 * protected String getParamS(String sParamName, String sDefaultValue) { String sReturn = null;
 * 
 * sReturn = params.getParam(sParamName);
 * 
 * if (sReturn == null) { sReturn = sDefaultValue; } return sReturn; }
 * 
 * protected Boolean getParamB(String sParamName, String sDefaultValue) { String sReturn = null;
 * 
 * sReturn = params.getParam(sParamName);
 * 
 * if (sReturn == null) { sReturn = sDefaultValue; } return sReturn.equalsIgnoreCase("true"); }
 * 
 * public String decodeUTF8(String param) throws UnsupportedEncodingException { byte ptext[] = param.getBytes(); String value = new String(ptext , "UTF-8"); return value; } }
 */