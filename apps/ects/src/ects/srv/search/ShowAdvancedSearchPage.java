package ects.srv.search;

import java.io.IOException;
import java.util.Date;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.json.JSONArray;
import org.json.JSONObject;

import ects.srv.util.Utility;
import es.cls.constants.CtsStaticData;
import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.lang.HashMapCount;
import ects.cls.solr.SolrFacet;
import es.srv.core.ESServlet;
import freemarker.template.SimpleHash;

/**
 * created By @MahmoudAmer(2020-03-16)
 */
public class ShowAdvancedSearchPage extends ESServlet {

	private static final long serialVersionUID = 3256440296232596277L;

	private static int maxElementInCache = new Integer(clsStaticData.getCoreParamString("MaxLastModified", "1000"))
			.intValue();

	private boolean isTemplate = false;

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
		boolean isSolrReady = false;

		try {
			params = new clsParams(request, response, getServletContext());
			// msg.setRespObj(response);
			if (params.checkTemplate() && params.initParams()) {

				SimpleHash shRoot = params.getFMRoot();
				SimpleHash shReq = new SimpleHash();
				for (Object strName : params.getParameterNames()) {
					String strValue = params.getRequestParam(strName.toString(), "");
					shReq.put(strName.toString(), strValue);
				}

				String dbName1 = null;
				String tableName1 = null;
				String nodeId = params.getParam("NodeId");
				String nodeName = params.getParam("NodeName");

				if (nodeId != null && !nodeId.equals("")) {

					dbName1 = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
					tableName1 = CtsStaticData.getInstance().getCtsMenusMapID().get(nodeId).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);

				} else if (nodeName != null && !nodeName.equals("")) {

					dbName1 = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_DBNAME);
					tableName1 = CtsStaticData.getInstance().getCtsMenusMapNAME().get(nodeName).getConfig()
							.get(CtsStaticData.CTS_MENU_CONFIG.MENU_TABLE_NAME);
				}

				JSONObject obj = new JSONObject();
				obj.put("folderView", tableName1);
				obj.put("mainsection", "mainsection");
				
				Utility utl = new Utility();
				JSONObject res = utl.populateForm(obj);
				String sections = res.get("sections").toString();

				// check solr is ready or not
 				isSolrReady = SolrFacet.isSolrReady.get();
				
				shReq.put("isSolrReady", String.valueOf(isSolrReady));
				shReq.put("data", sections);
				shRoot.put("request", shReq);
				fmProcess(params);
			}
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		finally
		{
			clsParams.close(params);
		}
	}

}
