package ects.srv.organization;

import java.io.IOException;
import java.sql.ResultSet;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import ects.cls.bo.organization.OrganizationConnectorActions;
import ects.srv.audit.Audit;
import es.cls.core.clsParams;
import es.cls.core.db.DBUtil;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.srv.core.ESServlet;


public class OrganizationServlet extends ESServlet {

	  public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    	
	    	clsParams params = null;
			try {
				params = new clsParams(request, response, getServletContext());
				if (params.checkTemplate() && params.initParams() && params.checkParams()) {
					String sCmd = params.getRequestParam("C", "");
					if (!StringUtils.isEmpty(sCmd)) {
						
						BaseDispatcher dispatcher = new OrganizationConnectorActions();
						dispatcher.executeTask(params);
						
						/// Take this if not exist   >>> Check from here to audit organization works
						/* start >> for Audit **/

						String ip = request.getRemoteAddr();
						String machineName = request.getRemoteHost();

						String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
						String userKey = (String) request.getSession().getAttribute("ctsUserId");
						String department = (String) request.getSession().getAttribute("ctsDepartment");

						BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
						queue.put(Audit.getAudit(null, null, sCmd, userCode, userKey, department,Audit.getComment(params) , ip , machineName));

						// Take this if not exist
						/* End audit **/
						if ("savepermissions".equalsIgnoreCase(sCmd)) {
							JSONObject json = new JSONObject(params.getParam("Parameters"));
							JSONObject json2 = new JSONObject(params.getParam("oldParam"));
							System.out.println("Hola");    
							String comments = Audit.getComment(params);
							OrganizationConnectorActions oca= new OrganizationConnectorActions();
							comments =oca.getPermissionChangeComment(comments, json2);
								oca.SavePermessionsInTheNewCommentsTable(comments , json.getString("DKEY") , "1" , "","SAVEPERMISSIONS");
						}
						// Take this if not exist
						
						if("addnewuseronrolebyid".equalsIgnoreCase(sCmd)) {
						//	JSONObject json = new JSONObject(params.getParam("Parameters"));
						//	System.out.println("Hola");    
						//	String comments = Audit.getComment(params);
							OrganizationConnectorActions oca= new OrganizationConnectorActions();
							
								oca.SavePermessionsInTheNewCommentsTable("", params.getParam("userkey"), "1" , params.getParam("roleKey"),"ADDEMPTOROLE");
						}
//						// Take this if not exist
						if("deleteroleuser".equalsIgnoreCase(sCmd)) {
							JSONObject json = new JSONObject(params.getParam("Parameters"));
							System.out.println("Hola");    
							String comments = Audit.getComment(params);
							OrganizationConnectorActions oca= new OrganizationConnectorActions();
								oca.SavePermessionsInTheNewCommentsTable("" , json.getString("USERDKEY") , "1" , json.getString("ROLE_ID"),"DELETEEMPFROMROLE");
						}
					 /// for Yoy Usman Those for other actions if you want to take them but you will need change in code to make it compatible and without exceptions 
//						if("addnewrole".equalsIgnoreCase(sCmd)) {
//							JSONObject json = new JSONObject(params.getParam("Parameters"));
//							System.out.println("Hola");    
//							String comments = Audit.getComment(params);
//							OrganizationConnectorActions oca= new OrganizationConnectorActions();
//								oca.SavePermessionsInTheNewCommentsTable(comments , json.getString("DKEY") , json.getString("PRIVACY") , "","ADDNEWROLE");
//						}
//						if("deleterole".equalsIgnoreCase(sCmd)) {
//							JSONObject json = new JSONObject(params.getParam("Parameters"));
//							System.out.println("Hola");    
//							String comments = Audit.getComment(params);
//							OrganizationConnectorActions oca= new OrganizationConnectorActions();
//								oca.SavePermessionsInTheNewCommentsTable(comments , json.getString("DKEY") , json.getString("PRIVACY") , "","DELETEROLE");
//						}
//						if("createnewemp".equalsIgnoreCase(sCmd)) {
//							JSONObject json = new JSONObject(params.getParam("Parameters"));
//							System.out.println("Hola");    
//							String comments = Audit.getComment(params);
//							OrganizationConnectorActions oca= new OrganizationConnectorActions();
//								oca.SavePermessionsInTheNewCommentsTable(comments , json.getString("DKEY") , json.getString("PRIVACY") , "","DELETEEMP");
//						}
					}
				}
			}
			catch(Exception ex)
			{
				ex.printStackTrace();
			}
	    }
	  

}
