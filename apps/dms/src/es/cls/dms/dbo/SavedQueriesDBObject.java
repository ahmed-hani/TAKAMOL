package es.cls.dms.dbo;

import org.json.JSONObject;
import org.json.XML;

import es.cls.DMSSearch;

public class SavedQueriesDBObject extends DMSObject
{
     
     public SavedQueriesDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public SavedQueriesDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public class TABLE
     {
          public static final String TABLE_NAME        = "DMSSAVEQUERY";
          public static final String DKEY              = "DKEY";
          public static final String QUERYCAML         = "QUERYCAML";
          public static final String TABLENAME         = "TABLENAME";
          public static final String FOLDERID          = "FOLDERID";
          public static final String CSTABLEID         = "CSTABLEID";
          public static final String CREUSER           = "REUSER";
          public static final String CREDATE           = "CREDATE";
          public static final String TYPE_SEARCH       = "TYPE_SEARCH";
          public static final String SEARCH_MODE       = "SEARCH_MODE";
          public static final String CONTENT_TYPE      = "CONTENT_TYPE";
          public static final String INCLUDESUBFOLDERS = "INCLUDESUBFOLDERS";
          
     }
     
     public String getTableNameSQ()
     {
          return (String) this.getAttribute(TABLE.TABLENAME);
     }
     
     public String getQueryCamel()
     {
          return (String) this.getAttribute(TABLE.QUERYCAML);
     }
     
     private String getFolderId()
     {
          return (String) this.getAttribute(TABLE.FOLDERID);
     }
     
     private String getType()
     {
          return (String) this.getAttribute(TABLE.TYPE_SEARCH);
     }
     
     private String getSearchMode()
     {
          return (String) this.getAttribute(TABLE.SEARCH_MODE);
     }
     
     private String getContentType()
     {
          return (String) this.getAttribute(TABLE.CONTENT_TYPE);
     }
     
     private String getIncludeSubFolders()
     {
          return (String) this.getAttribute(TABLE.INCLUDESUBFOLDERS);
     }
     
     public static JSONObject getQueryData(String recordId) throws Exception
     {
          JSONObject retJSONObjet = new JSONObject();
          JSONObject ja;
          String theQuery = "";
          SavedQueriesDBObject savedQuery = new SavedQueriesDBObject(recordId);
          
          retJSONObjet.put("tableName" , savedQuery.getTableName());
          
          JSONObject xmlQueryJson = XML.toJSONObject(savedQuery.getQueryCamel().trim().replace("\\" , ""));
          try
          {
               ja = xmlQueryJson.getJSONObject("Where").getJSONObject("And").getJSONObject("And");
          }
          catch (Exception es)
          {
               if (xmlQueryJson.getJSONObject("Where").has("And"))
               {
                    ja = xmlQueryJson.getJSONObject("Where").getJSONObject("And");
                    
                    String[] names = JSONObject.getNames(ja);
                    
                    if (!names[0].contains("BeginsWith"))
                    {
                         ja.remove(names[1]);
                    }
                    else
                    {
                         ja.remove(names[0]);
                    }
               }
               else
               {
                    ja = new JSONObject();
               }
          }
          
          if (ja.length() > 0)
               theQuery = DMSSearch.getQuery(ja , "");
          
          retJSONObjet.put("query" , theQuery);
          retJSONObjet.put("folderId" , savedQuery.getFolderId());
          retJSONObjet.put("type" , savedQuery.getType());
          retJSONObjet.put("mode" , savedQuery.getSearchMode());
          retJSONObjet.put("contentType" , savedQuery.getContentType());
          retJSONObjet.put("includeSubs" , savedQuery.getIncludeSubFolders());
          
          return retJSONObjet;
          
     }
     
}
