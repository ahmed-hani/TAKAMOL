package hdsext.Interpreter;

import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import java.util.concurrent.ConcurrentHashMap;


import es.cls.core.db.TableDesc;
import es.cls.core.db.TableDesc.RealDesc.EsDbField;

import es.cls.core.tools.ACInterpreter;

import es.cls.core.tools.interpreterTools.Expression;
import es.cls.coreext.definitions.DBObject;

import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.dbo.ContentTypeAttachDbObject;

import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;


public class InterpreterObjDMS extends ACInterpreter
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
          ConcurrentHashMap<String, TableDesc> tablesMap = null;
          Scanner sc = null;
          try
          {
               tablesMap = DmsStaticData.getInstance().getDmsTablesMap();
               
               TableDesc tbleDesc = tablesMap.get(dataResultSet.getString(ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID));
               DBObject dataObj = new DBObject(DMSService.DBName , tbleDesc.getTableName() ,
                         dataResultSet.getString(ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_RECORDKEY) , false);
               
               List<EsDbField> contentTypeFields = tbleDesc.getMinFields();
               List<String> contentTypeFieldsList = new ArrayList<String>();
               
               for (EsDbField contentTypeField : contentTypeFields)
               {
                    contentTypeFieldsList.add(contentTypeField.getName());
               }
               String retValString = arg0;
               
               String replacedString = arg0.replace("${" , "[").replace("}" , "]");
               
               sc = new Scanner(replacedString);
               String detetctedValue = "";
               for (String field; (field = sc.findWithinHorizon("(?<=\\[).*?(?=\\])" , 0)) != null;)
               {
                    if (contentTypeFieldsList.contains(field))
                    {
                         detetctedValue = DmsStaticData.getLinks(field , (String) dataObj.getAttribute(field) , tbleDesc);
                         if (detetctedValue.isEmpty())
                              retValString = retValString.replace("${" + field + "}" , (String) dataObj.getAttribute(field));
                         else
                              retValString = retValString.replace("${" + field + "}" , detetctedValue);
                    }
               }
               return retValString;
               
          }
          catch (Exception e)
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
