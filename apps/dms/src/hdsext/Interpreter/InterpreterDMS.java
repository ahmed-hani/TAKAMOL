package hdsext.Interpreter;

import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ACInterpreter;
import es.cls.core.tools.MiscTool;
import es.cls.core.tools.interpreterTools.Expression;
import es.cls.coreext.definitions.DBObject;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.dbo.ContentTypeAttachDbObject;

import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;

public class InterpreterDMS extends ACInterpreter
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
          DBUtil dbUtil = null;
          hdsNode node = null;
          HdsTrVw TRVW = new HdsTrVw(CurrentESSession.getUserCode() , DMSService.DBName);
          ConcurrentHashMap<String, TableDesc> tablesMap = null;
          try
          {
               tablesMap = DmsStaticData.getInstance().getDmsTablesMap();
               dbUtil = new DBUtil(DMSService.DBName);
               TRVW = new HdsTrVw(CurrentESSession.getUserCode() , DMSService.DBName);
               
               /*
                * HdsDataListDbObject hdsData = new HdsDataListDbObject(dataResultSet.getString(ContentTypeAttachDbObject.TABLE.HDS_DATALST_KEY));
                */
               DBObject dataObj = new DBObject(DMSService.DBName ,
                         tablesMap.get(dataResultSet.getString(ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID)).getTableName() ,
                         dataResultSet.getString(ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_RECORDKEY) , false);
               
               String tempNodeId = dataResultSet.getString(ContentTypeAttachDbObject.TABLE.HDS_DATALST_KEY);
               if (!tempNodeId.contains("T:"))
               {
                    return arg0;
               }
               tempNodeId = tempNodeId.replace("T:" , "");
               node = new hdsNode(Long.valueOf(tempNodeId) , dbUtil , dbUtil , CurrentESSession.getUserCode());
               
               List<String> folderNames = getfolderNames(dataResultSet , arg0);
               long prev = -1;
               for (String folder : folderNames)
               {
                    if (prev == -1)
                    {
                         JSONObject fir = new DMSFolderObjects(DMSService.DBName).addFolder(folder , tempNodeId , CurrentESSession.getUserCode() ,
                                   "1" , "public",null,folder);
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
               /*
                * JSONObject fir = new DMSFolderObjects(DMSService.DBName).addFolder("fold1" , tempNodeId , CurrentESSession.getUserCode() , "1" , "public");
                * 
                * if (fir.has("d")) { if (fir.getString("d").equalsIgnoreCase("Exist")) {
                * 
                * } else { JSONObject sec = new DMSFolderObjects(DMSService.DBName).addFolder("fold2" , fir.getString("childNodeId") , CurrentESSession.getUserCode() , "1" , "public"); if (fir.has("d")) { if (fir.getString("d").equalsIgnoreCase("Exist")) {
                * 
                * } } } }
                */
               
               StringBuffer sb = new StringBuffer();
               
               String rootId = clsStaticData.getServiceParamValue(DMSService.DMS_SERVICE_NAME , ParameterNames.DMS_ROOT_FOLDER , "");
               
               String rootPathId = node.getIDPathFromRoot();
               String rootPathName = node.getPathFromRoot(true);
               String[] rootPathIdA = null , rootPathNameA;
               if (!rootPathName.isEmpty() && !rootPathId.isEmpty())
               {
                    rootPathIdA = rootPathId.split("/");
                    rootPathNameA = rootPathName.split("/");
                    if (rootPathIdA[0].contentEquals(rootId))
                    {
                         for (int i = 1; i < rootPathIdA.length; i++)
                         {
                              sb.append(rootPathNameA[i]);
                              sb.append("\\");
                              
                         }
                         sb.append(node.get().getAttr().Name());
                         for (String folder : folderNames)
                         {
                              sb.append("\\");
                              sb.append(folder);
                         }
                         
                         return sb.toString();
                    }
                    return arg0;
               }
               
               return arg0;
               
          }
          catch (Exception e)
          {
               
               throw new DMSException(DMS_ERROR.DMS_INTERPRET_ERROR , e);
          }
          finally
          {
               DBUtil.close(dbUtil);
               node.close();
               TRVW.close();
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
     
     public List<String> getfolderNames(ResultSet rs, String rulePath) throws Exception
     {
          ArrayList<String> folders = new ArrayList<String>();
          
          String[] foldersFromPath = rulePath.split("\\\\");
          
          String field = "";
          
          TableDesc contentTableDesc = DmsStaticData.getInstance().getDmsTablesMap()
                    .get(rs.getString(ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_TABLEID));
          DBObject obj = new DBObject(DMSService.DBName , contentTableDesc.getTableName() ,
                    rs.getString(ContentTypeAttachDbObject.TABLE.CONTENT_TYPE_RECORDKEY) , false);
          
          String AllFields = contentTableDesc.getAllFields();
          Vector<String> allFieldsArray = MiscTool.stringToVector(AllFields , ",");
          String detetctedValue = "";
          for (String singleFolder : foldersFromPath)
          {
               if (singleFolder.startsWith("${") && singleFolder.endsWith("}"))
               {
                    field = singleFolder.substring(2 , singleFolder.length() - 1);
                    
                    if (allFieldsArray.contains(field))
                    {
                         
                         detetctedValue = DmsStaticData.getLinks(field , (String) obj.getAttribute(field) , contentTableDesc);
                         if (detetctedValue.isEmpty())
                              folders.add(detetctedValue);
                         else
                              folders.add((String) obj.getAttribute(field));
                         
                        //S folders.add((String) obj.getAttribute(field));
                    }
                    else
                    {
                         folders.add(singleFolder);
                    }
                    
               }
               else
               {
                    folders.add(singleFolder);
               }
          }
          
          return folders;
     }
     
}
