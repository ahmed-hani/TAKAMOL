package es.cls.reports;

import java.io.File;
import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jdom.Element;
import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.security.right.Actor;
import es.cls.core.security.right.RightItem;
import es.cls.core.security.right.RightManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.xml.clsJDOM;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRecordAPI;
import es.cls.pub.ESpubAPI;
import es.cls.uri.driver.ESREP;
import net.sf.jasperreports.engine.JRPropertiesMap;

public abstract class AReportObject
{
  protected long _DKEY;
  protected String _CODE;
  protected String _DESCRIPTION;
  protected String _TYPE;
  protected String _DBNAME;
  protected String _TABLEDB;
  protected boolean _ISDYNAMIC;
  protected long _CACHETIME;
  protected HashMap<String, Vector<String>> _htRights;
  protected HashMap<String, String> _PARAMS;
  protected Vector<AReportObject> _SUBREPORTS;
  protected ReportFonts _REPORTFONT;
  protected Boolean _CanView;
  protected Boolean _CanUpdate;
  protected Boolean _CanDelete;
  protected Boolean _CanAdd;
  protected Boolean _CanExportPdf;
  protected Boolean _CanExportViewer;
  protected Boolean _CanExportXls;
  protected Boolean _CanExportHtml;
  protected Boolean _CanExportDoc;
  protected Boolean _CanCreateStatic;
  protected Boolean _CanCreateDynamic;
  protected Boolean _CanManage;
  
  public static enum ExportTypes
  {
    PDF,  XML,  HTML,  DOC,  XLS,  VIEWR;
  }
  
  public static enum ParamTypes
  {
    Boolean,  Integer,  String,  Date,  Connection;
  }
  
  public static enum ReportFonts
  {
    Arial,  Serif,  SansSerif;
  }
  
  public void init(ESpubAPI publication, String type)
    throws Exception
  {
    this._TYPE = type;
    this._DKEY = publication.getPublicationCfg().getPubID();
    this._CODE = publication.getPublicationCfg().getPubcode();
    this._DESCRIPTION = publication.getPublicationCfg().getPublabel();
    this._DBNAME = publication.getPublicationCfg().getPubdbname();
    this._TABLEDB = clsStaticData.dPortalDBName;
    this._CACHETIME = 1000L;
    this._ISDYNAMIC = true;
    String tbName = publication.getPublicationCfg().getPubtablename();
    String abstractFields = publication.getPublicationCfg().getPubabstractViewFields();
    String where = publication.getPublicationCfg().getPubquery();
    String orderBy1 = publication.getPublicationCfg().getPuborderby1();
    String orderBy2 = publication.getPublicationCfg().getPuborderby2();
    String sort1 = publication.getPublicationCfg().getPubsort1();
    String sort2 = publication.getPublicationCfg().getPubsort2();
    String orderBy = "";
    if (orderBy1 != null) {
      if (orderBy != "") {
        orderBy = orderBy + " , " + orderBy1 + " " + sort1;
      } else {
        orderBy = orderBy1 + " " + sort1;
      }
    }
    if (orderBy2 != null) {
      if (orderBy != "") {
        orderBy = orderBy + " , " + orderBy2 + " " + sort2;
      } else {
        orderBy = orderBy2 + " " + sort2;
      }
    }
    String sFields = "";
    if ((abstractFields != null) && (abstractFields.length() > 0))
    {
      Element eltFields = new clsJDOM(abstractFields).getRootElement();
      List<?> listChildren = eltFields.getChildren();
      for (Iterator<?> iterator = listChildren.iterator(); iterator.hasNext();)
      {
        Element eltChildren = (Element)iterator.next();
        if (eltChildren.getName().equalsIgnoreCase("current"))
        {
          List<?> listFields = eltChildren.getChildren();
          for (Iterator<?> iterator1 = listFields.iterator(); iterator1.hasNext();)
          {
            Element eltField = (Element)iterator1.next();
            sFields = sFields + eltField.getText();
            if (iterator1.hasNext()) {
              sFields = sFields + ",";
            }
          }
        }
      }
    }
    this._PARAMS = new HashMap();
    if ((tbName != null) && (tbName.length() > 0)) {
      this._PARAMS.put("tbName", tbName);
    }
    if ((abstractFields != null) && (abstractFields.length() > 0)) {
      this._PARAMS.put("abstractFields", sFields);
    }
    if ((where != null) && (where.length() > 0)) {
      this._PARAMS.put("where", where);
    }
    if ((orderBy != null) && (orderBy.length() > 0)) {
      this._PARAMS.put("orderby", orderBy);
    }
    this._PARAMS.put("tableView", "Pub");
    initReportRights();
  }
  
