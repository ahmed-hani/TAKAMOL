package es.cls.dms.dbo;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.dms.dbo.NodeContentTypeDBObject.TABLE;

/**
 * 
 * 
 * @author mka
 *
 */
public class DmsNodeContentTypeDbObject extends DMSObject
{
     
     public DmsNodeContentTypeDbObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
          // TODO Auto-generated constructor stub
     }
     
     public DmsNodeContentTypeDbObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
          // TODO Auto-generated constructor stub
     }
     
     public static class TABLE
     {
          public static final String TABLE_NAME     = "DMSNODE_CTTYPE2";
          
          public static final String DKEY           = "DKEY";
          public static final String NODEID         = "NODE_ID";
          public static final String CT_ORDER       = "CT_ORDER";
          public static final String CONTENTTYPE_ID = "CONTENTTYPE_ID";
          public static final String DESCRITION     = "DESCRITION";
          public static final String VISIBLE     = "VISIBLE";
          
     }
     
     public String getDkey()
     {
          return (String) this.getAttribute(TABLE.DKEY);
     }
     
     public String getNodeid()
     {
          return (String) this.getAttribute(TABLE.NODEID);
          
     }
     
     public String getCT_ORDER()
     {
          return (String) this.getAttribute(TABLE.CT_ORDER);
     }
     
     public String getContenttypeId()
     {
          return (String) this.getAttribute(TABLE.CONTENTTYPE_ID);
     }
     
     public String getDescrition()
     {
          return (String) this.getAttribute(TABLE.DESCRITION);
     }
     
     public void setNODEID(String nODEID)
     {
          this.setAttribute(TABLE.NODEID , nODEID);
          
     }
     
     public void setCT_ORDER(String ORDER)
     {
          this.setAttribute(TABLE.CT_ORDER , ORDER);
          
     }
     

     public void setVISIBLE(String ORDER)
     {
          this.setAttribute(TABLE.VISIBLE , ORDER);
          
     }
     public void setCONTENTTYPE_ID(String cONTENTTYPE_ID)
     {
          this.setAttribute(TABLE.CONTENTTYPE_ID , cONTENTTYPE_ID);
          
     }
     
     public void setDESCRITION(String dESCRITION)
     {
          this.setAttribute(TABLE.DESCRITION , dESCRITION);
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
               String nodeCTQuery = String.format("SELECT  %s FROM %s WHERE %s = %s ORDER BY CONTENTTYPEORDER" , TABLE.CONTENTTYPE_ID,
                         TABLE.TABLE_NAME , TABLE.NODEID , nodeId);
               
               nodeCTs = dbUtil.execQuery(nodeCTQuery);
               
               while (nodeCTs.next())
               {
                    ctIds.add(nodeCTs.getString( TABLE.CONTENTTYPE_ID));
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
     
}
