package es.srv.core;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.lang.HashMapCount;
import es.cls.core.list.ESList;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.ctsc.AddressBookVO;
import es.cls.ctsc.LinkVO;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

/**
 * This servlet can find and use a template if the user has the permission to do it
 * 
 * <br/>$Revision: 1.13 $
 * <br/>$Date: 2015/09/17 12:26:57 $
 */
public class ShowPageDF extends ESServlet {

    private static final long                       serialVersionUID  = 3256440296232596277L;



    private static int                              maxElementInCache = new Integer(
                                                                              clsStaticData.getCoreParamString("MaxLastModified",
                                                                                                               "1000")).intValue();
    
    private boolean isTemplate           = false;

    private static final HashMapCount<String, Long> hshBrowserCache   = new HashMapCount<String, Long>(
                                                                              maxElementInCache);

    public static final void clearJsPageCache() {
        synchronized (hshBrowserCache) {
            hshBrowserCache.clear();
        }
    }

    protected long getLastModified(HttpServletRequest request) {
        String activeCache = clsStaticData.getCoreParamString("LastModified", "false");
        if (activeCache.equalsIgnoreCase("true")) {
            String strQuery;
            long uLastTime;

            strQuery = request.getQueryString();
            if (strQuery.endsWith(".js")) {
                Long lastTime;
                strQuery = strQuery + getCookie(request, "JSESSIONID");
                synchronized (hshBrowserCache) {
                    lastTime = hshBrowserCache.get(strQuery);
                }
                if (lastTime == null) {
                    lastTime = new Long(new Date().getTime());
                    synchronized (hshBrowserCache) {
                        hshBrowserCache.put(strQuery, lastTime);
                    }
                }
                uLastTime = lastTime.longValue();
            }
            else {
                uLastTime = super.getLastModified(request);
            }

            return uLastTime;
        }
        else {
            return (super.getLastModified(request));
        }
    }

    /**
     * Process the HTTP Post request.
     * 
     *@param request
     *            The http request object
     *@param response
     *            The http response object
     *@exception ServletException
     *                An Exception object
     *@exception IOException
     *                An Exception object
     */
    public void doPost(HttpServletRequest request, HttpServletResponse response)
                                                                                throws ServletException,
                                                                                IOException {
        clsParams params = null;
        try {
            params = new clsParams(request, response, getServletContext());
            // msg.setRespObj(response);
            if (params.checkTemplate() && params.initParams()) {
                try {
                    String strHtm = params.getTmplText();
                    String xml = params.getRequestParam("xmldata", "");

                    if (params.getRequestParam("UseFM", "").equalsIgnoreCase("yes")) {
                        SimpleHash shRoot = params.getFMRoot();
                        SimpleHash shReq = new SimpleHash();
                        for (Object strName : params.getParameterNames()) {
                            String strValue = params.getRequestParam(strName.toString(), "");
                            shReq.put(strName.toString(), strValue);
                        }
                        String obj="";
                        String menus="";
                        if(params.getRequestParam("UseDF", "").equalsIgnoreCase("yes"))
                        {
                        	 obj = buildDataForm(params);
                        	 if(!params.getParam("ViewMode").equalsIgnoreCase("True") || "Created".equals(params.getParam("StatusId")))
                        	 {
                        		 menus = buildFormMenus(params);
                        	 }
                        	 else
                        	 {
                        		 menus = "[]";
                        	 }
                        }
                        shReq.put("data", obj);
                        shReq.put("menu",menus);
                        shRoot.put("request", shReq);
                        fmProcess(params);
                    }
                    else if (!xml.equals("")) {
                        processXML(params, xml, "xmldata");
                    }
                    else {
                        PrintWriter out = params.getPrintWriter();
                        out.println(strHtm);
                    }

                    // out.close();
                }
                catch (Exception e) {
                    showMessage(params, e);
                }
            }
        }
        catch (RuntimeException r) {
            Throwable e = r.getCause();
            if (!(e instanceof LicenseSameUserException)) {
                if (e instanceof ESException) {
                    showMessage(params,
                                ((ESException) e).getMsgCode(),
                                ((ESException) e).getMsgArgs());
                }
                else if (e instanceof Exception) {
                    showMessage(params, (Exception) e);
                }
            }
        }
        catch (Exception e) {
            showMessage(params, e);
        }
        finally {
            clsParams.close(params);
        }
    }
    