  public void init(ResultSet rs, String type)
    throws Exception
  {
    this._DKEY = rs.getLong("DKEY");
    this._CODE = rs.getString("CODE");
    this._TYPE = type;
    this._DESCRIPTION = rs.getString("DESCRIPTION");
    this._DBNAME = rs.getString("DBNAME");
    this._TABLEDB = clsStaticData.getServiceParamValue("rpt", "Reports_DBNAME", clsStaticData.dPortalDBName);
    this._CACHETIME = rs.getLong("CACHETIME");
    this._ISDYNAMIC = ReportsAPI.ReportTypes.Dynamic.toString().equalsIgnoreCase(rs.getString("ISDYNAMIC"));
    this._PARAMS = new HashMap();
    String strparams = rs.getString("PARAMS");
    if ((strparams != null) && (strparams.length() > 0))
    {
      Element eltparams = new clsJDOM(strparams).getRootElement();
      List<?> listparams = eltparams.getChildren();
      for (Iterator<?> it = listparams.iterator(); it.hasNext();)
      {
        Element eltparam = (Element)it.next();
        String name = eltparam.getAttributeValue("name");
        String value = eltparam.getText();
        if ((name != null) && (name.length() > 0) && (value != null) && (value.length() > 0)) {
          this._PARAMS.put(name, value);
        }
      }
    }
    initReportRights();
  }
  
  protected void initReportRights()
    throws Exception
  {
    ReportsService rptsrv = (ReportsService)clsStaticData.getService("rpt");
    String repuri = ESREP.toURI(this._DBNAME, this._CODE);
    if (clsStaticData.isAdmin(CurrentESSession.getUserCode()))
    {
      this._CanView = new Boolean(true);
      this._CanUpdate = new Boolean(true);
      this._CanDelete = new Boolean(true);
      this._CanAdd = new Boolean(true);
      this._CanExportPdf = new Boolean(true);
      this._CanExportViewer = new Boolean(true);
      this._CanExportXls = new Boolean(true);
      this._CanExportHtml = new Boolean(true);
      this._CanExportDoc = new Boolean(true);
      this._CanCreateStatic = new Boolean(true);
      this._CanCreateDynamic = new Boolean(true);
      this._CanManage = new Boolean(true);
    }
    else
    {
      HashMap<String, Vector<String>> hshRights = new HashMap<String, Vector<String>>();//.getReportRights(repuri);
      if ((hshRights != null) && (hshRights.containsKey(repuri.toString())))
      {
        Vector<String> vectRights = (Vector)hshRights.get(repuri.toString());
        if (vectRights.contains("GLOBALRIGHT.VIEW")) {
          this._CanView = new Boolean(true);
        } else {
          this._CanView = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.UPDATE")) {
          this._CanUpdate = new Boolean(true);
        } else {
          this._CanUpdate = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.DELETE")) {
          this._CanDelete = new Boolean(true);
        } else {
          this._CanDelete = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.ADD")) {
          this._CanAdd = new Boolean(true);
        } else {
          this._CanAdd = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.EXPORT.EXPORTPDF")) {
          this._CanExportPdf = new Boolean(true);
        } else {
          this._CanExportPdf = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.EXPORT.EXPORTVIEWER")) {
          this._CanExportViewer = new Boolean(true);
        } else {
          this._CanExportViewer = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.EXPORT.EXPORTXLS")) {
          this._CanExportXls = new Boolean(true);
        } else {
          this._CanExportXls = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.EXPORT.EXPORTHTML")) {
          this._CanExportHtml = new Boolean(true);
        } else {
          this._CanExportHtml = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.EXPORT.EXPORTDOC")) {
          this._CanExportDoc = new Boolean(true);
        } else {
          this._CanExportDoc = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.ADD.CREATESTATIC")) {
          this._CanCreateStatic = new Boolean(true);
        } else {
          this._CanCreateStatic = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.ADD.CREATEDYNAMIC")) {
          this._CanCreateDynamic = new Boolean(true);
        } else {
          this._CanCreateDynamic = new Boolean(false);
        }
        if (vectRights.contains("GLOBALRIGHT.MANAGE")) {
          this._CanManage = new Boolean(true);
        } else {
          this._CanManage = new Boolean(false);
        }
      }
      else
      {
        this._CanView = new Boolean(true);
        this._CanUpdate = new Boolean(true);
        this._CanDelete = new Boolean(true);
        this._CanAdd = new Boolean(true);
        this._CanExportPdf = new Boolean(true);
        this._CanExportViewer = new Boolean(true);
        this._CanExportXls = new Boolean(true);
        this._CanExportHtml = new Boolean(true);
        this._CanExportDoc = new Boolean(true);
        this._CanCreateStatic = new Boolean(true);
        this._CanCreateDynamic = new Boolean(true);
        this._CanManage = new Boolean(true);
      }
    }
  }
  
