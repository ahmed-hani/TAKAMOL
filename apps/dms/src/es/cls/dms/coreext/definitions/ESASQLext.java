package es.cls.dms.coreext.definitions;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Vector;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;
import org.jdom.CDATA;
import org.jdom.Element;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.commons.ESATools;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.rs.ESResultSet;
import es.cls.core.search.sql.ESASQL;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.Filter;
import es.cls.core.template.Template;
import es.cls.core.tools.ESRightException;
import es.cls.core.tools.MiscTool;
import es.cls.dms.exception.DMSException;

/**
 * <br/>
 * $ Revision: 1.62 $ <br/>
 * $ Date: yyyy/MM/dd HH:mm:ss $
 */
public class ESASQLext extends ESASQL
{
     
     /** SQL syntax */
     public static final class SQLSyntax
     {
          public static final String CST_UNION       = "UNION";
          public static final String CST_DISTINCT    = "DISTINCT";
          public static final String CST_DELETE      = "DELETE";
          public static final String CST_UPDATE      = "UPDATE";
          public static final String CST_SET         = "SET";
          public static final String CST_SELECT      = "SELECT";
          public static final String CST_INSERT      = "INSERT";
          public static final String CST_INSERTINTO  = "INSERT INTO";
          public static final String CST_FROM        = "FROM";
          public static final String CST_WHERE       = "WHERE";
          public static final String CST_ORDERBY     = "ORDER BY";
          public static final String CST_AND         = "AND";
          public static final String CST_OR          = "OR";
          public static final String CST_IN          = "IN";
          public static final String CST_CS_UK_FIELD = "CSUKFIELD";
          public static final String CST_NOT         = "NOT";
          public static final String CST_LIKE        = "LIKE";
          public static final String CST_DESC        = "DESC";
          public static final String CST_ASC         = "ASC";
          
          protected static final class Pattern
          {
               protected static final String _CSTSELECT   = "\\bselect\\b";
               protected static final String _CSTFROM     = "\\bfrom\\b";
               protected static final String _CST_WHERE   = "\\bwhere\\b";
               protected static final String _CST_ORDERBY = "\\border\\sby\\b";
               protected static final String _CST_GROUPBY = "\\bgroup\\sby\\b";
          }
     }
     
     /** Result Object */
     public class result
     {
          /** Number or results */
          private int            iTotalCount;
          /** Maximum page count */
          private int            iPageCount;
          /** Current page */
          private int            iCurrentPage;
          /** List of records */
          private Vector<record> vectRecords;
          /** show, update, insert, search, query */
          private String         sMode;
          
          private String         dbName;
          
          /**
           * Constructor
           * 
           * @param tdesc
           *             Table description
           * @param iTotalCount
           *             Number or results
           * @param iPageCount
           *             Maximum page count
           * @param iCurrentPage
           *             Current page
           * @param sMode
           *             show, update, insert, query, search
           */
          public result(int iTotalCount, int iPageCount, int iCurrentPage, String sMode, String dbName)
          {
               this.iTotalCount = iTotalCount;
               this.iPageCount = iPageCount;
               this.iCurrentPage = iCurrentPage;
               this.vectRecords = new Vector<record>();
               this.sMode = sMode;
               this.dbName = dbName;
          }
          
          /**
           * @return show, update, insert, search, query
           */
          public String mode()
          {
               return this.sMode;
          }
          
          /**
           * @return Number or results
           */
          public int totalcount()
          {
               return this.iTotalCount;
          }
          
          public String getDBName()
          {
               return this.dbName;
          }
          
          /**
           * @return Maximum page count
           */
          public int pageCount()
          {
               return this.iPageCount;
          }
          
          /**
           * @return Current page
           */
          public int currentPage()
          {
               return this.iCurrentPage;
          }
          
          /**
           * @return List of records
           */
          public Vector<record> records()
          {
               return this.vectRecords;
          }
          
          /**
           * add record to list
           * 
           * @param objRecord
           *             record
           */
          public void addRecord(record objRecord)
          {
               this.vectRecords.add(objRecord);
          }
          
