package es.cls.dms.coreext.definitions;

import java.io.PrintWriter;

import org.jdom.Element;

import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.coreext.dispatcher.BaseDispatcher;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;

public class DMSBaseDispatcher extends BaseDispatcher
{
     
     public static final int ERROR_STARTING_CODE = 600;
     
     @Override
     protected Element buildDefaultRootElement()
     {
          // TODO Auto-generated method stub
          return null;
     }
     
     @Override
     protected String getFMRoot()
     {
          // TODO Auto-generated method stub
          return null;
     }
     
     protected void processDMSError(DMSException dmsExp)
     {
          try
          {
               PrintWriter writer = params.getRespObj().getWriter();
               params.getRespObj().setStatus(ERROR_STARTING_CODE + dmsExp.getStatus());
               writer.print(clsStaticData.transKeyWord(dmsExp.Message() , CurrentESSession.getPreferedUserLanguage()));
               writer.flush();
          }
          catch (Exception e)
          {
               // TODO
               
          }
          
     }
     
     protected void processDMSError(DMSException dmsExp, String message)
     {
          try
          {
               PrintWriter writer = params.getRespObj().getWriter();
               params.getRespObj().setStatus(ERROR_STARTING_CODE + dmsExp.getStatus());
               if (dmsExp.getStatus() == 2)
                    writer.print(message);
               else
                    writer.print(clsStaticData.transKeyWord(dmsExp.getEnumError().getMessage() , CurrentESSession.getPreferedUserLanguage()) + " "
                              + message);
               writer.flush();
          }
          catch (Exception e)
          {
               // TODO
               
          }
          
     }
     
     protected void processDMSError(int status, String Message)
     {
          try
          {
               PrintWriter writer = params.getRespObj().getWriter();
               params.getRespObj().setStatus(ERROR_STARTING_CODE + status);
               writer.print(Message);
               writer.flush();
          }
          catch (Exception e)
          {
               // TODO
          }
          
     }
     
     protected void processDMSError(String Message)
     {
          try
          {
               PrintWriter writer = params.getRespObj().getWriter();
               params.getRespObj().setStatus(ERROR_STARTING_CODE + DMS_ERROR.ERROR.getStatus());
               writer.print(Message);
               writer.flush();
          }
          catch (Exception e)
          {
               // TODO
          }
          
     }
     
}
