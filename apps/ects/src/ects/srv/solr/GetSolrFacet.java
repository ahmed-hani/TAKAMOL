package ects.srv.solr;

import java.io.PrintWriter;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import ects.cls.solr.SolrFacet;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;

public class GetSolrFacet extends ESServlet {

	final static String ENJAZE_ROLES_PAGE = "enjazRoles"; 
	final static String UNDER_PROCESS_PAGE = "underProcessRoles";
	final static String INBOX_QUERY = "inbox";
	final static String TOTAL_QUERY = "total";
	final static String CLOSED_WITH_DELAY_QUERY = "closedWithDelay";

	@Override
	public void doPost(HttpServletRequest request, HttpServletResponse response) {

		String isManager = "true";

		if (isManager != null && "true".equalsIgnoreCase(isManager)) {

			try {

				String chartName = request.getParameter("chartName");
				String selectedRole = request.getParameter("selectedRole");
				String selectedEmp = request.getParameter("selectedEmp");
				String fromDateGreg = request.getParameter("fromDateGreg");
				String toDateGreg = request.getParameter("toDateGreg");
				String UserDefaultDepartment = (String) request.getSession().getAttribute("ctsDepartment");

				Date fromDate = null;
				Date toDate = null;

				if (fromDateGreg != null && fromDateGreg != "") {
					Calendar cal = Calendar.getInstance();
					cal.set(Calendar.YEAR, Integer.parseInt(fromDateGreg.split("/")[2]));
					cal.set(Calendar.MONTH, Integer.parseInt(fromDateGreg.split("/")[1]));
					cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(fromDateGreg.split("/")[0]));
					fromDate = cal.getTime();
				} else {
					Calendar cal = Calendar.getInstance();
					cal.add(Calendar.MONTH, -12);
					fromDate = cal.getTime();
				}

				if (toDateGreg != null && toDateGreg != "") {
					Calendar cal = Calendar.getInstance();
					cal.set(Calendar.YEAR, Integer.parseInt(toDateGreg.split("/")[2]));
					cal.set(Calendar.MONTH, Integer.parseInt(toDateGreg.split("/")[1]));
					cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(toDateGreg.split("/")[0]));
					toDate = cal.getTime();
				} else {
					Calendar cal = Calendar.getInstance();
					toDate = cal.getTime();
				}

				SolrFacet solrFacet = new SolrFacet();
				JSONObject result = new JSONObject();
				try
				{
					if (chartName == "1") {

						List<JSONObject> res1 = null; //solrFacet.getJsonResultByType("(TYPE:Internal OR TYPE:Incoming)AND STATUS:Created AND PARENT_TRANSFER:0 AND TRANSFER_FROM:testuser AND TRANSFER_TO:testuser AND TRANSFER_FROM_DEPT:2");
						List<JSONObject> res2 = null; //solrFacet.getJsonResultByType("(TYPE:Internal OR TYPE:Incoming) AND STATUS:Created AND TRANSFER_TYPE:TO AND IS_NEW:1 AND TRANSFER_STATUS:Inbox AND TRANSFER_TO_DEPT:2 AND TRANSFER_TO:testuser");

						result.put("TT", res1);
						result.put("TF", res2);
						
					} else if (ENJAZE_ROLES_PAGE.equalsIgnoreCase(chartName)) {

						Map<String, String> queries = createSolrQuery(fromDateGreg, toDateGreg, selectedRole, selectedEmp, UserDefaultDepartment, fromDate, toDate);
						String filed = "TRANSFER_DATE";
						String gap = "+1MONTH";

						Map<String, List<JSONObject>> res1 = solrFacet.getJsonResultForEnjazYearTransfers(queries.get(TOTAL_QUERY), queries.get(INBOX_QUERY), filed, fromDate.toString(), toDate.toString(), gap);
						result.put("enjazTrx", res1);

						gap = "+1YEAR";

						Map<String, List<JSONObject>> res2 = solrFacet.getJsonResultForEnjazYearTransfers(queries.get(TOTAL_QUERY), queries.get(INBOX_QUERY), filed, fromDate.toString(), toDate.toString(), gap);
						result.put("enjazYearTrx", res2);

					}else if (UNDER_PROCESS_PAGE.equalsIgnoreCase(chartName)) {

						Map<String, String> queries = createSolrQuery(fromDateGreg, toDateGreg, selectedRole, selectedEmp, UserDefaultDepartment, fromDate, toDate);
						String filed = "TRANSFER_DATE";
						String gap = "+1MONTH";

						Map<String, List<JSONObject>> res1 = solrFacet.getJsonResultForEnjazAndUnderProcessTransfers(queries.get(TOTAL_QUERY), queries.get(INBOX_QUERY), queries.get(CLOSED_WITH_DELAY_QUERY), filed, fromDate, toDate, gap);
						result.put("enjazTrx", res1);

						gap = "+1YEAR";

						Map<String, List<JSONObject>> res2 = solrFacet.getJsonResultForEnjazAndUnderProcessTransfers(queries.get(TOTAL_QUERY), queries.get(INBOX_QUERY), queries.get(CLOSED_WITH_DELAY_QUERY), filed, fromDate, toDate, gap);
						result.put("enjazYearTrx", res2);
					}
				}
				finally
				{
					solrFacet.closeSolrClient();
				}

				response.setContentType("application/json");
				response.setCharacterEncoding("utf-8");
				PrintWriter out = response.getWriter();
				out.write(result.toString());
				out.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}