  public long getDKEY()
  {
    return this._DKEY;
  }
  
  public String getCODE()
  {
    return this._CODE;
  }
  
  public String getDESCRIPTION()
  {
    return this._DESCRIPTION;
  }
  
  public String getTYPE()
  {
    return this._TYPE;
  }
  
  public String getDBNAME()
  {
    return this._DBNAME;
  }
  
  public boolean isDYNAMIC()
  {
    return this._ISDYNAMIC;
  }
  
  public long getCACHETIME()
  {
    return this._CACHETIME;
  }
  
  public HashMap<String, String> getDefaultPARAMS()
  {
    return this._PARAMS;
  }
  
  public Vector<AReportObject> getSUBREPORTS()
  {
    return this._SUBREPORTS;
  }
  
  public ReportFonts getREPORTFONT()
  {
    return this._REPORTFONT;
  }
  
  public void setREPORTFONT(ReportFonts _REPORTFONT)
  {
    this._REPORTFONT = _REPORTFONT;
  }
  
  public boolean CanView()
  {
    return this._CanView.booleanValue();
  }
  
  public boolean CanAdd()
  {
    return this._CanAdd.booleanValue();
  }
  
  public boolean CanDelete()
  {
    return this._CanDelete.booleanValue();
  }
  
  public boolean CanUpdate()
  {
    return this._CanUpdate.booleanValue();
  }
  
  public boolean CanExportPdf()
    throws Exception
  {
    ReportsService rptsrv = (ReportsService)clsStaticData.getService("rpt");
    RightManager rightManager = rptsrv.getRightManager();
    Actor acteur = new Actor("user", CurrentESSession.getUserCode());
    RightItem droit = new RightItem("rpt", "GLOBALRIGHT.EXPORT.EXPORTPDF");
    if (rightManager.isActorRightTrue(acteur, droit))
    {
      this._CanExportPdf = Boolean.valueOf(true);
    }
    else
    {
      droit = new RightItem("rpt", null, null, null, toURI(), null, "GLOBALRIGHT.EXPORT.EXPORTPDF");
      if (rightManager.isActorRightTrue(acteur, droit)) {
        this._CanExportPdf = Boolean.valueOf(true);
      } else {
        this._CanExportPdf = Boolean.valueOf(false);
      }
    }
    return this._CanExportPdf.booleanValue();
  }
  
  public String toURI()
  {
    return ESREP.toURI(this._DBNAME, this._CODE);
  }
  
  public boolean CanExportViewer()
    throws Exception
  {
    ReportsService rptsrv = (ReportsService)clsStaticData.getService("rpt");
    RightManager rightManager = rptsrv.getRightManager();
    Actor acteur = new Actor("user", CurrentESSession.getUserCode());
    RightItem droit = new RightItem("rpt", "GLOBALRIGHT.EXPORT.EXPORTVIEWER");
    if (rightManager.isActorRightTrue(acteur, droit))
    {
      this._CanExportViewer = Boolean.valueOf(true);
    }
    else
    {
      droit = new RightItem("rpt", null, null, null, toURI(), null, "GLOBALRIGHT.EXPORT.EXPORTVIEWER");
      if (rightManager.isActorRightTrue(acteur, droit)) {
        this._CanExportViewer = Boolean.valueOf(true);
      } else {
        this._CanExportViewer = Boolean.valueOf(false);
      }
    }
    return this._CanExportViewer.booleanValue();
  }
  