          /**
           * @param bFullDesc
           *             get full table description (files, types, controls,...)
           * @return Result JDOM description <XMP> <Records> <DBName></DBName> <DBTable></DBTable> <TableName></TableName> <TableDesc></TableDesc> <TotalCount></TotalCount> <PageCount></PageCount> <CurrentPage></CurrentPage> <NumberOfPages></NumberOfPages> <Record> <UKName></UKName> <UKLabel></UKLabel> <UKType></UKType> <UKValue></UKValue> <Field> <FieldName></FieldName> <FieldLabel></FieldLabel> <FieldType></FieldType> <FieldValue></FieldValue> </Field> ... </Record> ... </Records> </XMP>
           */
          public Element jdom()
          {
               Element eltReturn = new Element(ResultTags._RECORDS);
               Element eltDBName;
               Element eltTotalCount , eltPageCount , eltCurrentPageNumber;
               Element eltNumberOfPages;
               
               eltDBName = new Element(ResultTags._DB_NAME);
               eltTotalCount = new Element(ResultTags._TOTAL_COUNT);
               eltPageCount = new Element(ResultTags._PAGE_COUNT);
               eltCurrentPageNumber = new Element(ResultTags._CURRENT_PAGE);
               eltNumberOfPages = new Element(ResultTags._NUMBER_OF_PAGES);
               
               int iNumberOfPages = this.iTotalCount / this.iPageCount;
               double dModulo = ((double) this.iTotalCount) % ((double) this.iPageCount);
               if (dModulo > 0)
               {
                    iNumberOfPages++;
               }
               eltDBName.addContent(new CDATA(this.getDBName()));
               eltTotalCount.addContent(new CDATA(String.valueOf(this.iTotalCount)));
               eltPageCount.addContent(new CDATA(String.valueOf(this.iPageCount)));
               eltCurrentPageNumber.addContent(new CDATA(String.valueOf(this.iCurrentPage)));
               eltNumberOfPages.addContent(new CDATA(String.valueOf(iNumberOfPages)));
               
               eltReturn.addContent(eltDBName);
               eltReturn.addContent(eltTotalCount);
               eltReturn.addContent(eltPageCount);
               eltReturn.addContent(eltCurrentPageNumber);
               eltReturn.addContent(eltNumberOfPages);
               
               int iSize = this.vectRecords.size();
               if (iSize > 0)
               {
                    record objRecord;
                    for (int i = 0; i < iSize; i++)
                    {
                         objRecord = this.vectRecords.get(i);
                         eltReturn.addContent(objRecord.JDOM());
                    }
               }
               return eltReturn;
          }
          
          public Element jdomGetRecords(String name)
          {
               Element eltReturn = new Element(name);
               Element eltFirstRecNbr , eltLastRecNbr;
               Element eltNumberOfRecords , eltRecordCount , eltPage , eltCurrentPage , eltNbrOfPages;
               long nbrPages = 0;
               
               eltFirstRecNbr = new Element("FirstRecNbr");
               eltLastRecNbr = new Element("LastRecNbr");
               eltNumberOfRecords = new Element("NumberOfRecords");
               eltRecordCount = new Element("RecordCount");
               eltNbrOfPages = new Element("NbrOfPages");
               eltPage = new Element("Page");
               eltCurrentPage = new Element("CurrentPage");
               
               if (this.iTotalCount % this.iPageCount != 0)
               {
                    nbrPages = (this.iTotalCount / this.iPageCount) + 1;
               }
               else
               {
                    nbrPages = this.iTotalCount / this.iPageCount;
               }
               
               eltFirstRecNbr.setText("-1");
               eltLastRecNbr.setText("-1");
               eltNumberOfRecords.setText(String.valueOf(this.iTotalCount));
               eltRecordCount.setText(String.valueOf(this.iPageCount));
               eltPage.setText(String.valueOf(this.iCurrentPage));
               eltCurrentPage.setText(String.valueOf(this.iCurrentPage));
               eltNbrOfPages.setText(String.valueOf(nbrPages));
               
               eltReturn.addContent(eltFirstRecNbr);
               eltReturn.addContent(eltLastRecNbr);
               eltReturn.addContent(eltNumberOfRecords);
               eltReturn.addContent(eltRecordCount);
               eltReturn.addContent(eltPage);
               eltReturn.addContent(eltCurrentPage);
               eltReturn.addContent(eltNbrOfPages);
               
               int iSize = this.vectRecords.size();
               if (iSize > 0)
               {
                    record objRecord;
                    for (int i = 0; i < iSize; i++)
                    {
                         objRecord = this.vectRecords.get(i);
                         eltReturn.addContent(objRecord.jdomGetRecords());
                    }
               }
               
               return eltReturn;
          }
     }
     
