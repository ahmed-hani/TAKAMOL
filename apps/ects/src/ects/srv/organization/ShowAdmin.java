package ects.srv.organization;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;

import ects.cls.bo.organization.OrganizationBO;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.lang.HashMapCount;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.ctsc.preference.CurrentCTSPreferences;
import es.cls.license.LicenseSameUserException;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

public class ShowAdmin extends ESServlet {

	private static final long serialVersionUID = 3256440296232596277L;
	private static int maxElementInCache = new Integer(clsStaticData.getCoreParamString("MaxLastModified", "1000"))
			.intValue();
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

						String branchId = (String) request.getSession().getAttribute("branch_id");
						String subBranchId = (String) request.getSession().getAttribute("sub_branch_id");
						JSONObject count = OrganizationBO.getRoleAndEmpCounts(branchId, subBranchId);

						shReq.put("adminType", CurrentESSession.getAttributeString(CurrentCTSPreferences.ADMIN_TYPE, "USER"));
						shReq.put("roleCount", count.get("roleCount"));
						shReq.put("empCount", count.get("empCount"));
						shRoot.put("request", shReq);
						fmProcess(params);
					} else if (!xml.equals("")) {
						processXML(params, xml, "xmldata");
					} else {
						PrintWriter out = params.getPrintWriter();
						out.println(strHtm);
					}
				} catch (Exception e) {
					showMessage(params, e);
				}
			}
		} catch (RuntimeException r) {
			Throwable e = r.getCause();
			if (!(e instanceof LicenseSameUserException)) {
				if (e instanceof ESException) {
					showMessage(params, ((ESException) e).getMsgCode(), ((ESException) e).getMsgArgs());
				} else if (e instanceof Exception) {
					showMessage(params, (Exception) e);
				}
			}
		} catch (Exception e) {
			showMessage(params, e);
		} finally {
			clsParams.close(params);
		}
	}

}
