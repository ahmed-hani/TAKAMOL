package es.cls.dms.dbo;

import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.DBUtil.Field;

public class UserSettingDBObject extends DMSObject
{
     
     public UserSettingDBObject() throws Exception
     {
          super(TABLE.TABLE_NAME);
     }
     
     public UserSettingDBObject(String Dkey) throws Exception
     {
          super(TABLE.TABLE_NAME , Dkey);
     }
     
     public class TABLE
     {
          public static final String TABLE_NAME = "USER_SETTING";
          public static final String DKEY       = "DKEY";
          public static final String USERCODE   = "USERCODE";
          public static final String FRAMEWIDTH = "FRAMEWIDTH";
          
     }
     
     private void setFrameWidth(String fitWidth)
     {
          this.setAttribute(TABLE.FRAMEWIDTH , fitWidth);
          
     }
     
     private void setUserCode(String userCode)
     {
          this.setAttribute(TABLE.USERCODE , userCode);
          
     }
     
     public static void setFrameViewOfUser(String userCode, String fitWidth) throws Exception
     {
          
          DBUtil dbUtil = null;
          ResultSet result = null;
          UserSettingDBObject userSetting = null;
          try
          {
               dbUtil = new DBUtil(getDMSDBName());
               
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.DKEY));
               
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.USERCODE , String.valueOf(userCode) , Types.VARCHAR));
               result = dbUtil.execQueryPrepareStatement(TABLE.TABLE_NAME , vFieldsRS , vFieldsWhere);
               
               while (result.next())
               {
                    if (!result.getString(TABLE.DKEY).isEmpty())
                         userSetting = new UserSettingDBObject(result.getString(TABLE.DKEY));
                    else
                         userSetting = new UserSettingDBObject();
                    userSetting.setUserCode(userCode);
                    userSetting.setFrameWidth(fitWidth);
                    userSetting.save();
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
          }
          finally
          {
               
               DBUtil.close(dbUtil);
               DBUtil.closeRS(result);
          }
          if (userSetting == null)
          {
               userSetting = new UserSettingDBObject();
               userSetting.setUserCode(userCode);
               userSetting.setFrameWidth(fitWidth);
               userSetting.save();
          }
     }
     
     public static String getFramViewOfUser(String userCode)
     {
          String frameWidth = null;
          
          DBUtil dbUtil = null;
          ResultSet result = null;
          try
          {
               dbUtil = new DBUtil(getDMSDBName());
               
               List<Field> vFieldsRS = new ArrayList<>();
               vFieldsRS.add(new Field(TABLE.FRAMEWIDTH));
               
               List<Field> vFieldsWhere = new ArrayList<>();
               vFieldsWhere.add(new Field(TABLE.USERCODE , String.valueOf(userCode) , Types.VARCHAR));
               result = dbUtil.execQueryPrepareStatement(TABLE.TABLE_NAME , vFieldsRS , vFieldsWhere);
               
               while (result.next())
               {
                    frameWidth = result.getString(TABLE.FRAMEWIDTH);
               }
               
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               
          }
          finally
          {
               DBUtil.close(dbUtil);
               DBUtil.closeRS(result);
          }
          return frameWidth;
          
     }
}
