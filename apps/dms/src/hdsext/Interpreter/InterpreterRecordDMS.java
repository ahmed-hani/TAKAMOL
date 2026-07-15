package hdsext.Interpreter;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONObject;

import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.service.ServiceManager;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ACInterpreter;
import es.cls.core.tools.SqlTool;
import es.cls.core.tools.interpreterTools.Expression;
import es.cls.dms.baseclass.DMSFolderObjects;
import es.cls.dms.baseclass.DMSPatternManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.constants.ParameterNames;
import es.cls.dms.dbo.DmsSessionVariables;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.dms.service.DMSService;
import es.cls.hds.HdsTrVw;
import es.cls.hds.hdsNode;

public class InterpreterRecordDMS extends ACInterpreter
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
          String dPortalSchema = "";
          DBUtil dbUtil = null;
          DBUtil dbUtilPortal = new DBUtil();
          hdsNode node = null;
          HdsTrVw TRVW = new HdsTrVw(CurrentESSession.getUserCode() , DMSService.DBName);
          
          try
          {
        	   boolean isSqlServer = dbUtilPortal.getJDBCDriverInfo().isSqlServer();
        	   if(isSqlServer)
        		   dPortalSchema = clsStaticData.getServiceParamValue(ServiceManager.serviceList.STR_CORE, "dPortalSchema", "")+".";
        	   else
        		   dPortalSchema = dbUtilPortal.getDBShema();
        	  
               CurrentESSession.setAttribute(DmsSessionVariables.CONTAINS_PLAN , "TRUE");
               
               dbUtil = new DBUtil(DMSService.DBName);
               TRVW = new HdsTrVw(CurrentESSession.getUserCode() , DMSService.DBName);
               
               long currentNodeId = Long.valueOf((String) CurrentESSession.getAttribute((DmsSessionVariables.RECORD_PLAN_NODEID)));
               long nodeId = SqlTool.selectOneLong(DMSService.DBName,"select rls.hro_nodedest from dms_cttype2 ct2, dmsnode_cttype2 ct, prfprofiles prf, hdsrulesobj rls " + 
               		"where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') " + 
               		"and prf.prfcode = ct2.hdsprofile " + 
               		"and prf.prfdbtable =  rls.hro_tablename and ct.node_id = "+ currentNodeId);
               long patternId = SqlTool.selectOneLong(DMSService.DBName,"select rls.hro_pattern from dms_cttype2 ct2, dmsnode_cttype2 ct, prfprofiles prf, hdsrulesobj rls " + 
                  		"where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') " + 
                  		"and prf.prfcode = ct2.hdsprofile " + 
                  		"and prf.prfdbtable =  rls.hro_tablename and ct.node_id = "+ currentNodeId);
               
               String nodeTblName = SqlTool.selectOneString(DMSService.DBName, "select tb.tablename from dms_cttype2 ct2, dmsnode_cttype2 ct, "+dPortalSchema+".cstables tb\r\n" + 
               		"where ct2.dkey = ct.contenttype_id and ct2.CT_NAME not in ('FOLDER','REC') " + 
               		"and node_id="+currentNodeId+" and tb.dkey = table_id");
               node = new hdsNode(nodeId , dbUtil , dbUtil , CurrentESSession.getUserCode());
               
               List<String> folderNames = getfolderNames(dataResultSet , arg0, nodeTblName, nodeId, currentNodeId);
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
               if(patternId>0) {
                   new DMSPatternManager(DMSService.DBName).executePattern(Long.toString(prev), Long.toString(patternId), CurrentESSession.getUserCode());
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
               DBUtil.close(dbUtilPortal);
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
     
     public List<String> getfolderNames(ResultSet rs, String rulePath, String nodeTblName, Long nodeId, Long CurrentNodeId) throws Exception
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
          }else {
        	  tableDesc =  DmsStaticData.getInstance().getDmsTablesMap().get(nodeTblName);
        	  if(tableDesc!=null)
        		  useControls = true;
          }
          
          String field = "";
          String value = "";

          Boolean resultSetContainField = false;
          ResultSetMetaData rsMetaData = rs.getMetaData();
          int numberOfColumns = rsMetaData.getColumnCount();
          String columnName = "";
          
          for (String singleFolder : foldersFromPath)
          {
               if (singleFolder.startsWith("${") && singleFolder.endsWith("}"))
               {
                    field = singleFolder.substring(2 , singleFolder.length() - 1);
                    
                    for (int i = 1; i < numberOfColumns + 1; i++) {
                    	columnName = rsMetaData.getColumnName(i);
                        if (field.equals(columnName)) {
                        	resultSetContainField = true;
                        	break;
                        }
                    }
                    if(resultSetContainField) {
                    	if (useControls)
                    		value = DmsStaticData.getLinks(field , rs.getString(field) , tableDesc);
                    	else
                    		value = rs.getString(field);
                    	
                        folders.add(value);
                    }else {
                    	ArrayList<String> ret = getVal(field, nodeId, CurrentNodeId);
                    	for (String val : ret) {
                    		folders.add(val);
						}
                    }
                    
                    
               }
               else
               {
                    folders.add(singleFolder);
               }
          }
          
          return folders;
     }
     
    public ArrayList<String> getVal(String field, Long nodeId, Long currentNodeId) throws SQLException {
    	ArrayList<String> ret = new ArrayList<String>();
    	String sql = "";
    	switch(field) {
    		case "CURRENT_HDSNODE":
    			sql = "select name from hdsnode where dkey = '"+currentNodeId+"'";
    			ret.add(SqlTool.selectOneString(DMSService.DBName, sql));
    			break;
    		case "PARENT_HDSNODE":
    			sql = "select name from hdsnode where dkey = (select father_id from hdsnode where dkey = '"+currentNodeId+"')";
    			ret.add(SqlTool.selectOneString(DMSService.DBName, sql));
    			break;
    		case "FULLPATH_HDSNODE":
    			ResultSet rs = null;
    			DBUtil dbUtil = null;
    			try {
	    			sql = "select n.nodeid, n.nodename, dnct.contenttype_id, n.father_id from (" + 
	    					"select dkey nodeid, name nodename, father_id from hdsnode " + 
	    					"CONNECT BY PRIOR father_id = dkey start with dkey = '"+currentNodeId+"') n, dmsnode_cttype2 dnct " + 
	    					"where dnct.node_id = n.nodeid and dnct.contenttype_id <> 1 order by n.nodeid asc";
    				dbUtil = new DBUtil(DMSService.DBName);
    				rs = dbUtil.execQuery(sql);
    				while(rs.next()){
    					if(String.valueOf(nodeId).equals(rs.getString("father_id"))) {
    						ret.add(rs.getString("nodename"));
    					}
    				}
    			} catch (Exception e) {
    				e.printStackTrace();
    			} finally {
    				try {
    					DBUtil.close(dbUtil);
    					if (rs != null) {
    						rs.close();
    					}
    				} catch (SQLException e) {
    					e.printStackTrace();
    				}
    			}
    			break;
			default:
				ret = new ArrayList<String>();
    	}
    	return ret;
    }
     
}
