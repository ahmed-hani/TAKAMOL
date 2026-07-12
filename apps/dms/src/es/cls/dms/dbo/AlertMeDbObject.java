package es.cls.dms.dbo;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Vector;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil.Field;
import es.cls.core.db.TableDesc;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.mappings.AlertMe;
import es.cls.dms.exception.DMSException;

public class AlertMeDbObject extends DMSObject
{
     
     public AlertMeDbObject() throws Exception
     {
          super(TABLE.DB_TABLE_NAME);
     }
     
     public AlertMeDbObject(String Id) throws Exception
     {
          super(TABLE.DB_TABLE_NAME , Id);
     }
     
     public class TABLE
     {
          
          public static final String DB_TABLE_NAME = "DMS_ALERT";
          public static final String UNIQUE_KEY    = "DKEY";
          public static final String NAME          = "NAME";
          public static final String NODE_ID       = "NODE_ID";
          public static final String FREQUENCY     = "FREQUENCY";
          public static final String ALERT_ON      = "ALERT_ON";
          public static final String ALERT_WHEN    = "ALERT_WHEN";
          public static final String CREATED_ON    = "CREATED_ON";
          public static final String USER_CODE     = "USER_CODE";
          public static final String DAILY_HOUR    = "DAILY_HOUR";
          public static final String WEEK_DAY      = "WEEK_DAY";
          
     }
     
     public void setDailyHour(String value)
     {
          this.setAttribute(TABLE.DAILY_HOUR , value);
     }
     
     public void setWeekDay(String value)
     {
          this.setAttribute(TABLE.WEEK_DAY , value);
     }
     
     public void setNodeId(String value)
     {
          this.setAttribute(TABLE.NODE_ID , value);
     }
     
     public void setName(String value)
     {
          this.setAttribute(TABLE.NAME , value);
     }
     
     public void setFrequency(String value)
     {
          this.setAttribute(TABLE.FREQUENCY , value);
     }
     
     public void setAlertOn(String value)
     {
          this.setAttribute(TABLE.ALERT_ON , value);
     }
     
     public void setAlertWhen(String value)
     {
          this.setAttribute(TABLE.ALERT_WHEN , value);
     }
     
     public void setCreateDate(String value)
     {
          this.setAttribute(TABLE.CREATED_ON , value);
     }
     
     public void setUserCode(String value)
     {
          this.setAttribute(TABLE.USER_CODE , value);
     }
     
