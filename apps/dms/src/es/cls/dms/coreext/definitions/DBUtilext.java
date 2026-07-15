/**
 * 
 */
package es.cls.dms.coreext.definitions;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.JDBCDriverInfo;
import es.cls.core.tools.ESException;

/**
 * @author ara
 *
 */
public class DBUtilext
{
	private DBUtil dbutil = null;
     
     public DBUtilext() throws SQLException
     {
          dbutil = new DBUtil();
          
          // TODO Auto-generated constructor stub
     }
     
     public DBUtilext(String strDBName) throws SQLException
     {
    	 dbutil = new DBUtil(strDBName);
          // TODO Auto-generated constructor stub
     }

     public DBUtilext(DBUtil dbutil) throws SQLException
     {
    	 this.dbutil = dbutil; 
          // TODO Auto-generated constructor stub
     }
     
     /**
      * This method sets the Connection object AutoCommit mode
      *
      *@param blnAutoCommitType
      *            The AutoCommit type true/false
      */
     public void setAutoCommit(boolean blnAutoCommitType) {
         try {
             dbutil.setAutoCommit(blnAutoCommitType);
         }
         catch (Exception e) {
             clsStaticData.tra.warn(e.getMessage());
         }
     }
     
     public DBUtil getDBUtil()
     {
    	 return dbutil;
     }
     
     public ResultSet execQueryPrepareStatement(String strTableName, List<DBUtil.Field> vFieldsRS, List<DBUtil.Field> vFieldsWhere, int rsType, int rsConcurrency)
               throws SQLException, ESException
     {
          // vFieldsRS can be null, which means "select *"
          return execQueryPrepareStatement(strTableName , (vFieldsRS != null) ? new Vector<DBUtil.Field>(vFieldsRS) : null ,
                    new Vector<DBUtil.Field>(vFieldsWhere) , rsType , rsConcurrency);
     }
     
     public ResultSet execQueryPrepareStatement(String strTableName, Vector<DBUtil.Field> vFieldsRS, Vector<DBUtil.Field> vFieldsWhere, int rsType,
               int rsConcurrency) throws SQLException, ESException
     {
          
          return execQueryPrepareStatement(strTableName , vFieldsRS , vFieldsWhere , "and" , null , "asc" , false , rsType , rsConcurrency);
     }
     
     /**
      * 
      * @param strTableName
      * @param lFieldsRS
      * @param lFieldsWhere
      * @param operator
      * @param lFieldOrderBy
      * @param direction
      * @return
      * @throws SQLException
      * @throws ESException
      */
     public ResultSet execQueryPrepareStatement(String strTableName, List<DBUtil.Field> lFieldsRS, List<DBUtil.Field> lFieldsWhere, String operator,
               List<DBUtil.Field> lFieldOrderBy, String direction, int rsType, int rsConcurrency) throws SQLException, ESException
     {
          
          return execQueryPrepareStatement(strTableName , lFieldsRS , lFieldsWhere , operator , lFieldOrderBy , direction , false , rsType ,
                    rsConcurrency);
     }
     
