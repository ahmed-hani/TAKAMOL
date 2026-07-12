package es.cls.dms.dbo;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;

public class ContentTypedDocument extends DMSObject
{
     public ContentTypedDocument() throws Exception
     {
          super(TABLE.DEAFULT_TABLE_NAME);
     }
     
     public ContentTypedDocument(String tableName, String Dkey) throws Exception
     {
          super(tableName , Dkey);
     }
     
     public class TABLE
     {
          public static final String DEAFULT_TABLE_NAME = "DMSDOCUMENT";
          public static final String DKEY               = "DKEY";
          public static final String NODEID             = "NODEID";
     }
     
     public String getNodeId()
     {
          return (String) this.getAttribute(TABLE.NODEID);
          
     }
     
     public static String getRecordKeys(long nodeId, String tableName)
     {
          DBUtil dbUtil = null;
          ResultSet result = null;
          StringBuffer sb = new StringBuffer();
          try
          {
               dbUtil = new DBUtil(getDMSDBName());
               
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.DKEY));
               
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.NODEID , String.valueOf(nodeId) , Types.VARCHAR));
               result = dbUtil.execQueryPrepareStatement(tableName , vFieldsRS , vFieldsWhere);
               
               while (result.next())
               {
                    sb.append("'");
                    sb.append(result.getString(TABLE.DKEY));
                    sb.append("',");
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
               DBUtil.close(dbUtil);
               DBUtil.closeRS(result);
          }
          if (sb.length() > 0)
               return sb.replace(sb.length() - 1 , sb.length() , "").toString();
          else
               return "";
     }
}
