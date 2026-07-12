package ects.srv.request_original;

import java.io.IOException;
import java.util.Date;
import java.util.concurrent.BlockingQueue;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.StringUtils;
import org.json.JSONObject;

import ects.cls.bo.request_original.RequestOriginalConnectorActions;
import ects.srv.audit.Audit;
import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.lang.HashMapCount;
import es.cls.core.session.CurrentESSession;
import es.cls.core.sysobjects.MenuAPI;
import es.cls.ctsc.core.dispatcher.BaseDispatcher;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class RequestOriginalServlet extends ESServlet {
	
	private static final long serialVersionUID = 1L;
	private static int maxElementInCache = new Integer(clsStaticData.getCoreParamString("MaxLastModified", "1000")).intValue();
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
			} else {
				uLastTime = super.getLastModified(request);
			}

			return uLastTime;
		} else {
			return (super.getLastModified(request));
		}
	}
	
	public void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
    	clsParams params = null;
		try {
			params = new clsParams(request, response, getServletContext());
			if (params.checkTemplate() && params.initParams() && params.checkParams()) {
				SimpleHash shRoot = params.getFMRoot();
				SimpleHash shReq = new SimpleHash();
				for (Object strName : params.getParameterNames()) {
					String strValue = params.getRequestParam(strName.toString(), "");
					shReq.put(strName.toString(), strValue);
				}
				
				String sCmd = params.getRequestParam("C", "");
				if (!StringUtils.isEmpty(sCmd)) {
					BaseDispatcher dispatcher = new RequestOriginalConnectorActions();
					dispatcher.executeTask(params);
					
					
					String ip = request.getRemoteAddr();
					String machineName = request.getRemoteHost();

					String userCode = (String) request.getSession().getAttribute("ctsActiveUser");
					String userKey = (String) request.getSession().getAttribute("ctsUserId");
					String department = (String) request.getSession().getAttribute("ctsDepartment");

					BlockingQueue<Audit> queue = (BlockingQueue<Audit>) request.getServletContext().getAttribute("auditQueue");
					queue.put(Audit.getAudit(null, null, sCmd, userCode, userKey, department,Audit.getComment(params) , ip , machineName));
					
				}
                JSONObject obj = new JSONObject();
				String nodeId = params.getParam("NodeId");
                MenuAPI menu = new MenuAPI(Long.valueOf(nodeId));
                obj.put("NodeNameLabel", clsStaticData.transKeyWord( menu.getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage()));
                MenuAPI parentMenu = new MenuAPI(menu.getMenu().getMenuParentMenu());
                obj.put("NodeNameParentLabel", clsStaticData.transKeyWord(parentMenu.getMenu().getMenuTitle(), CurrentESSession.getPreferedUserLanguage()));
                obj.put("NodeName", menu.getMenu().getMenuName());
                obj.put("MenuMode", CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig().get(CtsStaticData.CTS_MENU_CONFIG.MENU_MODE));
                obj.put("UserDepartmentId",  CurrentESSession.getAttribute("ctsDepartmentID"));
                shReq.put("data", obj);

				shRoot.put("request", shReq);
				fmProcess(params);
			}
		}
		catch(Exception ex)
		{
			ex.printStackTrace();
		}
    }
}