     /** Record object */
     public class record
     {
          /** Record Identifier value */
          private String        sUKValue;
          /** Record idenfitier Field */
          private String        sUKName;
          /** Record idenfitier type */
          private String        sUKType;
          /** Record idenfitier Label */
          private String        sUKLabel;
          /** Fields list */
          private Vector<field> vectFields;
          
          /**
           * Constructor
           * 
           * @param sUKValue
           *             Record Identifier value
           * @param sUKName
           *             Record idenfitier Field
           * @param sUKType
           *             Record idenfitier type
           * @param sUKLabel
           *             Record idenfitier Label
           */
          protected record(String sUKValue, String sUKName, String sUKType, String sUKLabel)
          {
               this.sUKValue = sUKValue;
               this.sUKName = sUKName;
               this.sUKType = sUKType;
               this.sUKLabel = sUKLabel;
               this.vectFields = new Vector<field>();
          }
          
          /**
           * @return Record Identifier value
           */
          public String ukValue()
          {
               return this.sUKValue;
          }
          
          /**
           * @return Record Identifier Field
           */
          public String ukName()
          {
               return this.sUKName;
          }
          
          /**
           * @return Record Identifier type
           */
          public String ukType()
          {
               return this.sUKType;
          }
          
          /**
           * @return Record Identifier label
           */
          public String ukLabel()
          {
               return this.sUKLabel;
          }
          
          /**
           * @return Fields list
           */
          public Vector<field> fields()
          {
               return this.vectFields;
          }
          
          /**
           * @return Hash fields (key = SQL Field)
           */
          public HashMap<String, field> hshFields()
          {
               HashMap<String, field> hshReturn = new HashMap<String, field>();
               field objField;
               int iSizeFields;
               iSizeFields = this.vectFields.size();
               for (int iFields = 0; iFields < iSizeFields; iFields++)
               {
                    objField = this.vectFields.get(iFields);
                    hshReturn.put(objField.fieldName() , objField);
               }
               return hshReturn;
          }
          
          /**
           * add field to list
           * 
           * @param objField
           *             field
           */
          protected void addField(field objField)
          {
               this.vectFields.add(objField);
          }
          
          /**
           * @param bFullDesc
           *             full description
           * @return Result JDOM description <XMP> <Record> <UKName></UKName> <UKLabel></UKLabel> <UKType></UKType> <UKValue></UKValue> <Field> <FieldName></FieldName> <FieldLabel></FieldLabel> <FieldType></FieldType> <FieldValue></FieldValue> </Field> ... </Record> </XMP>
           */
          public Element JDOM()
          {
               Element eltReturn = new Element(ResultTags._RECORD);
               Element eltUKValue , eltUKName , eltUKType , eltUKLabel;
               eltUKValue = new Element(ResultTags._UK_VALUE);
               eltUKName = new Element(ResultTags._UK_NAME);
               eltUKType = new Element(ResultTags._UK_TYPE);
               eltUKLabel = new Element(ResultTags._UK_LABEL);
               
               eltUKValue.addContent(new CDATA(this.sUKValue));
               eltUKName.addContent(new CDATA(this.sUKName));
               eltUKType.addContent(new CDATA(this.sUKType));
               eltUKLabel.addContent(new CDATA(this.sUKLabel));
               
               eltReturn.addContent(eltUKName);
               eltReturn.addContent(eltUKLabel);
               eltReturn.addContent(eltUKType);
               eltReturn.addContent(eltUKValue);
               
               int iSize = this.vectFields.size();
               if (iSize > 0)
               {
                    field objField;
                    for (int i = 0; i < iSize; i++)
                    {
                         objField = this.vectFields.get(i);
                         eltReturn.addContent(objField.jdom());
                    }
               }
               return eltReturn;
          }
          
          public Element jdomGetRecords()
          {
               Element eltReturn = new Element("record");
               Element eltCSUKFIELD , eltUniqueKeyValue;
               eltCSUKFIELD = new Element("CSUKFIELD");
               eltUniqueKeyValue = new Element("UniqueKeyValue");
               
               eltCSUKFIELD.setText(this.sUKValue);
               eltCSUKFIELD.setAttribute("label" , "CSUKFIELD");
               eltUniqueKeyValue.setText(this.sUKValue);
               
               eltReturn.addContent(eltCSUKFIELD);
               eltReturn.addContent(eltUniqueKeyValue);
               
               int iSize = this.vectFields.size();
               if (iSize > 0)
               {
                    field objField;
                    for (int i = 0; i < iSize; i++)
                    {
                         objField = this.vectFields.get(i);
                         eltReturn.addContent(objField.jdomGetRecords());
                    }
               }
               return eltReturn;
          }
     }
     
