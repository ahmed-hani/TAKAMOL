package es.cls.dms.dbo;

/**
 * 
 * @author mka
 *
 */

public class DmsRecycleBinView extends DMSObject
{
     
     public DmsRecycleBinView() throws Exception
     {
          super(TABLE.TABLE_NAME);
          
     }
     
     public DmsRecycleBinView(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
          
     }
     
     public static class TABLE
     {
          public static final String TABLE_NAME = "V_DMS_RECYCLEBIN_VIEW";
          
          public static final String DKEY       = "DKEY";
          public static final String DATEACTION = "RMDATE";
          public static final String NODEID     = "NODEID";
          public static final String NODETYPE   = "RMTYPE";
          public static final String USERCODE   = "USERCODE";
          public static final String NODEPARENT  = "NODEPARENT";
          public static final String NODE_NAME    = "NODENAME";
          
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
     
     public void setNodeName(String nodeName)
     {
          
          this.setAttribute(TABLE.NODE_NAME , nodeName);
     }

     public String getNodeName()
     {
          return (String) this.getAttribute(TABLE.NODE_NAME);
     }
     
}
