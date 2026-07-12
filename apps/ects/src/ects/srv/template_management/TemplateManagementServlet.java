package ects.srv.template_management;

import java.io.IOException;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import ects.cls.bo.template_management.TemplateManagementConnectorActions;
import ects.srv.audit.Audit;
import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;
public class TemplateManagementServlet extends ESServlet {
	
	private static final long serialVersionUID = 1L;

	public final static java.lang.String SAIF_csRevision = "$Revision: 1.1 $";

	public final static java.lang.String SAIF_csDate = "$Date: 2017/05/24 12:53:40 $";

	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	clsParams params = null;
		try {
			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				
				String sCmd = params.getRequestParam("C", "");
				if (!StringUtils.isEmpty(sCmd)) {
					BaseDispatcher dispatcher = new TemplateManagementConnectorActions();
					dispatcher.executeTask(params);
					
					String ip = request.getRemoteAddr();
					String machineName = request.getRemoteHost();

					String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
					String userKey = (String) request.getSession().getAttribute("ctsUserId");
					String department = (String) request.getSession().getAttribute("ctsDepartment");

					BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
					queue.put(Audit.getAudit(null, null, sCmd, userCode, userKey, department,Audit.getComment(params) , ip , machineName));
					
				}else{
					
					String nodeId = params.getParam("NodeId");
					
					if(nodeId != null && !nodeId.isEmpty()) {
						
						SimpleHash shRoot = params.getFMRoot();
						SimpleHash shReq = new SimpleHash();
						for (Object strName : params.getParameterNames()) {
							String strValue = params.getRequestParam(strName.toString(), "");
							shReq.put(strName.toString(), strValue);
						}

						JSONObject obj = new JSONObject();
						MenuAPI menu = new MenuAPI(Long.valueOf(nodeId));
						obj.put("NodeNameLabel", clsStaticData.transKeyWord( menu.getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage()));
						obj.put("NodeName", menu.getMenu().getMenuName());
						obj.put("MenuMode", CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE));
						shReq.put("data", obj);
						
						shRoot.put("request", shReq);
						fmProcess(params);
					}
				}
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
    }
}
