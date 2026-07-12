package ects.srv.workspace;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import ects.cls.bo.transfer.impl.TransferBOImpl;
import ects.cls.bo.worskspace.impl.WorkspaceBOImpl;
import ects.srv.audit.Audit;
import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.lang.HashMapCount;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.tools.ESException;
import es.cls.core.tools.SqlTool;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

/**
 * This servlet can find and use a template if the user has the permission to do it
 * 
 * <br/>$Revision: 1.1l $
 * <br/>$Date: 2015/09/17 12:26:57 $
 */
public class WorkspaceServlet extends ESServlet {

	private static final long serialVersionUID = 3256440296232596277L;

	private static int maxElementInCache = new Integer(clsStaticData.getCoreParamString("MaxLastModified", "1000"))
			.intValue();

	private boolean isTemplate = false;

	private static final HashMapCount<String, Long> hshBrowserCache = new HashMapCount<String, Long>(maxElementInCache);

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
    public void doGet(HttpServletRequest request, HttpServletResponse response)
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
                        JSONObject obj = new JSONObject();
                        String transferId = params.getParam("transferId");
                        String docId=params.getParam("documentId");
						String searchPage =params.getParam("SearchPage");
                        
                        boolean canAccess = true;
                        
                        String template = params.getParam("Template");
                        if(!template.contains("TransferVisualTracking.html"))
                        {
                        	String user = CurrentESSession.getUserCode();
    						if(docId != null && !docId.trim().equalsIgnoreCase("") && !docId.equalsIgnoreCase("0") && user != null)
    						{
    							canAccess = checkUserPermissionOnDocument(docId, user,transferId);
    						}
                        }
                        else
                        {
                        	transferId = "0";
                        }
						
						if(!canAccess)
							return;

						TransferBOImpl transferService=new TransferBOImpl();
						
						String documentCatgeory = params.getParam("documentCatgeory");
						if ("".equals(documentCatgeory)) {
							documentCatgeory = "Internal";
						}

						if(transferId.equals("")){
							if(searchPage == null || !searchPage.equalsIgnoreCase("true")){								
								JSONObject objj=transferService.getFolderDetails(docId);
								
								transferId=objj.getString("TransferId");
								documentCatgeory=objj.getString("Type");
							}else{
								
								JSONObject objj=transferService.getLastFolderDetailsByUserAndFolderId(docId);
								transferId=objj.getString("TransferId");
								documentCatgeory=objj.getString("Type");
								
								if(StringUtils.isEmpty(transferId))
								{
									String searchDepts = CurrentESSession.getAttributeString("ctsUserSearchDepart", "");
									if(org.apache.commons.lang.StringUtils.isNotEmpty(searchDepts) && !searchDepts.equalsIgnoreCase("' '"))
									{
										// We're opening a document that belongs to other department
										Map<String,String> meta = new HashMap<String,String>();
										SqlTool.selectOneRecordToMap("CTS", "select dkey as transfer_id, type from cts_folder_transfer_inbox where transfer_from_dept in ("+searchDepts+") or transfer_to_dept in ("+searchDepts+")", meta);
										transferId=objj.getString("transfer_id");
										documentCatgeory=objj.getString("type");
									}
								}
							}
						}
						
						org.json.JSONArray jArray = new org.json.JSONArray();

