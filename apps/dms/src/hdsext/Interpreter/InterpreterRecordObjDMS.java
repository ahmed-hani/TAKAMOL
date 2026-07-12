package hdsext.Interpreter;

import java.sql.ResultSet;

import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import es.cls.core.db.TableDesc;

import es.cls.core.tools.ACInterpreter;

import es.cls.core.tools.interpreterTools.Expression;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;

public class InterpreterRecordObjDMS extends ACInterpreter
{
     
     @Override
     public String interpret(String arg0) throws Exception
     {
          // TODO Auto-generated method stub
          
          // new DMSFolderObjects(dPortalDBName).addFolder(folderName , parentFolderId , userCode , allowMultiContentType , folderPerm))
          
          System.out.println("here");
          
          return null;
     }
     
     @Override
     public String interpretCode(String arg0, Object arg1) throws Exception
     {
          
          ResultSet dataResultSet = ((ResultSet) arg1);
          Scanner sc = null;
          try
          {
               boolean useControls = false;
               TableDesc tableDesc = null;
               Pattern p = Pattern.compile("from\\s+(?:\\w+\\.)*(\\w+)($|\\s+[WHERE,JOIN,START\\s+WITH,ORDER\\s+BY,GROUP\\s+BY])" ,
                         Pattern.CASE_INSENSITIVE);
               
               Matcher m = p.matcher(dataResultSet.getStatement().toString());
               if (m.find())
               {
                    tableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(m.group(1));
                    useControls = true;
               }
               String retValString = arg0;
               
               String replacedString = arg0.replace("${" , "[").replace("}" , "]");
               
               sc = new Scanner(replacedString);
               String detetctedValue = "";
               for (String field; (field = sc.findWithinHorizon("(?<=\\[).*?(?=\\])" , 0)) != null;)
               {
                    if (useControls)
                    {
                         detetctedValue = DmsStaticData.getLinks(field , dataResultSet.getString(field) , tableDesc);
                         if (detetctedValue.isEmpty())
                              retValString = retValString.replace("${" + field + "}" , (String) dataResultSet.getString(field));
                         else
                              retValString = retValString.replace("${" + field + "}" , detetctedValue);
                    }
                    else
                    {
                         retValString = retValString.replace("${" + field + "}" , (String) dataResultSet.getString(field));
                    }
               }
               
               return retValString;
               
          }
          catch (
          
          Exception e)
          {
               
               throw new DMSException(DMS_ERROR.DMS_INTERPRET_ERROR , e);
          }
          finally
          {
               sc.close();
          }
          
     }
     
     @Override
     public String interpretCodeLinks(String arg0, Object arg1, TableDesc arg2) throws Exception
     {
          
          return interpretCode(arg0 , arg1);
     }
     
     @Override
     public Expression[] interpretCodeMulti(String arg0, Object arg1, TableDesc arg2) throws Exception
     {
          // TODO Auto-generated method stub
          System.out.println("here");
          return null;
     }
     
}
