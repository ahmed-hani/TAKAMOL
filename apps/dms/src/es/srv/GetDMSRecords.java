package es.srv;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.JDOMException;

import com.ibm.icu.text.SimpleDateFormat;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsDflt;
import es.cls.control.ControlFactory;
import es.cls.control.ControlGeneric;
import es.cls.control.impl.ControlEncryption;
import es.cls.core.CoreService;
import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.Mode;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.Filter;
import es.cls.core.db.KeysSplitter;
import es.cls.core.db.Links;
import es.cls.core.db.LockManager;
import es.cls.core.db.RecordSigner;
import es.cls.core.db.RecordSigner.VerifyState;
import es.cls.core.db.Restriction;
import es.cls.core.db.Restriction.Criteria;
import es.cls.core.db.Restriction.FilterRestriction;
import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;
import es.cls.core.db.details.DetailsManager;
import es.cls.core.db.details.DetailsManager.Details;
import es.cls.core.db.rs.CachedResultSet;
import es.cls.core.db.rs.ESResultSet;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.security.Policy;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.UserAPI;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.StringUtil;
import es.cls.core.tools.xml.XMLUtil;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.core.tools.xml.clsXmlDesc;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeViewObject;
import es.cls.dms.dbo.DmsViewFieldsDBObject;
import es.cls.dms.dbo.NodePropertiesDBObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocAPIManager;
import es.cls.doc.ESDocRecordAPI;
import es.cls.doc.RevisionDataSetManagerImpl.CSDOCS;
import es.cls.hds.hdsTools;
import es.cls.license.LicenseSameUserException;
import es.cls.portal.publish.clsDocReport;
import es.cls.prf.prfObject;
import es.cls.prf.prfObjectManager;
import es.cls.prf.prfProfileAPI;
import es.cls.prf.prfTools;
import es.cls.ras.URIAnnotations;
import es.cls.rps.RPSManager;
import es.cls.rps.rule.Authority;
import es.cls.rps.rule.LevelsAuthorities;
import es.cls.rps.rule.Rule;
import es.cls.rps.store.RuleAttribute;
import es.cls.services.IHMService;
import es.cls.uri.ESURI;
import es.cls.uri.ESURIException;
import es.cls.uri.ESURILinks;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.srv.core.ESServlet;
import es.srv.core.db.GetRecords.Sorts.Sort;
import freemarker.template.SimpleHash;
import freemarker.template.SimpleSequence;
import freemarker.template.TemplateModel;

/**
 * <br/>
 * $Revision: 1.11 $ <br/>
 * $Date: 2018/02/23 11:32:48 $
 */
public class GetDMSRecords extends ESServlet
{
     private static final String APPLY_SQL_FILTER     = "ApplySQLFilter";
     /**
     *
     */
     
     private static final long   serialVersionUID     = 1L;
     
     // Parameters expected to be found for the occurences counting
     private static final String OCC_DBNAME           = "OccDBName";
     
     private static final String OCC_TABLENAME        = "OccTableName";
     
     private static final String OCC_FIELDNAME        = "OccFieldName";
     
     private static final String TAG_XSLFO            = "XSLFO";
     
     private static final String TAG_XMLSTRING        = "XmlString";
     
     private static final String TAG_DBNAME           = "DBName";
     
     private static final String TAG_TABLENAME        = "TableName";
     
     private static final String TAG_FIELDLIST        = "FieldList";
     
     private static final String TAG_FALSE            = "false";
     
     private static final String TAG_AUTOORDERBY      = "AutoOrderBy";
     
     private static final String TAG_SORTTYPE         = "SortType";
     
     private static final String TAG_PROFILEURI       = "ProfileURI";
     
     private static final String TAG_TDESC            = "tdesc";
     
     private static final String TAG_NUMERIC          = "Numeric";
     
     private static final String TAG_SPLIT            = " *, *";
     
     private static final String TAG_ORDERBY          = " Order By ";
     
     private static final String TAG_DBDATA           = "dbData";
     
     private static final String TAG_RECCOUNT         = "RecCount";
     
     private static final String TAG_INTMAXROWS       = "intMaxRows";
     
     private static final String TAG_RECORDDEFVERSION = "RecordDefVersion";
     
     private static final String TAG_QUERY            = "query";
     
     private static final String TAG_UPDATE           = "update";
     
     private static final String TAG_FIELDDESC_TYPE   = "FieldDescType";
     
     private static final String TAG_FIELDDESC        = "FieldDesc";
     
     private static final String TAG_CHECKED          = "checked";
     
     private static final String TAG_CONTROL          = "control";
     
     private static final String TAG_XMLEDIT          = "XMLEdit";
     
     private static final String TAG_VALUE            = "value";
     
     private static final String TAG_CSUKFIELD        = "CSUKFIELD";
     
     private static final String TAG_USERCODE         = "usercode";
     
     private static final String TAG_FIELDDESC2       = "FieldDesc2";
     
     private static final String TAG_REALVALUE        = "RealValue";
     
     private static final String TAG_VISIBLEVALUE     = "VisibleValue";
     
     private static final String TAG_LABEL            = "label";
     
     private String              query                = StringUtils.EMPTY;
     
     public GetDMSRecords()
     {
     }
     
     public GetDMSRecords(String query)
     {
          this.query = query;
     }
     
     /**
      * Process the HTTP Post request.
      *
      * @param request
      *             The http request object
      * @param response
      *             The http response object
      * @exception ServletException
      *                 An Exception object
      * @exception IOException
      *                 An Exception object
      */
     public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException
     {
          HashtableParams ht = new HashtableParams();
          clsParams params = null;
          // msg.setRespObj(response);
          
          // since 6.0.19 Tomcat servlet set 'Accept-range' to 'bytes'. this allow
          // acrobat Reader to query servlet for partial content ( DPF g�n�rated
          // via XSL-FO).
          // getRecord doesn't support partial content protocol.
          response.setHeader("Accept-range" , "");
          
          try
          {
               params = new clsParams(request , response , getServletContext());
               if (params.checkTemplate() && params.initParams() && params.checkParams())
               {
                    // ApplySQLFilter value is override if it exists in URL
                    // parameters
                    params.setRequestParam(APPLY_SQL_FILTER , "");
                    StringBuffer resXml = new StringBuffer(8192);
                    Vector<HashtableParams> vctParams = params.getVector();
                    for (int i = 0; i < vctParams.size(); i++)
                    {
                         HashtableParams hsParam = vctParams.elementAt(i);
                         doOneParamBlock(params , request , hsParam , i , resXml);
                         ht = hsParam;
                    }
                    /*
                     * if (ht.containsKey(TAG_XMLSTRING)) { String strFormType = params.getFormType(); if (strFormType.equalsIgnoreCase("XSL") || strFormType.equalsIgnoreCase("XML") || strFormType.equals(TAG_XSLFO) || getAParam(ht, "xml", "no").equalsIgnoreCase("yes")) { String strXml = ht.get(TAG_XMLSTRING).toString(); SimpleHash shRoot = params.getFMRoot(); String strHtm = params.getTmplText(); if (strFormType.equalsIgnoreCase("XML")) { params.setResponseContentType(); PrintWriter out =
                     * params.getPrintWriter(); out.println(strXml); } else if (strFormType.equalsIgnoreCase("XSL")) { PrintWriter out = params.getPrintWriter(); new XMLUtil().Transform(strXml, strHtm, out); } else if (strFormType.equalsIgnoreCase(TAG_XSLFO)) { String strFO = new XMLUtil().transform(strXml, strHtm); renderFO(new InputSource(new StringReader(strFO)), params); } else if (strFormType.equalsIgnoreCase("FM")) { xmlToFreeMarker(strXml, "results", shRoot); } } }
                     */
                    // if FreeMarker, process the template.
                    String strFormType = params.getFormType();
                    if (strFormType.equalsIgnoreCase("XSL") || strFormType.equalsIgnoreCase("XML") || strFormType.equals(TAG_XSLFO)
                              || ht.containsKey(TAG_XMLSTRING))
                    {
                         StringBuffer completeXml = new StringBuffer(8192);
                         if (ht.containsKey(TAG_XMLSTRING))
                         {
                              completeXml.append(ht.getString(TAG_XMLSTRING));
                         }
                         else
                         {
                              if (params.getCharSet().equals(""))
                              {
                                   completeXml.append("<?xml version=\"1.0\" encoding=\"" + clsStaticData.getDefaultEncoding() + "\"?>" + "\n");
                              }
                              else
                              {
                                   completeXml.append("<?xml version=\"1.0\" encoding=\"" + params.getCharSet() + "\"?>" + "\n");
                              }
                              if (vctParams.size() > 1)
                              {
                                   completeXml.append("<root>" + "\n");
                                   completeXml.append(resXml.toString());
                                   completeXml.append("</root>" + "\n");
                              }
                              else
                              {
                                   completeXml.append(resXml.toString());
                              }
                         }
                         String strHtm = params.getTmplText();
                         if (strFormType.equalsIgnoreCase("XML"))
                         {
                              params.setContentType("UTF-8");
                              PrintWriter out = params.getPrintWriter();
                              String ret = completeXml.toString();
                              out.println(ret);
                         }
                         else if (strFormType.equalsIgnoreCase("XSL"))
                         {
                              PrintWriter out = params.getPrintWriter();
                              new XMLUtil().transform(completeXml.toString() , strHtm , out);
                         }
                         else if (strFormType.equalsIgnoreCase(TAG_XSLFO))
                         {
                              renderFO(completeXml.toString() , strHtm , params);
                         }
                         else if (strFormType.equalsIgnoreCase("FM"))
                         {
                              SimpleHash shRoot = params.getFMRoot();
                              xmlToFreeMarker(completeXml.toString() , "results" , shRoot);
                         }
                    }
                    else if (strFormType.equalsIgnoreCase("FM"))
                    {
                         // if FreeMarker, process the template.
                         fmProcess(params);
                    }
               }
          }
          catch (RuntimeException r)
          {
               Throwable e = r.getCause();
               if (!(e instanceof LicenseSameUserException))
               {
                    if (e instanceof ESException)
                    {
                         showMessage(params , ((ESException) e).getMsgCode() , ((ESException) e).getMsgArgs());
                    }
                    else if (e instanceof Exception)
                    {
                         showMessage(params , (Exception) e);
                    }
               }
          }
          catch (ESException e)
          {
               showMessage(params , e.getMsgCode() , e.getMsgArgs());
               clsStaticData.tra.error(e.getMessage() , e);
          }
          catch (Exception e)
          {
               showMessage(params , e);
          }
          finally
          {
               if (params != null)
               {
                    params.close();
               }
          }
     }
     
     /*
      * protected void doOneParamBlock(clsParams params, HttpServletRequest request, Hashtable hsParam, int intParamNbr) throws Exception { // check if it must process or not if (params.getAParam(hsParam, "DoEmptyCommand", "yes").equalsIgnoreCase("no")) return; if (getAParam(hsParam, TAG_TABLENAME, "").equals("") && getAParam(hsParam, "ViewName", "").equals("")) return; hsParam.put("ReqObj", request); hsParam.put("RespObj", params.getRespObj()); hsParam.put("ServletContext",
      * getServletContext()); // Build the sql command hsParam.put("FMRoot", params.getFMRoot()); SqlBuilder bld = new SqlBuilder(); bld.setParams(hsParam); bld.execute(); // execute the sql command and prepare the output String strXmlMode = params.getAParam(hsParam, "xml", "no"); hsParam.put("xml", strXmlMode); String strFormType = params.getFormType(); if (strFormType.equalsIgnoreCase("XSL") || strFormType.equalsIgnoreCase("XML") || strFormType.equals(TAG_XSLFO)) { strXmlMode = "yes";
      * hsParam.put("xml", "yes"); } if (strFormType.equalsIgnoreCase("FM") && strXmlMode.equals("yes")) { hsParam.put("XmlToFM", "yes"); } SqlResults res = new SqlResults(); res.setParams(hsParam); res.execute(); String strXml = params.getAParam(hsParam, TAG_XMLSTRING, ""); if (strXmlMode.equalsIgnoreCase("yes") && !strXml.equals("")) { SimpleHash shRoot = params.getFMRoot(); if (shRoot != null) { String strRS = params.getAParam(hsParam, "rs", "results"); SAXBuilder builder = new SAXBuilder();
      * strXml = strXml.replace('\u0000', " ".charAt(0)); Document doc = builder.build(new StringReader(strXml)); TemplateModel model = new freemarker.ext.jdom.NodeListModel(doc); shRoot.put(strRS, model); } } }
      */
     