     // This method is private because the parameter "lock_for_update" should not
     // be
     // used by client with value "true", but only by the API methods
     // selectForUpdatePrepareStatement() or
     // selectForUpdateOrInsertPrepareStatement(),
     // because somme database like MySQL could not work with "true".
     private ResultSet execQueryPrepareStatement(String strTableName, List<DBUtil.Field> lFieldsRS, List<DBUtil.Field> lFieldsWhere, String operator,
               List<DBUtil.Field> lFieldOrderBy, String direction, boolean lockForUpdate, int rsType, int rsConcurrency) throws SQLException, ESException
     {
          StringBuffer sql;
          DBUtil.Field field;
          
          JDBCDriverInfo di = dbutil.getJDBCDriverInfo();
          
          sql = new StringBuffer("select ");
          
          if (lFieldsRS != null)
          {
               for (int i = 0; i < lFieldsRS.size(); i++)
               {
                    if (i > 0)
                    {
                         sql.append(", ");
                    }
                    sql.append((lFieldsRS.get(i)).getName());
               }
          }
          else
          {
               sql.append("*");
          }
          
          sql.append(" from ").append(strTableName);
          if (lockForUpdate && di.isSqlServer())
          {
               sql.append(" with (ROWLOCK XLOCK HOLDLOCK)");
          }
          
          if (lFieldsWhere.size() > 0)
          {
               sql.append(" where");
          }
          
          List<DBUtil.Field> lTmpfields = new ArrayList<DBUtil.Field>();
          
          for (int i = 0; i < lFieldsWhere.size(); i++)
          {
               field = lFieldsWhere.get(i);
               
               if (i > 0)
               {
                    sql.append(" ").append(operator);
               }
               
               if (field.getValue() == null)
               {
                    sql.append(' ');
                    sql.append(field.getName());
                    sql.append(' ');
                    if (field.getCmpOperator() == DBUtil.CMPOP_EQUAL)
                    {
                         sql.append("is null");
                    }
                    else
                    {
                         sql.append("is not null");
                    }
               }
               else
               {
                    sql.append(' ');
                    sql.append(field.getName());
                    sql.append(' ');
                    sql.append(field.getCmpOperator());
                    sql.append(' ');
                    sql.append('?');
                    lTmpfields.add(field);
               }
          }
          
          // Only not null fields
          lFieldsWhere.clear();
          lFieldsWhere.addAll(lTmpfields);
          
          if (lFieldOrderBy != null)
          {
               sql.append(" order by ");
               for (int i = 0; i < lFieldOrderBy.size(); i++)
               {
                    if (i > 0)
                    {
                         sql.append(", ");
                    }
                    sql.append(lFieldOrderBy.get(i).getName());
                    sql.append(" ").append(direction);
               }
          }
          
          if (lockForUpdate && (!di.isHSQLDB() && !di.isSqlServer()))
          {
               sql.append(" for update");
          }
          
          return dbutil.execQueryPrepareStatement(strTableName , sql.toString() , lFieldsWhere , rsType , rsConcurrency);
     }
     
     // This method is private because the parameter "lock_for_update" should not
     // be
     // used by client with value "true", but only by the API methods
     // selectForUpdatePrepareStatement() or
     // selectForUpdateOrInsertPrepareStatement(),
     // because somme database like MySQL could not work with "true".
     private ResultSet execQueryPrepareStatement(String strTableName, Vector<DBUtil.Field> vFieldsRS, Vector<DBUtil.Field> vFieldsWhere, String operator,
               Vector<DBUtil.Field> vFieldOrderBy, String direction, boolean lockForUpdate, int rsType, int rsConcurrency) throws SQLException, ESException
     {
          StringBuffer sql;
          DBUtil.Field field;
          
          JDBCDriverInfo di = dbutil.getJDBCDriverInfo();
          
          sql = new StringBuffer("select ");
          
          if (vFieldsRS != null && vFieldsRS.size() > 0)
          {
               for (int i = 0; i < vFieldsRS.size(); i++)
               {
                    if (i > 0)
                    {
                         sql.append(", ");
                    }
                    sql.append((vFieldsRS.get(i)).getName());
               }
          }
          else
          {
               sql.append("*");
          }
          
          sql.append(" from ").append(strTableName);
          if (lockForUpdate && di.isSqlServer())
          {
               sql.append(" with (ROWLOCK XLOCK HOLDLOCK)");
          }
          
          if (vFieldsWhere.size() > 0)
          {
               sql.append(" where");
          }
          
          Vector<DBUtil.Field> tmpfields = new Vector<DBUtil.Field>();
          
          for (int i = 0; i < vFieldsWhere.size(); i++)
          {
               field = vFieldsWhere.get(i);
               
               if (i > 0)
               {
                    sql.append(" ").append(operator);
               }
               
               if (field.getValue() == null)
               {
                    sql.append(' ');
                    sql.append(field.getName());
                    sql.append(' ');
                    if (field.getCmpOperator() == DBUtil.CMPOP_EQUAL)
                    {
                         sql.append("is null");
                    }
                    else
                    {
                         sql.append("is not null");
                    }
               }
               else
               {
                    sql.append(' ');
                    sql.append(field.getName());
                    sql.append(' ');
                    sql.append(field.getCmpOperator());
                    sql.append(' ');
                    sql.append('?');
                    tmpfields.add(field);
               }
          }
          
          // Only not null fields
          vFieldsWhere.clear();
          vFieldsWhere.addAll(tmpfields);
          
          if (vFieldOrderBy != null)
          {
               sql.append(" order by ");
               for (int i = 0; i < vFieldOrderBy.size(); i++)
               {
                    if (i > 0)
                    {
                         sql.append(", ");
                    }
                    sql.append(vFieldOrderBy.get(i).getName());
                    sql.append(" ").append(direction);
               }
          }
          
          if (lockForUpdate && (!di.isHSQLDB() && !di.isSqlServer()))
          {
               sql.append(" for update");
          }
          
          return dbutil.execQueryPrepareStatement(strTableName , sql.toString() , vFieldsWhere , rsType , rsConcurrency);
     }
     
