package es.srv;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONException;
import org.json.JSONObject;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.db.TableDesc;
import es.cls.core.session.CurrentESSession;
import es.cls.dms.baseclass.DMSConnectorActions;
import es.cls.dms.baseclass.DmsContentTypeManager;
import es.cls.dms.constants.DmsStaticData;
import es.cls.dms.coreext.definitions.DMSModifyFcts;
import es.cls.dms.coreext.definitions.ObjectList;
import es.cls.dms.coreext.definitions.ObjectsFactory;
import es.cls.dms.dbo.DMSObject;
import es.cls.dms.dbo.DmsContentTypeObject;
import es.cls.dms.dbo.DmsNodeContentTypeDbObject;
import es.cls.dms.dbo.HdsDataListDbObject;
import es.cls.dms.exception.DMSException;
import es.cls.dms.exception.DMS_ERROR;
import es.cls.hds.hdsTools;
import es.cls.prf.prfProfileAPI;
import es.srv.core.ESServlet;

public class ESDMSService extends ESServlet {
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	// DBUtil dbUtil;
    /**
     * Variables et Mentions obligatoires pour la gestion des versions EverSuite
     */
    public final static java.lang.String SAIF_csRevision = "$Revision: 1.4 $";
    
    public final static java.lang.String SAIF_csDate     = "$Date: 2017/12/21 12:41:09 $";
    
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;
		ConcurrentHashMap<String, DmsContentTypeObject> contentTypeMap = new ConcurrentHashMap<String, DmsContentTypeObject>();
		ConcurrentHashMap<String, TableDesc> tableMap = new ConcurrentHashMap<String, TableDesc>();
		DmsContentTypeObject contentTypeObject = null;
		ObjectsFactory<DmsNodeContentTypeDbObject> nodeCttypeFactory = null;
		ObjectList<DmsNodeContentTypeDbObject> nodeCttypeList = null;
		ArrayList<DBUtil.Field> whereFieldList = new ArrayList<DBUtil.Field>();
		ArrayList<DBUtil.Field> fieldsList = new ArrayList<DBUtil.Field>();
		DmsNodeContentTypeDbObject nodeCttypeObj = null;
		