    public String buildFormMenus(clsParams params)throws Exception
    {
    	DBUtil db = null;
    	CurrentESSession.getAttributeString("language1", "AR");
    //	String folderMenu = params.getRequestParam("FolderView","");
    	String folderMenu= params.getParam("FolderView").replace("${se.language1}", CurrentESSession.getPreferedUserLanguage());
    	String rolekey = CurrentESSession.getAttributeString("ctsDepartmentID","");
    	
//    	if(folderMenu.contains("OUTGOING")){
//    		folderMenu="CSFOLDER_OUTGOING_AR";
//    		
//    	}else if(folderMenu.contains("INTERNAL")){
//    		
//    		folderMenu="CSFOLDER_INTERNAL_AR";
//    	}
    	JSONArray arr = null;
    	ResultSet res = null;
    	try
    	{
    		 db    = new DBUtil("dPortal");
    		 String sql = "select * from CSMENU where parentmenu = '"+folderMenu+"' order by rank asc";
//    		 String sql = "select * from CSMENU where parentmenu = '"+folderMenu+"' and dkey in (select menukey from csrolemenus where rolekey ="+rolekey;
    		 res = db.execQuery(sql);
    		  arr = new JSONArray(); 
    		 JSONObject ob = null;
    		 while(res.next())
    		 {
    			 ob = new JSONObject();
    			 ob.put("Function", res.getString("ACTION"));
    			 ob.put("FunctionType","Javascript");
    			 ob.put("Id", res.getString("DKEY"));
    			 ob.put("Image", res.getString("ICON"));
    			 ob.put("ParentId", "0");
    			 ob.put("Name", res.getString("CAPTION"));
    			 ob.put("Text", clsStaticData.transKeyWord(res.getString("TITLE"), CurrentESSession.getAttributeString("language1", "AR")));
    			 arr.put(ob);
    		 }
    		 if(isTemplate)
    		 {
    			 ob = new JSONObject();
    			 ob.put("Function", "generateLetter()");
    			 ob.put("FunctionType","Javascript");
    			 ob.put("Id", "999");
    			 ob.put("Image", "Insert.svg");
    			 ob.put("ParentId", "0");
    			 ob.put("Name", "CTS-GENERATELETTERINTERNAL");
    			 ob.put("Text", clsStaticData.transKeyWord("CTS-GENERATELETTERINTERNAL", CurrentESSession.getAttributeString("language1", "AR")));
    			 arr.put(ob);
    		 }
    		 
    	}
    	finally
    	{
    		DBUtil.close(db);
    		DBUtil.closeRS(res);
    		
    	}
    	
    	return arr.toString();
    }
    public String buildDataForm(clsParams params) throws Exception
    {
    	String DBName = params.getParam("DBName");
    	if(DBName == null || DBName.isEmpty())
    	{
    		DBName = "CTS";
    	}
     	 TableDesc tdesc                 = new TableDesc(DBName,params.getParam("FolderView").replace("${se.language1}", CurrentESSession.getPreferedUserLanguage()));
    	 Collection<String> allFieldOrdered            = tdesc.getAllFieldsCollection();
    	 
    	DBUtil  db    		= new DBUtil(DBName);
    	ResultSet res 		= null;
    	JSONObject mainObj  = new JSONObject();
    	JSONArray arr  		= null;
    	JSONObject obj 		= null;
    	String dbTable 		= null;
    	JSONArray array     = new JSONArray();
    	String columnName 	= "";
    	String control		= "";
    	String mandatory    = "";
    	String order		= "";
    	String formType		= "";
    	String update		= "";
    	try
    	{
    		StringBuffer sb = new StringBuffer();
    		sb.append("SELECT ");
    		
    		int cp = 0;
    		
    		Iterator<String> iterator = allFieldOrdered.iterator();
    		  while (iterator.hasNext()) 
    		  {
    			  String ColumName = iterator.next();
    			  if(tdesc.isUpdatable(ColumName))
    			  {
    				  String [] keys = tdesc.getFieldAttributes(ColumName).split(" ");
        			  HashMap<String , String> values = new HashMap<String, String>();
        			  for(int j = 0 ; j < keys.length;j++)
        			  {
        				  if(keys[j].contains("control"))
        				  {
        					  values.put("control", keys[j].substring(8, keys[j].length()));
        				  }
        				  else
        				  {
        					  if(keys[j].contains("="))
            				  {
            					  String[] split = keys[j].split("=");
            					  values.put(split[0], split[1]);
            				  }
        				  }
        				 
        			  }
        			columnName 	= ColumName;
        			String description = values.get("desc")!=null?values.get("desc"):"";
          			control     = values.get("control");
          			mandatory   = "unchecked".equals(values.get("mandatory").replace("\"", ""))?"0":"1";
          			order     	= values.get("order");
          			formType    = values.get("formType").replaceAll("\"", "");
          			update     	= "true";
      			 	arr 		= new JSONArray();
      			 	obj  		= new JSONObject();
      			 	
      			 	if(cp == 0)
    				{
    					sb.append(" ").append(columnName);
    				}
    				else
    				{
    					sb.append(" , ").append(columnName);
    				}
      			 	if(!"".equals(description))
      			 	{
      			 		obj.put("name", clsStaticData.transKeyWord(description.replaceAll("\"", ""), CurrentESSession.getAttributeString("language1", "AR")));	
      			 	}
      			 	else
      			 	{
      			 		obj.put("name", clsStaticData.transKeyWord(columnName, CurrentESSession.getAttributeString("language1", "AR")));
      			 	}
      			 	
    				obj.put("readOnly", "false");
    				obj.put("isMand", mandatory.replaceAll("\"", ""));
    				obj.put("order", order);
    				obj.put("formType", formType);
    				obj.put("update", update);
    				obj.put("columnname", columnName);
    				
    				if(control == null) control = "";
    				prepareControlFormObj(obj,control,params);
        			
    				mainObj.put(columnName,obj);
    				array.put(cp,obj);
        			cp++;
    			  }
    			  else
    			  {
    				 continue; 
    			  }
		      }
    		String dkey = params.getRequestParam("DocumentId", "");
    		String primary = params.getRequestParam("DKEY", "");
    		if(primary != "" && primary.length()> 0)
    		{
    			dkey  = primary;
    		}
    		sb.append(" FROM ").append(tdesc.getDBTable()).append(" WHERE DKEY = "+dkey);
    		DBUtil.closeRS(res);
    		res = db.execQuery(sb.toString());
    		 ResultSetMetaData rsMetaData = res.getMetaData();
    	     int numberOfColumns = rsMetaData.getColumnCount();
    	     HashMap InternalMap = new HashMap();
    	     HashMap ExternalMap = new HashMap();
    		if(res.next())
    		{
    			for (int j = 1; j <= numberOfColumns; j++)
    	        {
    	          String fieldName = rsMetaData.getColumnName(j);
    	          if("DOCUMENT_CATEGORY_ID".equals(fieldName))
    	          { 
    	        	if(res.getString("DOCUMENT_CATEGORY_ID")!= null && res.getString("DOCUMENT_CATEGORY_ID").length()>0)  
	    	          {
    	        		isTemplate = true;
	    	          }
    	          }
    	          JSONObject newObj = (JSONObject) mainObj.get(fieldName);
    	          if("link".equals(newObj.get("ctrltype")) || "list".equals(newObj.get("ctrltype")) || "cts_prioritylist".equals(newObj.get("ctrltype")))
    	          {
    	        	  JSONObject filleddata = new JSONObject();
    	        	  newObj.put("filleddata", res.getString(fieldName));
    	        	  
    	        	  if(res.getString(fieldName) != null)
    	        	  {
    	        		  if("link".equals(newObj.get("ctrltype")))
        	        	  {
        	        		  if("autocomplete".equals(newObj.get("TemplateType")))
        	        		  {
        	        			  LinkVO theVO  	= new  LinkVO();
        	        			  theVO.setDBName(newObj.get("DBName").toString());
        	        			  theVO.setTableName(newObj.get("TableName").toString());
        	        			  theVO.setSrcFields(newObj.get("SrcFields").toString());
        	        			  theVO.setReturnField(newObj.get("ReturnField").toString());
        	        			  getTheLinkCombo(newObj,theVO,res.getString(fieldName));
        	        		  }
        	        	  }
    	        	  }
    	          }
    	          else if("cts_addressbook".equals(newObj.get("ctrltype")))
    	          {
//    	        	  JSONObject val = newObj.getJSONObject("values");
    	        	  if("true".equals(newObj.get("IsInternal")))
	    	        	  {
	    	        		  AddressBookVO theVO = new AddressBookVO();
	    	        		  theVO.setFieldName(fieldName);
	    	        		  theVO.setValue(res.getString(fieldName));
	    	        		  theVO.setMapopj(newObj);
	    	        		 if(!StringUtils.isEmpty(res.getString(fieldName)) && res.getString(fieldName)!=null &&res.getString(fieldName)!="null")
	    	        		 {
	    	        			 InternalMap.put(fieldName, theVO);
	    	        		 }
	    	        	  }
	    	        	  else if("false".equals(newObj.get("IsInternal")))
	    	        	  {
	    	        		  AddressBookVO theVO = new AddressBookVO();
	    	        		  theVO.setFieldName(fieldName);
	    	        		  theVO.setValue(res.getString(fieldName));
	    	        		  theVO.setMapopj(newObj);
	    	        		  if(!StringUtils.isEmpty(res.getString(fieldName)) && res.getString(fieldName)!=null &&res.getString(fieldName)!="null")
		    	        	  {
		    	        		 ExternalMap.put(fieldName, theVO);
		    	        	  }
	    	        	  }
    	          }
    	          else if("cts_htmlEditor".equals(newObj.get("ctrltype")))
    	          {
    	        	  JSONObject objVal = (JSONObject) newObj.get("values");
    	        	  if(!objVal.isNull("LINK_TABLE"))
    	        	  {
    	        		  getCSBody(objVal,dkey,newObj);
    	        	  }
    	        	  else
    	        	  {
    	        		  newObj.put("filleddata", res.getString(fieldName));
    	        		  mainObj.put("isContentLink", 0);
    	        	  }
    	        	  
    	          }
    	          else if("text".equals(newObj.get("ctrltype")) || "display".equals(newObj.get("ctrltype")) || "cts_date".equals(newObj.get("ctrltype")) 
    	        		  || "hidden".equals(newObj.get("ctrltype")) || "cts_filingplan".equals(newObj.get("ctrltype")))
        		  {
    	        	  newObj.put("filleddata", res.getString(fieldName));
        	  
        		  }
    	          else if("session".equals(newObj.get("ctrltype")))
    	          {
    	        	  if( res.getString(fieldName) != null  && !StringUtils.isEmpty(res.getString(fieldName)))
    	        	  {
    	        		  newObj.put("filleddata", res.getString(fieldName));
    	        	  }
    	        	  
    	          }
    	        }
    		}
    		getInternalStructure(InternalMap);
    		getExternalStructure(ExternalMap);
    		
    		
    	}
    	finally
    	{
    		DBUtil.close(db);
    		DBUtil.closeRS(res);
    	}
    	return array.toString();
    }
    
