package hdsext.Interpreter;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ACInterpreter;
import es.cls.core.tools.interpreterTools.Expression;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;

public class InterpreterAbsRecordDMS extends ACInterpreter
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
          DBUtil dbUtil = null;
        //  hdsNode node = null;
          try
          {
               tablesMap = DmsStaticData.getInstance().getDmsTablesMap();
               dbUtil = new DBUtil(DMSService.DBName);

              // node = new hdsNode(Long.valueOf("2722") , dbUtil , dbUtil , CurrentESSession.getUserCode());
               
               List<String> folderNames = getfolderNames(dataResultSet,arg0);
               long prev = -1;
               String tempNodeId = "";
               for (String folder : folderNames)
               {
                    if (prev == -1)
                    {
                         
                         if (folder.startsWith("node:"))
                         {
                              tempNodeId = folder.replace("node:" , "");
                                   continue;
                         }
                         
                         JSONObject fir = new DMSFolderObjects(DMSService.DBName).addFolder(folder ,tempNodeId ,
                                   CurrentESSession.getUserCode() , "1" , "public",null,folder);
                         if (fir.has("d"))
                         {
                              if (!fir.getString("d").equalsIgnoreCase("Exists"))
                              {
                                   prev = Long.valueOf(fir.getString("childNodeId"));
                              }
                              else
                              {
                                   prev = Long.valueOf(fir.getString("existNodeId"));
                              }
                         }
                    }
                    else
                    {
                         JSONObject sec = new DMSFolderObjects(DMSService.DBName).addFolder(folder , String.valueOf(prev) ,
                                   CurrentESSession.getUserCode() , "1" , "public",null,folder);
                         if (sec.has("d"))
                         {
                              if (!sec.getString("d").equalsIgnoreCase("Exists"))
                              {
                                   prev = Long.valueOf(sec.getString("childNodeId"));
                              }
                              else
                              {
                                   prev = Long.valueOf(sec.getString("existNodeId"));
                              }
                         }
                    }
                    
               }
               StringBuffer retVal=new StringBuffer();
               for(String folder : folderNames)
               {
                    if (folder.startsWith("node:"))
                    {
                              continue;
                    }
                    retVal .append(folder);
                    retVal.append( "\\");
               }
               if(retVal.length() > 0)
               {
            	   retVal.replace(retVal.length()-1 , retVal.length() , "");   
               }
               
               
               return retVal.toString();
               
          }
          catch (Exception e)
          {
               
               throw new DMSException(DMS_ERROR.DMS_INTERPRET_ERROR , e);
          }
          finally
          {
               DBUtil.close(dbUtil);
          //     hdsNode.closeNodeCnx(node);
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
     
    /* public List<String> getfolderNames(ResultSet rs, String rulePath) throws Exception
     {
          ArrayList<String> folders = new ArrayList<String>();
          
          String[] foldersFromPath = rulePath.split("\\\\");
          
          String field = "";
          Object fieldValue = "";
          String fieldValueStr = "";
          
          for (String singleFolder : foldersFromPath)
          {
               if (singleFolder.startsWith("${") && singleFolder.endsWith("}"))
               {
                    field = singleFolder.substring(2 , singleFolder.length() - 1);
                    
                    fieldValue = rs.getObject(field);   
                    if(fieldValue instanceof Date)
                    {
                    	fieldValueStr = new SimpleDateFormat("MM/yy").format(new java.util.Date( ((Date) fieldValue).getTime())) ;
                    }
                    else if(fieldValue instanceof Timestamp)
                    {
                    	fieldValueStr = new SimpleDateFormat("MM/yy").format(new java.util.Date( ((Timestamp) fieldValue).getTime())) ;
                    }
                    else if(fieldValue instanceof String)
                    {
                    	fieldValueStr = fieldValue.toString();
                    }
                    else
                    {
                    	fieldValueStr = fieldValue.toString();
                    }
                    folders.add(fieldValueStr);
                    
               }
               else
               {
                    folders.add(singleFolder);
               }
          }
          
          return folders;
     }*/
     
     
     
     public List<String> getfolderNames(ResultSet rs, String rulePath) throws Exception
     {
          ArrayList<String> folders = new ArrayList<String>();
          
          String[] foldersFromPath = rulePath.split("\\\\");
          boolean useControls = false;
          TableDesc tableDesc = null;
          Pattern p = Pattern.compile("from\\s+(?:\\w+\\.)*(\\w+)($|\\s+[WHERE,JOIN,START\\s+WITH,ORDER\\s+BY,GROUP\\s+BY])" ,
                    Pattern.CASE_INSENSITIVE);
          
          Matcher m = p.matcher(rs.getStatement().toString());
          if (m.find())
          {
               tableDesc = DmsStaticData.getInstance().getDmsTablesMap().get(m.group(1));
               useControls = true;
          }
          
          String field = "";
          String value = "";
          
          for (String singleFolder : foldersFromPath)
          {
               if (singleFolder.startsWith("${") && singleFolder.endsWith("}"))
               {
                    field = singleFolder.substring(2 , singleFolder.length() - 1);
                    
                    if (useControls)
                         
                         value = DmsStaticData.getLinks(field , rs.getString(field) , tableDesc);
                    
                    else
                         value = rs.getString(field);
                    
                    folders.add(value);
                    
               }
               else
               {
                    folders.add(singleFolder);
               }
          }
          
          return folders;
     }
     
}
