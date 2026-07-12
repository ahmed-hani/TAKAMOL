package es.cls.dms.schedular;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import es.cls.DMSMail;
import es.cls.core.schedule.ITask;
import es.cls.core.sysobjects.UserAPI;
import es.cls.dms.dbo.AlertMeDbObject;
import es.cls.dms.dbo.FolderModificationDbObject;
import es.cls.dms.dbo.mappings.AlertMe;
import es.cls.dms.dbo.mappings.FolderModifications;

public class DMSAlertMeWeeklySchedular implements ITask
{
     
     @Override
     public void setArguments(String[] args)
     {
          
     }
     
     @Override
     public void callFromScheduler(String[] args)
     {
          try
          {
               UserAPI userApi = null;
               Calendar calendar = Calendar.getInstance();
               calendar.setTime(new Date());
               List<String> usersToSendMailFor = AlertMeDbObject.getUsersToAlert(AlertMe.Frequency.Weekly , calendar.get(Calendar.HOUR_OF_DAY) ,
                         calendar.get(Calendar.DAY_OF_WEEK));
               for (String user : usersToSendMailFor)
               {
                    
                    List<AlertMe> alertForFolders = AlertMeDbObject.getFoldersToAlert(user , AlertMe.Frequency.Weekly ,
                              calendar.get(Calendar.HOUR_OF_DAY) , calendar.get(Calendar.DAY_OF_WEEK));
                    List<FolderModifications> modifications = null;
                    userApi = new UserAPI(user);
                    for (AlertMe UserAlert : alertForFolders)
                    {
                         modifications = FolderModificationDbObject.GetModifications(UserAlert);
                         if (modifications.size() > 0)
                         {
                              /*
                               * mailer = new DMSMail(DMSMail.getMailServer(), userApi.getUser().getUserEMail(), "", AlertMe.getMailSubject(UserAlert), AlertMe.getMailBody(UserAlert, modifications), null); if (mailer.send()) { FolderModificationDbObject.markSent(modifications, user); }
                               */
                              
                              DMSMail.sendMailForAlert(modifications , user , userApi.getUser().getUserEMail() , UserAlert);
                         }
                         
                    }
               }
               
          }
          catch (Exception e)
          {
               e.printStackTrace();
          }
     }
     
     @Override
     public void cancel()
     {
          // TODO Auto-generated method stub
          
     }
     
     @Override
     public String getName()
     {
          // TODO Auto-generated method stub
          return null;
     }
     
     @Override
     public String getIdentity()
     {
          // TODO Auto-generated method stub
          return null;
     }
     
     @Override
     public String getResult()
     {
          // TODO Auto-generated method stub
          return null;
     }
     
}