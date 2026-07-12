/**
 * 
 */
package es.cls.dms.coreext.definitions;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Pattern;

import org.apache.commons.lang.StringUtils;

import es.cls.bam.bamTools;
import es.cls.bam.actions.bamActionsDflt;
import es.cls.core.commons.ESATools;
import es.cls.core.commons.ESATools.Perm;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.core.db.rs.ESResultSet;
import es.cls.core.tools.ESRightException;
import es.cls.prf.prfObject;
import es.cls.prf.prfObjectManager;
import es.cls.prf.prfProfileAPI;
import es.cls.uri.ESURI;
import es.cls.uri.URISolver;
import es.cls.uri.driver.ESDB;
import es.cls.uri.driver.ESPRF;
import es.face.search.ESASearch;

/**
 * @author ara
 *
 */
public class ESASearchext extends ESASearch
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
     
     /** Is BAM Enabled */
     private boolean bSQLEnableBAM;
     
     /** Disable BAM */
     protected void disableSQLBAM()
     {
          this.bSQLEnableBAM = false;
     }
     
     /** Enable BAM */
     protected void enableSQLBAM()
     {
          this.bSQLEnableBAM = true;
     }
     
     public result SQL(prfProfileAPI prf, TableDesc tdesc, List<Field> fieldRs, List<Field> fields, DMSModifyFcts modify) throws Exception
     {
          return sql(prf , tdesc , fieldRs , fields , QueryModes.CST_QUERY , -1 , -1 , false, modify);
     }
     
     public result SQL(TableDesc tdesc, List<Field> fieldRs, List<Field> fields, DMSModifyFcts modify) throws Exception
     {
          return sql(null , tdesc , fieldRs , fields , QueryModes.CST_QUERY , -1 , -1 , false, modify);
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
     private result sql(prfProfileAPI objProfile, TableDesc tdesc, List<DBUtil.Field> fieldRS, List<DBUtil.Field> fields, String sMode,
               int iCurrentPage, int iPageCount, boolean bForceAllfields, DMSModifyFcts modify) throws Exception
     {
          long lBegin = System.currentTimeMillis();
          result resultReturn = null;
          //DBUtilext dbData = null;
          DBUtilext dbData = null;
          ResultSet rs = null;
          Perm objPerm = Perm.queryPerm();
          String statement = StringUtils.EMPTY;
          if (sMode.equals(QueryModes.CST_UPDATE))
          {
               objPerm = Perm.updatePerm();
          }
          ESATools.hasRightOnTable(tdesc.getDBName() , tdesc.getTableName() , this.getUsercode() , objPerm , new ESRightException("NoRightOnTable" ,
                    new String[] { sMode, tdesc.getDBName(), tdesc.getTableName() }));
          
          int iTotalCount = -1;
          String sUkValue = "";
          int iMaxCount;
          if (iPageCount == -1)
          {
               iMaxCount = tdesc.getQueryMaxRows();
          }
          else
          {
               iMaxCount = iPageCount;
          }
          
          try
          {
               HashMap<String, String> hshCache = new HashMap<String, String>();
               if(modify == null)
               {
            	   dbData = new DBUtilext(tdesc.getDBName());
            	   
               }
               else
            	{
            	   dbData = new DBUtilext(modify.getFromDBUtilPool(tdesc.getDBName()));
            	   dbData.setAutoCommit(false);
            	}
               statement = dbData.getQuery(tdesc.getTableName() , fieldRS , fields);
               String sQuery = getFilteredSQLQuery(null , tdesc , statement , objProfile , CST_ESA);
               dbData.getDBUtil().checkQuery(sQuery);
               if (fields == null)
               {
                    fields = new ArrayList<DBUtil.Field>();
               }
               
               rs = prepareAndExecuteQuery(sQuery , (fields) , dbData , tdesc , iMaxCount , iCurrentPage);
               
               // rs = dbData.execQueryPrepareStatement(tdesc.getTableName(),
               // sQuery, new
               // Vector<DBUtil.Field>(fields),
               // ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
               
               if (rs != null && !tdesc.getRecordsPaging().equalsIgnoreCase("no"))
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
                    resultReturn = new result(tdesc , iTotalCount , iMaxCount , iCurrentPage , sMode);
                    while (rs.next() && iCount < iMaxCount)
                    {
                         record objrecord = getRecordUK(rs , tdesc);
                         sUkValue = objrecord.ukValue();
                         getFields(dbData.getDBUtil() , rs , resultReturn.tableDesc() , objrecord , sMode , bForceAllfields , hshCache);
                         resultReturn.addRecord(objrecord);
                         iCount++;
                    }
               }
               else
               {
                    resultReturn = new result(tdesc , iTotalCount , iMaxCount , 0 , sMode);
               }
          }
          finally
          {
               DBUtil.closeRS(rs);
               if(modify == null)
               {
            	   DBUtil.close(dbData.getDBUtil());   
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
          String sWhere = "*";
          if (iIdxWhere != -1)
          {
               sWhere = statement.substring(iIdxWhere);
          }
          
          long lEnd = System.currentTimeMillis();
          if (this.bSQLEnableBAM)
          {
               long lTime = lEnd - lBegin;
               if (objProfile != null)
               {
                    if (sMode.equals(QueryModes.CST_QUERY))
                    {
                         try
                         {
                              ESPRF uri;
                              uri = new ESPRF(ESPRF.toURI(objProfile.prfDBName() , objProfile.profile().getProfileCode() , ""));
                              bamTools.logActionRcdCheckTableName(bamActionsDflt.SEARCH , CST_ESA , sWhere , "" , null , uri , String.valueOf(lTime) ,
                                        String.valueOf(iTotalCount));
                         }
                         catch (Exception e)
                         {
                              es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
                         }
                    }
                    else if (sMode.equals(QueryModes.CST_SHOW) || sMode.equals(QueryModes.CST_UPDATE))
                    {
                         try
                         {
                              ESURI uri;
                              prfObjectManager objMng;
                              uri = URISolver.resolve(ESDB.toURI(objProfile.profile().getProfileDBName() , objProfile.profile().getProfileDBTable() ,
                                        sUkValue));
                              objMng = new prfObjectManager(uri , objProfile);
                              objMng.doAction(prfObject.RMActions.GET , CST_ESA , sMode , "" , String.valueOf(lTime) , "1");
                         }
                         catch (Exception e)
                         {
                              es.cls.core.clsStaticData.tra.error(e.getMessage() , e);
                         }
                    }
               }
               else
               {
                    ESURI uri;
                    if (sMode.equals(QueryModes.CST_QUERY))
                    {
                         uri = URISolver.resolve(ESDB.toURI(tdesc.getDBName() , tdesc.getTableName() , ""));
                         bamTools.logActionRcdCheckTableName(bamActionsDflt.SEARCH , CST_ESA , sWhere , "" , uri , null , String.valueOf(lTime) ,
                                   String.valueOf(iTotalCount));
                    }
                    else if (sMode.equals(QueryModes.CST_SHOW) || sMode.equals(QueryModes.CST_UPDATE))
                    {
                         uri = URISolver.resolve(ESDB.toURI(tdesc.getDBName() , tdesc.getTableName() , sUkValue));
                         bamTools.logActionRcdCheckTableName(bamActionsDflt.GET , CST_ESA , sMode , "" , uri , null , String.valueOf(lTime) , "1");
                    }
               }
          }
          return resultReturn;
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
     private ResultSet prepareAndExecuteQuery(String statement, List<Field> parameters, DBUtilext dbData, TableDesc tdesc, int maxRows,
               int currentPage) throws Exception
     {
          ResultSet rs = null;
          String strTableName = tdesc.getTableName();
          
          if (!tdesc.getRecordsPaging().equalsIgnoreCase("no"))
          {
               rs = dbData.getDBUtil().execQueryPrepareStatement(strTableName , statement , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE ,
                         ResultSet.CONCUR_READ_ONLY);
          }
          else
          {
               
               rs = new ESResultSet(statement , parameters , ResultSet.TYPE_SCROLL_INSENSITIVE , ResultSet.CONCUR_READ_ONLY , maxRows , currentPage ,
                         ESResultSet.MODE.LAZY , dbData.getDBUtil());
          }
          
          return rs;
     }
}
