package ects.pdfjs.Servlet;

import java.io.IOException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;

import com.google.common.base.Strings;

import ects.srv.audit.Audit;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.exception.CTSException;
import es.cls.ctsc.objects.model.CTSTransferEntity;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;

public class EctsPDFC extends ESServlet {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Variables et Mentions obligatoires pour la gestion des versions EverSuite
	 */
	public final static java.lang.String SAIF_csRevision = "$Revision: 1.1 $";

	public final static java.lang.String SAIF_csDate = "$Date: 2017/05/24 12:53:40 $";

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;
		
		try {
			params = new clsParams(request, response, getServletContext());

			if (params.checkTemplate() && params.initParams() && params.checkParams()) {

				String sCmd = params.getRequestParam("C", "");

					CurrentCTSPreferences.validate();
					// Allow each client to define its own connector class.
					
					 String documentId = request.getParameter("DocumentId");
					  if(documentId== null || documentId.trim().equalsIgnoreCase("")){
						  documentId = params.getRequestParam("documentId", "");
					  }
					  
					  String csDocId = request.getParameter("csDocId");
					  String attachmentId = request.getParameter("ctsAttachmentId");
					  
						boolean canAccess = true;
						
						if(!Strings.isNullOrEmpty(documentId) && (Strings.isNullOrEmpty(csDocId) || !csDocId.startsWith("getdocs:///DocMapCSDOCS.dPortal/"))) {
							String user = CurrentESSession.getUserCode();
							if(documentId != null && !documentId.trim().equalsIgnoreCase("") && !documentId.equalsIgnoreCase("0") 
							  &&csDocId != null && !csDocId.trim().equalsIgnoreCase("") && !csDocId.equalsIgnoreCase("0") 
							  &&attachmentId != null && !attachmentId.trim().equalsIgnoreCase("") && !attachmentId.equalsIgnoreCase("0") 
									&& user != null )
							{
								canAccess = checkUserPermissionOnDocument(documentId,csDocId,attachmentId, user);
							}else{
								if(sCmd.equalsIgnoreCase("GetAnnotations") || sCmd.equalsIgnoreCase("PrintAttachmentFuntion") )
								canAccess=false;
							}
							
							String cts_is_print_permission=CurrentESSession.getAttributeString("cts_is_print_permission", "");
							if(sCmd.equalsIgnoreCase("PrintAttachmentFuntion") && !cts_is_print_permission.equals("true") ){
								canAccess=false;
							}
						}
						
						if(!canAccess)
							return;
					
					
					
						String connectorActionClass =  clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC, "PDFCONNECTORCLASS", "ects.pdfjs.Servlet.PDFConnectorActions");
					Class<BaseDispatcher> c = (Class<BaseDispatcher>)Class.forName(connectorActionClass);
					BaseDispatcher dispatcher = c.newInstance();
					dispatcher.executeTask(params);
					
					try
					{
						/* start >> for Audit **/

						String ip = request.getRemoteAddr();
						String machineName = request.getRemoteHost();

						String transferId = params.getParam("transferId");
						String docId = params.getParam("documentId");
						String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
						String userKey = (String) request.getSession().getAttribute("ctsUserId");
						String department = (String) request.getSession().getAttribute("ctsDepartment");

						BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
						queue.put(Audit.getAudit(docId, transferId, sCmd, userCode, userKey, department , Audit.getComment(params) , ip , machineName));

						/* End audit **/
					}
					catch(Exception ex)
					{
						ex.printStackTrace();
					}
			}

		} catch (CTSException cte) {
			if (cte.getMsgCode().equals(CTSException.ERR_DISCONNECTED)) {
				response.sendRedirect("apps/ctsc/templates/Login_Form.html");
			} else {
				if (cte.getMsgCode() == CTSException.ERR_ACCESSDENIED && clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
					response.sendRedirect("apps/ctsc/templates/Login_Form.html");
				} else {
					response.sendRedirect("ShowPage?Template=login");
				}
			}
		} catch (ESException es) {
		     response.sendRedirect("ShowPage?Template=login"); 
		} catch (Exception e) {
			e.printStackTrace();
//			params.getMessage().showMessage(e.toString(), null, clsMessage.ErrMessage, clsMessage.ForceMessage);
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}

	 private boolean checkUserPermissionOnDocument(String docIds,String csDocIds,String attachmentIds, String token)
	    {
	    	boolean canAccess = false;
	    	DBUtil dbUtil = null;
			ResultSet rs = null;
			try {
				dbUtil = new DBUtil("CTS");
                int docId=0;
                int csDocId=0;
                int attachmentId=0;
                if(docIds!=null && !docIds.isEmpty()){
                	docId=Integer.parseInt(docIds);
                  }
                if(csDocIds!=null && !csDocIds.isEmpty()){
                	csDocId=Integer.parseInt(csDocIds);
                  }
                if(attachmentIds!=null && !attachmentIds.isEmpty()){
                	attachmentId=Integer.parseInt(attachmentIds);
                  }
				String accessAll = (String) CurrentESSession.getAttribute("ACCESS_ALL");
				String userAccessAll = (String) CurrentESSession.getAttribute("USER_ACCESS_ALL");
				String accessAllBranches = (String) CurrentESSession.getAttribute("user_ACCESS_ALL_BRANCHES");
				String branchId = (String) CurrentESSession.getAttribute("branch_id"); 
				String strucReceiver = (String) CurrentESSession.getAttribute("cts_user_is_receiver");
				CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
				String portalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();
				String departmentId = CurrentESSession.getAttributeString("ctsDepartmentID", "");
				String userId = CurrentESSession.getAttributeString("ctsUserId", "");
				//if (accessAll != null && (accessAll.equals("1")||accessAll.equals("true"))) {
				if (userAccessAll != null && (userAccessAll.equals("1")||userAccessAll.equals("true"))) {
					canAccess = true;
				} else {
//					UserAPI userAPI = new UserAPI(token);
					
					StringBuffer sb  = new StringBuffer();
						sb.append("select * From csfolder where dkey = " + docId);
						
					if (accessAllBranches == null || "false".equalsIgnoreCase(accessAllBranches)) {
						sb.append(" and ( ");
	
						if ("true".equals(userAccessAll)) {
							sb.append("  dkey in (select folder_id from cts_transfer where folder_id = " + docId
									+ " and (transfer_from_branch_id  = " + branchId + " or transfer_to_branch_id   = " + branchId + "))");
						} else 
						{
//							JSONArray deps = CTSTransferEntity.getAllRolesByUserCode(token);
//							List<String> depsLst = new ArrayList<String>();
//							for (int i = 0; i < deps.length(); i++) {
//								JSONObject dep = (JSONObject) deps.get(i);
//								String depName = dep.getString("RoleKey");
//								depsLst.add("'" + depName + "'");
//							}
//							String depCommSep = StringUtils.join(depsLst, ',');
							sb.append(" dkey in (select folder_id from cts_transfer where folder_id = " + docId +" and (");
							
							if(strucReceiver.equals("true") || strucReceiver.equals("1")) {
								sb.append("  (transfer_from_dept_id = "+departmentId+"   OR "
										+ " transfer_to_dept_id = "+departmentId+" )");
							}
							else {
								sb.append("  ((transfer_from_id  = "+ userId +" and transfer_from_dept_id ="+departmentId+" )  OR "
										+ " (transfer_to_id = "+userId+" and transfer_to_dept_id = "+departmentId+" )"
										+ ")");
							}
							
							sb.append(" or (transfer_status='InboxAll' and (transfer_from_branch_id  = " + branchId + " or transfer_to_branch_id   = " + branchId + ") )");
							sb.append(" ))");
						}
						sb.append(" )");
					}
					sb.append(" and ");
					sb.append(" dkey in (select ca.folder_id from CTS_ATTACHMENT ca join "+portalSchema+".csdocs cd on ca.dkey=cd.RECORDKEY where ca.dkey="+attachmentId+" and cd.dkey="+csDocId);
					sb.append(" )");
//					System.out.println("------------------------Usmasasasa"+sb);
							String finalquery=sb.toString();
					rs = dbUtil.execQuery(finalquery);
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
