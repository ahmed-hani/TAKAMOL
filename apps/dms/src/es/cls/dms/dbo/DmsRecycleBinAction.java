package es.cls.dms.dbo;

import es.cls.core.tools.SqlTool;
import es.cls.dms.dbo.RecycleBinRecordDBObject.TABLE;

/**
 * 
 * @author mka
 *
 */

public class DmsRecycleBinAction extends DMSObject
{
     
     public DmsRecycleBinAction() throws Exception
     {
          super(TABLE.TABLE_NAME);
          
     }
     
     public DmsRecycleBinAction(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
          
     }
     
     public static class TABLE
     {
          public static final String TABLE_NAME = "DMSRECYCLEB_ACTION";
          
          public static final String DKEY       = "DKEY";
          public static final String DATEACTION = "DATEACTION";
          public static final String NODEID     = "NODEID";
          public static final String NODETYPE   = "NODETYPE";
          public static final String USERCODE   = "USERCODE";
          public static final String NODE_FROM  = "NODE_FROM";
          public static final String NODE_TO    = "NODE_TO";
          
     }
     
     public void setDATEACTION(String dATEACTION)
     {
          
          this.setAttribute(TABLE.DATEACTION , dATEACTION);
     }
     
     public void setNODEID(String nODEID)
     {
          this.setAttribute(TABLE.NODEID , nODEID);
     }
     
     public void setNODETYPE(String nODETYPE)
     {
          this.setAttribute(TABLE.NODETYPE , nODETYPE);
     }
     
     public void setUSERCODE(String uSERCODE)
     {
          this.setAttribute(TABLE.USERCODE , uSERCODE);
     }
     
     public void setNODE_FROM(String nODE_FROM)
     {
          this.setAttribute(TABLE.NODE_FROM , nODE_FROM);
     }
     
     public void setNODE_TO(String nODE_TO)
     {
          this.setAttribute(TABLE.NODE_TO , nODE_TO);
     }
     
     public String getDkey()
     {
          return (String) this.getAttribute(TABLE.DKEY);
     }
     
     public String getDateaction()
     {
          return (String) this.getAttribute(TABLE.DATEACTION);
     }
     
     public String getNodeid()
     {
          return (String) this.getAttribute(TABLE.NODEID);
     }
     
     public String getNodetype()
     {
          return (String) this.getAttribute(TABLE.NODETYPE);
     }
     
     public String getUsercode()
     {
          return (String) this.getAttribute(TABLE.USERCODE);
     }
     
     public String getNodeFrom()
     {
          return (String) this.getAttribute(TABLE.NODE_FROM);
     }
     
     public String getNodeTo()
     {
          return (String) this.getAttribute(TABLE.NODE_TO);
     }
     
     public static boolean deleteFolderOrCabFromRecycleBinWithRecord(String recordKey)
     {
          return SqlTool.deleteRecords(getDMSDBName() , TABLE.TABLE_NAME , TABLE.NODEID + " = '" + recordKey + "' AND (" + TABLE.NODETYPE + " = '"
                    + "1" + "' OR " + TABLE.NODETYPE + " = '" + "2" + "')");
          
     }
     
     public static boolean containsFolderOrCabinet(String recordKey)
     {
          String count = SqlTool.selectFirstColumnToString(getDMSDBName() , "SELECT " + TABLE.DKEY + " FROM " + TABLE.TABLE_NAME + " WHERE "
                    + TABLE.NODEID + " = '" + recordKey + "' AND (" + TABLE.NODETYPE + " = '" + "1" + "' OR " + TABLE.NODETYPE + " = '" + "2"
                    + "')" , ",");
          return count.isEmpty();
     }

}
