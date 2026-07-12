package es.cls.reports.jasper;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jdom.Element;

import es.cls.core.HashtableParams;
import es.cls.core.commons.ESATools;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.doc.ESDocAPI;
import es.cls.doc.ESDocParams;
import es.cls.doc.ESDocRevision;
import es.cls.pool.TmpFile;
import es.cls.pub.ESpubAPI;
import es.cls.reports.AReportObject;
import es.cls.reports.ReportsAPI;
import es.cls.reports.ReportsUtils;
import net.sf.jasperreports.engine.JRBand;
import net.sf.jasperreports.engine.JRExporterParameter;
import net.sf.jasperreports.engine.JRImage;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.design.JRDesignExpression;
import net.sf.jasperreports.engine.design.JRDesignImage;
import net.sf.jasperreports.engine.design.JRDesignSubreport;
import net.sf.jasperreports.engine.design.JasperDesign;
import net.sf.jasperreports.engine.export.JRGraphics2DExporter;
import net.sf.jasperreports.engine.export.JRGraphics2DExporterParameter;
import net.sf.jasperreports.engine.export.JRHtmlExporterParameter;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.engine.export.JRRtfExporter;
import net.sf.jasperreports.engine.export.JRXhtmlExporter;
import net.sf.jasperreports.engine.export.JRXlsAbstractExporterParameter;
import net.sf.jasperreports.engine.export.JRXlsExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.engine.xml.JRXmlLoader;