     /** Fielfd object */
     public class field
     {
          /** Field description */
          /** Field name */
          private String sFieldName;
          /** Field type */
          private String sFieldType;
          /** Field label */
          private String sFieldLabel;
          /** Field value */
          private String sFieldValue;
          /** SQL Field value */
          private String sSQLFieldValue;
          /** SQL Field Object value */
          private Object oSQLField;
          
          /**
           * Constructor
           * 
           * @param objTableDesc
           *             Table description
           * @param sFieldName
           *             Field name
           * @param sFieldType
           *             Field type
           * @param sFieldLabel
           *             Field label
           * @param sFieldValue
           *             Field value
           * @param sSQLFieldValue
           *             SQLField value
           */
          protected field(String sFieldName, String sFieldType, String sFieldLabel, String sFieldValue, String sSQLFieldValue, Object oSQLField)
          {
               this.sFieldName = sFieldName;
               this.sFieldType = sFieldType;
               this.sFieldLabel = sFieldLabel;
               this.sFieldValue = sFieldValue;
               this.sSQLFieldValue = sSQLFieldValue;
               this.oSQLField = oSQLField;
          }
          
          /** Field name */
          public String fieldName()
          {
               return this.sFieldName;
          }
          
          /** Field type */
          public String fieldType()
          {
               return this.sFieldType;
          }
          
          /** Field label */
          public String fieldLabel()
          {
               return this.sFieldLabel;
          }
          
          /** Field value */
          public String fieldValue()
          {
               return this.sFieldValue;
          }
          
          /** SQL Field value */
          public String fieldSQLValue()
          {
               return this.sSQLFieldValue;
          }
          
          /** SQL Object value */
          public Object fieldSQLObject()
          {
               return this.oSQLField;
          }
          
          /**
           * @param bFullDesc
           *             Full description
           * @return Result JDOM description <XMP> <Field> <FieldName></FieldName> <FieldLabel></FieldLabel> <FieldType></FieldType> <FieldValue></FieldValue> <SQLFieldValue></SQLFieldValue> </Field> </XMP>
           */
          public Element jdom()
          {
               Element eltReturn = new Element(ResultTags._FIELD);
               Element eltFieldValue , eltSQLFieldValue , eltFieldName , eltFieldType;
               Element eltFieldLabel , eltSQLFieldObject;
               eltFieldValue = new Element(ResultTags._FIELD_VALUE);
               eltSQLFieldValue = new Element(ResultTags._SQL_FIELD_VALUE);
               eltSQLFieldObject = new Element(ResultTags._SQL_FIELD_OBJECT);
               eltFieldName = new Element(ResultTags._FIELD_NAME);
               eltFieldType = new Element(ResultTags._FIELD_TYPE);
               eltFieldLabel = new Element(ResultTags._FIELD_LABEL);
               
               eltFieldValue.addContent(new CDATA(this.sFieldValue));
               eltSQLFieldValue.addContent(new CDATA(this.sSQLFieldValue));
               eltSQLFieldObject.addContent(new CDATA(this.oSQLField == null ? "" : this.oSQLField.toString()));
               eltFieldName.addContent(new CDATA(this.sFieldName));
               eltFieldType.addContent(new CDATA(this.sFieldType));
               eltFieldLabel.addContent(new CDATA(this.sFieldLabel));
               
               eltReturn.addContent(eltFieldName);
               eltReturn.addContent(eltFieldLabel);
               eltReturn.addContent(eltFieldType);
               eltReturn.addContent(eltFieldValue);
               eltReturn.addContent(eltSQLFieldValue);
               eltReturn.addContent(eltSQLFieldObject);
               
               return eltReturn;
          }
          
          public Element jdomGetRecords()
          {
               Element eltReturn = new Element(this.sFieldName);
               eltReturn.addContent(new CDATA(this.sFieldValue));
               eltReturn.setAttribute("name" , this.sFieldName);
               eltReturn.setAttribute("label" , this.sFieldLabel);
               return eltReturn;
          }
     }
     
