package es.cls.dms.dbo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.SqlTool;

public class RecycleBinRecordDBObject extends DMSObject
{
     
     public RecycleBinRecordDBObject() throws Exception
     {
          super(TABLE.DB_TABLE_NAME);
     }
     
     public RecycleBinRecordDBObject(String Dkey) throws Exception
     {
          super(TABLE.DB_TABLE_NAME , Dkey);
     }
     
     public static final String folder  = "folder";
     public static final String cabinet = "cabinet";
     
     public static final String record  = "record";
     
     public class TABLE
     {
          public static final String DB_TABLE_NAME = "DMSTMP_DELETEDITEM";
          public static final String DKEY          = "DKEY";
          public static final String RECORDKEY     = "RECORDKEY";
          public static final String NAME          = "NAME";
          public static final String TABLENAME     = "TABLENAME";
          public static final String TYPE          = "TYPE";
          
     }
     
     public static void deleteFromRecycleBin(String Dkey) throws Exception
     {
          RecycleBinRecordDBObject dbObject = new RecycleBinRecordDBObject(Dkey);
          if (dbObject.getAttachedFiles().length > 0)
               dbObject.deleteAttachedFiles();
          dbObject.delete();
          
     }
     
     public static boolean deleteFolderOrCabFromRecycleBinWithRecord(String recordKey)
     {
          return SqlTool.deleteRecords(getDMSDBName() , TABLE.DB_TABLE_NAME , TABLE.RECORDKEY + " = '" + recordKey + "' AND (" + TABLE.TYPE + " = '"
                    + folder + "' OR " + TABLE.TYPE + " = '" + cabinet + "')");
          
     }
     
     public static List<String> getNodeRecordKeyFromName(String folderName)
     {
          
          DBUtil dbUtil = null;
          Connection conn = null;
          ResultSet allRecords = null;
          ArrayList<String> retVal = new ArrayList<String>();
          try
          {
               dbUtil = new DBUtil(getDMSDBName());
               conn = dbUtil.getConnection();
               String RecordQ = String.format("SELECT %s FROM %s Where %s = '%s' AND %s = '%s' " , "*" , TABLE.DB_TABLE_NAME , TABLE.NAME ,
                         folderName , TABLE.TYPE , folder);
               
               allRecords = dbUtil.execQuery(RecordQ);
               
               while (allRecords.next())
               {
                    if (!allRecords.getString(TABLE.RECORDKEY).isEmpty())
                         retVal.add(allRecords.getString(TABLE.RECORDKEY));
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               
          }
          finally
          {
               DBUtil.closeRS(allRecords);
               DBUtil.close(dbUtil);
          }
          
          return retVal;
     }
     
     public static boolean containsFolderOrCabinet(String recordKey)
     {
          String count = SqlTool.selectFirstColumnToString(getDMSDBName() , "SELECT " + TABLE.DKEY + " FROM " + TABLE.DB_TABLE_NAME + " WHERE "
                    + TABLE.RECORDKEY + " = '" + recordKey + "' AND (" + TABLE.TYPE + " = '" + folder + "' OR " + TABLE.TYPE + " = '" + cabinet
                    + "')" , ",");
          return count.isEmpty();
     }
     
}
