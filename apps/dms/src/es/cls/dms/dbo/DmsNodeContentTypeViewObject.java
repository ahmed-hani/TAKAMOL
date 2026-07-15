package es.cls.dms.dbo;

import es.cls.dms.coreext.definitions.ViewObject;

/**
 * 
 * @author mka
 *
 */
public class DmsNodeContentTypeViewObject extends ViewObject
{
     
     public DmsNodeContentTypeViewObject() throws Exception
     {
          super();
          // TODO Auto-generated constructor stub
     }
     
     public static class TABLE
     {
          
          public static final String DKEYCT         = "DKEYCT";
          public static final String NAME           = "NAME";
          public static final String DESCRIPTIONCT  = "DESCRIPTIONCT";
          public static final String TABLE_ID       = "TABLE_ID";
          public static final String HDSProfile     = "HDSPROFILE";
          public static final String CREATEDBY      = "CREATEDBY";
          public static final String TYPE      		= "TYPE";
          
          
          public static final String DKEYNODE       = "DKEYNODE";
          public static final String NODEID         = "NODE_ID";
          public static final String CT_ORDER       = "CT_ORDER";
          public static final String VISIBLE     = "VISIBLE";
          public static final String CONTENTTYPE_ID = "CONTENTTYPE_ID";
          public static final String DESCRITIONNODE = "DESCRITIONNODE";
          
          
     }
     
     public String getDkeyct()
     {
          
          return (String) this.getAttribute(TABLE.DKEYCT);
     }
     public String getVISIBLE()
     {
          
          return (String) this.getAttribute(TABLE.VISIBLE);
     }
     
     public String getName()
     {
          return (String) this.getAttribute(TABLE.NAME);
     }
     
     public String getDescription()
     {
          return (String) this.getAttribute(TABLE.DESCRIPTIONCT);
     }
     
     public String getTableId()
     {
          return (String) this.getAttribute(TABLE.TABLE_ID);
     }
     
     public String getHdsprofile()
     {
          return (String) this.getAttribute(TABLE.HDSProfile);
     }
     
     public String getCreatedby()
     {
          return (String) this.getAttribute(TABLE.CREATEDBY);
     }
     
     public String getDkeynode()
     {
          return (String) this.getAttribute(TABLE.DKEYNODE);
     }
     
     public String getNodeid()
     {
          return (String) this.getAttribute(TABLE.NODEID);
     }
     
     public String getCtOrder()
     {
          return (String) this.getAttribute(TABLE.CT_ORDER);
     }
     
     public String getContenttypeId()
     {
          return (String) this.getAttribute(TABLE.CONTENTTYPE_ID);
     }
     
     public String getDescrition()
     {
          return (String) this.getAttribute(TABLE.DESCRITIONNODE);
     }
     
     public String getType()
     {
          return (String) this.getAttribute(TABLE.TYPE);
     }
     
}
