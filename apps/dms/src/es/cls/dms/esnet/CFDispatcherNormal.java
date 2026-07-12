package es.cls.dms.esnet;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.StringReader;
import java.io.UnsupportedEncodingException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.Vector;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.io.FilenameUtils;
import org.jdom.Element;
import org.xml.sax.InputSource;

import es.cls.core.CoreService;
import es.cls.core.ESVersion;
import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ModifyFcts;
import es.cls.core.db.RecordManager;
import es.cls.core.db.RecordSigner.RecordUnicityException;
import es.cls.core.db.TableDesc;
import es.cls.core.security.check.Check;
import es.cls.core.service.ServiceManager;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Dico;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MimeUtil;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.core.url.PermalinkAPI;
import es.cls.core.url.Url;
import es.cls.doc.DocMapCSDOCS;
import es.cls.doc.ESDoc;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.ESDocRevision;
import es.cls.doc.RecordSetter;
import es.cls.doc.RecordSetterFactory;
import es.cls.dts.DTSException;
import es.cls.dts.job.def.DefJob;
import es.cls.hds.hdsNode;
import es.cls.hds.hdsObject;
import es.cls.hds.hdsTools;
import es.cls.hds.prf.prfProfileHDSAPI;
import es.cls.prf.prfFactory;
import es.cls.prf.prfMngProfileService;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfProfileServiceAPI;
import es.cls.prf.prfTools;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.cls.uri.driver.GETDOCS;
import es.cls.uri.driver.HDS;
import es.face.hds.ESAFolders;
import es.face.hds.ESAFolders.element;
import es.face.hds.ESAFolders.node;
import esnet.cls.ESNETService;
import esnet.cls.namespace.ESNSmigration0;
import esnet.cls.namespace.NSparams;
import esnet.cls.namespace.NSparams.NSparam;
import esnet.cls.namespace.NSparams.NSparam.NSesnetParam.DropFolder;
import esnet.cls.sync.CFException;
import esnet.cls.sync.XmlElements;
import esnet.cls.sync.XmlElements.xmlFieldTags;
import esnet.cls.sync.XmlElements.xmlTags;
import esnet.cls.sync.log.HDSJournal;
import esnet.cls.sync.objects.CFDoc;
import esnet.cls.sync.objects.CFDocAttr;
import esnet.cls.sync.objects.CFFolder;
import esnet.cls.sync.objects.CFFolderAttr;
import esnet.cls.sync.objects.CFPageInfo;

/**
 * modifiedBy: ajd <br/>
 * $Revision: 1.2 $ <br/>
 * $Date: 2017/08/07 14:29:17 $
 */

public class CFDispatcherNormal extends ACFDispatcher
{
     
     private clsParams                        params;
     
     private HashtableParams                  hsParam;
     
     private String                           sCmd;
     
     private Element                          eltReturnFm;
     
     private Date                             beginDate;
     
     private String                           error;
     
     private ESNETService                     service;
     
     static Hashtable<String, Vector<String>> htParams;
     
     public static Hashtable<String, Object>  htMetaData;
     
     private File                             fileToSend;
     
     private static Dico                      dico;
     
     private static String                    lang;
     
     private static String                    defaultVersioning;
     
     private boolean                          isFmProcess;
     
     private boolean                          isProcessXML;
     
     private enum version {
          
          MinorVersion("MIN"), MajorVersion("MAJ"), Overwrite("REPLACE"), UpdateVersion("MDF"), AutoVersion("Auto"), Default(defaultVersioning);
          
          String versionType;
          
          version(String type)
          {
               this.versionType = type;
          }
          
          public String getVersionType()
          {
               return versionType;
          }
          
     }
     
     public CFDispatcherNormal(clsParams params) throws Exception
     {
          CFDispatcherNormal.lang = CurrentESSession.getPreferedUserLanguage();
          CFDispatcherNormal.dico = clsStaticData.getDico();
          this.service = (ESNETService) clsStaticData.getService(serviceList.STR_ESNET);
          CFDispatcherNormal.defaultVersioning = service.getDefaultVersioningType();
          this.params = params;
          this.error = null;
          this.beginDate = new Date();
          this.fileToSend = null;
          this.isFmProcess = false;
          isProcessXML = false;
          this.eltReturnFm = new Element("ActionResponse");
          TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
          loadParams();
          
     }
     
     public CFDispatcherNormal(clsParams params, HashtableParams hsParam, String sCmd, Element eltReturnFm, Date beginDate, String error,
               ESNETService service, Hashtable<String, Vector<String>> htParams, Hashtable<String, Object> htMetaData, File fileToSend, Dico dico,
               String lang, String defaultVersioning, boolean isFmProcess, boolean isProcessXML)
     {
          this.params = params;
          this.hsParam = hsParam;
          this.sCmd = sCmd;
          this.eltReturnFm = eltReturnFm;
          this.beginDate = beginDate;
          this.error = error;
          this.service = service;

          this.fileToSend = fileToSend;

          this.isFmProcess = isFmProcess;
          this.isProcessXML = isProcessXML;
          
     }
     
     public static final class cfParams
     {
          public static final String success             = dico.translate("Success" , lang);
          
          public static final String failure             = dico.translate("Failure" , lang);
          
          public static final String successDesc         = dico.translate("DeleteItem" , lang);
          
          public static final String failureDesc         = dico.translate("ItemNotFound" , lang);
          
          public static final String successDescCheckin  = dico.translate("CheckInFile" , lang);
          
          public static final String failureDescCheckout = dico.translate("FileCheckedOutBy" , lang);
          
          public static final String successDescCheckout = dico.translate("FileCheckOutSuccess" , lang);
          
          public static final String True                = dico.translate("True" , lang);
          
          public static final String False               = dico.translate("False" , lang);
          
          public static final String folderCreated       = dico.translate("FolderCreatedSuccessfully" , lang);
          
          public static final String folderNotCreated    = dico.translate("FolderWasNotCreated" , lang);
          
          public static final String downloadFile        = "downloadfilebytesbychunks";
          
          public static final String requestType         = "requesttype";
          
          public static final String actionRequest       = "actionrequest";
          
          public static final String metadataFields      = "metadatafields";
          
          public static final String uploadFiles         = "uploadfiles";
          
          public static final String downloadFiles       = "downloadfiles";
          
          public static final String action              = "action";
          
          public static final String fileURLorID         = "FileURLorID";
          
          public static final String versionId           = "VersionId";
          
          public static final String listNames           = "listNames";
          
          public static final String pattern             = "pattern";
          
          public static final String fileID              = "fileID";
          
          public static final String listID              = "listID";
          
          public static final String recursive           = "recursive";
          
          public static final String folderURI           = "FolderURI";
          
          public static final String contentType         = "ContentType";
          
          public static final String contentTypeID       = "ContentTypeId";
          
          public static final String ListId              = "ListId";
          
          public static final String folderConfigId      = "FolderConfigId";
          
          public static final String tokenString         = "tokenString";
          
          public static final String listTitle           = "listTitle";
          
          public static final String folderID            = "folderID";
          
          public static final String fileName            = "fileName";
          
          public static final String metadata            = "metadata";
          
          public static final String listIDs             = "listIDs";
          
          public static final String ItemID              = "ItemID";
          
          public static final String versionID           = "VersionID";
          
          public static final String actionName          = "ActionName";
          
          public static final String delete              = "Delete";
          
          public static final String deleteAll           = "Delete All";
          
          public static final String restore             = "Restore";
          
          public static final String mId                 = "mID";
          
          public static final String parentItemId        = "parentItemId";
          
          public static final String parentID            = "parentID";
          
          public static final String methodName          = "MethodName";
          
          public static final String GetEmailContentType = "GetEmailContentType";
          
          public static final String pathURL             = "pathURL";
          
          public static final String folderName          = "folderName";
          
          public static final String listGuid            = "ListGuid";
          
          public static final String currentID           = "currentID";
          
          public static final String numberItems         = "NumberItems";
          
          public static final String itemType            = "ItemType";
          
          public static final String actionType          = "actionType";
          
          public static final String itemName            = "itemName";
          
          public static final String isFolder            = "IsFolder";
          
          public static final String searchKey           = "SearchKey";
          
          public static final String file                = "File";
          
          public static final String folder              = "Folder";
          
          public static final String previous            = "previous";
          
          public static final String itemURL             = "ItemURL";
          
          public static final String itemGUID            = "ItemGuid";
          
          public static final String docID               = "DocID";
          
          public static final String Metadata            = "Metadata";
          
          public static final String checkInOverwrite    = "CheckInOverwrite";
          
          public static final String list                = "List";
          
          public static final String web                 = "Web";
          
          public static final String versioningType      = "VersioningType";
          
          public static final String checkinComments     = "CheckinComments";
          
          public static final String getVersioningType   = "GetVersioningType";
          
          public static final String Parameters          = "Parameters";
          
          public static final String mappingsCollection  = "mappings";
          
          public static final String parentId            = "ParentId";
          
     }
     
     /**
      * loads the incoming parameters into htParams and htMetaData
      *
      * @throws Exception
      */
     
     private void loadParams() throws Exception
     {
          
          String requestType = getParamS(cfParams.requestType , cfParams.actionRequest).replace("\r\n" , "");
          // case of showtemplate or listJobs or insertdocument or listob
          this.sCmd = getParamS("action" , null);
          isProcessXML = getParamB("isProcessXML" , "false");
          this.hsParam = params.getVector().firstElement();
          if (!requestType.equals(""))
          {
               // if all the actions other than download and upload
               if (requestType.equals(cfParams.actionRequest))
               {
                    loadParameters();
               }
               // if download action
               else if (requestType.equalsIgnoreCase("downloadfiles"))
               {
                    this.sCmd = cfParams.downloadFiles;
               }
               else
               {
                    // if upload action
                    String metadata = getParamS(cfParams.metadataFields , "");
                    this.sCmd = cfParams.uploadFiles;
                    loadMetaData(metadata);
                    
               }
          }
     }
     
     protected String getParamS(String sParamName, String sDefaultValue)
     {
          String sReturn = null;
          
          sReturn = params.getParam(sParamName);
          
          if (sReturn == null)
          {
               sReturn = sDefaultValue;
          }
          return sReturn;
     }
     
     protected Boolean getParamB(String sParamName, String sDefaultValue)
     {
          String sReturn = null;
          
          sReturn = params.getParam(sParamName);
          
          if (sReturn == null)
          {
               sReturn = sDefaultValue;
          }
          return sReturn.equalsIgnoreCase("true");
     }
     
     /**
      * fills the htParams
      *
      * @throws Exception
      */
     private void loadParameters() throws Exception
     {
          HashtableParams htClsParams = new HashtableParams();
          htParams = new Hashtable<String, Vector<String>>();
          Iterator<Element> itParam = null , itValue = null;
          
          String action = getParamS(cfParams.action , "");
          action = action.substring(action.indexOf("<?xml"));
          StringReader sr = new StringReader(action);
          Check.xml(new InputSource(sr));
          clsJDOM cls = new clsJDOM(action);
          this.sCmd = cls.getRootElement().getChild(XmlElements.xmlIncomingTags.actionName).getText();
          Element eltRoot = cls.getRootElement();
          if (eltRoot != null)
          {
               if (eltRoot.getChild(XmlElements.xmlIncomingTags.parameters) != null)
               {
                    itParam = eltRoot.getChild(XmlElements.xmlIncomingTags.parameters).getChildren().iterator();
               }
          }
          if (itParam != null)
          {
               while (itParam.hasNext())
               {
                    
                    Element eltParam = itParam.next();
                    String name = eltParam.getChildText(XmlElements.xmlIncomingTags.parameterName);
                    Element eltValue = eltParam.getChild(XmlElements.xmlIncomingTags.parameterValue);
                    List<Element> list = eltValue.getChildren();
                    if (list != null)
                    {
                         itValue = list.iterator();
                    }
                    Vector<String> vValues = new Vector<String>();
                    while (itValue.hasNext())
                    {
                         eltValue = itValue.next();
                         
                         String sValue = eltValue.getText();
                         if (!htClsParams.containsKey(name))
                         {
                              htClsParams.put(name , sValue);
                         }
                         else
                         {
                              String values = (String) htClsParams.get(name);
                              values = values.concat("¤").concat(sValue);
                              htClsParams.put(name , values);
                         }
                         vValues.add(decodeUTF8(sValue));
                    }
                    
                    htParams.put(name.toLowerCase() , vValues);
               }
               
               this.params.checkServletParams(htClsParams);
          }
          
     }
     
     /**
      * fills the htMetaData only for upload action
      *
      * @param xmlToLoad
      *
      * @throws Exception
      */
     
     private void loadMetaData(String xmlToLoad) throws Exception
     {
          
          Iterator<Element> itParam = null;
          HashtableParams htClsParams = new HashtableParams();
          htMetaData = new Hashtable<String, Object>();
          clsJDOM cls = new clsJDOM(xmlToLoad);
          Element eltRoot = cls.getRootElement();
          if (eltRoot != null)
          {
               if (eltRoot.getName().equalsIgnoreCase(XmlElements.xmlTags.metadata))
               {
                    itParam = eltRoot.getChildren().iterator();
               }
               else
               {
                    Iterator<Element> itParameters = eltRoot.getChildren().iterator();
                    itParam = eltRoot.getChild(XmlElements.xmlTags.metadata).getChildren().iterator();
                    while (itParameters.hasNext())
                    {
                         Element eltParam = itParameters.next();
                         if (!eltParam.getName().equalsIgnoreCase(XmlElements.xmlTags.metadata))
                         {
                              htMetaData.put(decodeUTF8(eltParam.getName()) , decodeUTF8(eltParam.getText()));
                         }
                    }
               }
               
               while (itParam.hasNext())
               {
                    Element eltParam = itParam.next();
                    String name = eltParam.getChildText(XmlElements.xmlFieldTags.fieldName);
                    String value = decodeUTF8(eltParam.getChildText(XmlElements.xmlFieldTags.fValue));
                    
                    htMetaData.put(name , value);
                    htClsParams.put(name , value);
                    
               }
               
               this.params.checkServletParams(htClsParams);
               
          }
     }
     
     public Element executeTask()
     {
          
          try
          {
               
               if (sCmd == null || sCmd.length() == 0)
               {
                    sCmd = "login";
               }
               else
               {
                    if (CurrentESSession.isGuestUser())
                    {
                         throw new ESException("AuthenticationFailed" , null);
                    }
               }
               clsStaticData.tra.debug("Executing " + "cmd_" + sCmd.toLowerCase());
               Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase() , (Class[]) null);
               mMeth.invoke(this , (Object[]) null);
               
          }
          catch (NoSuchMethodException nsme)
          {
               // unknown command
               setError("The '" + sCmd + "' action is not defined yet" , false);
               
          }
          catch (SecurityException se)
          {
               // command unaccessible (should not happen since we have all rights
               // on this class)
               setError("The '" + sCmd + "' action is not available" , false);
               
          }
          catch (IllegalAccessException iae)
          {
               // illegal access to command (should not happen)
               setError("The '" + sCmd + "' action is unaccessible" , false);
               
          }
          catch (IllegalArgumentException iae)
          {
               // my mistake in that case
               setError("The developper made a mistake in his coding" , false);
               
          }
          catch (InvocationTargetException ite)
          {
               // command generated an exception
               Boolean isRecordUnicity = true;
               Throwable e = ite.getTargetException();
               String sEMessage = "";
               String sClassName = e.getClass().getName();
               
               e.printStackTrace();
               
               sEMessage = "(" + sClassName + ": " + e.getMessage() + ")";
               
               String sError = "Error while executing the '" + sCmd + "' command:  " + sEMessage;
               
               if (!(e instanceof RecordUnicityException))
               {
                    sError = new clsMessage().securityCheckMessage(sError);
                    
                    isRecordUnicity = false;
               }
               setError(sError , isRecordUnicity);
          }
          catch (Exception e)
          {
               setError(e.getMessage() , false);
          }
          
