package es.cls.dms.baseclass;

import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.service.ServiceManager.serviceList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.SqlTool;
import es.cls.dms.coreext.definitions.DBObject;
import es.cls.dms.dbo.FolderModificationDbObject;
import es.cls.dms.service.DMSService;

public class DMSBamLogs extends DMSBaseClass
{
     
     public class Actions
     {
          public static final String ADD             = "ADD";
          public static final String COPY            = "COPY";
          public static final String UPDATE          = "UPDATE";
          public static final String CUT             = "CUT";
          public static final String PASTE           = "PASTE";
          public static final String DELETE          = "DELETE";
          public static final String CHECKIN         = "CHECKIN";
          public static final String CHECKOUT        = "CHECKOUT";
          public static final String DISCARDCHECKOUT = "DISCARDCHECKOUT";
          public static final String RESTOREREVISION = "RESTOREREVISION";
          public static final String RESTORE         = "RESTORE";
          
     }
     
     public class HDSActions
     {
          public static final String CREATENODE   = "CREATENODE";
          public static final String DEPLOYEDNODE = "DEPLOYEDNODE";
          public static final String DUPLICNODE   = "DUPLICNODE";
          public static final String GETNODE      = "GETNODE";
          public static final String GETTREENODE  = "GETTREENODE";
          public static final String MODIFYNODE   = "MODIFYNODE";
          public static final String MOVENODE     = "MOVENODE";
          public static final String REMOVENODE   = "REMOVENODE";
     }
     
     public void logAction(String Log_Action, String blog_address_context, String object_Id, String object_TableName, String NODEID,
               String BLOSRVINFOS) throws Exception
     {
          /**
           * Log_Action Action Logged (Cut,paste , ....)
           * 
           * blog_address_context (Core Param (maybe be mac address of device))
           * 
           * object_Id (The Id Of the Object logged (folder,record))
           * 
           * object_TableName (The TableName Of the Object logged (folder,record))
           * 
           * NODEID (Parent Node of document) (if Folder ... )
           * 
           * BLOSRVINFOS (Core param) For later investigation -O <-- (Maginifier) :P
           * 
           * 
           * 
           * 
           */
          
          switch (Log_Action)
          {
               case Actions.DELETE:
                    FolderModificationDbObject.createModification(FolderModificationDbObject.AlertOn.Add , NODEID , object_Id , object_TableName);
                    break;
               case Actions.ADD:
                    FolderModificationDbObject.createModification(FolderModificationDbObject.AlertOn.Delete , NODEID , object_Id , object_TableName);
                    break;
               default:
                    FolderModificationDbObject.createModification(FolderModificationDbObject.AlertOn.Modify , NODEID , object_Id , object_TableName);
                    break;
          }
          
          /*
           * ESDocAPI esdoc=new ESDocAPI(BLOOBJURI); String BLOOBJID=esdoc.getId();
           */
          // String BLOTYPE = SqlTool.selectOneString(DMSService.DBName,
          // "SELECT ISADOCUMENT FROM DMSNDPROP WHERE NODEID="+BLOOBJID+" AND ");
          DBObject dbO = new DBObject(DMSService.DBName , CSBAMLOG , null , false,null);
          
          if (getAuditData(Log_Action , object_Id , object_TableName , "STATUS").equalsIgnoreCase("true"))
          {
               dbO.setAttribute("BLOACTION" , Log_Action);
               dbO.setAttribute("BLOSERVICE" , serviceList.STR_HDS);
               dbO.setAttribute("BLOCONTEXT" , blog_address_context);
               dbO.setAttribute("BLOUSERCODE" , CurrentESSession.getUserCode());
               dbO.setAttribute("BLOLANGUAGE" , CurrentESSession.getAttributeString("language" , ""));
               dbO.setAttribute("BLOSESSION" , CurrentESSession.getId().toString());
               dbO.setAttribute("BLOTIME" , new SimpleDateFormat("yyyyMMdd HH:mm:ss").format(new Date()).toString());
               dbO.setAttribute("BLOINFOSIN" , NODEID);
               String multiCT = new DMSCabinetProp().getNodeProperties(NODEID , false).getString("ISADOCUMENT");
               dbO.setAttribute("BLOINFOSOUT" , object_Id);
               dbO.setAttribute("BLOPRFJURI" , "");
               dbO.setAttribute("BLOSRVINFOS" , BLOSRVINFOS);
               dbO.setAttribute("BLOTABLENAME" , object_TableName);
               dbO.setAttribute("BLOTYPE" , ((multiCT.equals("0") ? "RECORD" : "DOCUMENT")));
               dbO.save();
          }
     }
     
