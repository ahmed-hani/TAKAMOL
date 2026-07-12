package ects.srv.search;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import ects.cls.dao.CreateQuery;
import ects.cls.dao.impl.CreateQueryFactory;
import ects.cls.solr.SolrFacet;
import es.cls.core.clsStaticData;
import es.cls.core.db.DBUtil;
import es.cls.core.session.CurrentESSession;
import es.cls.services.CTSCService;
import es.srv.core.ESServlet;



public class GetDashboardInfo extends ESServlet {

	private static final long serialVersionUID = 1L;
	private static final SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
       

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		JSONObject result = new JSONObject();

			try {

				String chartName = request.getParameter("chartName");
				String fromDateGreg = request.getParameter("fromDateGreg");
				String toDateGreg = request.getParameter("toDateGreg");
				String includeSubRoles = "false";
				String selectedRole = request.getParameter("selectedRole");
				String selectedEmp= request.getParameter("selectedEmp");
				Long userKey =(long) 0;
				if( selectedEmp!=null && !selectedEmp.isEmpty() && !selectedEmp.equalsIgnoreCase("All")){
					userKey = Long.parseLong(request.getParameter("selectedEmp"));		
				}
						
				String structReceiver = "false";
				
				
				Long currentUser = Long.parseLong((String) request.getSession().getAttribute("ctsUserId"));
				String currentRole = (String) request.getSession().getAttribute("ctsUserDefaultDepartment");
				String branchId = (String) request.getSession().getAttribute("branch_id");
				
				if(userKey.equals(currentUser) && selectedRole.equalsIgnoreCase(currentRole)){
					structReceiver = (String) request.getSession().getAttribute("cts_user_is_receiver");
					includeSubRoles = request.getParameter("includeSubRoles");
				}

				Date fromDate = null;
				Date toDate = null;

				if (StringUtils.isNotEmpty(fromDateGreg)) {
					Calendar cal = Calendar.getInstance();
					cal.set(Calendar.YEAR, Integer.parseInt(fromDateGreg.split("-")[2]));
					cal.set(Calendar.MONTH , Integer.parseInt(fromDateGreg.split("-")[1]) - 1);
					cal.set(Calendar.DAY_OF_MONTH, Integer.parseInt(fromDateGreg.split("-")[0]));
					fromDate = cal.getTime();
				} else {
					Calendar cal = Calendar.getInstance();
					cal.add(Calendar.MONTH, -12);
					cal.set(Calendar.DAY_OF_MONTH, 1);  
					fromDate = cal.getTime();
				}

				if (StringUtils.isNotEmpty(toDateGreg)) {
					Calendar cal2 = Calendar.getInstance();
					cal2.set(Calendar.YEAR, Integer.parseInt(toDateGreg.split("-")[2]));
					cal2.set(Calendar.MONTH , Integer.parseInt(toDateGreg.split("-")[1]) - 1);
					cal2.set(Calendar.DAY_OF_MONTH, Integer.parseInt(toDateGreg.split("-")[0]));
					toDate = cal2.getTime();
				} else {
					Calendar cal = Calendar.getInstance();
					cal.add(Calendar.DAY_OF_MONTH, 1);  
					toDate = cal.getTime();
				}

				
				CreateQuery createQuery = CreateQueryFactory.getCreateQuery(SolrFacet.isSolrReady.get());
				
				result = createQuery.getEnjazDashboardInfo(getAllSubRoles(selectedRole , "true".equalsIgnoreCase(includeSubRoles) ? true : false) , formatter.format(fromDate), formatter.format(toDate),userKey, structReceiver,branchId);

				response.setContentType("application/json");
				response.setCharacterEncoding("utf-8");
				PrintWriter out = response.getWriter();
				out.write(result.toString());
				out.close();
			} catch (Exception e) {
				e.printStackTrace();
			}
	}

	
	private List<Long> getAllSubRoles(String parentRoleName , boolean includeSubRoles) {
 
		CTSCService ctscService = (CTSCService) clsStaticData.getService("ctsc");
		String ctsSchema = ctscService.getParam("CTSSCHEMANAME").getValue();
		String DportalSchema = ctscService.getParam("DPORTALSCHEMANAME").getValue();

		DBUtil db = null;
		ResultSet res = null;
		List<Long> li = new ArrayList();

		try {

			db = new DBUtil();

			String sql = "";
			
			if(includeSubRoles){
				
				/*sql = "select R.DKEY AS DKEY from " + ctsSchema + ".CTS_ROLE_ORG o join  " + DportalSchema
						+ ".CSROLE r on r.name = o.role_name  start with o.role_name = '" + parentRoleName
						+ "' connect by prior o.role_name = o.parent_role and r.AGENCY_CODE is not  null";				
			*/
				 
				 
				 sql =
					    ";WITH RoleHierarchy AS ( " +
					    "   SELECT o.role_name, o.parent_role " +
					    "   FROM " + ctsSchema + ".CTS_ROLE_ORG o " +
					    "   WHERE o.role_name = '" + parentRoleName + "' " +

					    "   UNION ALL " +

					    "   SELECT o.role_name, o.parent_role " +
					    "   FROM " + ctsSchema + ".CTS_ROLE_ORG o " +
					    "   INNER JOIN RoleHierarchy rh ON o.parent_role = rh.role_name " +
					    ") " +
					    "SELECT r.DKEY AS DKEY " +
					    "FROM RoleHierarchy rh " +
					    "JOIN " + DportalSchema + ".CSROLE r ON r.name = rh.role_name";
				 
				 
				}else{
				
				sql = "SELECT R.DKEY AS DKEY FROM "+DportalSchema+".CSROLE R WHERE R.NAME = '" + parentRoleName + "' ";
			}
			res = db.execQuery(sql);

			while (res.next()) {
				li.add(res.getLong("DKEY"));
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