  public boolean CanExportHtml()
    throws Exception
  {
    ReportsService rptsrv = (ReportsService)clsStaticData.getService("rpt");
    RightManager rightManager = rptsrv.getRightManager();
    Actor acteur = new Actor("user", CurrentESSession.getUserCode());
    RightItem droit = new RightItem("rpt", "GLOBALRIGHT.EXPORT.EXPORTHTML");
    if (rightManager.isActorRightTrue(acteur, droit))
    {
      this._CanExportHtml = Boolean.valueOf(true);
    }
    else
    {
      droit = new RightItem("rpt", null, null, null, toURI(), Boolean.valueOf(true), "GLOBALRIGHT.EXPORT.EXPORTHTML");
      if (rightManager.isActorRightTrue(acteur, droit)) {
        this._CanExportHtml = Boolean.valueOf(true);
      } else {
        this._CanExportHtml = Boolean.valueOf(false);
      }
    }
    return this._CanExportHtml.booleanValue();
  }
  
  public boolean CanExportXls()
    throws Exception
  {
    ReportsService rptsrv = (ReportsService)clsStaticData.getService("rpt");
    RightManager rightManager = rptsrv.getRightManager();
    Actor acteur = new Actor("user", CurrentESSession.getUserCode());
    RightItem droit = new RightItem("rpt", "GLOBALRIGHT.EXPORT.EXPORTXLS");
    if (rightManager.isActorRightTrue(acteur, droit))
    {
      this._CanExportXls = Boolean.valueOf(true);
    }
    else
    {
      droit = new RightItem("rpt", null, null, null, toURI(), Boolean.valueOf(true), "GLOBALRIGHT.EXPORT.EXPORTXLS");
      if (rightManager.isActorRightTrue(acteur, droit)) {
        this._CanExportXls = Boolean.valueOf(true);
      } else {
        this._CanExportXls = Boolean.valueOf(false);
      }
    }
    return this._CanExportXls.booleanValue();
  }
  
  public boolean CanExportDoc()
    throws Exception
  {
    ReportsService rptsrv = (ReportsService)clsStaticData.getService("rpt");
    RightManager rightManager = rptsrv.getRightManager();
    Actor acteur = new Actor("user", CurrentESSession.getUserCode());
    RightItem droit = new RightItem("rpt", "GLOBALRIGHT.EXPORT.EXPORTDOC");
    if (rightManager.isActorRightTrue(acteur, droit))
    {
      this._CanExportDoc = Boolean.valueOf(true);
    }
    else
    {
      droit = new RightItem("rpt", null, null, null, toURI(), Boolean.valueOf(true), "GLOBALRIGHT.EXPORT.EXPORTDOC");
      if (rightManager.isActorRightTrue(acteur, droit)) {
        this._CanExportDoc = Boolean.valueOf(true);
      } else {
        this._CanExportDoc = Boolean.valueOf(false);
      }
    }
    return this._CanExportDoc.booleanValue();
  }
  
  protected ESDocAPI[] getDocs()
    throws Exception
  {
    String tbName = "";
    if ((this._PARAMS.get("tableView") != null) && (this._PARAMS.get("tableView") == "Pub")) {
      tbName = "CSPUB";
    } else {
      tbName = "CSREPORTS";
    }
    return ESDocAPI.fromRecord(this._TABLEDB, tbName, String.valueOf(this._DKEY), "DOCUMENT.READ");
  }
  
  public ESDocAPI attachDoc(ESDocParams params)
    throws Exception
  {
    String tbName = "";
    if ((this._PARAMS.get("tableView") != null) && (this._PARAMS.get("tableView") == "Pub")) {
      tbName = "CSPUB";
    } else {
      tbName = "CSREPORTS";
    }
    ESDocRecordAPI rec = new ESDocRecordAPI(this._TABLEDB, tbName, String.valueOf(this._DKEY));
    return rec.attachDocAPI(params);
  }
  