    private void fillData(JSONObject obj)
    {
    	
    }
    
    private void getCSBody(JSONObject obj,String dkey,JSONObject mainObj)
    {
    	String DBName    = "";
    	String tableName = "";
    	DBUtil db        = null;
    	ResultSet res    = null;
    	String valueKey  = "";
    	String value     = "";
    	String ukvalue   = "";
    	try
    	{
    		StringBuffer sb = new StringBuffer();
    		tableName = obj.getString("LINK_TABLE");
    		valueKey = obj.getString("VALUE");
    		DBName   = obj.getString("DBNAME");
    		ukvalue  = obj.getString("KEY");
    		db = new DBUtil(DBName);
    		sb = sb.append("SELECT * FROM ").append(tableName).append(" WHERE "+ukvalue+" = "+dkey);
    		res = db.execQuery(sb.toString());
    		while(res.next())
    		{
    			value = res.getString(valueKey);
    		}
    		mainObj.put("isContentLink", 1);
    		mainObj.put("filleddata",value);
  	  }
    	catch(Exception e)
    	{
    		e.printStackTrace();
    	}
    	finally
    	{
    		DBUtil.closeRS(res);
    		DBUtil.close(db);
    	}
    }
    
    public static void getInternalStructure(HashMap map) throws Exception
    {
    	if(map.size() ==0)
    		return;
    	StringBuffer keyBuffer = new StringBuffer();
    	keyBuffer.append("SELECT DKEY AS KEY , DESCRIPTION_AR AS VALUE FROM CSROLE WHERE DKEY IN ");
    	keyBuffer.append("(");
    	DBUtil dbUtil = null;
    	ResultSet res = null;
    	int cp = 0;
    	for ( Object key : map.keySet())
    	{
    	
    		AddressBookVO theVO = (AddressBookVO) map.get(key);
    		if(cp == 0)
    		{
    			keyBuffer.append(theVO.getValue());
    		}
    		else
    		{
    			keyBuffer.append(",").append(theVO.getValue());
    		}
    		cp++;
    	}
    	keyBuffer.append(")");
    	try
    	{
    		dbUtil = new DBUtil("dPortal");
    		res = dbUtil.execQuery(keyBuffer.toString());
    		JSONObject object = new JSONObject();
    		while(res.next())
    		{
    			String key  = res.getString("KEY");
    			object.put(key, res.getString("VALUE"));
    		}
    		
    		for ( Object a : map.keySet())
	    	{
				AddressBookVO theVO = (AddressBookVO) map.get(a);
				JSONArray arra = new JSONArray();
				JSONObject ob1 = null;
				if(theVO.getValue().contains(","))
				{
					String[] key = theVO.getValue().split(",");
					
					for(int i = 0 ;i < key.length;i++)
					{
						 ob1 = new JSONObject();
						ob1.put("KEY", key[i]);
						ob1.put("VALUE", object.get(key[i]));
						arra.put(ob1);
					}
					theVO.getMapopj().put("filleddata", arra);
				}
				else
				{
					 ob1 = new JSONObject();
					ob1.put("KEY", theVO.getValue());
					ob1.put("VALUE", object.get(theVO.getValue()));
					arra.put(ob1);
					theVO.getMapopj().put("filleddata", arra);
				}
				
	    	}
    		
    	}
    	finally
    	{
    		DBUtil.close(dbUtil);
    		DBUtil.closeRS(res);
    	}
    	
    	
    }
    