     public void doOneParamBlock(clsParams params, HttpServletRequest request, HashtableParams hsParam, int intParamNbr, StringBuffer strXml)
               throws Exception
     {
          long lBeginDoOneParamBlock = System.currentTimeMillis();
          
          // default attributes values
          int intMaxRows = 100;
          int currentPage = 1;
          boolean doBasicPaging = true;
          int maxRows = 100;
          int intAbs = 0;
          
          ResultSet rs = null; // The standard resultset to search into the
                               // database
          CachedResultSet cachedRs = null; // The cached rs to populate with
                                           // multiple standard rs
          ResultSet useRs = null; // The rs used, either a Standard rs, either the
                                  // cached rs (do not
                                  // close it) prepare params
          String strDBName = getAParam(hsParam , TAG_DBNAME , clsStaticData.dPortalDBName);
	      if(hsParam.containsKey("param1"))   {
	    	 // TAG_PARAM5 = TAG_DBNAME;
	    	  strDBName = getAParam(hsParam , "param1" , clsStaticData.dPortalDBName);
	      }
          if (strDBName.startsWith("${") || strDBName.equals(""))
          {
               strDBName = clsStaticData.dPortalDBName;
          }
          String strTableName = getAParam(hsParam , TAG_TABLENAME , "");
          String strViewName = getAParam(hsParam , "ViewName" , "");
          if (strTableName.equals(""))
          {
               strTableName = strViewName;
          }
          if (strTableName.equals(""))
               return;
          String filterName = strDBName + "_" + strTableName + "_keys";
          String filterName2 = strDBName + "_" + strTableName + "_keys2";
          String strRS = getAParam(hsParam , "rs" , "");
          String strFieldList = getAParam(hsParam , TAG_FIELDLIST , "min");
          Mode mode = getEnumParam(hsParam , "Mode" , Mode.QUERY , Mode.class);
          String strVersion = getAParam(hsParam , "RVersion" , "");
          String strKeys = getAParam(hsParam , "Keys" , "");
          
          String strAction = getRequestParam(request , "Action" , "");
          boolean distinct = getBooleanParam(hsParam , "Distinct" , false);
          if (!strAction.equalsIgnoreCase("this") && !strAction.equalsIgnoreCase("previous") && !strAction.equalsIgnoreCase("next"))
               CurrentESSession.setAttribute(filterName , "");
          if (strKeys.equals(""))
               strKeys = params.getSessionValue(filterName , "");
          if (/* null != sess && */strKeys.equals(""))
          {
               strKeys = (String) (CurrentESSession.getAttribute(filterName2));
               if (null == strKeys)
               {
                    strKeys = "";
               }
          }
          
          CurrentESSession.removeAttribute(filterName2);
          TableDesc tdesc = new TableDesc(strDBName , strTableName);
          
          // pagination : calculate absolute position
          if (!strAction.equals("") && intParamNbr == 0)
          {
               Integer intPos = new Integer(0);
               if (strAction.equalsIgnoreCase("next"))
               {
                    intPos = new Integer(getRequestParam(request , "LastRec" , "1"));
               }
               else if (strAction.equalsIgnoreCase("previous"))
               {
                    intPos = new Integer(getRequestParam(request , "FirstRec" , "0"));
                    if (intMaxRows > intPos.intValue())
                    {
                         intPos = new Integer(0);
                    }
                    else
                    {
                         intPos = new Integer(intPos.intValue() - intMaxRows);
                    }
               }
               else if (strAction.equalsIgnoreCase("this"))
               {
                    intPos = new Integer(getRequestParam(request , "FirstRec" , "0"));
               }
               intAbs = intPos.intValue();
               if (strAction.equalsIgnoreCase("next"))
               {
                    intAbs--;
               }
               
          }
          
          if (tdesc.getRecordsPaging().equals("no"))
          {
               doBasicPaging = false;
          }
          

          
          if (tdesc != null)
          {
               maxRows = tdesc.getQueryMaxRows();
          }
          String strMaxRows = getAParam(hsParam , "MaxRows" , "");
          if (!strMaxRows.equals("") && !strMaxRows.equalsIgnoreCase("${MaxRows}"))
          {
               maxRows = new Integer(strMaxRows).intValue();
          }
          
          if (getAParam(hsParam , "PageToDisplay" , null) == null)
          {
               
               currentPage = ((int) Math.ceil(intAbs / maxRows)) + 1;
               
               // reset basic paging to true, prevent against broken pagination
               doBasicPaging = true;
               
          }
          else
          {
               
               currentPage = new Integer(getAParam(hsParam , "PageToDisplay" , "1"));
          }
          
          if(getAParam(hsParam , "doBasicPaging" , "true").equalsIgnoreCase("false"))
          {
        	  doBasicPaging = false;
          }          
          
          hsParam.put(TAG_INTMAXROWS , new Integer(maxRows));
          
          // when a set of keys is passed to GetRecords for example by FTSearch
          // and is asked to maintain this keys list order
          boolean keepKeysOrder = Boolean.valueOf(getAParam(hsParam , "KeepKeysOrder" , TAG_FALSE)).booleanValue();
          String keysSort = getAParam(hsParam , "KeysSort" , "");
          
          String strScores = (String) CurrentESSession.getAttribute("scores");
          CurrentESSession.removeAttribute("scores");
          boolean scored = (strScores != null && strScores.length() > 0);
          if (scored || keepKeysOrder)
          {
               strKeys = (String) CurrentESSession.getAttribute("keys");
               CurrentESSession.removeAttribute("keys");
          }
          
          String strCommand = getAParam(hsParam , "command" , "");
          if (query.isEmpty())
          {
               strCommand = getAParam(hsParam , "command" , "");
               
          }
          else
          {
               strCommand = query;
          }
          String sDoEmptyCommand = params.getDoEmptyCommand();
          String strWhere = getAParam(hsParam , "Where" , "");
          String strOrder = getAParam(hsParam , "OrderBy" , "");
          
          String strURLDBName;
          String strURLTableName;
          
          strURLDBName = params.getRequestParam(TAG_DBNAME , "");
          strURLTableName = params.getRequestParam(TAG_TABLENAME , "");
          
          // Le parametre OrderBy passe sur l'URL ne peut s'appliquer qu'a la
          // table (et base) cite dans l'URL
          // sinon on applique le orderby sur d'autre bloc param non concerne par
          // ce tri
          // et on risque alors de trie sur des colonnes d'une autre table dans le
          // cas d'un blox param
          // contenat <OrderBy></OrderBy>
          if (strURLDBName.length() > 0 && strURLDBName.compareTo(strDBName) == 0 && strURLTableName.length() > 0
                    && strURLTableName.compareTo(strTableName) == 0 && strOrder.length() == 0)
          {
               strOrder = params.getRequestParam("OrderBy" , "");
          }
          
          String autoOrderBy = getAParam(hsParam , TAG_AUTOORDERBY , "");
          if (autoOrderBy.equals(""))
          {
               autoOrderBy = params.getRequestParam(TAG_AUTOORDERBY , "");
          }
          
          boolean orderByMinFields = (autoOrderBy.equals("")
                    && !clsStaticData.getInstance().getParamValue(TAG_AUTOORDERBY , "").equalsIgnoreCase("no")
                    || autoOrderBy.equalsIgnoreCase("yes"));
          
          String sSortType = getAParam(hsParam , TAG_SORTTYPE , "");
          if (sSortType.length() == 0)
          {
               sSortType = params.getRequestParam(TAG_SORTTYPE , "");
          }
          String strCookie = getAParam(hsParam , "CondCookie" , "");
          String strTFields = getAParam(hsParam , "TransFields" , "");
          prepTransFields(params , strTFields);
          if (strTableName.equals(""))
          {
               strTableName = strRS;
          }
          
          Object objectCriteria = hsParam.get("WhereObjectCriteria");
          Filter filter = new Filter(tdesc);
          if (objectCriteria != null && objectCriteria instanceof Criteria)
          {
               filter.setRootCriteria((Criteria) objectCriteria);
          }
          else
          {
               filter.init(strWhere , false);
          }
          FilterRestriction filterRestrictionWhere = filter.toSQL();
          strWhere = filterRestrictionWhere.getStatement();
          if (strWhere == null)
          {
               // the where clause is null and the list 'lstErrorFiedlsValues' from
               // 'filterRestrictionWhere' contains at least one element
               // => Error : the criteria are not valid
               if (filterRestrictionWhere.getErrorFieldsValues() != null && filterRestrictionWhere.getErrorFieldsValues().size() > 0)
               {
                    Object[] MsgArgs = {
                              "" };
                    String errorMessage = clsMessage.buildMessageString("ErrorFieldsValues" , MsgArgs);
                    throw new Exception(errorMessage);
               }
               
               strWhere = "";
          }
          
          if (strCommand != null && strCommand.length() > 0)
          {
               String sAddUKField = getAParam(hsParam , "addUKField" , String.valueOf(false));
               if (sAddUKField.equals(String.valueOf(true)))
               {
                    strCommand = ESASQL.verifyQuery(strCommand , null , tdesc);
               }
          }
          String cvTableName = tdesc.getCompViewTableName();
          
          if (cvTableName != null && cvTableName.trim().length() > 0 && !mode.equals(Mode.QUERY) && !mode.equals(Mode.SHOW))
          {
               tdesc = new TableDesc(strDBName , cvTableName);
          }
          
          String strCompView = tdesc.getTableName();
          String strPhTable = tdesc.getDBTable();
          
          String sProfileURI = hsParam.getString(TAG_PROFILEURI);
          String sContextPrf = hsParam.getString("ProfileContext");
          prfProfileAPI objProfile = null;
          if (sProfileURI != null && sProfileURI.length() > 0 && !sProfileURI.equals("undefined") && !sProfileURI.equals("null"))
          {
               try
               {
                    ESPRF uriPRf = new ESPRF(sProfileURI);
                    objProfile = new prfProfileAPI(uriPRf);
                    
               }
               catch (Exception e2)
               {
                    clsStaticData.tra.warn(e2.getMessage());// c'est pas une erreure
                                                            // si le profile
                                                            // n'existe pas
               }
          }
          String sVerifProfileURI = (String) hsParam.get("VerifProfileURI");
          if (mode.equals(Mode.SHOW) || mode.equals(Mode.UPDATE))
          {
               if (sVerifProfileURI != null && sVerifProfileURI.equals("yes"))
               {
                    sProfileURI = "";
                    objProfile = prfTools.getProfile(prfTools.getPRFService().getPrfDBName() ,
                              (ESDB) URISolver.resolve(ESDB.toURI(strDBName , strTableName , strKeys)) , objProfile);
                    if (objProfile != null)
                    {
                         sProfileURI = objProfile.toURI().toString();
                    }
                    hsParam.put(TAG_PROFILEURI , sProfileURI);
               }
          }
          
          Sorts sorts = null;
          hsParam.put("CompView" , strCompView);
          hsParam.put(TAG_TDESC , tdesc);
          if (strCommand.equals("") && sDoEmptyCommand.equalsIgnoreCase("yes"))
          {
               String sSQLDistinct = "";
               if (distinct)
               {
                    sSQLDistinct = " Distinct ";
               }
               String sIndicator = params.getRequestParam("Indicator" , "");
               String sFieldList = params.getRequestParam(TAG_FIELDLIST , "");
               Template t = new Template(hsParam);
               sFieldList = t.getTransContent(params.getReqObj() , params.getRespObj() , sFieldList);
               
               if (sIndicator.equals(TAG_FIELDLIST) && !sFieldList.equals(""))
               {
                    strCommand = "select " + sSQLDistinct + sFieldList + " from " + strPhTable;
                    strCommand = strCommand.replace("${CSUKFIELD}" , tdesc.getUKField() + " as CSUKFIELD ");
               }
               else
               {
                    strCommand = "Select " + sSQLDistinct + getFieldList(hsParam , strDBName , strCompView , strFieldList , true) + " From "
                              + strPhTable;
               }
               if (!strWhere.equals(""))
               {
                    strCommand += " Where " + strWhere;
               }
               if (!strOrder.trim().equals(""))
               {
                    sorts = new Sorts(tdesc , strOrder , sSortType);
                    strCommand = sorts.getOrderedCommand(strCommand);
               }
               else if (orderByMinFields && !keepKeysOrder && !scored)
               {
                    // INFORMIX ne peut pas g�rer SELECT DKEY, DKEY as CSUKFIELD
                    // ORDER BY DKEY
                    // IL faut passer SELECT DKEY, DKEY as CSUKFIELD ORDER BY
                    // CSUKFIELD
                    String sOrderByTmp = getFieldList(hsParam , strDBName , strCompView , "min_ordered" , false);
                    sorts = new Sorts(tdesc , sOrderByTmp , Sort.SORT_NONE);
                    strCommand = sorts.getOrderedCommand(strCommand);
               }
               else if (keepKeysOrder && keysSort.length() > 0)
               {
                    sorts = new Sorts(tdesc , keysSort , sSortType);
               }
          }
          
          // If strKeys contains a list of keys, keys_blocks will contain a vector
          // where each
          // element is a sublist of strKeys.
          // A CachedResultSet will be populated with multiple executions of the
          // SQL command
          // built with each block of keys (if more than 1 block).
          List<List<String>> keysBlocks = null;
          StringUtil stru = new StringUtil();
          
          FilterRestriction filterRestrictionKeys = null;
          if (!strKeys.equals("") && !strKeys.startsWith("${") && sDoEmptyCommand.equalsIgnoreCase("yes"))
          {
               
               String strLC = strCommand.toLowerCase();
               int p = strLC.indexOf("where");
               String strCond = " Where ";
               if (p != -1)
               {
                    strCond = " And ";
               }
               // Remove quotes if a numeric field
               String strUKType = tdesc.getFieldProp(tdesc.getUKField().toUpperCase() , "type");
               String strSep = tdesc.getFieldProp(tdesc.getUKField().toUpperCase() , "separ");
               if (strUKType.equalsIgnoreCase(TAG_NUMERIC))
               {
                    strKeys = stru.replace(strKeys , "'" , "");
               }
               else
               {
                    if (strKeys.indexOf("'") == -1)
                    {
                         strKeys = stru.replaceSepInList(strKeys , strSep , "," , "'");
                    }
               }
               
               // The list of keys is perhaps too long. Create a vector containing
               // blocks
               // of 100 keys. Each block will be inserted into the SQL request,
               // one at a time.
               
               String[] keys = strKeys.split(TAG_SPLIT);
               
               List<String> lkeys = Arrays.asList(keys);
               int keysBlocksSize = CoreService.getInstance().getParamIntValue("KeysSplitterSliceSize" , 100);
               int keysBlocksNumber = CoreService.getInstance().getParamIntValue("KeysSplitterSliceNumber" , 10);
               keysBlocks = split(lkeys , keysBlocksNumber * keysBlocksSize);
               
               Filter filterKeys = new Filter(tdesc);
               filterKeys.add(Restriction.in(tdesc.getUKField() , keysBlocks.get(0)));
               filterRestrictionKeys = filterKeys.toSQL();
               strCond += filterRestrictionKeys.getStatement();
               
               // Make a first command with the first block of keys for validation.
               p = strLC.indexOf(" group by");
               if (p == -1)
               {
                    p = strLC.indexOf(" order by");
               }
               if (p == -1)
               {
                    strCommand += strCond;
               }
               else
               {
                    strCommand = strCommand.substring(0 , p) + strCond + strCommand.substring(p);
               }
          }
          
          if (!strKeys.equals("") && !strKeys.startsWith("${"))
          {
               String keys = params.getSessionValue("keys" , "");
               if (!keys.equals(""))
               {
                    CurrentESSession.setAttribute("keys" , "");
                    CurrentESSession.setAttribute(filterName , keys);
               }
          }
          
          if (!strCookie.equals("") && sDoEmptyCommand.equalsIgnoreCase("yes"))
          {
               StringUtil struCookie = new StringUtil(strCookie);
               Vector<String> vctCookieParts = struCookie.split(strCookie , "#");
               if (vctCookieParts.size() > 1)
               {
                    String strCookieName = vctCookieParts.get(1);
                    String strCookieValue = getCookie(request , strCookieName);
                    if (!strCookieValue.equals(""))
                    {
                         String strLC = strCommand.toLowerCase();
                         int p = strLC.indexOf("where");
                         String strCond = " Where ";
                         if (p != -1)
                         {
                              strCond = " And ";
                         }
                         strCond += struCookie.replace(strCookie , "#" + strCookieName + "#" , strCookieValue);
                         p = strLC.indexOf(" group by");
                         if (p == -1)
                         {
                              p = strLC.indexOf(" order by");
                         }
                         if (p == -1)
                         {
                              strCommand += strCond;
                         }
                         else
                         {
                              strCommand = strCommand.substring(0 , p) + strCond + strCommand.substring(p);
                         }
                    }
               }
          }
          if (strCommand.indexOf("${FieldList}") != -1)
          {
               String strTmp = getFieldList(hsParam , strDBName , strTableName , strFieldList , true);
               strCommand = stru.replace(strCommand , "${FieldList}" , strTmp);
          }
          if (strRS.equals(""))
          {
               strRS = strTableName;
          }
          
          boolean applySQLfilter = getBooleanParam(hsParam , APPLY_SQL_FILTER , true);
          if (applySQLfilter)
          {
//        	  remove this one after passing node table in dmsConnectorAction (one content type by nodeId)
//               strCommand = getFilteredCommand(params , strDBName , strCompView , strCommand , objProfile , sContextPrf);
          }
          String strLC = strCommand.toLowerCase();
          if (!strOrder.equals("") && strLC.indexOf("order by ") == -1)
          {
               int p = strLC.indexOf("group by");
               StringBuffer sbf = new StringBuffer(strCommand);
               if (p == -1)
               {
                    sbf.append(TAG_ORDERBY + strOrder + " " + sSortType);
               }
               else
               {
                    sbf.insert(p , TAG_ORDERBY + strOrder + " " + sSortType + " ");
               }
               strCommand = sbf.toString();
          }
          
          clsStaticData.tra.debug("command = " + strCommand);
          hsParam.put("NbrOfParams" , new Integer(params.getVector().size()));
          DBUtil dbData = null;
          try
          {
               // prepare DB connection object
               dbData = new DBUtil(strDBName);
               hsParam.put(TAG_DBDATA , dbData);
               
               // get the ResultSet object, either standard, either a
               // CachedResultSet
               
               dbData.checkQuery(strCommand);
               if (!strCommand.equals(""))
               {
                    List<Field> parameters = getParameters(filterRestrictionWhere , filterRestrictionKeys);
                    if ((keysBlocks != null && keysBlocks.size() > 1) || keepKeysOrder || scored)
                    {
                         
                         // Create a CachedResultSet to remember all the results
                         cachedRs = new CachedResultSet();
                         cachedRs.setDbName(strDBName);
                         cachedRs.setTableName(strTableName);
                         useRs = cachedRs;
                         // Execute the first block of keys already in the command
                         
                         rs = prepareAndExecuteQuery(strCommand , parameters , dbData , currentPage , doBasicPaging , maxRows , strTableName);
                         if (keepKeysOrder)
                         {
                              String[] keys = strKeys.split(TAG_SPLIT);
                              Hashtable<String, Integer> keysRank = new Hashtable<String, Integer>(keys.length);
                              for (int i = 0; i < keys.length; i++)
                              {
                                   keysRank.put(keys[i] , new Integer(i + 1));
                              }
                              cachedRs.setKeysRank(keysRank);
                         }
                         if (scored)
                         {
                              String[] keys = strKeys.split(TAG_SPLIT);
                              String[] scores = strScores.split(TAG_SPLIT);
                              Hashtable<String, Float> keysScore = new Hashtable<String, Float>(keys.length);
                              for (int i = 0; i < keys.length; i++)
                              {
                                   keysScore.put(keys[i] , new Float(scores[i]));
                              }
                              cachedRs.setKeysScore(keysScore);
                         }
                         cachedRs.populate(rs , 1 , 0);
                         DBUtil.closeRS(rs);
                         rs = null;
                         // More than one block of keys exist, must execute several
                         // request Starts at 1
                         if (keysBlocks != null && keysBlocks.size() > 1)
                         {
                              for (int i = 1; i < keysBlocks.size(); i++)
                              {
                                   boolean isLastBlock = (i == keysBlocks.size() - 1);
                                   FilterRestriction previousfilterRestrictionKeys = filterRestrictionKeys;
                                   
                                   Filter filterKeys = new Filter(tdesc);
                                   filterKeys.add(Restriction.in(tdesc.getUKField() , keysBlocks.get(i)));
                                   filterRestrictionKeys = filterKeys.toSQL();
                                   
                                   parameters = getParameters(filterRestrictionWhere , filterRestrictionKeys);
                                   
                                   // Substitute the previous block of keys used, by
                                   // the new one
                                   if (isLastBlock || previousfilterRestrictionKeys.getParameters().isEmpty())
                                   {
                                        strCommand = strCommand.replace(previousfilterRestrictionKeys.getStatement() ,
                                                  filterRestrictionKeys.getStatement());
                                   }
                                   
                                   rs = prepareAndExecuteQuery(strCommand , parameters , dbData , currentPage , doBasicPaging , maxRows ,
                                             strTableName);
                                   cachedRs.populateMore(rs);
                                   DBUtil.closeRS(rs);
                                   rs = null;
                              }
                         }
                         if (keepKeysOrder)
                         {
                              cachedRs.sortByKeysRank();
                         }
                         // get the count command
                         int intRecCount = cachedRs.getRowCount();
                         hsParam.put(TAG_RECCOUNT , new Integer(intRecCount));
                         // The last rs will be closed at the end of this method
                    }
                    else if (strVersion != null && strVersion.length() > 0 && keysBlocks != null && keysBlocks.size() > 0)
                    {
                         // in case of versions
                         useRs = new CachedResultSet(strDBName , strTableName , keysBlocks.get(0).get(0) , strVersion);
                         hsParam.put(TAG_RECCOUNT , new Integer(1));
                    }
                    else
                    {
                         // No list of keys or not more than one block of keys, work
                         // the standard way
                         rs = prepareAndExecuteQuery(strCommand , parameters , dbData , currentPage , doBasicPaging , maxRows , strTableName);
                         
                         useRs = rs;
                         // Record count
                         if (distinct)
                         {
                              try
                              {
                                   int iNbRows;
                                   useRs.last();
                                   iNbRows = useRs.getRow();
                                   hsParam.put(TAG_RECCOUNT , new Integer(iNbRows));
                                   useRs.beforeFirst();
                                   clsStaticData.tra.debug("GetRecordCount by getRow : " + String.valueOf(iNbRows));
                              }
                              catch (Exception e)
                              {
                                   clsStaticData.tra.error(e.getMessage() , e);
                              }
                         }
                         else
                         {
                              // get the count command
                              int intRecCount = getRecCount(strTableName , hsParam , tdesc , strCommand , parameters);
                              hsParam.put(TAG_RECCOUNT , new Integer(intRecCount));
                         }
                    }
               }
               else
               {
                    useRs = null;
               }
               if (useRs == null)
               {
                    return;
               }
               
               // if paging actived and next or previous action, go to the absolute
               // position
               if (doBasicPaging && !strAction.equals("") && intParamNbr == 0)
               {
                    
                    if (intAbs > 0)
                    {
                         useRs.absolute(intAbs);
                         
                    }
                    if (useRs.isLast())
                    {
                         useRs.beforeFirst();
                    }
               }
               
               getVersion(hsParam , dbData , tdesc , strKeys);
               
               String sVerCtrl;
               String strCurrentVersionCtrl;
               String strNewVersionCtrl;
               TemplateModel tmpl;
               
               sVerCtrl = tdesc.getVersionCtrl();
               
               tmpl = params.getFMRoot().get("VersionCtrl");
               if (tmpl != null)
               {
                    strCurrentVersionCtrl = tmpl.toString();
               }
               else
               {
                    strCurrentVersionCtrl = null;
               }
               
               if (sVerCtrl == null || sVerCtrl.equals(""))
               {
                    sVerCtrl = "no";
               }
               if (strCurrentVersionCtrl == null || strCurrentVersionCtrl.equals(""))
               {
                    strCurrentVersionCtrl = "no";
               }
               
               /**
                * Si au moins une des tables cit�es dans les blocs &lt;param&gt; poss�de la gestion de version alors on renvoit VersionCtrl=yes
                */
               if (strCurrentVersionCtrl.indexOf("no") != -1 && sVerCtrl.indexOf("no") != -1)
               {
                    strNewVersionCtrl = "no";
               }
               else
               {
                    strNewVersionCtrl = "yes";
                    clsStaticData.tra.debug("strNewVersionCtrl : " + strNewVersionCtrl);
               }
               params.getFMRoot().put("VersionCtrl" , strNewVersionCtrl);
               
               String getDefVersion = params.getRequestParam("getDefaultVersion" , "");
               String tmpDefVersion = params.getRequestParam(TAG_RECORDDEFVERSION , "");
               String strDefVersion = null;
               if (tmpDefVersion.equalsIgnoreCase(""))
               {
                    if (getDefVersion.equalsIgnoreCase("yes"))
                    {
                         IHMService ihmSrvc = (IHMService) clsStaticData._serviceManager.getService(ServiceManager.serviceList.STR_IHM);
                         strDefVersion = ihmSrvc.getParamValue(TAG_RECORDDEFVERSION , "MAJ");
                    }
                    if (strDefVersion != null)
                    {
                         params.setRequestParam(TAG_RECORDDEFVERSION , strDefVersion);
                         params.setRequestParam("getDefaultVersion" , "yes");
                         
                    }
               }
               else if (tmpDefVersion.equalsIgnoreCase("MAJ") || tmpDefVersion.equalsIgnoreCase("MIN") || tmpDefVersion.equalsIgnoreCase("MDF"))
               {
                    params.getFMRoot().put(TAG_RECORDDEFVERSION , tmpDefVersion);
               }
               
               // call the function which prepares the xml string and
               // process according to the form type
               String strFormType = params.getFormType();
               if (strFormType.equalsIgnoreCase("XSL") || strFormType.equalsIgnoreCase("XML") || strFormType.equals(TAG_XSLFO)
                         || getAParam(hsParam , "xml" , "no").equalsIgnoreCase("yes"))
               {
                    HashMap<String, String> fieldOccurences = null;
                    String occDbname = params.getAParam(hsParam , OCC_DBNAME , "");
                    String occTablename = params.getAParam(hsParam , OCC_TABLENAME , "");
                    String occFieldName = params.getAParam(hsParam , OCC_FIELDNAME , "");
                    
                    if (occDbname.length() > 0 && occTablename.length() > 0)
                    { // &&
                      // occ_key.length()
                      // >
                      // 0)
                      // {
                         fieldOccurences = Links.getLinkedOccurencesCounts(occDbname , occTablename , occFieldName , tdesc , strWhere , strKeys);
                    }
                    
                    String result = prepXmlString(params , hsParam , useRs , strRS , fieldOccurences);
                    strXml.append(result);
                    SimpleHash shRoot = params.getFMRoot();
                    if (strFormType.equalsIgnoreCase("FM"))
                    {
                         // ajouter entete xml a result
                         if (params.getCharSet().equals(""))
                         {
                              result = clsStaticData.getDefaultXmlHeader() + "\n" + result;
                         }
                         else
                         {
                              result = "<?xml version=\"1.0\" encoding=\"" + params.getCharSet() + "\"?>" + "\n" + result;
                         }
                         xmlToFreeMarker(result , strRS , shRoot);
                    }
               }
               else
               {
                    if (strFormType.equalsIgnoreCase("FM"))
                    {
                         prepFMObjects(params , hsParam , useRs , strRS , tdesc , sorts , currentPage , doBasicPaging , maxRows);
                    }
               }
          }
          catch (SQLException e)
          {
               procSqlError(e , params , strXml);
          }
          catch (Exception e)
          {
               showMessage(params , e);
          }
          finally
          {
               DBUtil.closeRS(rs);
               DBUtil.close(dbData);
          }
          long lEndDoOneParamBlock = System.currentTimeMillis();
          long lTimeDoOneParamBlock = lEndDoOneParamBlock - lBeginDoOneParamBlock;
          if (mode.equals(Mode.QUERY) && strWhere.length() > 0)
          {
               try
               {
                    Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);
                    ESURI uri = URISolver.resolve(ESDB.toURI(tdesc.getDBName() , tdesc.getTableName() , ""));
                    if (objProfile != null)
                    {
                         ESPRF uriprf = new ESPRF(ESPRF.toURI(objProfile.prfDBName() , objProfile.profile().getProfileCode() , ""));
                         bamTools.logActionRcd(bamActionsDflt.SEARCH , sContextPrf , strWhere , "" , uri , uriprf ,
                                   String.valueOf(lTimeDoOneParamBlock) , intRecCount.toString());
                    }
                    else
                    {
                         bamTools.logActionRcdCheckTableName(bamActionsDflt.SEARCH , sContextPrf , strWhere , "" , uri , null ,
                                   String.valueOf(lTimeDoOneParamBlock) , intRecCount.toString());
                    }
               }
               catch (Exception e)
               {
                    clsStaticData.tra.error(e.getMessage() , e);
               }
          }
          else
          {
               ESURI uri;
               uri = URISolver.resolve(ESDB.toURI(tdesc.getDBName() , tdesc.getTableName() , strKeys));
               if (objProfile != null && (mode.equals(Mode.SHOW) || mode.equals(Mode.UPDATE)))
               {
                    prfObjectManager objMng;
                    objMng = new prfObjectManager(uri , objProfile);
                    objMng.doAction(prfObject.RMActions.GET , sContextPrf , mode.name() , "" , String.valueOf(lTimeDoOneParamBlock) , "1");
               }
               else
               {
                    bamTools.logActionRcdCheckTableName(bamActionsDflt.GET , "Record" , mode.name() , "" , uri , null ,
                              String.valueOf(lTimeDoOneParamBlock) , "1");
               }
          }
     }
     
     private static <T> List<List<T>> split(List<T> list, int length)
     {
          List<List<T>> parts = new ArrayList<List<T>>();
          final int size = list.size();
          for (int i = 0; i < size; i += length)
          {
               parts.add(new ArrayList<T>(list.subList(i , Math.min(size , i + length))));
          }
          return parts;
     }
     
     private List<Field> getParameters(FilterRestriction filterRestrictionWhere, FilterRestriction filterRestrictionKeys)
     {
          List<Field> parameters = new ArrayList<Field>();
          if (filterRestrictionWhere != null)
          {
               parameters.addAll(filterRestrictionWhere.getParameters());
          }
          if (filterRestrictionKeys != null)
          {
               parameters.addAll(filterRestrictionKeys.getParameters());
          }
          return parameters;
     }
     
     /**
      * Process the SQL error returned by SQLException.
      *
      * @param e
      *             The SQLException object
      * @param params
      *             The clsParams object used to store all request (and other) parameters
      * @param strXml
      *             The StringBuffer used to prepare the XML results
      */
     private void procSqlError(SQLException e, clsParams params, StringBuffer strXml)
     {
          if (params.getRequestParam("ErrorProc" , "default").equalsIgnoreCase("return"))
          {
               SimpleHash shRoot = params.getFMRoot();
               shRoot.put("SqlErrorCode" , e.getErrorCode() + "");
               shRoot.put("SqlErrorMessage" , e.getMessage());
               shRoot.put("SqlErrorState" , e.getSQLState());
               strXml.append("<ErrorInfo>");
               strXml.append("<SqlErrorCode>" + e.getErrorCode() + "</SqlErrorCode>");
               strXml.append("<SqlErrorMessage>" + e.getMessage() + "</SqlErrorMessage>");
               strXml.append("<SqlErrorState>" + e.getSQLState() + "</SqlErrorState>");
               strXml.append("</ErrorInfo>");
          }
          else
          {
               showMessage(params , e);
          }
     }
     
     /**
      * Si le param�tre VersionNbr est pr�sent, cette fct obtient cette version et construit une hashtable de paires nom_du_champ/valeur_du_champ et ajoute cette ht sur p_htParam.
      *
      * @param pHtParam
      *             Table de hash contenant des param�tres
      * @param pDbData
      *             Objet d'acc�s � la base de donn�es
      * @param pDcTable
      *             Description de la table
      * @param pSKey
      *             Clef de la notice
      */
     private void getVersion(HashtableParams pHtParam, DBUtil pDbData, TableDesc pDcTable, String pSKey)
     {
          DBUtil dbSys;
          if (pDcTable.getVersionCtrl().equalsIgnoreCase("yes"))
          {
               ResultSet rsVer = null;
               String sVersionNbr , sReq , sFldVal;
               Hashtable<String, String> htVer = null;
               HashtableParams htVer2 = null;
               XMLUtil xmlu = null;
               
               Vector<HashtableParams> vVer = null;
               Iterator<String> it = null;
               sVersionNbr = getAParam(pHtParam , "VersionNbr" , "");
               String sCle , sVal;
               dbSys = null;
               if (!sVersionNbr.equals("") && !pSKey.equals(""))
               {
                    StringTokenizer st = new StringTokenizer(sVersionNbr , ".");
                    int v = 0 , v1 = 0 , v2 = 0;
                    if (st.hasMoreTokens())
                    {
                         v = new Integer(st.nextToken());
                    }
                    if (st.hasMoreTokens())
                    {
                         v1 = new Integer(st.nextToken());
                    }
                    if (st.hasMoreTokens())
                    {
                         v2 = new Integer(st.nextToken());
                    }
                    List<DBUtil.Field> fieldsList = new ArrayList<>();
                    sReq = "select CONTENT from CSVERSIONS where DBKEY= ? and TABLEKEY= ? and RECORDKEY = ? and VERSION = ? and VERSION_MIN = ? AND VERSION_MDF = ?";
                    fieldsList.add(new DBUtil.Field("DBKEY" , clsStaticData.getInstance().getDBKey(pDbData.getDBName()) , java.sql.Types.NUMERIC));
                    fieldsList.add(new DBUtil.Field("TABLEKEY" ,
                              clsStaticData.getInstance().getTableKey(pDbData.getDBName() , pDcTable.getDBTable()) , java.sql.Types.NUMERIC));
                    fieldsList.add(new DBUtil.Field("RECORDKEY" , pSKey , java.sql.Types.NUMERIC));
                    fieldsList.add(new DBUtil.Field("VERSION" , v , java.sql.Types.NUMERIC));
                    fieldsList.add(new DBUtil.Field("VERSION_MIN" , v1 , java.sql.Types.NUMERIC));
                    fieldsList.add(new DBUtil.Field("VERSION_MDF" , v2 , java.sql.Types.NUMERIC));
                    
                    try
                    {
                         dbSys = new DBUtil();
                         rsVer = dbSys.execQueryPrepareStatement("CSVERSIONS" , sReq , fieldsList);
                         if (null != rsVer)
                         {
                              if (rsVer.next())
                              {
                                   sFldVal = pDbData.getFieldValue(rsVer , "CONTENT");
                                   if ((null == sFldVal) ? (false) : (!sFldVal.equals("")))
                                   {
                                        xmlu = new XMLUtil();
                                        sFldVal = "<?xml version=\"1.0\"?><RACINE>" + sFldVal + "</RACINE>";
                                        vVer = xmlu.getParamsVector(sFldVal , false);
                                        if (null != vVer)
                                        {
                                             htVer2 = vVer.get(0);
                                             if (null != htVer2)
                                             {
                                                  htVer = new Hashtable<String, String>();
                                                  for (it = htVer2.keySet().iterator(); it.hasNext();)
                                                  {
                                                       sCle = it.next();
                                                       sVal = (String) (htVer2.get(sCle));
                                                       // if((null!=sVal)?(!sVal.equals("")):(false))
                                                       htVer.put(sCle.toUpperCase() , sVal);
                                                  }
                                                  pHtParam.put("htVer" , htVer);
                                             }
                                        }
                                   }
                              }
                         }
                    }
                    catch (Exception ex)
                    {
                         clsStaticData.tra.error(ex.getMessage() , ex);
                    }
                    finally
                    {
                         DBUtil.closeRS(rsVer);
                         DBUtil.close(dbSys);
                    }
               }
          }
     }
     
     /**
      * This function extracts the list of the fields to use in a select from the table description.
      *
      * @param strDBName
      *             The database URL
      * @param strTableName
      *             The table name
      * @param strFList
      *             The field list type (min, all)
      * @param hsParam
      *             Description of the Parameter
      * @return The list of requiered fields or [ * ] if the table description object is not found
      */
     private String getFieldList(HashtableParams hsParam, String strDBName, String strTableName, String strFList, boolean blnAddUKField)
               throws Exception
     {
          String strFields = " * ";
          String strMode = getAParam(hsParam , "Mode" , TAG_QUERY);
          
          TableDesc tdesc = (TableDesc) hsParam.get(TAG_TDESC);
          // try {
          if (tdesc == null || !tdesc.getDBName().equalsIgnoreCase(strDBName) || !tdesc.getTableName().equalsIgnoreCase(strTableName))
          {
               tdesc = new TableDesc(strDBName , strTableName);
          }
          if (tdesc != null)
          {
               if (strFList.equalsIgnoreCase("min"))
               {
                    strFields = tdesc.getIdentFields();
                    if (strFields.length() == 0)
                    {
                         strFields = tdesc.getUKField();
                    }
               }
               else if (strFList.equalsIgnoreCase("min_ordered"))
               {
                    strFields = tdesc.getIdentFieldsWithSortOrder();
                    if (strFields.length() == 0)
                    {
                         strFields = tdesc.getUKField();
                    }
               }
               else if (strFList.equalsIgnoreCase("allOrder"))
               {
                    strFields = tdesc.getAllFieldsOrderByMin();
               }
               else
               {
                    strFields = tdesc.getAllFields(strMode);
               }
               if (strFields.equals("*") && (strMode.equals("show") || strMode.equals(TAG_UPDATE)))
               {
                    strFields = tdesc.getUKField() + " as CSUKFIELD ";
               }
               else if (!strFields.equals("*") && blnAddUKField)
               {
                    strFields += ", " + tdesc.getUKField() + " as CSUKFIELD ";
               }
          }
          /*
           * } catch (Exception e) { showMessage(params, e); }
           */
          return strFields;
     }
     
     private TableDesc getTableDesc(HashtableParams pHtParam)
     {
          TableDesc dsRet = null;
          try
          {
               String sDB = null , sTab = null;
               
               if (null != pHtParam)
               {
                    sDB = pHtParam.getString("ver_DBName");
                    sTab = pHtParam.getString("ver_TableName");
                    if (((null == sDB) ? (false) : (!sDB.equals(""))) && ((null == sTab) ? (false) : (!sTab.equals(""))))
                         dsRet = new TableDesc(sDB , sTab);
               }
          }
          catch (Exception ex)
          {
               clsStaticData.tra.error(ex.getMessage() , ex);
          }
          return dsRet;
     }
     
     private String addLabels(clsParams pParams, HashtableParams phtParam, TableDesc pDsTab, String pSVal)
     {
          String sRet = null;
          try
          {
               String sXml , sFld , sLab , sUsLang , sFlds , sMode;
               org.jdom.input.SAXBuilder sabi;
               org.jdom.output.XMLOutputter xmlout;
               org.jdom.Document doc = null;
               org.jdom.Element elRoot , el;
               List<org.jdom.Element> li;
               int ix , ix2;
               StringWriter sw;
               boolean bDoDic = false , bAllFlds = false;
               Hashtable<String, String> htFlds = null;
               StringTokenizer tkr = null;
               if (null != pDsTab && null != pSVal)
               {
                    sMode = getAParam(phtParam , "Mode" , "show");
                    sFlds = pDsTab.getAllFields(sMode);
                    if (sFlds.trim().equals("*"))
                         bAllFlds = true;
                    else
                    {
                         htFlds = new Hashtable<String, String>();
                         tkr = new StringTokenizer(sFlds , ",");
                         while (tkr.hasMoreTokens())
                         {
                              htFlds.put(tkr.nextToken().trim().toUpperCase() , "sdg");
                         }
                    }
                    sXml = "<?xml version='1.0'?>" + pSVal;
                    sabi = new org.jdom.input.SAXBuilder();
                    try
                    {
                         doc = sabi.build(new StringReader(sXml));
                    }
                    catch (Exception ex)
                    {
                         clsStaticData.tra.error(ex.getMessage() , ex);
                    }
                    if (null != doc)
                    {
                         bDoDic = clsStaticData.getInstance().getParamValue(TAG_FIELDDESC).equalsIgnoreCase("dico");
                         sUsLang = pParams.getUserLang();
                         elRoot = doc.getRootElement();
                         li = elRoot.getChildren();
                         for (ix = 0; ix < li.size(); ix++)
                         {
                              el = li.get(ix);
                              sFld = el.getName();
                              sLab = pDsTab.getFieldProp(sFld , "desc");
                              if ((null == sLab) ? (true) : (sLab.equals("")))
                              {
                                   sLab = pDsTab.getFieldProp(sFld.toUpperCase() , "desc");
                                   if ((null == sLab) ? (true) : (sLab.equals("")))
                                        sLab = sFld;
                              }
                              if (bDoDic)
                                   sLab = clsStaticData.transKeyWord(sFld , sUsLang , sLab);
                              el.setAttribute("label2" , sLab);
                              if ((bAllFlds) || ((null == htFlds) ? (false) : (htFlds.containsKey(sFld.toUpperCase()))))
                                   el.setAttribute("show2" , TAG_CHECKED);
                              // sShow=p_dsTab.GetFieldProp(sFld, "show");
                              // if(null!=sShow)
                              // el.setAttribute("show2", sShow);
                         }
                         xmlout = clsJDOM.getXMLOutPutter();
                         sw = new StringWriter();
                         try
                         {
                              xmlout.output(doc , sw);
                         }
                         catch (Exception ex)
                         {
                              clsStaticData.tra.error(ex.getMessage() , ex);
                         }
                         sw.flush();
                         sw.close();
                         sRet = sw.toString();
                         ix = sRet.indexOf("<?xml");
                         ix2 = sRet.indexOf("?>");
                         if (0 <= ix && ix < ix2)
                              sRet = sRet.substring(ix2 + 2 , sRet.length());
                    }
               }
          }
          catch (Exception ex)
          {
               clsStaticData.tra.error(ex.getMessage() , ex);
          }
          return sRet;
     }
     
     /**
      * This function prepares an XML string from the ResultSet Object.<br/>
      * If the <b>FieldProps</b> parameter is equal <b>yes</b> then add attributes to each field extracted from the table description.
      *
      * @param hsParam
      *             The Hashtable param object
      * @param rs
      *             The ResultSet of the query
      * @param strRS
      *             The ResultSet name
      * @param fieldOccurences
      *             Can be null
      * @return The XML string of the results
      * @exception Exception
      * 
      */
     private String prepXmlString(clsParams params, HashtableParams hsParam, ResultSet rs, String strRS, HashMap<String, String> fieldOccurences)
               throws Exception
     {
          HashMap<String, String> hshCache = new HashMap<String, String>();
          int intMaxRows = ((Integer) hsParam.get(TAG_INTMAXROWS)).intValue();
          int intFirstRec = rs.getRow();
          int intLastRec = 0;
          boolean blnProps = false;
          TableDesc tdesc = (TableDesc) hsParam.get(TAG_TDESC);
          DBUtil dbData = (DBUtil) hsParam.get(TAG_DBDATA);
          if (getAParam(hsParam , "FieldProps" , "no").equalsIgnoreCase("yes"))
          {
               blnProps = true;
          }
          String strLinkType = params.getAParam(hsParam , "LinkType" , "key");
          String strFillParams = params.getAParam(hsParam , "FillParams" , "");
          String strMode = getAParam(hsParam , "Mode" , TAG_QUERY);
          ResultSetMetaData rsmd = rs.getMetaData();
          int nbr = rsmd.getColumnCount();
          StringBuffer ret = new StringBuffer(8192);
          String ukValues = "";
          String ukvalue;
          String ukocc;
          /*
           * if (params.getCharSet().equals("")) { ret.append(clsStaticData.getDefaultXmlHeader() + "\n"); } else { ret.append("<?xml version=\"1.0\" encoding=\"" + params.getCharSet() + "\"?>" + "\n"); }
           */
          String sNameSpace = "";
          if (null != hsParam.get("NameSpace"))
               sNameSpace = hsParam.getString("NameSpace");
          
          ret.append("<" + strRS);
          if (sNameSpace.length() > 0)
          {
               ret.append(" " + sNameSpace);
          }
          else
          {}
          ret.append(">\n");
          
          String strDesc = tdesc.getDescription();
          if (clsStaticData.getInstance().getParamValue(TAG_FIELDDESC).equalsIgnoreCase("dico"))
          {
               strDesc = clsStaticData.transKeyWord(strDesc , params.getUserLang());
          }
          ret.append("<TableDesc>" + strDesc + "</TableDesc>\n");
          ret.append("<DBTable>" + tdesc.getDBTable() + "</DBTable>\n");
          ret.append("<UKField>" + tdesc.getUKField() + "</UKField>\n");
          String strType = tdesc.getFieldProp(tdesc.getUKField().toUpperCase() , "type");
          ret.append("<UKType>" + strType + "</UKType>");
          ret.append("<ReadOrder>" + tdesc.getReadOrder() + "</ReadOrder>\n");
          ret.append("<DocsDBName>" + tdesc.getDocsDBName() + "</DocsDBName>\n");
          ret.append("<Documents>" + tdesc.getDocuments() + "</Documents>\n");
          
          int ctr = 0;
          int intRecNbr = 0;
          TableDesc dsTab = null;
          dsTab = getTableDesc(hsParam);
          
          boolean getScores = false;
          if (rs instanceof CachedResultSet)
          {
               getScores = ((CachedResultSet) rs).hasScore();
          }
          
          // String sTabNam=null, sDBNam=null;
          while ((rs.next()) && (ctr < intMaxRows))
          {
               
               boolean bAccessRight = checkAccessRights(params , hsParam , tdesc , rs , strMode);
               if (!bAccessRight)
               {
                    if (strMode.equals(TAG_QUERY))
                    {
                         continue;
                    }
                    else
                    {
                         // throw new ESException("CannotAccessTable", new String[] {
                         // tdesc.getTableName(), tdesc.getDBName(), strMode });
                         // showMessage("CannotAccessRessource", new String[] {
                         // "esdb://" + tdesc.getDBName() + "/" +
                         // tdesc.getTableName(), strMode });
                         if (clsStaticData._SecurityParams.useCheckOnRead())
                         {
                              ret.append("</" + strRS + ">\n");
                              return ret.toString();
                         }
                    }
               }
               boolean blnUKField = false;
               ctr++;
               intRecNbr++;
               ret.append("<record>" + "\n");
               if (!bAccessRight)
               {
                    ret.append("  <perm>no</perm>\n");
               }
               
               if (getScores)
               {
                    ret.append("   <score>");
                    ret.append(((CachedResultSet) rs).getStringScore());
                    ret.append("</score>\n");
               }
               
               StringUtil stru = new StringUtil();
               ukvalue = "";
               ukocc = "";
               for (int i = 1; i <= nbr; i++)
               {
                    
                    boolean isCData = false;
                    boolean isXML = false;
                    String strFName = rsmd.getColumnLabel(i);
                    String strUName = strFName;
                    if (clsStaticData.dPortalUpperCase())
                    {
                         strUName = strFName.toUpperCase();
                    }
                    if (tdesc.getTableName().equalsIgnoreCase(UserAPI.UserFields.S_CST_TABLENAME)
                              && strFName.equalsIgnoreCase(UserAPI.UserFields.S_CST_USERPWD))
                    {
                         continue;
                    }
                    if (tdesc.getTableName().equalsIgnoreCase("CSDATABASES") && strFName.equalsIgnoreCase("PASSWORD"))
                    {
                         continue;
                    }
                    String strValue = dbData.getFieldValue(rs , rsmd , i , tdesc);
                    
                    if (tdesc.getFieldProp(strFName , TAG_CONTROL).indexOf("cdata:") > -1)
                    {
                         strValue = "<![CDATA[" + strValue + "]]>";
                         isCData = true;
                    }
                    
                    if (tdesc.getFieldProp(strFName , TAG_CONTROL).indexOf("xml:") > -1)
                    {
                         isXML = true;
                    }
                    if (blnProps)
                    {
                         ret.append("<" + clsStaticData.getOldName(strUName) + " " + tdesc.getFieldAttributes(strFName));
                    }
                    else
                    {
                         String strLabel = tdesc.getFieldProp(strFName , "desc");
                         if (clsStaticData.getInstance().getParamValue(TAG_FIELDDESC).equalsIgnoreCase("dico"))
                         {
                              strLabel = clsStaticData.transKeyWord(strUName , params.getUserLang() , strLabel);
                         }
                         ret.append("<" + clsStaticData.getOldName(strUName) + " label=\"" + strLabel + "\"");
                         // String strValue = dbData.getFieldValue(rs, rsmd, i,
                         // tdesc);
                         // *=======
                         // * if(strFName.equalsIgnoreCase(TAG_TABLENAME))
                         // * sTabNam=strValue;
                         // * else if(strFName.equalsIgnoreCase(TAG_DBNAME))
                         // * sDBNam=strValue;
                         if (params.getTransFields().containsKey(strFName.toUpperCase()))
                         {
                              strValue = clsStaticData.transKeyWord(strValue , params.getUserLang());
                         }
                         if (strFillParams.equals("yes"))
                         {
                              strValue = new Template(hsParam).getTransContent(params.getReqObj() , params.getRespObj() , strValue);
                         }
                         if (tdesc.isMulti(strFName))
                         {
                              ret.append(" separ=\"" + tdesc.getSeparator(strFName) + "\"");
                         }
                         
                         String[] fieldTable = strFName.split("\\^");
                         String strControl = "";
                         String strEltEdit = "";
                         String strEltEditV2 = "";
                         boolean isSpecificDMS = false;
                         String fieldName = "";
                         
                         TableDesc tmpTableDesc = null;
                         if(null != fieldTable && fieldTable.length == 2)
                         {
                        	 tmpTableDesc = new TableDesc(DMSService.DBName, fieldTable[0]);
                        	 fieldName = fieldTable[1];
                        	 isSpecificDMS = true;
                        	 strControl= tmpTableDesc.getFieldProp( fieldName, TAG_CONTROL);
                        	 strEltEdit = tmpTableDesc.getControlItem(fieldName , TAG_XMLEDIT);
                        	 strEltEditV2= tmpTableDesc.getControlItem(fieldName , "EditorV2");
                         }
                         else
                         {
                        	 strControl= tdesc.getFieldProp(strFName , TAG_CONTROL);
                        	 strEltEdit = tdesc.getControlItem(strFName , TAG_XMLEDIT);
                        	 strEltEditV2 = tdesc.getControlItem(strFName , "EditorV2");
                         }
                         // translate from XML to HTML using clsXmlDesc
                         String strXmlEdit = params.getAParam(hsParam , TAG_XMLEDIT , "no");
                         
                         
                         if ((strXmlEdit.equals("yes") || strEltEdit.equals("yes")) && (!strEltEditV2.equals("yes")) && strControl.startsWith("xml:"))
                         {
                              
                              String strRoot = "";
                              if(isSpecificDMS)
                              {
                            	  strRoot = tmpTableDesc.getControlItem(fieldName , "Root");
                              }
                              else
                              {
                            	  tdesc.getControlItem(strFName , "Root");  
                              }
                              
                              
                              if (strRoot.equals("${Root}"))
                              {
                                   strRoot = params.getRequestParam("Root" , "");
                              }
                              if (strRoot.equals(""))
                              {
                                   int p1 = strValue.indexOf("<");
                                   int p2 = -1;
                                   if (p1 != -1)
                                        p2 = strValue.indexOf(">" , p1);
                                   if (p1 > -1 && p2 > p1 && (p2 - p1) <= 50)
                                   {
                                        strRoot = strValue.substring(p1 + 1 , p2);
                                   }
                              }
                              if (!strRoot.equals(""))
                              {
                                   clsXmlDesc xdesc = clsStaticData.objPool.getXmlDesc(strRoot);
                                   xdesc.setPrefix("");
                                   String dbName = getAParam(hsParam , TAG_DBNAME , clsStaticData.dPortalDBName);
                                   String tableName = getAParam(hsParam , TAG_TABLENAME , "");
                                   xdesc.setDbName(dbName);
                                   xdesc.setTableName(tableName);
                                   xdesc.setFieldName(strFName);
                                   
                                   boolean ic = getAParam(hsParam , "ic" , TAG_FALSE).equalsIgnoreCase("true");
                                   xdesc.setIncludeChildren(ic);
                                   String filter = getAParam(hsParam , "Filter" , "");
                                   xdesc.setFilterXPath(filter);
                                   
                                   strValue = stru.replace(strValue , "&nbsp;" , "&#160;");
                                   strValue = xdesc.refresh(strValue , strMode);
                                   // strValue = stru.replace(strValue, "&lt;",
                                   // "&#60;");
                                   // strValue = stru.replace(strValue, "&gt;",
                                   // "&#62;");
                                   // strValue = xdesc.getHTMLFromXML(strValue,
                                   // strMode);
                              }
                         }
                         // /////////////////////////////////////////////
                         String strNewVal = "";
                         // get the values from the linked tables
                         if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && (strControl.startsWith("link")
                                   || strControl.startsWith("thes") || strControl.startsWith("tm") || strControl.startsWith("typoAtt")))
                         {
                        	 if(!isSpecificDMS)
                        	 {
                                 strNewVal = clsStaticData.getInstance().getKeyValues(tdesc , strFName , strValue , params.getUserLang() , hshCache ,
                                         false , params.getTransFields().containsKey(strFName.toUpperCase()));                        		 
                        	 }
                        	 else
                        	 {
                                 strNewVal = clsStaticData.getInstance().getKeyValues(tmpTableDesc , fieldName , strValue , params.getUserLang() , hshCache ,
                                         false , params.getTransFields().containsKey(fieldName.toUpperCase()));                        		 
                        	 }

                              ret.append(" keys=\"" + strValue + "\"");
                              strValue = strNewVal;
                         }
                         // get the values from the coded list
                         if(strControl.startsWith("tra"))
                         {
                        	 strNewVal = clsStaticData.transKeyWord(strValue, CurrentESSession.getPreferedUserLanguage());
                        	 strValue = strNewVal;
                         }
                         if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && strControl.startsWith("list"))
                         {
                        	 if(!isSpecificDMS)
                        	 {
                        		 strNewVal = clsStaticData.transKeyWord(clsStaticData.getCodedListValues(tdesc , strFName , strValue) ,CurrentESSession.getPreferedUserLanguage()); 
                        	 }
                        	 else
                        	 {
                        		 strNewVal = clsStaticData.transKeyWord(clsStaticData.getCodedListValues(tmpTableDesc , fieldName , strValue), CurrentESSession.getPreferedUserLanguage());
                        	 }
                              
                              ret.append(" keys=\"" + strValue + "\"");
                              strValue = strNewVal;
                         }
                         if(strControl.contains("date") && !strControl.toLowerCase().contains("hijri"))
                         {
                        	 if(isSpecificDMS)
                        	 {
                        		 try
                        		 {
                            		 String visibleFormat = tmpTableDesc.getControlItem(fieldName, "VisibleFormat");
                            		 String internalFormat = tmpTableDesc.getControlItem(fieldName, "InternalFormat");
                            		 String defaultInternalFormat = "yyyyMMdd";
                            		 SimpleDateFormat internalDateFormat = null;
                            		 SimpleDateFormat visibleDateFormat = null;
                            		 java.util.Date realDateValue = null;  
                            		 if(visibleFormat != null && !visibleFormat.isEmpty())
                            		 {
                            			 visibleDateFormat = new SimpleDateFormat(visibleFormat);
                            			 if(internalFormat != null && !internalFormat.isEmpty())
                            			 {
                            				 internalDateFormat = new SimpleDateFormat(internalFormat); 
                            			 }
                            			 else
                            			 {
                            				 internalDateFormat = new SimpleDateFormat(defaultInternalFormat);
                            			 }
                            			 realDateValue = internalDateFormat.parse(strValue);
                            			 strNewVal = visibleDateFormat.format(realDateValue);
                            		 }                        			 
                        		 }
                        		 catch(Exception e)
                        		 {
                        			 e.printStackTrace();
                        			 clsStaticData.tra.error(e.getMessage());
                        			  strNewVal = strValue;	 
                        		 }

                        		 strValue = strNewVal;	 
                        	 }
                        		 
                        	 
                         }
                         if(strControl.toLowerCase().contains("hijridate"))
                         {
                        	 if(isSpecificDMS)
                        	 {
                        		 try
                        		 {
                            		 String visibleFormat = tmpTableDesc.getControlItem(fieldName, "visibleFormat");
                            		 String internalFormat = tmpTableDesc.getControlItem(fieldName, "visibleFormat");
                            		 if( !(visibleFormat != null && !visibleFormat.isEmpty()))
                            		 {
                            			 visibleFormat = "yyyyMMdd";
                            		 }
                            		 if( !(internalFormat != null && !internalFormat.isEmpty()))
                            		 {
                            			 internalFormat = visibleFormat;
                            		 }
                            		 String defaultInternalFormat = "yyyyMMdd";
                            		 
                            		 
                            		 
                            		 if(visibleFormat != null && !visibleFormat.isEmpty())
                            		 {
                            			
                            			 strNewVal = formatVisibleHijri(getHijriDateValue(strValue, internalFormat), visibleFormat);
                            		 }                        			 
                        		 }
                        		 catch(Exception e)
                        		 {
                        			 e.printStackTrace();
                        			 clsStaticData.tra.error(e.getMessage());
                        			  strNewVal = strValue;	 
                        		 }

                        		 strValue = strNewVal;	 
                        	 }
                        		 
                        	 
                         }
                         if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && strControl.startsWith("prf"))
                         {
                              try
                              {
                                   ESPRF esprf = (ESPRF) URISolver.resolve(strValue);
                                   prfProfileAPI prfProfile = new prfProfileAPI(esprf);
                                   strNewVal = prfProfile.profile().getProfileLabel();
                                   ret.append(" keys=\"" + strValue + "\"");
                                   strValue = strNewVal;
                              }
                              catch (Exception e)
                              {
                                   clsStaticData.tra.error(e.getMessage() , e);
                              }
                              
                         }
                    }
                    
                    ret.append(">");
                    if (strValue.startsWith("<?xml"))
                    {
                         int p = strValue.indexOf(">");
                         if (p != -1)
                         {
                              isXML = true;
                              strValue = strValue.substring(p + 1);
                         }
                    }
                    if ((null != dsTab) && (strFName.equalsIgnoreCase("CONTENT")))
                    {
                         strValue = addLabels(params , hsParam , dsTab , strValue);
                         isXML = true;
                    }
                    
                    /*
                     * la valeur n'est ni CDATA ni XML on doit avoir du texte 'simple'
                     */
                    if (!isCData && !isXML)
                    {
                         /*
                          * un '<' ou un '&' sont illegaux dans une valeur de champ ==> on les protege en consid�rant la chaine comme CDATA
                          */
                         if ((strValue.indexOf('<') > -1) || (strValue.indexOf('&') > -1))
                         {
                              strValue = "<![CDATA[" + strValue + "]]>";
                         }
                    }
                    
                    //added to translate permission type and permission
                    if("ACTOR_TYPE".equals(strUName) || "PERM_NAME".equals(strUName))
                    	ret.append(clsStaticData.transKeyWord(strValue ,CurrentESSession.getPreferedUserLanguage()));
                    else
                    	ret.append(strValue);
                    
                    ret.append("</" + clsStaticData.getOldName(strUName) + ">\n");
                    ret.append("<FieldList label=\"" + params.getParam(TAG_FIELDLIST) + "\" plain_label =\"" + clsStaticData.getOldName(strUName)
                              + "\"/>");
                    if (tdesc.getTableName() != "" && (strFName.equalsIgnoreCase(tdesc.getUKField()) || strFName.equalsIgnoreCase(TAG_CSUKFIELD))
                              && !blnUKField)
                    {
                         ukvalue = strValue;
                         
                         // Add the occurences for this field
                         if (fieldOccurences != null && ukvalue.length() > 0)
                         {
                              ukocc = fieldOccurences.get(ukvalue);
                              if (ukocc == null || ukocc.length() == 0)
                              {
                                   ukocc = "0";
                              }
                              ukocc = " occ=\"" + ukocc + "\"";
                         }
                         
                         if (!strType.equalsIgnoreCase(TAG_NUMERIC))
                         {
                              ret.append("<UniqueKeyValue" + ukocc + ">'" + strValue + "'</UniqueKeyValue>");
                         }
                         else
                         {
                              ret.append("<UniqueKeyValue" + ukocc + ">" + strValue + "</UniqueKeyValue>");
                         }
                         if (ukValues.equalsIgnoreCase(""))
                         {
                              ukValues += strValue;
                         }
                         else
                         {
                              ukValues += "," + strValue;
                         }
                         blnUKField = true;
                         String strUser = params.getSessionValue(TAG_USERCODE , clsStaticData.getGuestUserCode());
                         if (strMode.equals(TAG_UPDATE)
                                   && !LockManager.getInstance().lock(strUser , tdesc.getDBName() , tdesc.getDBTable() , strValue))
                         {
                              throw new DMSException(DMS_ERROR.ERROR , "LockedRecord");
                              
                         }
                         // get annotations
                         if (params.getAParam(hsParam , "Annot" , "no").equals("yes"))
                         {
                              URIAnnotations ann = new URIAnnotations();
                              String strAnnot = ann.listAPI(URISolver.resolve(ESDB.toURI(tdesc.getDBName() , tdesc.getDBTable() , strValue)));
                              ret.append(strAnnot);
                         }
                         // get links
                         if (params.getAParam(hsParam , "Links" , "no").equals("yes"))
                         {
                              String uri = "";
                              String prfuri = hsParam.getString(TAG_PROFILEURI);
                              if (prfuri != null && prfuri.length() > 0)
                              {
                                   uri = prfuri;
                                   ESPRF esprf = (ESPRF) URISolver.resolve(prfuri);
                                   prfProfileAPI prfProfile = new prfProfileAPI(esprf);
                                   String sPrfDBName = prfProfile.profile().getProfileDBName();
                                   String sProfileCode = prfProfile.profile().getProfileCode();
                                   String sListId = strValue;
                                   uri = ESPRF.toURI(sPrfDBName , sProfileCode , sListId);
                              }
                              else
                              {
                                   uri = ESDB.toURI(tdesc.getDBName() , tdesc.getDBTable() , strValue);
                              }
                              ESURILinks uriLinks = new ESURILinks(uri , false);
                              String strLinks = uriLinks.listLinks();
                              ret.append(strLinks);
                         }
                         if (!strValue.equalsIgnoreCase("") && params.getAParam(hsParam , "DocInfo" , "no").equals("insert"))
                         {
                              clsDocReport cdr = new clsDocReport(tdesc.getDBName() , tdesc.getDBTable());
                              ret.append(cdr.getInfosXml(strValue , params.getAParam(hsParam , "DocInfoFull" , "no").equals("yes")));
                         }
                         
                    }
               } // --- End for columns
               
               ret.append("</record>" + "\n");
          } // --- End while rs.next()
          
          Integer intNbrOfParams = (Integer) hsParam.get("NbrOfParams");
          Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);
          try
          {
               if (!rs.isAfterLast())
               {
                    intLastRec = rs.getRow();
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("isAfterLast() : " + e.getMessage() , e);
          }
          if (getAParam(hsParam , "main" , "no").equalsIgnoreCase("yes") || intNbrOfParams.intValue() == 1)
          {
               ret.append("<FirstRecNbr>" + intFirstRec + "</FirstRecNbr>" + "\n");
               ret.append("<LastRecNbr>" + intLastRec + "</LastRecNbr>" + "\n");
               ret.append("<NumberOfRecords>" + intRecNbr + "</NumberOfRecords>\n");
               ret.append("<RecordCount>" + intRecCount.intValue() + "</RecordCount>");
               ret.append("<Page>" + params.getRequestParam("Page" , "1") + "</Page>");
               ret.append("<CurrentPage>" + String.valueOf((intFirstRec / intMaxRows) + 1) + "</CurrentPage>");
               ret.append("<MaxRows>" + String.valueOf(intMaxRows) + "</MaxRows>");
          }
          
          String docInfoParam = params.getAParam(hsParam , "DocInfo" , "no");
          if (!ukValues.equalsIgnoreCase("") && (docInfoParam.equals("yes") || docInfoParam.equals("mail")))
          {
               clsDocReport cdr = new clsDocReport(tdesc.getDBName() , tdesc.getTableName());
               cdr.setContext(docInfoParam);
               ret.append(cdr.getInfosXml(ukValues , params.getAParam(hsParam , "DocInfoFull" , "no").equals("yes")));
          }
          // *=====
          // * if(null!=sTabNam && null!=sDBNam) {
          // * prepareTDoris(sDBNam, sTabNam, dbData, ret, hsParam);
          // * } else
          // * System.out.println("+++ TableName ou DBName non trouve : "+sDBNam+"
          // : "+sTabNam);
          ret.append("</" + strRS + ">" + "\n");
          return (ret.toString());
     }
     
     /**
      * Check access rights for the current read record.
      *
      * @param params
      *             The Servlet params object
      * @param tdesc
      *             The TableDesc object used to read the DBTable name and the table name
      * @param rs
      *             The ResultSet object used to read the unique key value
      * @param strMode
      *             The access mode (query, update, delete, ...)
      * @throws SQLException
      * @throws Exception
      */
     private boolean checkAccessRights(clsParams params, HashtableParams htParams, TableDesc tdesc, ResultSet rs, String strMode)
               throws SQLException, Exception
     {
          boolean bRet = false;
          
          if (!clsStaticData._SecurityParams.useSecRecord() || !clsStaticData._SecurityParams.useCheckOnRead() && strMode.equalsIgnoreCase(TAG_QUERY))
          {
               bRet = true;
          }
          else
          {
               String strKey = "";
               try
               {
                    strKey = rs.getString(TAG_CSUKFIELD);
               }
               catch (Exception e)
               {
                    bRet = true;
               }
               if (!bRet)
               {
                    String strURI = "esdb://" + tdesc.getDBName() + "/" + tdesc.getDBTable() + "/" + strKey;
                    if (strMode.equalsIgnoreCase(TAG_UPDATE))
                    {
                         clsStaticData.setSysObj("CurrentUserURI-" + params.getSessionValue(TAG_USERCODE) , strURI);
                    }
                    String sServicePolicy = params.getSessionValue("PolicyService" , "core-record");
                    String sActionPolicy = params.getSessionValue("PolicyAction" , strMode);
                    Policy policy = new Policy(htParams);
                    policy.setUri(strURI);
                    policy.setActorType("user");
                    policy.setActorName(params.getSessionValue(TAG_USERCODE));
                    policy.setService(sServicePolicy);
                    if (clsStaticData._SecurityParams.useCheckOnRead() && !policy.canAccess(sActionPolicy))
                    {
                         showMessage(params , "CannotAccessRessource" , new String[] {
                                   strURI, strMode });
                         bRet = false;
                    }
                    else
                    {
                         bRet = true;
                    }
               }
          }
          return bRet;
     }
     
     /**
      * prepare and execute a request add limit / offset clauses if basic paging is disabled
      * 
      * @param sqlCommand
      *             initial request to execute
      * @param parameters
      *             array containing initial parameters
      * @param dbData
      *             database utility
      * @param hsParam
      * @param tdesc
      * @return result set
      * @throws Exception
      */
     private ResultSet prepareAndExecuteQuery(String sqlCommand, List<Field> parameters, DBUtil dbData, int currentPage, boolean doBasicPaging,
               int maxRows, String tableName) throws Exception
     {
          int limit = maxRows;
          int page = currentPage;
          ResultSet rs = null;
          
          if (doBasicPaging)
          {
               rs = dbData.execQueryPrepareStatement(tableName , sqlCommand , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE ,
                         ResultSet.CONCUR_READ_ONLY);
              /*rs = new ESResultSet(sqlCommand , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY , limit , page ,
                      ESResultSet.MODE.LAZY , dbData);*/        	  
          }
          else
          {
               
               rs = new ESResultSet(sqlCommand , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY , limit , page ,
                         ESResultSet.MODE.LAZY , dbData);
          }
          
          return rs;
     }
     
     /**
      * @param params
      * @param hsParam
      *             hashtable containing on parameters block
      * @param rs
      *             Resultset object
      * @param strRS
      *             Resultset name as declared in the parameters
      * @param tdesc
      *             Table description object
      * @exception Exception
      */
     private void prepFMObjects(clsParams params, HashtableParams hsParam, ResultSet rs, String strRS, TableDesc tdesc, Sorts sorts, int currentPage,
               boolean doBasicPaging, int maxRows) throws Exception
     {
          HashMap<String, String> hshCache = new HashMap<String, String>();
          KeysSplitter occKeys = new KeysSplitter();
          int intMaxRows = ((Integer) hsParam.get(TAG_INTMAXROWS)).intValue();
          
          DBUtil dbData = (DBUtil) hsParam.get(TAG_DBDATA);
          Hashtable<String, String> htCur;
          Hashtable<String, String> htVer = (Hashtable<String, String>) (hsParam.get("htVer"));
          String sFieldDescType = getAParam(hsParam , "FieldDescType" , "");
          String strDisplayMode = getAParam(hsParam , "Display" , "raw");
          String strMode = getAParam(hsParam , "Mode" , TAG_QUERY);
          
          String strKeyField = "";
          if (hsParam.get("KeyField") != null)
          {
               strKeyField = hsParam.getString("KeyField");
          }
          String strKeyValue = "";
          String ukvalue;
          String strLang = params.getSessionValue("language" , "FR");
          String strLinkType = params.getAParam(hsParam , "LinkType" , "key");
          String strFillParams = params.getAParam(hsParam , "FillParams" , "");
          int intFirstRec = rs.getRow();
          int intLastRec = 0;
          boolean blnProps = false;
          SimpleHash shRoot = params.getFMRoot();
          shRoot.put(strRS + "_ReadOrder" , tdesc.getReadOrder());
          String strDesc = tdesc.getDescription();
          if (clsStaticData.getInstance().getParamValue(TAG_FIELDDESC).equalsIgnoreCase("dico"))
          {
               strDesc = clsStaticData.transKeyWord(strDesc , params.getUserLang());
          }
          shRoot.put(strRS + "_TableDesc" , strDesc);
          shRoot.put(strRS + "_DBTable" , tdesc.getDBTable());
          shRoot.put(strRS + "_UKField" , tdesc.getUKField());
          String strType = tdesc.getFieldProp(tdesc.getUKField().toUpperCase() , "type");
          shRoot.put(strRS + "_UKType" , strType);
          shRoot.put(strRS + "_DocsDBName" , tdesc.getDocsDBName());
          shRoot.put(strRS + "_Documents" , tdesc.getDocuments());
          if (getAParam(hsParam , "FieldProps" , "no").equalsIgnoreCase("yes") || getAParam(hsParam , "generic" , "no").equalsIgnoreCase("yes"))
          {
               blnProps = true;
          }
          ResultSetMetaData rsmd = rs.getMetaData();
          int nbr = rsmd.getColumnCount();
          SimpleSequence records = new SimpleSequence();
          SimpleSequence slDescs = new SimpleSequence();
          SimpleSequence ssDesc2 = null;
          if (sFieldDescType.equalsIgnoreCase(TAG_FIELDDESC2))
               ssDesc2 = new SimpleSequence();
          int ctr = 0;
          int intRecNbr = 0;
          
          // Count occurences of a linked field
          String occDbname = params.getAParam(hsParam , OCC_DBNAME , "");
          String occTablename = params.getAParam(hsParam , OCC_TABLENAME , "");
          String occFieldName = params.getAParam(hsParam , OCC_FIELDNAME , "");
          boolean getScores = false;
          if (rs instanceof CachedResultSet)
          {
               getScores = true;
          }
          
          HashMap<String, SimpleHash> keys = new HashMap<String, SimpleHash>();
          
          RPSManager gda = new RPSManager();
          
          String categoryFilter = params.getAParam(hsParam , "CategoryFilter" , "");
          ESDocAPIManager docAPiManager = new ESDocAPIManager(tdesc.getDBName() , tdesc.getTableName());
          while (rs.next() && ctr < intMaxRows)
          {
               boolean bAccessRight = checkAccessRights(params , hsParam , tdesc , rs , strMode);
               if (!bAccessRight)
               {
                    return;
               }
               
               ctr++;
               intRecNbr++;
               SimpleHash record = new SimpleHash();
               SimpleSequence slFields = new SimpleSequence();
               htCur = new Hashtable<String, String>();
               
               if (!bAccessRight)
               {
                    record.put("perm" , "no");
               }
               
               if (getScores)
               {
                    record.put("score" , ((CachedResultSet) rs).getStringScore());
               }
               
               ukvalue = getUKValue(tdesc , rsmd , rs);
               processUKValue(params , hsParam , tdesc , strMode , ukvalue , record);
               if (!strType.equalsIgnoreCase(TAG_NUMERIC))
               {
                    record.put("UniqueKeyValue" , "'" + ukvalue + "'");
                    occKeys.addKey("'" + ukvalue + "'");
               }
               else
               {
                    record.put("UniqueKeyValue" , ukvalue);
                    occKeys.addKey(ukvalue);
               }
               Rule rule = null;
               
               for (int i = 1; i <= nbr; i++)
               {
                    String strFName = rsmd.getColumnLabel(i);
                    if (clsStaticData.dPortalUpperCase())
                    {
                         strFName = strFName.toUpperCase();
                    }
                    
                    String strValue = "";
                    try
                    {
                         strValue = dbData.getFieldValue(rs , rsmd , i , tdesc);
                         if (rsmd.getColumnType(i) == Types.VARCHAR)
                         {
                              ControlFactory ctrlFact = new ControlFactory(tdesc , strFName);
                              ControlEncryption ctrlEncryption = ctrlFact.getEncryptionControl();
                              
                              try
                              {
                                   if (ctrlEncryption != null)
                                   {
                                        strValue = "*****";
                                   }
                              }
                              catch (Exception e)
                              {
                                   clsStaticData.tra.error(
                                             "could not decrypt the value of the field " + strFName + " of the ES View " + tdesc.getTableName() , e);
                              }
                              
                         }
                         if (params.getTransFields().containsKey(strFName.toUpperCase()))
                         {
                              strValue = clsStaticData.transKeyWord(strValue , params.getUserLang());
                         }
                         if (strFillParams.equals("yes"))
                         {
                              strValue = new Template(hsParam).getTransContent(params.getReqObj() , params.getRespObj() , strValue);
                         }
                    }
                    catch (SQLException s)
                    {
                         ctr = intMaxRows;
                         break;
                    }
                    String strControl = tdesc.getFieldProp(strFName , TAG_CONTROL);
                    
                    // transfrom from XML to pdf, text, ...
                    String strEltTransf = tdesc.getControlItem(strFName , "transform");
                    String templateName = tdesc.getControlItem(strFName , "template");
                    SimpleHash shTransfrmXsl = null;
                    String strFormType = "";
                    if ((strControl.startsWith("xml:") && strEltTransf.equalsIgnoreCase("XSL")) && !templateName.equalsIgnoreCase(""))
                    {
                         Template template = new Template(templateName);
                         strFormType = template.getFormType();
                         shTransfrmXsl = new SimpleHash();
                         if (strFormType.equalsIgnoreCase(TAG_XSLFO))
                         {
                              shTransfrmXsl = new SimpleHash();
                              shTransfrmXsl.put("Name" , strFName);
                              shTransfrmXsl.put("UKFieldName" , tdesc.getUKField());
                              shTransfrmXsl.put("Template" , templateName);
                              shTransfrmXsl.put(TAG_REALVALUE , strValue);
                         }
                         else if (strFormType.equalsIgnoreCase("XSL"))
                         {
                              shTransfrmXsl.put("Name" , strFName);
                              shTransfrmXsl.put("UKFieldName" , tdesc.getUKField());
                              shTransfrmXsl.put("Template" , templateName);
                              shTransfrmXsl.put(TAG_REALVALUE , strValue);
                              shTransfrmXsl.put("Display" , tdesc.getControlItem(strFName , "display").toLowerCase());
                              shTransfrmXsl.put(TAG_VISIBLEVALUE , new XMLUtil().transform(strValue , template.getText()));
                         }
                    }
                    // translate from XML to HTML using clsXmlDesc
                    String strXmlEdit = params.getAParam(hsParam , TAG_XMLEDIT , "no");
                    String strEltEdit = tdesc.getControlItem(strFName , TAG_XMLEDIT);
                    String strEltEditV2 = tdesc.getControlItem(strFName , "EditorV2");
                    if ((strXmlEdit.equals("yes") || strEltEdit.equals("yes")) && (!strEltEditV2.equals("yes")) && strControl.startsWith("xml:"))
                    {
                         String strRoot = tdesc.getControlItem(strFName , "Root");
                         if (strRoot.equals("${Root}"))
                         {
                              strRoot = params.getRequestParam("Root" , "");
                         }
                         if (strRoot.equals(""))
                         {
                              int p1 = strValue.indexOf("<");
                              // if (p1 != -1) p1 = strValue.indexOf("<", p1 + 1);
                              int p2 = -1;
                              if (p1 != -1)
                                   p2 = strValue.indexOf(">" , p1);
                              if (p1 > -1 && p2 > p1 && (p2 - p1) <= 50)
                              {
                                   strRoot = strValue.substring(p1 + 1 , p2);
                              }
                         }
                         if (!strRoot.equals(""))
                         {
                              StringUtil stru = new StringUtil();
                              
                              clsXmlDesc xdesc = clsStaticData.objPool.getXmlDesc(strRoot);
                              xdesc.setPrefix("ecs:");
                              boolean ic = getAParam(hsParam , "ic" , TAG_FALSE).equalsIgnoreCase("true");
                              xdesc.setIncludeChildren(ic);
                              strValue = stru.replace(strValue , "&nbsp;" , "&#160;");
                              strValue = xdesc.refresh(strValue , strMode);
                              strValue = xdesc.getHTMLFromXML(strValue , strMode);
                         }
                    }
                    // /////////////////////////////////////////////
                    
                    htCur.put(strFName , strValue);
                    String strVal2 = strValue;
                    if (strControl.indexOf("raw:") == -1)
                    {
                         StringUtil stru = new StringUtil();
                         
                         strVal2 = stru.replace(strValue , "\"" , "&quot;");
                         if (!strMode.equals(TAG_QUERY) || blnProps)
                         {
                              strVal2 = stru.replace(strVal2 , "<" , "&lt;");
                              strVal2 = stru.replace(strVal2 , ">" , "&gt;");
                         }
                         if (params.getAParam(hsParam , "ProcessLF" , "no").equalsIgnoreCase("yes"))
                         {
                              strVal2 = stru.replace(strVal2 , "\r\n" , "<br/>");
                              strVal2 = stru.replace(strVal2 , "\n" , "<br/>");
                         }
                    }
                    record.put(clsStaticData.getOldName(strFName) , strVal2);
                    
                    // put html element to use with named columns
                    if (tdesc.getTableName() != "")
                    {
                         Hashtable<String, String> hsField = tdesc.getFields().get(strFName);
                         if (hsField != null && !strMode.equalsIgnoreCase(TAG_QUERY)
                                   && (!strMode.equalsIgnoreCase("show") || strDisplayMode.equalsIgnoreCase("controlled")))
                         {
                              HashtableParams htValues = new HashtableParams();
                              htValues.put(TAG_VALUE , strValue);
                              if (!bAccessRight)
                                   htValues.put("perm" , "no");
                              // String strTmp = tdesc.getHtmlElement(hsField,
                              // strValue, "", "", params.getUserLang());
                              String strTmp = tdesc.getHtmlElement(hsField , htValues , params.getUserLang());
                              record.put(strFName + "_html" , strTmp);
                         }
                    }
                    
                    // add quotes for alphanumeric keys
                    if (tdesc.getTableName() != "")
                    {
                         
                         // continue
                         if (strFName.equalsIgnoreCase(strKeyField))
                         {
                              strKeyValue = strValue;
                         }
                         Hashtable<String, String> hsField = tdesc.getFields().get(strFName);
                         String strMulti = "";
                         String strSep = "/;\n";
                         if (hsField != null)
                         {
                              strMulti = hsField.get("multi").toString();
                              if (hsField.get("separ") != null && !hsField.get("separ").toString().equals(""))
                              {
                                   strSep = hsField.get("separ").toString();
                              }
                         }
                         String strNewVal = "";
                         boolean resolveVisible = false;
                         boolean bIsLink = false;
                         SimpleSequence ssLnks = null;
                         String strTbl = null;
                         Map<String, String> realUKValue = new LinkedHashMap<>();
                         // get the values from the coded list
                         if ((strControl.startsWith("tra")))
                         {
                              strTbl = "";
                              strNewVal = clsStaticData.transKeyWord(strValue, CurrentESSession.getPreferedUserLanguage());
                              strValue = strNewVal;
                              strVal2 = strNewVal; 
                              record.put(clsStaticData.getOldName(strFName) , strNewVal);
                              
                         }
                         if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && strControl.startsWith("list"))
                         {
                              strTbl = "";
                              strNewVal = clsStaticData.getCodedListValues(tdesc , strFName , strValue);
                              record.put(clsStaticData.getOldName(strFName) + "_lbl" , strNewVal);
                              resolveVisible = true;
                         }
                         if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE)) && (strControl.startsWith("link")
                                   || strControl.startsWith("thes") || strControl.startsWith("tm") || strControl.startsWith("typoAtt")))
                         {
                              strTbl = tdesc.getControlItem(strFName , TAG_TABLENAME);
                              strNewVal = clsStaticData.getInstance().getKeyValues(tdesc , strFName , strValue , params.getUserLang() , hshCache ,
                                        false , params.getTransFields().containsKey(strFName.toUpperCase()) , realUKValue);
                              record.put(clsStaticData.getOldName(strFName) + "_lbl" , strNewVal);
                              resolveVisible = true;
                              bIsLink = true;
                         }
                         if ((strLinkType.equals("both") || strLinkType.equals(TAG_VALUE))
                                   && (strControl.startsWith("prf") && strValue != null && strValue.length() > 0))
                         {
                              
                              try
                              {
                                   
                                   ESPRF esprf = (ESPRF) URISolver.resolve(strValue);
                                   prfProfileAPI prfProfile = new prfProfileAPI(esprf);
                                   strNewVal = prfProfile.profile().getProfileLabel();
                                   record.put(clsStaticData.getOldName(strFName) + "_lbl" , strNewVal);
                                   SimpleHash sh = new SimpleHash();
                                   sh.put(TAG_REALVALUE , strValue);
                                   sh.put(TAG_VISIBLEVALUE , strNewVal);
                                   String sDB = tdesc.getControlItem(strFName , TAG_DBNAME);
                                   if ((null == sDB) ? (true) : (sDB.equals("")))
                                   {
                                        sDB = clsStaticData.dPortalDBName;
                                   }
                                   sh.put(TAG_DBNAME , sDB);
                                   ssLnks = new SimpleSequence();
                                   ssLnks.add(sh);
                              }
                              catch (Exception e)
                              {
                                   clsStaticData.tra.error(e.getMessage() , e);
                                   
                              }
                              
                         }
                         // rebonds
                         boolean bResolveLink = false;
                         if (bIsLink)
                         {
                              bResolveLink = true;
                              ControlGeneric control = tdesc.getControlStartWith(strFName , "link");
                              if (control != null)
                              {
                                   String sRetFld = control.getParameter("ReturnField");
                                   String sTbl = control.getParameter("TableName");
                                   String sDb = control.getParameter("DBName");
                                   TableDesc tlinkdesc = new TableDesc(sDb , sTbl);
                                   bResolveLink = tlinkdesc.getUKField().equalsIgnoreCase(sRetFld);
                              }
                         }
                         if (strValue != null && (!strValue.equals(strNewVal) || bResolveLink) && resolveVisible)
                         {
                              String displayType = getAParam(hsParam , "DisplayMode" , "");
                              ssLnks = new SimpleSequence();
                              if (strNewVal != null)
                              {
                                   int j = 0;
                                   List<String> values = tdesc.getValues(strFName , strValue);
                                   List<String> labels = tdesc.getValues(strFName , strNewVal);
                                   if ((realUKValue != null) && (realUKValue.size() > 0))
                                   {
                                        values = new ArrayList<>();
                                        labels = new ArrayList<>();
                                        
                                        MiscTool.mapToStringVectors(realUKValue , values , labels);
                                   }
                                   for (String realvalue : values)
                                   {
                                        String label = "";
                                        if (j < labels.size())
                                        {
                                             label = labels.get(j++);
                                        }
                                        SimpleHash sh = new SimpleHash();
                                        sh.put(TAG_REALVALUE , realvalue);
                                        String strHtmlLabel;
                                        if (displayType.equalsIgnoreCase("DisplayCode") && strControl.startsWith("list"))
                                        {
                                             strHtmlLabel = clsStaticData.getCodedListValues(tdesc , strFName , realvalue);
                                        }
                                        else
                                        {
                                             strHtmlLabel = clsStaticData.getHtmlLabel(tdesc , strFName , realvalue , label);
                                        }
                                        
                                        sh.put(TAG_VISIBLEVALUE , strHtmlLabel);
                                        if (params.getTransFields().containsKey(strFName.toUpperCase()))
                                        {
                                             strNewVal = clsStaticData.transKeyWord(strNewVal , params.getUserLang());
                                        }
                                        
                                        sh.put(TAG_TABLENAME , strTbl);
                                        String sDB = tdesc.getControlItem(strFName , TAG_DBNAME);
                                        if ((null == sDB) ? (true) : (sDB.equals("")))
                                        {
                                             sDB = clsStaticData.dPortalDBName;
                                        }
                                        sh.put(TAG_DBNAME , sDB);
                                        ssLnks.add(sh);
                                   }
                              }
                              // /rebonds
                         }
                         // prepapre item list if the field is multi-valued
                         SimpleSequence slItems = null;
                         if (strMulti.equalsIgnoreCase(TAG_CHECKED) && !strValue.equals(""))
                         {
                              StringTokenizer stkItems = new StringTokenizer(strValue , strSep);
                              slItems = new SimpleSequence();
                              while (stkItems.hasMoreTokens())
                              {
                                   slItems.add(stkItems.nextToken());
                              }
                              record.put(clsStaticData.getOldName(strFName) + "_items" , slItems);
                         }
                         // prepapre label list if the field is multi-valued
                         SimpleSequence slLabels = null;
                         if (strMulti.equalsIgnoreCase(TAG_CHECKED) && !strNewVal.equals(""))
                         {
                              StringTokenizer stkItems = new StringTokenizer(strNewVal , strSep);
                              slLabels = new SimpleSequence();
                              while (stkItems.hasMoreTokens())
                              {
                                   slLabels.add(stkItems.nextToken());
                              }
                              record.put(clsStaticData.getOldName(strFName) + "_labels" , slLabels);
                         }
                         // if generic mode or FieldProps = yes then prepare all
                         // field properties
                         if (blnProps && i <= nbr && hsField != null)
                         {
                              SimpleHash field = new SimpleHash();
                              Enumeration<String> enumObj = hsField.keys();
                              while (enumObj.hasMoreElements())
                              {
                                   String strPropName = enumObj.nextElement();
                                   String strPropValue = hsField.get(strPropName);
                                   if (strPropName.equals("group"))
                                   {
                                        strPropValue = clsStaticData.transKeyWord(strPropValue , strLang);
                                   }
                                   if (clsStaticData.getInstance().getParamValue(TAG_FIELDDESC).equalsIgnoreCase("dico")
                                             && strPropName.equals("desc"))
                                   {
                                        strPropValue = clsStaticData.transKeyWord(strPropValue , params.getUserLang() , strPropValue);
                                   }
                                   if (strPropName.equalsIgnoreCase(TAG_CONTROL) && strPropValue.startsWith("details:"))
                                   {
                                        ControlGeneric cg = new ControlGeneric("details" , strPropValue);
                                        String identMode = cg.getParameter("IdentMode");
                                        field.put("IdentMode" , identMode);
                                   }
                                   field.put(strPropName , strPropValue);
                                   if (ctr == 1 && strPropName.equalsIgnoreCase("desc"))
                                   {
                                        slDescs.add(strPropValue);
                                   }
                              }
                              // tri sur colonnes
                              if ((1 == ctr) && (sFieldDescType.equalsIgnoreCase(TAG_FIELDDESC2)))
                              {
                                   SimpleHash sh = new SimpleHash();
                                   Object o;
                                   String sName = "" , sDesc = "";
                                   if (null != (o = hsField.get("name")))
                                        sName = o.toString();
                                   if (null != (o = hsField.get("desc")))
                                   {
                                        sDesc = o.toString();
                                        if (clsStaticData.getInstance().getParamValue(TAG_FIELDDESC).equalsIgnoreCase("dico"))
                                        {
                                             sDesc = clsStaticData.transKeyWord(sDesc , params.getUserLang() , sDesc);
                                        }
                                   }
                                   sh.put("Name" , sName);
                                   sh.put("Description" , sDesc);
                                   if (sorts != null)
                                   {
                                        sh.put(TAG_SORTTYPE , sorts.getSortType(sName));
                                   }
                                   ssDesc2.add(sh);
                              } // if
                              if (slItems != null)
                              {
                                   field.put("field_items" , slItems);
                              }
                              
                              if (strControl.startsWith("list") && !strNewVal.equals("") && strValue.equals(strNewVal))
                              {
                                   
                                   if (tdesc.isMulti(strFName))
                                   {
                                        String sep = tdesc.getSeparator(strFName);
                                        String[] vals = strNewVal.split("\\" + sep);
                                        strNewVal = "";
                                        for (String val : vals)
                                        {
                                             if (strNewVal.length() > 0)
                                             {
                                                  strNewVal += sep;
                                             }
                                             strNewVal += clsStaticData.transKeyWord(val , params.getUserLang());
                                        }
                                   }
                                   else
                                   {
                                        strNewVal = clsStaticData.transKeyWord(strNewVal , params.getUserLang());
                                   }
                                   field.put(TAG_VALUE , strValue);
                                   field.put(TAG_LABEL , strNewVal);
                              }
                              else
                              {
                                   field.put(TAG_VALUE , strVal2);
                                   if (!strNewVal.equals(""))
                                   {
                                        field.put(TAG_LABEL , strNewVal);
                                   }
                              }
                              
                              // rebonds (debut)
                              if (null != ssLnks)
                              {
                                   field.put("links" , ssLnks);
                                   field.put("links_needsHref" , bIsLink);
                              }
                              // rebonds (fin)
                              if (strFormType.equalsIgnoreCase("XSL"))
                              {
                                   field.put("xmlToXsl" , shTransfrmXsl);
                              }
                              if (strFormType.equalsIgnoreCase(TAG_XSLFO))
                              {
                                   field.put("xmlToPdf" , shTransfrmXsl);
                              }
                              
                              HashtableParams htValues = new HashtableParams();
                              if (strMode.equals("show") || strMode.equals(TAG_UPDATE))
                              {
                                   if (rule == null)
                                   {
                                        rule = gda.getRule(tdesc , ukvalue);
                                   }
                                   if (rule != null)
                                   {
                                        LevelsAuthorities las = gda.getLevelsAuthorities(rule , strFName ,
                                                  es.cls.rps.rule.LevelsAuthorities.Mode.valueOf(strMode.toUpperCase()));
                                        if (las != null)
                                        {
                                             Element eltAuthorities = las.toJDOM();
                                             @SuppressWarnings("deprecation")
                                             // SuppressWarningsFreeMarker
                                             TemplateModel mdRp = new freemarker.ext.jdom.NodeListModel(new Document(eltAuthorities));
                                             field.put("rpproperty" , mdRp);
                                             field.put(TAG_VALUE , " ");
                                             field.put("hasViewHTMLElemnt" , "true");
                                        }
                                        
                                   }
                              }
                              if (strMode.equals(TAG_QUERY))
                              {
                                   if ((strControl.startsWith("rpinput") || strControl.startsWith("rpoutput") || strControl.startsWith("rplabel"))
                                             && !strValue.equals(""))
                                   {
                                        Authority authority = gda.getAuthority(strValue);
                                        try
                                        {
                                             field.put(TAG_VALUE , authority.getVisibleLabel());
                                        }
                                        catch (Exception e)
                                        {
                                             clsStaticData.tra.error(e.getMessage() , e);
                                        }
                                        
                                   }
                                   if ((strControl.startsWith("rpalias") && !strValue.equals("")))
                                   {
                                        RuleAttribute ra = gda.getRuleAttribute(strValue);
                                        if (ra != null)
                                        {
                                             field.put(TAG_VALUE , ra.getLabel());
                                        }
                                   }
                              }
                              
                              if (!strMode.equalsIgnoreCase(TAG_QUERY)
                                        && (!strMode.equalsIgnoreCase("show") || strDisplayMode.equalsIgnoreCase("controlled")))
                              {
                                   // HashtableParams htValues = new HashtableParams();
                                   htValues.put(TAG_VALUE , strValue);
                                   htValues.put(strFName + "_lbl" , strNewVal);
                                   if (strNewVal.length() == 0)
                                   {
                                        strNewVal = strVal2;
                                   }
                                   htValues.put(TAG_LABEL , strNewVal);
                                   if (!bAccessRight)
                                        htValues.put("perm" , "no");
                                   String strTmp = tdesc.getHtmlElement(hsField , htValues , params.getUserLang());
                                   // String strTmp = tdesc.getHtmlElement(hsField,
                                   // strValue, "", strNewVal, params.getUserLang());
                                   // execute all internal includes
                                   
                                   ControlGeneric cg = tdesc.getControlEquals(strFName , "xml" , "html");
                                   if (cg == null)
                                   { // HCL
                                     // 12-06-2002
                                        while (strTmp.indexOf(Template.ConstantesTemplate.INCBEG) != -1)
                                        {
                                             strTmp = new Template(hsParam).execIncludes(strTmp , params.getReqObj() , params.getRespObj());
                                        }
                                        ControlGeneric cgrp = tdesc.getControlStartWith(strFName , "rp");
                                        if (cgrp != null)
                                        {
                                             strTmp = new Template().processByFM(field , strTmp);
                                        }
                                   }
                                   
                                   field.put("htmlElement" , strTmp);
                              }
                              if (null != htVer)
                              {
                                   String sVerVal;
                                   sVerVal = htVer.get(strFName.toUpperCase());
                                   if (null != sVerVal)
                                   {
                                        if (!sVerVal.equals(strValue))
                                        {
                                             if (sVerVal.equals(""))
                                             {
                                                  field.put("csDiff" , "plus");
                                             }
                                             else if (strValue.equals(""))
                                             {
                                                  field.put("csDiff" , "minus");
                                             }
                                             else
                                             {
                                                  field.put("csDiff" , "changed");
                                             }
                                        }
                                   }
                              }
                              
                              slFields.add(field);
                              record.put(strFName + "_att" , field);
                              field = null;
                         }
                         
                    }
               } // --- End for columns
               
               // Add the docs count for this record
               String addCount = params.getAParam(hsParam , "DocCount" , tdesc.getDocuments());
               boolean firstDocUri = params.getAParam(hsParam , "FirstDocUri" , "no").equalsIgnoreCase("yes");
               if (tdesc.getDocuments().equalsIgnoreCase("yes") && addCount.equalsIgnoreCase("yes") && ukvalue.length() > 0)
               {
                    
                    int count = 0;
                    String uri = null;
                    ESDocAPI doc = null;
                    try
                    {
                         ESDocRecordAPI docrecord = new ESDocRecordAPINoCheck(tdesc.getDBName() , tdesc.getTableName() , ukvalue);
                         List<ESDocAPI> docs = docAPiManager.list(docrecord , ESDocAPI.RIGHT_VIEW , categoryFilter);
                         count = docs.size();
                         
                         if (firstDocUri && count > 0)
                         {
                              doc = docs.get(0);
                              uri = doc.getLatestRevision().getURIGETDOCS().toEncodedURI();
                         }
                    }
                    catch (Exception e)
                    {
                         clsStaticData.tra.error(e.getMessage() , e);
                    }
                    record.put("DocCount" , new Integer(count));
                    if (uri != null && uri.length() > 0)
                    {
                         record.put("FirstDocUri" , uri);
                         @SuppressWarnings("deprecation")
                         // SuppressWarningsFreeMarker
                         TemplateModel mdFirstDoc = new freemarker.ext.jdom.NodeListModel(new Document(doc.toXML(false)));
                         
                         record.put("FirstDoc" , mdFirstDoc);
                    }
               }
               
               String addVerified = params.getAParam(hsParam , "Verified" , "");
               if (addVerified.equalsIgnoreCase("yes") && ukvalue.length() > 0)
               {
                    RecordSigner recordSigner = new RecordSigner(tdesc.getDBName() , tdesc.getDBTable() , ukvalue);
                    VerifyState verify = recordSigner.getVerifiedState();
                    record.put("verified" , verify.getStatusCode());
                    
                    SimpleSequence slVerifiedErrors = new SimpleSequence();
                    es.cls.core.db.RecordSigner.VerifyState.Error[] errors = verify.getErrors();
                    for (int i = 0; i < errors.length; i++)
                    {
                         SimpleHash error = new SimpleHash();
                         error.put("type" , errors[i].getTypeCode());
                         error.put("message" , errors[i].getLocalizeMessage());
                         slVerifiedErrors.add(error);
                    }
                    record.put("verifiedErrors" , slVerifiedErrors);
               }
               
               record.put("csRow" , new Integer(rs.getRow()).toString());
               record.put("fields" , slFields);
               slFields = null;
               if (!strKeyField.equals("") && !strKeyValue.equals(""))
               {
                    shRoot.put(strKeyValue , record);
               }
               
               records.add(record);
               if (ukvalue != null && ukvalue.length() > 0)
               {
                    keys.put(ukvalue , record);
               }
               
               record = null;
          } // --- End while rs.nect()
          
          // get occurences result
          if (occDbname.length() > 0 && occTablename.length() > 0)
          {
               HashMap<String, String> occHash = Links.getLinkedOccurencesCounts(occDbname , occTablename , occFieldName , tdesc , occKeys);
               occKeys.rewind();
               String key = occKeys.getKey();
               int i = 0;
               Integer count = null;
               while (key.length() > 0)
               {
                    SimpleHash tmdl = (SimpleHash) records.get(i++);
                    if (occHash != null)
                    {
                         count = null;
                         String occCount = occHash.get(key);
                         if (occCount != null)
                         {
                              count = Integer.valueOf(occCount);
                         }
                         else
                         {
                              count = new Integer(0);
                         }
                    }
                    else
                    {
                         count = new Integer(-1);
                    }
                    tmdl.put("UniqueKeyValue_Occ" , String.valueOf(count));
                    key = occKeys.getKey();
               }
          }
          
          // ///////////////////
          // control details //
          // ///////////////////
          if (strMode.equals("show") || strMode.equals(TAG_UPDATE) || strMode.equals(TAG_QUERY))
          {
               Collection<String> ks = keys.keySet();
               
               String sFieldList = hsParam.getString(TAG_FIELDLIST);
               DetailsManager dm = new DetailsManager(tdesc);
               List<Details> fieldsDetails = dm.getDetails(ks , strMode , sFieldList);
               
               for (Details details : fieldsDetails)
               {
                    Element eltdetails = details.toJDOM();
                    @SuppressWarnings("deprecation")
                    // SuppressWarningsFreeMarker
                    TemplateModel mdDetails = new freemarker.ext.jdom.NodeListModel(eltdetails.getChildren());
                    
                    SimpleHash record = keys.get(details.getCode());
                    SimpleHash field = (SimpleHash) record.get(details.getFieldName() + "_att");
                    if (field != null)
                    {
                         field.put(eltdetails.getName() , mdDetails);
                    }
               }
          }
          
          shRoot.put(strRS , records);
          
          /*
           * DMS add extra ContentTypeFields
           * 
           */
          
          SimpleSequence extraContentTypeFields = null;
          try
          {
               String extraContentTypeId = getAParam(hsParam , "extraContentTypeFields" , "");
               if (!StringUtils.isEmpty(extraContentTypeId))
               {
                    DmsContentTypeObject contentType = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(extraContentTypeId);
                    
                    extraContentTypeFields = new SimpleSequence();
                    
                    TableDesc contentTable = DmsStaticData.getInstance().getDmsTablesMap().get(contentType.getTableId());
                    SimpleHash sh = null;
                    String fieldValue;
            		String destContentTypeId = extraContentTypeId;
            		
            		DmsContentTypeObject desContentType =  DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap().get(destContentTypeId);
            		contentTable = DmsStaticData.getInstance().getDmsTablesMap().get(desContentType.getTableId());
            		String field = "";
                    for (EsDbField esField : contentTable.getMinFields())
                    {
                    	 field = esField.getName();
                         sh = new SimpleHash();
                         
                         sh.put("NAME" , field);
                         sh.put("F_NAME" , field);
                         sh.put("F_DESC" , field);
                         sh.put("F_DESC_TR" , clsStaticData.transKeyWord(field , CurrentESSession.getPreferedUserLanguage()));
                         extraContentTypeFields.add(sh);
                    }
                    
                    shRoot.put("extraContentTypeFields" , extraContentTypeFields);
                    
               }
          }
          catch ( Exception e)
          
          
          {
               throw new DMSException(DMS_ERROR.FIELD_ERROR , e);
          }
          
          /*
           * Create The DMS Views Fields needed
           * 
           */
          
          SimpleSequence ssDmsViewFields = null;
          SimpleSequence detailsViews = null;
          
          NodePropertiesDBObject nodeProp = null;
          try
          {
               ssDmsViewFields = new SimpleSequence();
               String view = getAParam(hsParam , "viewId" , "");
               String folderId = getAParam(hsParam , "folderId" , "");
               
               System.out.println(hsParam);
               
               nodeProp = new DMSFolderObjects(DMSService.DBName).getNodeProperties(folderId);
               HashMap<String, String> allFields = new HashMap<String, String>();
               ObjectList<DmsViewFieldsDBObject> viewFields = DmsViewFieldsDBObject.getNodeViews(view);
               
               DmsContentTypeManager dmsContentTypeManagerObject = new DmsContentTypeManager();
               ConcurrentHashMap<String, TableDesc> dmsTableMap = DmsStaticData.getInstance().getDmsTablesMap();
               
               for (DmsNodeContentTypeViewObject contentType : dmsContentTypeManagerObject.getNodeContenTypeSelected(folderId))
               {
                    TableDesc tableDesc = dmsTableMap.get(contentType.getTableId());
                    List<EsDbField> minfields = tableDesc.getMinFields();
                    
                    for (EsDbField field : minfields)
                    {
                         allFields.put(field.getName() , field.getDesc());
                    }
                    
                    if(contentType.getType().equals(DmsContentTypeManager.CONTENT_OBJECT_TYPE.DOCUMENT))
                    {
                    	tableDesc = new TableDesc(DMSService.DBdPortalName, "CSDOCS");
                        minfields = tableDesc.getMinFields();
                        
                        for (EsDbField field : minfields)
                        {
                             allFields.put( "DCS_"+field.getName() , field.getDesc());
                        }
                    }
               }
               TableDesc tableDesc = dmsTableMap.get("HDSDATALST");
               List<EsDbField> minfields = tableDesc.getMinFields();
               
               for (EsDbField field : minfields)
               {
                    allFields.put( "HDT_"+field.getName() , field.getDesc());
               }

               SimpleHash sh = null;
               
               String fieldValue = "";
               detailsViews = new SimpleSequence();
               for (DmsViewFieldsDBObject viewField : viewFields)
               {
                    sh = new SimpleHash();
                    
                    if(viewField.getAttribute(DmsViewFieldsDBObject.TABLE.TABLENAME).equals(hdsTools.T_HDSDATALST.TableName))
                    {
                        fieldValue = "HDT_"
                                + viewField.getAttribute(DmsViewFieldsDBObject.TABLE.FIELD);                    	
                    }
                    else if(viewField.getAttribute(DmsViewFieldsDBObject.TABLE.TABLENAME).equals(CSDOCS.TABLENAME))
                    {
                        fieldValue = "DCS_"
                                + viewField.getAttribute(DmsViewFieldsDBObject.TABLE.FIELD);                    	
                    }
                    else
                    {
                    	fieldValue = viewField.getAttribute(DmsViewFieldsDBObject.TABLE.FIELD).toString();
                    }

                    
                    if (allFields.containsKey(fieldValue))
                    {
                         sh.put("NAME" , viewField.getAttribute(DmsViewFieldsDBObject.TABLE.TABLENAME));
                         sh.put("F_NAME" , fieldValue);
                         sh.put("F_DESC" , allFields.get(fieldValue));
                         sh.put("F_DESC_TR" , clsStaticData.transKeyWord(allFields.get(fieldValue) , CurrentESSession.getPreferedUserLanguage()));
                         if (viewField.getTarget().equals(DmsViewFieldsDBObject.TARGETS.BOTH)
                                   || viewField.getTarget().equals(DmsViewFieldsDBObject.TARGETS.GRID))
                         {
                              ssDmsViewFields.add(sh);
                         }
                    }
                    
                    if (viewField.getTarget().equals(DmsViewFieldsDBObject.TARGETS.BOTH)
                              || viewField.getTarget().equals(DmsViewFieldsDBObject.TARGETS.DETAIL))
                    {
                         sh.put("DetailName" , fieldValue);
                         
                         detailsViews.add(sh);
                    }
                    
               }
               
               shRoot.put("viewFields" , ssDmsViewFields);
               shRoot.put("detailsFields" , detailsViews);
               
               System.out.println(shRoot);
          }
          catch (Exception e)
          
          {
               throw new DMSException(DMS_ERROR.FIELD_ERROR , e);
          }
          
          /*
           * IF ssDesc2 is empty then fill it because we need the headers even when no data is returned
           */
          
          /* Object command = hsParam.get("command"); */
          Vector<String> uniqnessList = new Vector<String>();
          
          String tableNameHeaders = getAParam(hsParam , "TableNamesHeaders" , "");
          ssDesc2 = new SimpleSequence();
          if (ssDesc2 != null && !StringUtils.isEmpty(tableNameHeaders))
          {
               
               // Empty the sequence before start
               if (ssDesc2.size() != 0)
               {
                    ssDesc2 = new SimpleSequence();
               }
               
               String[] tableNameHeadersTab = MiscTool.stringToTabString(tableNameHeaders , ",");
               
               // DBObject dmsObj = new DBObject(DMSService.DBName,"")
               for (String table : tableNameHeadersTab)
               {
                    TableDesc tableDesc = null;
                    if (table.equals("CSDOCS") || table.equals("CSBAMLOG")|| table.equals("CSVERSIONS"))
                         tableDesc = new TableDesc("dPortal" , table); // to Fix
                    else
                         tableDesc = new TableDesc(DMSService.DBName , table);
                    List<EsDbField> tableMinFields = tableDesc.getMinFields();
                    if (tableMinFields != null)
                    {
                         for (int i = 0; i < tableMinFields.size(); i++)
                         {
                              Object obj = null;
                              SimpleHash sh = new SimpleHash();
                              String name = StringUtils.EMPTY;
                              String desciption = StringUtils.EMPTY;
                              
                              obj = tableMinFields.get(i).getName();
                              if (obj != null)
                              {
                                   name = obj.toString();
                                   
                                   obj = tableDesc.getFieldProp(name , TAG_CONTROL);
                                   if (obj != null && obj.toString() != null && StringUtils.isNotEmpty(obj.toString()))
                                   {
                                        String control = obj.toString();
                                        
                                        if (control.toUpperCase().contains("DT:HIDE"))
                                        {
                                             sh.put("Hidden" , "true");
                                        }
                                        
                                   }
                              }
                              obj = tableMinFields.get(i).getDesc();
                              if (obj != null)
                              {
                                   desciption = clsStaticData.transKeyWord(obj.toString() , params.getUserLang() , obj.toString());
                              }
                              
                              if (!uniqnessList.contains(name) && name != null && desciption != null && StringUtils.isNotEmpty(name)
                                        && StringUtils.isNotEmpty(desciption))
                              {
                                   uniqnessList.add(name);
                                   sh.put("TableName" , tableDesc.getDBTable());
                                   sh.put("Name" , name);
                                   sh.put("S_Name" , tableDesc.getDBTable() + "^" + name); // TODO
                                                                                           // MAKE
                                                                                           // IT
                                                                                           // DYNAMIC
                                   sh.put("Description" , desciption);
                                   ssDesc2.add(sh);
                              }
                         }
                    }
               }
               
          }
          
          shRoot.put(TAG_FIELDDESC , slDescs);
          // if (sFieldDescType.equalsIgnoreCase(TAG_FIELDDESC_TYPE))
          shRoot.put(hsParam.getString(TAG_FIELDDESC_TYPE) , ssDesc2);
          try
          {
               if (!rs.isAfterLast())
               {
                    intLastRec = rs.getRow();
               }
          }
          catch (Exception e)
          {
               clsStaticData.tra.error("isAfterLast() : " + e.getMessage() , e);
          }
          
          if (doBasicPaging)
          {
               shRoot = addFMPagingDatas(shRoot , hsParam , strRS , maxRows , currentPage);
          }
          
          shRoot.put(strRS + "_FirstRecNbr" , new Integer(intFirstRec));
          shRoot.put(strRS + "_LastRecNbr" , new Integer(intLastRec));
          shRoot.put(strRS + "_NumberOfRecords" , new Integer(intRecNbr));
          shRoot.put("Page" , params.getRequestParam("Page" , "1"));
          shRoot.put(strRS + "_CurrentPage" , String.valueOf(currentPage));
          
          shRoot.put(strRS + "_MaxRows" , String.valueOf(maxRows));
          shRoot.put(strRS + "_ProfileURI" , hsParam.getString(TAG_PROFILEURI));
          
     }
     
     /**
      * add pagind data to shRoot, if pagind enabled
      * 
      * @param shRoot
      * @param hsParam
      * @param intFirstRec
      * @param rsName
      * @return shRoot array with paging data
      */
     private SimpleHash addFMPagingDatas(SimpleHash shRoot, HashtableParams hsParam, String rsName, int maxRows, int currentPage)
     {
          
          SimpleHash sh = shRoot;
          Integer intRecCount = (Integer) hsParam.get(TAG_RECCOUNT);
          int intRC = 0;
          if (intRecCount != null)
          {
               intRC = intRecCount.intValue();
          }
          if (intRC > 0)
          {
               SimpleSequence slPages = new SimpleSequence();
               int intPageCnt = ((intRC - 1) / maxRows) + 1;
               // int intCurPage = (intFirstRec / maxRows) + 1;
               int intCurPage = currentPage;
               int intFirstVisible = intCurPage - 10;
               int intLastVisible = intCurPage + 10;
               for (int i = 1; i <= intPageCnt; i++)
               {
                    if ((i >= intFirstVisible && i <= intLastVisible) || i == 1 || i == intPageCnt)
                    {
                         SimpleHash shPage = new SimpleHash();
                         shPage.put("PageNbr" , i + "");
                         shPage.put("LastRecNbr" , ((i - 1) * maxRows + 1) + "");
                         slPages.add(shPage);
                    }
               }
               sh.put(rsName + "_Pages" , slPages);
          }
          sh.put(rsName + "_RecordCount" , new Integer(intRC));
          
          return sh;
     }
     
     public void processUKValue(clsParams params, HashtableParams hsParam, TableDesc tdesc, String strMode, String ukvalue, SimpleHash record)
               throws ESException, SQLException, Exception, ESURIException, JDOMException, IOException
     {
          String strUser = params.getSessionValue(TAG_USERCODE , clsStaticData.getGuestUserCode());
          if (strMode.equals(TAG_UPDATE) && !LockManager.getInstance().lock(strUser , tdesc.getDBName() , tdesc.getDBTable() , ukvalue))
          {
               throw new ESException("LockedRecord" , null);
          }
          // get annotations
          if (params.getAParam(hsParam , "Annot" , "no").equals("yes"))
          {
               URIAnnotations ann = new URIAnnotations();
               String strAnnot = ann.listAPI(URISolver.resolve(ESDB.toURI(tdesc.getDBName() , tdesc.getDBTable() , ukvalue)));
               Template tmpl = new Template();
               tmpl.xmlToFreeMarker(strAnnot , "Annotations" , record);
          }
          
          // get links
          if (params.getAParam(hsParam , "Links" , "no").equals("yes"))
          {
               String uri = "";
               String prfuri = hsParam.getString(TAG_PROFILEURI);
               if (prfuri != null && prfuri.length() > 0 && !prfuri.equals("null"))
               {
                    ESPRF esprf = (ESPRF) URISolver.resolve(prfuri);
                    prfProfileAPI prfProfile = new prfProfileAPI(esprf);
                    String sPrfDBName = prfProfile.profile().getProfileDBName();
                    String sProfileCode = prfProfile.profile().getProfileCode();
                    String sListId = ukvalue;
                    uri = ESPRF.toURI(sPrfDBName , sProfileCode , sListId);
               }
               else
               {
                    uri = ESDB.toURI(tdesc.getDBName() , tdesc.getDBTable() , ukvalue);
               }
               ESURILinks uriLinks = new ESURILinks(uri , false);
               String strLinks = uriLinks.listLinks();
               Template tmpl = new Template();
               tmpl.xmlToFreeMarker(strLinks , "Links" , record);
          }
          
     }
     
     private String getUKValue(TableDesc tdesc, ResultSetMetaData rsmd, ResultSet rs) throws Exception
     {
          String ukvalue = "";
          int nbr = rsmd.getColumnCount();
          for (int i = 1; i <= nbr; i++)
          {
               String strFName = rsmd.getColumnLabel(i);
               if ((strFName.equalsIgnoreCase(tdesc.getUKField()) || strFName.equalsIgnoreCase(TAG_CSUKFIELD)))
               {
                    ukvalue = rs.getString(i);
               }
          }
          return ukvalue;
     }
     
     /**
      * Filters and keys list combinaison remove key from list if it doesn't verify Filter parameter.
      *
      * @param params
      *             clsParams instance
      * @param strDBName
      *             Database Name
      * @param strTableName
      *             Table name
      * @param strKeys
      *             keys list
      * @return Keys list modified
      */
     public static String getFilteredKeys(clsParams params, String strDBName, String strTableName, String strKeys)
     {
          return getFilteredKeys(params , strDBName , strTableName , strKeys , null , "");
     }
     
     /**
      * Filters and keys list combinaison remove key from list if it doesn't verify Filter parameter.
      *
      * @param params
      *             clsParams instance
      * @param strDBName
      *             Database Name
      * @param strTableName
      *             Table name
      * @param strKeys
      *             keys list
      * @param objProfile
      *             Profile instance or null
      * @param sContextPrf
      *             Context
      * @return Keys list modified
      */
     public static String getFilteredKeys(clsParams params, String strDBName, String strTableName, String strKeys, prfProfileAPI objProfile,
               String sContextPrf)
     {
          return ESASQL.getFilteredKeys(params , strDBName , strTableName , strKeys , objProfile , sContextPrf);
          
     }
     
     /**
      * @param params
      *             clsParams instance
      * @param strDBName
      *             Database Name
      * @param strTableName
      *             Table name
      * @param strCommand
      *             SQL command
      * @return SQL command with filter SQL parameter
      */
     public static String getFilteredCommand(clsParams params, String strDBName, String strTableName, String strCommand)
     {
          return getFilteredCommand(params , strDBName , strTableName , strCommand , null , "");
     }
     
     /**
      * @param params
      *             clsParams instance
      * @param strDBName
      *             Database Name
      * @param strTableName
      *             Table name
      * @param strCommand
      *             SQL command
      * @param objProfile
      *             Profile instance or null
      * @param sContextPrf
      *             Context
      * @return SQL command with filter SQL parameter
      */
     public static String getFilteredCommand(clsParams params, String strDBName, String strTableName, String strCommand, prfProfileAPI objProfile,
               String sContextPrf)
     {
          return ESASQL.getFilteredSQLQuery(params , strDBName , strTableName , strCommand , objProfile , sContextPrf);
     }
     
     private int getRecCount(String strTableName, HashtableParams hsParam, TableDesc tdesc, String strCommand, List<Field> parameters)
               throws Exception
     {
          int intRecCount = 0;
          ResultSet rsCnt = null;
          try
          {
               String strCount = getAParam(hsParam , "Count" , "");
               
               if (tdesc.getRecordsPaging().equals("no"))
               {
                    strCount = tdesc.getRecordsPaging();
               }
               
               DBUtil dbData = (DBUtil) hsParam.get(TAG_DBDATA);
               if (strCount.equalsIgnoreCase("DistinctCount"))
               {
                    String sFN , sTN , sSql;
                    int pos , cnt = 0;
                    sFN = getAParam(hsParam , "FieldName" , "");
                    sTN = getAParam(hsParam , TAG_TABLENAME , "");
                    pos = strCommand.indexOf("where");
                    if (!sFN.equals("") && !sTN.equals("") && 0 <= pos)
                    {
                         sSql = "select distinct(" + sFN + ") as VALUE from " + sTN + " " + strCommand.substring(pos);
                         clsStaticData.tra.debug("+++ sSql=" + sSql); // -debug
                         try
                         {
                              rsCnt = dbData.execQueryPrepareStatement(strTableName , sSql , parameters);
                         }
                         catch (Exception ex)
                         {}
                         if (null != rsCnt)
                         {
                              while (rsCnt.next())
                              {
                                   cnt++;
                              }
                         }
                         else
                         {
                              clsStaticData.tra.debug("+++ rsCnt==null\n+++ sSql=" + sSql); // -debug
                         }
                         DBUtil.closeRS(rsCnt);
                         rsCnt = null;
                         intRecCount = cnt;
                    }
                    else
                    {
                         clsStaticData.tra.debug("+++ sFN=" + sFN + " sTN=" + sTN); // -debug
                    }
               }
               else if ((!strCount.equals("") && !strCount.equalsIgnoreCase("no")))
               {
                    String strSql = "";
                    if (strCount.equalsIgnoreCase("yes"))
                    {
                    	if(strCommand.toLowerCase().indexOf("union") != -1) { // avoid order by in sql server
                    		
                    		int p = strCommand.toLowerCase().indexOf(" from ");
                            int p2 = strCommand.toLowerCase().indexOf("order by ");
                            int p3 = strCommand.toLowerCase().indexOf("union ");
                            if (p != -1)
                            {
                                 if (p2 == -1)
                                 {
                                      strSql = "Select count(*) from ( " + strCommand + " ) tbl";
                                 }
                                 else
                                 {
                                	 if(p2>p3)
                                		 strSql = "Select count(*) from ( " + strCommand.substring(0 , p2)+ " ) tbl";
                                	 else
                                		 strSql = "Select count(*) from ( " + strCommand + " ) tbl";
                                 }
                            } 
                    		
                    		
                    	}else {
                    		int p = strCommand.toLowerCase().indexOf(" from ");
                            int p2 = strCommand.toLowerCase().indexOf("order by ");
                            if (p != -1)
                            {
                                 if (p2 == -1)
                                 {
                                      strSql = "Select count(*) " + strCommand.substring(p);
                                 }
                                 else
                                 {
                                      strSql = "Select count(*) " + strCommand.substring(p , p2);
                                 }
                            } // if
                    	}
                    }
                    else if (strCount.toLowerCase().indexOf("select") != -1)
                    {
                         strSql = strCount;
                         dbData.checkQuery(strSql);
                    }
                    
                    try
                    {
                         rsCnt = dbData.execQueryPrepareStatement(strTableName , strSql , parameters);
                    }
                    catch (Exception ex)
                    {}
                    while (rsCnt != null && rsCnt.next())
                    {
                         intRecCount += rsCnt.getInt(1);
                    }
                    DBUtil.closeRS(rsCnt);
                    rsCnt = null;
               }
          }
          finally
          {
               DBUtil.closeRS(rsCnt);
               rsCnt = null;
          }
          return intRecCount;
     }
     
     /**
      * Prepare the fields to translate in the corresponding Hashtable object.
      *
      * @param params
      *             Params object
      * @param strTFields
      *             TransFields parameter string
      */
     private void prepTransFields(clsParams params, String strTFields)
     {
          if (strTFields.trim().equals(""))
               return;
          StringTokenizer stk = new StringTokenizer(strTFields , ", ");
          while (stk.hasMoreTokens())
          {
               String strFName = stk.nextToken();
               params.getTransFields().put(strFName.toUpperCase() , strFName);
          }
     }
     
     /**
      * Clean up resources.
      */
     public void destroy()
     {
          super.destroy();
     }
     
     public static class Sorts
     {
          private Vector<Sort> sorts;
          
          TableDesc            tDesc;
          
          public Sorts(TableDesc tdesc, String orderBy)
          {
               this(tdesc , orderBy , Sort.SORT_ASC);
          }
          
          public Sorts(TableDesc tdsc, String orderBy, String sortType)
          {
               sorts = new Vector<Sort>();
               tDesc = tdsc;
               if (orderBy != null)
               {
                    String[] criterions = orderBy.split(",");
                    for (int i = 0; i < criterions.length; i++)
                    {
                         String criterion = criterions[i].trim();
                         int idx = criterion.indexOf(" ");
                         if (idx > -1)
                         {
                              String lFieldName = criterion.substring(0 , idx).trim();
                              String lSortType = criterion.substring(idx + 1).trim();
                              Sort oneSort = new Sort(lFieldName , lSortType);
                              sorts.add(oneSort);
                         }
                         else
                         {
                              Sort oneSort = new Sort(criterion , sortType);
                              sorts.add(oneSort);
                         }
                    }
               }
          }
          
          public int getFieldsCount()
          {
               return sorts.size();
          }
          
          public String getNthField(int index)
          {
               String ret = null;
               if ((index >= 0) && (index < sorts.size()))
               {
                    Sort oneSort = sorts.get(index);
                    ret = oneSort.getFieldName();
                    
               }
               return ret;
          }
          
          public String getNthSort(int index)
          {
               String ret = null;
               if ((index >= 0) && (index < sorts.size()))
               {
                    Sort oneSort = sorts.get(index);
                    ret = oneSort.getSortType();
                    
               }
               return ret;
          }
          
          private String getOrderBy(String command)
          {
               String orderBy = null;
               if (command.indexOf(TAG_CSUKFIELD) != -1)
               {
                    String ukFieldName = tDesc.getUKField();
                    orderBy = getOrderBy(ukFieldName , TAG_CSUKFIELD);
               }
               else
               {
                    orderBy = getOrderBy(null , null);
               }
               return orderBy;
          }
          
          private String getOrderBy(String ukFieldName, String ukFieldConstant)
          {
               String orderBy = "";
               for (int i = 0; i < sorts.size(); i++)
               {
                    Sort oneSort = sorts.get(i);
                    String fieldName = oneSort.getFieldName();
                    if (fieldName.equalsIgnoreCase(ukFieldName))
                    {
                         fieldName = ukFieldConstant;
                    }
                    String sortType = oneSort.getSortType();
                    if (sortType != null && sortType.length() > 0)
                    {
                         if (orderBy.length() > 0)
                         {
                              orderBy += ", ";
                         }
                         orderBy += fieldName;
                         orderBy += " " + sortType;
                    }
               }
               return orderBy;
               
          }
          
          public String getOrderedCommand(String command)
          {
               String orderedCommand = command;
               String orderBy = getOrderBy(command);
               if (orderBy != null && orderBy.length() > 0)
               {
                    orderedCommand += TAG_ORDERBY + orderBy;
               }
               return orderedCommand;
          }
          
          public String getSortType(String fieldName)
          {
               String sortType = "";
               for (int i = 0; i < sorts.size(); i++)
               {
                    Sort oneSort = sorts.get(i);
                    String lFieldName = oneSort.getFieldName();
                    if (lFieldName.equalsIgnoreCase(fieldName))
                    {
                         sortType = oneSort.getSortType();
                         break;
                    }
               }
               return sortType;
          }
          
          public static class Sort
          {
               /**
                * Constant for ascendant sort.<br/>
                *
                * type String
                */
               public static final String SORT_ASC  = "asc";
               
               /**
                * Constant for descendant sort.<br/>
                *
                * type String
                */
               public static final String SORT_DESC = "desc";
               
               /**
                * Constant for undefined sort.<br/>
                *
                * type String
                */
               public static final String SORT_NONE = "";
               
               private String             fieldName;
               
               private String             sortType;
               
               private Sort(String fieldname, String sorttype)
               {
                    fieldName = fieldname;
                    sortType = sorttype;
               }
               
               /**
                * Get the field name sort.
                *
                * @return The field name sort type String
                */
               public String getFieldName()
               {
                    return fieldName;
               }
               
               /**
                * Get the sort type.
                *
                * @return The sort type type String _see RSSort#ASC _see RSSort#DESC
                */
               public String getSortType()
               {
                    return sortType;
               }
          }
     }
     
     /**
      * Class which extends ESDocRecordAPI It must be used only in GetRecords. In this context, SQL filter are already applied, so we knows that record exist and it is accessible
      *
      */
     private static class ESDocRecordAPINoCheck extends ESDocRecordAPI
     {
          
          public ESDocRecordAPINoCheck(String dBName, String tableName, String recordKey) throws Exception
          {
               super(dBName , tableName , recordKey);
          }
          
          @Override
          protected boolean exists(String key)
          {
               return true;
          }
     }
     
     private String[] getHijriDateValue(String strValue, String format)
     {
    	 int firstDayIndex = 0;
    	 int lastDayIndex = 0;
    	 
    	 int firstMonthIndex = 0;
    	 int lastMonthIndex = 0;
    	 
    	 int firstYearIndex = 0;
    	 int lastYearIndex = 0;
    	 
    	 String day = StringUtils.EMPTY;
    	 String month = StringUtils.EMPTY;
    	 String year = StringUtils.EMPTY;
    	 
    	 firstDayIndex = format.indexOf("d");
    	 firstMonthIndex = format.indexOf("M");
    	 firstYearIndex = format.indexOf("y");
    	 
    	 
    	 lastDayIndex = format.lastIndexOf("d");
    	 lastMonthIndex = format.lastIndexOf("M");
    	 lastYearIndex = format.lastIndexOf("y");
    	 
    	 day = strValue.substring(firstDayIndex,lastDayIndex+1);
    	 month = strValue.substring(firstMonthIndex,lastMonthIndex+1);
    	 year = strValue.substring(firstYearIndex,lastYearIndex+1);
    	 
    	 String[] dateValues = {day, month,year};
    	 
    	 return dateValues;
     }
     
     private String formatVisibleHijri(String[] dateValue, String visibleFormat)
     {
    	 String visibleDateFormat = StringUtils.EMPTY;
    	 int firstDayIndex = 0;
    	 int lastDayIndex = 0;
    	 
    	 int firstMonthIndex = 0;
    	 int lastMonthIndex = 0;
    	 
    	 int firstYearIndex = 0;
    	 int lastYearIndex = 0;
    	 
    	 String day = dateValue[0];
    	 String month = dateValue[1];
    	 String year = dateValue[2];
    	 
    	 firstDayIndex = visibleFormat.indexOf("d");
    	 firstMonthIndex = visibleFormat.indexOf("M");
    	 firstYearIndex = visibleFormat.indexOf("y");
    	 
    	 
    	 lastDayIndex = visibleFormat.lastIndexOf("d");
    	 lastMonthIndex = visibleFormat.lastIndexOf("M");
    	 lastYearIndex = visibleFormat.lastIndexOf("y");

    	 String dayFormat = visibleFormat.substring(firstDayIndex, lastDayIndex+1);
    	 String monthFormat = visibleFormat.substring(firstMonthIndex, lastMonthIndex+1);
    	 String yearFormat = visibleFormat.substring(firstYearIndex, lastYearIndex+1);
    	 String temp1 = visibleFormat.replace(dayFormat, day);
    	 String temp2 = temp1.replace(monthFormat, month);
    	 String temp3 = temp2.replace(yearFormat, year);
    	 
    	 return temp3;
     }
     
}
