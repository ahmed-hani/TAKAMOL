package es.cls.sis;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;

import es.cls.bam.bamTools;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBConnectionManager;
import es.cls.core.db.DBUtil;
import es.cls.core.db.ESDataSource;
import es.cls.core.db.JDBCDriverInfo;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.session.ESSession;
import es.cls.sis.index.FSIndexer;
import es.cls.sis.index.FSIndexerFactory;
import es.cls.sis.index.TableIndexer;
import es.cls.sis.index.TableIndexerFactory;

public class IncIndex
  extends Thread
{
  private volatile boolean asked2stop = false;
  private static char csUidSep = '-';
  private FTIndex ftIndex;
  private List<IncIndexManager.Table> tables;
  private boolean optimize;
  private List<FsDirPath> fsdPaths = new ArrayList();
  private int sliceSize;
  
  public String toString()
  {
    String str = "";
    str = super.toString() + " Index : " + getFtIndex().getName() + " - asked2stop : " + this.asked2stop + " alive : " + isAlive() + " - tables : " + getTables();
    return str;
  }
  
  public IncIndex(FTIndex fti, List<IncIndexManager.Table> tables, List<FsDirPath> fsdPaths, boolean optim)
  {
    this(fti, tables, fsdPaths, optim, 0);
  }
  
  public IncIndex(FTIndex fti, List<IncIndexManager.Table> tables, List<FsDirPath> fsdPaths, boolean optim, int sliceSize)
  {
    setFtIndex(fti);
    setTables(tables);
    setFsdPaths(fsdPaths);
    this.optimize = optim;
    this.asked2stop = false;
    this.sliceSize = sliceSize;
  }
  
  public List<FsDirPath> getFsdPaths()
  {
    return this.fsdPaths;
  }
  
  public void setFsdPaths(List<FsDirPath> fsdPaths)
  {
    this.fsdPaths = fsdPaths;
  }
  
  public void run()
  {
    try
    {
      ESSession ess = CurrentESSession.create(2, 2, null);
      CurrentESSession.set(ess);
    }
    catch (Exception e)
    {
      clsStaticData.tra.error(e.getMessage(), e);
    }
    if (!isAsked2stop())
    {
      if (this.tables != null)
      {
        int nbRecords = countRecords();
        if (nbRecords > 0)
        {
          clsStaticData.tra.debug("Thread for inc indexation of " + this.ftIndex.getName() + " starting a job on " + nbRecords + " records for tables " + getTables());
          Date start = new Date();
          
          handleTasks();
          
          Date end = new Date();
          long time = end.getTime() - start.getTime();
          clsStaticData.tra.debug("Inc indexation job for " + this.ftIndex.getName() + " [" + getTables() + "]  took " + time + " milliseconds");
        }
      }
      if ((this.fsdPaths != null) && (!this.fsdPaths.isEmpty())) {
        for (FsDirPath fsdp : getFsdPaths())
        {
          clsStaticData.tra.debug("Thread for inc indexation of " + this.ftIndex.getName() + " starting a job on " + fsdp.getPath());
          
          String alias = fsdp.getFsIndexerAlias();
          FSIndexer indexer = FSIndexerFactory.getFSIndexer(alias);
          try
          {
            Date start = new Date();
            
            indexer.index(this.ftIndex.getName(), fsdp.getPath());
            
            Date end = new Date();
            long time = end.getTime() - start.getTime();
            clsStaticData.tra.debug("Inc indexation job for " + this.ftIndex.getName() + " [" + fsdp.getPath() + "]  took " + time + " milliseconds");
            fsdp.setLastIncIndexation(end.getTime());
          }
          catch (Exception e)
          {
            clsStaticData.tra.error("Oops > problem while getting filesystem indexer", e);
          }
        }
      }
    }
    if (isAsked2stop()) {
      clsStaticData.tra.debug("IncIndex Thread for " + this.ftIndex.getName() + " was asked to stop");
    }
    CurrentESSession.dispose();
    clsStaticData.tra.debug("IncIndex Thread for " + this.ftIndex.getName() + " finished a job");
  }
  
  public void destroy()
  {
    this.asked2stop = true;
  }
  
  public void ask2Stop()
  {
    setAsked2stop(true);
  }
  
  private int countRecords()
  {
    int nbrecords = 0;
    DBUtil dbSys = null;
    ResultSet rs = null;
    try
    {
      dbSys = new DBUtil();
      String strSql = "Select count(*) from CSINDEXSRC";
      List<DBUtil.Field> vFieldsWhere = new Vector();
      String where = buildWhereTablesClause(vFieldsWhere);
      if (!where.equals("")) {
        strSql = strSql + " where " + where;
      }
      rs = dbSys.execQueryPrepareStatement("CSINDEXSRC", strSql, vFieldsWhere);
      if ((rs != null) && (rs.next())) {
        nbrecords = rs.getInt(1);
      }
    }
    catch (Exception e1)
    {
      clsStaticData.tra.error(e1.getMessage(), e1);
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.close(dbSys);
    }
    return nbrecords;
  }
  
  private String buildWhereTablesClause(List<DBUtil.Field> vFieldsWhere)
  {
    String where = "";
    if (this.tables != null)
    {
      Iterator<IncIndexManager.Table> it = this.tables.iterator();
      int count = 1;
      while (it.hasNext())
      {
        IncIndexManager.Table tb = (IncIndexManager.Table)it.next();
        if (count > 1) {
          where = where + " or ";
        }
        where = where + "(DBNAME = ? and TABLENAME = ? )";
        vFieldsWhere.add(new DBUtil.Field("DBNAME", tb.getDbName()));
        vFieldsWhere.add(new DBUtil.Field("TABLENAME", tb.getTbName()));
        count++;
      }
    }
    return where;
  }
  
  private String restrictToSlice(String query, DBUtil dbSys, int sliceSize, String orderByStr)
  {
    if (sliceSize > 0)
    {
      DBConnectionManager connMgr = DBConnectionManager.getInstance();
      ESDataSource datasource = connMgr.getESDataSource(dbSys.getDBName());
      JDBCDriverInfo driverInfo = new JDBCDriverInfo(datasource.getDriverClassName());
      if ((driverInfo.isHSQLDB()) || (driverInfo.isSqlServer())) {
        query = query.replace("SELECT", new StringBuilder().append("SELECT TOP ").append(sliceSize).append(" ").toString()) + " " + orderByStr;
      } else if (driverInfo.isOracle()) {
        query = query + " AND ROWNUM < " + sliceSize + " " + orderByStr;
      } else if ((driverInfo.isMySql()) || (driverInfo.isPostgreSql()) || (driverInfo.isInformix())) {
        query = query + " " + orderByStr + " LIMIT " + sliceSize;
      }
    }
    else
    {
      query = query + " " + orderByStr;
    }
    return query;
  }
  
  private void handleTasks()
  {
    DBUtil dbSys = null;DBUtil dbData = null;
    ResultSet rs = null;ResultSet rs2 = null;
    String currentDBName = "";String currentTableName = "";
    TableDesc td = null;
    TableIndexer tbIndexer = null;
    String strUniqueFldName = null;
    String dateInsertFieldName = null;
    String fields = "*";
    try
    {
      dbSys = new DBUtil();
      String strSql = "SELECT DKEY, DBNAME, TABLENAME, RECORDKEY, OPCODE, OLDCONTENT as CREATIONDATE FROM CSINDEXSRC WHERE OPCODE in ('M', 'I', 'D') ";
      List<DBUtil.Field> vFieldWhere = new Vector();
      String where = buildWhereTablesClause(vFieldWhere);
      if (!where.equals("")) {
        strSql = strSql + " and (" + where + ")";
      }
      strSql = restrictToSlice(strSql, dbSys, this.sliceSize, "ORDER BY DBNAME, TABLENAME, RECORDKEY, OPCODE, CREDATE");
      
      rs = dbSys.execQueryPrepareStatement("CSINDEXSRC", strSql, vFieldWhere);
      
      ArrayList<String> alreadyDone = new ArrayList(10);
      int nbrIndexed = 0;int nbrUnindexed = 0;
      long start = System.currentTimeMillis();
      while ((rs != null) && (rs.next()) && (!isAsked2stop()))
      {
        int intKey = rs.getInt("dKey");
        String strDBName = dbSys.getFieldValue(rs, "DBName");
        String strTableName = dbSys.getFieldValue(rs, "TableName");
        String strRecordKey = rs.getString("RecordKey");
        String strOpCode = dbSys.getFieldValue(rs, "OpCode");
        if (strOpCode.equals(IncIndexManager.Operation.Deletion.getCode()))
        {
          String creationDateStr = dbSys.getFieldValue(rs, "CREATIONDATE");
          try
          {
            Date creationDate = null;
            if ((creationDateStr != null) && (!creationDateStr.equals(""))) {
              creationDate = new SimpleDateFormat("yyyyMMdd").parse(creationDateStr);
            }
            this.ftIndex.deleteDocuments("cs_uid", strDBName + csUidSep + strTableName + csUidSep + strRecordKey, creationDate);
            alreadyDone.add(strDBName + "." + strTableName + "." + strRecordKey + "." + strOpCode);
            try
            {
              dbSys.execModify("DELETE FROM CSINDEXSRC WHERE DKEY = " + intKey);
            }
            catch (Exception ee)
            {
              clsStaticData.tra.error("CSINDEXSRC record for " + strDBName + "." + strTableName + "." + strRecordKey + " (re)indexation hasn't been deleted from " + "CSINDEXSRC" + " while it had been successfully unindexed");
            }
            nbrUnindexed++;
          }
          catch (Exception e)
          {
            bamTools.logActionSrv("ERR_INDEX_RECORD", "sis", "IncIndex", "Table record: " + strDBName + "." + strTableName + "." + strRecordKey, null, "UnIndexRecord", null, null, 0L, "1", null);
            if (!clsStaticData.getJUnitSafe().booleanValue()) {
              clsStaticData.tra.error("IncIndex UnIndexRecord : " + strDBName + "." + strTableName + "." + strRecordKey, e);
            }
            
            StringWriter errors = new StringWriter();
            e.printStackTrace(new PrintWriter(errors));
            dbSys.execModify("update CSINDEXSRC set NEWCONTENT = 'Error', error_message = '"+errors.toString()+"' WHERE DKEY = " + intKey);
          }
        }
        else if ((strOpCode.equals(IncIndexManager.Operation.Modification.getCode())) || (strOpCode.equals(IncIndexManager.Operation.Insertion.getCode())))
        {
          if (((!strDBName.equals("")) && (!strDBName.equalsIgnoreCase(currentDBName))) || ((!strTableName.equals("")) && (!strTableName.equalsIgnoreCase(currentTableName))))
          {
            DBUtil.close(dbData);
            dbData = null;
            
            currentDBName = strDBName;
            currentTableName = strTableName;
            dbData = new DBUtil(strDBName);
            td = new TableDesc(strDBName, strTableName);
            
            tbIndexer = TableIndexerFactory.getTableIndexer(strDBName, strTableName);
            tbIndexer.setFTIndex(this.ftIndex);
            strUniqueFldName = td.getUKField();
            fields = td.getAllFTSearchableFields(true);
            if ((this.ftIndex instanceof LogicalIndexPeriod))
            {
              dateInsertFieldName = td.getInsertionDateField();
              if ((dateInsertFieldName != null) && (!fields.contains(dateInsertFieldName))) {
                fields = fields + ", " + dateInsertFieldName;
              }
            }
          }
          boolean treated = false;
          if (!alreadyDone.contains(strDBName + "." + strTableName + "." + strRecordKey + "." + strOpCode)) {
            try
            {
              String sSql = "SELECT " + fields + " FROM " + strTableName + " WHERE " + strUniqueFldName + " = ?";
              Vector<DBUtil.Field> vFieldsWhere = new Vector();
              vFieldsWhere.add(new DBUtil.Field(strUniqueFldName, strRecordKey));
              rs2 = dbData.execQueryPrepareStatement(strTableName, sSql, vFieldsWhere, 1003, 1007);
              if ((rs2 != null) && (rs2.next()))
              {
                ResultSetMetaData rsmd = rs2.getMetaData();
                if (dateInsertFieldName != null)
                {
                  String insertionDateVal = dbData.getFieldValue(rs2, rsmd, rs2.findColumn(dateInsertFieldName), td, new SimpleDateFormat("yyyyMMdd"), td.getInternalDateFormat(dateInsertFieldName), false);
                  





                  Date creationDate = new SimpleDateFormat("yyyyMMdd").parse(insertionDateVal);
                  if (strOpCode.equals(IncIndexManager.Operation.Modification.getCode())) {
                    this.ftIndex.deleteDocuments("cs_uid", strDBName + csUidSep + strTableName + csUidSep + strRecordKey, creationDate);
                  }
                  tbIndexer.indexRecord(dbData, rs2, rsmd, td, true);
                  tbIndexer.writeDoc(creationDate);
                }
                else
                {
                  if (strOpCode.equals(IncIndexManager.Operation.Modification.getCode())) {
                    this.ftIndex.deleteDocuments("cs_uid", strDBName + csUidSep + strTableName + csUidSep + strRecordKey);
                  }
                  tbIndexer.indexRecord(dbData, rs2, rsmd, td, true);
                  tbIndexer.writeDoc();
                }
              }
              DBUtil.closeRS(rs2);
              rs2 = null;
              treated = true;
              alreadyDone.add(strDBName + "." + strTableName + "." + strRecordKey + "." + strOpCode);
              nbrIndexed++;
            }
            catch (Exception ioe)
            {
              DBUtil.closeRS(rs2);
              bamTools.logActionSrv("ERR_INDEX_RECORD", "sis", "IncIndex", "Table record: " + strDBName + "." + strTableName + "." + strRecordKey, null, "IndexRecord", null, null, 0L, "1", null);
              if (!clsStaticData.getJUnitSafe().booleanValue()) {
                clsStaticData.tra.error("IncIndex IndexRecord : " + strDBName + "." + strTableName + "." + strRecordKey, ioe);
              }
              
              StringWriter errors = new StringWriter();
              ioe.printStackTrace(new PrintWriter(errors));
              dbSys.execModify("update CSINDEXSRC set NEWCONTENT = 'Error', error_message = '"+errors.toString()+"' WHERE DKEY = " + intKey);
            }
          } else {
            treated = true;
          }
          if (treated) {
            try
            {
              dbSys.execModify("DELETE FROM CSINDEXSRC WHERE DKEY = " + intKey);
            }
            catch (Exception ee)
            {
              clsStaticData.tra.error("CSINDEXSRC record for " + strDBName + "." + strTableName + "." + strRecordKey + " (re)indexation hasn't been deleted from " + "CSINDEXSRC" + " while it had been successfully indexed");
            }
          }
        }
      }
      DBUtil.closeRS(rs);
      rs = null;
      
      long end = System.currentTimeMillis();
      clsStaticData.tra.info(getFtIndex().getName() + " : " + new Integer(nbrUnindexed).toString() + " docs unindexed");
      clsStaticData.tra.info(getFtIndex().getName() + " : " + new Integer(nbrIndexed).toString() + " docs indexed");
      long duration = end - start;
      clsStaticData.tra.info("Duration: " + duration + " ms");
      clsStaticData.tra.info(nbrUnindexed + nbrIndexed + " docs (un)indexed in " + duration + " ms");
      if (isAsked2stop()) {
        clsStaticData.tra.debug(getFtIndex().getName() + " : Indexing has been asked to stop before its end");
      }
      if (this.ftIndex != null) {
        if ((!isAsked2stop()) && (this.optimize))
        {
          Date start0 = new Date();
          this.ftIndex.optimize();
          Date end0 = new Date();
          long time = end0.getTime() - start0.getTime();
          clsStaticData.tra.debug("Index optimisation for " + getFtIndex().getName() + " took " + time + " milliseconds");
        }
        else
        {
          this.ftIndex.closeWriter();
        }
      }
    }
    catch (Exception e)
    {
      clsStaticData.tra.error("Error", e);
    }
    finally
    {
      DBUtil.closeRS(rs);
      DBUtil.closeRS(rs2);
      DBUtil.close(dbSys);
      DBUtil.close(dbData);
    }
  }
  
  public FTIndex getFtIndex()
  {
    return this.ftIndex;
  }
  
  public void setFtIndex(FTIndex fti)
  {
    this.ftIndex = fti;
  }
  
  public List<IncIndexManager.Table> getTables()
  {
    return this.tables;
  }
  
  public void setTables(List<IncIndexManager.Table> tables)
  {
    this.tables = tables;
  }
  
  public boolean isAsked2stop()
  {
    return this.asked2stop;
  }
  
  public void setAsked2stop(boolean asked2stop)
  {
    this.asked2stop = asked2stop;
  }
}
