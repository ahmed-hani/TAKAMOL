package es.cls.core.db.links;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.Mode;
import es.cls.core.db.TableDesc;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.search.sql.ESASQL.field;
import es.cls.core.search.sql.ESASQL.record;
import es.cls.core.search.sql.ESASQL.result;
import es.cls.core.session.CurrentESSession;
import es.cls.core.template.Template;
import es.cls.core.tools.ESException;
import es.cls.core.tools.MiscTool;
import java.util.HashMap;
import java.util.Vector;
import org.apache.log4j.Category;
import org.jdom.CDATA;
import org.jdom.Element;

public class ESLink
{
  private String dbName;
  private String tableName;
  private String returnField;
  private String srcFields;
  private String sProfileURI;
  private String where;
  private String searchFilter;
  private Mode mode;
  Vector<ESASQL.record> records;
  
  public ESLink(String dbName, String tableName, String returnField, String srcFields, String sProfileURI, String where, String searchFilter, Mode mode)
    throws ESException
  {
    this.dbName = validate("dbName", dbName);
    this.tableName = validate("tableName", tableName);
    this.returnField = validate("returnField", returnField);
    this.srcFields = srcFields;
    this.sProfileURI = sProfileURI;
    this.where = where;
    this.searchFilter = searchFilter;
    this.mode = mode;
    this.records = null;
  }
  
  public ESLink(String dbName, String tableName, String returnField, String labelField, String sProfileURI)
    throws ESException
  {
    this(dbName, tableName, returnField, labelField, sProfileURI, null, null, null);
  }
  
  private String validate(String paramname, String paramvalue)
    throws ESException
  {
    if ((paramvalue == null) || (paramvalue.length() == 0)) {
      throw new ESException(paramname + " is mandatory ", null);
    }
    return paramvalue;
  }
  
  private void load()
    throws Exception
  {
    String swhere = "";
    if (!MiscTool.stringIsNullOrEmpty(this.where))
    {
      swhere = this.where.toUpperCase();
      if (swhere.startsWith("AND")) {
        this.where = this.where.substring(4);
      }
      if (!swhere.startsWith("WHERE")) {
        this.where = ("WHERE " + this.where);
      }
//      clsParams.checkQuery(this.dbName, this.tableName, "query", this.where.substring(6));
    }
    else
    {
      this.where = "";
    }
    String fields = "";
    if ((this.srcFields != null) && (this.srcFields.length() > 0)) {
      fields = fields + this.srcFields + ",";
    }
    fields = fields + this.returnField;
    TableDesc tdesc = new TableDesc(this.dbName, this.tableName);
    Template t = new Template();
    fields = t.fillESVariables(fields);
    String strCommand = "select distinct " + fields + "   from " + tdesc.getDBTable() + " " + this.where;
    strCommand = strCommand.replace("${se.userkey}", CurrentESSession.getAttribute("userkey").toString()) ;
    strCommand = strCommand.replace("${se.dmsUserDefaultDepartmentId}", CurrentESSession.getAttribute("dmsUserDefaultDepartmentId").toString());
    strCommand+=" order by 1";
    ESASQL esa = new ESASQL();
    ESASQL.result res = esa.SQLQuery(this.sProfileURI, this.dbName, this.tableName, strCommand, fields, 1, -1, false);
    clsStaticData.tra.debug(strCommand + " / Rows :  " + res.totalcount());
    this.records = res.records();
  }
  
  public String toString()
  {
    return "Link:DBName=" + this.dbName + ";TableName=" + this.tableName + ";ReturnField=" + this.returnField;
  }
  
  public Element toJdom(Vector<String> values)
    throws Exception
  {
    if (tolaod()) {
      load();
    }
    String labelField = this.returnField;
    if (this.srcFields.length() > 0) {
      labelField = this.srcFields.split(",")[0];
    }
    Element eltlink = new Element("link");
    eltlink.setAttribute("DBName", this.dbName);
    eltlink.setAttribute("TableName", this.tableName);
    eltlink.setAttribute("returnField", this.returnField);
    eltlink.setAttribute("srcFields", this.srcFields);
    Vector<String> distinctValues = new Vector();
    if (this.records != null)
    {
      eltlink.setAttribute("csCount", String.valueOf(this.records.size()));
      for (ESASQL.record rec : this.records)
      {
        HashMap<String, ESASQL.field> fields = rec.hshFields();
        Element eltitem = new Element("item");
        String strid = rec.ukValue();
        eltitem.setAttribute("id", strid);
        Element eltvalue = new Element("value");
        String strval = ((ESASQL.field)fields.get(clsStaticData.dPortalUpperCase() ? this.returnField.toUpperCase() : this.returnField)).fieldSQLValue();
        if ((strval == null) || (strval.length() == 0))
        {
          clsStaticData.tra.warn("Invalid link value in " + this);
        }
        else if (distinctValues.contains(strval))
        {
          clsStaticData.tra.warn("duplicate link value in " + this + " for " + strval);
        }
        else
        {
          distinctValues.add(strval);
          
          eltvalue.setText(strval);
          Element eltLabel = new Element("label");
          String strlabel = ((ESASQL.field)fields.get(clsStaticData.dPortalUpperCase() ? labelField.toUpperCase() : labelField)).fieldValue();
          eltLabel.setText(MiscTool.stringIsNullOrEmpty(strlabel) ? strval : strlabel);
          eltitem.addContent(eltvalue);
          eltitem.addContent(eltLabel);
          if (values != null) {
            eltitem.setAttribute("selected", String.valueOf(values.contains(strval)));
          }
          Element eltfields = new Element("fields");
          eltitem.addContent(eltfields);
          Vector<ESASQL.field> vectfields = rec.fields();
          for (ESASQL.field f : vectfields)
          {
            Element eltfield = new Element("field");
            eltfield.setAttribute("name", f.fieldName());
            
            Element eltValue = new Element("value");
            eltValue.addContent(new CDATA(f.fieldSQLValue()));
            eltfield.addContent(eltValue);
            
            Element eltVisibleValue = new Element("visiblevalue");
            eltVisibleValue.addContent(new CDATA(f.fieldValue()));
            eltfield.addContent(eltVisibleValue);
            


            eltfields.addContent(eltfield);
          }
          eltlink.addContent(eltitem);
        }
      }
    }
    return eltlink;
  }
  
  private boolean tolaod()
  {
    boolean bret = false;
    if ((this.records == null) && ((MiscTool.stringIsNullOrEmpty(this.searchFilter)) || ((!MiscTool.stringIsNullOrEmpty(this.searchFilter)) && (!MiscTool.stringIsNullOrEmpty(this.where))) || (this.mode.equals(Mode.SEARCH)))) {
      bret = true;
    }
    return bret;
  }
}
