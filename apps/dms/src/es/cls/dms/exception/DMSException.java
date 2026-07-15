package es.cls.dms.exception;

import java.text.MessageFormat;
import es.cls.dms.service.DMSService;

public class DMSException extends Exception
{
     public static final String ERR_DISCONNECTED = "ERR_DISCONNECTED";
     public static final String ERR_ACCESSDENIED = "ERR_ACCESSDENIED";
     int                        dms_status;
     String                     dms_message;
     Exception                  realException;
     DMS_ERROR                  enumError;

     public DMSException(DMS_ERROR error, String... lockedBy )
     {
          super(error.getStatus() + error.getMessage());
          
          this.enumError = error;
          this.dms_status = error.getStatus();
          
          this.dms_message = MessageFormat.format(error.getMessage() , lockedBy);
          
     }
     
     public DMSException(String message2, StackTraceElement[] stackTrace)
     {
    	 dms_message = message2;
     }
     
     public DMSException(String message2)
     {
          dms_message = message2;
     }
     
     public DMSException(DMS_ERROR error, Exception e)
     {
          super(e);
          this.realException = e;
          this.enumError = error;
          this.dms_status = error.getStatus();
          this.dms_message = error.getMessage();
          
     }
     
     public String Message()
     {
          return this.dms_message;
     }
     
     public int getStatus()
     {
          return this.dms_status;
     }
     
     public DMS_ERROR getEnumError()
     {
          return this.enumError;
     }
     
     public Object getMsgCode()
     {
          // TODO Auto-generated method stub
          return null;
     }
     
     public static String CreateErrorMessage(String Message)
     {
          return " Error Occured In DMSService (" + DMSService.DMS_SERVICE_NAME + ") :: " + Message;
          
     }
     
}
