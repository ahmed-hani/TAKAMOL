package es.cls.dms.dbo;

import java.util.ArrayList;

import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.dms.coreext.definitions.ObjectsFactory;

public class DmsMetaSearchDbObject extends DMSObject
{
     public DmsMetaSearchDbObject() throws Exception
     {
          super(TABLE.DB_TABLE_NAME);
     }
     
     public DmsMetaSearchDbObject(String Id) throws Exception
     {
          super(TABLE.DB_TABLE_NAME , Id);
     }
     
     public static class TABLE
     {
          
          public static final String DB_TABLE_NAME   = "DMS_METASEARCH";
          public static final String DKEY            = "DKEY";
          public static final String HDSLST_DKEY     = "HDSLST_DKEY";
          public static final String CHKOUT_METADATA = "CHKOUT_METADATA";
          public static final String CHKIN_METADATA  = "CHKIN_METADATA";
          public static final String SEARCH_METADATA  = "SEARCH_METADATA";
     }
     
     public void setDB_TABLE_NAME(String value)
     {
          this.setAttribute(TABLE.DB_TABLE_NAME , value);
     }
     
     public void setDKEY(String value)
     {
          this.setAttribute(TABLE.DKEY , value);
     }
     
     public void setHDSLST_DKEY(String value)
     {
          this.setAttribute(TABLE.HDSLST_DKEY , value);
     }
     
     public void setCHKOUT_METADATA(String value)
     {
          this.setAttribute(TABLE.CHKOUT_METADATA , value);
     }
     
     public void setCHKIN_METADATA(String value)
     {
          this.setAttribute(TABLE.CHKIN_METADATA , value);
     }
     
     public void setSEARCH_METADATA(String value)
     {
          this.setAttribute(TABLE.SEARCH_METADATA , value);
     }
     
     public String getDB_TABLE_NAME()
     {
          return this.getStringAttribute(TABLE.DB_TABLE_NAME , "");
     }
     
     public String getDKEY()
     {
          return this.getStringAttribute(TABLE.DKEY , "");
     }
     
     public String getHDSLST_DKEY()
     {
          return this.getStringAttribute(TABLE.HDSLST_DKEY , "");
     }
     
     public String getCHKOUT_METADATA()
     {
          return this.getStringAttribute(TABLE.CHKOUT_METADATA , "");
     }
     
     public String getCHKIN_METADATA()
     {
          return this.getStringAttribute(TABLE.CHKIN_METADATA , "");
     }
     
     public String getSEARCH_METADATA()
     {
          return this.getStringAttribute(TABLE.SEARCH_METADATA , "");
     }     
     public static DmsMetaSearchDbObject getByHdsDataLstKey(String hdsDataLstKey) throws Exception
     {
          
          ArrayList<DBUtil.Field> fieldList = new ArrayList<DBUtil.Field>();
          fieldList.add(new Field(DmsMetaSearchDbObject.TABLE.HDSLST_DKEY , hdsDataLstKey));
          DmsMetaSearchDbObject metaSearch = new ObjectsFactory<DmsMetaSearchDbObject>(DmsMetaSearchDbObject.class ,
                    DmsMetaSearchDbObject.getDMSDBName() , DmsMetaSearchDbObject.TABLE.DB_TABLE_NAME).GetObject(fieldList,null);
          
          return metaSearch;
          
     }
     /*
      * public static void main(String[] args) {
      * 
      * try {
      * 
      * DmsMetaSearchDbObject.TABLE table = new DmsMetaSearchDbObject.TABLE();
      * 
      * Field[] fields = table.getClass().getDeclaredFields();
      * 
      * 
      * StringBuffer sb = new StringBuffer();
      * 
      * for (Field field : fields) { sb.append("public String get"); sb.append(field.getName()); sb.append("(){"); sb.append("return this.getStringAttribute(TABLE."); sb.append(field.getName()); sb.append(",\"" + "" + "\");}\n");
      * 
      * 
      * sb.append("staff.put(allStaff.getString(TABLE."); sb.append(field.getName()); sb.append("));\n");
      * 
      * 
      * }
      * 
      * System.out.println(sb.toString());
      * 
      * } catch (Exception e) { e.printStackTrace(); } }
      */
     
}
