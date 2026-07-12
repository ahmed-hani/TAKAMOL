package es.cls.dms.dbo;

public class NodePropertiesDBObject extends DMSObject
{
     
     public class NODE_TYPE{
          public static final String FOLDER = "Folder";
          public static final String CABINET = "Cabinet";
     }
     
     public class FOLDER_TYPE{
          public static final String RECORD = "0";
          public static final String DOCUMENT = "1";
     }
     public NodePropertiesDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public NodePropertiesDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public static class TABLE
     {
          public static final String TABLE_NAME      = "DMSNDPROP";
          public static final String DKEY            = "DKEY";
          public static final String NODEID          = "NODEID";
          public static final String VERSIONING      = "VERSIONING";
          public static final String CONTENTTYPES    = "CONTENTTYPES";
          public static final String REQUIRECHECKOUT = "REQUIRECHECKOUT";
          public static final String DEFAULTVIEW     = "DEFAULTVIEW";
          public static final String ISADOCUMENT     = "ISADOCUMENT";
          public static final String NODETYPE        = "NODETYPE";
          public static final String PARENT_CAB_PROP      = "PARENT_CAB_PROP";
          public static final String ISCONTENT      = "ISCONTENT";
          public static final String HASSUBNODE      = "HAS_SUB_NODE";
          public static final String RELATEDCOLUMN      = "RELATED_COLUMN";
           
     }
     
     public String getISCONTENT()
     {
          return (String) this.getAttribute(TABLE.ISCONTENT);
     }
     
     public void setISCONTENT(String iSCONTENT)
     {
          this.setAttribute(TABLE.ISCONTENT , iSCONTENT);
          
     }
     
     public String getTABLE_NAME()
     {
          return this.getStringAttribute(TABLE.TABLE_NAME , "");
     }
     
     public String getDKEY()
     {
          return this.getStringAttribute(TABLE.DKEY , "");
     }
     
     public String getNODEID()
     {
          return this.getStringAttribute(TABLE.NODEID , "");
     }
     
     public String getVERSIONING()
     {
          return this.getStringAttribute(TABLE.VERSIONING , "");
     }
     
     public String getCONTENTTYPES()
     {
          return this.getStringAttribute(TABLE.CONTENTTYPES , "");
     }
     
     public String getREQUIRECHECKOUT()
     {
          return this.getStringAttribute(TABLE.REQUIRECHECKOUT , "");
     }
     
     public String getDEFAULTVIEW()
     {
          return this.getStringAttribute(TABLE.DEFAULTVIEW , "");
     }
     
     public String getISADOCUMENT()
     {
          return this.getStringAttribute(TABLE.ISADOCUMENT , "");
     }
     
     public String getNODETYPE()
     {
          return this.getStringAttribute(TABLE.NODETYPE , "");
     }
     
     public String getPARENT_CAB_PROP()
     {
          return this.getStringAttribute(TABLE.PARENT_CAB_PROP , "");
     }
     
     public String getRelatedColumn()
     {
          return this.getStringAttribute(TABLE.RELATEDCOLUMN , "");
     }
     
}
