package es.srv.core.control;

import es.cls.core.HashtableParams;
import es.cls.core.clsMessage;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.Mode;
import es.cls.core.db.TableDesc;
import es.cls.core.db.links.ESLink;
import es.cls.core.list.ESList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.core.url.Url;
import es.srv.core.ESServlet;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.Hashtable;
import java.util.List;
import java.util.StringTokenizer;
import java.util.Vector;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.apache.catalina.util.RequestUtil;
import org.apache.log4j.Category;
import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;

public class ControlManager
  extends ESServlet
{
  private static final String TAG_DBNAME = "DBName";
  private static final String TAG_VALUE = "value";
  private static final String TAG_DEFAULT = "default";
  private static final String TAG_MULTI = "multi";
  private static final String TAG_UNCHECKED = "unchecked";
  private static final String TAG_TABLENAME = "TableName";
  private static final long serialVersionUID = 1L;
  
  private String getParam(Hashtable<String, Object> htParams, String sParamName, String sDefaultParamValue)
  {
    String sReturn = (String)htParams.get(sParamName);
    if (sReturn == null) {
      sReturn = sDefaultParamValue;
    }
    return sReturn;
  }
  
  public void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException
  {
    clsParams params = null;
    try
    {
      params = new clsParams(request, response, getServletContext());
      if ((params.checkTemplate()) && (params.initParams()) && (params.checkParams()))
      {
        Hashtable<String, Object> htParams = ((HashtableParams)params.getVector().firstElement()).toHashTable();
        
        String command = request.getParameter("command");
        Element eltret = null;
        if (command.equalsIgnoreCase("getList"))
        {
          String listName = getParam(htParams, "ListName", "");
          listName = listName.replace("${se.ctsUserLanguageForm}", CurrentESSession.getAttributeString("ctsUserLanguageForm",""));
          listName = listName.replace("${se.language}", CurrentESSession.getPreferedUserLanguage());
          listName = listName.replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
          if (listName.equals("")) {
            throw new Exception("List with name " + listName + " cannot be null");
          }
          String dbname = getParam(htParams, "DBName", clsStaticData.dPortalDBName);
          ESList list = clsStaticData.getList(dbname, listName);
          if (list == null) {
            throw new ESException("List with name " + listName + " does not exist in the Database " + dbname, null);
          }
          String value = getParam(htParams, "value", null);
          if (value != null) {
            value = URLDecoder.decode(value, CurrentESSession.getEncoding());
          }
          if ((value == null) || (value.length() == 0))
          {
            String defaultValue = getParam(htParams, "default", null);
            value = defaultValue;
          } 
          String separ = getParam(htParams, "separ", "/");
          String multi = getParam(htParams, "multi", "unchecked");
          eltret = list.toJdom(getVectValues(value, separ, multi));
        }
        else if (command.equalsIgnoreCase("getLink"))
        {
          try
          {
            String subAction = getParam(htParams, "subAction", "ComboLink");
            subAction = subAction.replace("${se.userkey}", CurrentESSession.getAttributeString("userkey",""));
            if (subAction.equalsIgnoreCase("AutocompleteLink")) {
              eltret = processAutoCompleteLink(params);
            } else {
              eltret = processDefaultLink(params);
            }
          }
          catch (Exception e)
          {
            clsStaticData.tra.error(e.getMessage(), e);
            eltret = new Element("link");
            String msg = clsStaticData.transKeyWord("ErrorWhileDisplayingTheList", params.getUserLang());
            
            msg = new clsMessage().decideMessageToDisplay(msg + ": " + e.getMessage());
            eltret.setAttribute("error", msg);
          }
        }
        else if (command.equalsIgnoreCase("getHtmlElement"))
        {
          String dbName = getParam(htParams, "DBName", clsStaticData.dPortalDBName);
          String tableName = getParam(htParams, "TableName", null);
          String fieldName = getParam(htParams, "fieldName", null);
          String mode = getParam(htParams, "Mode", null);
          
          TableDesc tdesc = new TableDesc(dbName, tableName);
          tdesc.setGenerationMode(mode);
          tdesc.setParams(params);
          HashtableParams values = (HashtableParams)params.getVector().firstElement();
          for (Object strKey : values.keySet())
          {
            Object obj = values.get(strKey);
            if (obj.getClass().getName().equals("java.lang.String"))
            {
              String strVal = obj.toString();
              if ("label".equals(strKey)) {
                values.put(strKey.toString(), TableDesc.htmlEncode(strVal));
              }
            }
          }
          String elementHtml = tdesc.getHtmlElement(fieldName, values, params.getUserLang());
          PrintWriter out = params.getPrintWriter();
          response.setContentType("text/html");
          out.write(elementHtml);
        }
        else if (command.equalsIgnoreCase("getControlValues"))
        {
          String dbName = getParam(htParams, "DBName", clsStaticData.dPortalDBName);
          String tableName = getParam(htParams, "TableName", null);
          String whereField = getParam(htParams, "WhereField", null);
          String values = getParam(htParams, "Values", null);
          
          String where = null;
          
          TableDesc tdesc = new TableDesc(dbName, tableName);
          if ((values != null) && (values.length() > 0))
          {
            if (!tdesc.isNumeric(whereField))
            {
              String[] arrValues = values.split(",");
              for (int i = 0; i < arrValues.length; i++) {
                if (i == 0) {
                  values = "'" + arrValues[0].replaceAll("'", "''") + "'";
                } else {
                  values = values + ",'" + arrValues[i].replaceAll("'", "''") + "'";
                }
              }
            }
            where = whereField + " IN (" + values + ")";
            Url url = new Url("GetRecords");
            url.setParameter("DBName", dbName);
            url.setParameter("TableName", tableName);
            url.setParameter("Where", where);
            url.setParameter("FieldList", "all");
            params.setParam("redirect", url.toString());
            doRedirect(params);
          }
        }
        else
        {
          throw new ESException("Invalid command  [" + command + "]", null);
        }
        if (eltret != null)
        {
          Document documentJDOM = new Document(eltret);
          processXML(params, documentJDOM, "LS");
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
      ShowException(params, e);
    }
    finally
    {
      clsParams.close(params);
    }
  }
  
  private Element processAutoCompleteLink(clsParams params)
    throws Exception
  {
    Element eltret = null;
    String dbName = params.getRequestParam("DBName", clsStaticData.dPortalDBName);
    String tableName = params.getRequestParam("TableName", null);
    String value = params.getRequestParam("value", "");
    String separ = params.getRequestParam("separ", "/");
    String multi = params.getRequestParam("multi", "unchecked");
    String srcFields = params.getRequestParam("SrcFields", "");
    String sProfileURI = params.getRequestParam("PrfURI", "");
    String returnField = params.getRequestParam("ReturnField", "");
    String searchFilter = params.getRequestParam("SearchFilter", "");
    String where = params.getRequestParam("where", "");
    Mode mode = (Mode)params.getEnumRequestParam("LinkMode", Mode.QUERY, Mode.class);
    if ((sProfileURI != null) && (sProfileURI.length() > 0)) {
      sProfileURI = "esprf:///" + sProfileURI;
    }
    TableDesc tdesc = new TableDesc(dbName, tableName);
    eltret = new Element("LinkAutoComp");
    Element eltFields = new Element("FIELDS");
    Element eltField = null;
    List<String> allFields = tdesc.getAllFieldsCollection();
    for (int i = 0; i < allFields.size(); i++)
    {
      eltField = new Element("FIELD");
      String field = (String)allFields.get(i);
      addFieldElement(eltField, "name", tdesc.getFieldProp(field, "name"));
      addFieldElement(eltField, "desc", tdesc.getFieldProp(field, "desc"));
      addFieldElement(eltField, "group", tdesc.getFieldProp(field, "group"));
      addFieldElement(eltField, "control", tdesc.getFieldProp(field, "control"));
      addFieldElement(eltField, "type", tdesc.getFieldProp(field, "type"));
      addFieldElement(eltField, "sqlType", tdesc.getFieldProp(field, "sqlType"));
      addFieldElement(eltField, "multi", tdesc.getFieldProp(field, "multi"));
      addFieldElement(eltField, "separ", tdesc.getFieldProp(field, "separ"));
      addFieldElement(eltField, "mandatory", tdesc.getFieldProp(field, "mandatory"));
      eltFields.addContent(eltField);
    }
    eltret.addContent(eltFields);
    if ((value == null) || (value.length() == 0))
    {
      String defaultValue = params.getRequestParam("default", "");
      value = defaultValue;
    }
    Vector<String> vectValues = getVectValues(value, separ, multi);
    if ((vectValues != null) && (vectValues.size() > 0))
    {
      for (int i = 0; i < vectValues.size(); i++) {
        if (i == 0) {
          value = returnField + " = '" + (String)vectValues.get(i) + "'";
        } else {
          value = value + " OR " + returnField + " = '" + (String)vectValues.get(i) + "'";
        }
      }
      if ((where != null) && (where.length() > 0)) {
        where = "(" + where + ") AND (" + value + ")";
      } else {
        where = value;
      }
    }
    if ((where == null) || (where.length() == 0)) {
      where = "1>2";
    }
    ESLink link = new ESLink(dbName, tableName, returnField, srcFields, sProfileURI, where, searchFilter, mode);
    eltret.addContent(link.toJdom(vectValues));
    return eltret;
  }
  
  private Element processDefaultLink(clsParams params)
    throws Exception
  {
    Element eltret = null;
    String dbName = params.getRequestParam("DBName", clsStaticData.dPortalDBName);
    String tableName = params.getRequestParam("TableName", "");
    String value = params.getRequestParam("value", "");
    String separ = params.getRequestParam("separ", "/");
    String multi = params.getRequestParam("multi", "unchecked");
    String srcFields = params.getRequestParam("SrcFields", "");
    String sProfileURI = params.getRequestParam("PrfURI", "");
    String returnField = params.getRequestParam("ReturnField", "");
    String searchFilter = params.getRequestParam("SearchFilter", "");
    searchFilter = searchFilter.replace("${se.userkey}", CurrentESSession.getAttributeString("userkey",""));  
    searchFilter = searchFilter.replace("${se.dmsUserDefaultDepartmentId}", CurrentESSession.getAttributeString("dmsUserDefaultDepartmentId",""));    

    String where = params.getRequestParam("where", "");
    Mode mode = (Mode)params.getEnumRequestParam("LinkMode", Mode.QUERY, Mode.class);
    if ((sProfileURI != null) && (sProfileURI.length() > 0)) {
      sProfileURI = "esprf:///" + sProfileURI;
    }
    if ((value == null) || (value.length() == 0))
    {
      String defaultValue = params.getRequestParam("default", "");
      value = defaultValue;
    }
    ESLink link = new ESLink(dbName, tableName, returnField, srcFields, sProfileURI, where, searchFilter, mode);
    Vector<String> vectValues = getVectValues(value, separ, multi);
    eltret = link.toJdom(vectValues);
    return eltret;
  }
  
  private Vector<String> getVectValues(String value, String separ, String multi)
  {
    Vector<String> values = null;
    if ((value != null) && (value.length() > 0))
    {
      value = urlDecode(value, CurrentESSession.getEncoding());
      values = new Vector();
      if ("checked".equalsIgnoreCase(multi))
      {
        StringTokenizer st = new StringTokenizer(value, separ);
        while (st.hasMoreTokens()) {
          values.add(st.nextToken());
        }
      }
      else
      {
        values.add(value);
      }
    }
    return values;
  }
  
  public static String urlDecode(String str, String enc)
  {
    if (str == null) {
      return null;
    }
    byte[] bytes = null;
    try
    {
      if (enc == null) {
        bytes = str.getBytes();
      } else {
        bytes = str.getBytes(enc);
      }
    }
    catch (UnsupportedEncodingException uee) {}
    return urlDecode(bytes, enc);
  }
  public static String urlDecode(byte[] bytes, String enc)
  {
    if (bytes == null) {
      return null;
    }
    int len = bytes.length;
    int ix = 0;
    int ox = 0;
    while (ix < len)
    {
      byte b = bytes[(ix++)];
      if (b == 43) {
        b = 32;
      } else if (b == 37) {
        b = (byte)((convertHexDigit(bytes[(ix++)]) << 4) + convertHexDigit(bytes[(ix++)]));
      }
      bytes[(ox++)] = b;
    }
    if (enc != null) {
      try
      {
        return new String(bytes, 0, ox, enc);
      }
      catch (Exception e)
      {
        clsStaticData.tra.error(e.getMessage(), e);
      }
    }
    return new String(bytes, 0, ox);
  }
  private static byte convertHexDigit(byte b)
  {
    if ((b >= 48) && (b <= 57)) {
      return (byte)(b - 48);
    }
    if ((b >= 97) && (b <= 102)) {
      return (byte)(b - 97 + 10);
    }
    if ((b >= 65) && (b <= 70)) {
      return (byte)(b - 65 + 10);
    }
    return 0;
  }
  
  private void addFieldElement(Element root, String tagname, String value)
  {
    Element elt = new Element(tagname);
    try
    {
      if (value == null) {
        value = "";
      }
      elt.addContent(new CDATA(value.toString()));
    }
    catch (Exception e)
    {
      elt.addContent(new CDATA("unparsable body"));
      clsStaticData.tra.error(e.getMessage(), e);
    }
    root.addContent(elt);
  }
}
