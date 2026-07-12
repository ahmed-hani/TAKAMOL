package es.cls.dms.baseclass;

import java.sql.SQLException;
import java.util.ArrayList;

import org.apache.commons.lang.StringUtils;


import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.tools.ESException;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.service.DMSService;;
public class DMSBaseClass
{
     
     public DMSModifyFcts          modify                           = null;
     
     public static final String    CSBAMLOG                         = "CSBAMLOG";
     public static final String    DMSAUDITTRAILCONFIG              = "DMSAUDITTRLCONFIG";
     
     public static String          strFavTableName                  = "DMSFAVORITESTABLE";
     public static String          tempAttachTable                  = "DMSTEMPUPLOAD";
     public static String          defaultNodeTableTemplate         = "DMSNDCNT_TMPLT";
     public static String          defaultDMSContentType            = "DMSDOCUMENT";
     public static String          DMSContentTypesTable             = "DMSCONTENTTYPE";
     public static String          DMSNodePropertiesTable           = "DMSNDPROP";
     
     public static String          defaultDMSContentTypeId          = clsStaticData.getParamString(ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1");
     public static final String    NODEDEFAULTPROFILEPREFIXNAME     = clsStaticData.getParamString(ParameterNames.DEFAULT_PREFIX_NAME , "DMSPRF");
     
     static String                 userCode;
     public long      hdsDefaultRootId                 = Long.valueOf(clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME ,
                                                                              es.cls.dms.constants.ParameterNames.DMS_ROOT_FOLDER , "1"));//
     public long      dmsPatternRootId                 = Long.valueOf(clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME ,
               ParameterNames.DMS_PATTERN_FOLDER , "1"));
     public static final String    DMSNODE_CTTYPE                   = "DMSNODE_CTTYPE";
     public static final String    NODEDEFAULTCONTENTTYPEID         =clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME ,ParameterNames.NODE_DEFAULT_CONTENT_TYPE , "1");
     public static final String    NODEDEFAULT_FOLDER_CONTENTTYPEID = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME ,ParameterNames.NODE_DEFAULT_FOLDER_CONTENT_TYPE , "1");
     
     public static final String    NODE_RECORD_DEFAULTCONTENTTYPEID = "1";
     
    // public static final String    NODE_RECORD_DEFAULTCONTENTTYPEID = clsStaticData.getParamString("nodeRecordDefaultContentTypeId" , "8");
     
     public static String          NODEDEFAULTCONTENTTYPETABLENAME  = StringUtils.EMPTY;
     public static final String    DEFAULTPROFILECODE               = "DMSPRF";
     protected static final String TEMPSAVEDELETEDITEM              = "DMSTMP_DELETEDITEM";
     protected static final String HDSNODETABLE                     = "HDSNODE";
     
     // types of the deleted item in the recycle bin
     protected static final String RECORDTYPE                       = "record";
     protected static final String FOLDERTYPE                       = "folder";
     protected static final String CABINETYPE                       = "cabinet";
     
     // ~
     
     public void openConnection(String dbName) throws SQLException, Exception
     {
    	 ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
          if (modify == null || modify.isClosed())
          {
        	  modify = new DMSModifyFcts(arrerr);
          }
     }
     
     public void closeConnection() throws Exception
     {
          try
          {
               if (modify != null && !modify.isClosed())
               {
            	   modify.close();
               }
          }
          catch (SQLException e)
          {
               clsStaticData.tra.error("Exception in closing a Connection: " + e.getMessage() , e);
          }
          catch (ESException e)
          {
               clsStaticData.tra.error("Exception in closing a Connection: " + e.getMessage() , e);
          }
     }
     
     /*
      * public JSONArray getAutoCompleteUsers(String searchText) throws Exception{ JSONArray retVal = new JSONArray(); ResultSet rs = null; try{ openConnection(DMSService.DBName);
      * 
      * String strQuery = String.format( "SELECT FIRSTNAME,LASTNAME,USERCODE from csuser WHERE LOWER(FIRSTNAME) LIKE LOWER('%%%s%%') OR LOWER(LASTNAME) LIKE LOWER('%%%s%%') OR LOWER(USERCODE) LIKE LOWER('%%%s%%')" , searchText,searchText,searchText);
      * 
      * rs = dbUtil.execQuery(strQuery);
      * 
      * String fName,lName,userCode,tmpRet;
      * 
      * while (rs.next()){ fName = rs.getString("FIRSTNAME"); lName = rs.getString("LASTNAME"); userCode = rs.getString("USERCODE");
      * 
      * tmpRet = fName+" "+lName+" "+userCode;
      * 
      * retVal.put(tmpRet); }
      * 
      * }catch(Exception ex){ ex.printStackTrace(); }finally{ DBUtil.closeRS(rs); closeConnection(); DBUtil.close(dbUtil); } return retVal; }
      */
     
}