          return eltReturnFm;
     }
     
     private void setError(String sError, Boolean isRecordUnicity)
     {
          this.error = sError;
          if (!isRecordUnicity)
          {
               sError = new clsMessage().securityCheckMessage(sError);
          }
          
          eltReturnFm.removeContent();
          eltReturnFm.setAttribute("status" , "error");
          eltReturnFm.setText(sError);
          
     }
     
     public String getError()
     {
          return error;
     }
     
     public boolean getisFmProcess()
     {
          return isFmProcess;
     }
     
     public boolean getisShowTemplate()
     {
          
          return isProcessXML;
     }
     
     private Vector<String> getMandatoryParam(String paramName) throws CFException
     {
          Vector<String> vParamValue = null;
          String paramNameLower = paramName.toLowerCase();
          if (htParams.containsKey(paramNameLower))
          {
               if (!htParams.get(paramNameLower).equals(""))
               {
                    vParamValue = htParams.get(paramNameLower);
               }
               else
               {
                    throw new CFException(CFException.ERR_PARAM_EMPTY , new Object[] { paramName });
               }
          }
          else
          {
               throw new CFException(CFException.ERR_PARAM_NOT_FOUND , new Object[] { paramName });
          }
          return vParamValue;
     }
     
     private String getMandatoryMetaData(String paramName) throws CFException
     {
          String paramValue = null;
          if (htMetaData.containsKey(paramName))
          {
               if (!htMetaData.get(paramName).equals(""))
               {
                    paramValue = (String) htMetaData.get(paramName);
               }
               else
               {
                    throw new CFException(CFException.ERR_PARAM_EMPTY , new Object[] { paramName });
               }
          }
          else
          {
               throw new CFException(CFException.ERR_PARAM_NOT_FOUND , new Object[] { paramName });
          }
          return paramValue;
     }
     
     public String decodeUTF8(String param) throws UnsupportedEncodingException
     {
          byte ptext[] = param.getBytes();
          String value = new String(ptext , "UTF-8");
          return value;
     }
     
     private void processError(Exception e)
     {
          String message = e.toString();
          clsStaticData.tra.error(e.getMessage() , e);
          message = new clsMessage().securityCheckMessage(e , message);
          
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , false , message);
     }
     
     private void processError(String error)
     {
          clsStaticData.tra.error(error);
          error = new clsMessage().securityCheckMessage(error);
          
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , false , error);
     }
     
     /**
      * returns referer and session-timeout <ActionResponse> <ActionName>login</ActionName> <StartTime>2014-10-15T11:32:04</StartTime> <EndTime>2014-10-15T11:32:06</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <SessionTimeOut>20</SessionTimeOut> <Referer>http://yhalap:8080/es</Referer> </Result> </ActionResponse>
      */
     protected void cmd_login()
     {
          
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          Element eltResult = new Element(xmlTags.result);
          HttpSession httpsession = (HttpSession) CurrentESSession.getClientObject();
          int timeout = httpsession.getMaxInactiveInterval();
          addElement(eltResult , xmlTags.sessionTimeOut , timeout / 60);
          addElement(eltResult , xmlTags.referer , CoreService.getInstance().getParamValue(clsStaticData.SDPARAM_CORE_CONTEXTURL , ""));
          eltReturnFm.addContent(eltResult);
     }
     
     /**
      * returns the current server specs <XMP> <ActionResponse> <ActionName>GetServerSpecifications</ActionName> <StartTime>2013-10-29T12:24:33</StartTime> <EndTime>2013-10-29T12:24:33</EndTime> <Success>true</Success> <Description>Success</Description> <Result> <ServerSpecifications> <ContentType /> <ChangeContentType>false</ChangeContentType> <HasFavorites>false</HasFavorites> <HasMyFolders>false</HasMyFolders> <HasListView>false</HasListView> <AutomaticUnlock>true</AutomaticUnlock>
      * <FileOpenerType>Download</FileOpenerType> <AllowDuplication>true</AllowOverride> <ServerVersion>3.1.0.0</ServerVersion> <ServerLinkGeneration>true</ServerLinkGeneration> </ServerSpecifications> </Result> </ActionResponse>
      *
      * </XMP>
      *
      * @throws CFException
      */
     protected void cmd_getserverspecifications() throws CFException
     {
          Element eltServerSpecs = new Element(XmlElements.xmlTags.serverSpecs);
          Vector<String> vMethodName = getMandatoryParam(cfParams.methodName);
          
          String profileName = null;
          // in case client framework is requesting an email content type
          if (vMethodName.firstElement().equalsIgnoreCase(cfParams.GetEmailContentType))
          {
               
               profileName = service.getOutlookEmailDefaultProfile();
          }
          addElement(eltServerSpecs , xmlTags.contentType , profileName);
          addElement(eltServerSpecs , xmlTags.changeContentype , false);
          addElement(eltServerSpecs , xmlTags.hasFavorites , false);
          addElement(eltServerSpecs , xmlTags.hasMyFolders , false);
          addElement(eltServerSpecs , xmlTags.hasListView , false);
          addElement(eltServerSpecs , xmlTags.automaticUnlock , service.getAutomaticUnlock());
          addElement(eltServerSpecs , xmlTags.fileOpenerType , "Download");
          addElement(eltServerSpecs , xmlTags.allowDuplication , true);
          addElement(eltServerSpecs , xmlTags.serverVersion , String.valueOf(ESVersion.VERMAJ) + "." + String.valueOf(ESVersion.VERMIN) + "."
                    + String.valueOf(ESVersion.VERMODIF));
          addElement(eltServerSpecs , xmlTags.serverLinkGeneration , true);
          addElement(eltServerSpecs , xmlTags.supportMappings , true);
          
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          Element eltResult = new Element(xmlTags.result);
          eltResult.addContent(eltServerSpecs);
          eltReturnFm.addContent(eltResult);
          
     }
     
     /**
      * <XMP> <ActionResponse> <ActionName>IsOnline</ActionName> <StartTime>2013-10-29T12:24:33</StartTime> <EndTime>2013-10-29T12:24:33</EndTime> <Success>true</Success> <Description>Success</Description> </XMP>
      */
     protected void cmd_isonline()
     {
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          
     }
     
     /**
      * send file byte by chunks to the client
      */
     protected void cmd_downloadfilebytesbychunks()
     {
          
          try
          {
               
               Vector<String> vFileUri = getMandatoryParam(cfParams.fileURLorID);
               Vector<String> vVersion = getMandatoryParam(cfParams.versionId);
               Long versionID = Long.valueOf(vVersion.firstElement());
               String docURI = vFileUri.firstElement();
               ESURI fileURI = URISolver.resolve(docURI);
               if (fileURI instanceof GETDOCS)
               {
                    ESDoc doc = new ESDoc(docURI);
                    File fileTosend = null;
                    if (versionID == 0)
                    {
                         // get latest revision
                         ESDocRevision latestRev = doc.getLatestRevision();
                         if (latestRev != null)
                         {
                              fileTosend = latestRev.getFile();
                         }
                         else
                         {
                              throw new Exception("File having as  id " + docURI + "no longer exists on server");
                         }
                    }
                    else
                    {
                         // get specific version
                         ESDocRevision revisions[] = doc.getRevisionsList();
                         for (ESDocRevision esDocRevision : revisions)
                         {
                              Long revID = Long.valueOf(esDocRevision.getId());
                              if (revID.equals(versionID))
                              {
                                   fileTosend = esDocRevision.getFile();
                              }
                         }
                    }
                    if (fileTosend != null)
                    {
                         sendFile(fileTosend);
                    }
               }
               else
               {
                    throw new CFException(CFException.ERR_INVALID_URI , fileURI.toString() , new Object[] { "GETDOCS" });
               }
               
          }
          catch (Exception e)
          {
               processError(e);
          }
     }
     
     private void sendFileToClient(String file, String displayName, clsParams params) throws Exception
     {
          File tbsent = new File(file);
          String headerStr = "attachment;fileSize=" + tbsent.length() + ";filename=" + displayName;
          HttpServletResponse response = params.getRespObj();
          response.setContentType(MimeUtil.APPLICATION_OCTET_STREAM);
          response.setHeader("Content-Disposition" , headerStr);
          response.setContentLength(new Long(tbsent.length()).intValue());
          ServletOutputStream out = response.getOutputStream();
          InputStream in = new FileInputStream(tbsent);
          byte b[] = new byte[4096];
          int ByteRead = 0;
          // long lFileSize = 0;
          while ((ByteRead = in.read(b , 0 , 4096)) != -1)
          {
               // lFileSize += ByteRead;
               out.write(b , 0 , ByteRead);
          }
          
          in.close();
          out.close();
          
     }
     
     private void sendFile(File file)
     {
          fileToSend = file;
          
     }
     
     public void sendFile() throws Exception
     {
          if (fileToSend != null)
          {
               sendFileToClient(fileToSend.getPath() , fileToSend.getName() , params);
          }
     }
     
     public boolean hasFileToSend()
     {
          return fileToSend != null;
     }
     
     /**
      * returns root folder according to its name calling cmd_getlists ,if name is sent get specific list else get all lists
      */
     protected void cmd_getlistsbynames()
     {
          cmd_getlists();
          
     }
     
     /**
      * returns all the root folders in the configurations <XMP> <ActionResponse> <ActionName>GetLists</ActionName> <StartTime>2013-11-05T07:04:54</StartTime> <EndTime>2013-11-05T07:04:54</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <ArrayOfList> <List> <Id>32</Id> <Type /> <Name>F</Name> <Label>F</Label> <InternalName>F</InternalName> <Url>hds:///dPortal/NODE/32</Url> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <CanAddDocs>true</CanAddDocs>
      * <CanAddFolders>true</CanAddFolders> <Version>-1</Version> <VersioningType>AskForVersion</VersioningType> <ForceCheckOut>false</ForceCheckOut> <isApplicationList>false</isApplicationList> <EnableContentTypes>true</EnableContentTypes> <DefaultViewUrl /> <WebFullUrl /> </List> </ArrayOfList> </Result> </ActionResponse> </XMP>
      */
     protected void cmd_getlists()
     {
          Vector<String> vLists = htParams.get(cfParams.listNames.toLowerCase());
          Vector<String> vp = htParams.get(cfParams.pattern.toLowerCase());
          String pattern = (vp != null && vp.size() > 0) ? vp.firstElement() : null;
          helper_getLists(vLists , pattern);
          
     }
     
     private void helper_getLists(Vector<String> vListNames, String pattern)
     {
          Vector<Long> vRootFolders;
          Element eltResult , eltArrayOfList;
          
          hdsNode node = null;
          DBUtil hdsdb = null , sysdb = null , esnetdb = null;
          ResultSet rs = null;
          try
          {
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               esnetdb = new DBUtil(((ESNETService) clsStaticData.getService(serviceList.STR_ESNET)).getESnetDBName());
               sysdb = new DBUtil();
               
               eltResult = new Element(XmlElements.xmlTags.result);
               eltArrayOfList = new Element(XmlElements.xmlTags.arrayOfList);
               
               NSparams ns = new NSparams();
               Vector<NSparam> vNSParam = ns.getUserConfig(CurrentESSession.getUserCode());
               for (NSparam nSparam : vNSParam)
               {
                    vRootFolders = new Vector<Long>();
                    vRootFolders.addAll(nSparam.HdsParam.HDSRootFolders);
                    for (Long rootId : vRootFolders)
                    {
                         try
                         {
                              
                              ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                              Long rID = objFolders.getRootID();
                              if (rootId != rID)
                              {
                                   node = new hdsNode(rootId , sysdb , hdsdb , CurrentESSession.getUserCode());
                                   if (node.SystAttr().NodeID() != -1)
                                   {
                                        if (vListNames == null || vListNames.contains(node.SystAttr().Name()))
                                        {
                                             if (pattern == null || pattern.equals("*") || node.SystAttr().Name().indexOf(pattern) > -1)
                                             {
                                                  
                                                  eltArrayOfList.addContent(hdsNodeToRootJdom(node , nSparam , XmlElements.xmlTags.list));
                                             }
                                             
                                        }
                                   }
                              }
                         }
                         finally
                         {
                              hdsNode.closeNodeCnx(node);
                         }
                         
                    }
               }
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltResult.addContent(eltArrayOfList);
               eltReturnFm.addContent(eltResult);
               
          }
          catch (Exception e)
          {
               processError(e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(sysdb);
               DBUtil.close(hdsdb);
               DBUtil.close(esnetdb);
          }
     }
     
     /**
      * unlock document <XMP> <ActionResponse> <ActionName>CheckInFile</ActionName> <StartTime>2013-02-04T08:36:11</StartTime> <EndTime>2013-02-04T08:36:11</EndTime> <Success>trues</Success> <Description>File Checked-In Successfully</Description> </ActionResponse> </XMP>
      *
      */
     protected void cmd_checkinfile()
     {
          
          try
          {
               
               Vector<String> vItemID = getMandatoryParam(cfParams.fileID);
               String id = vItemID.firstElement();
               ESDoc doc = new ESDoc(id);
               doc.unlock(CurrentESSession.getUserCode());
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.successDescCheckin);
          }
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * lock document <XMP> <ActionResponse> <ActionName>CheckOutFile</ActionName> <StartTime>2013-02-04T08:36:11</StartTime> <EndTime>2013-02-04T08:36:11</EndTime> <Success>false</Success> <Description>File is already checked-out by admin </Description> </ActionResponse> </XMP>
      *
      */
     protected void cmd_checkoutfile()
     {
          
          try
          {
               
               Vector<String> vItemID = getMandatoryParam(cfParams.fileID);
               String user = CurrentESSession.getUserCode();
               Boolean bSuccess = true;
               String desc = cfParams.successDescCheckout;
               String id = vItemID.firstElement();
               ESDoc doc = new ESDoc(id);
               
               if (doc.getLatestRevision().isLocked() && !doc.getLatestRevision().getLockUser().equals(user))
               {
                    
                    desc = cfParams.failureDescCheckout + doc.getLatestRevision().getLockUser();
                    bSuccess = false;
               }
               else
               {
                    doc.lock(user);
                    
               }
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , bSuccess , desc);
               
          }
          catch (Exception e)
          {
               
               processError(e);
          }
     }
     
     /**
      * lock document
      */
     protected void cmd_checkoutitem()
     {
          cmd_checkoutfile();
     }
     
     /**
      * <XMP> <ActionResponse> <ActionName>uploadfiles</ActionName> <StartTime>2013-11-06T08:27:38</StartTime> <EndTime>2013-11-06T08:27:40</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <File> <FileName>SSO conf.txt</FileName> <FileID>getdocs:///DocMapCSDOCS.dPortal/460</FileID> <FileURI>getdocs:///DocMapCSDOCS.dPortal/460</FileURI> <Mid>esprf:///dPortal/ESMAIL/362</Mid> <FileExists>false</FileExists> <ListID>32</ListID> </File> </Result> </ActionResponse> </XMP>
      *
      * upload document to server
      *
      */
     protected void cmd_uploadfiles()
     {
          
          try
          {
               String actionType = (String) htMetaData.get("Action");
               
               Vector<File> vFiles = getuploadedFiles(params);
               CFDoc doc = null;
               // case of a systemFolder
               if (actionType != null)
               {
                    if (actionType.equalsIgnoreCase("doInput"))
                    {
                         cmd_doinput();
                    }
                    else if (actionType.equalsIgnoreCase("doCapture"))
                    {
                         cmd_docapture();
                    }
                    else if (actionType.equalsIgnoreCase("doRecordMan"))
                    {
                         cmd_dorecordman();
                    }
                    else
                    {
                         // case of file check in we increment the version only
                         String fileID = (String) htMetaData.get("Id");
                         String prfID = (String) htMetaData.get("mID");
                         String listID = (String) htMetaData.get(cfParams.ListId);
                         ESURI uri = null;
                         if (fileID != null && !fileID.equals(""))
                         {
                              uri = URISolver.resolve(fileID);
                              
                         }
                         if (uri instanceof GETDOCS)
                         {
                              String checkInComments = (String) htMetaData.get(cfParams.checkinComments);
                              String versioningType = (String) htMetaData.get(cfParams.versioningType);
                              version versionType = version.valueOf(versioningType);
                              String version = versionType.getVersionType();
                              
                              // if versionManagement=Auto get default versionType
                              if (version.equalsIgnoreCase("Auto"))
                              {
                                   version = service.getNsParams().getNSparamForCurrentUser().IhmParam.VersionDocDefault;
                              }
                              for (File file : vFiles)
                              {
                                   ESDocAPI docAPI = new ESDocAPI(fileID);
                                   
                                   ESDocParams docParams = new ESDocParams(file);
                                   docParams.setUser(CurrentESSession.getUserCode());
                                   docParams.setDescription(checkInComments);
                                   docParams.setDocName(docAPI.getLatestRevision().getDocName());
                                   docParams.setRevisionType(version);
                                   docAPI.lock();
                                   docAPI.addRevision(docParams);
                                   
                              }
                              GETDOCS docURI = (GETDOCS) URISolver.resolve(fileID);
                              ESPRF prfURI = null;
                              if (prfID != null && !prfID.equals(""))
                              {
                                   prfURI = (ESPRF) URISolver.resolve(prfID);
                              }
                              doc = new CFDoc(docURI , prfURI , null , true);
                         }
                         else
                         {
                              // case of a normal file upload on an hdsfolder
                              String folderURI = getMandatoryMetaData("FolderId");
                              Long folderID = Long.valueOf(folderURI);
                              
                              String profileID = (String) htMetaData.get(cfParams.contentTypeID);
                              prfProfileAPI prf = new prfProfileAPI(Long.valueOf(profileID));
                              ESPRF profile = prf.toURI();
                              
                              // adding common fields values
                              Hashtable<String, Object> htSourcefields = getFields(prf);
                              for (File file : vFiles)
                              {
                                   
                                   doc = uploadNewDocumentTOHDS(profile , file.getName() , folderID , htSourcefields , file);
                                   
                              }
                              
                         }
                         Element eltDoc = doc.toJdom();
                         addElement(eltDoc , XmlElements.xmlTags.listID , listID);
                         Element eltResult = new Element(XmlElements.xmlTags.result);
                         eltResult.addContent(eltDoc);
                         eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
                         eltReturnFm.addContent(eltResult);
                    }
               }
          }
          catch (Exception e)
          {
               processError(e);
          }
     }
     
     /**
      * past file works exactly the same as upload file
      *
      * @throws Exception
      */
     protected void cmd_pastefile() throws Exception
     {
          cmd_uploadfiles();
     }
     
     /**
      * check in file and ++version <XMP> <ActionResponse> <ActionName>PublishFile</ActionName> <StartTime>2013-02-04T08:36:11</StartTime> <EndTime>2013-02-04T08:36:11</EndTime> <Success>true</Success> <Description>File Checked-In Successfully</Description> </ActionResponse> </XMP>
      */
     protected void cmd_publishfile()
     {
          
          try
          {
               
               Vector<String> vFileID = getMandatoryParam(cfParams.fileID);
               for (String id : vFileID)
               {
                    ESDoc doc = new ESDoc(id);
                    doc.unlock(CurrentESSession.getUserCode());
                    
                    ESDocAPI docAPI = new ESDocAPI(id);
                    ESDocRevision docRevision = new ESDocRevision(new DocMapCSDOCS(hdsTools.getHDSService().getHdsDBName()) , id);
                    ESDocParams docParams = new ESDocParams(docRevision.getFile());
                    docAPI.addRevision(docParams);
                    eltReturnFm.addContent(responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.successDescCheckin));
                    
               }
          }
          catch (Exception e)
          {
               processError(e);
               
          }
          
     }
     
     /**
      * if token null it return all the folders/docs under the specified root else returns the changes <XMP> <ActionResponse> <ActionName>GetListItemChangesSinceToken</ActionName> <StartTime>2013-11-05T07:07:06</StartTime> <EndTime>2013-11-05T07:07:07</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <Change> <ChangeList> <Id>226</Id> <Type /> <Name>Online</Name> <Label>Online</Label> <InternalName>Online</InternalName> <Url>hds:///dPortal/NODE/226</Url>
      * <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <CanAddDocs>true</CanAddDocs> <CanAddFolders>true</CanAddFolders> <Version>-1</Version> <VersioningType>MinorVersion</VersioningType> <ForceCheckOut>false</ForceCheckOut> <isApplicationList>false</isApplicationList> <EnableContentTypes>true</EnableContentTypes> <DefaultViewUrl /> <WebFullUrl /> </ChangeList> <Fields> <Field> <Name>TMAIL_RECEIVEDDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_RECEIVEDDATE</Id> <Required>false</Required>
      * <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date de réception</Label> <DisplayName>Date de réception</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SUBJECT</Name> <Id>dPortal.MAILTABLE.TMAIL_SUBJECT</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Subject</Label> <DisplayName>Subject</DisplayName> <Group />
      * <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_TO</Name> <Id>dPortal.MAILTABLE.TMAIL_TO</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Recipient</Label> <DisplayName>Recipient</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SENTDATE</Name>
      * <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date d'envoi</Label> <DisplayName>Date d'envoi</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BCC</Name> <Id>dPortal.MAILTABLE.TMAIL_BCC</Id> <Required /> <Hidden>true</Hidden> <Type>String</Type> <ReadOnly /> <Label>Destinataire (Copie cachée)</Label>
      * <DisplayName>Destinataire (Copie cachée)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BODY</Name> <Id>dPortal.MAILTABLE.TMAIL_BODY</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Contenu</Label> <DisplayName>Contenu</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field>
      * <Name>TMAIL_DKEY</Name> <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id> <Required /> <Hidden>true</Hidden> <Type>Numeric</Type> <ReadOnly /> <Label>Identifiant</Label> <DisplayName>Identifiant</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_CC</Name> <Id>dPortal.MAILTABLE.TMAIL_CC</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Destinataire
      * (Copie)</Label> <DisplayName>Destinataire (Copie)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_FROM</Name> <Id>dPortal.MAILTABLE.TMAIL_FROM</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Provenance</Label> <DisplayName>Provenance</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm>
      * </Field> <Field> <Name>TMAIL_FOLDER</Name> <Id>dPortal.MAILTABLE.TMAIL_FOLDER</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Dossier Origine</Label> <DisplayName>Dossier Origine</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> </Fields> <Files> <File> <Name>firstdoc.docx</Name> <Label>firstdoc-322</Label> <Url>Online/firstdoc.docx</Url> <ParentID>226</ParentID>
      * <LastModified>20131120075613</LastModified> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <ContentTypeId>9</ContentTypeId> <ContentTypeName>ESMAIL</ContentTypeName> <FieldValues>dPortal.MAILTABLE.TMAIL_BCC:|dPortal.MAILTABLE.TMAIL_DKEY:143|dPortal.MAILTABLE. TMAIL_SENTDATE:|dPortal.MAILTABLE.TMAIL_BODY:|dPortal.MAILTABLE.TMAIL_TO:|dPortal.MAILTABLE. TMAIL_RECEIVEDDATE :|dPortal.MAILTABLE.TMAIL_SUBJECT:|dPortal.MAILTABLE.TMAIL_CC:|dPortal.MAILTABLE
      * .TMAIL_FROM:|dPortal.MAILTABLE.TMAIL_FOLDER:</FieldValues> <Mid>esprf:///dPortal/ESMAIL/143</Mid> <Id>getdocs:///DocMapCSDOCS.dPortal/322</Id> <Size>12556</Size> <IsCheckedOut>false</IsCheckedOut> <CheckedOutByUserName /> <CanViewMetadata>true</CanViewMetadata> <CanEditMetadata>true</CanEditMetadata> <ParentFolderUrl>hds:///dPortal/NODE/226</ParentFolderUrl> <CanDiscardCheckOut>false</CanDiscardCheckOut>
      * <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzMyMg==</LinkUrl> </File> </Files> <Folders> <Folder> <Name>test</Name> <Label>test</Label> <Url>hds:///dPortal/NODE/403</Url> <ParentID>32</ParentID> <LastModified /> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <ContentTypeId /> <ContentTypeName /> <Fields /> <Mid /> <Id>403</Id> <Type>data</Type> <CanAddFolders>true</CanAddFolders> <CanAddDocs>true</CanAddDocs> <DropAction>doDropHDS</DropAction>
      * <ParentFolderUrl>hds:///dPortal/NODE/32</ParentFolderUrl> </Folder> </Folders> <HasNext>false</HasNext> <HasPrevious>false</HasPrevious> <NextPageRequest /> <PreviousPageRequest /> <NextPageInfo /> <TotalItemCount>1</TotalItemCount> <TokenString /> </Change> </Result> </ActionResponse> </XMP>
      *
      */
     protected void cmd_getlistitemchangessincetoken()
     {
          
          Vector<String> vToken , vListTitle , vFolderID;
          
          Element eltResult , eltChange , eltDeletedItems , eltFile , eltFold , eltFiles , eltFolders;
          hdsNode rootNode = null;
          DBUtil hdsdb = null , sysdb = null;
          Boolean isFolder = false;
          Long rootID = null;
          try
          {
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               sysdb = new DBUtil();
               
               vToken = htParams.get(cfParams.tokenString.toLowerCase());
               
               String token = (vToken != null && !vToken.isEmpty()) ? vToken.firstElement() : null;
               String hdsUri = null;
               Long sID = null;
               String sDate = null;
               vListTitle = getMandatoryParam(cfParams.listTitle);
               rootID = Long.valueOf(vListTitle.firstElement());
               if (token != null && token.length() > 0)
               {
                    String tokenInfo[] = token.split(",");
                    if (tokenInfo.length != 2)
                    {
                         throw new CFException(CFException.ERR_INVALID_TOKEN , new Object[] { token });
                    }
                    hdsUri = tokenInfo[0];
                    sDate = tokenInfo[1];
                    
               }
               else
               {
                    if (vListTitle == null || vListTitle.isEmpty())
                    {
                         throw new CFException(CFException.ERR_PARAM_EMPTY , new Object[] { "listTitle" });
                    }
                    hdsUri = vListTitle.firstElement();
                    hdsUri = HDS.toURI(hdsTools.getHDSService().getHdsDBName() , true , new Long(hdsUri));
                    
               }
               // case of folder offline not whole list
               vFolderID = getMandatoryParam(cfParams.folderID);
               
               if (!vFolderID.firstElement().equals(""))
               {
                    Long folderID = Long.valueOf(vFolderID.firstElement());
                    hdsUri = HDS.toURI(hdsTools.getHDSService().getHdsDBName() , true , folderID);
                    isFolder = true;
                    
               }
               HDS uri = (HDS) URISolver.resolve(hdsUri);
               
               sID = new Long(uri.getPart(HDS.PART_CODE));
               eltResult = new Element(XmlElements.xmlTags.result);
               eltChange = new Element(XmlElements.xmlTags.change);
               eltDeletedItems = new Element(XmlElements.xmlTags.deletedItems);
               eltFolders = new Element(XmlElements.xmlTags.folders);
               eltFiles = new Element(XmlElements.xmlTags.files);
               
               // get root node
               rootNode = new hdsNode(sID , sysdb , hdsdb , CurrentESSession.getUserCode());
               eltChange.addContent(hdsNodeToRootJdom(rootNode , null , XmlElements.xmlTags.changeList));
               // create new token
               Element eltToken = new Element(XmlElements.xmlTags.Token);
               SimpleDateFormat tokenformat = new SimpleDateFormat("yyyyMMddHHmmss");
               String newtoken = hdsUri.concat("," + tokenformat.format(new Date()));
               eltToken.setText(newtoken);
               eltChange.addContent(eltToken);
               
               Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
               Vector<CFFolderAttr> vReturnedFolders = new Vector<CFFolderAttr>();
               Vector<CFDocAttr> vFiles = new Vector<CFDocAttr>();
               if (sDate != null && sDate.length() > 0)
               {
                    Vector<HDSJournal> vHDSJournal = getJournalsByToken(hdsdb , hdsUri , sDate , isFolder);
                    
                    for (HDSJournal hdsJournal : vHDSJournal)
                    {
                         
                         // case document
                         if (hdsJournal.isForDocument())
                         {
                              if (hdsJournal.isDeleteAction())
                              {
                                   eltFile = new Element(XmlElements.xmlTags.delFile);
                                   eltFile.setText(hdsJournal.getsItemURI().toString());
                                   eltDeletedItems.addContent(eltFile);
                                   
                              }
                              else
                              {
                                   ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                                   
                                   HDS parentURI = (HDS) URISolver.resolve(hdsJournal.getParenturi());
                                   Long parentID = Long.valueOf(parentURI.getPart(HDS.PART_CODE));
                                   ESPRF uriESPRF = (ESPRF) hdsJournal.getRecordURI();
                                   GETDOCS itemURI = (GETDOCS) hdsJournal.getItemURI();
                                   node nParent = objFolders.getNode(parentID , -1 , 1);
                                   
                                   if (nParent != null)
                                   {
                                        vFiles.add(new CFDocAttr(itemURI , uriESPRF , rootID , true));
                                        
                                   }
                                   else
                                   {
                                        clsStaticData.tra.info("could not find uri " + hdsJournal.getParenturi() + ". maybe it was deleted later");
                                   }
                              }
                              
                         }
                         
                         // case folder
                         if (hdsJournal.isForFolder())
                         {
                              if (hdsJournal.isDeleteAction())
                              {
                                   eltFold = new Element(XmlElements.xmlTags.delFolder);
                                   HDS fldURI = (HDS) URISolver.resolve(hdsJournal.getsItemURI());
                                   eltFold.setText(fldURI.getPart(HDS.PART_CODE));
                                   eltDeletedItems.addContent(eltFold);
                              }
                              else
                              {
                                   // add an hdsFolderattr
                                   ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                                   String rightClause = hdsTools.getNodeClauseRight(CurrentESSession.getUserCode());
                                   HDS folderuri = (HDS) hdsJournal.getItemURI();
                                   
                                   node n = objFolders.getNode(Long.valueOf(folderuri.getPart(HDS.PART_CODE)) , -1 , 1);
                                   if (n != null)
                                   {
                                        hdsNode hdsnode = new hdsNode(n.getId() , hdsTools.getHDSService().getHdsDBName() ,
                                                  CurrentESSession.getUserCode() , rightClause);
                                        vFolders.add(new CFFolderAttr(n , hdsnode , true));
                                        vReturnedFolders = vFolders;
                                   }
                                   else
                                   {
                                        throw new Exception("node deleted previously");
                                   }
                              }
                              
                         }
                         
                    }
                    
               }
               else
               {
                    // get all documents and folders on first sync
                    ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                    node rootFolder = objFolders.getNode(sID , -1 , 1);
                    if (rootFolder == null)
                    {
                         throw new Exception("The List with id " + sID + " is no longer available");
                         
                    }
                    CFFolderAttr root = new CFFolderAttr(rootFolder , rootNode , true);
                    vReturnedFolders = getFolders(sID , true , true);
                    vFolders.add(root);
                    
                    vFolders.addAll(vReturnedFolders);
                    vFiles.addAll(getFoldersDocs(vFolders , null , rootID , true));
               }
               HashMap<String, Element> hmFields = new HashMap<String, Element>();
               
               for (CFFolderAttr fold : vReturnedFolders)
               {
                    eltFolders.addContent(fold.toESNetJDOM());
               }
               if (vReturnedFolders.size() > 0)
               {
                    CFFolderAttr fld = vReturnedFolders.get(0);
                    if (fld.getHmFields() != null)
                    {
                         hmFields.putAll(fld.getHmFields());
                    }
               }
               
               for (CFDocAttr obj : vFiles)
               {
                    eltFiles.addContent(obj.toESNetJDOM());
                    // hmFilesFields.putAll(obj.getHmFields());
               }
               if (vFiles.size() > 0)
               {
                    CFDocAttr doc = vFiles.get(0);
                    if (doc.getHmFields() != null)
                    {
                         hmFields.putAll(doc.getHmFields());
                    }
                    
               }
               
               Element eltFields = new Element(xmlFieldTags.fields);
               Set<String> set = hmFields.keySet();
               Iterator<String> it = set.iterator();
               for (int i = 0; i < set.size(); i++)
               {
                    String key = it.next();
                    Element eltField = hmFields.get(key);
                    eltField.detach();
                    eltFields.addContent(eltField);
                    
               }
               eltChange.addContent(eltFields);
               eltChange.addContent(eltFiles);
               eltChange.addContent(eltFolders);
               eltChange.addContent(eltDeletedItems);
               eltResult.addContent(eltChange);
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltReturnFm.addContent(eltResult);
               
          }
          
          catch (Exception e)
          {
               processError(e);
          }
          finally
          {
               hdsNode.closeNodeCnx(rootNode);
               DBUtil.close(sysdb);
               DBUtil.close(hdsdb);
               
          }
          
     }
     
     /**
      * get profiles in hds <XMP> <ActionResponse> <ActionName>GetListContentTypes</ActionName> <StartTime>2013-11-25T12:31:03</StartTime> <EndTime>2013-11-25T12:31:44</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <Change> <Fields> <Field> <Id>dPortal.TFOLD_STARTDOC.TFOLD_DOCTYP</Id> <Name>TFOLD_DOCTYP</Name> <Label>Type de document</Label> <Required>true</Required> <ReadOnly>false</ReadOnly> <Type>String</Type> <Hidden>false</Hidden>
      * <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> <MaxLength>100</MaxLength> <DisplayName>Type de document</DisplayName> <MinimumValue>0</MinimumValue> <MaximumValue>0</MaximumValue> <NumberOfDecimalPlaces>0</NumberOfDecimalPlaces> <ShowAsPercentage>false</ShowAsPercentage> <AllowMultipleValues>false</AllowMultipleValues> <AllowGroups>false</AllowGroups> <Group /> </Field> <Field> <Id>dPortal.CSDATAROOM.ADMINISTRATORS</Id> <Name>ADMINISTRATORS</Name>
      * <Label>ADMINISTRATORS</Label> <Required>false</Required> <ReadOnly>false</ReadOnly> <Type>String</Type> <Hidden>false</Hidden> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> <MaxLength>100</MaxLength> <DisplayName>ADMINISTRATORS</DisplayName> <MinimumValue>0</MinimumValue> <MaximumValue>0</MaximumValue> <NumberOfDecimalPlaces>0</NumberOfDecimalPlaces> <ShowAsPercentage>false</ShowAsPercentage> <AllowMultipleValues>false</AllowMultipleValues>
      * <AllowGroups>false</AllowGroups> <Group /> </Field> <Field> <Id>dPortal.CSDATAROOM.CREATION_DATE</Id> <Name>CREATION_DATE</Name> <Label>CREATION_DATE</Label> <Required>false</Required> <ReadOnly>false</ReadOnly> <Type>DateTime</Type> <Hidden>false</Hidden> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> <MaxLength>50</MaxLength> <DisplayName>CREATION_DATE</DisplayName> <MinimumValue>0</MinimumValue> <MaximumValue>0</MaximumValue>
      * <NumberOfDecimalPlaces>0</NumberOfDecimalPlaces> <ShowAsPercentage>false</ShowAsPercentage> <AllowMultipleValues>false</AllowMultipleValues> <AllowGroups>false</AllowGroups> <Group /> </Field> <Field> <Id>dPortal.MAILTABLE.TMAIL_BODY</Id> <Name>TMAIL_BODY</Name> <Label>Contenu</Label> <Required>false</Required> <ReadOnly>false</ReadOnly> <Type>String</Type> <Hidden>false</Hidden> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm>
      * <MaxLength>16777216</MaxLength> <DisplayName>Contenu</DisplayName> <MinimumValue>0</MinimumValue> <MaximumValue>0</MaximumValue> <NumberOfDecimalPlaces>0</NumberOfDecimalPlaces> <ShowAsPercentage>false</ShowAsPercentage> <AllowMultipleValues>false</AllowMultipleValues> <AllowGroups>false</AllowGroups> <Group /> </Field> <Field> <Id>dPortal.TFOLD_STARTDOC.TFOLD_BUSINESSCODE</Id> <Name>TFOLD_BUSINESSCODE</Name> <Label>Code affaire</Label> <Required>true</Required>
      * <ReadOnly>false</ReadOnly> <Type>String</Type> <Hidden>false</Hidden> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> <MaxLength>20</MaxLength> <DisplayName>Code affaire</DisplayName> <MinimumValue>0</MinimumValue> <MaximumValue>0</MaximumValue> <NumberOfDecimalPlaces>0</NumberOfDecimalPlaces> <ShowAsPercentage>false</ShowAsPercentage> <AllowMultipleValues>false</AllowMultipleValues> <AllowGroups>false</AllowGroups> <Group /> </Field> </Fields>
      * <ContentTypes> <ContentType> <Id>9</Id> <Name>ESMAIL</Name> <Description>ESMAIL</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>File</Type> <FieldIDs>dPortal.MAILTABLE.TMAIL_SUBJECT:false|dPortal.MAILTABLE.TMAIL_BODY:false|dPortal. MAILTABLE .TMAIL_TO:false|dPortal.MAILTABLE.TMAIL_FOLDER:false|dPortal.MAILTABLE.TMAIL_RECEIVEDDATE :false
      * |dPortal.MAILTABLE.TMAIL_DKEY:false|dPortal.MAILTABLE.TMAIL_FROM:false|dPortal.MAILTABLE .TMAIL_SENTDATE :false|dPortal.MAILTABLE.TMAIL_CC:false|dPortal.MAILTABLE.TMAIL_BCC:false</FieldIDs> </ContentType> <ContentType> <Id>8</Id> <Name>Bon de livraison</Name> <Description>hdsSolDO</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>File</Type>
      * <FieldIDs>dPortal.TFOLD_DO.TFOLD_REFBL:false|dPortal.TFOLD_DO.TFOLD_DOKEY:false|dPortal. TFOLD_DO .TFOLD_PROJECT:true|dPortal.TFOLD_DO.TFOLD_CUSTOMER:true|dPortal.TFOLD_DO.TFOLD_DATE:true |dPortal .TFOLD_DO.TFOLD_BUSINESSCODE:true|dPortal.TFOLD_DO.TFOLD_SCANCONF:false|dPortal.TFOLD_DO .TFOLD_REFPURCHASE :false|dPortal.TFOLD_DO.TFOLD_AUTHOR:true|dPortal.TFOLD_DO.TFOLD_DOCTYP:true</FieldIDs> </ContentType> <ContentType> <Id>6</Id> <Name>Fiche technique d'intervention</Name>
      * <Description>hdsSolFIT</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>File</Type> <FieldIDs>dPortal.TFOLD_TI.TFOLD_INTERV:false|dPortal.TFOLD_TI.TFOLD_PROJECT:true|dPortal. TFOLD_TI .TFOLD_INTERL:false|dPortal.TFOLD_TI.TFOLD_CUSTOMER:true|dPortal.TFOLD_TI.TFOLD_DATE:true |dPortal .TFOLD_TI.TFOLD_BUSINESSCODE:true|dPortal.TFOLD_TI.TFOLD_SCANCONF:false|dPortal.TFOLD_TI .TFOLD_TIDKEY
      * :false|dPortal.TFOLD_TI.TFOLD_ENDDATE:false|dPortal.TFOLD_TI.TFOLD_AUTHOR:true|dPortal .TFOLD_TI.TFOLD_STARTDATE:false|dPortal.TFOLD_TI.TFOLD_DOCTYP:true</FieldIDs> </ContentType> <ContentType> <Id>5</Id> <Name>PV Recette</Name> <Description>hdsSolRVRec</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>File</Type> <FieldIDs>dPortal.TFOLD_PVREC.TFOLD_PVDKEY:false|dPortal.TFOLD_PVREC.TFOLD_PROJECT:true| dPortal
      * .TFOLD_PVREC.TFOLD_CUSTOMER:true|dPortal.TFOLD_PVREC.TFOLD_DATE:true|dPortal.TFOLD_PVREC .TFOLD_BUSINESSCODE :true|dPortal.TFOLD_PVREC.TFOLD_REFPV:false|dPortal.TFOLD_PVREC.TFOLD_REFPURCHASE :false|dPortal.TFOLD_PVREC.TFOLD_AUTHOR:true|dPortal.TFOLD_PVREC.TFOLD_DOCTYP:true</FieldIDs> </ContentType> <ContentType> <Id>7</Id> <Name>Dossier de lancement</Name> <Description>hdsSolStartDocs</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId>
      * <ReadOnly>false</ReadOnly> <Type>File</Type> <FieldIDs>dPortal.TFOLD_STARTDOC.TFOLD_VERSION:false|dPortal.TFOLD_STARTDOC.TFOLD_PROJECT: true |dPortal.TFOLD_STARTDOC.TFOLD_CUSTOMER:true|dPortal.TFOLD_STARTDOC.TFOLD_DATE:true|dPortal .TFOLD_STARTDOC .TFOLD_BUSINESSCODE:true|dPortal.TFOLD_STARTDOC.TFOLD_SDDKEY:false|dPortal.TFOLD_STARTDOC .TFOLD_AUTHOR :true|dPortal.TFOLD_STARTDOC.TFOLD_DOCTYP:true|dPortal.TFOLD_STARTDOC.TFOLD_STATE :false</FieldIDs> </ContentType> <ContentType> <Id>15</Id>
      * <Name>Data room</Name> <Description>DataRoom</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>Folder</Type> <FieldIDs>dPortal.CSDATAROOM.INDEX_PAGE:false|dPortal.CSDATAROOM.MODIFICATION_DATE:false| dPortal .CSDATAROOM.STATUS:false|dPortal.CSDATAROOM.LABEL:false|dPortal.CSDATAROOM.CREATED_BY:false |dPortal .CSDATAROOM.DKEY:false|dPortal.CSDATAROOM.HDS_FOLDID:false|dPortal.CSDATAROOM.CONTRIBUTORS :false
      * |dPortal.CSDATAROOM.CREATION_DATE:false|dPortal.CSDATAROOM.ADMINISTRATORS:false</FieldIDs> </ContentType> <ContentType> <Id>4</Id> <Name>Dossier affaire</Name> <Description>hdsSolBusFold</Description> <Hidden>false</Hidden> <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>Folder</Type> <FieldIDs /> </ContentType> <ContentType> <Id>3</Id> <Name>Dossier client</Name> <Description>hdsSolCustFold</Description> <Hidden>false</Hidden>
      * <Group>HDSProfiles</Group> <ParentId>-1</ParentId> <ReadOnly>false</ReadOnly> <Type>Folder</Type> <FieldIDs>dPortal.TFOLD_CUST.TFOLD_PHONE:false|dPortal.TFOLD_CUST.TFOLD_NAME:false|dPortal. TFOLD_CUST .TFOLD_CDKEY:false|dPortal.TFOLD_CUST.TFOLD_SIRET:false|dPortal.TFOLD_CUST.TFOLD_ADDRESS :false</FieldIDs> </ContentType> </ContentTypes> </Change> </Result> </ActionResponse></XMP>
      *
      * @throws Exception
      */
     protected void cmd_getlistcontenttypes() throws Exception
     {
          
          try
          {
               Element eltResult = new Element(XmlElements.xmlTags.result);
               Element eltChange = new Element(XmlElements.xmlTags.change);
               Element eltContentTypes = new Element(XmlElements.xmlTags.contentTypes);
               
               prfMngProfileService objMngPrfSrv = prfFactory.getMngProfileServiceInstance(prfTools.getPRFService().getPrfDBName() ,
                         ServiceManager.serviceList.STR_HDS);
               HashMap<String, Element> hmProfileFields = new HashMap<String, Element>();
               Vector<prfProfileServiceAPI> vPrf = objMngPrfSrv.getProfilesService();
               for (prfProfileServiceAPI prf : vPrf)
               {
                    eltContentTypes.addContent(getProfiles(prf));
                    hmProfileFields.putAll(getFieldsOfPrf(prf));
               }
               
               Element eltFields = new Element(xmlFieldTags.fields);
               Set<String> set = hmProfileFields.keySet();
               Iterator<String> it = set.iterator();
               for (int i = 0; i < set.size(); i++)
               {
                    String key = it.next();
                    Element eltField = hmProfileFields.get(key);
                    eltField.detach();
                    eltFields.addContent(eltField);
                    
               }
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltChange.addContent(eltFields);
               eltChange.addContent(eltContentTypes);
               eltResult.addContent(eltChange);
               eltReturnFm.addContent(eltResult);
               
          }
          catch (Exception e)
          {
               processError(e);
          }
     }
     
     /**
      * get all profiles in hds
      *
      * @throws Exception
      */
     
     protected void cmd_getsitecontenttype() throws Exception
     {
          cmd_getlistcontenttypes();
     }
     
     /**
      * get all profiles in hds
      *
      * @throws Exception
      */
     protected void cmd_getcontenttypes() throws Exception
     {
          cmd_getlistcontenttypes();
     }
     
     /**
      * returns folders under a certain folder
      */
     protected void cmd_getfolderslist()
     {
          
          try
          {
               
               Vector<String> vID = getMandatoryParam(cfParams.listIDs);
               Vector<String> vPattern = htParams.get(cfParams.pattern.toLowerCase());
               Vector<String> vRecursive = htParams.get(cfParams.recursive.toLowerCase());
               
               Element eltArrayOfFolder = new Element(XmlElements.xmlTags.arrayOfFolder);
               Element eltResult = new Element(XmlElements.xmlTags.result);
               Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
               boolean brecursive = (vRecursive != null && vRecursive.size() > 0 && vRecursive.firstElement().equalsIgnoreCase("true"));
               for (String id : vID)
               {
                    vFolders.addAll(getFolders(new Long(id) , vPattern.get(0) , brecursive , true));
                    
               }
               for (CFFolderAttr fold : vFolders)
               {
                    eltArrayOfFolder.addContent(fold.toESNetJDOM());
               }
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltResult.addContent(eltArrayOfFolder);
               eltReturnFm.addContent(eltResult);
               
          }
          
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * return versions of a document <XMP><ActionResponse> <ActionName>GetVersions</ActionName> <StartTime>2013-11-05T06:49:19</StartTime> <EndTime>2013-11-05T06:49:25</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <ArrayOfVersion> <Version> <ID>416</ID> <CheckInComment /> <Created>2013-11-04T15:35:10</Created> <CreatedBy>cf</CreatedBy> <IsCurrentVersion>true</IsCurrentVersion> <Size>4</Size> <ItemGuid>getdocs:///DocMapCSDOCS.dPortal/416</ItemGuid> <Url>F/1 - Copy
      * (2).txt</Url> <VersionLabel>1.0.0</VersionLabel> <ContentType>ESMAIL</ContentType> <CanDelete>false</CanDelete> <CanRestore>false</CanRestore> <Properties> <VersionProperty> <Key>Destinataire (Copie cachée)</Key> <Value /> </VersionProperty> <VersionProperty> <Key>Date d'envoi</Key> <Value>04/11/2013</Value> </VersionProperty> <VersionProperty> <Key>Contenu</Key> <Value>cc</Value> </VersionProperty> <VersionProperty> <Key>Recipient</Key> <Value>cc</Value> </VersionProperty>
      * <VersionProperty> <Key>Date de réception</Key> <Value>04/11/2013</Value> </VersionProperty> <VersionProperty> <Key>Subject</Key> <Value>cccc</Value> </VersionProperty> <VersionProperty> <Key>Destinataire (Copie)</Key> <Value>ccc</Value> </VersionProperty> <VersionProperty> <Key>Provenance</Key> <Value>cccc</Value> </VersionProperty> <VersionProperty> <Key>Dossier Origine</Key> <Value>cc</Value> </VersionProperty> </Properties> </Version> </ArrayOfVersion> </Result> </ActionResponse>
      * </XMP>
      *
      */
     
     protected void cmd_getversions()
     {
          
          try
          {
               Vector<String> vItemID = getMandatoryParam(cfParams.ItemID);
               Vector<String> vVersionID = htParams.get(cfParams.versionID.toLowerCase());
               
               Element eltArrayOfVersion = new Element(XmlElements.xmlTags.arrayOfVersion);
               
               String itemUri = vItemID.firstElement();
               ESURI itemGETDOCS = URISolver.resolve(itemUri);
               if (itemGETDOCS instanceof GETDOCS)
               {
                    ESDoc doc = new ESDoc(itemUri);
                    ESDocRevision revisions[] = doc.getRevisionsList();
                    for (ESDocRevision revision : revisions)
                    {
                         if (vVersionID != null)
                         {
                              String versionID = vVersionID.firstElement();
                              // if a version Id is sent get this specific version
                              if (revision.getId().equals(versionID))
                              {
                                   eltArrayOfVersion.addContent(versionToJDOM(revision));
                              }
                         }
                         else
                         {
                              eltArrayOfVersion.addContent(versionToJDOM(revision));
                         }
                    }
                    
                    eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
                    Element eltResult = new Element(XmlElements.xmlTags.result);
                    eltResult.addContent(eltArrayOfVersion);
                    eltReturnFm.addContent(eltResult);
                    
               }
               else
               {
                    throw new CFException(CFException.ERR_INVALID_URI , itemUri , new Object[] { "GETDOCS" });
                    
               }
               
          }
          catch (Exception e)
          {
               processError(e);
               
          }
          
     }
     
     /**
      * restore , delete a specific version or delete all versions
      */
     protected void cmd_doversionaction()
     {
          
          try
          {
               
               Vector<String> vItemID = getMandatoryParam(cfParams.ItemID);
               Vector<String> vVersionID = getMandatoryParam(cfParams.versionID);
               Vector<String> vActionName = getMandatoryParam(cfParams.actionName);
               
               String itemUri = vItemID.firstElement();
               ESDoc doc = new ESDoc(itemUri);
               
               ESDocRevision revisions[] = doc.getRevisionsList();
               String actionName = vActionName.firstElement();
               for (ESDocRevision revision : revisions)
               {
                    // delete the version
                    if (actionName.equalsIgnoreCase(cfParams.delete))
                    {
                         
                         if (revision.getId().equals(vVersionID.firstElement()))
                         {
                              revision.delete(true);
                              cmd_getversions();
                              
                         }
                         
                    }
                    // delete all versions
                    else if (actionName.equalsIgnoreCase(cfParams.deleteAll))
                    {
                         
                         revision.delete(true);
                         
                         cmd_getversions();
                         
                    }
                    else if (actionName.equalsIgnoreCase(cfParams.restore))
                    {
                         
                         if (revision.getId().equals(vVersionID.firstElement()))
                         {
                              // get specific file
                              File filetoUpload = revision.getFile();
                              ESDocAPI docAPI = new ESDocAPI(revision.getFileName(ESDoc.FILENAMETYPE_GETDOCS));
                              // doc.getLatestRevision().getFileName(ESDocAPI.FILENAMETYPE_GETDOCS));
                              // ESDoc esdoc = new ESDoc(itemUri);
                              docAPI.lock();
                              ESDocParams docParams = new ESDocParams(filetoUpload);
                              docAPI.addRevision(docParams);
                              cmd_getversions();
                         }
                         
                    }
               }
          }
          catch (Exception e)
          {
               processError(e);
               
          }
          
     }
     
     /**
      * get item metadata <XMP> <ActionResponse> <ActionName>GetSpecificItem</ActionName> <StartTime>2013-11-05T06:50:34</StartTime> <EndTime>2013-11-05T06:50:40</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <Change> <Fields> <Field> <Name>TMAIL_RECEIVEDDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_RECEIVEDDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date de réception</Label> <DisplayName>Date de
      * réception</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SUBJECT</Name> <Id>dPortal.MAILTABLE.TMAIL_SUBJECT</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Subject</Label> <DisplayName>Subject</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_TO</Name>
      * <Id>dPortal.MAILTABLE.TMAIL_TO</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Recipient</Label> <DisplayName>Recipient</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SENTDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date
      * d'envoi</Label> <DisplayName>Date d'envoi</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BCC</Name> <Id>dPortal.MAILTABLE.TMAIL_BCC</Id> <Required /> <Hidden>true</Hidden> <Type>String</Type> <ReadOnly /> <Label>Destinataire (Copie cachée)</Label> <DisplayName>Destinataire (Copie cachée)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field>
      * <Field> <Name>TMAIL_BODY</Name> <Id>dPortal.MAILTABLE.TMAIL_BODY</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Contenu</Label> <DisplayName>Contenu</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_DKEY</Name> <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id> <Required /> <Hidden>true</Hidden> <Type>Numeric</Type> <ReadOnly /> <Label>Identifiant</Label>
      * <DisplayName>Identifiant</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_CC</Name> <Id>dPortal.MAILTABLE.TMAIL_CC</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Destinataire (Copie)</Label> <DisplayName>Destinataire (Copie)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field>
      * <Field> <Name>TMAIL_FROM</Name> <Id>dPortal.MAILTABLE.TMAIL_FROM</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Provenance</Label> <DisplayName>Provenance</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_FOLDER</Name> <Id>dPortal.MAILTABLE.TMAIL_FOLDER</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type>
      * <ReadOnly>true</ReadOnly> <Label>Dossier Origine</Label> <DisplayName>Dossier Origine</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> </Fields> <Files> <File> <Name>firstdoc.docx</Name> <Label>firstdoc-322</Label> <Url>Online/firstdoc.docx</Url> <ParentID>226</ParentID> <LastModified>20131120075613</LastModified> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <ContentTypeId>9</ContentTypeId>
      * <ContentTypeName>ESMAIL</ContentTypeName> <FieldValues>dPortal.MAILTABLE.TMAIL_BCC:|dPortal.MAILTABLE.TMAIL_DKEY:143|dPortal.MAILTABLE. TMAIL_SENTDATE:|dPortal.MAILTABLE.TMAIL_BODY:|dPortal.MAILTABLE.TMAIL_TO:|dPortal.MAILTABLE. TMAIL_RECEIVEDDATE :|dPortal.MAILTABLE.TMAIL_SUBJECT:|dPortal.MAILTABLE.TMAIL_CC:|dPortal.MAILTABLE .TMAIL_FROM:|dPortal.MAILTABLE.TMAIL_FOLDER:</FieldValues> <Mid>esprf:///dPortal/ESMAIL/143</Mid> <Id>getdocs:///DocMapCSDOCS.dPortal/322</Id> <Size>12556</Size>
      * <IsCheckedOut>false</IsCheckedOut> <CheckedOutByUserName /> <CanViewMetadata>true</CanViewMetadata> <CanEditMetadata>true</CanEditMetadata> <ParentFolderUrl>hds:///dPortal/NODE/226</ParentFolderUrl> <CanDiscardCheckOut>false</CanDiscardCheckOut> <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzMyMg==</LinkUrl> </File> </Files> <Folders> <Folder> <Name>test</Name> <Label>test</Label> <Url>hds:///dPortal/NODE/403</Url> <ParentID>32</ParentID> <LastModified />
      * <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <ContentTypeId /> <ContentTypeName /> <Fields /> <Mid /> <Id>403</Id> <Type>data</Type> <CanAddFolders>true</CanAddFolders> <CanAddDocs>true</CanAddDocs> <DropAction>doDropHDS</DropAction> <ParentFolderUrl>hds:///dPortal/NODE/32</ParentFolderUrl> </Folder> </Folders> <HasNext>false</HasNext> <HasPrevious>false</HasPrevious> <NextPageRequest /> <PreviousPageRequest /> <NextPageInfo /> <TotalItemCount>1</TotalItemCount> </Change>
      * </Result> </ActionResponse> </XMP>
      *
      */
     protected void cmd_getitem()
     {
          
          try
          {
               Vector<String> vItemID = getMandatoryParam(cfParams.ItemID);
               Vector<String> vRecordID = getMandatoryParam(cfParams.mId);
               Vector<String> vListID = getMandatoryParam(cfParams.listID);
               Vector<String> vParentID = getMandatoryParam(cfParams.parentId);
               
               Long rootId = Long.valueOf(vListID.firstElement());
               Long parentId = Long.valueOf(vParentID.firstElement());
               Element eltChange = new Element(xmlTags.change);
               Element eltResult = new Element(xmlTags.result);
               
               for (String id : vItemID)
               {
                    ESURI uri = URISolver.resolve(id);
                    if (uri instanceof GETDOCS)
                    {
                         eltChange = processGetDocs(uri , vRecordID.firstElement() , eltChange , rootId , parentId);
                    }
                    
                    else
                    {
                         eltChange = processHdsFolder(id , eltChange);
                    }
                    
               }
               addElement(eltChange , xmlTags.hasNext , false);
               addElement(eltChange , xmlTags.hasPrevious , false);
               addElement(eltChange , xmlTags.nextPageRequest , 0);
               addElement(eltChange , xmlTags.previousPageRequest , 0);
               addElement(eltChange , xmlTags.nextPageInfo , "");
               addElement(eltChange , xmlTags.totalItemCount , 0);
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltResult.addContent(eltChange);
               eltReturnFm.addContent(eltResult);
          }
          catch (Exception e)
          {
               processError(e);
               
          }
          
     }
     
     /**
      * <XMP> <ActionResponse> <ActionName>UpdateItem</ActionName> <StartTime>2013-01-21T07:40:54</StartTime> <EndTime>2013-01-21T07:40:54</EndTime> <Success>true</Success> <Description>Success</Description> </ActionResponse> </XMP> update item metadata
      */
     protected void cmd_updateitem()
     {
          
          try
          {
               long lBegin = System.currentTimeMillis();
               Vector<String> vRecordID = getMandatoryParam(cfParams.mId);
               Vector<String> vMetaData = getMandatoryParam(cfParams.Metadata);
               Vector<String> vNewItem = getMandatoryParam(cfParams.checkInOverwrite);
               
               Boolean bNewItem = vNewItem.firstElement().equalsIgnoreCase("true");
               // /load metadata into htMetaData
               loadMetaData(vMetaData.get(0));
               
               prfProfileAPI newPrfapi = new prfProfileAPI(Long.valueOf((String) htMetaData.get("ContentTypeId")));
               CFDoc doc = null;
               Element eltDoc = null;
               for (String id : vRecordID)
               {
                    
                    ESURI uri = URISolver.resolve(id);
                    
                    if (uri instanceof ESPRF)
                    {
                         
                         String context = "HDS,Tree";
                         
                         prfProfileAPI prfapi = new prfProfileAPI((ESPRF) uri);
                         // remove these fields
                         htMetaData.remove("ContentType");
                         htMetaData.remove("ContentTypeId");
                         eltDoc = new Element(xmlTags.file);
                         String newTableName = newPrfapi.profile().getProfileDBTable();
                         // if same profile table or edit properties of a document-->
                         // update record
                         if (newTableName.equalsIgnoreCase(prfapi.profile().getProfileDBTable()) || !bNewItem)
                         {
                              TableDesc tdesc = new TableDesc(prfapi.profile().getProfileDBName() , prfapi.profile().getProfileDBTable());
                              // add the primary key to update
                              htMetaData.put("#ukvalue#" , uri.getPart(ESPRF.PART_PRFLISTID));
                              htMetaData.remove(tdesc.getUKField());
                              
                              Hashtable<String, Object> htmetadata = getMetadataFromHT(htMetaData , tdesc , true);
                              ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
                              ModifyFcts modify = new ModifyFcts(arrerr);
                              Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
                              vRecord.add(htmetadata);
                              String recordkey = null;
                              try
                              {
                                   
                                   recordkey = modify.modifyOneTable(prfapi , context , prfapi.profile().getProfileDBName() , prfapi.profile()
                                             .getProfileDBTable() , true , "" , vRecord)[1];
                                   
                                   modify.commitDBUtilPool();
                                   
                                   long lEnd = System.currentTimeMillis();
                                   modify.doJobOnCommit(lEnd - lBegin);
                                   
                              }
                              catch (Exception e)
                              {
                                   modify.rollBackDBUtilPool();
                                   throw e;
                              }
                              finally
                              {
                                   if (modify != null)
                                   {
                                        try
                                        {
                                             modify.close();
                                        }
                                        catch (Exception e)
                                        {
                                             e.printStackTrace();
                                        }
                                   }
                              }
                              if (recordkey == null)
                              {
                                   throw new Exception("record was not inserted");
                              }
                              
                         }
                         // case of changing document's record ,deleting old record
                         else if (bNewItem)
                         {
                              
                              Vector<String> vParentID = getMandatoryParam(cfParams.parentItemId);
                              Vector<String> vItemID = getMandatoryParam(cfParams.ItemID);
                              String itemURI = vItemID.firstElement();
                              Long parentId = Long.valueOf(vParentID.firstElement());
                              ESDoc esDoc = new ESDoc(itemURI);
                              
                              String prfURI = ESPRF.toURI(newPrfapi.prfDBName() , newPrfapi.profile().getProfileCode() , "");
                              ESPRF profileURI = (ESPRF) URISolver.resolve(prfURI);
                              GETDOCS docURI = (GETDOCS) URISolver.resolve(itemURI);
                              // change document's record
                              doc = changeDocumentRecord(profileURI , esDoc.getDocName() , parentId , htMetaData , docURI , true);
                              
                              // delete old record
                              Vector<String> vmID = getMandatoryParam(cfParams.mId);
                              ESPRF oldPrfURI = (ESPRF) URISolver.resolve(vmID.firstElement());
                              prfProfileAPI prf = new prfProfileAPI(prfURI);
                              prfProfileHDSAPI prfHDS = new prfProfileHDSAPI(serviceList.STR_HDS , oldPrfURI.getPart(ESPRF.PART_PRFCODE));
                              String objURI = ESDB.toURI(prf.profile().getProfileDBName() , prf.profile().getProfileDBTable() ,
                                        oldPrfURI.getPart(ESPRF.PART_PRFLISTID));
                              ESDB objESDB = (ESDB) URISolver.resolve(objURI);
                              hdsObject obj = new hdsObject(prf.profile().getProfileDBName() , objESDB , null , prfHDS);
                              obj.deleteObject();
                              
                              if (doc == null)
                              {
                                   processError("Upload failed");
                              }
                              eltDoc = doc.toJdom();
                         }
                         
                    }
                    else
                    {
                         throw new CFException(CFException.ERR_INVALID_URI , uri.toString() , new Object[] { "GETDOCS" });
                    }
                    
               }
               
               Element eltResult = new Element(XmlElements.xmlTags.result);
               eltResult.addContent(eltDoc);
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltReturnFm.addContent(eltResult);
          }
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * delete item <XMP> <ActionResponse> <ActionName>DeleteItem</ActionName> <StartTime>2013-02-04T08:36:11</StartTime> <EndTime>2013-02-04T08:36:11</EndTime> <Success>true</Success> <Description>Succès</Description> </ActionResponse> </XMP>
      *
      * @throws Exception
      */
     
     protected void cmd_deleteitem() throws Exception
     {
          
          try
          {
               Vector<String> vID = getMandatoryParam(cfParams.ItemID);
               Vector<String> vmID = getMandatoryParam(cfParams.mId);
               
               String id = vID.firstElement();
               ESURI uri = URISolver.resolve(id);
               if (uri instanceof GETDOCS)
               {
                    // delete doc
                    ESDoc doc = new ESDoc(id);
                    doc.delete(true);
                    ESPRF prfURI = (ESPRF) URISolver.resolve(vmID.firstElement());
                    prfProfileAPI prf = new prfProfileAPI(prfURI);
                    prfProfileHDSAPI prfHDS = new prfProfileHDSAPI(serviceList.STR_HDS , prfURI.getPart(ESPRF.PART_PRFCODE));
                    
                    String dbName = null , tbName = null , recordKey = null;
                    
                    if (prf != null)
                    {
                         
                         dbName = prf.profile().getProfileDBName();
                         tbName = prf.profile().getProfileDBTable();
                         recordKey = prfURI.getPart(ESPRF.PART_PRFLISTID);
                    }
                    ESDocAPI docs[] = ESDocAPI.fromRecord(dbName , tbName , recordKey , ESDocAPI.RIGHT_DELETE);
                    // check if record has no more documents
                    if (docs.length == 0 && service.getDeleteRecOnDeleteDoc())
                    {
                         // check if we should delete this record
                         
                         String objURI = ESDB.toURI(dbName , tbName , recordKey);
                         ESDB objESDB = (ESDB) URISolver.resolve(objURI);
                         hdsObject obj = new hdsObject(dbName , objESDB , null , prfHDS);
                         // delete record
                         obj.deleteObject();
                         
                    }
                    
               }
               else
               {
                    // delete folder
                    ESAFolders fld = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                    fld.deleteNode(Long.valueOf(id));
                    
               }
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          }
          
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * returns the type of versioning(AskForVersion or AutoVersion) <XMP> <ActionResponse> <ActionName>ExecServerMethod</ActionName> <StartTime>2013-01-21T07:38:06</StartTime> <EndTime>2013-01-21T07:38:06</EndTime> <Success>true</Success> <Description>Success</Description> <Result><string>AutoVersion</string></Result> </ActionResponse> </XMP>
      *
      */
     protected void cmd_execservermethod()
     {
          
          try
          {
               
               Vector<String> vMethodName = getMandatoryParam(cfParams.methodName);
               String version = "";
               if (vMethodName.firstElement().equalsIgnoreCase(cfParams.getVersioningType))
               {
                    Boolean isauto = service.getNsParams().getNSparamForUser(CurrentESSession.getUserCode()).IhmParam.isAuto();
                    version = "AskForVersion";
                    if (isauto)
                    {
                         version = "AutoVersion";
                    }
                    
               }
               Element eltResult = new Element(XmlElements.xmlTags.result);
               Element eltString = new Element(XmlElements.xmlTags.string);
               eltString.setText(version);
               eltResult.addContent(eltString);
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltReturnFm.addContent(eltResult);
               
          }
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * return empty site id for es <ActionResponse> <ActionName>getSiteId</ActionName> <StartTime>2013-02-04T08:36:11</StartTime> <EndTime>2013-02-04T08:36:11</EndTime> <Success>true</Success> <Description>Succès</Description> </Result> </ActionResponse>
      */
     protected void cmd_getsiteid()
     {
          
          try
          {
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               Element eltResult = new Element(XmlElements.xmlTags.result);
               eltReturnFm.addContent(eltResult);
               
          }
          catch (Exception e)
          {
               processError(e);
               
          }
          
     }
     
     /**
      * create new folder <XMP> <ActionResponse> <ActionName>CreateFolder</ActionName> <StartTime>2013-11-05T06:55:05</StartTime> <EndTime>2013-11-05T06:55:05</EndTime> <Success>true</Success> <Description>FolderCreatedSuccessfully</Description> <Result> <File> <FileName>gggg</FileName> <FileID>402</FileID> <Mid /> <FileExists>false</FileExists> <FolderUrl>hds:///dPortal/NODE/402</FolderUrl> <ListID>-1</ListID> </File> </Result> </ActionResponse> </XMP>
      */
     protected void cmd_createfolder()
     {
          try
          {
               Vector<String> vParentURI = getMandatoryParam(cfParams.pathURL);
               Vector<String> vFolderName = getMandatoryParam(cfParams.folderName);
               ESURI parentURI = URISolver.resolve(vParentURI.firstElement());
               node fld = null;
               if (parentURI instanceof HDS)
               {
                    ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
                    Long parentID = Long.valueOf(parentURI.getPart(HDS.PART_CODE));
                    fld = objFolders.addNode(vFolderName.firstElement() , parentID);
                    if (fld.getId() > -1)
                    {
                         eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.folderCreated);
                         Element eltResult = new Element(XmlElements.xmlTags.result);
                         CFFolder folder = new CFFolder(fld);
                         eltResult.addContent(folder.toJdom());
                         eltReturnFm.addContent(eltResult);
                         
                    }
                    else
                    {
                         eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , false , cfParams.folderNotCreated);
                    }
               }
               else
               {
                    throw new CFException(CFException.ERR_INVALID_URI , parentURI.toString() , new Object[] { "HDS" });
               }
               
          }
          catch (Exception e)
          {
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , false , cfParams.folderNotCreated);
          }
          
     }
     
     /**
      * get folders or documents or both under a folder with paging
      *
      * <XMP> <ActionResponse> <ActionName>GetItems</ActionName> <StartTime>2013-11-05T06:47:20</StartTime> <EndTime>2013-11-05T06:47:44</EndTime> <Success>true</Success> <Description /> <Result> <Change> <ChangeList> <Id>226</Id> <Type /> <Name>Online</Name> <Label>Online</Label> <InternalName>Online</InternalName> <Url>hds:///dPortal/NODE/226</Url> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <CanAddDocs>true</CanAddDocs> <CanAddFolders>true</CanAddFolders> <Version>-1</Version>
      * <VersioningType>None</VersioningType> <ForceCheckOut>false</ForceCheckOut> <isApplicationList>false</isApplicationList> <EnableContentTypes>true</EnableContentTypes> <DefaultViewUrl /> <WebFullUrl /> </ChangeList> <Fields> <Field> <Name>TMAIL_RECEIVEDDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_RECEIVEDDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date de réception</Label> <DisplayName>Date de réception</DisplayName> <Group />
      * <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SUBJECT</Name> <Id>dPortal.MAILTABLE.TMAIL_SUBJECT</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Subject</Label> <DisplayName>Subject</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_TO</Name> <Id>dPortal.MAILTABLE.TMAIL_TO</Id>
      * <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Recipient</Label> <DisplayName>Recipient</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SENTDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date d'envoi</Label> <DisplayName>Date
      * d'envoi</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BCC</Name> <Id>dPortal.MAILTABLE.TMAIL_BCC</Id> <Required /> <Hidden>true</Hidden> <Type>String</Type> <ReadOnly /> <Label>Destinataire (Copie cachée)</Label> <DisplayName>Destinataire (Copie cachée)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BODY</Name>
      * <Id>dPortal.MAILTABLE.TMAIL_BODY</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Contenu</Label> <DisplayName>Contenu</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_DKEY</Name> <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id> <Required /> <Hidden>true</Hidden> <Type>Numeric</Type> <ReadOnly /> <Label>Identifiant</Label>
      * <DisplayName>Identifiant</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_CC</Name> <Id>dPortal.MAILTABLE.TMAIL_CC</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Destinataire (Copie)</Label> <DisplayName>Destinataire (Copie)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field>
      * <Field> <Name>TMAIL_FROM</Name> <Id>dPortal.MAILTABLE.TMAIL_FROM</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Provenance</Label> <DisplayName>Provenance</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_FOLDER</Name> <Id>dPortal.MAILTABLE.TMAIL_FOLDER</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type>
      * <ReadOnly>true</ReadOnly> <Label>Dossier Origine</Label> <DisplayName>Dossier Origine</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> </Fields> <Files> <File> <Name>firstdoc.docx</Name> <Label>firstdoc-322</Label> <Url>Online/firstdoc.docx</Url> <ParentID>226</ParentID> <LastModified>20131120075613</LastModified> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <ContentTypeId>9</ContentTypeId>
      * <ContentTypeName>ESMAIL</ContentTypeName> <FieldValues>dPortal.MAILTABLE.TMAIL_BCC:|dPortal.MAILTABLE.TMAIL_DKEY:143|dPortal.MAILTABLE. TMAIL_SENTDATE:|dPortal.MAILTABLE.TMAIL_BODY:|dPortal.MAILTABLE.TMAIL_TO:|dPortal.MAILTABLE. TMAIL_RECEIVEDDATE :|dPortal.MAILTABLE.TMAIL_SUBJECT:|dPortal.MAILTABLE.TMAIL_CC:|dPortal.MAILTABLE .TMAIL_FROM:|dPortal.MAILTABLE.TMAIL_FOLDER:</FieldValues> <Mid>esprf:///dPortal/ESMAIL/143</Mid> <Id>getdocs:///DocMapCSDOCS.dPortal/322</Id> <Size>12556</Size>
      * <IsCheckedOut>false</IsCheckedOut> <CheckedOutByUserName /> <CanViewMetadata>true</CanViewMetadata> <CanEditMetadata>true</CanEditMetadata> <ParentFolderUrl>hds:///dPortal/NODE/226</ParentFolderUrl> <CanDiscardCheckOut>false</CanDiscardCheckOut> <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzMyMg==</LinkUrl> </File> </Files> <Folders /> <HasNext>false</HasNext> <HasPrevious>false</HasPrevious> <NextPageRequest /> <PreviousPageRequest /> <NextPageInfo />
      * <TotalItemCount>1</TotalItemCount> </Change> </Result> </ActionResponse> </XMP>
      *
      */
     protected void cmd_getitems()
     {
          DBUtil hdsdb = null , sysdb = null;
          
          try
          {
               Vector<String> vRootID = getMandatoryParam(cfParams.listGuid);
               Vector<String> vfolderID = getMandatoryParam(cfParams.folderID);
               Vector<String> vNumberItems = getMandatoryParam(cfParams.numberItems);
               Vector<String> vItemType = getMandatoryParam(cfParams.itemType);
               
               String folderID = vfolderID.firstElement();
               long lFolderID = Long.valueOf(folderID);
               Long rootID = Long.valueOf(vRootID.firstElement());
               Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
               Vector<CFDocAttr> vFiles = new Vector<CFDocAttr>();
               
               Element eltResult = new Element(xmlTags.result);
               Element eltChange = new Element(xmlTags.change);
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               sysdb = new DBUtil();
               
               Long numOfItems = Long.valueOf(vNumberItems.firstElement());
               
               CFPageInfo pageInfo = null;
               Element eltFiles = new Element(xmlTags.files);
               Element eltFolders = new Element(xmlTags.folders);
               String itemType = vItemType.firstElement();
               // getting documents
               HashMap<String, Element> hmFields = new HashMap<String, Element>();
               if (itemType.equalsIgnoreCase(cfParams.file))
               {
                    
                    pageInfo = getNodeFiles(lFolderID , numOfItems , rootID);
                    vFiles = pageInfo.getvFiles();
                    
               }
               // getting folders
               else if (itemType.equalsIgnoreCase(cfParams.folder))
               {
                    
                    pageInfo = getNodeFolders(lFolderID , numOfItems);
                    vFolders = pageInfo.getvFolders();
                    
               }
               // get both folders and documents
               else
               {
                    
                    vFiles = getNodeFiles(lFolderID , rootID , false);
                    vFolders = getNodeFolders(lFolderID , false);
                    
               }
               
               for (CFDocAttr obj : vFiles)
               {
                    eltFiles.addContent(obj.toESNetJDOM());
               }
               if (vFiles.size() > 0)
               {
                    CFDocAttr doc = vFiles.get(0);
                    if (doc.getHmFields() != null)
                    {
                         hmFields.putAll(doc.getHmFields());
                    }
                    
               }
               for (CFFolderAttr fold : vFolders)
               {
                    eltFolders.addContent(fold.toESNetJDOM());
               }
               if (vFolders.size() > 0)
               {
                    CFFolderAttr fld = vFolders.get(0);
                    if (fld.getHmFields() != null)
                    {
                         hmFields.putAll(fld.getHmFields());
                    }
               }
               Element eltFields = new Element(xmlFieldTags.fields);
               Set<String> set = hmFields.keySet();
               Iterator<String> it = set.iterator();
               for (int i = 0; i < set.size(); i++)
               {
                    String key = it.next();
                    Element eltField = hmFields.get(key);
                    eltField.detach();
                    eltFields.addContent(eltField);
                    
               }
               eltChange.addContent(eltFields);
               eltChange.addContent(eltFiles);
               eltChange.addContent(eltFolders);
               if (pageInfo != null)
               {
                    addElement(eltChange , xmlTags.hasNext , pageInfo.hasNext());
                    addElement(eltChange , xmlTags.hasPrevious , pageInfo.hasPrev());
                    addElement(eltChange , xmlTags.nextPageRequest , pageInfo.getNextPosition());
                    addElement(eltChange , xmlTags.previousPageRequest , pageInfo.getPrevPosition());
                    addElement(eltChange , xmlTags.nextPageInfo , "");
                    addElement(eltChange , xmlTags.totalItemCount , pageInfo.getTotalItemsCount());
                    addElement(eltChange , xmlTags.Token , "");
               }
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , "");
               eltResult.addContent(eltChange);
               eltReturnFm.addContent(eltResult);
          }
          catch (Exception e)
          {
               
               processError(e);
          }
          finally
          {
               DBUtil.close(sysdb);
               DBUtil.close(hdsdb);
               
          }
          
     }
     
     /**
      * check if document or folder name exists under parentfolder <XMP> <ActionResponse> <ActionName>ItemExists</ActionName> <StartTime>2013-11-05T06:53:24</StartTime> <EndTime>2013-11-05T06:53:31</EndTime> <Success>true</Success> <Description /> </ActionResponse> </XMP>
      *
      */
     protected void cmd_itemexists() throws Exception
     {
          
          try
          {
               Vector<String> vParentID = getMandatoryParam(cfParams.parentID);
               Vector<String> vItemName = getMandatoryParam(cfParams.itemName);
               Vector<String> vItemType = getMandatoryParam(cfParams.itemType);
               
               String itemType = vItemType.firstElement();
               String itemName = vItemName.firstElement();
               Long parentID = Long.valueOf(vParentID.firstElement());
               
               ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
               node parentNode = objFolders.getNode(parentID , -1 , 1);
               boolean bExists = false;
               if (itemType.equalsIgnoreCase(cfParams.file))
               {
                    // case document
                    bExists = checkDocExists(parentNode , itemName);
               }
               else if (itemType.equalsIgnoreCase(cfParams.folder))
               {
                    // case folder
                    bExists = checkFldExists(parentNode , itemName);
                    
               }
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , bExists , "");
          }
          catch (Exception e)
          {
               
               processError(e);
          }
          
     }
     
     /**
      * get items(folders or documents or both) under folder <XMP> <ActionResponse> <ActionName>GetSubItems</ActionName> <StartTime>2013-11-05T06:56:03</StartTime> <EndTime>2013-11-05T06:56:06</EndTime> <Success>true</Success> <Description /> <Result> <Change> <Fields> <Field> <Name>TMAIL_RECEIVEDDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_RECEIVEDDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Date de réception</Label>
      * <DisplayName>Date de réception</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SUBJECT</Name> <Id>dPortal.MAILTABLE.TMAIL_SUBJECT</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Subject</Label> <DisplayName>Subject</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field>
      * <Name>TMAIL_TO</Name> <Id>dPortal.MAILTABLE.TMAIL_TO</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Recipient</Label> <DisplayName>Recipient</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SENTDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly>
      * <Label>Date d'envoi</Label> <DisplayName>Date d'envoi</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BCC</Name> <Id>dPortal.MAILTABLE.TMAIL_BCC</Id> <Required /> <Hidden>true</Hidden> <Type>String</Type> <ReadOnly /> <Label>Destinataire (Copie cachée)</Label> <DisplayName>Destinataire (Copie cachée)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm>
      * <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BODY</Name> <Id>dPortal.MAILTABLE.TMAIL_BODY</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Contenu</Label> <DisplayName>Contenu</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_DKEY</Name> <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id> <Required /> <Hidden>true</Hidden>
      * <Type>Numeric</Type> <ReadOnly /> <Label>Identifiant</Label> <DisplayName>Identifiant</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_CC</Name> <Id>dPortal.MAILTABLE.TMAIL_CC</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Destinataire (Copie)</Label> <DisplayName>Destinataire (Copie)</DisplayName> <Group />
      * <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_FROM</Name> <Id>dPortal.MAILTABLE.TMAIL_FROM</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Provenance</Label> <DisplayName>Provenance</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_FOLDER</Name>
      * <Id>dPortal.MAILTABLE.TMAIL_FOLDER</Id> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Dossier Origine</Label> <DisplayName>Dossier Origine</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> </Fields> <Files> <File> <Name>firstdoc.docx</Name> <Label>firstdoc-322</Label> <Url>Online/firstdoc.docx</Url> <ParentID>226</ParentID> <LastModified>20131120075613</LastModified>
      * <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <ContentTypeId>9</ContentTypeId> <ContentTypeName>ESMAIL</ContentTypeName> <FieldValues>dPortal.MAILTABLE.TMAIL_BCC:|dPortal.MAILTABLE.TMAIL_DKEY:143|dPortal.MAILTABLE. TMAIL_SENTDATE:|dPortal.MAILTABLE.TMAIL_BODY:|dPortal.MAILTABLE.TMAIL_TO:|dPortal.MAILTABLE. TMAIL_RECEIVEDDATE :|dPortal.MAILTABLE.TMAIL_SUBJECT:|dPortal.MAILTABLE.TMAIL_CC:|dPortal.MAILTABLE .TMAIL_FROM:|dPortal.MAILTABLE.TMAIL_FOLDER:</FieldValues>
      * <Mid>esprf:///dPortal/ESMAIL/143</Mid> <Id>getdocs:///DocMapCSDOCS.dPortal/322</Id> <Size>12556</Size> <IsCheckedOut>false</IsCheckedOut> <CheckedOutByUserName /> <CanViewMetadata>true</CanViewMetadata> <CanEditMetadata>true</CanEditMetadata> <ParentFolderUrl>hds:///dPortal/NODE/226</ParentFolderUrl> <CanDiscardCheckOut>false</CanDiscardCheckOut> <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzMyMg==</LinkUrl> </File> </Files> <Folders />
      * <HasNext>false</HasNext> <HasPrevious>false</HasPrevious> <NextPageRequest /> <PreviousPageRequest /> <NextPageInfo /> <TotalItemCount>1</TotalItemCount> </Change> </Result> </ActionResponse> </XMP>
      */
     protected void cmd_getsubitems()
     {
          try
          {
               Vector<String> vItemType = getMandatoryParam(cfParams.itemType);
               Vector<String> vFolderID = getMandatoryParam(cfParams.folderID);
               Vector<String> vRootID = getMandatoryParam(cfParams.listGuid);
               Long rootId = Long.valueOf(vRootID.firstElement());
               String itemType = vItemType.firstElement();
               long folderID = Long.valueOf(vFolderID.firstElement());
               Element eltFiles = null , eltFolders = null;
               
               Vector<CFDocAttr> vFiles = new Vector<CFDocAttr>();
               Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
               
               eltFiles = new Element(xmlTags.files);
               eltFolders = new Element(xmlTags.folders);
               HashMap<String, Element> hmFields = new HashMap<String, Element>();
               // get only files
               if (itemType.equalsIgnoreCase(cfParams.file))
               {
                    vFiles = getNodeFiles(folderID , rootId , true);
                    
               }
               // get only folders
               else if (itemType.equalsIgnoreCase(cfParams.folder))
               {
                    vFolders = getNodeFolders(folderID , true);
                    
               }
               // get both files and folders
               else
               {
                    vFiles = getNodeFiles(folderID , rootId , true);
                    vFolders = getNodeFolders(folderID , true);
                    
               }
               for (CFDocAttr obj : vFiles)
               {
                    eltFiles.addContent(obj.toESNetJDOM());
               }
               if (vFiles.size() > 0)
               {
                    CFDocAttr doc = vFiles.get(0);
                    if (doc.getHmFields() != null)
                    {
                         hmFields.putAll(doc.getHmFields());
                    }
                    
               }
               for (CFFolderAttr fold : vFolders)
               {
                    eltFolders.addContent(fold.toESNetJDOM());
               }
               if (vFolders.size() > 0)
               {
                    CFFolderAttr fld = vFolders.get(0);
                    if (fld.getHmFields() != null)
                    {
                         hmFields.putAll(fld.getHmFields());
                    }
               }
               Element eltChange = new Element(XmlElements.xmlTags.change);
               Element eltFields = new Element(xmlFieldTags.fields);
               Set<String> set = hmFields.keySet();
               Iterator<String> it = set.iterator();
               for (int i = 0; i < set.size(); i++)
               {
                    String key = it.next();
                    Element eltField = hmFields.get(key);
                    eltField.detach();
                    eltFields.addContent(eltField);
                    
               }
               eltChange.addContent(eltFields);
               eltChange.addContent(eltFiles);
               eltChange.addContent(eltFolders);
               addElement(eltChange , xmlTags.hasNext , false);
               addElement(eltChange , xmlTags.hasPrevious , false);
               addElement(eltChange , xmlTags.nextPageRequest , 0);
               addElement(eltChange , xmlTags.previousPageRequest , 0);
               addElement(eltChange , xmlTags.totalItemCount , 0);
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , "");
               Element eltResult = new Element(XmlElements.xmlTags.result);
               eltResult.addContent(eltChange);
               eltReturnFm.addContent(eltResult);
          }
          catch (Exception e)
          {
               processError(e);
          }
     }
     
     /**
      * get folder or document properties
      */
     protected void cmd_getspecificitem()
     {
          
          cmd_getitem();
     }
     
     /**
      * get information on root folder <XMP> <ActionResponse> <ActionName>GetListInformation</ActionName> <StartTime>2013-11-05T06:46:29</StartTime> <EndTime>2013-11-05T06:46:42</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <Change> <ChangeList> <Id>32</Id> <Type /> <Name>F</Name> <Label>F</Label> <InternalName>F</InternalName> <Url>hds:///dPortal/NODE/32</Url> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete> <CanAddDocs>true</CanAddDocs>
      * <CanAddFolders>true</CanAddFolders> <Version>-1</Version> <VersioningType>MinorVersion</VersioningTyspe> <ForceCheckOut>false</ForceCheckOut> <isApplicationList>false</isApplicationList> <EnableContentTypes>true</EnableContentTypes> <DefaultViewUrl /> <WebFullUrl /> </ChangeList> <HasNext>0</HasNext> <HasPrevious>0</HasPrevious> <NextPageRequest>0</NextPageRequest> <PreviousPageRequest>0</PreviousPageRequest> <NextPageInfo /> <TotalItemCount>0</TotalItemCount> </Change> </Result>
      * </ActionResponse> </XMP>
      *
      */
     protected void cmd_getlistinformation()
     {
          DBUtil hdsdb = null , sysdb = null;
          Element eltResult , eltChange;
          ResultSet rs = null;
          hdsNode rootNode = null;
          
          try
          {
               Vector<String> vListID = getMandatoryParam(cfParams.ListId);
               Vector<String> vConfigID = getMandatoryParam(cfParams.folderConfigId);
               long listId = Long.valueOf(vListID.firstElement());
               String configId = vConfigID.firstElement();
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               sysdb = new DBUtil();
               
               rootNode = new hdsNode(listId , sysdb , hdsdb , CurrentESSession.getUserCode());
               Vector<DBUtil.Field> vfields = new Vector<DBUtil.Field>();
               vfields.add(new DBUtil.Field(ESNSmigration0.CSNSCONFIG.CONFIG_VALUE));
               vfields.add(new DBUtil.Field(ESNSmigration0.CSNSCONFIG.CONFIG_NAME));
               Vector<DBUtil.Field> vfieldsWhere = new Vector<DBUtil.Field>();
               vfieldsWhere.add(new DBUtil.Field(ESNSmigration0.CSNSCONFIG.DKEY , configId));
               
               rs = sysdb.execQueryPrepareStatement(ESNSmigration0.CSNSCONFIG.TableName , vfields , vfieldsWhere);
               NSparams ns = new NSparams();
               NSparam nsParam = null;
               if (rs != null && rs.next())
               {
                    String name = rs.getString(ESNSmigration0.CSNSCONFIG.CONFIG_NAME);
                    String value = rs.getString(ESNSmigration0.CSNSCONFIG.CONFIG_VALUE);
                    nsParam = ns.new NSparam(configId , name , value);
               }
               // add the root folder
               eltChange = new Element(XmlElements.xmlTags.change);
               
               eltChange.addContent(hdsNodeToRootJdom(rootNode , nsParam , XmlElements.xmlTags.changeList));
               
               addElement(eltChange , xmlTags.hasNext , 0);
               addElement(eltChange , xmlTags.hasPrevious , 0);
               addElement(eltChange , xmlTags.nextPageRequest , 0);
               addElement(eltChange , xmlTags.previousPageRequest , 0);
               addElement(eltChange , xmlTags.nextPageInfo , "");
               addElement(eltChange , xmlTags.totalItemCount , 0);
               
               eltResult = new Element(XmlElements.xmlTags.result);
               eltResult.addContent(eltChange);
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
               eltReturnFm.addContent(eltResult);
          }
          catch (Exception e)
          {
               processError(e);
          }
          finally
          {
               hdsNode.closeNodeCnx(rootNode);
               DBUtil.close(sysdb);
               DBUtil.close(hdsdb);
               
          }
     }
     
     protected void cmd_getpublickey()
     {
          Element eltResult = new Element(xmlTags.result);
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          eltReturnFm.addContent(eltResult);
          
     }
     
     /**
      * search for folders or documents under specific folder <XMP> <ActionResponse> <ActionName>SearchItems</ActionName> <StartTime>2013-11-05T06:57:26</StartTime> <EndTime>2013-11-05T06:57:26</EndTime> <Success>true</Success> <Description /> <Result> <Change> <Files> <File> <Name>1 - Copy (3).txt</Name> <Label>1 - Copy (3)-417</Label> <Url>F/1 - Copy (3).txt</Url> <ParentID>32</ParentID> <LastModified>20131104033511</LastModified> <CanEdit>true</CanEdit> <CanDelete>true</CanDelete>
      * <ContentTypeId>9</ContentTypeId> <ContentTypeName>ESMAIL</ContentTypeName> <Fields> <Field> <Name>TMAIL_BCC</Name> <Id>dPortal.MAILTABLE.TMAIL_BCC</Id> <Value /> <Required /> <Hidden>true</Hidden> <Type>String</Type> <ReadOnly /> <Label>Destinataire (Copie cachée)</Label> <DisplayName>Destinataire (Copie cachée)</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_DKEY</Name>
      * <Id>dPortal.MAILTABLE.TMAIL_DKEY</Id> <Value>332</Value> <Required /> <Hidden>true</Hidden> <Type>Numeric</Type> <ReadOnly /> <Label>Identifiant</Label> <DisplayName>Identifiant</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_SENTDATE</Name> <Id>dPortal.MAILTABLE.TMAIL_SENTDATE</Id> <Value>635191200000000000</Value> <Required>false</Required> <Hidden>false</Hidden> <Type>DateTime</Type>
      * <ReadOnly>true</ReadOnly> <Label>Date d'envoi</Label> <DisplayName>Date d'envoi</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm> <ShowInEditForm>true</ShowInEditForm> </Field> <Field> <Name>TMAIL_BODY</Name> <Id>dPortal.MAILTABLE.TMAIL_BODY</Id> <Value>cc</Value> <Required>false</Required> <Hidden>false</Hidden> <Type>String</Type> <ReadOnly>true</ReadOnly> <Label>Contenu</Label> <DisplayName>Contenu</DisplayName> <Group /> <ShowInDisplayForm>true</ShowInDisplayForm>
      * <ShowInEditForm>true</ShowInEditForm> </Field> </Fields> <Mid>esprf:///dPortal/ESMAIL/330</Mid> <Id>getdocs:///DocMapCSDOCS.dPortal/415</Id> <Size>4</Size> <IsCheckedOut>false</IsCheckedOut> <CheckedOutByUserName /> <CanViewMetadata>true</CanViewMetadata> <CanEditMetadata>true</CanEditMetadata> <ParentFolderUrl>hds:///dPortal/NODE/32</ParentFolderUrl> <CanDiscardCheckOut>false</CanDiscardCheckOut>
      * <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzQxNQ==</LinkUrl> </File> </Files> </Fields> <Mid>esprf:///dPortal/ESMAIL/330</Mid> <Id>getdocs:///DocMapCSDOCS.dPortal/415</Id> <Size>4</Size> <IsCheckedOut>false</IsCheckedOut> <CheckedOutByUserName /> <CanViewMetadata>true</CanViewMetadata> <CanEditMetadata>true</CanEditMetadata> <ParentFolderUrl>hds:///dPortal/NODE/32</ParentFolderUrl> <CanDiscardCheckOut>false</CanDiscardCheckOut>
      * <LinkUrl>http://yha-lap:8080/es/Permalink/ZG9jL2RQb3J0YWwvRG9jTWFwQ1NET0NTLzQxNQ==</LinkUrl> </File> </Files> </Change> </Result> </ActionResponse> </XMP>
      */
     protected void cmd_searchitems()
     {
          try
          {
               Vector<String> vItemType = getMandatoryParam(cfParams.itemType);
               Vector<String> vFolderID = getMandatoryParam(cfParams.folderID);
               Vector<String> vSearchKey = getMandatoryParam(cfParams.searchKey);
               Vector<String> vListID = getMandatoryParam(cfParams.listID);
               
               Long rootID = Long.valueOf(vListID.firstElement());
               Long folderID = Long.valueOf(vFolderID.firstElement());
               String searchKey = vSearchKey.firstElement();
               String itemType = vItemType.firstElement();
               
               Vector<CFDocAttr> vDocs = new Vector<CFDocAttr>();
               Vector<CFFolderAttr> vFolders = new Vector<CFFolderAttr>();
               
               if (itemType.equalsIgnoreCase(cfParams.file))
               {
                    vDocs.addAll(getDocuments(folderID , searchKey , true , rootID , false));
                    
               }
               else if (itemType.equalsIgnoreCase(cfParams.folder))
               {
                    vFolders.addAll(getFolders(folderID , searchKey , true , false));
                    
               }
               else
               {
                    vDocs.addAll(getDocuments(folderID , searchKey , true , rootID , false));
                    vFolders.addAll(getFolders(folderID , searchKey , true , false));
               }
               Element eltFiles = new Element(xmlTags.files);
               Element eltFolders = new Element(xmlTags.folders);
               HashMap<String, Element> hmFields = new HashMap<String, Element>();
               for (CFFolderAttr fld : vFolders)
               {
                    
                    eltFolders.addContent(fld.toESNetJDOM());
               }
               if (vFolders.size() > 0)
               {
                    CFFolderAttr fld = vFolders.get(0);
                    if (fld.getHmFields() != null)
                    {
                         hmFields.putAll(fld.getHmFields());
                    }
               }
               for (CFDocAttr doc : vDocs)
               {
                    eltFiles.addContent(doc.toESNetJDOM());
               }
               if (vDocs.size() > 0)
               {
                    CFDocAttr doc = vDocs.get(0);
                    if (doc.getHmFields() != null)
                    {
                         hmFields.putAll(doc.getHmFields());
                    }
                    
               }
               Element eltChange = new Element(xmlTags.change);
               Element eltFields = new Element(xmlFieldTags.fields);
               Set<String> set = hmFields.keySet();
               Iterator<String> it = set.iterator();
               for (int i = 0; i < set.size(); i++)
               {
                    String key = it.next();
                    Element eltField = hmFields.get(key);
                    eltField.detach();
                    eltFields.addContent(eltField);
                    
               }
               eltChange.addContent(eltFields);
               eltChange.addContent(eltFiles);
               eltChange.addContent(eltFolders);
               addElement(eltChange , xmlTags.hasNext , 0);
               addElement(eltChange , xmlTags.hasPrevious , 0);
               addElement(eltChange , xmlTags.nextPageRequest , 0);
               addElement(eltChange , xmlTags.previousPageRequest , 0);
               addElement(eltChange , xmlTags.nextPageInfo , "");
               addElement(eltChange , xmlTags.totalItemCount , 0);
               
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , "");
               Element eltResult = new Element(xmlTags.result);
               eltResult.addContent(eltChange);
               eltReturnFm.addContent(eltResult);
          }
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * delete all items(folders and documents) under a specific folder <XMP> <ActionResponse> <ActionName>DeleteAllItems</ActionName> <StartTime>2013-11-05T06:59:11</StartTime> <EndTime>2013-11-05T06:59:26</EndTime> <Success>true</Success> <Description>Succès</Description> </ActionResponse> </XMP>
      */
     protected void cmd_deleteallitems()
     {
          try
          {
               Vector<String> vListID = getMandatoryParam(cfParams.listID);
               
               ESAFolders objFolders = new ESAFolders(hdsTools.getHDSService().getHdsDBName());
               Long parentID = Long.valueOf(vListID.firstElement());
               node nParent = objFolders.getNode(parentID , -1 , 1);
               Vector<element> vRecords = nParent.getChildrenElements();
               Vector<node> vFolders = nParent.getChildrenNodes();
               // delete all subfolders
               for (node node : vFolders)
               {
                    objFolders.deleteNode(node.getId());
               }
               // delete subrecords
               for (element element : vRecords)
               {
                    
                    String objURI = ESDB.toURI(element.getDBName() , element.getTBName() , String.valueOf(element.getRcdId()));
                    ESDB objESDB = (ESDB) URISolver.resolve(objURI);
                    ESPRF prfURI = (ESPRF) (URISolver.resolve(element.getPRFURI()));
                    prfProfileHDSAPI prf = new prfProfileHDSAPI("HDS" , prfURI.getPart(ESPRF.PART_PRFCODE));
                    hdsObject obj = new hdsObject(element.getDBName() , objESDB , null , prf);
                    // delete record
                    
                    obj.deleteObject();
               }
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          }
          
          catch (Exception e)
          {
               processError(e);
          }
          
     }
     
     /**
      * run the do input command
      *
      * @throws Exception
      */
     protected void cmd_doinput() throws Exception
     {
          String uploadedFile = getuploadedZipFile(params);
          if (FilenameUtils.getExtension(uploadedFile).equalsIgnoreCase("zip"))
          {
               // get only the temporary file name without the upload path (not
               // send a server path in
               // an url)
               String sUploadPath = this.params.getUploadPath();
               if (uploadedFile.toLowerCase().startsWith(sUploadPath.toLowerCase()))
               {
                    uploadedFile = uploadedFile.substring(sUploadPath.length() + 1);
               }
               else
               {
                    uploadedFile = uploadedFile.replaceAll("\\\\" , "\\\\\\\\");
               }
               boolean usePrf = service.getNsParams().getNSparamForCurrentUser().PrfParam.UsePrf;
               String url = "action=showTemplate&Template=apps/esnet/templates/namespace/doInput.htm&isProcessXML=true&usePrf=" + usePrf
                         + "&zipFile=" + uploadedFile;
               sendOpenWindow("ChooseYourInput" , 800 , 600 , url);
          }
          else
          {
               throw new Exception("Files should be Zipped");
          }
          
     }
     
     /**
      * run the show Template command
      */
     protected void cmd_showtemplate()
     {
          setOk("ok");
     }
     
     /**
      * run the dorecordman command <ActionResponse> <ActionName>uploadfiles</ActionName> <StartTime>2013-11-05T07:00:58</StartTime> <EndTime>2013-11-05T07:01:04</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <Change> <Status>File bugs (2).docx uploaded successfully</Status> </Change> </Result> </ActionResponse>
      *
      * @throws Exception
      */
     protected void cmd_dorecordman() throws Exception
     {
          Vector<File> vFiles = getuploadedFiles(params);
          String extension = "";
          boolean bNoRecordMng = false;
          if (vFiles != null)
          {
               for (File file : vFiles)
               {
                    String fileName = file.getName();
                    extension = FilenameUtils.getExtension(fileName);
                    RecordManager rm = RecordManager.getRecordManager(clsStaticData.dPortalDBName , extension , "RECORDAUTOSET");
                    ESDocParams docParams = new ESDocParams(file);
                    if (rm != null)
                    {
                         ESDocRecordAPI esdocRecord = new ESDocRecordAPI(rm.getDBName() , rm.getDBTable() , file);
                         esdocRecord.attachDoc(docParams);
                    }
                    else
                    {
                         clsStaticData.tra.error("No recordManager was found for the following extension : " + extension);
                         bNoRecordMng = true;
                    }
                    if (bNoRecordMng)
                    {
                         processError("Error uploading file " + file.getName() + " \n\r No recordManager was found for the extension : " + extension);
                    }
                    else
                    {
                         setOk("File " + file.getName() + " uploaded successfully");
                    }
                    
               }
               
          }
     }
     
     /**
      * run the do capture command
      *
      * @throws Exception
      */
     protected void cmd_docapture() throws Exception
     {
          Vector<DefJob> vectJobs = getNSJobs();
          if (vectJobs.size() == 0)
          {
               processError("The server does not contains any jobs for NameSpace!\n\r Please contact your Administrator.");
          }
          else if (vectJobs.size() == 1)
          {
               
               String zipFilepath = "";
               String zipFile = (String) htMetaData.get("ZipFile");
               Boolean isZip = zipFile.equalsIgnoreCase("true");
               if (isZip)
               {
                    zipFilepath = getuploadedZipFile(params);
               }
               else
               {
                    throw new Exception("Files should be Zipped");
               }
               zipFilepath = zipFilepath.replaceAll("\\\\" , "\\\\\\\\");
               startJob(vectJobs.get(0) , zipFilepath);
               setOk("Job Executed Successfully");
               
          }
          else
          {
               // redirect to the list of jobs to choose one
               String zipFilepath = getuploadedZipFile(params);
               zipFilepath = zipFilepath.replaceAll("\\\\" , "\\\\\\\\");
               sendOpenWindow("ChooseYourJob" , 400 , 300 , "action=listJobs&isProcessXML=true&zipFile=" + zipFilepath
                         + "&Template=apps/esnet/templates/namespace/capture/jobList.htm");
               
          }
     }
     
     /**
      * run the get Mapped Metadata command
      *
      * @throws Exception
      */
     protected void cmd_getmappedmetadata() throws Exception
     {
          String dbName = getParamS("DBName" , "");
          String tableName = getParamS("TableName" , "");
          // get only the temporary file name without the upload path (not send a
          // server path in an
          // url)
          String sUploadPath = this.params.getUploadPath();
          String zipFilepath = getParamS("zipFile" , "");
          if (!zipFilepath.toLowerCase().startsWith(sUploadPath.toLowerCase()))
          {
               zipFilepath = sUploadPath + File.separator + zipFilepath;
          }
          
          File[] uploadedFile = getzipFiles(zipFilepath , true , false);
          TableDesc tdesc = new TableDesc(dbName , tableName);
          RecordSetter recordSetter = null;
          Hashtable<String, Object> htFields = null;
          for (File fileobj : uploadedFile)
          {
               recordSetter = RecordSetterFactory.getRecordSetter(tdesc , fileobj);
               recordSetter.init(tdesc);
               if (recordSetter.getHmParams() != null)
               {
                    htFields = new Hashtable<String, Object>();
                    recordSetter.update(htFields);
               }
               
          }
          HashtableParams hsParam = new HashtableParams();
          if (htFields != null)
          {
               Enumeration<String> enumKeys = htFields.keys();
               while (enumKeys.hasMoreElements())
               {
                    String key = enumKeys.nextElement();
                    String value = (String) htFields.get(key);
                    hsParam.put(key , value);
                    
               }
          }
          tdesc.fillFMRoot(params , hsParam , "insert");
          this.isFmProcess = true;
          
     }
     
     /**
      * get system folders(doInput ,doCapture , doRecordMan) <XMP> <ActionResponse> <ActionName>GetSystemFolders</ActionName> <StartTime>2013-11-05T06:45:43</StartTime> <EndTime>2013-11-05T06:45:55</EndTime> <Success>true</Success> <Description /> <Result> <Change> <SystemFolder action="doCapture" name="doCapture" UploadWithZip="true" /> <SystemFolder action="doInput" name="doInput" UploadWithZip="true" /> <SystemFolder action="doRecordMan" name="doRecordMan" UploadWithZip= "false" /> </Change>
      * </Result> </ActionResponse> </XMP>
      *
      * @throws Exception
      */
     protected void cmd_getsystemfolders() throws Exception
     {
          String sReplace = service.getESnetReplaceChar();
          Vector<DropFolder> vectdropFolder = service.getNsParams().getNSparamForUser(CurrentESSession.getUserCode()).EsnetParam.DropFolders;
          Element eltChange = new Element(xmlTags.change);
          for (Iterator<DropFolder> iterator = vectdropFolder.iterator(); iterator.hasNext();)
          {
               DropFolder dropFolder = iterator.next();
               eltChange.addContent(addDropFolder(dropFolder.name , dropFolder.action , sReplace));
               
          }
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , "");
          Element eltResult = new Element(xmlTags.result);
          eltResult.addContent(eltChange);
          eltReturnFm.addContent(eltResult);
     }
     
     protected void cmd_listexists()
     {
          DBUtil hdsdb = null , sysdb = null;
          hdsNode node = null;
          try
          {
               Vector<String> vItemID = getMandatoryParam(cfParams.listID);
               Long nodeID = Long.valueOf(vItemID.firstElement());
               hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
               sysdb = new DBUtil();
               node = new hdsNode(nodeID , sysdb , hdsdb , CurrentESSession.getUserCode());
               Boolean bExists = (node.SystAttr().NodeID() != -1);
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , bExists , "");
          }
          catch (Exception e)
          {
               processError(e);
          }
          finally
          {
               DBUtil.close(hdsdb);
               DBUtil.close(sysdb);
               hdsNode.closeNodeCnx(node);
          }
     }
     
     private void sendOpenWindow(String title, int width, int height, String url)
     {
          Element eltChange = new Element(xmlTags.change);
          addElement(eltChange , xmlTags.status , "redirect");
          if (Template.isCSRFVerify())
          {
               url += "&CSRFId=" + CurrentESSession.getCSRFId();
          }
          addElement(eltChange , xmlTags.Url , url);
          addElement(eltChange , xmlTags.Title , title);
          addElement(eltChange , xmlTags.Width , width);
          addElement(eltChange , xmlTags.Height , height);
          
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , "");
          Element eltResult = new Element(xmlTags.result);
          eltResult.addContent(eltChange);
          eltReturnFm.addContent(eltResult);
          
     }
     
     /**
      * run the list jobs command
      *
      * @throws DTSException
      */
     protected void cmd_listjobs() throws DTSException
     {
          Vector<DefJob> vectJobs = getNSJobs();
          for (Iterator<DefJob> iterator = vectJobs.iterator(); iterator.hasNext();)
          {
               DefJob defJob = iterator.next();
               eltReturnFm.addContent(defJob.toJDOM());
          }
     }
     
     private void setOk(String msg)
     {
          error = "";
          Element eltChange = new Element(xmlTags.change);
          addElement(eltChange , xmlTags.status , msg);
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          Element eltResult = new Element(xmlTags.result);
          eltResult.addContent(eltChange);
          eltReturnFm.addContent(eltResult);
          
     }
     
     /**
      * check in file
      */
     protected void cmd_discardcheckout()
     {
          cmd_checkinfile();
     }
     
     protected void cmd_insertdocument() throws Exception
     {
          String dbname = getParamS("DBName" , "");
          String tablename = getParamS("TableName" , "");
          String sPrfUri = getParamS("PrfURI" , "");
          String xmlFields = "";
          if (hsParam.get("methodName") != null && hsParam.get("methodName").equals("XMLValue"))
          {
               xmlFields = (String) hsParam.get("Data");
          }
          String zipFilepath = getParamS("zipFile" , "");
          // get only the temporary file name without the upload path (not send a
          // server path in an
          // url)
          String sUploadPath = this.params.getUploadPath();
          if (!zipFilepath.toLowerCase().startsWith(sUploadPath.toLowerCase()))
          {
               zipFilepath = sUploadPath + File.separator + zipFilepath;
          }
          boolean checkUnicity = getParamB("checkUnicity" , "false");
          uploadNewDocument(dbname , tablename , sPrfUri , xmlFields , zipFilepath , checkUnicity);
     }
     
     protected void cmd_startjob() throws Exception
     {
          String jobname = getParamS("JobName" , "");
          String ZipFile = getParamS("zipFile" , "");
          startJob(jobname , ZipFile);
          
     }
     
     /**
      * get direct url to browse folder or file or site <XMP> <ActionResponse> <ActionName>GetBrowseUrl</ActionName> <StartTime>2013-11-05T07:02:30</StartTime> <EndTime>2013-11-05T07:02:32</EndTime> <Success>true</Success> <Description>Succès</Description> <Result> <string>http://yha-lap:8080/es/ShowPage?Template=apps/hds/prf/templates/FolderFrameTree.htm& amp;NodeLst=True&amp;UseFM=yes&amp;Manage=yes&amp;ServiceName=HDS&amp;NodeID=32</string> </Result> </ActionResponse> </XMP>
      *
      * @throws Exception
      */
     protected void cmd_getbrowseurl() throws Exception
     {
          
          Vector<String> vItemID = getMandatoryParam(cfParams.ItemID);
          Vector<String> vItemType = getMandatoryParam(cfParams.itemType);
          String itemType = vItemType.firstElement();
          String itemID = vItemID.firstElement();
          String url = clsStaticData.getCoreParamString(clsStaticData.SDPARAM_CORE_CONTEXTURL , "");
          // url to open a document
          if (itemType.equalsIgnoreCase(cfParams.file))
          {
               
               PermalinkAPI perma = new PermalinkAPI(es.cls.core.url.PermalinkEncoderBase64.class.getCanonicalName());
               String permalink = perma.encode(itemID).getPermalink();
               url += "/" + permalink;
          }
          // url to access a folder in hds
          else if (itemType.equalsIgnoreCase(cfParams.folder) || itemType.equalsIgnoreCase(cfParams.list))
          {
               
               url += "/ShowPage?Template=apps/hds/prf/templates/FolderFrameTree.htm&NodeLst=True&UseFM=yes&Manage=yes&ServiceName=HDS&NodeID="
                         + itemID;
               if (Template.isCSRFVerify())
               {
                    url += "&CSRFId=" + CurrentESSession.getCSRFId();
               }
          }
          // url to access site
          else if (itemType.equalsIgnoreCase(cfParams.web))
          {
               url += "/ShowPage?Template=frmMainClassic&UseFM=yes";
               if (Template.isCSRFVerify())
               {
                    url += "&CSRFId=" + CurrentESSession.getCSRFId();
               }
          }
          
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          Element eltResult = new Element(xmlTags.result);
          Element eltString = new Element(xmlTags.string);
          eltString.setText(url);
          eltResult.addContent(eltString);
          eltReturnFm.addContent(eltResult);
          
     }
     
     /**
      * <?xml version="1.0" encoding="utf-8"?> <ActionRequest xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:xsi= "http://www.w3.org/2001/XMLSchema-instance"> <ActionName>RedirectTo</ActionName> <Parameters> <Parameter> <ParameterName>Action</ParameterName> <ParameterValues> <string>EditProperties</string> </ParameterValues> </Parameter> <Parameter> <ParameterName>Parameters</ParameterName> <ParameterValues>
      * <string>ListId:8cafde7d-3f9a-4399-9e20-2a200bc8dc76;ItemId:27644ad6-a4a5-48e0-9062-5549d e22cf1d;ParentFolder:Shared Documents;ContentTypeId:0x010100C3CE4D503F054646898013D877C5C8D4;MultipleUpload :False</string> </ParameterValues> </Parameter> </Parameters> </ActionRequest>
      * 
      * Outgoing Format <?xml version="1.0" encoding="utf-8"?> <ActionResponse xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:xsi= "http://www.w3.org/2001/XMLSchema-instance"> <ActionName>RedirectTo</ActionName> <StartTime>2014-01-29T14:01:23.6357561Z</StartTime> <EndTime>2014-01-29T14:01:23.6513853Z</EndTime> <Success>true</Success> <Result> <string>http://vmfly6/_layouts/15/EverSuite.SharePoint2013/FormManagement/GenericForm.aspx?
      * ESMode=2&amp;List=8cafde7d-3f9a-4399-9e20-2a200bc8dc76&amp;ID=16&amp;RootFolder=Shared Documents &amp;ContentTypeId=0x010100C3CE4D503F054646898013D877C5C8D4&amp;IsDlg=1&amp;Web=0e9697 ad-c973-4d54-b5cf-3d0c7bfe73ef</string> </Result> </ActionResponse>
      * 
      * @throws Exception
      */
     protected void cmd_redirectto() throws Exception
     {
          Vector<String> vParams = getMandatoryParam(cfParams.Parameters);
          String[] sParams = vParams.firstElement().split(";");
          String sURL = clsStaticData.getCoreParamString(clsStaticData.SDPARAM_CORE_CONTEXTURL , "") + "/";
          Url url = null;
          Hashtable<String, String> htParams = new Hashtable<String, String>();
          for (String param : sParams)
          {
               String[] sValues = param.split("=");
               htParams.put(sValues[0].toLowerCase() , sValues[1]);
               
          }
          String urlType = htParams.get("type");
          if (urlType.equalsIgnoreCase("editproperties"))
          {
               ESPRF prf = (ESPRF) URISolver.resolve(htParams.get("mid"));
               prfProfileAPI prfapi = new prfProfileAPI(prf);
               String context = "R.UPDATE_TLB.ADDON=ShowPage?Template=${sd.hdsPrfPath}/templates/addons/addon_tlb.htm;R.ProfileURI=" + prf.toString()
                         + ";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.Target=ObjShow";
               String dbname = prfapi.profile().getProfileDBName();
               String view = prfapi.profile().getProfileDBTable();
               String Code = prf.getPart(ESPRF.PART_PRFLISTID);
               url = new Url("cf-MetadataEdit");
               url.setParameter("Code" , Code);
               url.setParameter("DBName" , dbname);
               url.setParameter("TableName" , view);
               url.setParameter("ContextParams" , context);
               url.setParameter("AllowDisplayDoc" , "false");
               url.setParameter("isProcessXML" , "true");
               
               sURL = sURL + url.toString();
               if (Template.isCSRFVerify())
               {
                    sURL += "&CSRFId=" + CurrentESSession.getCSRFId();
               }
          }
          else if (urlType.equalsIgnoreCase("upload"))
          {
               Vector<String> vMappingsCollection = getMandatoryParam(cfParams.mappingsCollection);
               String mappingsCollection = vMappingsCollection.firstElement();
               String mid = htParams.get("mid");
               String parentURI = htParams.get("parentfolder");
               HDS parentHDS = null;
               if (!parentURI.equals(""))
               {
                    parentHDS = (HDS) URISolver.resolve(parentURI);
               }
               long lNodeId = Long.valueOf(parentHDS.getPart(HDS.PART_CODE));
               String defprfuri = getDefaultDocumentTypeForANode(lNodeId);
               url = new Url("cf-ShowDropHds");
               url.setParameter("parentID" , lNodeId);
               url.setParameter("zipFile" , "");
               url.setParameter("defaultPRF" , defprfuri);
               url.setParameter("recordURI" , mid);
               url.setParameter("isProcessXML" , "true");
               url.setUrlValue(url.toString() + "&mappingsCollection=" + mappingsCollection.replace("&" , "[u0026]"));
               sURL = sURL + url.toString();
               if (Template.isCSRFVerify())
               {
                    sURL += "&CSRFId=" + CurrentESSession.getCSRFId();
               }
               
          }
          else if (urlType.equalsIgnoreCase("viewproperties"))
          {
               ESPRF prf = (ESPRF) URISolver.resolve(htParams.get("mid"));
               prfProfileAPI prfapi = new prfProfileAPI(prf);
               String context = "R.VIEW_TLB.ADDON=ShowPage?Template=apps/esnet/templates/addons/addon_hideRecordTlb.htm;R.ProfileURI="
                         + prf.toString() + ";R.ProfileContext=HDS,Tree;R.SERVICENAME=HDS;R.Target=ObjShow";
               String dbname = prfapi.profile().getProfileDBName();
               String view = prfapi.profile().getProfileDBTable();
               String Code = prf.getPart(ESPRF.PART_PRFLISTID);
               url = new Url("cf-MetadataView");
               url.setParameter("Code" , Code);
               url.setParameter("DBName" , dbname);
               url.setParameter("TableName" , view);
               url.setParameter("ContextParams" , context);
               url.setParameter("AllowDisplayDoc" , "false");
               url.setParameter("isProcessXML" , "true");
               
               sURL = sURL + url.toString();
               if (Template.isCSRFVerify())
               {
                    sURL += "&CSRFId=" + CurrentESSession.getCSRFId();
               }
          }
          eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , true , cfParams.success);
          Element eltResult = new Element(xmlTags.result);
          Element eltRedirectParams = new Element(xmlTags.redirectParams);
          Element eltUrl = new Element(xmlTags.Url.toUpperCase());
          eltUrl.setText(sURL);
          Element eltSessionId = new Element(xmlTags.JSessionID);
          eltSessionId.setText(CurrentESSession.getEncryptedId());
          eltRedirectParams.addContent(eltUrl);
          eltRedirectParams.addContent(eltSessionId);
          eltResult.addContent(eltRedirectParams);
          eltReturnFm.addContent(eltResult);
          
     }
     
     protected void cmd_updaterecord() throws Exception
     {
          String snewPrf = getParamS("PrfURI" , "");
          String xmlFields = "";
          if (hsParam.get("methodName") != null && hsParam.get("methodName").equals("XMLValue"))
          {
               xmlFields = (String) hsParam.get("Data");
          }
          String parentId = getParamS("id" , "");
          String recordURI = getParamS("recordURI" , "");
          boolean checkUnicity = getParamB("checkUnicity" , "false");
          
          String[] sRecordURIS = recordURI.split(",");
          for (String uri : sRecordURIS)
          {
               ESPRF oldPrfURI = (ESPRF) URISolver.resolve(uri);
               ESPRF newPrefURI = (ESPRF) URISolver.resolve(snewPrf);
               long lBegin = System.currentTimeMillis();
               prfProfileAPI oldprf = new prfProfileAPI(oldPrfURI);
               prfProfileAPI newPrf = new prfProfileAPI(newPrefURI);
               this.isProcessXML = true;
               TableDesc tdesc = null;
               if (oldPrfURI.getPart(ESPRF.PART_PRFCODE).equalsIgnoreCase(newPrefURI.getPart(ESPRF.PART_PRFCODE)))
               {
                    // update record
                    tdesc = new TableDesc(oldprf.profile().getProfileDBName() , oldprf.profile().getProfileDBTable());
                    String context = "HDS,esnetTree";
                    Hashtable<String, Object> htmetadata = getMetadataFromXml(xmlFields , tdesc , true);
                    htmetadata.put("#ukvalue#" , oldPrfURI.getPart(ESPRF.PART_PRFLISTID));
                    ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
                    ModifyFcts modify = new ModifyFcts(arrerr);
                    Vector<Hashtable<String, Object>> vRecord = new Vector<Hashtable<String, Object>>();
                    vRecord.add(htmetadata);
                    String recordkey = null;
                    try
                    {
                         
                         recordkey = modify.modifyOneTable(oldprf , context , oldprf.profile().getProfileDBName() , oldprf.profile()
                                   .getProfileDBTable() , true , "" , vRecord , checkUnicity)[1];
                         
                         modify.commitDBUtilPool();
                         
                         long lEnd = System.currentTimeMillis();
                         modify.doJobOnCommit(lEnd - lBegin);
                         
                    }
                    catch (Exception e)
                    {
                         modify.rollBackDBUtilPool();
                         throw e;
                    }
                    finally
                    {
                         if (modify != null)
                         {
                              try
                              {
                                   modify.close();
                              }
                              catch (Exception e)
                              {
                                   e.printStackTrace();
                              }
                         }
                    }
                    if (recordkey == null)
                    {
                         throw new Exception("record was not inserted");
                    }
                    
               }
               else
               {
                    tdesc = new TableDesc(newPrf.profile().getProfileDBName() , newPrf.profile().getProfileDBTable());
                    Long lParentId = Long.valueOf(parentId);
                    
                    ESDocAPI docs[] = ESDocAPI.fromRecord(oldPrfURI.getPart(ESPRF.PART_PRFDBNAME) , oldprf.profile().getProfileDBTable() ,
                              oldPrfURI.getPart(ESPRF.PART_PRFLISTID) , ESDocAPI.RIGHT_VIEW);
                    for (ESDocAPI esDocAPI : docs)
                    {
                         
                         Hashtable<String, Object> htmetadata = getMetadataFromXml(xmlFields , tdesc , false);
                         
                         GETDOCS docURI = (GETDOCS) URISolver.resolve(esDocAPI.getFileName(ESDoc.FILENAMETYPE_GETDOCS));
                         // change document's record
                         changeDocumentRecord(newPrefURI , esDocAPI.getDocName() , lParentId , htmetadata , docURI , false);
                    }
                    
                    // delete old record
                    prfProfileHDSAPI prfHDS = new prfProfileHDSAPI(serviceList.STR_HDS , oldPrfURI.getPart(ESPRF.PART_PRFCODE));
                    String objURI = ESDB.toURI(oldprf.profile().getProfileDBName() , oldprf.profile().getProfileDBTable() ,
                              oldPrfURI.getPart(ESPRF.PART_PRFLISTID));
                    ESDB objESDB = (ESDB) URISolver.resolve(objURI);
                    hdsObject obj = new hdsObject(oldprf.profile().getProfileDBName() , objESDB , null , prfHDS);
                    obj.deleteObject();
                    
               }
               
          }
          
     }
     
     protected void cmd_checkitemexistsbyid()
     {
          DBUtil hdsdb = null , sysdb = null;
          hdsNode node = null;
          
          try
          {
               Vector<String> vItemID = getMandatoryParam(cfParams.ItemID);
               
               String itemID = vItemID.firstElement();
               
               boolean bExists = false;
               ESURI uri = URISolver.resolve(itemID);
               if (uri instanceof GETDOCS)
               {
                    // case document
                    ESDocAPI doc = new ESDocAPI(itemID);
                    bExists = doc.getDoc().exists();
                    
               }
               else if (MiscTool.isInteger(itemID))
               {
                    // case folder
                    hdsdb = new DBUtil(hdsTools.getHDSService().getHdsDBName());
                    sysdb = new DBUtil();
                    node = new hdsNode(Long.valueOf(itemID) , sysdb , hdsdb , CurrentESSession.getUserCode());
                    bExists = (node.SystAttr().NodeID() != -1);
                    
               }
               eltReturnFm = responseToJDOM(sCmd , formatUTC(beginDate) , bExists , "");
          }
          catch (Exception e)
          {
               
               processError(e);
          }
          
     }
     
     /**
      * get mapped fields mapping done client side
      * 
      * @throws Exception
      */
     protected void cmd_getmappedfields() throws Exception
     {
          String dbName = getParamS("DBName" , "");
          String tableName = getParamS("TableName" , "");
          String mappingsCollection = getParamS("mappingsCollection" , "");
          TableDesc tdesc = new TableDesc(dbName , tableName);
          HashtableParams hsParam = new HashtableParams();
          if (mappingsCollection != null && !mappingsCollection.isEmpty())
          {
               clsJDOM mappingsJdom = new clsJDOM(mappingsCollection.replace("&" , "[u0026]"));
               Element eltMappingsCollection = mappingsJdom.getRootElement();
               Iterator<Element> itContentTypes = eltMappingsCollection.getChildren().iterator();
               while (itContentTypes.hasNext())
               {
                    Element eltContentType = itContentTypes.next();
                    String contentTypeID = eltContentType.getChildText("Id");
                    prfProfileAPI prfapi = new prfProfileAPI(Long.valueOf(contentTypeID));
                    if (prfapi.prfDBName().equalsIgnoreCase(dbName) && prfapi.profile().getProfileDBTable().equalsIgnoreCase(tableName))
                    {
                         Iterator<Element> itMappings = eltContentType.getChildren("mappingValue").iterator();
                         while (itMappings.hasNext())
                         {
                              Element eltMapping = itMappings.next();
                              String fieldID = eltMapping.getChildText(xmlTags.fieldID);
                              String[] sFields = fieldID.split("\\.");
                              String fieldId = sFields[2];
                              String Control = tdesc.getFieldProp(fieldId , "control");
                              String fieldValue = eltMapping.getChildText(xmlTags.value).replace("[u0026]" , "&");
                              if (Control != null && Control.toLowerCase().startsWith("date") && !fieldValue.equals(""))
                              {
                                   Long ticks = Long.parseLong(fieldValue);
                                   Date d = getDateFromTicks(ticks);
                                   fieldValue = tdesc.getVisibleDateFormat(fieldId).format(d);
                              }
                              
                              hsParam.put(fieldId , decodeUTF8(fieldValue));
                         }
                         
                    }
               }
          }
          tdesc.fillFMRoot(params , hsParam , "insert");
          this.isFmProcess = true;
     }
     
     /**
      * return fields in a hashtable
      *
      * @param prf
      * @return Hashtable<String, Object> containing <Fieldname,Fieldvalue>
      * @throws Exception
      */
     @Override
     public Hashtable<String, Object> getFields(prfProfileAPI prf) throws Exception
     {
          Hashtable<String, Object> fields = new Hashtable<String, Object>();
          TableDesc tdesc = new TableDesc(prf.profile().getProfileDBName() , prf.profile().getProfileDBTable());
          Hashtable<String, Hashtable<String, String>> newTablefields = tdesc.getFields();
          String ukField = tdesc.getUKField();
          Iterator<String> sentFields = htMetaData.keySet().iterator();
          // adding common fields values
          while (sentFields.hasNext())
          {
               String sentField = sentFields.next();
               if (newTablefields.containsKey(sentField) && !sentField.equalsIgnoreCase(ukField))
               {
                    String fieldValue = (String) htMetaData.get(sentField.toUpperCase());
                    if (fieldValue != null)
                    {
                         fields.put(sentField , fieldValue);
                    }
               }
          }
          
          return fields;
     }
}