     // This method is private because the parameter "lock_for_update" should not
     // be
     // used by client with value "true", but only by the API methods
     // selectForUpdatePrepareStatement() or
     // selectForUpdateOrInsertPrepareStatement(),
     // because somme database like MySQL could not work with "true".
     private String getQuery(String strTableName, Vector<DBUtil.Field> vFieldsRS, Vector<DBUtil.Field> vFieldsWhere, String operator, Vector<DBUtil.Field> vFieldOrderBy,
               String direction, boolean lockForUpdate)
     {
          StringBuffer sql;
          DBUtil.Field field;
          
          JDBCDriverInfo di = dbutil.getJDBCDriverInfo();
          
          sql = new StringBuffer("select ");
          
          if (vFieldsRS != null && vFieldsRS.size() > 0)
          {
               for (int i = 0; i < vFieldsRS.size(); i++)
               {
                    if (i > 0)
                    {
                         sql.append(", ");
                    }
                    sql.append((vFieldsRS.get(i)).getName());
               }
          }
          else
          {
               sql.append("*");
          }
          
          sql.append(" from ").append(strTableName);
          if (lockForUpdate && di.isSqlServer())
          {
               sql.append(" with (ROWLOCK XLOCK HOLDLOCK)");
          }
          
          if (vFieldsWhere.size() > 0)
          {
               sql.append(" where");
          }
          
          Vector<DBUtil.Field> tmpfields = new Vector<DBUtil.Field>();
          
          for (int i = 0; i < vFieldsWhere.size(); i++)
          {
               field = vFieldsWhere.get(i);
               
               if (i > 0)
               {
                    sql.append(" ").append(operator);
               }
               
               if (field.getValue() == null)
               {
                    sql.append(' ');
                    sql.append(field.getName());
                    sql.append(' ');
                    if (field.getCmpOperator() == DBUtil.CMPOP_EQUAL)
                    {
                         sql.append("is null");
                    }
                    else
                    {
                         sql.append("is not null");
                    }
               }
               else
               {
                    sql.append(' ');
                    sql.append(field.getName());
                    sql.append(' ');
                    sql.append(field.getCmpOperator());
                    sql.append(' ');
                    sql.append('?');
                    tmpfields.add(field);
               }
          }
          
          // Only not null fields
          vFieldsWhere.clear();
          vFieldsWhere.addAll(tmpfields);
          
          if (vFieldOrderBy != null)
          {
               sql.append(" order by ");
               for (int i = 0; i < vFieldOrderBy.size(); i++)
               {
                    if (i > 0)
                    {
                         sql.append(", ");
                    }
                    sql.append(vFieldOrderBy.get(i).getName());
                    sql.append(" ").append(direction);
               }
          }
          
          if (lockForUpdate && (!di.isHSQLDB() && !di.isSqlServer()))
          {
               sql.append(" for update");
          }
          
          return sql.toString();
     }
     
     public String getQuery(String strTableName, List<DBUtil.Field> vFieldsRS, List<DBUtil.Field> vFieldsWhere)
     {
          // vFieldsRS can be null, which means "select *"
          return getQuery(strTableName , (vFieldsRS != null) ? new Vector<DBUtil.Field>(vFieldsRS) : null , new Vector<DBUtil.Field>(vFieldsWhere));
     }
     
     public String getQuery(String strTableName, Vector<DBUtil.Field> vFieldsRS, Vector<DBUtil.Field> vFieldsWhere)
     {
          
          return getQuery(strTableName , vFieldsRS , vFieldsWhere , "and" , null , "asc" , false);
     }
     
}
