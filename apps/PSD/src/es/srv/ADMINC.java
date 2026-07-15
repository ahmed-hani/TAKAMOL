package es.srv;

import java.io.IOException;
import javax.servlet.ServletException;
import es.cls.license.LicenseSameUserException;
import es.cls.services.CTSCService;
import es.cls.core.template.Template;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.core.db.TableDesc;
import es.cls.core.HashtableParams;
import es.cls.core.sysobjects.MenuMng;
import es.cls.core.clsStaticData;
import es.cls.core.clsParams;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpServletRequest;
import es.cls.core.tools.ESException;
import es.cls.core.tools.ESRightException;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.cls.ctsc.exception.CTSException;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.core.session.CurrentESSession;
import es.cls.core.commons.ESATools;
import es.srv.core.ESServlet;

/**
 * Need to call admin related connector actions through this servlet only.
 * Admin menus will be generated after performing following actions:
 * 
 * 1 - Need to validate template (if requested params contains DB table/html/js file then add proper content type of requested param as well)
 * 2 - Initialize parameters (i.e. If method name exist in requested params then add it in hashTable)
 * 3 - If logged in user has access to requested params/DB tables  
 * 
 * Created by Farhan on 11/09/2019.
 */
public class ADMINC extends ESServlet {  
    
     public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		clsParams params = null;

		try {
			params = new clsParams(request, response, getServletContext());
			// 1 - Need to validate template (if requested params contains DB table, html, js file then add proper content type of requested param as well)
			// 2 - Initialize parameters (i.e. If method name exist in requested params then add it in hashTable)
			// 3 - If logged in user has access to requested params/DB tables or not
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				// Need to check user preferences from DB and adding preferences in session (i.e. all user related information)
				CurrentCTSPreferences.validate();

				// Connector class for admin
				String connectorActionClass = clsStaticData.getServiceParamValue(CTSCService.SERVICE_NAME_CTSC,	"MOMRAAdminCONNECTORCLASS", "es.cls.adminc.MOMRAAdminConnectorActions");
				Class<BaseDispatcher> c = (Class<BaseDispatcher>) Class.forName(connectorActionClass);
				BaseDispatcher dispatcher = c.newInstance();
				dispatcher.executeTask(params);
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
		} finally {
			if (params != null) {
				params.close();
			}
		}
	}
     
}