     public JSONArray getDMSLogActions() throws Exception
     {
          JSONArray retVal = new JSONArray();
          ResultSet rs = null;
          List<Field> fieldList = new ArrayList<Field>();
          List<Field> fieldListWhere = new ArrayList<Field>();
          try
          {
               openConnection(DMSService.DBName);
               DBUtil dbutil = modify.getFromDBUtilPool(DMSService.DBName);
               dbutil.setAutoCommit(false);
               
               fieldList.add(new Field("DISTINCT(ACTION_NAME)"));
               // String strQuery = "SELECT DISTINCT(ACTION_NAME) FROM
               // DMSAUDITTRLACT";
               
               rs = dbutil.execQueryPrepareStatement("DMSAUDITTRLACT" , fieldList , fieldListWhere);
               
               while (rs.next())
               {
                    
                    retVal.put(rs.getString("ACTION_NAME"));
               }
               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          return retVal;
     }
     
     public JSONArray getLogActions(String type) throws Exception
     {
          JSONArray retVal = new JSONArray();
          String Language = CurrentESSession.getPreferedUserLanguage();
          ResultSet rs = null;
          String value = "";
          List<Field> fieldListWhere = new ArrayList<Field>();
          List<Field> fieldList = new ArrayList<Field>();
          try
          {
              openConnection(DMSService.DBName);
              DBUtil dbutil = modify.getFromDBUtilPool(DMSService.DBName);
              dbutil.setAutoCommit(false);
              
               if (type.equals("1"))
               {
                    fieldListWhere.add(new Field("BLOSERVICE" , "hds"));
                    fieldList.add(new Field("DISTINCT(BLOACTION)"));
                    // strQuery =
                    // "SELECT DISTINCT(BLOACTION) FROM CSBAMLOG where BLOSERVICE =
                    // ?";
                    rs = dbutil.execQueryPrepareStatement("CSBAMLOG" , fieldList , fieldListWhere);
               }
               
               else
               {
                    fieldList.add(new Field("ACTION_NAME"));
                    // strQuery = "SELECT ACTION_NAME FROM DMSAUDITTRLACT";
                    rs = dbutil.execQueryPrepareStatement("CSBAMLOG" , fieldList , fieldListWhere);
               }
               
               while (rs.next())
               {
                    
                    value = rs.getString(1);
                    if (type.equals("1"))
                    {
                         if (HDSActions.CREATENODE.equals(value) || HDSActions.DEPLOYEDNODE.equals(value) || HDSActions.DUPLICNODE.equals(value)
                                   || HDSActions.GETNODE.equals(value) || HDSActions.GETTREENODE.equals(value) || HDSActions.MODIFYNODE.equals(value)
                                   || HDSActions.MOVENODE.equals(value) || HDSActions.REMOVENODE.equals(value))
                              retVal.put(clsStaticData.transKeyWord(value , Language));
                    }
                    else
                    {
                         retVal.put(clsStaticData.transKeyWord(value , Language));
                    }
                    
               }
               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          return retVal;
     }
     
     public String getAuditData(String Action, String OBJID, String TableName, String Field) throws Exception
     {
          List<Field> fieldList = new ArrayList<Field>();
          List<Field> fieldListWhere = new ArrayList<Field>();
          ResultSet rs = null;
          String retVal = "false";
          try
          {
               openConnection(DMSService.DBName);
               DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
               dbUtil.setAutoCommit(false);
               fieldList.add(new Field(Field));
               fieldListWhere.add(new Field("ACTION" , Action , java.sql.Types.VARCHAR));
               fieldListWhere.add(new Field("OBJID" , OBJID , java.sql.Types.VARCHAR));
               fieldListWhere.add(new Field("TABLENAME" , TableName , java.sql.Types.VARCHAR));
               rs = dbUtil.execQueryPrepareStatement("DMSAUDITTRLCONFIG" , fieldList , fieldListWhere);
               if (rs.next())
               {
                    retVal = rs.getString(1);
               }
               else
               {
                    retVal = "NOTFOUND";
               }
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          
          return retVal;
     }
     
     public String checkActionStatus(String Action, String OBJID) throws Exception
     {
          String retVal = "false";
          ResultSet rs = null;
          List<Field> fieldList = new ArrayList<DBUtil.Field>();
          List<Field> fieldListWhere = new ArrayList<DBUtil.Field>();
          try
          {
              openConnection(DMSService.DBName);
              DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
              dbUtil.setAutoCommit(false);
               fieldList.add(new Field("STATUS"));
               fieldListWhere.add(new Field("ACTION" , Action));
               fieldListWhere.add(new Field("OBJID" , OBJID));
               rs = dbUtil.execQueryPrepareStatement("DMSAUDITTRLACT" , fieldList , fieldListWhere);
               if (rs.next())
                    retVal = rs.getString("STATUS");
               else
               {
                    retVal = "NOTFOUND";
               }
               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          return retVal;
     }
     
     public String checkActionAvailable(String Action, String OBJID) throws Exception
     {
          String retVal = "false";
          ResultSet rs = null;
          List<Field> fieldList = new ArrayList<DBUtil.Field>();
          List<Field> fieldListWhere = new ArrayList<DBUtil.Field>();
          try
          {
              openConnection(DMSService.DBName);
              DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
              dbUtil.setAutoCommit(false);
               fieldList.add(new Field("DKEY"));
               fieldListWhere.add(new Field("ACTION" , Action));
               fieldListWhere.add(new Field("OBJID" , OBJID));
               rs = dbUtil.execQueryPrepareStatement("DMSAUDITTRLCONFIG" , fieldList , fieldListWhere);
               if (rs.next())
                    retVal = rs.getString("DKEY");
               else
               {
                    retVal = "NOTFOUND";
               }
               
          }
          catch (Exception ex)
          {
               ex.printStackTrace();
          }
          finally
          {
               DBUtil.closeRS(rs);
               closeConnection();
          }
          return retVal;
     }
     
     public void saveActionStatus(String Action, String OBJID, String TableName, String Status) throws Exception
     {
          
          String actionAvailable = getAuditData(Action , OBJID , TableName , "DKEY");
          if (actionAvailable.equalsIgnoreCase("NOTFOUND"))
          {
               DBObject dbO = new DBObject(DMSService.DBName , DMSAUDITTRAILCONFIG , null , false,null);
               dbO.setAttribute("ACTION" , Action);
               // dbO.setAttribute("USERCODE",CurrentESSession.getUserCode());
               dbO.setAttribute("OBJID" , OBJID);
               dbO.setAttribute("STATUS" , Status);
               dbO.setAttribute("TABLENAME" , TableName);
               dbO.save();
          }
          else
          {
               
               DBObject dbO = new DBObject(DMSService.DBName , DMSAUDITTRAILCONFIG , actionAvailable , false,null);
               dbO.setAttribute("STATUS" , Status);
               
               dbO.save();
          }
     }
     
     public String checkOBJConfig(String OBJID) throws Exception
     {
          String retVal = StringUtils.EMPTY;
          int countOn = 0;
          int countOff = 0;
          List<Field> fieldListWhere = new ArrayList<DBUtil.Field>();
          
          openConnection(DMSService.DBName);
          DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
          dbUtil.setAutoCommit(false);
          fieldListWhere.add(new Field("OBJID" , OBJID));
          fieldListWhere.add(new Field("STATUS" , "true"));
          countOn = SqlTool.selectCount(dbUtil , "DMSAUDITTRLCONFIG" , fieldListWhere);
          
          if (0 == countOn)
          {
               retVal = "ALLOFF";
          }
          
          fieldListWhere = new ArrayList<Field>();
          fieldListWhere.add(new Field("OBJID" , OBJID));
          fieldListWhere.add(new Field("STATUS" , "false"));
          countOff = SqlTool.selectCount(dbUtil , "DMSAUDITTRLCONFIG" , fieldListWhere);
          if (0 == countOff)
          {
               retVal = "ALLON";
          }
          
          if (0 != countOn && 0 != countOff)
          {
               retVal = "SELECTIVE";
          }
          
          closeConnection();
          return retVal;
          
     }
     
     public void initActionsStatus(String OBJID, String TableName, String Status) throws Exception
     {
          
          JSONArray actions = getDMSLogActions();
          openConnection(DMSService.DBName);
          DBUtil dbUtil = modify.getFromDBUtilPool(DMSService.DBName);
          dbUtil.setAutoCommit(false);
          List<Field> whereFields = new ArrayList<Field>();
          whereFields.add(new Field("OBJID" , OBJID));
          whereFields.add(new Field("TABLENAME" , TableName));
          
          if (0 == SqlTool.selectCount(dbUtil , "DMSAUDITTRLCONFIG" , whereFields))
          {
               for (int i = 0; i < actions.length(); i++)
               {
                    DBObject dbO = new DBObject(DMSService.DBName , DMSAUDITTRAILCONFIG , null , false,null);
                    dbO.setAttribute("ACTION" , actions.getString(i));
                    dbO.setAttribute("OBJID" , OBJID);
                    dbO.setAttribute("STATUS" , Status);
                    dbO.setAttribute("TABLENAME" , TableName);
                    dbO.save();
               }
          }
          else
          {
               for (int i = 0; i < actions.length(); i++)
               {
                    String actionAvailable = getAuditData(actions.getString(i) , OBJID , TableName , "DKEY");
                    
                    if (actionAvailable.equalsIgnoreCase("NOTFOUND"))
                    {
                         DBObject dbO = new DBObject(DMSService.DBName , DMSAUDITTRAILCONFIG , null , false,null);
                         dbO.setAttribute("ACTION" , actions.getString(i));
                         dbO.setAttribute("OBJID" , OBJID);
                         dbO.setAttribute("STATUS" , Status);
                         dbO.setAttribute("TABLENAME" , TableName);
                         dbO.save();
                    }
                    else
                    {
                         DBObject dbO = new DBObject(DMSService.DBName , DMSAUDITTRAILCONFIG , actionAvailable , false,null);
                         dbO.setAttribute("STATUS" , Status);
                         dbO.save();
                    }
               }
          }
          closeConnection();
          
     }
}