    public static void getExternalStructure(HashMap map)throws Exception
    {
    	if(map.size() ==0)
    		return;
    	StringBuffer keyBuffer = new StringBuffer();
    	keyBuffer.append("SELECT DKEY AS KEY , ORG_NAME_AR AS VALUE FROM CTS_EXT_ORGANIZATION WHERE DKEY IN ");
    	keyBuffer.append("(");
    	DBUtil dbUtil = null;
    	ResultSet res = null;
    	int cp = 0;
    	for ( Object key : map.keySet())
    	{
    		AddressBookVO theVO = (AddressBookVO) map.get(key);
    		if(cp == 0)
    		{
    			keyBuffer.append(theVO.getValue());
    		}
    		else
    		{
    			keyBuffer.append(",").append(theVO.getValue());
    		}
    		cp++;
    	}
    	keyBuffer.append(")");
    	try
    	{
    		dbUtil = new DBUtil("CTS");
    		res = dbUtil.execQuery(keyBuffer.toString());
    		JSONObject object = new JSONObject();
    		while(res.next())
    		{
    			String key  = res.getString("KEY");
    			object.put(key, res.getString("VALUE"));
    		}
    		
    		for ( Object a : map.keySet())
	    	{
				AddressBookVO theVO = (AddressBookVO) map.get(a);
				JSONArray arra = new JSONArray();
				JSONObject ob1 = null;
				if(theVO.getValue().contains(","))
				{
					String[] key = theVO.getValue().split(",");
					
					for(int i = 0 ;i < key.length;i++)
					{
						 ob1 = new JSONObject();
						ob1.put("KEY", key[i]);
						ob1.put("VALUE", object.get(key[i]));
						arra.put(ob1);
					}
					theVO.getMapopj().put("filleddata", arra);
				}
				else
				{
					 ob1 = new JSONObject();
					ob1.put("KEY", theVO.getValue());
					ob1.put("VALUE", object.get(theVO.getValue()));
					arra.put(ob1);
					theVO.getMapopj().put("filleddata", arra);
				}
				
	    	}
    		
    	}
    	finally
    	{
    		DBUtil.close(dbUtil);
    		DBUtil.closeRS(res);
    	}	
    	
    }
    
