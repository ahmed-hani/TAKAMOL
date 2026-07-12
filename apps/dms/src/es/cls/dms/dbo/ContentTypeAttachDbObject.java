package es.cls.dms.dbo;

import java.lang.reflect.Field;
import java.sql.Types;
import java.util.ArrayList;

import es.cls.core.db.DBUtil;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.service.DMSService;


public class ContentTypeAttachDbObject extends DMSObject
{
     
     public static class TABLE
     {
          public static final String DKEY                   = "DKEY";                  // TODO Must be DEFINED FROM TABLE DESC (OFFLINE MAP)
          public static final String TABLE_NAME             = "CNCT";
          public static final String CONTENT_TYPE_TABLEID   = "CONTENT_TYPE_TABLEID";
          public static final String CONTENT_TYPE_RECORDKEY = "CONTENT_TYPE_RECORDKEY";
          public static final String ATTACHMENT_TABLEID     = "ATTACHMENT_TABLEID";
          public static final String ATTACHMENT_RECORDKEY   = "ATTACHMENT_RECORDKEY";
          public static final String HDS_DATALST_KEY        = "HDS_DATALST_KEY";
          
          public static final String VERSION_MAJ            = "VERSION_MAJ";
          public static final String VERSION_MIN            = "VERSION_MIN";
          public static final String CURRENT_VERSION        = "CURRENT_VERSION";
          public static final String FIRST_VERSION          = "FIRST_VERSION";
          
          public static final String LOCKED_BY              = "LOCKED_BY";
          
     }
     
     /*
      * public class DEFAULT_VALUES { public static final String DEFAULT_VERSION_MAJ = 0; public static final String DEFAULT_VERSION_MIN = 0; public static final String DEFAULT_CURRENT_VERSION = true; public static final String DEFAULT_FIRST_VERSION ="VERSION_MAJ"; }
      */
     
     public ContentTypeAttachDbObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public ContentTypeAttachDbObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     public ContentTypeAttachDbObject(String tableName , String Dkey) throws Exception
     {
          super(tableName , Dkey);
        
     }
     
     public String getTABLE_NAME()
     {
          return this.getStringAttribute(TABLE.TABLE_NAME , "");
     }
     
     public String getDKEY()
     {
          return this.getStringAttribute(TABLE.DKEY , "");
     }
     
     public String getCONTENT_TYPE_TABLEID()
     {
          return this.getStringAttribute(TABLE.CONTENT_TYPE_TABLEID , "");
     }
     
     public String getCONTENT_TYPE_RECORDKEY()
     {
          return this.getStringAttribute(TABLE.CONTENT_TYPE_RECORDKEY , "");
     }
     
     public String getATTACHMENT_TABLEID()
     {
          return this.getStringAttribute(TABLE.ATTACHMENT_TABLEID , "");
     }
     
     public String getATTACHMENT_RECORDKEY()
     {
          return this.getStringAttribute(TABLE.ATTACHMENT_RECORDKEY , "");
     }
     
     public String getHDS_DATALST_KEY()
     {
          return this.getStringAttribute(TABLE.HDS_DATALST_KEY , "");
     }
     
     public String getVERSION_MAJ()
     {
          return this.getStringAttribute(TABLE.VERSION_MAJ , "");
     }
     
     public String getVERSION_MIN()
     {
          return this.getStringAttribute(TABLE.VERSION_MIN , "");
     }
     
     public String getCURRENT_VERSION()
     {
          return this.getStringAttribute(TABLE.CURRENT_VERSION , "");
     }
     
     public String getFIRST_VERSION()
     {
          return this.getStringAttribute(TABLE.FIRST_VERSION , "");
     }
     
     public String getLOCKED_BY()
     {
          return this.getStringAttribute(TABLE.LOCKED_BY , "");
     }
     
     public void setTABLE_NAME(String value)
     {
          this.setAttribute(TABLE.TABLE_NAME , value);
     }
     
     public void setCONTENT_TYPE_TABLEID(String value)
     {
          this.setAttribute(TABLE.CONTENT_TYPE_TABLEID , value);
     }
     
     public void setCONTENT_TYPE_RECORDKEY(String value)
     {
          this.setAttribute(TABLE.CONTENT_TYPE_RECORDKEY , value);
     }
     
     public void setATTACHMENT_TABLEID(String value)
     {
          this.setAttribute(TABLE.ATTACHMENT_TABLEID , value);
     }
     
     public void setATTACHMENT_RECORDKEY(String value)
     {
          this.setAttribute(TABLE.ATTACHMENT_RECORDKEY , value);
     }
     
     public void setHDS_DATALST_KEY(String value)
     {
          this.setAttribute(TABLE.HDS_DATALST_KEY , value);
     }
     
     public void setVERSION_MAJ(String value)
     {
          this.setAttribute(TABLE.VERSION_MAJ , value);
     }
     
     public void setVERSION_MIN(String value)
     {
          this.setAttribute(TABLE.VERSION_MIN , value);
     }
     
     public void setCURRENT_VERSION(String value)
     {
          this.setAttribute(TABLE.CURRENT_VERSION , value);
     }
     
     public void setFIRST_VERSION(String value)
     {
          this.setAttribute(TABLE.FIRST_VERSION , value);
     }
     
     public void setLOCKED_BY(String value)
     {
          this.setAttribute(TABLE.LOCKED_BY , value);
     }
     
     public static void main(String[] args)
     {
         
         try
         {
              
              ContentTypeAttachDbObject.TABLE table = new ContentTypeAttachDbObject.TABLE();
              
              Field[] fields = table.getClass().getDeclaredFields();

  
              StringBuffer sb = new StringBuffer();
              
              for (Field field : fields)
              {
                   sb.append("public String get");
                   sb.append(field.getName());
                   sb.append("(){");
                   sb.append("return this.getStringAttribute(TABLE.");
                   sb.append(field.getName());
                   sb.append(",\"" + "" + "\");}\n");
                   
                   /*
                    * sb.append("staff.put(allStaff.getString(TABLE."); sb.append(field.getName()); sb.append("));\n");
                    */
                   
              }
              
              System.out.println(sb.toString());
              
         }
         catch (Exception e)
         {
              e.printStackTrace();
         }
    }
     
     public static ContentTypeAttachDbObject getObject(String uniqueKey, DMSModifyFcts modify) throws Exception
     {
    	 ArrayList<DBUtil.Field> whereFieldList = new ArrayList<DBUtil.Field>();
    	 whereFieldList.add(new DBUtil.Field(ContentTypeAttachDbObject.TABLE.DKEY, uniqueKey, Types.VARCHAR));
    	 ObjectsFactory<ContentTypeAttachDbObject> factory = new ObjectsFactory<ContentTypeAttachDbObject>(ContentTypeAttachDbObject.class, DMSService.DBName,  ContentTypeAttachDbObject.TABLE.TABLE_NAME );
    	 return factory.GetObject(whereFieldList,modify);
     }
     
}
