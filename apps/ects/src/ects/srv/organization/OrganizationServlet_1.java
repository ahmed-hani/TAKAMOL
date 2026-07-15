package ects.srv.organization;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;

import ects.cls.bo.organization.OrganizationConnectorActions;
import ects.srv.audit.Audit;
import es.cls.core.clsParams;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.srv.core.ESServlet;


public class OrganizationServlet_1 extends ESServlet {

	  public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    	
	    	clsParams params = null;
			try {
				params = new clsParams(request, response, getServletContext());
				if (params.checkTemplate() && params.initParams() && params.checkParams()) {
					String sCmd = params.getRequestParam("C", "");
					if (!StringUtils.isEmpty(sCmd)) {
						BaseDispatcher dispatcher = new OrganizationConnectorActions();
						dispatcher.executeTask(params);
						
						/* start >> for Audit **/

						String ip = request.getRemoteAddr();
						String machineName = request.getRemoteHost();

						String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
						String userKey = (String) request.getSession().getAttribute("ctsUserId");
						String department = (String) request.getSession().getAttribute("ctsDepartment");

						BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
						queue.put(Audit.getAudit(null, null, sCmd, userCode, userKey, department,Audit.getComment(params) , ip , machineName));

						/* End audit **/

					}
				}
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
	    }
}