    public static void prepareControlFormObj(JSONObject obj , String strctrl, clsParams params) throws Exception
    {
    	strctrl = strctrl.replace("\"", "");
		if(strctrl.contains("readonly"))
		{
			String rdO 		= strctrl.substring(strctrl.indexOf("readonly"));
			String[] lrdO 	= null;
				
			if(rdO.indexOf(";")!= -1)
			{
				lrdO = rdO.substring(rdO.indexOf("readonly"),rdO.indexOf(";")).split(":");
			}
			else
			{
				lrdO = rdO.split(":");
			}
			if(lrdO[1].contains("="))
			{
				if("mode".equalsIgnoreCase(lrdO[1].split("=")[0]))
				{
					if("All".equalsIgnoreCase(lrdO[1].split("=")[1]))
					{
						obj.put("readOnly", "true");
					}
				}
				else if("js".equals(lrdO[1].split("=")[0]))
				{
					
				}
			}
			
		}
		
		if(params != null && params.getParam("ViewMode").equalsIgnoreCase("yes")) obj.put("readOnly", "true");
		
		if(strctrl.contains("link"))
		{
			String [] ctrlParam;
			obj.put("ctrltype", "link");
//			obj.put("ctrltype", "Combo");
			
			strctrl			=	strctrl.substring(5,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				if(link[k].indexOf(":")!=-1)
				{
				 ctrlParam = link[k].split(":");
				}
				else
				{
					ctrlParam  = link[k].split("=", 2);
				}
				
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("TableName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setTableName(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("ORDERBY".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setOrderBy(ctrlParam[1]);
				}
				else if("SrcFields".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setSrcFields(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}	
				else if("ReturnField".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setReturnField(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("TemplateType".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("TemplateType", ctrlParam[1]);
				}
				else if("Default".equalsIgnoreCase(ctrlParam[0]))
				{
					getTheLinkCombo(obj,theVO,ctrlParam[1]);
					obj.put("Default", ctrlParam[1]);
				}
				else if("SearchFilter".equalsIgnoreCase(ctrlParam[0]))
				{
					//SearchFilter=javascript.ControlLink.getFilterCriterion('DKEY', 'IN', 'PRIORITY');
					String filter 		= ctrlParam[1];
					if(filter.contains("getFilterCriterion"))
					{
						String linkField 	= "";
						String operator 	= "";
						String mainField 	= "";
						
						filter = filter.substring(filter.indexOf("(") + 1);
						filter = filter.substring(0, filter.indexOf(")"));
						
						String[] filterArray 	= filter.split(",");
						JSONObject map 			= new JSONObject();
						
						for (int i = 0; i < filterArray.length; i++) 
						{
							if(i == 0)
							{
								linkField = filterArray[i].replace("'","");
								map.put("linkField", linkField.replace(" ",""));
							}
							else if(i == 1)
							{
								operator = filterArray[i].replace("'","");
								map.put("operator", operator.replace(" ",""));
							}						
							else if(i == 2)
							{
								mainField = filterArray[i].replace("'","");
								map.put("mainField", mainField.replace(" ",""));
							}
						}
						obj.put("filterOption", map);
					}
					else
					{
						 boolean found = true;
						 int intStart = 0;
						  while (found) {
							  int p1 = filter.indexOf("${se.", intStart);
							  int p2 = filter.indexOf("}", p1);
							  if ((p1 > -1) && (p2 > p1)) {
					                String strArg = filter.substring(p1 + 5, p2);
					                String strDef = "";
				                        String strValue = CurrentESSession.getAttributeString(strArg,"");
				                        filter = filter.substring(0, p1) + strValue + filter.substring(p2 + 1);
					                intStart = p1 + 2;
					            }
					            else {
					                found = false;
					            }
						  }
						filter  = filter.replaceAll("@", " ");
						obj.put("filterQuery", filter);
					}
				
				}
			}
			
			if(!obj.get("TemplateType").equals("autocomplete"))
			{
				getTheLinkCombo(obj,theVO,"");
			}
		}
		else if(strctrl.contains("list") && !strctrl.contains("cts_prioritylist"))
		{
			obj.put("ctrltype", "list");
			strctrl			=	strctrl.substring(5,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				String [] ctrlParam = link[k].split("=");
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]); 
				}	
				else if("ListName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setListName(ctrlParam[1]);
				}
				else if("Default".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("Default", ctrlParam[1]);
				}
				
			}
			getTheListCombo(obj,theVO);
		}
		else if(strctrl.contains("cts_prioritylist"))
		{
			obj.put("ctrltype", "cts_prioritylist");
			strctrl			= strctrl.substring(17,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				String [] ctrlParam = link[k].split("=");
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]); 
				}	
				else if("TableName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setTableName(ctrlParam[1]);
				}
				else if("ValueField".equals(ctrlParam[0]))
				{
					theVO.setValueField(ctrlParam[1]);
				}
				else if("DisplayField".equals(ctrlParam[0]))
				{
					theVO.setDisplayField(ctrlParam[1]);
				}
				else if("FieldToCalculateDateFrom".equals(ctrlParam[0]))
				{
					theVO.setFieldToCalculateDateFrom(ctrlParam[1]);
				}
				else if("DateFieldToAdjust".equals(ctrlParam[0]))
				{
					theVO.setDateFieldToAdjust(ctrlParam[1]);
				}
				else if("HijriDateFieldToAdjust".equals(ctrlParam[0]))
				{
					theVO.setHijriDateFieldToAdjust(ctrlParam[1]);
				}
				else if("Default".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("Default", ctrlParam[1]);
				}
				
			}
			getPriorityList(obj,theVO);
			
		}
		else if(strctrl.contains("cts_addressbook"))
		{
			obj.put("ctrltype", "cts_addressbook");
			strctrl			= strctrl.substring(16,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
				if("IsInternal".equals(ctrlParam[0]))
				{
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("DefaultDepartment".equals(ctrlParam[0]))
				{
					if("true".equals(ctrlParam[1]))
					{
						HashMap InternalMap = new HashMap();
						String defaultDep 	= CurrentESSession.getAttributeString("ctsUserDefaultDepartment", "");
						AddressBookVO theVO = new AddressBookVO();
						theVO.setFieldName(obj.get("name")+"");
						theVO.setValue(defaultDep);
						theVO.setMapopj(obj);
	   	        		if(!StringUtils.isEmpty(defaultDep) && defaultDep!=null && defaultDep!="null")
	   	        		{
	   	        			 InternalMap.put(obj.get("name")+"", theVO);
	   	        			 getInternalStructure(InternalMap);
	   	        		}
					}
				}
				else if("ShowContacts".equals(ctrlParam[0]))
				{
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("cts_date"))
		{
			obj.put("ctrltype", "cts_date");
			strctrl			= strctrl.substring(9,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				if(ctrlParam.length == 2)
				{
					map.put(ctrlParam[0], ctrlParam[1]);
				}
				else
				{
					map.put(ctrlParam[0], "");
				}
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("cts_htmlEditor"))
		{
			obj.put("ctrltype", "cts_htmlEditor");
			strctrl			= strctrl.substring(15,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("display:"))
		{
			obj.put("ctrltype", "display");
			strctrl			= strctrl.substring(8,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
			}
			obj.put("values", map);
		}
		else if(strctrl.length() == 0 && "ES_Hidden".equals(obj.getString("formType")))
		{
			obj.put("ctrltype", "hidden");
		}
		else if(strctrl.contains("cts_filingplan"))
		{
			obj.put("ctrltype", "cts_filingplan");
		}
		else if(strctrl.contains("session:"))
		{
			obj.put("ctrltype", "session");
			String [] session = strctrl.split(":");
			obj.put("filleddata", CurrentESSession.getAttributeString(session[1], ""));
		}
		else
		{
			obj.put("ctrltype", "text");
		}
    	
    }
    
    public static void prepareControlFormObjforLetter(JSONObject obj , String strctrl, clsParams params) throws Exception
    {
    	strctrl = strctrl.replace("\"", "");
		if(strctrl.contains("readonly"))
		{
			String rdO 		= strctrl.substring(strctrl.indexOf("readonly"));
			String[] lrdO 	= null;
				
			if(rdO.indexOf(";")!= -1)
			{
				lrdO = rdO.substring(rdO.indexOf("readonly"),rdO.indexOf(";")).split(":");
			}
			else
			{
				lrdO = rdO.split(":");
			}
			if(lrdO[1].contains("="))
			{
				if("mode".equalsIgnoreCase(lrdO[1].split("=")[0]))
				{
					if("All".equalsIgnoreCase(lrdO[1].split("=")[1]))
					{
						obj.put("readOnly", "true");
					}
				}
				else if("js".equals(lrdO[1].split("=")[0]))
				{
					
				}
			}
			
		}
		
		if(params != null && params.getParam("ViewMode").equalsIgnoreCase("yes")) obj.put("readOnly", "true");
		
		if(strctrl.contains("link"))
		{
			String [] ctrlParam;
			obj.put("ctrltype", "link");
//			obj.put("ctrltype", "Combo");
			
			strctrl			=	strctrl.substring(5,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				if(link[k].indexOf(":")!=-1)
				{
				 ctrlParam = link[k].split(":");
				}
				else
				{
					ctrlParam  = link[k].split("=", 2);
				}
				
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("TableName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setTableName(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("ORDERBY".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setOrderBy(ctrlParam[1]);
				}
				else if("SrcFields".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setSrcFields(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}	
				else if("ReturnField".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setReturnField(ctrlParam[1]);
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("TemplateType".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("TemplateType", ctrlParam[1]);
				}
				else if("Default".equalsIgnoreCase(ctrlParam[0]))
				{
					getTheLinkCombo(obj,theVO,ctrlParam[1]);
					obj.put("Default", ctrlParam[1]);
				}
				else if("SearchFilter".equalsIgnoreCase(ctrlParam[0]))
				{
					//SearchFilter=javascript.ControlLink.getFilterCriterion('DKEY', 'IN', 'PRIORITY');
					String filter 		= ctrlParam[1];
					if(filter.contains("getFilterCriterion"))
					{
						String linkField 	= "";
						String operator 	= "";
						String mainField 	= "";
						
						filter = filter.substring(filter.indexOf("(") + 1);
						filter = filter.substring(0, filter.indexOf(")"));
						
						String[] filterArray 	= filter.split(",");
						JSONObject map 			= new JSONObject();
						
						for (int i = 0; i < filterArray.length; i++) 
						{
							if(i == 0)
							{
								linkField = filterArray[i].replace("'","");
								map.put("linkField", linkField.replace(" ",""));
							}
							else if(i == 1)
							{
								operator = filterArray[i].replace("'","");
								map.put("operator", operator.replace(" ",""));
							}						
							else if(i == 2)
							{
								mainField = filterArray[i].replace("'","");
								map.put("mainField", mainField.replace(" ",""));
							}
						}
						obj.put("filterOption", map);
					}
					else
					{
						 boolean found = true;
						 int intStart = 0;
						  while (found) {
							  int p1 = filter.indexOf("${se.", intStart);
							  int p2 = filter.indexOf("}", p1);
							  if ((p1 > -1) && (p2 > p1)) {
					                String strArg = filter.substring(p1 + 5, p2);
					                String strDef = "";
				                        String strValue = CurrentESSession.getAttributeString(strArg,"");
				                        filter = filter.substring(0, p1) + strValue + filter.substring(p2 + 1);
					                intStart = p1 + 2;
					            }
					            else {
					                found = false;
					            }
						  }
						filter  = filter.replaceAll("@", " ");
						obj.put("filterQuery", filter);
					}
				
				}
			}
			
			if(!obj.get("TemplateType").equals("autocomplete"))
			{
				getTheLinkComboforLetter(obj,theVO,"");
			}
		}
		else if(strctrl.contains("list") && !strctrl.contains("cts_prioritylist"))
		{
			obj.put("ctrltype", "list");
			strctrl			=	strctrl.substring(5,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				String [] ctrlParam = link[k].split("=");
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]); 
				}	
				else if("ListName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setListName(ctrlParam[1]);
				}
				else if("Default".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("Default", ctrlParam[1]);
				}
				
			}
			getTheListCombo(obj,theVO);
		}
		else if(strctrl.contains("cts_prioritylist"))
		{
			obj.put("ctrltype", "cts_prioritylist");
			strctrl			= strctrl.substring(17,strctrl.length());
			String [] link 	= strctrl.split(";");
			LinkVO theVO  	= new  LinkVO();
			
			for(int k=0; k< link.length ;k++)
			{
				String [] ctrlParam = link[k].split("=");
				if("DBName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setDBName(ctrlParam[1]); 
				}	
				else if("TableName".equalsIgnoreCase(ctrlParam[0]))
				{
					theVO.setTableName(ctrlParam[1]);
				}
				else if("ValueField".equals(ctrlParam[0]))
				{
					theVO.setValueField(ctrlParam[1]);
				}
				else if("DisplayField".equals(ctrlParam[0]))
				{
					theVO.setDisplayField(ctrlParam[1]);
				}
				else if("FieldToCalculateDateFrom".equals(ctrlParam[0]))
				{
					theVO.setFieldToCalculateDateFrom(ctrlParam[1]);
				}
				else if("DateFieldToAdjust".equals(ctrlParam[0]))
				{
					theVO.setDateFieldToAdjust(ctrlParam[1]);
				}
				else if("HijriDateFieldToAdjust".equals(ctrlParam[0]))
				{
					theVO.setHijriDateFieldToAdjust(ctrlParam[1]);
				}
				else if("Default".equalsIgnoreCase(ctrlParam[0]))
				{
					obj.put("Default", ctrlParam[1]);
				}
				
			}
			getPriorityList(obj,theVO);
			
		}
		else if(strctrl.contains("cts_addressbook"))
		{
			obj.put("ctrltype", "cts_addressbook");
			strctrl			= strctrl.substring(16,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
				if("IsInternal".equals(ctrlParam[0]))
				{
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
				else if("DefaultDepartment".equals(ctrlParam[0]))
				{
					if("true".equals(ctrlParam[1]))
					{
						HashMap InternalMap = new HashMap();
						String defaultDep 	= CurrentESSession.getAttributeString("ctsUserDefaultDepartment", "");
						AddressBookVO theVO = new AddressBookVO();
						theVO.setFieldName(obj.get("name")+"");
						theVO.setValue(defaultDep);
						theVO.setMapopj(obj);
	   	        		if(!StringUtils.isEmpty(defaultDep) && defaultDep!=null && defaultDep!="null")
	   	        		{
	   	        			 InternalMap.put(obj.get("name")+"", theVO);
	   	        			 getInternalStructure(InternalMap);
	   	        		}
					}
				}
				else if("ShowContacts".equals(ctrlParam[0]))
				{
					obj.put(ctrlParam[0], ctrlParam[1]);
				}
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("cts_date"))
		{
			obj.put("ctrltype", "cts_date");
			strctrl			= strctrl.substring(9,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				if(ctrlParam.length == 2)
				{
					map.put(ctrlParam[0], ctrlParam[1]);
				}
				else
				{
					map.put(ctrlParam[0], "");
				}
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("cts_htmlEditor"))
		{
			obj.put("ctrltype", "cts_htmlEditor");
			strctrl			= strctrl.substring(15,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
			}
			obj.put("values", map);
		}
		else  if(strctrl.contains("display:"))
		{
			obj.put("ctrltype", "display");
			strctrl			= strctrl.substring(8,strctrl.length());
			String [] param = strctrl.split(";");
			JSONObject map 	= new JSONObject();
			
			for(int k=0; k< param.length ;k++)
			{
				String [] ctrlParam = param[k].split("=");
				map.put(ctrlParam[0], ctrlParam[1]);
			}
			obj.put("values", map);
		}
		else if(strctrl.length() == 0 && "ES_Hidden".equals(obj.getString("formType")))
		{
			obj.put("ctrltype", "hidden");
		}
		else if(strctrl.contains("cts_filingplan"))
		{
			obj.put("ctrltype", "cts_filingplan");
		}
		else if(strctrl.contains("session:"))
		{
			obj.put("ctrltype", "session");
			String [] session = strctrl.split(":");
			obj.put("filleddata", CurrentESSession.getAttributeString(session[1], ""));
		}
		else
		{
			obj.put("ctrltype", "text");
		}
    	
    }
    
    private static void getTheListCombo(JSONObject arr , LinkVO theVO) throws Exception
    {
    		ESList list =  clsStaticData.getList(theVO.getDBName(), theVO.getListName());
    		LinkedHashMap map =  list.getItems();
    		JSONObject obj = new JSONObject();
    		for ( Object key : map.keySet())
        	{ 
    			String value = list.get((String) key).getValue();
    			String label = clsStaticData.transKeyWord(list.get((String) key).getLabel().toString(), CurrentESSession.getAttributeString("language1", "AR"));
    			obj.put(value, label);
        	}
    		arr.put("values", obj);
    }
    
    
    private static void getPriorityList(JSONObject arr , LinkVO theVO) throws Exception
    {
    	DBUtil db     = null;
    	ResultSet res = null;
    	try
    	{
    	    db = new DBUtil(theVO.getDBName());
    		StringBuffer sb = new StringBuffer();
    		JSONObject map = new JSONObject();
    		TableDesc desc = new TableDesc(theVO.getDBName(), theVO.getTableName());
    	    String tableName = desc.getDBTable();
    		sb.append("SELECT ").append(theVO.getValueField()).append(","+theVO.getDisplayField()).append(" ,"+theVO.getFieldToCalculateDateFrom()).append(" from").append(" "+tableName);
    		res = db.execQuery(sb.toString());
    		while(res.next())
    		{
    			map.put(res.getString(theVO.getValueField()), res.getString(theVO.getDisplayField()));
    		}
    		
    		arr.put("values", map);
    		arr.put("DateFieldToAdjust", theVO.getDateFieldToAdjust());
    		arr.put("HijriDateFieldToAdjust", theVO.getHijriDateFieldToAdjust());
    	}
    	finally
    	{
    		
    		DBUtil.close(db);
    		DBUtil.closeRS(res);
    	}
    }
    
    private static void getTheLinkCombo(JSONObject arr , LinkVO theVO,String filter) throws Exception
    {
    	DBUtil db     = null;
    	ResultSet res = null;
    	try
    	{
    	    db = new DBUtil(theVO.getDBName());
    	  
    	    String tableName=theVO.getTableName();
    	    
    	    TableDesc desc = new TableDesc(theVO.getDBName(), theVO.getTableName());
    	    tableName = desc.getDBTable();
    		StringBuffer sb = new StringBuffer();
    		LinkedHashMap map = new LinkedHashMap();
    		sb.append("SELECT ").append(theVO.getReturnField()).append(","+theVO.getSrcFields());
    		sb.append(" from").append(" "+tableName);
    		
    		if(!filter.equals(""))
    			sb.append(" where ").append(" "+theVO.getReturnField() +" = '" + filter + "'");
    		
    		
    		if(theVO.getOrderBy()!=null)
    		{
    			sb.append(" ORDER BY ");
    			sb.append(theVO.getOrderBy().replaceAll("-", " "));
    		}
    		res = db.execQuery(sb.toString());
    		int  cp = 0 ;
    		while(res.next())
    		{
    			JSONObject obje = new JSONObject();
    			obje.put(res.getString(theVO.getReturnField()), res.getString(theVO.getSrcFields()));
    			map.put(cp, obje);
    			cp++;
    		}
    		
    		arr.put("values", map);
    	}
    	finally
    	{
    		
    		DBUtil.close(db);
    		DBUtil.closeRS(res);
    	}
    }

    /**
     * Clean up resources.
     */
    public void destroy() {
        super.destroy();
    }
    private static void getTheLinkComboforLetter(JSONObject arr , LinkVO theVO,String filter) throws Exception
    {
    	DBUtil db     = null;
    	ResultSet res = null;
    	try
    	{
    	    db = new DBUtil(theVO.getDBName());
    	  
    	    String tableName=theVO.getTableName();
    	    JSONObject map = new JSONObject();
    	    TableDesc desc = new TableDesc(theVO.getDBName(), theVO.getTableName());
    	    tableName = desc.getDBTable();
    		StringBuffer sb = new StringBuffer();
    		//LinkedHashMap map = new LinkedHashMap();
    		String SrcFields = theVO.getSrcFields();
    		if(SrcFields.contains("${se.ctsUserLanguageForm}")) {
    			SrcFields = SrcFields.replace("${se.ctsUserLanguageForm}", CurrentESSession.getAttributeString("ctsUserLanguageForm", ""));
    		}
    		if(SrcFields.contains("${se.ctsUserLanguage}")) {
    			SrcFields = SrcFields.replace("${se.ctsUserLanguage}", CurrentESSession.getAttributeString("ctsUserLanguage", ""));
    		}
    		
    		sb.append("SELECT ").append(theVO.getReturnField()).append(","+SrcFields);
    		sb.append(" from").append(" "+tableName);
    		
    		if(!filter.equals(""))
    			sb.append(" where ").append(" "+theVO.getReturnField() +" = '" + filter + "'");
    		
    		
    		if(theVO.getOrderBy()!=null)
    		{
    			sb.append(" ORDER BY ");
    			sb.append(theVO.getOrderBy().replaceAll("-", " "));
    		}
    		res = db.execQuery(sb.toString());
    		int  cp = 0 ;
    		while(res.next())
    		{
    			JSONObject obje = new JSONObject();
    			map.put(res.getString(theVO.getReturnField()), res.getString(SrcFields));
    			//map.put(cp, obje);
    			cp++;
    		}
    		
    		arr.put("values", map);
    	}
    	finally
    	{
    		
    		DBUtil.close(db);
    		DBUtil.closeRS(res);
    	}
    }
}