		if(request.getParameter("isRedirected") == null && !request.getParameterMap().isEmpty())
		{
			for(java.util.Map.Entry<String, String[]> entry: request.getParameterMap().entrySet())
			{
				request.getSession().setAttribute(entry.getKey(), entry.getValue()[0]);
			}
			response.sendRedirect("ESDMSService?isRedirected=true");
			
		}
		else
		{
			String uri = request.getScheme() + "://" +
		             request.getServerName() + 
		             ("http".equals(request.getScheme()) && request.getServerPort() == 80 || "https".equals(request.getScheme()) && request.getServerPort() == 443 ? "" : ":" + request.getServerPort() ) +
		             request.getRequestURI() +
		            (request.getQueryString() != null ? "?" + request.getQueryString() : "");		
			
			String url = "DMSC?s_cmd=workspacefilter&ShowPage=dummy&Template=apps/dms/templates/Properties/ViewRecordWorkSpace.html&DBName=DMS&UseFM=yes&"
					+ "TableName={0}&"
					+ "choosenContent={1}&"
					+ "DocumentTitleLabel=undefined&"
					+ "icon=undefined&"
					+ "DocumentInfosLabel={2}&"
					+ "CreatedBy={3}&"
					+ "CreatedOn={4}&"
					+ "LastModifiedOn={5}&"
					+ "CheckedOutLabel=undefined&"
					+ "NODEID={6}&"
					+ "hdsListRecord={7}&"
					+ "fileRef=&"
					+ "Code={8}&"
					+ "fromMilitary={9}&"
					+ "ContextParams=R.DisplayToolbar=false;DisplayToolbar=false";
			
			String orgId = request.getSession().getAttribute("ORGANIZATION_ID").toString();
			String category = "LOANS";
			String nodeId = StringUtils.EMPTY;
			String contentTypeId = StringUtils.EMPTY;
			String tableName = StringUtils.EMPTY;
			TableDesc tableDesc = null;
			
			//parameters
			String cardNum = StringUtils.EMPTY;
			String appNum = StringUtils.EMPTY;
			String appNumView = StringUtils.EMPTY;
			String seqNum = StringUtils.EMPTY;
			String requestType = StringUtils.EMPTY;
			String fullName =  StringUtils.EMPTY;
			try {			
				new  DMSConnectorActions().prepareSession(orgId);
				CurrentESSession.setAttribute("language1", CurrentESSession.getAttributeString("language","AR"));
				params = new clsParams(request, response, getServletContext());
				if (params.checkTemplate() && params.initParams() && params.checkParams()) {
					params.getParameterNames();
					
					String redirectUrl = StringUtils.EMPTY;

					if (category != null && !category.isEmpty()) {
						contentTypeMap = DmsStaticData.getInstance().getDmsContentTypeProfileCodeMap();
						tableMap = DmsStaticData.getInstance().getDmsTablesMap();
						if (contentTypeMap != null && !contentTypeMap.isEmpty()
								&& contentTypeMap.containsKey(category)) {
							contentTypeObject = contentTypeMap.get(category);
							if (DmsContentTypeManager.CONTENT_OBJECT_TYPE.RECORD
									.equalsIgnoreCase(contentTypeObject.getType())) {
								nodeCttypeFactory = new ObjectsFactory<DmsNodeContentTypeDbObject>(
										DmsNodeContentTypeDbObject.class, DmsNodeContentTypeDbObject.getDMSDBName(),
										DmsNodeContentTypeDbObject.TABLE.TABLE_NAME);
								whereFieldList.add(new DBUtil.Field(DmsNodeContentTypeDbObject.TABLE.CONTENTTYPE_ID,
										contentTypeObject.getID(), java.sql.Types.INTEGER));
								fieldsList.add(new DBUtil.Field(DmsNodeContentTypeDbObject.TABLE.DKEY));
								fieldsList.add(new DBUtil.Field(DmsNodeContentTypeDbObject.TABLE.NODEID));
								nodeCttypeList = nodeCttypeFactory.list(fieldsList, whereFieldList, null);
								if(nodeCttypeList == null || nodeCttypeList.isEmpty() || nodeCttypeList.size() > 1)
								{
									throw new DMSException("more than one node were found");
								}
								else
								{
									nodeCttypeObj = nodeCttypeList.get(0);
									if(nodeCttypeObj.exists())
									{
										
										//redirectUrl = java.text.MessageFormat.format(url, nodeCttypeObj.getNodeid());
										//response.sendRedirect(redirectUrl);
										nodeId = nodeCttypeObj.getNodeid();
										contentTypeId = contentTypeObject.getID();
										if(tableMap.containsKey(contentTypeObject.getTableId()))
										{
											tableDesc = tableMap.get(contentTypeObject.getTableId());
											tableName =tableDesc.getTableName();
											//TODO Get parameters;
											cardNum = request.getSession().getAttribute("ID_NUM").toString();
											appNum = request.getSession().getAttribute("APPLICATION_NUM").toString();
											appNumView = request.getSession().getAttribute("APPLICATION_NUM_VIEW").toString();
											seqNum = request.getSession().getAttribute("SEQ_NUM").toString();
											requestType = request.getSession().getAttribute("REQUEST_TYPE").toString();
											requestType = requestType.replaceAll(";", "");
											String source = request.getRequestURI().substring(request.getRequestURI().lastIndexOf("/")+1);
											String fromMilitary = "0";
											if (source.equals("ESDMSService"))
											{
												fromMilitary = "0";
											}
											else if (source.equals("Military"))
											{
												fromMilitary = "1";
											}										
											DMSObject loanObj = checkExistLoanWithSeqNum(tableName, seqNum);
											if(null == loanObj)
											{
												fullName = retrieveFullName(cardNum);
												loanObj = createLoan(tableName, "LOANS", appNum, appNumView, seqNum, fullName, requestType, orgId, nodeId, uri);
											}
											HdsDataListDbObject obj = getHdsObj("LOANS", loanObj.getID(), nodeId);

											SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy");
											SimpleDateFormat internalFormat = new SimpleDateFormat("yyyyMMdd"); 
											redirectUrl = java.text.MessageFormat.format(url, 
													tableName, 
													contentTypeId, 
													obj.getAttribute(hdsTools.T_HDSDATALST.DATECREAT).toString(),
													obj.getAttribute(hdsTools.T_HDSDATALST.USERCREAT).toString(), 
													obj.getAttribute(hdsTools.T_HDSDATALST.DATECREAT).toString(),   
													obj.getAttribute(hdsTools.T_HDSDATALST.DATEMODIF).toString() ,
													nodeId,
													obj.getID(),
													loanObj.getID(),
													fromMilitary);


											
											
											response.setContentType("text/html");
											response.getWriter().write("<!DOCTYPE html><html><body><iframe style=\"height: -webkit-calc(100% - 20px);height: -moz-calc(100% - 20px);height: calc(100% - 20px);width: -webkit-calc(100% - 20px);width: -moz-calc(100% - 20px);width: calc(100% - 20px);position:absolute;\" src=\""+redirectUrl+"\"></iframe></body></html>");
											response.getWriter().flush();
											response.getWriter().close();
											
										}
									}
								}
							}
							else
							{
								throw new DMSException("the content type is not of type record");
							}
						}
						else
						{
							throw new DMSException("the content type is not of type record");
						}
					}
					

				} else {
					throw new DMSException(DMS_ERROR.CANT_UPLOAD);
				}

			} catch (DMSException cte) {

				response.setStatus(600 + cte.getStatus());
				response.getWriter().print(cte.getMessage());
				response.getWriter().flush();

			}
			/*
			 * catch (ESException es) { // response.sendRedirect(
			 * "ShowPage?Template=apps/ctsext/templates/main/error.htm&UseFM=yes&ERRORCODE="
			 * // + es.getMsgCode()); response.setStatus(599);
			 * response.getWriter().print("DMSC ERROR");
			 * response.getWriter().flush();
			 * 
			 * }
			 */
			catch (Exception e) {
				e.printStackTrace();
				response.setStatus(599); // TODO FIX
				response.getWriter().print(e.toString());
				response.getWriter().flush();
				;
			} finally {
				if (params != null) {
					params.close();
				}
			}			
		}


	}
    
    
    public static Map<String, String> parse(JSONObject json, Map<String, String> out) throws JSONException
    {
         Iterator<String> keys = json.keys();
         while (keys.hasNext())
         {
              String key = keys.next();
              String val = null;
              try
              {
                   JSONObject value = json.getJSONObject(key);
                   parse(value , out);
              }
              catch (Exception e)
              {
                   val = json.getString(key);
              }
              
              if (val != null)
              {
                   if (!out.containsKey(key))
                        out.put(key , val);
                   else
                        out.put(key , out.get(key) + " " + val);
              }
         }
         return out;
    }
    
    public static String parse(JSONObject json, String out) throws JSONException
    {
         Iterator<String> keys = json.keys();
         while (keys.hasNext())
         {
              String key = keys.next();
              String val = null;
              try
              {
                   JSONObject value = json.getJSONObject(key);
                   parse(value , out);
              }
              catch (Exception e)
              {
                   val = json.getString(key);
              }
              
              if (val != null)
              {
                   out += " " + val;
              }
         }
         return out;
    }
    
    private DMSObject checkExistLoanWithSeqNum(String tableName, String seqNum) throws Exception
    {
    	ObjectList<DMSObject> loansList = new ObjectList<DMSObject>();
    	DMSObject exist = null;
    	ObjectsFactory<DMSObject> loansFactory = new ObjectsFactory<DMSObject>(DMSObject.class, DMSObject.getDMSDBName(), tableName);
    	ArrayList<DBUtil.Field> whereField = new ArrayList<DBUtil.Field>();
    	whereField.add(new DBUtil.Field("SEQUENCE_NUMBER",seqNum, java.sql.Types.VARCHAR));
    	ArrayList<DBUtil.Field> field = new ArrayList<DBUtil.Field>();
    	field.add(new DBUtil.Field("DKEY"));    	
    	loansList = loansFactory.list(field, whereField, null);
    	//"select * from loans where sequence_number = '" + seqNum + "'";
    	if(loansList != null && !loansList.isEmpty() && loansList.size() > 0)
    	{
    		exist = loansList.get(0); 
    	}
    	return exist;
    }
    private String retrieveFullName(String idNum) throws Exception
    {
    	DMSObject loanPersonArch = null; 
    	String fullName = StringUtils.EMPTY;
    	ObjectsFactory<DMSObject> loansPersonsFactory = new ObjectsFactory<DMSObject>(DMSObject.class, DMSObject.getDMSDBName(), "LOAN_PERSONS_ARCH");
    	ArrayList<DBUtil.Field> whereField = new ArrayList<DBUtil.Field>();
    	whereField.add(new DBUtil.Field("ID_NUM",idNum ));
    	loanPersonArch = loansPersonsFactory.GetObject(whereField, null);
    	//"select * from loans where sequence_number = '" + seqNum + "'";
    	if(loanPersonArch != null && loanPersonArch.exists())
    	{
    		fullName = loanPersonArch.getAttribute("FULL_NAME").toString(); 
    	}
    	return fullName;
    }     
    
	private DMSObject createLoan(String tableName, String profileCode, String appNum, String appNumView, String seqNum,
			String fullName, String requestType, String orgId, String nodeId, String uri) throws Exception {
		
		
		ArrayList<ArrayList<String>> arrerr = new ArrayList<ArrayList<String>>();
		DMSModifyFcts modify = null;
		DMSObject newLoanObj = null;
		Date todayDate = new Date();
		
		try
		{
			long lBegin = System.currentTimeMillis();
			SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
			prfProfileAPI profile = new prfProfileAPI(profileCode);
			
			modify = new DMSModifyFcts(arrerr);
	 		newLoanObj = new DMSObject(tableName);
			newLoanObj.setAttribute("REQUEST_NUMBER", appNum);
			newLoanObj.setAttribute("REQUEST_NUMBER_VIEW", appNumView);
			newLoanObj.setAttribute("SEQUENCE_NUMBER", seqNum);
			newLoanObj.setAttribute("FULL_NAME", fullName);
			newLoanObj.setAttribute("REQUEST_TYPE", requestType);
			newLoanObj.setAttribute("CREATED_BY_USER", CurrentESSession.getAttribute("userkey"));
			newLoanObj.setAttribute("CREATED_BY_ORGANIZATION", orgId);
			newLoanObj.setAttribute("URL", uri);
			newLoanObj.save(modify,profile, "hds,Tree");
			
			HdsDataListDbObject hdsDataListDbObject = new HdsDataListDbObject();
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.OBJ_DBNAME, DMSObject.getDMSDBName());
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.OBJ_TABLENAME, profileCode);
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.OBJ_DKEY, newLoanObj.getID());
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.NAME, newLoanObj.getID());
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.NODE_ID, nodeId);
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.USERCREAT, CurrentESSession.getUserCode());
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.DATECREAT, format.format(todayDate));
			hdsDataListDbObject.setAttribute(hdsTools.T_HDSDATALST.DATEMODIF, format.format(todayDate));
			hdsDataListDbObject.save(modify);
			modify.commitDBUtilPool();
			modify.doSignJob();
            long lEnd = System.currentTimeMillis();
            modify.doJobOnCommit(lEnd - lBegin);
		}
		catch(Exception ex)
		{
			if(null != modify)
			{
				modify.rollBackDBUtilPool();
			}
			
			clsStaticData.tra.error("Error in DMSFolderObject addCabinet: " + ex.getMessage());
		}
		finally
		{
			if(null != modify)
			{
				modify.close();
			}			
		}

		
		return newLoanObj;
	}
	
	private HdsDataListDbObject getHdsObj(String profileCode, String id, String nodeId) throws Exception
	{
		ObjectsFactory<HdsDataListDbObject> objectFac = new ObjectsFactory<HdsDataListDbObject>(HdsDataListDbObject.class, DMSObject.getDMSDBName(), hdsTools.T_HDSDATALST.TableName);
		HdsDataListDbObject obj = null;
		ArrayList<DBUtil.Field> whereFields = new ArrayList<DBUtil.Field>();
		whereFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.OBJ_DBNAME,DMSObject.getDMSDBName(), java.sql.Types.VARCHAR));
		whereFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.OBJ_TABLENAME,profileCode, java.sql.Types.VARCHAR));
		whereFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.OBJ_DKEY,id, java.sql.Types.INTEGER));
		whereFields.add(new DBUtil.Field(hdsTools.T_HDSDATALST.NODE_ID,nodeId, java.sql.Types.INTEGER));
		
		obj = objectFac.GetObject(whereFields, null);
		return obj;
	}
}