public class JasperReportObject
  extends AReportObject
{
  private JasperDesign definitionFile;
  private ESDocAPI builddoc;
  private JasperReport jasperReport;
  private JasperPrint jasperPrint;
  private String output;
  
  public JasperReportObject()
    throws Exception
  {}
  
  public void init(ResultSet rs, String type)
    throws Exception
  {
    super.init(rs, type);
    this.definitionFile = null;
    this.jasperReport = null;
    this.jasperPrint = null;
    ESDocAPI[] docs = getDocs();
    for (int i = 0; i < docs.length; i++)
    {
      String docpath = docs[i].getFile().getPath();
      if (docpath.toLowerCase().endsWith(".jrxml"))
      {
        this.definitionFile = JRXmlLoader.load(docpath);
        
        Vector<AReportObject.ReportParam> vReportParams = GetParamsUsedByReport();
        if ((vReportParams != null) && (vReportParams.size() > 0))
        {
          DBUtil db = null;
          Element parameters = new Element("Params");
          Element parameter = null;
          HashMap<String, String> hsh = new HashMap();
          for (Iterator<AReportObject.ReportParam> iterator = vReportParams.iterator(); iterator.hasNext();)
          {
            AReportObject.ReportParam reportParam = (AReportObject.ReportParam)iterator.next();
            parameter = new Element("Param");
            parameter.setAttribute("name", reportParam.getCode());
            parameter.setText(reportParam.getValue().toString());
            hsh.put(reportParam.getCode(), reportParam.getValue().toString());
            parameters.addContent(parameter);
          }
          try
          {
            db = new DBUtil(this._TABLEDB);
            String strXml = ESATools.jdomToXmlString(parameters, true);
            Vector<DBUtil.Field> vFields = new Vector();
            vFields.add(new DBUtil.Field("PARAMS", strXml));
            Vector<DBUtil.Field> vFieldsWhere = new Vector();
            vFieldsWhere.add(new DBUtil.Field("CODE", this._CODE));
            
            db.execUpdatePrepareStatement("CSREPORTS", vFields, vFieldsWhere);
            this._PARAMS.putAll(hsh);
          }
          catch (Exception e)
          {
            throw new Exception("Invalid Query:" + e.getMessage());
          }
          finally
          {
            DBUtil.close(db);
          }
        }
      }
      else if (docpath.toLowerCase().endsWith(".jasper"))
      {
        this.builddoc = docs[i];
        File jasperFile = new File(this.builddoc.getFile().getPath());
        this.jasperReport = ((JasperReport)JRLoader.loadObject(jasperFile));
      }
    }
    if ((this.definitionFile == null) && (this.jasperReport == null) && (!this._ISDYNAMIC)) {
      throw new Exception(
        "a .jrxml file or .jasper file must be attached to this report in order to view it");
    }
  }
  
  public void init(ESpubAPI publication, String type)
    throws Exception
  {
    super.init(publication, type);
    this.jasperReport = null;
    ESDocAPI[] docs = getDocs();
    for (int i = 0; i < docs.length; i++)
    {
      String docpath = docs[i].getFile().getPath();
      if (docpath.toLowerCase().endsWith(".jasper"))
      {
        this.builddoc = docs[i];
        File jasperFile = new File(this.builddoc.getFile().getPath());
        this.jasperReport = ((JasperReport)JRLoader.loadObject(jasperFile));
      }
    }
  }
  
  public void deleteAttachedReport()
    throws Exception
  {
    ESDocAPI[] docs = getDocs();
    if ((docs != null) && (docs.length > 0)) {
      for (ESDocAPI esDocAPI : docs)
      {
        String docname = esDocAPI.getDocName();
        String extension = "";
        int idxExt = docname.lastIndexOf(".");
        if (idxExt != -1) {
          extension = docname.substring(idxExt + 1);
        }
        if ((extension != "") && (extension.equalsIgnoreCase("jasper")))
        {
          ESDocRevision docRevision = esDocAPI.getLatestRevision();
          if (docRevision == null) {
            break;
          }
          docRevision.delete(true);
          
          break;
        }
      }
    }
  }
  
  protected void BuildReport()
    throws Exception
  {
    if (this.builddoc == null)
    {
      TmpFile temp = TmpFile.createNew("BuilJasper", ".jasper", true);
      if (!isDYNAMIC())
      {
        if (this.definitionFile != null)
        {
          JRBand[] bands = this.definitionFile.getDetailSection().getBands();
          JRBand band = this.definitionFile.getColumnHeader();
          
          List<?> eltBand = band.getChildren();
          Object object = null;
          for (Iterator<?> iterator1 = eltBand.iterator(); iterator1.hasNext();)
          {
            object = iterator1.next();
            if ((object instanceof JRDesignImage))
            {
              JRDesignImage image = (JRDesignImage)object;
              String imagePath = image.getExpression().getText();
              File imageFile = new File(imagePath);
              int index = imageFile.getName().lastIndexOf(".");
              String imageName = imageFile.getName().substring(0, index);
              ESDocAPI[] docs = getDocs();
              for (int j = 0; j < docs.length; j++)
              {
                String docpath = docs[j].getFile().getPath();
                String docName = docs[j].getDocName().substring(0, 
                  docs[j].getDocName().lastIndexOf("."));
                if (docName.equals(imageName))
                {
                  JRDesignExpression exp = new JRDesignExpression();
                  exp.setText("\"" + docpath.replace("\\", "\\\\") + "\"");
                  image.setExpression(exp);
                }
              }
            }
          }
          for (int i = 0; i < bands.length; i++)
          {
            List<?> elts = bands[i].getChildren();
            for (Iterator<?> iterator = elts.iterator(); iterator.hasNext();)
            {
              object = iterator.next();
              if ((object instanceof JRDesignSubreport))
              {
                JRDesignSubreport sub = (JRDesignSubreport)object;
                JRDesignExpression exp = new JRDesignExpression();
                String path = sub.getExpression().getText();
                String reportdocname = "";
                int idxquote = path.indexOf("\"");
                if (idxquote > 0)
                {
                  reportdocname = path.substring(idxquote + 1);
                  idxquote = reportdocname.indexOf("\"");
                  if (idxquote > 0) {
                    reportdocname = reportdocname.substring(0, idxquote);
                  }
                }
                else
                {
                  File f = new File(path);
                  reportdocname = f.getName();
                }
                int idxp = reportdocname.indexOf(".");
                if (idxp > 0) {
                  reportdocname = reportdocname.substring(0, idxp);
                }
                ReportsAPI reportAPI = new ReportsAPI();
                AReportObject subreport = reportAPI.GetInstanceFromReportFileName(reportdocname);
                exp.setText("\"" + subreport.getReportPath().getPath().replace("\\", 
                  "\\\\") + "\"");
                sub.setExpression(exp);
              }
              else if (((object instanceof JRDesignImage)) || ((object instanceof JRImage)))
              {
                JRDesignImage image = (JRDesignImage)object;
                String imagePath = image.getExpression().getText();
                File imageFile = new File(imagePath);
                int index = imageFile.getName().lastIndexOf(".");
                String imageName = imageFile.getName().substring(0, index);
                ESDocAPI[] docs = getDocs();
                for (int j = 0; j < docs.length; j++)
                {
                  String docpath = docs[j].getFile().getPath();
                  String docName = docs[j].getDocName().substring(0, 
                    docs[j].getDocName().lastIndexOf("."));
                  if (docName.equals(imageName))
                  {
                    JRDesignExpression exp = new JRDesignExpression();
                    exp.setText("\"" + docpath.replace("\\", "\\\\") + "\"");
                    image.setExpression(exp);
                  }
                }
              }
            }
          }
          JasperCompileManager.compileReportToFile(this.definitionFile, 
            temp.getFileObject().getPath());
        }
        else
        {
          throw new Exception(
            "report with code " + this._CODE + " does not have any definition file and cannot be built");
        }
      }
      else
      {
        AReportObject.ReportFonts repFont = getREPORTFONT();
        if (repFont == null) {
          repFont = AReportObject.ReportFonts.Arial;
        }
        JasperDesignObject jdObject = new JasperDesignObject();
        jdObject.setReportFont(repFont);
        JasperCompileManager.compileReportToFile(jdObject.getJasperDesign(this._CODE, this._DBNAME, this._PARAMS, this.output), 
          temp.getFileObject().getPath());
      }
      ESDocParams docParams = new ESDocParams(temp.getFileObject());
      docParams.setDescription("automatic build report .jasper file");
      docParams.setRevisionType("MAJ");
      docParams.setUser(CurrentESSession.getUserCode());
      this.builddoc = attachDoc(docParams);
      File jasperFile = new File(this.builddoc.getFile().getPath());
      this.jasperReport = ((JasperReport)JRLoader.loadObject(jasperFile));
      /*temp.delete();*/
    }
  }
  
  protected void BuildTempReport()
		    throws Exception
		  {
		      TmpFile temp = TmpFile.createNew("BuilJasper", ".jasper", true);
		      if (!isDYNAMIC())
		      {
		        if (this.definitionFile != null)
		        {
		          JRBand[] bands = this.definitionFile.getDetailSection().getBands();
		          JRBand band = this.definitionFile.getColumnHeader();
		          
		          List<?> eltBand = band.getChildren();
		          Object object = null;
		          for (Iterator<?> iterator1 = eltBand.iterator(); iterator1.hasNext();)
		          {
		            object = iterator1.next();
		            if ((object instanceof JRDesignImage))
		            {
		              JRDesignImage image = (JRDesignImage)object;
		              String imagePath = image.getExpression().getText();
		              File imageFile = new File(imagePath);
		              int index = imageFile.getName().lastIndexOf(".");
		              String imageName = imageFile.getName().substring(0, index);
		              ESDocAPI[] docs = getDocs();
		              for (int j = 0; j < docs.length; j++)
		              {
		                String docpath = docs[j].getFile().getPath();
		                String docName = docs[j].getDocName().substring(0, 
		                  docs[j].getDocName().lastIndexOf("."));
		                if (docName.equals(imageName))
		                {
		                  JRDesignExpression exp = new JRDesignExpression();
		                  exp.setText("\"" + docpath.replace("\\", "\\\\") + "\"");
		                  image.setExpression(exp);
		                }
		              }
		            }
		          }
		          for (int i = 0; i < bands.length; i++)
		          {
		            List<?> elts = bands[i].getChildren();
		            for (Iterator<?> iterator = elts.iterator(); iterator.hasNext();)
		            {
		              object = iterator.next();
		              if ((object instanceof JRDesignSubreport))
		              {
		                JRDesignSubreport sub = (JRDesignSubreport)object;
		                JRDesignExpression exp = new JRDesignExpression();
		                String path = sub.getExpression().getText();
		                String reportdocname = "";
		                int idxquote = path.indexOf("\"");
		                if (idxquote > 0)
		                {
		                  reportdocname = path.substring(idxquote + 1);
		                  idxquote = reportdocname.indexOf("\"");
		                  if (idxquote > 0) {
		                    reportdocname = reportdocname.substring(0, idxquote);
		                  }
		                }
		                else
		                {
		                  File f = new File(path);
		                  reportdocname = f.getName();
		                }
		                int idxp = reportdocname.indexOf(".");
		                if (idxp > 0) {
		                  reportdocname = reportdocname.substring(0, idxp);
		                }
		                ReportsAPI reportAPI = new ReportsAPI();
		                AReportObject subreport = reportAPI.GetInstanceFromReportFileName(reportdocname);
		                exp.setText("\"" + subreport.getReportPath().getPath().replace("\\", 
		                  "\\\\") + "\"");
		                sub.setExpression(exp);
		              }
		              else if (((object instanceof JRDesignImage)) || ((object instanceof JRImage)))
		              {
		                JRDesignImage image = (JRDesignImage)object;
		                String imagePath = image.getExpression().getText();
		                File imageFile = new File(imagePath);
		                int index = imageFile.getName().lastIndexOf(".");
		                String imageName = imageFile.getName().substring(0, index);
		                ESDocAPI[] docs = getDocs();
		                for (int j = 0; j < docs.length; j++)
		                {
		                  String docpath = docs[j].getFile().getPath();
		                  String docName = docs[j].getDocName().substring(0, 
		                    docs[j].getDocName().lastIndexOf("."));
		                  if (docName.equals(imageName))
		                  {
		                    JRDesignExpression exp = new JRDesignExpression();
		                    exp.setText("\"" + docpath.replace("\\", "\\\\") + "\"");
		                    image.setExpression(exp);
		                  }
		                }
		              }
		            }
		          }
		          JasperCompileManager.compileReportToFile(this.definitionFile, 
		            temp.getFileObject().getPath());
		        }
		        else
		        {
		          throw new Exception(
		            "report with code " + this._CODE + " does not have any definition file and cannot be built");
		        }
		      }
		      else
		      {
		        AReportObject.ReportFonts repFont = getREPORTFONT();
		        if (repFont == null) {
		          repFont = AReportObject.ReportFonts.Arial;
		        }
		        JasperDesignObject jdObject = new JasperDesignObject();
		        jdObject.setReportFont(repFont);
		        JasperCompileManager.compileReportToFile(jdObject.getJasperDesign(this._CODE, this._DBNAME, this._PARAMS, this.output), 
		          temp.getFileObject().getPath());
		      }
//		      ESDocParams docParams = new ESDocParams(temp.getFileObject());
//		      docParams.setDescription("automatic build report .jasper file");
//		      docParams.setRevisionType("MAJ");
//		      docParams.setUser(CurrentESSession.getUserCode());
//		      this.builddoc = attachDoc(docParams);
		      File jasperFile = new File(temp.getFileObject().getPath());
		      this.jasperReport = ((JasperReport)JRLoader.loadObject(jasperFile));
		      /*temp.delete();*/
		  }
  
  protected void FillReport(Hashtable<String, Object> params)
    throws Exception
  {
    if (this.jasperReport == null) {
      BuildReport();
    }
    else
    {
    	// this is used as a work - arround for subreports, since with subreports , the tmp file is generated only once on report upload.
    	BuildTempReport();
    }
    
    if (isDYNAMIC())
    {
      String sQuery = this.jasperReport.getQuery().getText();
      if ((params != null) && (!params.isEmpty()))
      {
        HashMap<String, Object> hm = getReportParams(params);
        if (hm != null)
        {
        	Template tmpl = new Template(new HashtableParams(hm));
          sQuery = tmpl.fillJasperVariables(sQuery);
        }
      }
      JasperDataSource dataSource = new JasperDataSource(this._DBNAME, (String)this._PARAMS.get("tbName"), sQuery);
      this.jasperPrint = JasperFillManager.fillReport(this.jasperReport, 
        getReportParams(params), 
        dataSource);
    }
    else
    {
      DBUtil db = null;
      try
      {
        db = new DBUtil(this._DBNAME);
        this.jasperPrint = JasperFillManager.fillReport(this.jasperReport, 
          getReportParams(params), 
          db.getConnection());
      }
      catch (Exception e)
      {
        throw e;
      }
      finally
      {
        DBUtil.close(db);
      }
    }
  }
  
  public File ExportToDoc(Hashtable<String, Object> params)
    throws Exception
  {
    if (CanExportDoc())
    {
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      ReportsUtils repUtils = new ReportsUtils();
      TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".doc", false);
      JRRtfExporter exporter = new JRRtfExporter();
      exporter.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
      exporter.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, 
        destFile.getFileObject().getPath());
      exporter.exportReport();
      return destFile.getFileObject();
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public File ExportToDoc(Hashtable<String, Object> params, ServletOutputStream out)
		    throws Exception
	{
		if (CanExportDoc()) {
			if (this.jasperPrint == null) {
				FillReport(params);
			}
			ReportsUtils repUtils = new ReportsUtils();
			TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".doc", false);
			JRRtfExporter exporter = new JRRtfExporter();
			exporter.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
			exporter.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, destFile.getFileObject().getPath());
			exporter.setParameter(JRExporterParameter.OUTPUT_STREAM, out);
			exporter.exportReport();
			return destFile.getFileObject();
		}
		throw new Exception("This user does not have the right to perform this action");
	}
  
  public File ExportToHtml(Hashtable<String, Object> params, HttpServletRequest request, HttpServletResponse response, String outputReport)
    throws Exception
  {
    if (CanExportHtml())
    {
      this.output = outputReport;
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      ReportsUtils repUtils = new ReportsUtils();
      TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".html", false);
      PrintWriter out = response.getWriter();
      JRXhtmlExporter exporter = new JRXhtmlExporter();
      String charset = CurrentESSession.getEncoding();
      if (charset.length() == 0) {
        charset = "ISO-8859-1";
      }
      exporter.setParameter(JRExporterParameter.CHARACTER_ENCODING, charset);
      request.getSession().setAttribute("net.sf.jasperreports.j2ee.jasper_print", 
        this.jasperPrint);
      exporter.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
      exporter.setParameter(JRHtmlExporterParameter.IS_USING_IMAGES_TO_ALIGN, Boolean.TRUE);
      
      exporter.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, 
        destFile.getFileObject().getPath());
      exporter.setParameter(JRExporterParameter.OUTPUT_WRITER, out);
      exporter.setParameter(JRHtmlExporterParameter.IMAGES_URI, "image?image=");
      exporter.exportReport();
      return destFile.getFileObject();
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public File ExportToPdf(Hashtable<String, Object> params, ServletOutputStream out)
    throws Exception
  {
    if (CanExportPdf())
    {
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      ReportsUtils repUtils = new ReportsUtils();
      TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".pdf", false);
      

      JRPdfExporter exporter = new JRPdfExporter();
      

      String charset = CurrentESSession.getEncoding();
      if (charset.length() == 0) {
        charset = "ISO-8859-1";
      }
      exporter.setParameter(JRExporterParameter.CHARACTER_ENCODING, charset);
      



      exporter.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
      exporter.setParameter(JRHtmlExporterParameter.IS_USING_IMAGES_TO_ALIGN, Boolean.TRUE);
      

      exporter.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, 
        destFile.getFileObject().getPath());
      
      exporter.setParameter(JRExporterParameter.OUTPUT_STREAM, out);
      exporter.setParameter(JRHtmlExporterParameter.IMAGES_URI, "image?image=");
      
      exporter.exportReport();
      
      return destFile.getFileObject();
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public File ExportToPdf(Hashtable<String, Object> params)
    throws Exception
  {
    if (CanExportPdf())
    {
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      ReportsUtils repUtils = new ReportsUtils();
      TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".pdf", false);
      

      JRPdfExporter exporter = new JRPdfExporter();
      exporter.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
      
      exporter.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, 
        destFile.getFileObject().getPath());
      exporter.exportReport();
      
      return destFile.getFileObject();
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public Element ExportToViewer(Hashtable<String, Object> params)
    throws Exception
  {
    if (CanExportViewer())
    {
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      JasperDataSource dataSource = new JasperDataSource(this._DBNAME, (String)this._PARAMS.get("tbName"), this.jasperReport.getQuery().getText());
      
      TmpFile temp = TmpFile.createNew("jasperFill", ".jrprint", true);
      JasperFillManager.fillReportToFile(this.jasperReport, 
        temp.getFileObject().getPath(), 
        getReportParams(params), 
        dataSource);
      ESDocParams docParams = new ESDocParams(temp.getFileObject());
      docParams.setDescription("automatic fill report .jrprint file");
      docParams.setRevisionType("MAJ");
      docParams.setUser(CurrentESSession.getUserCode());
      this.builddoc = attachDoc(docParams);
      temp.delete();
      
      Element jasperprint = new Element("jasperprint");
      Element name = new Element("name");
      String fullPath = this.builddoc.getFile().getPath();
      name.setText(fullPath.substring(fullPath.indexOf("docs")).replace('\\', '/'));
      jasperprint.addContent(name);
      return jasperprint;
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public File ExportToXls(Hashtable<String, Object> params)
    throws Exception
  {
    if (CanExportXls())
    {
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      ReportsUtils repUtils = new ReportsUtils();
      TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".xls", false);
      JRXlsExporter exporterXLS = new JRXlsExporter();
      
      exporterXLS.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_ONE_PAGE_PER_SHEET, 
        Boolean.TRUE);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_DETECT_CELL_TYPE, 
        Boolean.TRUE);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_WHITE_PAGE_BACKGROUND, 
        Boolean.TRUE);
      exporterXLS.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, 
        destFile.getFileObject().getPath());
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, Boolean.TRUE);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_COLUMNS, Boolean.TRUE);
      exporterXLS.exportReport();
      return destFile.getFileObject();
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public File ExportToXls(Hashtable<String, Object> params, ServletOutputStream out)
    throws Exception
  {
    if (CanExportXls())
    {
      if (this.jasperPrint == null) {
        FillReport(params);
      }
      ReportsUtils repUtils = new ReportsUtils();
      TmpFile destFile = TmpFile.createNew("jasper_" + repUtils.checkValidCode(this._CODE), ".xls", false);
      JRXlsExporter exporterXLS = new JRXlsExporter();
      
   // Remove the pageHeader from pages except starting page
      jasperPrint.setProperty("net.sf.jasperreports.export.xls.exclude.origin.keep.first.band.1", "pageHeader");
   // Remove the column headers except the first one
      jasperPrint.setProperty("net.sf.jasperreports.export.xls.exclude.origin.keep.first.band.2", "columnHeader");
      
      exporterXLS.setParameter(JRExporterParameter.JASPER_PRINT, this.jasperPrint);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_ONE_PAGE_PER_SHEET, 
        Boolean.FALSE);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_DETECT_CELL_TYPE, 
        Boolean.TRUE);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_WHITE_PAGE_BACKGROUND, 
        Boolean.TRUE);
      exporterXLS.setParameter(JRExporterParameter.OUTPUT_FILE_NAME, 
        destFile.getFileObject().getPath());
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_ROWS, Boolean.TRUE);
      exporterXLS.setParameter(JRXlsAbstractExporterParameter.IS_REMOVE_EMPTY_SPACE_BETWEEN_COLUMNS, Boolean.TRUE);
      
      exporterXLS.setParameter(JRExporterParameter.OUTPUT_STREAM, out);
      exporterXLS.exportReport();
      return destFile.getFileObject();
    }
    throw new Exception("This user does not have the right to perform this action");
  }
  
  public Vector<AReportObject.ReportParam> GetParamsUsedByReport()
    throws Exception
  {
    Vector<AReportObject.ReportParam> vparam = new Vector();
    int iLength = 0;
    if ((this._ISDYNAMIC) && (this.jasperReport != null)) {
      iLength = this.jasperReport.getParameters().length;
    } else if ((!this._ISDYNAMIC) && (this.definitionFile != null)) {
      iLength = this.definitionFile.getParameters().length;
    }
    if (iLength > 17)
    {
      JRParameter[] param = null;
      if ((this._ISDYNAMIC) && (this.jasperReport != null)) {
        param = this.jasperReport.getParameters();
      } else if ((!this._ISDYNAMIC) && (this.definitionFile != null)) {
        param = this.definitionFile.getParameters();
      }
      if (param != null) {
        for (int i = 0; i < param.length; i++) {
          if (!param[i].isSystemDefined())
          {
            AReportObject.ReportParam rp = null;
            if (!param[i].getName().equalsIgnoreCase("SUBREPORT_DIR"))
            {
              if (param[i].getDefaultValueExpression() != null)
              {
                if (param[i].getDefaultValueExpression().getText().replace("\"", "") != null) {
                  rp = new AReportObject.ReportParam(
                    AReportObject.ParamTypes.valueOf(param[i].getValueClassName().substring("java.lang.".length())), 
                    param[i].getDefaultValueExpression().getText().replace("\"", ""), 
                    param[i].getName(), 
                    param[i].getDescription(), 
                    param[i].getPropertiesMap());
                }
              }
              else if (param[i].getValueClassName().startsWith("java.lang.")) {
                rp = new AReportObject.ReportParam(
                  AReportObject.ParamTypes.valueOf(param[i].getValueClassName().substring("java.lang.".length())), 
                  "", 
                  param[i].getName(), 
                  param[i].getDescription(), 
                  param[i].getPropertiesMap());
              }
              if (rp != null) {
                vparam.add(rp);
              }
            }
          }
        }
      }
      return vparam;
    }
    return null;
  }
  
  public File getReportPath()
    throws Exception
  {
    if (this.builddoc == null) {
      BuildReport();
    }
    return this.builddoc.getFile();
  }

  @Override
  public File ExportToPng(Hashtable<String, Object> params) throws Exception {
  	
  	if (jasperPrint == null) {
          FillReport(params);
      }
  	
  	ReportsUtils repUtils = new ReportsUtils();
  	TmpFile destFile = TmpFile.createNew("jasper_" +repUtils.checkValidCode(_CODE), ".png", false);
  	JRGraphics2DExporter exporter = new JRGraphics2DExporter();
  	int scaleFactor=2;
  	BufferedImage image = new BufferedImage(
  			jasperPrint.getPageWidth() * scaleFactor, 
  			jasperPrint.getPageHeight() * scaleFactor, 
  		    BufferedImage.TYPE_INT_ARGB
  		);

  		Graphics2D graphics = image.createGraphics();

  		// Apply scaling for higher resolution
  		graphics.scale(scaleFactor, scaleFactor);
  	     graphics.setComposite(AlphaComposite.Src);
  		//graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
  		graphics.setBackground(new Color(0, 0, 0, 0)); // Transparent background
  		graphics.clearRect(0, 0, image.getWidth(), image.getHeight());
  	
  	int pageIndex = 0;
      //BufferedImage pageImage = new BufferedImage(jasperPrint.getPageWidth(), jasperPrint.getPageHeight(), graphics);
      exporter.setParameter(JRExporterParameter.JASPER_PRINT, jasperPrint);
      exporter.setParameter(JRGraphics2DExporterParameter.GRAPHICS_2D, graphics);
      exporter.setParameter(JRExporterParameter.PAGE_INDEX, new Integer(pageIndex));
      exporter.exportReport();
      graphics.dispose();
      ImageIO.write(image, "png", destFile.getFileObject());
  	return destFile.getFileObject();
  }
}