     /** */
     
     /**
      * Constructor
      */
     public ESASQLext()
     {
          super();
          this.bUpperCase = clsStaticData.dPortalUpperCase();
          this.bTranslate = true; // sd.getParamValue("FieldDesc").equalsIgnoreCase("dico");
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
      * @param tdesc
      * @return result set
      * @throws Exception
      */
     private ResultSet prepareAndExecuteQuery(String sqlCommand, List<Field> parameters, DBUtil dbData, int maxRows, int currentPage,
               String pageRecording) throws Exception
     {
          ResultSet rs = null;
          
          if (!pageRecording.equalsIgnoreCase("no"))
          {
               rs = dbData.execQueryPrepareStatement(null , sqlCommand , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY);
          }
          else
          {
               rs = new ESResultSet(sqlCommand , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY , maxRows , currentPage ,
                         ESResultSet.MODE.LAZY , dbData);
          }
          
          return rs;
     }
     
     /**
      * do SQL search from statement and fields
      * 
      * @param objProfile
      *             Profile
      * @param tdesc
      *             Table description
      * @param statement
      *             SQL Query statement
      * @param fields
      *             Field list statement
      * @param sMode
      *             Mode (query,show,update)
      * @param iCurrentPage
      *             Current page
      * @param iPageCount
      *             Maximum page count
      * @param bForceAllfields
      *             force to obtain all fields
      * @return result object
      * @throws Exception
      */
     private result sqlView(List<FilteredTableDesc> ftableList, String statement, List<DBUtil.Field> fields, int iCurrentPage, int iPageCount,
               boolean bForceAllfields, int customMaxRows, DMSModifyFcts modify) throws Exception
     {
          
          result resultReturn = null;
          DBUtil dbData = null;
          ResultSet rs = null;
          Perm objPerm = Perm.queryPerm();
          int maxRowCount = 0;
          String dbName = StringUtils.EMPTY;
          String recordPaging = StringUtils.EMPTY;
          TableDesc tdesc = null;
          for (FilteredTableDesc fTable : ftableList)
          {
               if (fTable.getTdesc() != null)
               {
                    tdesc = fTable.getTdesc();
                    if (dbName.isEmpty())
                    {
                         dbName = tdesc.getDBName();
                    }
                    
                    if (customMaxRows < 0)
                    {
                         maxRowCount = 5000;
                    }
                    else if (customMaxRows == 0)
                    {
                         if (maxRowCount == 0 || tdesc.getQueryMaxRows() < maxRowCount)
                         {
                              maxRowCount = tdesc.getQueryMaxRows();
                         }
                    }
                    else
                    {
                         maxRowCount = customMaxRows;
                         
                    }
                    if (recordPaging.isEmpty() || !tdesc.getRecordsPaging().equalsIgnoreCase("no"))
                    {
                         recordPaging = tdesc.getRecordsPaging();
                    }
                    
                    else if (!tdesc.getDBName().equals(dbName))
                    {
                         throw new DMSException("Must be connected to the same DB");
                    }
                    
                    ESATools.hasRightOnTable(tdesc.getDBName() , tdesc.getTableName() , this.getUsercode() , objPerm ,
                              new ESRightException("NoRightOnTable" , new String[] {
                                        QueryModes.CST_QUERY, tdesc.getDBName(), tdesc.getTableName() }));
               }
               
          }
          String sQuery = getFilteredSQLQuery(null , ftableList , statement , CST_ESA);
          int iTotalCount = -1;
          int iMaxCount;
          if (iPageCount == -1)
          {
               iMaxCount = maxRowCount;
          }
          else
          {
               iMaxCount = iPageCount;
          }
          
          try
          {
        	  if(modify != null)
        	  {
        		  dbData = modify.getFromDBUtilPool(dbName);
        		  dbData.setAutoCommit(false);
        	  }
        	  else
        	  {
        		  dbData = new DBUtil(dbName);  
        	  }
               
               dbData.checkQuery(sQuery);
               if (fields == null)
               {
                    fields = new ArrayList<DBUtil.Field>();
               }
               
               rs = prepareAndExecuteQuery(sQuery , new Vector<DBUtil.Field>(fields) , dbData , iMaxCount , iCurrentPage , recordPaging);
               
               // rs = dbData.execQueryPrepareStatement(tdesc.getTableName(),
               // sQuery, new
               // Vector<DBUtil.Field>(fields),
               // ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
               
               if (rs != null && !recordPaging.equalsIgnoreCase("no"))
               {
                    int iCount = 0;
                    // get number of records
                    rs.last();
                    iTotalCount = rs.getRow();
                    // get first record in resultset
                    int iFirst = 0;
                    if (iCurrentPage > 1)
                    {
                         iFirst = (iCurrentPage - 1) * iMaxCount;
                         if (iFirst > iTotalCount)
                         {
                              iFirst = 0;
                              iCurrentPage = 1;
                         }
                    }
                    else
                    {
                         iCurrentPage = 1;
                         iFirst = 0;
                    }
                    if (iFirst > 0)
                    {
                         rs.absolute(iFirst);
                    }
                    else
                    {
                         rs.beforeFirst();
                    }
                    resultReturn = new result(iTotalCount , iMaxCount , iCurrentPage , QueryModes.CST_QUERY , dbName);
                    while (rs.next() && iCount < iMaxCount)
                    {
                    	record objrecord = null;
                    	if(ftableList.size() == 1)
                    	{
                    		ESASQL.record ukRecord = super.getRecordUK(rs, ftableList.get(0).getTdesc());
                    		objrecord = new record(ukRecord.ukValue(), ukRecord.ukName(), ukRecord.ukType(), ukRecord.ukLabel());
                    	}
                    	else
                    	{
                    		objrecord = getRecordUK(iCount);
                    	}
                         
                         getFields(dbData , rs , objrecord , QueryModes.CST_QUERY , bForceAllfields);
                         resultReturn.addRecord(objrecord);
                         iCount++;
                    }
               }
               else
               {
                    resultReturn = new result(iTotalCount , iMaxCount , 0 , QueryModes.CST_QUERY , dbName);
               }
          }
          finally
          {
               DBUtil.closeRS(rs);
         	  if(modify == null)
         	  {
         		 DBUtil.close(dbData);  
         	  }
          }
          
          int iIdxWhere = -1;
          String sLCaseSQLQuery = statement.toLowerCase();
          Pattern tpWhere = Pattern.compile(SQLSyntax.Pattern._CST_WHERE , Pattern.MULTILINE | Pattern.DOTALL);
          String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseSQLQuery));
          if (sTabSplitWhere.length > 1)
          {
               iIdxWhere = sTabSplitWhere[0].length();
          }
          if (iIdxWhere != -1)
          {
               statement.substring(iIdxWhere);
          }
          
