package ects.srv;

import java.io.IOException;
import java.net.InetAddress;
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

import ects.cls.bo.home.impl.HomeBOImpl;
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
import freemarker.template.SimpleHash;
import net.arnx.jsonic.JSONException;

public class HomePageServlet extends ESServlet {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * Variables et Mentions obligatoires pour la gestion des versions EverSuite
	 */
	public final static java.lang.String SAIF_csRevision = "$Revision: 1.1 $";

	public final static java.lang.String SAIF_csDate = "$Date: 2017/05/24 12:53:40 $";

	public void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException, JSONException {
		clsParams params = null;

		try {
			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {

				String sCmd = params.getRequestParam("C", "");
				JSONArray arr = null;
				if (sCmd != null || sCmd.length() != 0) {
					CurrentCTSPreferences.validate();
					String docId = request.getParameter("DocumentId");

					boolean canAccess = true;
					String user = CurrentESSession.getUserCode();
					if (docId != null && !docId.trim().equalsIgnoreCase("") && !docId.equalsIgnoreCase("0")
							&& user != null) {
						canAccess = checkUserPermissionOnDocument(docId, user);
					}
					if (!canAccess)
						return;

					// Allow each client to define its own connector class.
					BaseDispatcher dispatcher = new HomeBOImpl();
					dispatcher.executeTask(params);
					
					/* start >> for Audit **/

					String ip = request.getRemoteAddr();
					String machineName = request.getRemoteHost();
					
					String transferId = params.getParam("transferId");
					String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
					String userKey = (String) request.getSession().getAttribute("ctsUserId");
					String department = (String) request.getSession().getAttribute("ctsDepartment");

					BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
					queue.put(Audit.getAudit(docId, transferId, sCmd, userCode, userKey, department,Audit.getComment(params), ip , machineName));

					/* End audit **/

				}
			}

		} catch (CTSException cte) {
			if (cte.getMsgCode().equals(CTSException.ERR_DISCONNECTED)) {
				response.sendRedirect("apps/ctsc/templates/Login_Form.html");
			} else {
				if (cte.getMsgCode() == CTSException.ERR_ACCESSDENIED
						&& clsStaticData.isAdmin(CurrentESSession.getUserCode())) {
					response.sendRedirect("apps/ctsc/templates/Login_Form.html");
				} else {
					response.sendRedirect("start?erCode=40001");
				}
			}
		} catch (ESException es) {
			response.sendRedirect("start?er=40002");
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}

	private boolean checkUserPermissionOnDocument(String docIds, String token) {
//		if(1==1)
//			return true;
		System.out.println("checkUserPermissionOnDocument");
		boolean canAccess = false;
		DBUtil dbUtil = null;
		ResultSet rs = null;
		try {
			dbUtil = new DBUtil("CTS");
			int docId=0;
            if(docIds!=null && !docIds.isEmpty()){
            	docId=Integer.parseInt(docIds);
              }
			String accessAll = (String) CurrentESSession.getAttribute("ACCESS_ALL");
			String userAccessAll = (String) CurrentESSession.getAttribute("USER_ACCESS_ALL");
			String branchId = (String) CurrentESSession.getAttribute("branch_id");
			//if (accessAll != null && (accessAll.equals("1") || accessAll.equals("true"))) {
			if (userAccessAll != null && (userAccessAll.equals("1")||userAccessAll.equals("true"))) {
				canAccess = true;
			} else {
				// UserAPI userAPI = new UserAPI(token);

				StringBuffer sb = new StringBuffer();
				sb.append("select * From csfolder where dkey = " + docId);
				sb.append(" and ( ");

				if ("true".equals(userAccessAll)) {
					sb.append("  dkey in (select folder_id from cts_transfer where folder_id = " + docId
							+ " and (transfer_from_branch_id  = " + branchId + " or transfer_to_branch_id   = "
							+ branchId + "))");
				} else {
					JSONArray deps = CTSTransferEntity.getAllRolesByUserCode(token);
					List<String> depsLst = new ArrayList<String>();
					for (int i = 0; i < deps.length(); i++) {
						JSONObject dep = (JSONObject) deps.get(i);
						String depName = dep.getString("RoleKey");
						depsLst.add("'" + depName + "'");
					}

					String depCommSep = StringUtils.join(depsLst, ',');
					sb.append(" dkey in (select folder_id from cts_transfer where folder_id = " + docId);
					sb.append(" and (transfer_from_dept in (" + depCommSep + ") or transfer_to_dept in (" + depCommSep
							+ "))) ");

				}
				sb.append(" )");

				System.out.println("sb-    " + sb.toString());
				rs = dbUtil.execQuery(sb.toString());
				canAccess = rs.next();
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		} finally {
			DBUtil.closeRS(rs);
			DBUtil.close(dbUtil);
		}

		return canAccess;
	}

}