	private Map<String, String> createSolrQuery(String fromDateGreg, String toDateGreg, String selectedRole,
			String selectedEmp, String UserDefaultDepartment, Date fromDate, Date toDate) {

		StringBuilder inboxQuery = new StringBuilder();
		StringBuilder totalQuery = new StringBuilder();
		StringBuilder closedWithDelay = new StringBuilder();

		inboxQuery.append(" TRANSFER_TYPE : TO AND TYPE: Incoming AND REFERENCE_NUMBER: [* TO *] AND TRANSFER_STATUS : (Inbox , Created) AND -STATUS : Closed ");
		totalQuery.append(" TRANSFER_TYPE : TO AND TYPE : Incoming AND REFERENCE_NUMBER : [* TO * ] ");
		closedWithDelay.append(" TRANSFER_TYPE : TO AND TYPE : Incoming AND REFERENCE_NUMBER : [* TO * ] AND TRANSFER_STATUS : Closed  ");

		String rolesName = null;

		if (selectedRole == null || "".equalsIgnoreCase(selectedRole) || "0".equalsIgnoreCase(selectedRole)) {
			rolesName = getAllSubRoles(UserDefaultDepartment).toString().replace("[", "(").replace("]", ")")
					.replaceAll(",", " OR ");
			inboxQuery.append(" AND TRANSFER_TO_DEPT:" + rolesName);
			totalQuery.append(" AND TRANSFER_TO_DEPT:" + rolesName);
			closedWithDelay.append(" AND TRANSFER_FROM_DEPT:" + rolesName);
		} else {
			rolesName = getAllSubRoles(selectedRole).toString().replace("[", "(").replace("]", ")").replaceAll(",",
					" OR ");
			inboxQuery.append(" AND TRANSFER_TO_DEPT:" + rolesName);
			totalQuery.append(" AND TRANSFER_TO_DEPT:" + rolesName);
			closedWithDelay.append(" AND TRANSFER_FROM_DEPT:" + rolesName);
		}

		if (!"".equalsIgnoreCase(selectedEmp) && !"0".equalsIgnoreCase(selectedEmp)) {
			inboxQuery.append(" AND TRANSFER_TO :" + selectedEmp);
			totalQuery.append(" AND TRANSFER_TO :" + selectedEmp);
			closedWithDelay.append(" AND TRANSFER_FROM :" + selectedEmp);
		}

		if (fromDateGreg != null && fromDateGreg != "" && toDateGreg != null && toDateGreg != "") {

			inboxQuery.append("  AND TRANSFER_DATE: [ " + fromDateGreg.split("/")[2] + "-" + fromDateGreg.split("/")[1]
					+ "-" + fromDateGreg.split("/")[0] + "T00:00:00.000Z TO " + toDateGreg.split("/")[2] + "-"
					+ toDateGreg.split("/")[1] + "-" + toDateGreg.split("/")[0] + "T23:59:00.000Z ] ");
			totalQuery.append("  AND TRANSFER_DATE: [ " + fromDateGreg.split("/")[2] + "-" + fromDateGreg.split("/")[1]
					+ "-" + fromDateGreg.split("/")[0] + "T00:00:00.000Z TO " + toDateGreg.split("/")[2] + "-"
					+ toDateGreg.split("/")[1] + "-" + toDateGreg.split("/")[0] + "T23:59:00.000Z ] ");
			closedWithDelay.append("  AND TRANSFER_DATE: [ " + fromDateGreg.split("/")[2] + "-" + fromDateGreg.split("/")[1]
					+ "-" + fromDateGreg.split("/")[0] + "T00:00:00.000Z TO " + toDateGreg.split("/")[2] + "-"
					+ toDateGreg.split("/")[1] + "-" + toDateGreg.split("/")[0] + "T23:59:00.000Z ] ");
		} else if (fromDateGreg != null && fromDateGreg != "" && (toDateGreg == null || toDateGreg == "")) {
			inboxQuery.append("  AND TRANSFER_DATE: [ " + fromDateGreg.split("/")[2] + "-" + fromDateGreg.split("/")[1]
					+ "-" + fromDateGreg.split("/")[0] + "T00:00:00.000Z TO * ] ");
			totalQuery.append("  AND TRANSFER_DATE: [ " + fromDateGreg.split("/")[2] + "-" + fromDateGreg.split("/")[1]
					+ "-" + fromDateGreg.split("/")[0] + "T00:00:00.000Z TO * ] ");
			closedWithDelay.append("  AND TRANSFER_DATE: [ " + fromDateGreg.split("/")[2] + "-" + fromDateGreg.split("/")[1]
					+ "-" + fromDateGreg.split("/")[0] + "T00:00:00.000Z TO * ] ");			
		} else if (toDateGreg != null && toDateGreg != "" && (fromDateGreg == null || fromDateGreg == "")) {
			inboxQuery.append("  AND TRANSFER_DATE: [ * TO " + toDateGreg.split("/")[2] + "-" + toDateGreg.split("/")[1]
					+ "-" + toDateGreg.split("/")[0] + "T23:59:00.000Z ] ");
			totalQuery.append("  AND TRANSFER_DATE: [ * TO " + toDateGreg.split("/")[2] + "-" + toDateGreg.split("/")[1]
					+ "-" + toDateGreg.split("/")[0] + "T23:59:00.000Z ] ");
			closedWithDelay.append("  AND TRANSFER_DATE: [ * TO " + toDateGreg.split("/")[2] + "-" + toDateGreg.split("/")[1]
					+ "-" + toDateGreg.split("/")[0] + "T23:59:00.000Z ] ");			
		} else {
			Calendar cal1 = Calendar.getInstance();
			cal1.setTime(fromDate);
			fromDateGreg = cal1.get(Calendar.YEAR) + "-" + (cal1.get(Calendar.MONTH) + 1) + "-" + cal1.get(Calendar.DAY_OF_MONTH);
			cal1.setTime(toDate);
			toDateGreg = cal1.get(Calendar.YEAR) + "-" + (cal1.get(Calendar.MONTH) + 1) + "-" + cal1.get(Calendar.DAY_OF_MONTH);

			inboxQuery.append("  AND TRANSFER_DATE: [ " + fromDateGreg + "T00:00:00.000Z TO " + toDateGreg + "T23:59:00.000Z ] ");
			totalQuery.append("  AND TRANSFER_DATE: [ " + fromDateGreg + "T00:00:00.000Z TO " + toDateGreg + "T23:59:00.000Z ] ");
			closedWithDelay.append("  AND TRANSFER_DATE: [ " + fromDateGreg + "T00:00:00.000Z TO " + toDateGreg + "T23:59:00.000Z ] ");
		}

		inboxQuery.append("&facet=true ");
		totalQuery.append("&facet=true ");
		closedWithDelay.append("&facet=true ");

		Map<String, String> result = new HashMap<>();
		result.put(INBOX_QUERY, inboxQuery.toString());
		result.put(TOTAL_QUERY, totalQuery.toString());
		result.put(CLOSED_WITH_DELAY_QUERY, closedWithDelay.toString());

		return result;
	}

	private List<String> getAllSubRoles(String parentRoleName) {

		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		DBUtil db = null;
		ResultSet res = null;
		List<String> li = new ArrayList();

		try {

			db = new DBUtil();

			String sql = "select R.NAME NAME from " + ctsSchema + ".CTS_ROLE_ORG o join  " + DportalSchema
					+ ".CSROLE r on r.name = o.role_name  start with o.role_name = '" + parentRoleName
					+ "' connect by prior o.role_name = o.parent_role and r.AGENCY_CODE is not  null";
			res = db.execQuery(sql);

			while (res.next()) {
				li.add(res.getString("NAME"));
			}

		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			DBUtil.closeRS(res);
			DBUtil.close(db);
		}

		return li;
	}
}