     public static List<AlertMe> getFoldersToAlert(String userCode, String frequency, int hourOfDay, int dayOfWeek) throws DMSException
     {
          List<AlertMe> alertFolders = new ArrayList<AlertMe>();
          ObjectList<AlertMeDbObject> objectList;
          try
          {
               
               ObjectsFactory<AlertMeDbObject> alertMeFactory = new ObjectsFactory<AlertMeDbObject>(AlertMeDbObject.class , getDMSDBName() ,
                         TABLE.DB_TABLE_NAME);
               
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.UNIQUE_KEY));
               vFieldsRS.add(new Field(TABLE.NAME));
               vFieldsRS.add(new Field(TABLE.NODE_ID));
               vFieldsRS.add(new Field(TABLE.ALERT_ON));
               vFieldsRS.add(new Field(TABLE.ALERT_WHEN));
               vFieldsRS.add(new Field(TABLE.FREQUENCY));
               vFieldsRS.add(new Field(TABLE.CREATED_ON));
               vFieldsRS.add(new Field(TABLE.USER_CODE));
               vFieldsRS.add(new Field(TABLE.DAILY_HOUR));
               vFieldsRS.add(new Field(TABLE.WEEK_DAY));
               
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.FREQUENCY , frequency , Types.VARCHAR));
               vFieldsWhere.add(new Field(TABLE.USER_CODE , userCode , Types.VARCHAR));
               if (frequency.equals(AlertMe.Frequency.Daily))
                    vFieldsWhere.add(new Field(TABLE.DAILY_HOUR , hourOfDay , Types.VARCHAR));
               else
                    vFieldsWhere.add(new Field(TABLE.WEEK_DAY , dayOfWeek , Types.VARCHAR));
               
               objectList = alertMeFactory.list(vFieldsRS , vFieldsWhere,null);
               
               for (AlertMeDbObject object : objectList)
               {
                    alertFolders.add(intializeFromDBObject(object));
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
               throw new DMSException(e.getMessage());
          }
          return alertFolders;
          
     }
     
     public static List<String> getUsersToAlert(String frequency, int hourOfDay, int dayOfWeek) throws DMSException
     {
          List<String> alertUsers = new ArrayList<String>();
          ObjectList<AlertMeDbObject> objectList;
          
          try
          {
               ObjectsFactory<AlertMeDbObject> alertMeFactory = new ObjectsFactory<AlertMeDbObject>(AlertMeDbObject.class , getDMSDBName() ,
                         TABLE.DB_TABLE_NAME);
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.USER_CODE));
               
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.FREQUENCY , frequency , Types.VARCHAR));
               if (frequency.equals(AlertMe.Frequency.Daily))
                    vFieldsWhere.add(new Field(TABLE.DAILY_HOUR , hourOfDay , Types.VARCHAR));
               else
                    vFieldsWhere.add(new Field(TABLE.WEEK_DAY , dayOfWeek , Types.VARCHAR));
               
               objectList = alertMeFactory.list(vFieldsRS , vFieldsWhere,null);
               
               for (AlertMeDbObject object : objectList)
               {
                    if (!alertUsers.contains(object.getStringAttribute(TABLE.USER_CODE , null)))
                         alertUsers.add(object.getStringAttribute(TABLE.USER_CODE , null));
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getMessage());
               throw new DMSException(e.getMessage());
               
          }
          return alertUsers;
          
     }
     
     public static AlertMe getNodeFrequencey(String nodeId, String userCode)
     {
          
          AlertMe retAlertMe = new AlertMe();
          AlertMeDbObject object;
          try
          {
               ObjectsFactory<AlertMeDbObject> alertMeFactory = new ObjectsFactory<AlertMeDbObject>(AlertMeDbObject.class , getDMSDBName() ,
                         TABLE.DB_TABLE_NAME);
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.UNIQUE_KEY));
               vFieldsRS.add(new Field(TABLE.NAME));
               vFieldsRS.add(new Field(TABLE.NODE_ID));
               vFieldsRS.add(new Field(TABLE.ALERT_ON));
               vFieldsRS.add(new Field(TABLE.ALERT_WHEN));
               vFieldsRS.add(new Field(TABLE.FREQUENCY));
               vFieldsRS.add(new Field(TABLE.CREATED_ON));
               vFieldsRS.add(new Field(TABLE.USER_CODE));
               vFieldsRS.add(new Field(TABLE.DAILY_HOUR));
               vFieldsRS.add(new Field(TABLE.WEEK_DAY));
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.NODE_ID , nodeId , Types.VARCHAR));
               vFieldsWhere.add(new Field(TABLE.USER_CODE , userCode , Types.VARCHAR));
               
               object = alertMeFactory.GetObject(new TableDesc(getDMSDBName() , TABLE.DB_TABLE_NAME) , vFieldsWhere , true,null);
               
               retAlertMe = intializeFromDBObject(object);
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
          return retAlertMe;
          
     }
     
     private static AlertMe intializeFromDBObject(AlertMeDbObject dbObject)
     {
          AlertMe alert = new AlertMe();
          alert.setUniqueKey(dbObject.getStringAttribute(TABLE.UNIQUE_KEY , null));
          alert.setAlertWhen(dbObject.getStringAttribute(TABLE.ALERT_WHEN , null));
          alert.setName(dbObject.getStringAttribute(TABLE.NAME , null));
          alert.setNodeId(dbObject.getStringAttribute(TABLE.NODE_ID , null));
          alert.setAlertOn(dbObject.getStringAttribute(TABLE.ALERT_ON , null));
          alert.setCreatedOn(dbObject.getStringAttribute(TABLE.CREATED_ON , null));
          alert.setFrequency(dbObject.getStringAttribute(TABLE.FREQUENCY , null));
          alert.setUserCode(dbObject.getStringAttribute(TABLE.USER_CODE , null));
          alert.setDayOfWeek(dbObject.getStringAttribute(TABLE.WEEK_DAY , null));
          alert.setHourOfDay(dbObject.getStringAttribute(TABLE.DAILY_HOUR , null));
          
          return alert;
          
     }
     
     public static void deleteFolderAlert(String folderId)
     {
          // String folderQuery = "DELETE FROM "+TABLE.DB_TABLE_NAME + "WHERE " +
          // TABLE.NODE_ID +"="+folderId ;
          
          try
          {
               ObjectsFactory<AlertMeDbObject> alertMeFactory = new ObjectsFactory<AlertMeDbObject>(AlertMeDbObject.class , getDMSDBName() ,
                         TABLE.DB_TABLE_NAME);
               Vector<Field> wherefields = new Vector<Field>();
               wherefields.add(new Field(TABLE.NODE_ID , folderId));
               
               alertMeFactory.simpleDeleteBatch(wherefields);
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
     }
     
}