						String language = CurrentESSession.getPreferedUserLanguage().toUpperCase();
						jArray=transferService.getTransferandFolderObjectsforTransfer(docId, transferId, documentCatgeory, language);
                        obj.put("transferId", transferId);
                        obj.put("folderId", docId);
                        obj.put("type", "'"+documentCatgeory+"'");
                        obj.put("jArray", jArray);
						obj.put("SearchPage" , searchPage);
						obj.put("SOURCE_DESC" , "");
                        String nodeId = params.getParam("nodeId");
                        MenuAPI menu = new MenuAPI(Long.valueOf(nodeId));
                        obj.put("NodeNameLabel", clsStaticData.transKeyWord( menu.getMenu().getMenuCaption(), CurrentESSession.getPreferedUserLanguage()));
                        obj.put("NodeNameParentLabel", clsStaticData.transKeyWord(menu.getMenu().getMenuParentMenu(), CurrentESSession.getPreferedUserLanguage()));
                        obj.put("NodeName", menu.getMenu().getMenuName());
                        obj.put("MenuMode", CtsStaticData.getInstance().getCtsTreeMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE)); 
                        
                        
                        
                        
                        shReq.put("data", obj);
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
    
    
   public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	
    	clsParams params = null;
		try {
			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				String sCmd = params.getRequestParam("C", "");
				if (!StringUtils.isEmpty(sCmd)) {
					 JSONObject obj = new JSONObject();
                     String transferId = params.getParam("transferId");
                     String docId=params.getParam("documentId");
						String searchPage =params.getParam("SearchPage");
                     
                     boolean canAccess = true;
                     
                     String template = params.getParam("Template");
                     if(!template.contains("TransferVisualTracking.html"))
                     {
                     	String user = CurrentESSession.getUserCode();
 						if(docId != null && !docId.trim().equalsIgnoreCase("") && !docId.equalsIgnoreCase("0") && user != null)
 						{
 							canAccess = checkUserPermissionOnDocument(docId, user,transferId);
 						}
                     }
						
						if(!canAccess)
							return;
					
					
					
					BaseDispatcher dispatcher = new WorkspaceBOImpl();
					dispatcher.executeTask(params);

					/* start >> for Audit **/

					String ip = request.getRemoteAddr();
					String machineName = request.getRemoteHost();

					String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
					String userKey = (String) request.getSession().getAttribute("ctsUserId");
					String department = (String) request.getSession().getAttribute("ctsDepartment");

					BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
					queue.put(Audit.getAudit(docId, transferId, sCmd, userCode, userKey, department,Audit.getComment(params) , ip , machineName));

					/* End audit **/
				}
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
    }
   
    /**
     * Clean up resources.
     */
    public void destroy() {
        super.destroy();
    }
    
    
    private boolean checkUserPermissionOnDocument(String docIds, String token,String TransferIds)
    {
//    	if(1 == 1)
//    		return true;
    	
    	boolean canAccess = false;
    	DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			  int docId=0;
              int TransferId=0;
              if(docIds!=null && !docIds.isEmpty()){
              	docId=Integer.parseInt(docIds);
                }
              if(TransferIds!=null && !TransferIds.isEmpty()){
            	  TransferId=Integer.parseInt(TransferIds);
                }

			String accessAll = (String) CurrentESSession.getAttribute("ACCESS_ALL");
			String userAccessAll = (String) CurrentESSession.getAttribute("USER_ACCESS_ALL");
			String accessAllBranches = (String) CurrentESSession.getAttribute("user_ACCESS_ALL_BRANCHES");
			String branchId = (String) CurrentESSession.getAttribute("branch_id"); 
			String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
			//if (accessAll != null && (accessAll.equals("1")||accessAll.equals("true"))) {
			if (userAccessAll != null && (userAccessAll.equals("1")||userAccessAll.equals("true"))) {
				canAccess = true;
			} else {
//				UserAPI userAPI = new UserAPI(token);
				
				StringBuffer sb  = new StringBuffer();
					sb.append("select * From csfolder where dkey = " + docId);
					
			if (accessAllBranches == null || "false".equalsIgnoreCase(accessAllBranches)) {
				sb.append(" and ( ");

				if ("true".equals(userAccessAll)) {
					sb.append("  dkey in (select folder_id from cts_transfer where folder_id = " + docId
							+ " and (transfer_from_branch_id  = " + branchId + " or transfer_to_branch_id   = " + branchId + "))");
				} else {
//					JSONArray deps = CTSTransferEntity.getAllRolesByUserCode(token);
//					List<String> depsLst = new ArrayList<String>();
//					for (int i = 0; i < deps.length(); i++) {
//						JSONObject dep = (JSONObject) deps.get(i);
//						String depName = dep.getString("RoleKey");
//						depsLst.add("'" + depName + "'");
//					}

//					String depCommSep = StringUtils.join(depsLst, ',');
					sb.append(" (dkey in (select folder_id from cts_transfer where folder_id = " + docId);
					if( TransferId > 0 )
					{
						sb.append(" AND DKEY = "+TransferId );
					}
					sb.append(" and (transfer_from_dept_id = "+departmentId+" or transfer_to_dept_id  = "+departmentId+" or transfer_status='InboxAll' ) )) ");
					
					String searchDepts = CurrentESSession.getAttributeString("ctsUserSearchDepart", "");
					if(org.apache.commons.lang.StringUtils.isNotEmpty(searchDepts) && !searchDepts.equalsIgnoreCase("' '"))
					{
						sb.append(" OR (dkey in (select folder_id from cts_transfer where (transfer_from_dept in ("+searchDepts+") or transfer_to_dept in ("+searchDepts+"))))");
					}
				}
				sb.append(" )");
			}
						
				rs = dbUtil.execQuery(sb.toString());
				canAccess = rs.next();
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
		finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}
		
		return canAccess;
    }


}
