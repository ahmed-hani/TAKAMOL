package hdsext.Interpreter;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import com.google.gwt.dev.util.collect.HashMap;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ACInterpreter;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.interpreterTools.Expression;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;

public class InterpreterRecordDMSPattern extends ACInterpreter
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
          
          try
          {
               CurrentESSession.setAttribute(DmsSessionVariables.CONTAINS_PLAN , "FALSE");
               
               dbUtil = new DBUtil(DMSService.DBName);
               TRVW = new HdsTrVw(CurrentESSession.getUserCode() , DMSService.DBName);
               
               long currentNodeId = Long.valueOf((String) CurrentESSession.getAttribute((DmsSessionVariables.RECORD_PLAN_NODEID)));
               long nodeId = SqlTool.selectOneLong(DMSService.DBName,"select rls.hro_nodedest from dms_cttype2 ct2, dmsnode_cttype2 ct, prfprofiles prf, hdsrulesobj rls " + 
               		"where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') " + 
               		"and prf.prfcode = ct2.hdsprofile " + 
               		"and prf.prfdbtable =  rls.hro_tablename and ct.node_id = "+ currentNodeId);
               String[] patternContentTypeMap = null;
               patternContentTypeMap = SqlTool.selectOneRecordToStringArray(DMSService.DBName, "select contenttype_id CONTENTTYPEID, descrition DESCRIPTION from DMSNODE_CTTYPE2 " + 
               			"where node_id = (select rls.hro_pattern from dms_cttype2 ct2, dmsnode_cttype2 ct, prfprofiles prf, hdsrulesobj rls " + 
                  		"where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') " + 
                  		"and prf.prfcode = ct2.hdsprofile " + 
                  		"and prf.prfdbtable =  rls.hro_tablename and ct.node_id = "+ currentNodeId + ")", 2);
               node = new hdsNode(nodeId , dbUtil , dbUtil , CurrentESSession.getUserCode());
               List<String> folderNames = getfolderNames(dataResultSet , arg0);
                
               long prev = -1; 
               for (String folder : folderNames)
               {
                    if (prev == -1)
                    {
                         JSONObject fir = new DMSFolderObjects(DMSService.DBName).addFolder(folder , String.valueOf(nodeId) ,
                                   CurrentESSession.getUserCode() , "1" , "inherit","1",folder);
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
                                   CurrentESSession.getUserCode() , "1" , "inherit","1",folder);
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
               if(patternContentTypeMap.length > 0) {
//                   new DMSPatternManager(DMSService.DBName).executePattern(Long.toString(prev), Long.toString(patternId), CurrentESSession.getUserCode());
                   
//            	   String patternContentTypeDkey = SqlTool.selectOneString("DMS", "SELECT contenttype_id FROM DMSNODE_CTTYPE2 WHERE NODE_ID = "+patternId+" and CONTENTTYPE_ID <> 1");
					SqlTool.execute("DMS", "update DMSNODE_CTTYPE2 set CONTENTTYPE_ID = '" + patternContentTypeMap[0] + "' "
							+ ", DESCRITION = '"+patternContentTypeMap[1]+"' "
							+ " where node_id = " + prev);
                   
                   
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
//                         for (int i = 1; i < rootPathIdA.length; i++)
//                         {
//                              sb.append(rootPathNameA[i]);
//                              sb.append("\\");
//                              
//                         }
                         //sb.append(node.get().getAttr().Name());
                         for (String folder : folderNames)
                         {
                              sb.append("\\");
                              sb.append(folder);
                         }
//                       sb.append("\\");
//                       sb.append("GN4");

                         return "";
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
               if (null != node)
                    node.close();
               if (null != TRVW)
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
          boolean useControls = false;
          TableDesc tableDesc = null;
          Pattern p = Pattern.compile("from\\s+(?:\\w+\\.)*(\\w+)($|\\s+[WHERE,JOIN,START\\s+WITH,ORDER\\s+BY,GROUP\\s+BY])" ,
                    Pattern.CASE_INSENSITIVE);
          System.out.println("\n\n  rs.getStatement().toString()  ==== "+rs.getStatement().toString());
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

             	  if(singleFolder.contains("}-${")) {
             		  
                      field = singleFolder.split("-")[0].substring(2 , singleFolder.split("-")[0].length() - 1);
                      if (useControls)
                           value = DmsStaticData.getLinks(field , rs.getString(field) , tableDesc);
                      else
                           value = rs.getString(field);
                      
                      field = singleFolder.split("-")[1].substring(2 , singleFolder.split("-")[1].length() - 1);
                      if (useControls)
                           value = value +"-"+DmsStaticData.getLinks(field , rs.getString(field) , tableDesc);
                      else {
                    	  if(field.contains("HIJRI"))
                    		  value = value +"-"+rs.getString(field).substring(6);
                    	  else
                    		  value = value +"-"+rs.getString(field);
                      }
                      
                      folders.add(value);
             	  }else {
                      field = singleFolder.substring(2 , singleFolder.length() - 1);
                      if (useControls)
                           value = DmsStaticData.getLinks(field , rs.getString(field) , tableDesc);
                      else
                           value = rs.getString(field);
                      folders.add(value);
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
