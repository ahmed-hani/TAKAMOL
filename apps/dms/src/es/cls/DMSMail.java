package es.cls;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import es.cls.core.clsStaticData;
import es.cls.core.net.clsMail;
import es.cls.dms.baseclass.ManagerUtils;
import es.cls.dms.dbo.FolderModificationDbObject;
import es.cls.dms.dbo.mappings.AlertMe;
import es.cls.dms.dbo.mappings.FolderModifications;
import es.cls.dms.service.DMSService;
import es.cls.doc.ESDocAPI;
import http.utils.multipartrequest.TempFile;

public class DMSMail
{
     private String              from;
     private String              to;
     private String              cc;
     private String              subject;
     private String              body;
     private ArrayList<ESDocAPI> attachments;
     private boolean 			 zippedAttachments;
     
     public DMSMail(String from, String to, String cc, String subject, String body, ArrayList<ESDocAPI> uriArray)
     {
          super();
          this.from = from;
          this.to = to;
          this.cc = cc;
          this.subject = subject;
          this.body = body;
          this.attachments = uriArray;
          this.zippedAttachments = false;
     }
     
     public DMSMail(String from, String to, String cc, String subject, String body, ArrayList<ESDocAPI> uriArray, boolean zippedAttachments)
     {
    	 super();
    	 this.from = from;
    	 this.to = to;
    	 this.cc = cc;
    	 this.subject = subject;
    	 this.body = body;
    	 this.attachments = uriArray;
    	 this.zippedAttachments = zippedAttachments;
     }
     
     public String getTo()
     {
          return to;
     }
     
     public void setTo(String to)
     {
          this.to = to;
     }
     
     public String getCc()
     {
          return cc;
     }
     
     public void setCc(String cc)
     {
          this.cc = cc;
     }
     
     public String getSubject()
     {
          return subject;
     }
     
     public void setSubject(String subject)
     {
          this.subject = subject;
     }
     
     public String getFrom()
     {
          return from;
     }
     
     public void setFrom(String from)
     {
          this.from = from;
     }
     
     public String getBody()
     {
          return body;
     }
     
     public void setBody(String body)
     {
          this.body = body;
     }
     
     public ArrayList<ESDocAPI> getAttachments()
     {
          return attachments;
     }
     
     public void setAttachments(ArrayList<ESDocAPI> attachments)
     {
          this.attachments = attachments;
     }
     
     public boolean send() throws Exception
     {
          try
          {
               
               clsMail mailer = new clsMail(DMSService.DMS_SERVICE_NAME , from , to , subject);
               mailer.setCharset("UTF-8");
               if (cc != null && cc.length() > 0)
               {
                    mailer.addCC(cc);
                    
               }
               mailer.setSubject(subject);
               
               if (attachments != null)
               {
            	   	if(!zippedAttachments) {
            	   		for (ESDocAPI att : attachments)
            	   		{
            	   			mailer.addFile(att.getFile().getAbsolutePath() , att.getDocName() , "");
            	   		}
            	   	}
            	   	else {
            	   		List<File> files = new ArrayList<File>();
            	   		for (ESDocAPI att : attachments)
            	   		{
            	   			files.add(att.getFile());
            	   		}
            	   		
            	   		mailer.addFile(ManagerUtils.zip(files, "output.zip").getAbsolutePath() , "output.zip" , "");
            	   	}
               }
               mailer.setText(body);
               mailer.sendMail();
               return true;
          }
          catch (Exception e)
          {
               clsStaticData.tra.error(e.getStackTrace().toString());
               
               throw e;
          }
     }
     
     public static String getMailServer()
     {
          return null;
     }
     
     public static boolean sendMailForAlert(List<FolderModifications> modifications, String userCode, String UserEmail, AlertMe UserAlert)
               throws Exception
     {
          
          DMSMail mailer = new DMSMail(DMSMail.getMailServer() , UserEmail , "" , AlertMe.getMailSubject(UserAlert) , AlertMe.getMailBody(UserAlert ,
                    modifications) , null);
          if (mailer.send())
          {
               FolderModificationDbObject.markSent(modifications , userCode);
               return true;
          }
          else
          {
               return false;
          }
     }

	public boolean isZippedAttachments() {
		return zippedAttachments;
	}

	public void setZippedAttachments(boolean zippedAttachments) {
		this.zippedAttachments = zippedAttachments;
	}
     
}