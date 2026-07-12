package es.cls.dms.dbo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.dms.dbo.mappings.NodeContentType;

public class NodeContentTypeDBObject extends DMSObject
{
     
     public NodeContentTypeDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public NodeContentTypeDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public class TABLE
     {
          public static final String TABLE_NAME       = "DMSNODE_CTTYPE";
          public static final String DKEY             = "DKEY";
          public static final String NODEID           = "NODEID";
          public static final String CONTENTTYPEID    = "CONTENTTYPEID";
          public static final String CONTENTTYPEORDER = "CSTABLEID";
          public static final String CREUSER          = "REUSER";
          public static final String CREDATE          = "CREDATE";
          
     }
     
     public Object getContentTypeId()
     {
          return this.getAttribute(TABLE.CONTENTTYPEID);
     }
     
     public Object getContentTypeOrder()
     {
          return this.getAttribute(TABLE.CONTENTTYPEID);
     }
     
     public static List<String> getAllNodeContentTypeIds(String nodeId)
     {
          DBUtil dbUtil = null;
          Connection conn = null;
          ArrayList<String> ctIds = null;
          ResultSet nodeCTs = null;
          try
          {
               ctIds = new ArrayList<String>();
               dbUtil = new DBUtil(getDMSDBName());
               conn = dbUtil.getConnection();
              /* String nodeCTQuery = String.format("SELECT %s FROM %s WHERE %s = %s ORDER BY CONTENTTYPEORDER" , TABLE.CONTENTTYPEID ,
                         TABLE.TABLE_NAME , TABLE.NODEID , nodeId);
              */ 
               String nodeCTQuery = String.format("SELECT  %s FROM %s WHERE %s = %s ORDER BY CONTENTTYPEORDER" , TABLE.CONTENTTYPEID,
                         TABLE.TABLE_NAME , TABLE.NODEID , nodeId);
               
               nodeCTs = dbUtil.execQuery(nodeCTQuery);
               
               while (nodeCTs.next())
               {
                    ctIds.add(nodeCTs.getString( TABLE.CONTENTTYPEID));
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               
          }
          finally
          {
               DBUtil.close(dbUtil);
               
               DBUtil.closeRS(nodeCTs);
               
          }
          return ctIds;
     }
     
     public static List<NodeContentType> getAllNodeContentTypes(String documentId)
     {
          DBUtil dbUtil = null;
          Connection conn = null;
          ArrayList<NodeContentType> contentTypes = null;
          try
          {
               contentTypes = new ArrayList<NodeContentType>();
               dbUtil = new DBUtil(getDMSDBName());
               conn = dbUtil.getConnection();
               String nodeCTQuery = String.format("SELECT %s FROM %s WHERE %s = %s" , TABLE.CONTENTTYPEID , TABLE.TABLE_NAME , TABLE.NODEID ,
                         documentId);
               
               ResultSet nodeCTs = dbUtil.execQuery(nodeCTQuery);
               NodeContentType contentType = null;
               while (nodeCTs.next())
               {
                    contentType = new NodeContentType(nodeCTs.getString(TABLE.CONTENTTYPEID) , nodeCTs.getString(TABLE.CONTENTTYPEID) ,
                              nodeCTs.getString(TABLE.CONTENTTYPEORDER));
                    contentTypes.add(contentType);
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               
          }
          finally
          {
               DBUtil.close(dbUtil);
          }
          return contentTypes;
     }
     
}