          return resultReturn;
     }
     
     /**
      * verify Filters and Profiles JOIN
      * 
      * @param params
      *             clsParams or null
      * @param tdesc
      *             Table description
      * @param sSQLQuery
      *             SQL Query
      * @param userCode
      *             User Code
      * @param objProfile
      *             Profile or null
      * @param sContextPrf
      *             Profile context
      * @return SQL query
      */
     public static final String getFilteredSQLQuery(clsParams params, List<FilteredTableDesc> fTableList, String userCode, String sSQLQuery,
               String sContextPrf)
     {
          String sFilter , sLCaseSQLQuery;
          StringBuffer sbBuf = new StringBuffer(sSQLQuery);
          sFilter = StringUtils.EMPTY;
          try
          {
               List<String> esFilterList = new ArrayList<String>();
               Filter esFilter = null;
               
               for (FilteredTableDesc fTable : fTableList)
               {
                    esFilter = new Filter();
                    esFilterList.add(esFilter.getFilter(userCode , Filter.STR_FILTER_TYPE_SQL , fTable.getTdesc().getDBName() ,
                              fTable.getTdesc().getTableName()));
               }
               
               if (null != esFilterList && !esFilterList.isEmpty())
               {
                    sFilter += MiscTool.collectionToString(esFilterList , " " + SQLSyntax.CST_AND + " ");
               }
               
               if (sSQLQuery.length() > 0 && sFilter.trim().length() > 0)
               {
                    int iIdxWhere , iIdxOrdGrp , iIdxOrd , iIdxGrp;
                    Template tmpl;
                    
                    tmpl = new Template();
                    if (params != null)
                    {
                         // replace variables with request parameters / attributes
                         sFilter = tmpl.fillParams(sFilter , params.getReqObj());
                    }
                    // replace ${sd.xxx} variables with static data
                    sFilter = tmpl.fillParams(sFilter);
                    // replace ={se.xxx} variables with session variales
                    sFilter = tmpl.fillParamsSession(sFilter);
                    
                    sLCaseSQLQuery = sSQLQuery.toLowerCase();
                    
                    iIdxWhere = -1;
                    iIdxOrd = -1;
                    iIdxGrp = -1;
                    
                    // Find first Where
                    Pattern tpWhere = Pattern.compile(SQLSyntax.Pattern._CST_WHERE , Pattern.MULTILINE | Pattern.DOTALL);
                    String[] sTabSplitWhere = tpWhere.split(new StringBuffer(sLCaseSQLQuery));
                    if (sTabSplitWhere.length > 1)
                    {
                         iIdxWhere = sTabSplitWhere[0].length();
                    }
                    // Find first Order by
                    Pattern tpOrderBy = Pattern.compile(SQLSyntax.Pattern._CST_ORDERBY , Pattern.MULTILINE | Pattern.DOTALL);
                    String[] sTabSplitOrderBy = tpOrderBy.split(new StringBuffer(sLCaseSQLQuery));
                    if (sTabSplitOrderBy.length > 1)
                    {
                         iIdxOrd = sTabSplitOrderBy[0].length();
                    }
                    // Find first Group by
                    Pattern tpGroupBy = Pattern.compile(SQLSyntax.Pattern._CST_GROUPBY , Pattern.MULTILINE | Pattern.DOTALL);
                    String[] sTabSplitGroupBy = tpGroupBy.split(new StringBuffer(sLCaseSQLQuery));
                    if (sTabSplitGroupBy.length > 1)
                    {
                         iIdxGrp = sTabSplitGroupBy[0].length();
                    }
                    // Normalement ordre group by ... order by ...
                    // Aucune raison de trouver order by ... group by ...
                    // !!!!
                    if (iIdxOrd != -1 && iIdxGrp != -1)
                    {
                         if (iIdxOrd < iIdxGrp)
                         {
                              iIdxOrdGrp = iIdxOrd;
                         }
                         else
                         {
                              iIdxOrdGrp = iIdxGrp;
                         }
                    }
                    else
                    {
                         if (iIdxOrd != -1)
                         {
                              iIdxOrdGrp = iIdxOrd;
                         }
                         else if (iIdxGrp != -1)
                         {
                              iIdxOrdGrp = iIdxGrp;
                         }
                         else
                         {
                              iIdxOrdGrp = -1;
                         }
                    }
                    if (iIdxWhere == -1)
                    {
                         sFilter = " " + SQLSyntax.CST_WHERE + " (" + sFilter + ") ";
                    }
                    else
                    {
                         sbBuf.insert(iIdxWhere + 5 , " (");
                         if (iIdxOrdGrp != -1)
                         {
                              iIdxOrdGrp++;
                         }
                         sFilter = ") " + SQLSyntax.CST_AND + " (" + sFilter + ") ";
                    }
                    if (iIdxOrdGrp == -1)
                    {
                         sbBuf.append(sFilter);
                    }
                    else
                    {
                         sbBuf.insert(iIdxOrdGrp , sFilter);
                    }
               }
          }
          catch (Exception e)
          {
               // showMessage(e);
               es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
          }
          finally
          {}
          String sReturn;
          sReturn = sbBuf.toString();
          
          for (FilteredTableDesc fTable : fTableList)
          {
               if (fTable.getProfileObject() != null)
               {
                    sReturn = fTable.getProfileObject().joinCommand(fTable.getTdesc().getDBName() , fTable.getTdesc().getTableName() , sReturn ,
                              sContextPrf);
               }
          }
          return sReturn;
     }
     
     /**
      * verify Filters and Profiles JOIN
      * 
      * @param params
      *             clsParams or null
      * @param tdesc
      *             Table description
      * @param sSQLQuery
      *             SQL Query
      * @param objProfile
      *             Profile or null
      * @param sContextPrf
      *             Profile context
      * @return SQL query
      */
     public static final String getFilteredSQLQuery(clsParams params, List<FilteredTableDesc> fTableList, String sSQLQuery, String sContextPrf)
     {
          return getFilteredSQLQuery(params , fTableList , CurrentESSession.getUserCode() , sSQLQuery , sContextPrf);
     }
     
     /**
      * get record object
      * 
      * @param rs
      *             Resulset to the current position
      * @param tdesc
      *             Table description
      * @return record Object
      */
     protected record getRecordUK(int counter)
     {
          record objrecord;
          String sUKValue = null;
          sUKValue = new Integer(counter).toString();
          
          String sUKField = SQLSyntax.CST_CS_UK_FIELD;
          String sUKType = new Integer(java.sql.Types.VARCHAR).toString();
          String sUKLabel = SQLSyntax.CST_CS_UK_FIELD;
          String sUKName = sUKField;
          if (this.bUpperCase)
          {
               sUKName = sUKField.toUpperCase();
          }
          objrecord = new record(sUKValue , sUKName , sUKType , sUKLabel);
          return objrecord;
     }
     
     /**
      * update Record object with fields object
      * 
      * @param dbData
      *             db connexion
      * @param rs
      *             Resulset to the current position
      * @param objTableDesc
      *             Table description
      * @param objrecord
      *             record object to update
      * @param sMode
      *             "show", "update", ...
      * @param bForceAllfields
      *             force to obtain all fields
      * @param hshCache
      *             getKeyValues cache
      * @throws Exception
      */
     protected void getFields(DBUtil dbData, ResultSet rs, record objrecord, String sMode, boolean bForceAllfields) throws Exception
     {
          ResultSetMetaData rsmd = rs.getMetaData();
          int iNbColumns = rsmd.getColumnCount();
          String sColName , sFieldName , sSQLFieldValue , sFieldValue , sFieldLabel , sFieldType;
          for (int i = 1; i <= iNbColumns; i++)
          {
               sColName = rsmd.getColumnLabel(i);
               if (bForceAllfields || sMode.equalsIgnoreCase(QueryModes.CST_QUERY))
               {
                    if (this.bUpperCase)
                    {
                         sFieldName = sColName.toUpperCase();
                    }
                    else
                    {
                         sFieldName = sColName;
                    }
                    sFieldValue = dbData.getFieldValue(rs , rsmd , i , null);
                    if (sFieldValue == null)
                    {
                         sFieldValue = "";
                    }
                    Object oSQLField = dbData.getFieldObject(rs , rsmd , i);
                    sSQLFieldValue = sFieldValue;
                    
                    sFieldLabel = sColName;
                    sFieldType = StringUtils.EMPTY;
                    
                    field objField = new field(sFieldName , sFieldType , sFieldLabel , sFieldValue , sSQLFieldValue , oSQLField);
                    objrecord.addField(objField);
               }
          }
     }
     
     /**
      * do SQL search
      * 
      * @param objProfile
      *             Profile
      * @param tdesc
      *             Table description
      * @param sSQLQuery
      *             SQL Query
      * @param sMode
      *             Mode (query,show,update)
      * @param iCurrentPage
      *             Current page
      * @param iPageCount
      *             Maximum page count
      * @param bForceAllfields
      *             force to obtain all fields
      * @return result object
      * @throws Exception
      */
     public result sqlView(List<FilteredTableDesc> fTableList, String sSQLQuery, int iCurrentPage, int iPageCount, boolean bForceAllfields, DMSModifyFcts modify)
               throws Exception
     {
          return sqlView(fTableList , sSQLQuery , null , iCurrentPage , iPageCount , bForceAllfields , -1, modify);
     }
     
     /**
      * do SQL search
      * 
      * @param objProfile
      *             Profile
      * @param tdesc
      *             Table description
      * @param sSQLQuery
      *             SQL Query
      * @param sMode
      *             Mode (query,show,update)
      * @param iCurrentPage
      *             Current page
      * @param iPageCount
      *             Maximum page count
      * @param bForceAllfields
      *             force to obtain all fields
      * @return result object
      * @throws Exception
      */
     public result sqlView(List<FilteredTableDesc> fTableList, String sSQLQuery, int iCurrentPage, int iPageCount, boolean bForceAllfields, int customMaxRows,  DMSModifyFcts modify)
               throws Exception
     {
          return sqlView(fTableList , sSQLQuery , null , iCurrentPage , iPageCount , bForceAllfields , customMaxRows, modify);
     }
     
     public result SQLView(List<FilteredTableDesc> fTableList, String statement, List<Field> fields, DMSModifyFcts modify ) throws Exception
     {
          return sqlView(fTableList , statement , fields , -1 , -1 , false , -1, modify);
     }
     
}