  public HashMap<String, Object> getReportParams(Hashtable<String, Object> values)
    throws Exception
  {
    HashMap<String, Object> htparams = null;
    Vector<ReportParam> vReportParams = GetParamsUsedByReport();
    if ((vReportParams != null) && (vReportParams.size() > 0))
    {
      htparams = new HashMap();
      
      String sParamNames = (String)values.get("paramNames");
      String sParamValues = (String)values.get("paramValues");
      if ((sParamNames != null) && (sParamValues != null))
      {
    	  sParamNames = sParamNames.replace("~~", ",");
        String[] aParamNames = sParamNames.split(",");
        String[] aParamValues = sParamValues.split("~~");
        for (int i = 0; i < aParamNames.length; i++)
        {
          ParamTypes type = ((ReportParam)vReportParams.get(i)).getType();
          if (ParamTypes.Integer.compareTo(type) == 0)
          {
            htparams.put(aParamNames[i], Integer.valueOf(aParamValues[i]));
          }
          else if (ParamTypes.String.compareTo(type) == 0)
          {
        	  htparams.put(aParamNames[i], aParamValues[i].replace("/COMMA/", ","));
          }
          else if (ParamTypes.Date.compareTo(type) == 0)
          {
            DateFormat df = new SimpleDateFormat("dd-MM-yyyy");
            htparams.put(aParamNames[i], df.parseObject(aParamValues[i]));
          }
        }
      }
    }
    
    return htparams;
  }
  
  public abstract Vector<ReportParam> GetParamsUsedByReport()
    throws Exception;
  
  public abstract void deleteAttachedReport()
    throws Exception;
  
  public abstract File ExportToPdf(Hashtable<String, Object> paramHashtable, ServletOutputStream paramServletOutputStream)
    throws Exception;
  
  public abstract File ExportToPdf(Hashtable<String, Object> paramHashtable)
    throws Exception;
  
  protected abstract void BuildReport()
    throws Exception;
  
  protected abstract void FillReport(Hashtable<String, Object> paramHashtable)
    throws Exception;
  
  public abstract File ExportToHtml(Hashtable<String, Object> paramHashtable, HttpServletRequest paramHttpServletRequest, HttpServletResponse paramHttpServletResponse, String paramString)
    throws Exception;
  
  public abstract File ExportToDoc(Hashtable<String, Object> paramHashtable)
    throws Exception;
  
  public abstract File ExportToDoc(Hashtable<String, Object> paramHashtable, ServletOutputStream paramServletOutputStream)
    throws Exception;
  
  public abstract File ExportToPng(Hashtable<String, Object> paramHashtable) 
	throws Exception;
  
  public abstract File ExportToXls(Hashtable<String, Object> paramHashtable)
    throws Exception;
  
  public abstract File ExportToXls(Hashtable<String, Object> paramHashtable, ServletOutputStream paramServletOutputStream)
    throws Exception;
  
  public abstract Element ExportToViewer(Hashtable<String, Object> paramHashtable)
    throws Exception;
  
  public abstract File getReportPath()
    throws Exception;
  
  public static class ReportParam
  {
    private AReportObject.ParamTypes type;
    private Object value;
    private String code;
    private String description;
    private JRPropertiesMap properties;
    
    public ReportParam(AReportObject.ParamTypes type, Object value, String code)
    {
      this.type = type;
      this.value = value;
      this.code = code;
    }
    
    public ReportParam(AReportObject.ParamTypes type, Object value, String code, String description, JRPropertiesMap properties)
    {
      this.type = type;
      this.value = value;
      this.code = code;
      this.description = description;
      this.properties = properties;
    }
    
    public AReportObject.ParamTypes getType()
    {
      return this.type;
    }
    
    public void setType(AReportObject.ParamTypes type)
    {
      this.type = type;
    }
    
    public Object getValue()
    {
      return this.value;
    }
    
    public void setValue(Object value)
    {
      this.value = value;
    }
    
    public String getCode()
    {
      return this.code;
    }
    
    public void setCode(String code)
    {
      this.code = code;
    }
    
    public String getDescription()
    {
      return this.description;
    }
    
    public void setDescription(String description)
    {
      this.description = description;
    }
    
    public JRPropertiesMap getProperties()
    {
      return this.properties;
    }
    
    public void setProperties(JRPropertiesMap properties)
    {
      this.properties = properties;
    }
  }
}
