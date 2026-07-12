package es.cls.dms.dbo;

import es.cls.dms.coreext.definitions.ViewObject;


public class DmsFolderContentTypeViewObject extends ViewObject
{
     public DmsFolderContentTypeViewObject() throws Exception
     { 
          super();
          // TODO Auto-generated constructor stub
     }
     
     public static class TABLE
     {
          //---------------------------------------------------DMS_CTTYPE2
          public static final String DKEY_CT       = "DKEY";
          public static final String NAME        = "CT_NAME";
          public static final String DESCRIPTION = "CT_DESCRIPTION";
          public static final String TABLE_ID    = "TABLE_ID";
          public static final String HDSProfile  = "HDSPROFILE";
          public static final String CREATEDBY   = "CERATEDBY";
          public static final String TYPE        = "TYPE";
          
         //----------------------------------------------------DMSFOLDER_CTTYPE 
          public static final String DKEY_FCT     = "DKEY";
          public static final String NODE_ID      = "NODE_ID";
          public static final String CONTENT_TYPE = "CONTENT_TYPE";
          public static final String RECORD_KEY   = "RECORD_KEY";
          
          
     }
     
     
    //-------------------------------DMSFOLDER_CTTYPE 
     public String getDKEY_FCT()
     {
          
          return (String) this.getAttribute(TABLE.DKEY_FCT);
     }
     public String getNodeId()
     {
          
          return (String) this.getAttribute(TABLE.NODE_ID);
     }
     public String getContentType()
     {
          
          return (String) this.getAttribute(TABLE.CONTENT_TYPE);
     }
     public String getRecord_Key()
     {
          
          return (String) this.getAttribute(TABLE.RECORD_KEY);
     }
     //----------------------------------------------- DMS_CTTYPE2
     
     public String getDkeyct()
     {
          
          return (String) this.getAttribute(TABLE.DKEY_CT);
     }
     
     public String getName()
     {
          return (String) this.getAttribute(TABLE.NAME);
     }
     
     public String getDescription()
     {
          return (String) this.getAttribute(TABLE.DESCRIPTION);
     }
     
     public String getTableId()
     {
          return TABLE.TABLE_ID;
     }
     
     public String getHdsprofile()
     {
          return (String) this.getAttribute(TABLE.HDSProfile);
     }
     
     public String getCreatedby()
     {
          return (String) this.getAttribute(TABLE.CREATEDBY);
     }
}
